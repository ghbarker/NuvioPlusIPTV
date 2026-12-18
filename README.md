# Android TV DVR - closing the TV interface can interrupt recording

## Reproduction
1. Enable Full exit on close on TV. Start a live recording or wait for a scheduled recording to begin.
2. Confirm that this TV is recording, then press Back twice to confirm exit from the main screen.
3. Reopen the app after the planned end and inspect the output and duration.

In the existing exit handler, confirming a full exit unconditionally kills the process that also hosts the recording service. Expected behavior is for the UI to close while recording and any pending network copy continue. With no work pending the process should exit as usual.

## Background handoff
The existing app already uses wake-up alarms, a foreground service and a partial CPU wake lock. The start request and the actual protection can differ when the foreground start fails or the lock expires. A separate test should send the app to Home, then test standby and check the full startup report along with the recorded duration.

## Regression checks
Robolectric checks cover exit eligibility, retry after a refused start, a healthy service, a lost lock, pending network work and commercial scanning. Device standby and physical network storage still need testing.
