TV Live TV: keep the place in a running recording after leaving the app
## Summary

Returning to the app no longer jumps to the live edge while playing from a running recording or from the pause buffer.

## PR type

- [ ] Reproducible bug fix
- [ ] UI glitch/bug fix
- [x] Behavior bug/regression fix
- [ ] Small maintenance only, with no UI or behavior change
- [ ] Docs accuracy fix
- [ ] Translation/localization only
- [ ] Approved larger or directional change

## Why

Their playlists are still growing, so the player calls them live and the return handler sought to the newest point, losing the place.

## Issue or approval

No linked issue: none filed.

## Reproduction steps

Found by code reading, not reproduced on a device.

1. Record the channel you are watching and choose to watch from the start.
2. Press Home and return.
3. Expected: same spot. Before: jumped to live.
The pause buffer does the same if the app is away under 5 seconds.

## UI / behavior impact

- [x] No UI change
- [ ] No behavior change
- [ ] UI changed only to fix a documented glitch/bug
- [x] Behavior changed only to fix a documented bug/regression
- [ ] UI change has explicit maintainer approval
- [ ] Behavior change has explicit maintainer approval

## Policy check

- [ ] I have read and understood `CONTRIBUTING.md`.
- [x] This PR fits an accepted contribution category.
- [ ] Any feature, larger change, dependency addition, or architecture change has explicit maintainer approval.
- [x] This PR is focused on one problem or approved request.
- [x] This PR does not bundle unrelated refactors, cleanups, formatting, or drive-by changes.
- [ ] This PR includes a linked issue, reproduction steps, and testing notes if it is a bug fix.
- [x] I listed the testing performed below.
- [ ] If this PR changes playback, a device-specific fix is gated to the affected devices, or a change for all devices was tested on at least two devices with different SoCs.

## Scope boundaries

Live channels still return to the live edge. Note: someone watching a running recording near its newest point now also resumes where they left, not at the newest point.

## Testing

Added LiveTvForegroundPositionTest. Not run on a device.

CI on my fork ran `:app:testFullDebugUnitTest` for this branch: it compiled; 6556 tests ran and 1 failed (XtreamArchiveTest > pastShowsFillsShortHistoryAndExpandsOnceWhenTheLimitChanges). These are outside this change: the same tests or test classes also fail on unrelated branches or on unchanged `dev`, apparently intermittently.

## Playback devices

All devices; no decoder, renderer or buffering settings touched. Not tested on any device.

## Screenshots / Video

Not a UI change

## Breaking changes

None.

## Linked issues

None filed.
