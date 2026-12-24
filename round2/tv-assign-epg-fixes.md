## Summary

Two fixes to picking a guide by hand. Each is its own commit, so any of them can be reviewed or dropped alone.

- A guide picked moments before leaving Live TV is now applied.
- Moving to a channel from another playlist now shows all guides if that playlist does not use the picked one.

## PR type

- [ ] Reproducible bug fix
- [ ] UI glitch/bug fix
- [x] Behavior bug/regression fix
- [ ] Small maintenance only, with no UI or behavior change
- [ ] Docs accuracy fix
- [ ] Translation/localization only
- [ ] Approved larger or directional change

## Why

**Apply a guide picked just before Live TV closes.** The pick was saved, but the note to update the channel was made after the save, when the screen was already gone.

**Drop a guide filter the next channel doesn't use.** The pick was kept, so the list was empty while the filter read "All guides".

## Issue or approval

None filed.

## Reproduction steps

Found by code reading, not reproduced on a device.

**Apply a guide picked just before Live TV closes**
1. Assign a guide to a channel.
2. Leave Live TV at once.
3. The channel keeps its old listings until the guide is next rebuilt. The timing is narrow.

**Drop a guide filter the next channel doesn't use**
1. In Assign EPG, show channels from one guide only.
2. Go to the next channel, from a playlist that does not use that guide.
3. The list is empty.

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

- Picks made while Live TV stays open are applied as before.
- The pick applies again on the next channel that does use it.

## Testing

New tests: `AssignEpgClosingTest` (new); `EpgGuideFilterTest` (new). Fork CI unit tests: the only failures also show on `dev` or on unrelated branches (`GuideCountryTagTest`, `HomeStartupReviewFixesTest`, `LiveTvPlaylistStreamingTest`). CI added an argument missing on `dev` in `CalendarHomeFeedAiringTest` (#553). The new tests passed. No device test.

## Playback devices

Not a playback change.

## Screenshots / Video

Not a UI change.

## Breaking changes

None.

## Linked issues

None filed.
