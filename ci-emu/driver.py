"""Runs numbered command files from the ci/emu-cmd branch against the emulator and pushes what it saw."""
import os, re, shlex, subprocess, time, glob, shutil
import xml.etree.ElementTree as ET
from PIL import Image
ROOT = os.getcwd()
ADB = os.environ["ANDROID_HOME"] + "/platform-tools/adb"
OUT = "/tmp/results"
BRANCH_OUT = os.environ.get("OUT_BRANCH", "ci/emu-results")
log = []
def say(*a):
    s = " ".join(str(x) for x in a); print(s, flush=True); log.append(s)
def run(args, timeout=120, **kw):
    try:
        p = subprocess.run(args, capture_output=True, timeout=timeout, **kw)
        return p.stdout.decode("utf-8", "replace") + p.stderr.decode("utf-8", "replace")
    except subprocess.TimeoutExpired:
        return "(timed out)"
def adb(*a, **kw): return run([ADB, *a], **kw)
def git(*a, cwd=OUT): return run(["git", *a], cwd=cwd)
APP = None
def nodes():
    for _ in range(3):
        adb("shell", "rm", "-f", "/sdcard/u.xml")
        adb("shell", "uiautomator", "dump", "/sdcard/u.xml", timeout=40)
        x = adb("exec-out", "cat", "/sdcard/u.xml")
        try: return list(ET.fromstring(x).iter("node"))
        except ET.ParseError: time.sleep(1)
    return []
def label(n):
    t = [c.get("text") or c.get("content-desc") for c in n.iter("node")]
    return " | ".join(x for x in t if x)
def ui():
    ns = nodes()
    say("TEXTS:", " · ".join(x for x in ((n.get("text") or n.get("content-desc")) for n in ns) if x)[:2500])
    f = [n for n in ns if n.get("focused") == "true"]
    say("FOCUS:", (label(f[-1])[:200] + " " + f[-1].get("bounds")) if f else "(none)")
def shot(name):
    p = subprocess.run([ADB, "exec-out", "screencap", "-p"], capture_output=True, timeout=60).stdout
    open("/tmp/s.png", "wb").write(p)
    try:
        Image.open("/tmp/s.png").convert("RGB").resize((960, 540)).save(f"{CUR}/{name}.jpg", quality=70)
        say("shot", name)
    except Exception as e: say("shot failed", e)
def center(n):
    a = list(map(int, re.findall(r"\d+", n.get("bounds"))))
    return (a[0] + a[2]) // 2, (a[1] + a[3]) // 2
def tap(text):
    for n in nodes():
        if text.lower() in (n.get("text") or n.get("content-desc") or "").lower():
            x, y = center(n); adb("shell", "input", "tap", str(x), str(y)); say("tapped", text, x, y); return
    say("NOT FOUND", text)
def wait(text, secs):
    end = time.time() + secs
    while time.time() < end:
        if any(text.lower() in (n.get("text") or "").lower() for n in nodes()):
            say("seen", text); return
        time.sleep(2)
    say("NOT SEEN", text)
def start_server(name, args, logname):
    subprocess.Popen(args, stdout=open(f"/tmp/{logname}.log", "a"), stderr=subprocess.STDOUT)
    say("started", name)
def do(line):
    global APP
    w = shlex.split(line, comments=True)
    if not w: return
    v, a = w[0], w[1:]
    say(">", line)
    if v == "key":
        for k in a:
            m = re.match(r"(.+?)\*(\d+)$", k); k, c = (m.group(1), int(m.group(2))) if m else (k, 1)
            for _ in range(c):
                adb("shell", "input", "keyevent", k if k.isdigit() else "KEYCODE_" + k); time.sleep(0.45)
    elif v == "hold":
        r = adb("shell", "input", "keyevent", "--duration", a[1] if len(a) > 1 else "1300", "KEYCODE_" + a[0])
        if "rror" in r or "sage" in r: say(r[:300]); adb("shell", "input", "keyevent", "--longpress", "KEYCODE_" + a[0])
        time.sleep(0.6)
    elif v == "type": adb("shell", "input", "text", shlex.quote(a[0].replace(" ", "%s")))
    elif v == "sleep": time.sleep(float(a[0]))
    elif v == "shot": shot(a[0])
    elif v == "ui": ui()
    elif v == "tap": tap(" ".join(a))
    elif v == "wait": wait(a[0], float(a[1]) if len(a) > 1 else 30)
    elif v == "sh": say(adb("shell", line.split(None, 1)[1])[-4000:])
    elif v == "adb": say(adb(*a, timeout=400)[-4000:])
    elif v == "app": APP = a[0]
    elif v == "launch": adb("shell", "monkey", "-p", APP, "-c", "android.intent.category.LEANBACK_LAUNCHER", "1"); time.sleep(3)
    elif v == "kill": adb("shell", "am", "force-stop", APP)
    elif v == "logcat":
        out = adb("logcat", "-d", "-v", "time")
        hits = [l for l in out.splitlines() if re.search(a[0], l)]
        say("\n".join(hits[-int(a[1]) if len(a) > 1 else -40:]))
    elif v == "serverlog": say(run(["tail", "-n", a[1] if len(a) > 1 else "30", f"/tmp/{a[0]}.log"]))
    elif v == "http": say(run(["curl", "-s", "-m", "20", a[0]])[:1500])
    elif v == "restartserver":
        run(["pkill", "-f", a[0] + ".py"]); time.sleep(1); serve(a[0])
    elif v == "getapp":
        shutil.rmtree("/tmp/newapk", ignore_errors=True)
        say(run(["gh", "run", "download", a[0], "-n", a[1], "-D", "/tmp/newapk", "-R", os.environ["GITHUB_REPOSITORY"]], timeout=600))
        f = glob.glob("/tmp/newapk/**/*.apk", recursive=True)[0]
        say(adb("install", "-r", "-g", f, timeout=600))
    elif v == "file": say(adb("exec-out", "run-as", APP, "cat", a[0])[-3000:])
    elif v == "mem": say(adb("shell", "dumpsys", "meminfo", APP)[-2500:])
    elif v == "emulog": say(run(["tail", "-n", a[0] if a else "40", ROOT + "/emulator.log"]))
    elif v == "emustart":
        p = subprocess.Popen(["bash", ROOT + "/ci-emu/start.sh"], cwd=ROOT, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL, start_new_session=True)
        p.wait(700); adb("reverse", "tcp:8124", "tcp:8124"); say("emulator", adb("shell", "getprop", "sys.boot_completed"))
    else: say("unknown verb", v)
def serve(which):
    if which == "server": start_server("server", ["python3", "-I", "-u", ROOT + "/ci-emu/server.py"], "server")
    if which == "fakegame": run(["unzip", "-qo", ROOT + "/ci-emu/sports-fakegame.zip", "-d", "/tmp/fake"]); start_server("fakegame", ["python3", "-I", "-u", "/tmp/fake/server.py", "8124"], "fakegame")
def publish(n):
    with open(f"{CUR}/log.txt", "w") as f: f.write("\n".join(log) + "\n")
    git("add", "-A"); git("commit", "-qm", f"round {n}")
    for _ in range(3):
        r = git("push", "-qf", "origin", f"HEAD:{BRANCH_OUT}")
        if "rror" not in r: break
        print(r); time.sleep(5)
# results branch: its own history, nothing from the app
url = run(["git", "remote", "get-url", "origin"]).strip()
auth = run(["git", "config", "--get", "http.https://github.com/.extraheader"]).strip()
shutil.rmtree(OUT, ignore_errors=True); os.makedirs(OUT)
git("init", "-q"); git("remote", "add", "origin", url)
git("config", "http.https://github.com/.extraheader", auth)
git("config", "user.name", "ghbarker"); git("config", "user.email", "117389362+ghbarker@users.noreply.github.com")
serve("server"); serve("fakegame")
RUN = os.environ.get("GITHUB_RUN_ID", "0")
CUR = f"{OUT}/{RUN}/000"; os.makedirs(CUR)
say("image", open(ROOT + "/image.txt").read().strip())
apks = glob.glob(ROOT + "/apk/**/*.apk", recursive=True)
say(run(["bash", "-c", f"unzip -l '{apks[0]}' | awk '{{print $4}}' | grep '^lib/' | cut -d/ -f2 | sort | uniq -c"]))
adb("reverse", "tcp:8124", "tcp:8124")
say(adb("install", "-r", "-g", apks[0], timeout=600))
m = re.findall(r"package:(com\.nuvio\.devicetest\.\S+)", adb("shell", "pm", "list", "packages"))
APP = m[0] if m else None
say("app", APP)
do("launch"); time.sleep(20); ui(); shot("start")
publish(0)
done = 0
deadline = time.time() + 140 * 60
while time.time() < deadline:
    run(["git", "fetch", "-q", "--depth=1", "origin", "+refs/heads/ci/emu-cmd:refs/remotes/origin/emucmd"])
    names = run(["git", "ls-tree", "-r", "--name-only", "origin/emucmd"]).split()
    todo = sorted(x for x in names if re.match(rf"{RUN}/\d+\.txt$", x) and int(x.split("/")[1][:-4]) > done)
    if not todo: time.sleep(4); continue
    name = todo[0]; done = int(name.split("/")[1][:-4])
    log.clear(); CUR = f"{OUT}/{RUN}/{done:03d}"; os.makedirs(CUR, exist_ok=True)
    body = run(["git", "show", f"origin/emucmd:{name}"])
    quit_ = False
    for line in body.splitlines():
        if line.strip() == "quit": quit_ = True; break
        try: do(line)
        except Exception as e: say("ERROR", repr(e))
    publish(done)
    if quit_: break
