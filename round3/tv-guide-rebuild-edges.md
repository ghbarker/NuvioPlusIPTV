## Summary

Three fixes for listings lost or misplaced while the guide is rebuilt. Each is its own commit, so any of them can be reviewed or dropped alone.

- The background clean-up of emptied guide channels now checks that a channel is still emptied in the same statement that deletes its listings.
- Past shows kept from an earlier read are now moved when the guide's time shift changes.
- If a guide has to be read again and that fails, its channels now use the next best guide.

## PR type

- [ ] Reproducible bug fix
- [ ] UI glitch/bug fix
- [x] Behavior bug/regression fix
- [ ] Small maintenance only, with no UI or behavior change
- [ ] Docs accuracy fix
- [ ] Translation/localization only
- [ ] Approved larger or directional change

## Why

**Don't clear a guide channel picked during the clean-up.** It made its list first and deleted later, so listings stored in between for a channel just picked in Assign EPG were deleted too.

**Move past shows when a guide's time shift changes.** They were copied over with their old times, so they no longer lined up with the rest, or with catch-up.

**Use the next best guide when one can't be read again.** They stayed matched to a guide with no stored listings, and the result was saved as up to date.

## Issue or approval

None filed.

## Reproduction steps

Found by code reading, not reproduced on a device.

**Don't clear a guide channel picked during the clean-up**
1. Have emptied guide channels waiting for the clean-up.
2. While it runs, assign one of them to a channel.
3. The new listings can disappear. The timing is narrow.

**Move past shows when a guide's time shift changes**
1. Have past shows in the guide.
2. Change that guide's time shift and update.
3. Past shows stay at their old times.

**Use the next best guide when one can't be read again**
1. Have two guides that cover the same channels.
2. Make the preferred one unreadable when it has to be read again.
3. The channels show nothing although the other guide has them.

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
- [ ] This PR is focused on one problem or approved request.
- [x] This PR does not bundle unrelated refactors, cleanups, formatting, or drive-by changes.
- [ ] This PR includes a linked issue, reproduction steps, and testing notes if it is a bug fix.
- [x] I listed the testing performed below.
- [ ] If this PR changes playback, a device-specific fix is gated to the affected devices, or a change for all devices was tested on at least two devices with different SoCs.

## Scope boundaries

- Only the clean-up's delete changes.
- Nothing changes when the shift is the same.
- Channels no other guide covers are unchanged.

## Testing

New tests: `EpgSourceWriterTest` (1 new test); `GuideRefreshRepositoryTest` (1 new test); `GuideRefreshRepositoryTest` (1 new test). Fork CI unit tests: the only failures also show on `dev` or on unrelated branches (`GuideCountryTagTest`, `LiveTvPlaylistStreamingTest`). CI added an argument missing on `dev` in `CalendarHomeFeedAiringTest` (#553). The new tests passed. No device test.

## Playback devices

Not a playback change.

## Screenshots / Video

Not a UI change.

## Breaking changes

None.

## Linked issues

None filed.
