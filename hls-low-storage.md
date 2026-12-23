TV Recordings: apply the low-storage check to HLS recordings
## Summary

HLS recordings now check free space while recording, with the same three-strike rule as TS ones.

## PR type

- [ ] Reproducible bug fix
- [ ] UI glitch/bug fix
- [x] Behavior bug/regression fix
- [ ] Small maintenance only, with no UI or behavior change
- [ ] Docs accuracy fix
- [ ] Translation/localization only
- [ ] Approved larger or directional change

## Why

Space was only checked before the start, so a long HLS recording ran past the 500 MB floor until the drive was full, ignoring the low-space setting.

## Issue or approval

No linked issue: none filed.

## Reproduction steps

Found by code reading, not reproduced on a device.

1. Record an HLS channel to a drive with a little over 500 MB free.
2. Expected: it stops cleanly, or deletes the oldest recordings if set to. Before: it kept writing.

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

The check runs from the piece download callback, at most every 5 seconds. TS recording is unchanged.

## Testing

No unit test (the check sits inside the recorder's download loop). Not run on a device.

CI on my fork ran `:app:testFullDebugUnitTest` for this branch: it compiled and all unit tests passed.

## Playback devices

Not a playback change.

## Screenshots / Video

Not a UI change

## Breaking changes

None.

## Linked issues

None filed.
