# Bug report — Live TV opens an empty Search group after restart

With the Guide set to open on the last group, the first channel watched from search can leave the Guide on an empty Search category. The playlist remains available. Expected behavior is to open a normal group when there is no query.

## Reproduction

1. Start with a playlist and no previously watched group. Open Live TV and search for a programme. The fixture query was MotoGP.
2. Play the first match. Go to Home, stop the app, relaunch and open Live TV.
3. In Channels, compare the selected group with the count for All channels. Go to Home and back without picking a new group.

## Before

![Guide after cold start](before.png)

![Search is selected with zero results even though All channels has 54073](groups.png)

![The stale selection survives Home and back](return.png)

## Same app data after the update

![Guide immediately after updating in place](updated.png)

![Guide after repeating the search, playback and restart](after.png)

![All channels is selected after the restart](restored.png)

![All channels is still selected after Home and back](home.png)

## Test conditions

Android TV emulator, API 36 x86_64, two virtual CPUs and 1.5 GiB RAM. Synthetic local feed. Paired fullRelease test builds with minification off, including the same Guide toolbar and Back fixes in each. Only the search restoration patch differs. Returning through Home alone preserved a valid active query both before and after the change. No physical hardware tested.
