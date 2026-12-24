## Summary

Three fixes to On Demand title pages: two crashes and a loading message that never ended.

## PR type

- [x] Reproducible bug fix
- [ ] UI glitch/bug fix
- [ ] Behavior bug/regression fix
- [ ] Small maintenance only, with no UI or behavior change
- [ ] Docs accuracy fix
- [ ] Translation/localization only
- [ ] Approved larger or directional change

## Why

- A portal that fails while a title is being opened crashed the app, from the details page and from Continue Watching.
- A playlist that lists an episode twice, or two files with the same number, crashed the episode list (duplicate list key).
- When the provider gave nothing, "Loading details…" stayed on screen for good.

## Issue or approval

No linked issue: found by reading the On Demand code and reproduced with unit tests.

## Reproduction steps

1. Add a Stalker portal playlist, open a series from On Demand while the portal is unreachable and nothing is cached: the app closes.
2. Add an M3U playlist with the same /series/ episode line twice, open the series: the app closes.
3. Open a series on an Xtream login whose get_series_info request fails: the page says it is loading forever.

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
- [x] Any feature, larger change, dependency addition, or architecture change has explicit maintainer approval.
- [ ] This PR is focused on one problem or approved request.
- [x] This PR does not bundle unrelated refactors, cleanups, formatting, or drive-by changes.
- [x] This PR includes a linked issue, reproduction steps, and testing notes if it is a bug fix.
- [x] I listed the testing performed below.
- [x] If this PR changes playback, a device-specific fix is gated to the affected devices, or a change for all devices was tested on at least two devices with different SoCs.

## Scope boundaries

No new strings. The episode list's look is unchanged. Exact duplicate episodes are now shown once.

## Testing

Full debug unit tests on CI: 6678 tests, 0 failed. The new tests for the portal error and the duplicate episode failed before the fix. The loading message change is not covered by a test. Not run on a device.

## Playback devices

Not a playback change.

## Screenshots / Video

No new controls or layout. A title the provider gave nothing for now shows the existing "no episodes" text for a series, or no description for a movie, instead of the loading line.

## Breaking changes

None.

## Linked issues

No linked issue.
