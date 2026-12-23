TV Live TV: keep a saved recording's place after leaving the app
## Summary

A recording played from Recordings is no longer reopened as a catch-up stream after the app has been away for more than 5 seconds.

## PR type

- [ ] Reproducible bug fix
- [ ] UI glitch/bug fix
- [x] Behavior bug/regression fix
- [ ] Small maintenance only, with no UI or behavior change
- [ ] Docs accuracy fix
- [ ] Translation/localization only
- [ ] Approved larger or directional change

## Why

Reopening it cleared the recording id, so the resume position stopped being saved, Skip Commercial did nothing, and the end was not marked watched or followed by the next episode. A recording on this device holds no provider connection, so there is nothing to release.

## Issue or approval

No linked issue: none filed.

## Reproduction steps

Found by code reading, not reproduced on a device.

1. Play a recording from Recordings in the Live TV player.
2. Press Home, wait more than 5 seconds, return.
3. Expected: it is still the recording, at the same spot. Before: it was reopened as catch-up and its place was no longer saved.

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

One condition changed. Channels, catch-up and the pause buffer are handled as before.

## Testing

Added SavedRecordingBackgroundTest. Not run on a device.

CI on my fork ran `:app:testFullDebugUnitTest` for this branch: it compiled; 6554 tests ran and 1 failed (HomeStartupReviewFixesTest > a discarded load of an enabled Home row is re-queued as lazy and loads when shown). These are outside this change: the same tests or test classes also fail on unrelated branches or on unchanged `dev`, apparently intermittently.

## Playback devices

All devices; no decoder, renderer or buffering settings touched. Not tested on any device.

## Screenshots / Video

Not a UI change

## Breaking changes

None.

## Linked issues

None filed.
