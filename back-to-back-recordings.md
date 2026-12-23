TV Recordings: keep the next show scheduled while the channel is still recording the previous one
## Summary

A scheduled live recording due while the channel is still recording another show now waits for that one to end.

## PR type

- [ ] Reproducible bug fix
- [ ] UI glitch/bug fix
- [x] Behavior bug/regression fix
- [ ] Small maintenance only, with no UI or behavior change
- [ ] Docs accuracy fix
- [ ] Translation/localization only
- [ ] Approved larger or directional change

## Why

The running recording was taken as success, so the second show was unscheduled and its episode marked as recorded. Keyword recordings already waited; now every live schedule does.

## Issue or approval

No linked issue: none filed.

## Reproduction steps

Found by code reading, not reproduced on a device.

1. Schedule 8:00-9:00 and 9:00-10:00 on one channel without catch-up, default padding.
2. At 8:58 the second alarm fires while the first records until 9:05.
3. Expected: the second records. Before: it was removed and never recorded.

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

The first recording is not shortened, so the second starts after its end padding (the first minutes can be missed). If the running recording covers the whole second show, that show is now reported as missed.

## Testing

Added a case to KeywordRecordingSchedulerTest. Not run on a device.

CI on my fork ran `:app:testFullDebugUnitTest` for this branch: it compiled; 6554 tests ran and 1 failed (MusicVideoLookupTest > closeOrAudioOnlyPickDoesNotReopenVideo). These are outside this change: the same tests or test classes also fail on unrelated branches or on unchanged `dev`, apparently intermittently.

## Playback devices

Not a playback change.

## Screenshots / Video

Not a UI change

## Breaking changes

None.

## Linked issues

None filed.
