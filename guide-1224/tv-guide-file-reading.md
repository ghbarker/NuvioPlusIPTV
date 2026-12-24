## Summary

Three fixes to how guide files are read, all in `XmltvParser.kt`. Each is its own commit, so any of them can be reviewed or dropped alone.

- Channels an XMLTV file lists after its first programme are now matched as they are read, so their shows are kept.
- Offsets such as `+05:30` now keep their minutes.
- A programme without a stop time now runs until the channel's next one.

## PR type

- [ ] Reproducible bug fix
- [ ] UI glitch/bug fix
- [x] Behavior bug/regression fix
- [ ] Small maintenance only, with no UI or behavior change
- [ ] Docs accuracy fix
- [ ] Translation/localization only
- [ ] Approved larger or directional change

## Why

**Keep shows of channels listed after a file's first show.** The channels to keep were chosen when the first programme was reached. Files that list each channel just before its own shows lost all but the first.

**Read time offsets written with a colon.** The colon was read as the first digit of the minutes, which made them zero.

**Keep shows that have no end time.** XMLTV allows leaving the stop time out. Such programmes were dropped.

## Issue or approval

None filed.

## Reproduction steps

Found by code reading, not reproduced on a device.

**Keep shows of channels listed after a file's first show**
1. Use an XMLTV file that alternates channels with their programmes.
2. Update the guide.
3. Only the channels listed before the first programme get listings.

**Read time offsets written with a colon**
1. Use an XMLTV file with times like `20260714200000 +05:30`.
2. Update the guide.
3. Its shows are 30 minutes off.

**Keep shows that have no end time**
1. Use an XMLTV file whose programmes have only a start.
2. Update the guide.
3. The channels have no listings.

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

- Files with all channels at the top are read as before.
- Offsets without a colon are read as before.
- Programmes with a stop time are read as before.

## Testing

New tests: `GuideRefreshRepositoryTest` (1 new test); `XmltvParserTimeTest` (1 new test); `XmltvParserDocumentTest` (new tests). Fork CI unit tests: the only failures also show on `dev` or on unrelated branches (`GuideCountryTagTest`, `HomeStartupReviewFixesTest`, `LiveTvPlaylistStreamingTest`). CI added an argument missing on `dev` in `CalendarHomeFeedAiringTest` (#553). The new tests passed. No device test.

## Playback devices

Not a playback change.

## Screenshots / Video

Not a UI change.

## Breaking changes

None.

## Linked issues

None filed.
