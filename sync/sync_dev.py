"""Keeps the fork's dev = Brian's dev + our open PRs, then refreshes E:\\nuvio-dev and its graphify map.

Run hourly by the Windows task "Nuvio dev sync". What happened last is in STATUS.txt, history in sync.log.
Anything unexpected (conflict, failed build, dev changed by someone else) leaves dev as it was.
"""
import datetime, json, os, re, subprocess, sys, time
from pathlib import Path

HOME = Path(__file__).resolve().parent
CFG = json.loads((HOME / "config.json").read_text(encoding="utf-8"))
WORK, MAP = Path(CFG["work"]), Path(CFG["map"])
STATE = HOME / "state.json"
NO_WINDOW = getattr(subprocess, "CREATE_NO_WINDOW", 0)
LOW = getattr(subprocess, "BELOW_NORMAL_PRIORITY_CLASS", 0)
# Files that Claude Code or git obey once they are in a folder: never brought in unseen.
OBEYED = re.compile(
    r"(^|/)(\.claude|\.claude-plugin|\.mcpb-cache)(/|$)|"
    r"(^|/)(\.mcp\.json|\.claude\.json|\.lsp\.json|\.worktreeinclude|claude(\.local)?\.md|agents\.md|"
    r"\.gitmodules|\.gitattributes|\.lfsconfig)$|~\d|:|[. ](/|$)|[^\x20-\x7e]", re.I)


class Stop(Exception):
    """A reason, in plain words, to leave dev alone. remember=True: don't retry until something changes."""
    def __init__(self, why, remember=False):
        super().__init__(why)
        self.remember = remember


def log(text):
    with open(HOME / "sync.log", "a", encoding="utf-8") as f:
        f.write(f"{datetime.datetime.now():%Y-%m-%d %H:%M:%S}  {text}\n")


def status(text):
    log(text)
    (HOME / "STATUS.txt").write_text(f"{datetime.datetime.now():%Y-%m-%d %H:%M}\n{text}\n", encoding="utf-8")


def run(args, cwd=None, ok=(0,), env=None):
    p = subprocess.run(args, cwd=cwd, env=env, capture_output=True, text=True, encoding="utf-8",
                       errors="replace", stdin=subprocess.DEVNULL, creationflags=NO_WINDOW)
    if p.returncode not in ok:
        raise Stop(f"{' '.join(map(str, args[:6]))} failed: {(p.stderr or p.stdout).strip()[-600:]}")
    return p


def git(*args, ok=(0,)):
    return run(["git", "-C", str(WORK), *args], ok=ok).stdout.strip()


def is_ancestor(a, b):
    return run(["git", "-C", str(WORK), "merge-base", "--is-ancestor", a, b], ok=(0, 1)).returncode == 0


def open_prs():
    if CFG.get("prs_file"):
        return json.loads(Path(CFG["prs_file"]).read_text())
    out = run(["gh", "pr", "list", "-R", CFG["upstream_repo"], "--author", CFG["author"], "--state", "open",
               "--base", "dev", "-L", "300", "--json", "number,headRefOid,headRepositoryOwner"]).stdout
    return [[p["number"], p["headRefOid"]] for p in json.loads(out)
            if (p.get("headRepositoryOwner") or {}).get("login") == CFG["author"]]


def build():
    env = dict(os.environ, **CFG.get("env", {}))
    with open(HOME / "build.log", "w", encoding="utf-8") as f:
        p = subprocess.Popen(CFG["build"], cwd=WORK, env=env, stdout=f, stderr=subprocess.STDOUT,
                             stdin=subprocess.DEVNULL, creationflags=NO_WINDOW | LOW)
        try:
            code = p.wait(timeout=CFG.get("build_timeout", 5400))
        except subprocess.TimeoutExpired:
            if os.name == "nt":
                subprocess.run(["taskkill", "/PID", str(p.pid), "/T", "/F"], capture_output=True, creationflags=NO_WINDOW)
            else:
                p.kill()
            raise Stop("The build took too long and was stopped. See build.log.", True)
    if code:
        text = (HOME / "build.log").read_text(encoding="utf-8", errors="replace").splitlines()
        errors = [l for l in text if l.startswith("e: ")][:10]
        at = next((i for i, l in enumerate(text) if "went wrong" in l), None)
        errors += text[at + 1:at + 5] if at is not None else text[-10:] if not errors else []
        raise Stop("It doesn't build, so dev was left alone. See build.log.\n" + "\n".join(errors), True)


def refresh_map(sha):
    """Pulls dev into the map folder (its git hooks refresh the map), then waits for the map to be current."""
    m = ["git", "-C", str(MAP)]
    if run(m + ["branch", "--show-current"]).stdout.strip() != "dev":
        return f"{MAP} is on another branch, so it was not updated."
    if run(m + ["status", "--porcelain", "--untracked-files=no"]).stdout.strip():
        return f"{MAP} has changed files, so it was not updated."
    if run(m + ["rev-parse", "HEAD"]).stdout.strip() != sha:
        run(m + ["fetch", "-q", "origin", "dev"])
        run(m + ["merge", "-q", "--ff-only", sha])
    done = HOME / "map.txt"
    if done.exists() and done.read_text().strip() == sha:
        return "The map is current."
    run(CFG["graphify"] + ["update", str(MAP)], cwd=MAP, env=dict(os.environ, GRAPHIFY_NO_TIPS="1"))
    done.write_text(sha)
    return "The map was refreshed."


def sync(state, again):
    git("fetch", "-q", "--no-tags", "upstream", "+refs/heads/dev:refs/remotes/upstream/dev")
    git("fetch", "-q", "--no-tags", "origin", "+refs/heads/dev:refs/remotes/origin/dev")
    old, brian = git("rev-parse", "origin/dev"), git("rev-parse", "upstream/dev")
    if old != state["dev"]:
        raise Stop(f"Something else changed the fork's dev (expected {state['dev'][:10]}, found {old[:10]}). "
                   "Not touching it until that is looked at.")
    prs = sorted(open_prs())
    if not prs:
        raise Stop("GitHub listed no open PRs of ours, which looks wrong, so nothing was changed.")
    state["key"] = key = brian + " " + " ".join(f"{n}:{s}" for n, s in prs)
    if key == state.get("done"):
        return old, "Nothing new."
    if key == state.get("failed") and not again and time.time() - state.get("failed_at", 0) < 6 * 3600:
        raise Stop(state.get("why", "Same problem as last time."), True)

    for n, sha in prs:
        if run(["git", "-C", str(WORK), "cat-file", "-e", sha + "^{commit}"], ok=(0, 1, 128)).returncode:
            git("fetch", "-q", "--no-tags", "upstream", f"refs/pull/{n}/head")
            git("cat-file", "-e", sha + "^{commit}")

    # Built up from Brian's dev each time, so a withdrawn or rewritten PR leaves nothing behind.
    git("merge", "--abort", ok=(0, 1, 128))
    git("checkout", "-q", "-f", "--detach", brian)
    for name, sha in [("the fork's own commits", CFG["own"])] + [(f"PR #{n}", s) for n, s in prs]:
        if is_ancestor(sha, "HEAD"):
            continue
        p = run(["git", "-C", str(WORK), "merge", "-q", "--no-ff", "--no-edit", sha], ok=(0, 1, 2, 128))
        if p.returncode:
            files = git("diff", "--name-only", "--diff-filter=U")
            git("merge", "--abort", ok=(0, 1, 128))
            raise Stop(f"{name} can't be combined with the rest, so dev was left alone.\n{files or p.stderr[-400:]}", bool(files))
    tree = git("rev-parse", "HEAD^{tree}")

    raw = [l.split("\t") for l in git("-c", "core.quotePath=false", "diff", "--raw", "--no-renames", old, tree).splitlines()]
    odd = [l[1] for l in raw if (OBEYED.search(l[1]) and not l[0].endswith("D")) or l[0].split()[1] == "160000"]
    if odd:
        raise Stop("The update adds or changes files that Claude or git would obey. Dev was left alone until someone "
                   "has looked at them:\n" + "\n".join(odd), True)

    new = old
    if tree != git("rev-parse", old + "^{tree}") or not is_ancestor(brian, old):
        parents = [old] + [s for s in [brian] + [s for _, s in prs] if not is_ancestor(s, old)]
        args = [x for p in dict.fromkeys(parents) for x in ("-p", p)]
        new = git("commit-tree", tree, *args, "-m",
                  f"Update dev: Brian's {brian[:10]} and {len(prs)} open PRs\n\n" + " ".join(f"#{n}" for n, _ in prs))
        git("checkout", "-q", "-f", "--detach", new)
        build()
        git("push", "-q", "origin", f"{new}:refs/heads/dev")  # never forced
    state.update(dev=new, done=key)
    return new, f"Dev is now {new[:10]}: Brian's {brian[:10]} and {len(prs)} open PRs."


def main():
    state = json.loads(STATE.read_text())
    try:
        try:
            sha, text = sync(state, "--again" in sys.argv)
            state.pop("failed", None), state.pop("why", None)
        except Stop as e:
            sha, text = state["dev"], "STOPPED: " + str(e).removeprefix("STOPPED: ")
            if e.remember:
                if state.get("failed") != state["key"] or str(e) != state.get("why") or time.time() - state.get("failed_at", 0) >= 6 * 3600:
                    state["failed_at"] = time.time()
                state.update(failed=state["key"], why=str(e))
        state.pop("key", None)
        tmp = STATE.with_suffix(".tmp")
        tmp.write_text(json.dumps(state, indent=1))
        os.replace(tmp, STATE)
        try:
            text += "\n" + refresh_map(sha)
        except Stop as e:
            text += f"\nThe map was not refreshed: {e}"
        status(text)
    except Exception as e:  # keep a trace: nobody sees this window
        status(f"STOPPED by an unexpected error: {e!r}")
        raise


main()
