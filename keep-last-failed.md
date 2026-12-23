TV Recordings: don't count failed recordings toward Keep last N
## Summary

"Keep last N" now counts only finished recordings.

## PR type

- [ ] Reproducible bug fix
- [ ] UI glitch/bug fix
- [x] Behavior bug/regression fix
- [ ] Small maintenance only, with no UI or behavior change
- [ ] Docs accuracy fix
- [ ] Translation/localization only
- [ ] Approved larger or directional change

## Why

A failed episode was counted as the newest one, so with "Keep last 1" the clean-up deleted the previous good episode.

## Issue or approval

No linked issue: none filed.

## Reproduction steps

Found by code reading, not reproduced on a device.

1. Set a series to Keep last 1 and record an episode.
2. Let the next live episode fail (dead stream or no space).
3. Expected: the good episode stays. Before: it was deleted.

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

Failed entries are no longer removed by this clean-up; they stay until deleted by hand or by "Delete recordings after".

## Testing

Added RecordingKeepLastSchedulerTest. Not run on a device.

CI on my fork ran `:app:testFullDebugUnitTest` for this branch: it compiled and all unit tests passed.

## Playback devices

Not a playback change.

## Screenshots / Video

Not a UI change

## Breaking changes

None.

## Linked issues

None filed.
