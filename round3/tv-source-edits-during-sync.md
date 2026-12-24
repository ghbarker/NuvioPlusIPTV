## Summary

Two fixes for edits and syncs overwriting each other. Each is its own commit, so any of them can be reviewed or dropped alone.

- Adding, editing or deleting a guide now takes the same lock as other source changes.
- The playlist and guide dialogs now save their change onto the current source, not the copy from when they opened.

## PR type

- [ ] Reproducible bug fix
- [ ] UI glitch/bug fix
- [x] Behavior bug/regression fix
- [ ] Small maintenance only, with no UI or behavior change
- [ ] Docs accuracy fix
- [ ] Translation/localization only
- [ ] Approved larger or directional change

## Why

**Guide edits wait for a restore or sync replacing the lists.** Without it, a guide deleted while a sync was replacing the lists could come back.

**Don't save an old copy of a playlist or guide.** Anything a sync or update changed while the dialog was open was put back to its old value.

## Issue or approval

None filed.

## Reproduction steps

Found by code reading, not reproduced on a device.

**Guide edits wait for a restore or sync replacing the lists**
1. Start a sync or restore that includes Live TV sources.
2. Delete a guide while it runs.
3. The guide can come back. The timing is narrow.

**Don't save an old copy of a playlist or guide**
1. Open a playlist's Edit dialog.
2. Let a sync change that playlist.
3. Save. The synced change is lost.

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

- Playlist edits already did this.
- Fields you edit in the dialog still win.

## Testing

New tests: `LiveTvGuideSourceEditsTest` (new); `LatestSourceTest` (new). Fork CI unit tests: the only failures also show on `dev` or on unrelated branches (`GuideCountryTagTest`, `LiveTvPlaylistStreamingTest`). CI added an argument missing on `dev` in `CalendarHomeFeedAiringTest` (#553). The new tests passed. No device test.

## Playback devices

Not a playback change.

## Screenshots / Video

Not a UI change.

## Breaking changes

None.

## Linked issues

None filed.
