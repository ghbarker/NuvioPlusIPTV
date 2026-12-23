TV Sports: keep an open game page up to date

## Summary

The new Sports screen's game page and UFC event page now read the current game from the page's lists instead of the copy stored when they were opened. When the game finishes, replays and highlights are looked for, as on a fresh open.

## PR type

- [x] Behavior bug/regression fix

## Why

Score, clock and status stayed as they were when the page opened, and a live game never changed to finished, so the Replays tab did not appear. The classic Sports screen already looks the open game up on every update.

## Issue or approval

Issue: none filed.

## Reproduction steps

1. In the new Sports screen, open a live game.
2. Wait for the score to change or the game to end.
3. The open page still shows the old score and state.

Found by code reading, not reproduced on a device.

## UI / behavior impact

- [ ] No UI change
- [x] UI changed only to fix a documented glitch/bug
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

Only the lookup of the open game and the reload on finishing. No layout, text or focus changes.

## Testing

`:app:testFullDebugUnitTest` on GitHub Actions: the app and tests compiled; 6554 tests, 1 failed in `LiveTvPlaylistStreamingTest`, which this PR does not touch, 6 skipped. Added `MuiSportsLatestCopyTest` for the lookup. Not run on a device.

## Playback devices

Not a playback change.

## Screenshots / Video

None yet; not run on a device.

## Breaking changes

None.

## Linked issues

None filed.
