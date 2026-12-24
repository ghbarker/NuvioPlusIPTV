## Summary

Five small fixes to what the guide shows. Each is its own commit, so any of them can be reviewed or dropped alone.

- In Nepal, the Chatham Islands and Eucla the guide's times now fall on the hour and half hour.
- Around midnight the midnight label gives way to the red clock, as the other times already do.
- The guide's CATCH-UP tag and the play bar's LIVE, NEW and CATCH-UP tags now use the app's language.
- The category is now shown as a tag or in the line below, not both.
- If a guide update replaces the show you are on, the info panel now shows the new one.

## PR type

- [ ] Reproducible bug fix
- [x] UI glitch/bug fix
- [ ] Behavior bug/regression fix
- [ ] Small maintenance only, with no UI or behavior change
- [ ] Docs accuracy fix
- [ ] Translation/localization only
- [ ] Approved larger or directional change

## Why

**Use local half hours where the clock is a quarter hour off.** Half hours were counted from UTC, which put them on :15 and :45 there, and midnight was never marked.

**Don't draw the midnight label under the clock.** The midnight label skipped the check for the clock, so the two were drawn on top of each other.

**Translate the LIVE, NEW and CATCH-UP tags.** They were written in the code in English, although translations exist and are used next to them.

**Show the category once in the info panel.** Both places added it.

**Update the info panel when its show is replaced.** The panel kept its own copy of the show until you moved.

## Issue or approval

None filed.

## Reproduction steps

Found by code reading, not reproduced on a device.

**Use local half hours where the clock is a quarter hour off**
1. Set the device's time zone to Kathmandu.
2. Open the guide.
3. The times along the top read 8:15, 8:45 and so on.

**Don't draw the midnight label under the clock**
1. Open the guide a few minutes before or after midnight.
2. The midnight label shows behind the red clock.

**Translate the LIVE, NEW and CATCH-UP tags**
1. Set the app to another language.
2. Select a channel with catch-up in the guide, or open the play bar on it.
3. The tags are in English.

**Show the category once in the info panel**
1. In the guide, move to a show that has a category.

**Update the info panel when its show is replaced**
1. Rest on a show in the guide.
2. Let an update replace it with another that starts at the same time.
3. The panel still shows the old one.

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

- Every other time zone gives the same times as before.
- The label shows again once the clock has moved past it.
- No new strings.
- With tags off, or the smaller top, it stays in the line.
- Nothing changes when the show is the same.

## Testing

New tests: `GuideTimelineTest` (1 new test); `GuideRenderWindowTest` (1 new test); `GuideRowStepsTest` (1 new test, for finding the new show only). Without a test of their own (compiled, and the full suite was run): translate the LIVE, NEW and CATCH-UP tags; show the category once in the info panel. Fork CI unit tests: the only failures also show on `dev` or on unrelated branches (`GuideCountryTagTest`, `LiveTvPlaylistStreamingTest`). CI added an argument missing on `dev` in `CalendarHomeFeedAiringTest` (#553). The new tests passed. No device test.

## Playback devices

Not a playback change.

## Screenshots / Video

None. Not run on a device.

## Breaking changes

None.

## Linked issues

None filed.
