# First held Left in the Modern Guide

TV · 19 December 2026 · 0df26eafb → 930317e27

## What changed

On a live programme with catch-up, the Guide can start preparing the previous six hours after Left has been down for 250 ms. No input waits on that timer. Releasing before the first repeat still performs the usual tap action. If the first repeat arrives early, it can request the earlier show immediately. Moving to a different selection cancels speculative work.

When the old row is too short for the new horizontal offset, the grid and ruler start the expanded page at the correct position together. The first layout uses the measured grid width minus the channel column until Android reports the new viewport width. This avoids building every title for a single frame. The previous title grouping, focus targets, paging limits, accessibility path and directional cache remain in place.

## How to read the results

- Headless Android TV API 36, two virtual CPUs, 1,536 MiB RAM, 1920 × 1080. No account, blocked networking, local listings, no live video. The two versions use the same debug APK base with incrementally compiled Kotlin and Compose classes, D8 8.13.19.
- 61,797 synthetic channels and a 40-channel Guide read window. The six-hour history has 15-minute shows, two days ahead and 23 moves back. The three-day history has hourly shows, three days ahead and separate eight-step and 71-step walks. Timing runs start at programme 72 on channel 2.
- The remote sends a key-down, waits 480 ms and repeats every 308 ms. Tests reset Android frame counters, send inputs without polling the UI and check the selection afterwards. Focus observations use separate runs.
- “Before” and “Earlier before” use 0df26eafb. “After” uses 930317e27. In each recheck I installed both builds consecutively on the same local dataset. Host contention varied substantially, including between runs on the same build. The timing walks and focus observations use separate runs.

## Entry and short walks

All times are milliseconds. The results measure UI work and frame times. The separate focus checks below measure how quickly selection was observable. UI work sums HandleInputStart to SyncQueued across frames beginning within 300 ms of a repeat. Prep sums the same work during the initial hold before repeat one (repeat zero in the CSV). Combined is the median of prep plus first move in each run. Worst later is the median of each run's most expensive subsequent repeat. Walk includes prep. For short walks, frame p95 is the median of Android's per-walk p95s. Late frames are pooled.

| Moves | Version | First move by run | First move | Prep | Combined | Worst later | Walk | Frame p95 | Late frames |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| 23 | Earlier before | 117 / 82 / 59 / 67 | 74.8 | 14.2 | 90.4 | 50.0 | 265.4 | 46 | 112/378 (29.6%) |
| 23 | Before | 247 / 128 / 415 / 162 | 204.4 | 20.2 | 214.3 | 113.6 | 583.9 | 97 | 144/406 (35.5%) |
| 23 | After | 72 / 68 | 69.9 | 112.2 | 182.1 | 64.5 | 420.9 | 83 | 94/186 (50.5%) |
| 23 | Recheck before | 164 / 116 | 140.2 | 13.0 | 153.3 | 72.1 | 428.8 | 81 | 90/180 (50.0%) |
| 23 | Recheck after | 58 / 54 | 56.0 | 87.7 | 143.7 | 53.8 | 340.0 | 59 | 56/143 (39.2%) |
| 8 | Before | 168 / 53 / 45 | 52.7 | 15.2 | 67.6 | 29.9 | 184.9 | 32 | 51/202 (25.2%) |
| 8 | After | 48 / 22 / 16 | 22.3 | 43.7 | 66.1 | 47.4 | 176.0 | 32 | 43/192 (22.4%) |
| 8 | Recheck before | 161 / 147 | 153.9 | 31.7 | 185.6 | 63.1 | 416.5 | 85 | 61/155 (39.4%) |
| 8 | Recheck after | 31 / 27 | 29.1 | 58.2 | 87.3 | 64.4 | 268.9 | 48 | 35/136 (25.7%) |

Across eight steps on the three-day setup, the first repeat accounted for less UI work in both comparisons (52.7 → 22.3 ms and 153.9 → 29.1 ms). More work happened during the hold. Counting both periods, the initial comparison was almost flat at 67.6 → 66.1 ms. The recheck was 185.6 → 87.3 ms.

For six hours of history the recheck shows 140.2 → 56.0 ms for the first move and 153.3 → 143.7 ms including preparation. Frame p95 was 81 → 59 ms. The late-frame rate was worse in the first comparison (35.5% → 50.5%) and better in the recheck (50.0% → 39.2%). One new run rendered only 52 frames. All 23 steps had frame samples in both recheck pairs. The most consistent change is when the Guide does the work, with a smaller burst on the first repeat.

## Longer walks

Android keeps a limited frame history. The detailed analysis uses repeat indices 29–70 retained by every build and the full shifts at 37, 45, 53 and 61. Frame p95, p99 and late frame counts use each entire 71-step walk. Times are milliseconds.

| Version | Passes | Median UI per full page change | Mean UI per sampled repeat | Frame p95 | Frame p99 | Late frames |
| --- | --- | --- | --- | --- | --- | --- |
| Before | 2 | 20.7 | 10.6 | 32 / 19 | 34 / 32 | 202/418 (48.3%) |
| After | 2 | 38.5 | 15.5 | 46 / 46 | 150 / 53 | 246/418 (58.9%) |
| Recheck before | 2 | 27.0 | 18.1 | 65 / 57 | 81 / 73 | 282/452 (62.4%) |
| Recheck after | 2 | 30.8 | 12.4 | 46 / 42 | 61 / 48 | 252/413 (61.0%) |

Both builds reached the earliest test programme on all four 71-step walks each. The first comparison had more late frames after the change (48.3% → 58.9%). Reinstalling both versions gave similar late-frame rates (62.4% → 61.0%) and lower frame p95s on the new version. Median work at the four full page changes increased in both comparisons. The older version alone varied from 19 to 65 ms at p95. Deep paging can still stutter and these samples cannot rule out a page-change regression.

I discarded experiments that pruned focus targets or changed the timing of later page loads. One earlier prototype stopped one show short in a long run. Only the old PR head and the final change are included in the tables.

## Remote checks

The new build passed 28 alternating taps (14 per setup) with each title correct. It moved through all 23 and 71 held steps in order. The title matched the final highlighted programme 28 ms and 35 ms after release, including observation overhead. Both nine-press bursts finished nine programmes ahead.

Both a quick tap and a 480 ms hold released without a repeat opened the same Groups menu. Right returned to the current show. With an early repeat at 140 ms, five steps landed exactly five shows earlier. On the three-day data the Guide handled crossing midnight, reversing, moving forward again and using Right, Down or Back immediately after a hold. With six hours of history, changing direction or backing out immediately after the first step worked, as did channel changes, Page Down, Page Up, rewind and fast-forward.

With six hours of history, each focus check held Left for three steps. The median time from first repeat to observed focus across five runs was 281 → 114 ms. The back-to-back recheck was 135 → 133 ms, essentially unchanged. All observed steps had the expected focus. These values include polling overhead and exclude the initial 480 ms wait for the remote to repeat. This does not establish a consistent reduction in highlight latency.

The 42 host tests passed, including replacement scroll width, fractional pixel rounding, DST, changes of direction, bounds and cache coverage.

[Android frame counts](entry-data.csv) · [UI work by repeat](entry-steps.csv) · [Focus observations](entry-focus.csv)
