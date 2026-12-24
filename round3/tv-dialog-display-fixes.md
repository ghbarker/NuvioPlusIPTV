## Summary

Five small display fixes. Each is its own commit, so any of them can be reviewed or dropped alone.

- Dialogs that do not fit now scroll.
- Program info now shows times in the format chosen for Live TV.
- Channel and Name no longer show arrows, and Left and Right do nothing on them.
- Headings are now cut only when they reach the count at the end.
- A row's flag now follows its title.

## PR type

- [ ] Reproducible bug fix
- [x] UI glitch/bug fix
- [ ] Behavior bug/regression fix
- [ ] Small maintenance only, with no UI or behavior change
- [ ] Docs accuracy fix
- [ ] Translation/localization only
- [ ] Approved larger or directional change

## Why

**Scroll dialogs that are taller than the screen.** At the Extra large interface size, Program info with a long description, and Schedule a recording on custom days, are taller than the screen, so their last buttons are cut off. This was worked out from the sizes in the code.

**Follow the 12 / 24-hour setting.** It used the device's format instead.

**Arrows only where they work.** Both used the row made for stepping through values. Channel ignored the arrows, and on Name either one opened the keyboard.

**Use the whole width for headings.** The name shared the row evenly with an empty space, so it was cut at about half the width.

**Change the flag when a row changes country.** The first flag was kept, and a new one was only loaded if there was none.

## Issue or approval

None filed.

## Reproduction steps

Found by code reading, not reproduced on a device.

**Scroll dialogs that are taller than the screen**
1. Set the interface size to Extra large.
2. Open Schedule a recording and set Repeat to custom days.

**Follow the 12 / 24-hour setting**
1. Set the guide's clock to the opposite of the device's.
2. Open Program info from the channel options.

**Arrows only where they work**
1. Open Schedule a recording.
2. Press Right on Name.
3. The keyboard opens.

**Use the whole width for headings**
1. Open the backup list of a channel whose playlist has a long name.

**Change the flag when a row changes country**
1. Rename a category from one country to another while its flag is showing.
2. The old flag stays.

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

- Dialogs that fit look the same.
- Only the time line changes.
- OK on Name still opens the keyboard.
- The add-on tag and the count stay where they were.
- The flag cache is unchanged.

## Testing

Without a test of their own (compiled, and the full suite was run): scroll dialogs that are taller than the screen; follow the 12 / 24-hour setting; arrows only where they work; use the whole width for headings; change the flag when a row changes country. Fork CI unit tests: the only failures also show on `dev` or on unrelated branches (`GuideCountryTagTest`, `HomeStartupReviewFixesTest`, `LiveTvPlaylistStreamingTest`). CI added an argument missing on `dev` in `CalendarHomeFeedAiringTest` (#553). No device test.

## Playback devices

Not a playback change.

## Screenshots / Video

None. Not run on a device.

## Breaking changes

None.

## Linked issues

None filed.
