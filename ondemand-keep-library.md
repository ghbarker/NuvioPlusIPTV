TV On Demand: keep the saved library when an update fails
## Summary

A failed Xtream On Demand update no longer deletes the saved movies, series and categories.

## PR type

- [x] Reproducible bug fix

## Why

A failed list request became an empty list, which was saved, removing every title. A reply that was not a list did the same and counted as success. A failed category request deleted all categories.

## Issue or approval

No linked issue: none filed.

## Reproduction steps

Found by code reading, not reproduced on a device.

1. Import movies from an Xtream login.
2. Make the provider unreachable (or answer 503, 429, or an account error object).
3. Run an update: On Demand is emptied.

## UI / behavior impact

- [x] No UI change
- [x] Behavior changed only to fix a documented bug/regression

Old: the saved catalog is wiped. New: it is kept, the problem is shown and the update retried later. A failed category request now fails that import. A list reply that is not a list shows the existing "Not an Xtream API response" message.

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

Stalker unchanged. A list cut off part-way is handled as before, so it can still drop titles. An M3U login that falls back to playlist entries is unchanged.

## Testing

Added `OnDemandFailedUpdateTest`. Not compiled or run: neither the app nor the unit tests. Not tried on a device.

## Playback devices

Not a playback change.

## Screenshots / Video

Not a UI change.

## Breaking changes

None.

## Linked issues

None filed.
