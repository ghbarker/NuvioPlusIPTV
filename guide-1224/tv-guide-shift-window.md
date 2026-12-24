## Summary

A guide with a time shift is now cut to the hours kept after the shift, not before.

## PR type

- [ ] Reproducible bug fix
- [ ] UI glitch/bug fix
- [x] Behavior bug/regression fix
- [ ] Small maintenance only, with no UI or behavior change
- [ ] Docs accuracy fix
- [ ] Translation/localization only
- [ ] Approved larger or directional change

## Why

The file was cut using its own times and moved afterwards, so listings were missing at one end by the size of the shift.

## Issue or approval

None filed.

## Reproduction steps

Found by code reading, not reproduced on a device.
1. Give a guide a time shift of several hours.
2. Update the guide.
3. Listings stop early at one end of the guide by that many hours.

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

Guides without a shift are read as before.

## Testing

New tests: `GuideRefreshRepositoryTest` (1 new test). Fork CI unit tests: the only failures also show on `dev` or on unrelated branches (`GuideCountryTagTest`, `LiveTvPlaylistStreamingTest`). CI added an argument missing on `dev` in `CalendarHomeFeedAiringTest` (#553). The new tests passed. No device test.

## Playback devices

Not a playback change.

## Screenshots / Video

Not a UI change.

## Breaking changes

None.

## Linked issues

None filed.
