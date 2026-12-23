TV Live TV: show reminders as set on copied channels

## Summary

The channel menu, the show details dialog and the classic overlay's upcoming-show dialog now look a reminder up under the original channel's key, as the guide's menu does.

## PR type

- [x] Behavior bug/regression fix

## Why

Reminders are saved on the original channel. On a channel in your own group, or a copied channel, these three places compared against the copy's key, so the button still read "Remind me" and pressing it cancelled the reminder.

## Issue or approval

Issue: none filed.

## Reproduction steps

1. Add a channel to your own group.
2. In that group, set a reminder on an upcoming show.
3. Open the show again from one of those menus: it still reads "Remind me", and pressing it cancels the reminder.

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

Only the three lookups. The button now reads "Cancel reminder" in this case, using existing text.

## Testing

`:app:testFullDebugUnitTest` on GitHub Actions: the app and tests compiled; 6553 tests, 1 failed in `MusicVideoLookupTest`, which this PR does not touch, 6 skipped. Not run on a device. No unit test added: the change is three calls to the existing `ChannelPlacement.baseKeyOf` inside UI code.

## Playback devices

Not a playback change.

## Screenshots / Video

None yet; not run on a device.

## Breaking changes

None.

## Linked issues

None filed.
