## Summary

Four fixes to actions in the channel and category options. Each is its own commit, so any of them can be reviewed or dropped alone.

- "Hide group" now hides the group in its label.
- Save in a category's Manage visibility now always saves.
- Choosing + New group now goes on to the list of channels to tick.
- Change channel number now starts with the number the channel has after a move.

## PR type

- [ ] Reproducible bug fix
- [x] UI glitch/bug fix
- [x] Behavior bug/regression fix
- [ ] Small maintenance only, with no UI or behavior change
- [ ] Docs accuracy fix
- [ ] Translation/localization only
- [ ] Approved larger or directional change

## Why

**Hide the group that is named.** The label names the channel's own playlist group, but the action hid the group you were in.

**Finish saving Manage visibility when the menu closes.** The save ran inside the menu, and Save also closes the menu, which could cancel it before it was written.

**Pick the channels for a new group too.** It made the group with only the channel you started from and closed.

**Show the right number after moving a channel.** The menu stays open while you move a channel, but this box used the number from when it opened, so OK put the old one back.

## Issue or approval

None filed.

## Reproduction steps

Found by code reading, not reproduced on a device.

**Hide the group that is named**
1. In Favorites, hold OK on a channel.
2. Choose Hide group, which names the channel's playlist group.
3. Favorites is switched off instead.

**Finish saving Manage visibility when the menu closes**
1. Hold OK on a category and open Manage visibility.
2. Change something and choose Save.
3. The change can be missing. It depends on timing.

**Pick the channels for a new group too**
1. Hold OK on a channel and choose Copy several channels.
2. Choose + New group and name it.
3. The group has one channel.

**Show the right number after moving a channel**
1. Hold OK on a channel and move it up.
2. In the same menu, choose Change channel number.

## UI / behavior impact

- [ ] No UI change
- [ ] No behavior change
- [x] UI changed only to fix a documented glitch/bug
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

- In the channel's own group nothing changes.
- Back already saved, and still does.
- The group is made when the ticked channels are saved.
- Numbers typed by hand work as before.

## Testing

Without a test of their own (compiled, and the full suite was run): hide the group that is named; finish saving Manage visibility when the menu closes; pick the channels for a new group too; show the right number after moving a channel. Fork CI unit tests: the only failures also show on `dev` or on unrelated branches (`GuideCountryTagTest`, `HomeStartupReviewFixesTest`, `LiveTvPlaylistStreamingTest`). CI added an argument missing on `dev` in `CalendarHomeFeedAiringTest` (#553). No device test.

## Playback devices

Not a playback change.

## Screenshots / Video

None. Not run on a device.

## Breaking changes

None.

## Linked issues

None filed.
