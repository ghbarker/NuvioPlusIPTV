TV Guide: keep the episode number when the on-screen one is only an id
## Summary

An unusable `onscreen` episode value no longer replaces a number already read from `xmltv_ns`.

## PR type

- [x] Reproducible bug fix

## Why

The id was rejected, but its empty result overwrote "S2 E5", so the guide showed no number and series recording could not spot repeats.

## Issue or approval

No linked issue: none filed.

## Reproduction steps

Found by code reading, not reproduced on a device.

1. Use a guide with `episode-num` `xmltv_ns` `1.4.` followed by `onscreen` `EP012345678`.
2. Load it: the programme has no episode number.

## UI / behavior impact

- [x] No UI change
- [x] Behavior changed only to fix a documented bug/regression

Old: number lost. New: "S2 E5" kept. A usable `onscreen` label still wins. Already stored guides change when next parsed.

## Policy check

- [ ] I have read and understood `CONTRIBUTING.md`.
- [x] This PR fits an accepted contribution category.
- [x] Any feature, larger change, dependency addition, or architecture change has explicit maintainer approval.
- [x] This PR is focused on one problem or approved request.
- [x] This PR does not bundle unrelated refactors, cleanups, formatting, or drive-by changes.
- [ ] This PR includes a linked issue, reproduction steps, and testing notes if it is a bug fix.
- [x] I listed the testing performed below.
- [x] If this PR changes playback, a device-specific fix is gated to the affected devices, or a change for all devices was tested on at least two devices with different SoCs.

## Scope boundaries

Only that assignment in `XmltvParser`.

## Testing

Added a case to `XmltvParserDocumentTest`. Not tried on a device.

CI on my fork ran `:app:testFullDebugUnitTest` for this branch: it compiled; 6554 tests ran and 1 failed (HomeStartupReviewFixesTest > an empty first catalog result does not count as first content in Modern or Grid). These are outside this change: the same tests or test classes also fail on unrelated branches or on unchanged `dev`, apparently intermittently.

## Playback devices

Not a playback change.

## Screenshots / Video

Not a UI change.

## Breaking changes

None.

## Linked issues

None filed.
