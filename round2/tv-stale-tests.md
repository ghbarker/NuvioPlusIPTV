## Summary

Fixes `GuideCountryTagTest` and one test in `LiveTvPlaylistStreamingTest`. Tests only.

## PR type

- [ ] Reproducible bug fix
- [ ] UI glitch/bug fix
- [ ] Behavior bug/regression fix
- [x] Small maintenance only, with no UI or behavior change
- [ ] Docs accuracy fix
- [ ] Translation/localization only
- [ ] Approved larger or directional change

## Why

`GuideCountryTagTest` passed "us" as the guide area, but the app groups the US and Canada as "usca". The streaming test used a bad `%` in a header to make a playlist fail, which no longer fails since #523, so it now uses a cut-off file.

## Issue or approval

None filed.

## Reproduction steps

1. Run the unit tests on `dev` with #553.
2. The three tests fail.

## UI / behavior impact

- [x] No UI change
- [x] No behavior change
- [ ] UI changed only to fix a documented glitch/bug
- [ ] Behavior changed only to fix a documented bug/regression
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

No app code changes.

## Testing

Fork CI ran both test classes and they passed. CI added an argument missing on `dev` in `CalendarHomeFeedAiringTest` (#553). No device test.

## Playback devices

Not a playback change.

## Screenshots / Video

Not a UI change.

## Breaking changes

None.

## Linked issues

None filed.
