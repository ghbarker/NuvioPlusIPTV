# Held Left and Right in the Modern TV Guide

Android TV API 36, two virtual CPUs, 1,536 MiB configured RAM, 1080p. Offline debug fixture with 61,797 synthetic channels, one-hour shows and a three-day archive. This is an incremental Guide comparison. The baseline uses the Guide from #425, identical to the file at 65a43fe27. Both use the same earlier debug shell and storage implementation, so these measurements isolate Guide navigation.

Start on fixture channel 2 at slot 72. Hold Left for 12 repeats at a requested interval of 100 ms. The first key-down at live waits for the repeat to distinguish a tap for groups. Both 12-repeat runs span about 1.2 seconds from the first repeat to the last. Wait for the header to settle after release. The unmodified Guide landed on slot 68. The changed Guide landed on slot 60.

| [Start](start.png) | [Before](before.png) | [After](after.png) |
| --- | --- | --- |
| ![Live slot 72](start.png) | ![Four hours earlier](before.png) | ![Twelve hours earlier](after.png) |

[Tap Left at live](tap-at-live.png) still opens groups. In past shows one tap steps by one show.

[Raw step totals and frame samples](results.csv) count the first Right key-down as a step. From live, the initial Left key-down just reserves the tap. The last four rows start within catch-up instead. Both directions then have one initial key-down, a requested 480 ms initial hold, and 11 repeats. Each round moved 69 → 57 → 69. Durations are intervals between injected events. The selected slot comes from the settled Guide header. The short Android gfxinfo samples describe these runs only. They do not measure input latency or guarantee a frame rate.
