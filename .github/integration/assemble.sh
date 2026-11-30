#!/usr/bin/env bash
# Assemble a local integration candidate from an immutable upstream snapshot.
set -euo pipefail
export GH_PROMPT_DISABLED=1 GIT_TERMINAL_PROMPT=0 GIT_LFS_SKIP_SMUDGE=1
readonly upstream=homelessbrian/NuvioPlusIPTV fork=ghbarker/NuvioPlusIPTV base=dev author=ghbarker
readonly upstream_url="https://github.com/$upstream.git"
die() { printf 'assemble: %s\n' "$*" >&2; exit 1; }
usage() {
    cat >&2 <<'EOF'
Usage:
  assemble.sh snapshot SNAPSHOT.json
  assemble.sh build CHECKOUT SNAPSHOT.json
  assemble.sh verify SNAPSHOT.json [CHECKOUT]

build accepts a dedicated empty directory or clean, non-shallow Git checkout.
It leaves a detached candidate HEAD, records .git/integration-result.json and
prints that JSON. No operation pushes, posts to GitHub, or runs repository code.
verify allows committed local descendants of the recorded candidate, such as
integration branding. Requires Bash, gh, git, jq and sha256sum.
EOF
    exit 2
}
tmp=$(mktemp -d)
pending=
cleanup() { rm -rf -- "$tmp"; if [[ -n $pending ]]; then rm -f -- "$pending"; fi; }
trap cleanup EXIT
checksum() { jq -ceS 'del(.inputs_hash)' "$1" | sha256sum | cut -d' ' -f1; }
api_snapshot() {
    local target=$1 sha sum
    sha=$(gh api --hostname github.com "repos/$upstream/branches/$base" --jq '.commit.sha')
    [[ $sha =~ ^[0-9a-f]{40}$ ]] || die 'GitHub returned an invalid upstream base SHA'
    gh api --hostname github.com --paginate "repos/$upstream/pulls?state=open&base=$base&per_page=100" >"$tmp/pages"
    jq -cse --arg repo "$upstream" --arg fork "$fork" --arg base "$base" --arg user "$author" --arg sha "$sha" '
      if length == 0 or any(.[]; type != "array") then error("invalid paginated PR response") else . end
      | [ .[][] | select(.user.login == $user and .base.ref == $base and .state == "open")
          | {number, title, created_at, head_sha:.head.sha, head_ref:.head.ref, head_repo:.head.repo.full_name} ]
      | sort_by(.created_at,.number)
      | if any(.[]; (.number|type) != "number" or (.number|floor) != .number or .number < 1
                    or (.title|type) != "string" or (.created_at|type) != "string"
                    or (.head_sha|type) != "string" or (.head_sha|test("^[0-9a-f]{40}$")|not))
           or ((map(.number)|unique|length) != length)
        then error("invalid or duplicate PR identity") else . end
      | {version:1,upstream:$repo,fork:$fork,base_ref:$base,base_sha:$sha,author:$user,pull_requests:.}
    ' "$tmp/pages" >"$tmp/body"
    sum=$(checksum "$tmp/body")
    jq --arg hash "$sum" '. + {inputs_hash:$hash}' "$tmp/body" >"$target"
}
verify_live() {
    local supplied=$1 expected current number head
    [[ -f $supplied ]] || die "missing snapshot $supplied"
    expected=$(jq -er '.inputs_hash | select(type == "string" and test("^[0-9a-f]{64}$"))' "$supplied") || die 'invalid snapshot digest'
    [[ $(checksum "$supplied") == "$expected" ]] || die 'snapshot content does not match its inputs_hash'
    api_snapshot "$tmp/current.json"
    current=$(jq -r .inputs_hash "$tmp/current.json")
    [[ $current == "$expected" ]] || die "live upstream base or eligible PRs changed (expected $expected, now $current); capture a fresh snapshot"
    local -a refs=("refs/heads/$base")
    while IFS= read -r number; do refs+=("refs/pull/$number/head"); done < <(jq -r '.pull_requests[].number' "$supplied")
    git ls-remote --refs "$upstream_url" "${refs[@]}" >"$tmp/live-refs"
    jq -r '. as $s | ([.base_sha,"refs/heads/"+.base_ref], (.pull_requests[] | [.head_sha,"refs/pull/"+(.number|tostring)+"/head"])) | @tsv' "$supplied" >"$tmp/expected-refs"
    LC_ALL=C sort "$tmp/live-refs" -o "$tmp/live-refs"
    LC_ALL=C sort "$tmp/expected-refs" -o "$tmp/expected-refs"
    cmp -s "$tmp/live-refs" "$tmp/expected-refs" || die 'live Git refs differ from API snapshot'

}
g() { git -C "$checkout" -c core.hooksPath=/dev/null -c core.autocrlf=false -c commit.gpgsign=false -c rerere.enabled=false "$@"; }
repo_root() {
    local top
    top=$(g rev-parse --show-toplevel) || die "not a checkout: $checkout"
    [[ $(cd "$top" && pwd -P) == "$checkout" ]] || die 'CHECKOUT must be its Git worktree root'
    [[ $(g rev-parse --is-shallow-repository) == false ]] || die 'a full, non-shallow checkout is required'
    gitdir=$(g rev-parse --absolute-git-dir)
}
prepare_checkout() {
    mkdir -p -- "$1"
    checkout=$(cd "$1" && pwd -P)
    if [[ ! -e $checkout/.git ]]; then
        [[ -z $(find "$checkout" -mindepth 1 -maxdepth 1 -print -quit) ]] || die 'new checkout directory is not empty'
        git -c core.hooksPath=/dev/null init -q -- "$checkout"
        g remote add nuvio-integration-source "$upstream_url"
        g config remote.nuvio-integration-source.promisor true
        g config remote.nuvio-integration-source.partialclonefilter blob:none
    fi
    repo_root
    [[ -z $(g status --porcelain=v1 --untracked-files=all --ignored=matching) ]] || die 'dedicated checkout must be clean, including ignored files'
    local marker
    for marker in MERGE_HEAD REBASE_HEAD CHERRY_PICK_HEAD REVERT_HEAD rebase-apply rebase-merge sequencer; do
        [[ ! -e $(g rev-parse --path-format=absolute --git-path "$marker") ]] || die "existing Git operation: $marker"
    done
}
merge_one() {
    local number=$1 title=$2 before=$3 head=$4 a b epoch
    a=$(g show -s --format=%ct "$before"); b=$(g show -s --format=%ct "$head")
    epoch=$(( (a > b ? a : b) + 1 ))
    if ! GIT_AUTHOR_NAME='Nuvio integration' GIT_COMMITTER_NAME='Nuvio integration' \
         GIT_AUTHOR_EMAIL='nuvio-integration@users.noreply.github.com' \
         GIT_COMMITTER_EMAIL='nuvio-integration@users.noreply.github.com' \
         GIT_AUTHOR_DATE="@$epoch +0000" GIT_COMMITTER_DATE="@$epoch +0000" \
         GIT_MERGE_AUTOEDIT=no g -c merge.renormalize=false merge --no-ff --no-edit --no-stat --no-log --cleanup=whitespace \
             --no-gpg-sign --no-autostash -s ort -m "Merge upstream PR #$number: $title" "$head" >&2; then
        g diff --name-only --diff-filter=U >&2 || true
        if g rev-parse -q --verify MERGE_HEAD >/dev/null; then g merge --abort >&2; fi
        die "could not merge PR #$number; no candidate was recorded"
    fi
}
build() {
    local dir=$1 supplied=$2 snapshot="$tmp/pinned.json" base_sha number head before after title state candidate tree receipt
    cp -- "$supplied" "$snapshot"
    verify_live "$snapshot"
    prepare_checkout "$dir"
    receipt="$gitdir/integration-result.json"
    rm -f -- "$receipt"
    local -a specs=("+refs/heads/$base:refs/nuvio-integration/base")
    while IFS= read -r number; do specs+=("+refs/pull/$number/head:refs/nuvio-integration/pr-$number"); done < <(jq -r '.pull_requests[].number' "$snapshot")
    if [[ $(g config --get remote.nuvio-integration-source.url || true) == "$upstream_url" ]] &&
       [[ $(g config --bool --get remote.nuvio-integration-source.promisor || true) == true ]]; then
        g fetch --filter=blob:none --no-tags --no-recurse-submodules --atomic nuvio-integration-source "${specs[@]}" >&2
    else
        g fetch --no-tags --no-recurse-submodules --atomic "$upstream_url" "${specs[@]}" >&2
    fi
    base_sha=$(jq -r .base_sha "$snapshot")
    [[ $(g rev-parse --verify 'refs/nuvio-integration/base^{commit}') == "$base_sha" ]] || die 'fetched upstream dev differs from snapshot'
    while IFS=$'\t' read -r number head; do
        [[ $(g rev-parse --verify "refs/nuvio-integration/pr-$number^{commit}") == "$head" ]] || die "fetched PR #$number differs from snapshot"
    done < <(jq -r '.pull_requests[] | [.number,.head_sha] | @tsv' "$snapshot")
    g checkout --quiet --no-recurse-submodules --detach "$base_sha" >&2
    : >"$tmp/steps"
    while IFS= read -r row; do
        number=$(jq -r .number <<<"$row"); head=$(jq -r .head_sha <<<"$row"); title=$(jq -r .title <<<"$row")
        before=$(g rev-parse HEAD)
        if g merge-base --is-ancestor "$head" "$before"; then state=already_present
        else merge_one "$number" "$title" "$before" "$head"; state=merged; fi
        after=$(g rev-parse HEAD)
        jq -nc --argjson number "$number" --arg h "$head" --arg before "$before" --arg after "$after" --arg state "$state" \
            '{number:$number,head_sha:$h,before:$before,after:$after,state:$state}' >>"$tmp/steps"
    done < <(jq -c '.pull_requests[]' "$snapshot")
    verify_live "$snapshot"
    cmp -s "$supplied" "$snapshot" || die 'snapshot file changed during assembly'
    candidate=$(g rev-parse HEAD); tree=$(g rev-parse 'HEAD^{tree}')
    jq --arg candidate "$candidate" --arg tree "$tree" --slurpfile steps "$tmp/steps" \
        '. + {candidate_sha:$candidate,tree_sha:$tree,steps:$steps}' "$snapshot" >"$receipt.pending"
    mv -- "$receipt.pending" "$receipt"
    cat "$receipt"
}
verify_checkout() {
    local snapshot=$1 before head after state parent_line receipt candidate expected_tree
    checkout=$(cd "$2" && pwd -P); repo_root; receipt="$gitdir/integration-result.json"
    [[ -f $receipt ]] || die 'candidate receipt is missing'
    jq -e --slurpfile snapshot "$snapshot" '
      (del(.candidate_sha,.tree_sha,.steps) == $snapshot[0]) and
      ([.steps[]|{number,head_sha}] == [.pull_requests[]|{number,head_sha}])
    ' "$receipt" >/dev/null || die 'candidate receipt differs from snapshot'
    before=$(jq -r .base_sha "$snapshot")
    while IFS=$'\t' read -r recorded_before head after state; do
        [[ $before == "$recorded_before" && $after =~ ^[0-9a-f]{40}$ ]] || die 'invalid receipt parent chain'
        if [[ $state == merged ]]; then
            parent_line=$(g show -s --format=%P "$after")
            [[ $parent_line == "$before $head" ]] || die 'candidate merge parents differ from snapshot'
        elif [[ $state == already_present ]]; then
            [[ $before == "$after" ]] && g merge-base --is-ancestor "$head" "$before" || die 'included PR is absent'
        else die 'invalid merge state'; fi
        before=$after
    done < <(jq -r '.steps[] | [.before,.head_sha,.after,.state] | @tsv' "$receipt")
    candidate=$(jq -r .candidate_sha "$receipt"); expected_tree=$(jq -r .tree_sha "$receipt")
    [[ $candidate == "$before" && $(g rev-parse "$before^{tree}") == "$expected_tree" ]] || die 'candidate identity differs from receipt'
    g merge-base --is-ancestor "$candidate" HEAD || die 'current HEAD no longer descends from the candidate'
    g diff --quiet HEAD -- || die 'working tree or index contains uncommitted tracked changes'
    g diff --cached --quiet HEAD -- || die 'index contains uncommitted changes'
    cat "$receipt"
}
case "${1:-}" in
    snapshot)
        [[ $# == 2 ]] || usage
        api_snapshot "$tmp/snapshot.json"
        [[ ! -d $2 ]] || die 'snapshot destination must be a file'
        pending=$(mktemp "$(dirname -- "$2")/.nuvio-inputs.XXXXXXXX")
        cp -- "$tmp/snapshot.json" "$pending"
        mv -f -- "$pending" "$2"
        pending=
        ;;
    build)
        [[ $# == 3 ]] || usage
        build "$2" "$3"
        ;;
    verify)
        [[ $# == 2 || $# == 3 ]] || usage
        verify_live "$2"
        if [[ $# == 3 ]]; then verify_checkout "$2" "$3"; else cat "$2"; fi
        ;;
    *) usage ;;
esac
