#!/usr/bin/env bash
# Inspect the last published branch and the current inputs without modifying either.
set -euo pipefail
branch=refs/heads/test/all-features
ref=$(git ls-remote --refs "https://github.com/${GITHUB_REPOSITORY}.git" "$branch")
old=${ref%%[[:space:]]*}
old_version=0
unchanged=false
if [[ -n $old ]]; then
    gh api "repos/$GITHUB_REPOSITORY/contents/.integration-build.json?ref=$old" --jq '.content' |
        base64 -d > "$RUNNER_TEMP/last-build.json"
    # An existing branch with no integration receipt needs human review.
    jq -e '.pipeline == "ghbarker/all-features-v1" and (.version_code | type=="number")' "$RUNNER_TEMP/last-build.json" >/dev/null
    old_version=$(jq -r '.version_code' "$RUNNER_TEMP/last-build.json")
    if jq -e --arg hash "$(jq -r '.inputs_hash' snapshot.json)" --arg config "$GITHUB_SHA" \
        '.inputs_hash == $hash and .controller_sha == $config' "$RUNNER_TEMP/last-build.json" >/dev/null; then
        unchanged=true
    fi
fi
code=$((210000000 + GITHUB_RUN_NUMBER))
if ((code <= old_version)); then code=$((old_version + 1)); fi
build=true
if [[ $GITHUB_EVENT_NAME == schedule && $unchanged == true ]]; then build=false; fi
printf 'previous=%s\nversion=%s\nbuild=%s\n' "$old" "$code" "$build" >> "$GITHUB_OUTPUT"
{
    printf 'Upstream dev: `%s`\n\n' "$(jq -r '.base_sha' snapshot.json)"
    jq -r '.pull_requests[] | "- PR #" + (.number|tostring) + " at `" + .head_sha + "`"' snapshot.json
    if [[ $build == false ]]; then printf '\nThe published build already contains these inputs.\n'; fi
} >> "$GITHUB_STEP_SUMMARY"
