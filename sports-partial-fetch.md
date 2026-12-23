TV Sports: keep saved games when part of a score fetch fails

## Summary

Scores, team schedules and months ahead are read with several requests. When only some answer, the saved games from the failed ones are now kept instead of being replaced by nothing.

## PR type

- [x] Behavior bug/regression fix

## Why

A single timed-out or out-of-date request removed games: today's scores, a soccer team's upcoming fixtures (for up to 6 hours), or a month of a followed league's games.

## Issue or approval

Issue: none filed.

## Reproduction steps

1. Follow a league with a game today.
2. Let today's scoreboard request fail while yesterday's and tomorrow's succeed.
3. Today's games disappear.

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

The week-ahead, past-week and season-history reads work the same way and are not changed. On a first fetch there is nothing saved to keep. A kept game keeps its last score until its request answers again.

## Testing

`:app:testFullDebugUnitTest` on GitHub Actions: the app and tests compiled; 6557 tests, 1 failed in `HomeStartupReviewFixesTest`, which this PR does not touch, 6 skipped. Added cases to `SportsFetchPlanTest`. That file and `SportsFetchPlan.kt` were compiled with kotlinc against stand-in model classes; all 8 tests passed. Not run on a device.

## Playback devices

Not a playback change.

## Screenshots / Video

Not a UI change

## Breaking changes

None.

## Linked issues

None filed.
