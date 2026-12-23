TV Sports: fix lost, postponed and late automatic game switches

## Summary

Each game set to switch automatically now keeps its own pending switch. Postponed, cancelled and finished games get no starting-soon message or switch, and a countdown more than 10 minutes past the start is dropped. Of two games starting at the same moment, the later-set one still wins.

## PR type

- [x] Behavior bug/regression fix

## Why

Only one pending switch was held, so a second reminder replaced the first. Picked games were not checked for being postponed. A countdown set while the app was in the background could appear long after the start.

## Issue or approval

Issue: none filed.

## Reproduction steps

1. Set reminders to 15 minutes and switching on for games at 8:00 and 8:10.
2. Dismiss both messages.
3. The 8:00 switch never happens.

Other cases: a reminder on a postponed game; leaving the app before a switch and returning much later.

Found by code reading, not reproduced on a device.

## UI / behavior impact

- [x] No UI change
- [ ] UI changed only to fix a documented glitch/bug
- [ ] No behavior change
- [x] Behavior changed only to fix a documented bug/regression

## Policy check

- [ ] I have read and understood `CONTRIBUTING.md`.
- [x] This PR fits an accepted contribution category.
- [x] Any feature, larger change, dependency addition, or architecture change has explicit maintainer approval.
- [x] This PR is focused on one problem or approved request.
- [x] This PR does not bundle unrelated refactors, cleanups, formatting, or drive-by changes.
- [ ] This PR includes a linked issue, reproduction steps, and testing notes if it is a bug fix.
- [x] I listed the testing performed below.
- [x] If this PR changes playback, a device-specific fix is gated to the affected devices, or a change for all devices was tested on at least two devices with different SoCs.

## Scope boundaries

Reminder and switch handling in `SportsHost` only. Message and countdown layouts are unchanged.

## Testing

`:app:testFullDebugUnitTest` on GitHub Actions: the app and tests compiled; 6555 tests, 1 failed in `LiveTvPlaylistStreamingTest`, which this PR does not touch, 6 skipped. Added `SportsSwitchesTest`. Not run on a device.

## Playback devices

Not a playback change.

## Screenshots / Video

Not a UI change

## Breaking changes

None.

## Linked issues

None filed.
