TV Live TV: continue catch-up from the same point after a network error
## Summary

When a catch-up replay that had been playing hits a network or read error, it is asked for again from the point reached, using the same path a frozen replay already uses (`onCatchupStalled`).

## PR type

- [ ] Reproducible bug fix
- [ ] UI glitch/bug fix
- [x] Behavior bug/regression fix
- [ ] Small maintenance only, with no UI or behavior change
- [ ] Docs accuracy fix
- [ ] Translation/localization only
- [ ] Approved larger or directional change

## Why

The error path set the link again (or tried the next fallback link) with no position, so the show started over.

## Issue or approval

No linked issue: none filed.

## Reproduction steps

Found by code reading, not reproduced on a device.

1. Watch a catch-up show (HLS) for a few minutes.
2. Cut the network until the player reports an error, then restore it.
3. Expected: it continues where it was. Before: it restarted.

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

Only I/O errors, only after the replay has played, at most 3 in a row (the existing count), and only with auto-reconnect on. If the replay cannot be asked for again (no screen open to do it), behavior is as before.

## Testing

Added LiveTvCatchupErrorTest. Not run on a device.

CI on my fork ran `:app:testFullDebugUnitTest` for this branch: it compiled and all unit tests passed.

## Playback devices

All devices; no decoder, renderer or buffering settings touched. Not tested on any device.

## Screenshots / Video

Not a UI change

## Breaking changes

None.

## Linked issues

None filed.
