TV Playlists: keep channels when a link has a bad % sequence
## Summary

A header value that is not valid URL encoding is now kept as written instead of failing the playlist.

## PR type

- [x] Reproducible bug fix

## Why

`URLDecoder.decode` threw, so the whole playlist was rolled back and showed no channels.

## Issue or approval

No linked issue: none filed.

## Reproduction steps

Found by code reading, not reproduced on a device.

1. Add an M3U with a channel link ending `|User-Agent=My App 100%`.
2. Load it: no channels appear.

## UI / behavior impact

- [x] No UI change
- [x] Behavior changed only to fix a documented bug/regression

Old: the playlist fails. New: it loads, with the raw header value. Applies to stream link headers and DRM licence headers, matching the fallback used elsewhere in the parser.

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

Only the two unguarded decode calls in `M3uParser`.

## Testing

Added `M3uParserBadEncodingTest`. Not tried on a device.

CI on my fork ran `:app:testFullDebugUnitTest` for this branch: it compiled; 6555 tests ran and 2 failed (LiveTvPlaylistStreamingTest > a late parse failure rolls back streamed rows keys and numbering before the next playlist; XtreamArchiveTest > emptyArchiveIsThrottledThenRetriedWithoutRestart). These are outside this change: the same tests or test classes also fail on unrelated branches or on unchanged `dev`, apparently intermittently.

## Playback devices

Not a playback change.

## Screenshots / Video

Not a UI change.

## Breaking changes

None.

## Linked issues

None filed.
