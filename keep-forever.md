TV Recordings: never auto-delete Keep Forever recordings
## Summary

"Keep last N" and "Delete Oldest" now skip recordings marked Keep Forever. "Delete Oldest" also skips recently played ones.

## PR type

- [ ] Reproducible bug fix
- [ ] UI glitch/bug fix
- [x] Behavior bug/regression fix
- [ ] Small maintenance only, with no UI or behavior change
- [ ] Docs accuracy fix
- [ ] Translation/localization only
- [ ] Approved larger or directional change

## Why

Neither clean-up checked the mark, and Delete Oldest could remove the recording being watched.

## Issue or approval

No linked issue: none filed.

## Reproduction steps

Found by code reading, not reproduced on a device.

1. Mark an old recording Keep Forever.
2. Lower its series to Keep last 1, or run low on space with Delete Oldest set.
3. Expected: it stays. Before: it was deleted.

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

"Recently played" is the same 6 hours that "Delete recordings after" uses, so with little else to delete a recording can stop for lack of space. A kept recording still counts toward N. Deleting by hand is unchanged.

## Testing

Added RecordingKeepForeverSchedulerTest (Keep last only; Delete Oldest has no test). Not run on a device.

CI on my fork ran `:app:testFullDebugUnitTest` for this branch: it compiled and all unit tests passed.

## Playback devices

Not a playback change.

## Screenshots / Video

Not a UI change

## Breaking changes

None.

## Linked issues

None filed.
