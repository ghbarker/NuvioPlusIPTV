TV Live TV: make separate Play and Pause work with Rewind anytime
## Summary

`setPaused` now uses the live feed's own pause and resume, as `togglePause` does.

## PR type

- [ ] Reproducible bug fix
- [ ] UI glitch/bug fix
- [x] Behavior bug/regression fix
- [ ] Small maintenance only, with no UI or behavior change
- [ ] Docs accuracy fix
- [ ] Translation/localization only
- [ ] Approved larger or directional change

## Why

With Rewind anytime on, the Pause action did not tell the live feed it was paused, and Play loaded the saved history from position 0 instead of the paused spot.

## Issue or approval

No linked issue: none filed.

## Reproduction steps

Found by code reading, not reproduced on a device.

1. Turn on "Rewind anytime" and set a remote button to Pause and one to Play.
2. Watch a channel full screen for a while, press Pause, then Play.
3. Expected: carries on from the pause. Before: jumped to the start of the rewind buffer.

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

Only the Rewind anytime live-feed case changes; the combined Play/Pause button and other playback modes are unchanged.

## Testing

Added LiveTvFastPlayPauseTest. Not run on a device.

CI on my fork ran `:app:testFullDebugUnitTest` for this branch: it compiled; 6554 tests ran and 3 failed (HomeStartupReviewFixesTest > a discarded load of an enabled Home row is re-queued as lazy and loads when shown; LiveTvPlaylistStreamingTest > a late parse failure rolls back streamed rows keys and numbering before the next playlist; LiveTvPlaylistStreamingTest > disabled or unmarked stray filtering preserves explicit numbering and duplicate suffixes). These are outside this change: the same tests or test classes also fail on unrelated branches or on unchanged `dev`, apparently intermittently.

## Playback devices

All devices; no decoder, renderer or buffering settings touched. Not tested on any device.

## Screenshots / Video

Not a UI change

## Breaking changes

None.

## Linked issues

None filed.
