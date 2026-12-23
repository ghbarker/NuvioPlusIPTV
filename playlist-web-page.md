TV Playlists: don't save a web page over the channel list
## Summary

The Xtream `get.php` fallback and M3U links with their own user agent now refuse web pages and video replies, like other playlist downloads.

## PR type

- [x] Reproducible bug fix

## Why

Such a reply with HTTP 200 replaced the good channel file and recorded no error.

## Issue or approval

No linked issue: none filed.

## Reproduction steps

Found by code reading, not reproduced on a device.

1. Load an Xtream playlist, or an M3U link with a user agent set.
2. Have every address answer an HTML page with HTTP 200 (hotel sign-in, maintenance page).
3. Update: the playlist shows no channels.

## UI / behavior impact

- [x] No UI change
- [x] Behavior changed only to fix a documented bug/regression

Old: the page is saved. New: the saved channels are kept and the update reports an error. With a custom user agent, 403/406 now read "The link sent an error (...) instead of a channel list".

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

Uses the existing `checkPlaylist` check; no change to what it detects.

## Testing

Added `LiveTvWebPageReplyTest`. Not compiled or run: neither the app nor the unit tests. Not tried on a device.

## Playback devices

Not a playback change.

## Screenshots / Video

Not a UI change.

## Breaking changes

None.

## Linked issues

None filed.
