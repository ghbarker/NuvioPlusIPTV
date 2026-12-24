## Summary

Four small fixes to where the highlight goes in the guide. Each is its own commit, so any of them can be reviewed or dropped alone.

- The highlight now goes back to the guide's group list after hiding or deleting a group, and after closing Search or a PIN prompt opened from the list.
- Searching again from search results now puts the highlight on the first new result.
- Opening the group list now works the first time when the group on screen is in a folded playlist.
- Browsing by channel name, Right now reaches the shows on every day.
- Going round from the last channel to the first, or back, now stays at the time you are on.

## PR type

- [ ] Reproducible bug fix
- [x] UI glitch/bug fix
- [ ] Behavior bug/regression fix
- [ ] Small maintenance only, with no UI or behavior change
- [ ] Docs accuracy fix
- [ ] Translation/localization only
- [ ] Approved larger or directional change

## Why

**Keep the highlight after a menu or prompt from the group list closes.** Each of these hands the highlight back to the row it was opened from, which is gone by then. The Channels tab handles this, but the guide did not.

**Open the group list when its playlist was folded.** The playlist is unfolded as the list opens, but the group was looked up in the rows from before that. In a long playlist its row was then not on screen, so the list closed again.

**Reach the shows from a channel name on other days.** It always aimed at the show on now, which is not on another day's page, so nothing happened.

**Keep the time when going round the end of the list.** It jumped back to now, unlike every other Up and Down. It could also crash when browsing by channel name if the list got shorter while the key was down.

## Issue or approval

None filed.

## Reproduction steps

Found by code reading, not reproduced on a device.

**Keep the highlight after a menu or prompt from the group list closes**
1. In the guide, open the groups and hold OK on one.
2. Hide or delete it. Or open Search from the list and press Back.
3. Nothing is highlighted, or a button somewhere else is.

**Open the group list when its playlist was folded**
1. Group categories by playlist, and pick a group far down a long playlist.
2. Fold that playlist.
3. In the guide, tap Left. The list opens and shuts.

**Reach the shows from a channel name on other days**
1. Turn on Browse by channel name.
2. Pick an earlier day in the guide and move to a channel's name.
3. Press Right.

**Keep the time when going round the end of the list**
1. In the guide, move to a show this evening.
2. Go to the last channel and tap Down.
3. The guide jumps back to now.

## UI / behavior impact

- [ ] No UI change
- [x] No behavior change
- [x] UI changed only to fix a documented glitch/bug
- [ ] Behavior changed only to fix a documented bug/regression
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

- Nothing changes when the row is still there.
- Nothing changes for playlists that are not folded.
- Today it still goes to the show on now.
- It now uses the same code as Page Up and Page Down.

## Testing

Without a test of their own (compiled, and the full suite was run): keep the highlight after a menu or prompt from the group list closes; open the group list when its playlist was folded; reach the shows from a channel name on other days; keep the time when going round the end of the list. Fork CI unit tests: the only failures also show on `dev` or on unrelated branches (`GuideCountryTagTest`, `LiveTvPlaylistStreamingTest`). CI added an argument missing on `dev` in `CalendarHomeFeedAiringTest` (#553). No device test.

## Playback devices

Not a playback change.

## Screenshots / Video

None. Not run on a device.

## Breaking changes

None.

## Linked issues

None filed.
