## Summary

Five small fixes for a highlight that got lost, or needed an extra press, outside the guide itself. Each is its own commit, so any of them can be reviewed or dropped alone.

- Back from Built-in groups or Info panel parts now returns the highlight to the tile that opened it.
- The search and year boxes now take one press to reach.
- A menu with no items now highlights its close button.
- The panel now keeps trying until it has the highlight, as the other panels do.
- OK on the category you are in now goes to its first channel every time.

## PR type

- [ ] Reproducible bug fix
- [x] UI glitch/bug fix
- [ ] Behavior bug/regression fix
- [ ] Small maintenance only, with no UI or behavior change
- [ ] Docs accuracy fix
- [ ] Translation/localization only
- [ ] Approved larger or directional change

## Why

**Go back to the tile you opened.** The highlight was moved when one of these pages opened, but not when it closed.

**One stop for each text box.** The frame around each box could be highlighted too, and typing did nothing there.

**Keep the highlight in a menu with nothing to pick.** Nothing in it took the highlight, which was left behind the menu.

**Make sure the panel gets the highlight.** It tried once, 60 ms after opening, which can be too early on a slow TV.

**Go to the first channel after going round the list.** After going round the end of the list onto the first channel, that row could no longer be found.

## Issue or approval

None filed.

## Reproduction steps

Found by code reading, not reproduced on a device.

**Go back to the tile you opened**
1. Open the guide's display panel and choose Info panel parts.
2. Press Back.
3. Nothing in the panel is highlighted.

**One stop for each text box**
1. Open Fix match from a show's menu in the guide.
2. Move between the search and year boxes.
3. Each one takes two presses.

**Keep the highlight in a menu with nothing to pick**
1. Use a playlist with a single category and no groups of your own.
2. Hold OK on the category and choose Copy to group.
3. Nothing in the menu is highlighted.

**Make sure the panel gets the highlight**
1. On a slow TV, open the search settings.
2. The highlight can stay on the search page behind.

**Go to the first channel after going round the list**
1. On the Channels tab, tap Down on the last channel to go round to the first.
2. Go Left to the categories and press OK on the same one.
3. The highlight stays in the categories.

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

- Only these two pages are affected.
- The outline looks the same.
- A list that is still loading moves to its first item once it arrives, as before.
- Nothing changes when the first try works.
- Nothing else about going round changes.

## Testing

Without a test of their own (compiled, and the full suite was run): go back to the tile you opened; one stop for each text box; keep the highlight in a menu with nothing to pick; make sure the panel gets the highlight; go to the first channel after going round the list. Fork CI unit tests: the only failures also show on `dev` or on unrelated branches (`GuideCountryTagTest`, `LiveTvPlaylistStreamingTest`). CI added an argument missing on `dev` in `CalendarHomeFeedAiringTest` (#553). No device test.

## Playback devices

Not a playback change.

## Screenshots / Video

None. Not run on a device.

## Breaking changes

None.

## Linked issues

None filed.
