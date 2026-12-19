# Modern Guide catch-up scrolling

Android TV · 19 December 2026 · e7e0457b3 compared with 809fe3320

## Why holding Left could still hitch

Two types of work coincided while holding Left. Moving the visible part of the row changed which cells prepared their titles. Then the Guide periodically moved the whole archive window. On the first pair of 72-hour runs, the steps where a page was due had a median 50.5 ms of main-thread frame work, against 16.0 ms for the intervening steps. These times combine multiple frames per step.

In catch-up, nearby titles now stay ready across a two-hour band. The band is aligned to the nearest half-hour slot so fractional pixel rounding at a page change doesn't invalidate it. The first archive request still goes back up to six hours. Subsequent full shifts move eight hours through the same 18-hour window, retaining ten hours of overlap. The configured history limit and channel catch-up depth still apply. The focus targets, actions and repeat interval are unchanged. Accessibility continues to expose all the titles.

## Direct frame measurements

Two virtual CPUs, 1,536 MiB RAM, Android TV API 36, 1920 × 1080. Both versions used the same offline debug QA APK with the selected Guide classes rebuilt using Kotlin and Compose. Preview playback and provider refresh were off. Local fixtures supplied 61,797 synthetic channels with predictable programme numbers on the test rows.

* 6 hours of history, two days ahead, 15-minute programmes. Start at slot 72, move back 23 entries and check slot 49.
* 72 hours of history, three days ahead, hourly programmes. Start at slot 72, move back 71 entries and check slot 1.

Each pass started on channel 2. Press Left, wait 480 ms, then repeat every 308 ms. Use Back after the walk and check the current programme. The Android frame counter was reset before each pass. No UI polling during the frame measurements. The original 72-hour build was also reinstalled before the final comparison to check how much timing varied on the host.

The frame times in ms are the two separate passes in order. Late frames and slow UI thread counts are totals from Android gfxinfo. The last three columns describe a subset of steps for which Android retained detailed frame data.

| Hours | Build | Frame p50 | Frame p95 | Frame p99 | Slow UI | Late frames | Steps | Mean UI ms | Median UI ms |
| ---: | --- | --- | --- | --- | ---: | --- | ---: | ---: | ---: |
| 6 | Before | 16 / 20 | 61 / 46 | 81 / 65 | 24 | 66/148 (44.6%) | 44 | 16.3 | 4.7 |
| 6 | After | 16 / 16 | 65 / 46 | 97 / 73 | 11 | 57/147 (38.8%) | 44 | 14.3 | 4.6 |
| 72 | Before | 26 / 30 | 46 / 65 | 48 / 81 | 201 | 301/447 (67.3%) | 86 | 23.8 | 17.5 |
| 72 | Before reinstalled | 23 / 19 | 44 / 32 | 48 / 48 | 180 | 247/420 (58.8%) | 86 | 15.5 | 11.3 |
| 72 | After | 26 / 17 | 61 / 48 | 101 / 85 | 149 | 244/444 (55.0%) | 86 | 23.7 | 15.9 |

For the step analysis, use repeats 1–22 for the shorter walks and 28–70 for the longer walks. This excludes release and uses a common stretch of Android's rolling frame history. For each repeat, sum the time from HandleInputStart to SyncQueued for frames starting in the following 300 ms. This is a proxy for UI work across several frames. It includes scheduling delays and is separate from CPU time and input latency.

[Frame counts per run](catchup-frames.csv) · [Frame work per repeat](catchup-steps.csv)

## Focus and limitations

All 28 single taps showed the selected programme. Each of the 23 and 71 held steps selected the expected show in sequence. The panel stayed steady throughout both holds, then showed the final selection 44 ms and 41 ms after release, including polling time. Both nine-tap bursts ended with the focus and title on slot 81. Back returned to the current programme on the same channel.

The focus checks use a separate UI automation pass, where accessibility exposes all titles. They verify the selected programme and the settled panel. Frame performance is measured independently above with accessibility polling off. The emulator shares its host. Differences between runs are visible even with identical code.

The new build produced fewer late frames and fewer slow UI thread frames in both walks. The 99th percentile got worse in both. On the long walk, mean UI work per sampled step was close to the first baseline and higher than the reinstalled baseline. Fewer changes of page did not make individual page changes consistently faster. A spike is still possible on the way through a long archive. These are small samples from an emulator, with variable host load.
