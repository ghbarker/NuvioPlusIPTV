TV Sports: restart table movement arrows for a new season

## Summary

The remembered table now records its season. The comparison starts again when the season changes, or when the total of games played falls below half of the saved total. Memory saved without a season (including all existing installs) starts again if the total has dropped at all.

## PR type

- [x] Behavior bug/regression fix

## Why

The saved total never went down, so in a new season no round counted until the total passed last season's. Meanwhile every arrow compared a team's place with last season's late table. This affects tables whose source sends no place change of its own.

## Issue or approval

Issue: none filed.

## Reproduction steps

1. Open a league table during a season.
2. Keep the app until the next season has started.
3. Open the same table: arrows compare with last season.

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

Only `Standings.withChanges`. After a restart there are no arrows until the next round. Existing installs may lose arrows once.

## Testing

`:app:testFullDebugUnitTest` on GitHub Actions: the app and tests compiled; 6556 tests, 1 failed in `XtreamArchiveTest`, which this PR does not touch, 6 skipped. Added `SportsTableMovesTest`. It and the `withChanges` function were compiled with kotlinc against stand-in model and JSON classes; all 3 tests passed. Not run on a device.

## Playback devices

Not a playback change.

## Screenshots / Video

Not a UI change

## Breaking changes

None.

## Linked issues

None filed.
