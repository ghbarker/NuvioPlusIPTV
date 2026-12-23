TV Recordings: download only the byte range for HLS byte-range pieces
## Summary

#EXT-X-BYTERANGE (also on #EXT-X-MAP) is now read and requested with a Range header. If the server sends the whole file, only the range is kept.

## PR type

- [ ] Reproducible bug fix
- [ ] UI glitch/bug fix
- [x] Behavior bug/regression fix
- [ ] Small maintenance only, with no UI or behavior change
- [ ] Docs accuracy fix
- [ ] Translation/localization only
- [ ] Approved larger or directional change

## Why

The tag was ignored, so every piece of such a playlist saved the whole file: recordings and the pause buffer repeated and grew very large.

## Issue or approval

No linked issue: none filed.

## Reproduction steps

Found by code reading, not reproduced on a device.

1. Record (or pause) an HLS channel whose pieces are byte ranges of one file.
2. Expected: each piece once. Before: the whole file per piece.
No provider using this has been confirmed.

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
- [x] This PR is focused on one problem or approved request.
- [x] This PR does not bundle unrelated refactors, cleanups, formatting, or drive-by changes.
- [ ] This PR includes a linked issue, reproduction steps, and testing notes if it is a bug fix.
- [x] I listed the testing performed below.
- [ ] If this PR changes playback, a device-specific fix is gated to the affected devices, or a change for all devices was tested on at least two devices with different SoCs.

## Scope boundaries

Playlists without the tag download as before. A server that ignores Range is still slow, as each piece reads from the file's start.

## Testing

Added HlsByteRangeTest. HlsPieces.kt, LivePlaylistWriter.kt and this test were compiled with kotlinc alone and its 3 tests passed. Not run on a device.

CI on my fork ran `:app:testFullDebugUnitTest` for this branch: it compiled and all unit tests passed.

## Playback devices

Changes what the pause buffer and recorder download for byte-range playlists only; no decoder, renderer or buffering settings touched. Not tested on any device.

## Screenshots / Video

Not a UI change

## Breaking changes

None.

## Linked issues

None filed.
