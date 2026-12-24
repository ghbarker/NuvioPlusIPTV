## Summary

Keeps On Demand titles that a cut-off update didn't reach, and stops two cases of one title being taken for another.

## PR type

- [x] Reproducible bug fix
- [ ] UI glitch/bug fix
- [ ] Behavior bug/regression fix
- [ ] Small maintenance only, with no UI or behavior change
- [ ] Docs accuracy fix
- [ ] Translation/localization only
- [ ] Approved larger or directional change

## Why

- When the provider cut off the title list, the app asked again category by category. Every title in a category that then failed was deleted.
- A provider listing only a later season (say season 5) had its episode offered as season 1's in the source list.
- Continue Watching read a number in a title as its year, so "Blade Runner 2049" and "Blade Runner" shared one card, and removing it removed both.

## Issue or approval

No linked issue: found by reading the On Demand code and reproduced with unit tests.

## Reproduction steps

1. Have the movie list request end part-way and one get_vod_streams&category_id request fail: that category's movies are gone after the update.
2. Have a provider list only season 5 of a show, open season 1 episode 2 from your addons and look at the On Demand source: it plays season 5.
3. Watch Blade Runner from an addon and Blade Runner 2049 from On Demand: one Continue Watching card.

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
- [x] Any feature, larger change, dependency addition, or architecture change has explicit maintainer approval.
- [ ] This PR is focused on one problem or approved request.
- [x] This PR does not bundle unrelated refactors, cleanups, formatting, or drive-by changes.
- [x] This PR includes a linked issue, reproduction steps, and testing notes if it is a bug fix.
- [x] I listed the testing performed below.
- [x] If this PR changes playback, a device-specific fix is gated to the affected devices, or a change for all devices was tested on at least two devices with different SoCs.

## Scope boundaries

A complete update still removes titles the provider no longer lists. A show listed as one season numbered 0 or 1 (common for daily shows) still matches by episode number. Two films with the exact same name from different years still share a card, because the year is not saved with progress.

## Testing

Full debug unit tests on CI: 6681 tests, 0 failed. Three of the new tests failed before the fix; the other three check that existing behavior stays. Not run on a device.

## Playback devices

Not a playback change.

## Screenshots / Video

Not a UI change.

## Breaking changes

None.

## Linked issues

No linked issue.
