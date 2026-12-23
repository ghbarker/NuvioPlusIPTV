TV Live TV: keep caption choices when a channel is renamed
## Summary

Caption choices now move to a renamed channel, with its audio track, logo and number.

## PR type

- [x] Reproducible bug fix

## Why

`channel_captions` was missing from the list of per-channel maps moved on a rename.

## Issue or approval

No linked issue: none filed.

## Reproduction steps

Found by code reading, not reproduced on a device.

1. Pick a caption setting on a channel.
2. Have the provider rename the channel and update the playlist.
3. Play it: the caption choice is gone.

## UI / behavior impact

- [x] No UI change
- [x] Behavior changed only to fix a documented bug/regression

Old: choice lost. New: it follows the channel.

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

Choices already orphaned by an earlier rename are not recovered.

## Testing

Added `LiveTvRenamedChannelCaptionsTest`. Not tried on a device.

CI on my fork ran `:app:testFullDebugUnitTest` for this branch: it compiled and all unit tests passed.

## Playback devices

Not a playback change.

## Screenshots / Video

Not a UI change.

## Breaking changes

None.

## Linked issues

None filed.
