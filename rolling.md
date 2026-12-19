# Modern Guide paging in both directions

Android TV · 19 December 2026 · 809fe3320 compared with 0df26eafb

## What changed

While browsing older shows, the grid could shift before the newly requested programmes arrived. This meant extra layout work at a page change. A held Left now starts a speculative read between steps, retaining the current grid until the incoming page is ready. The ruler reuses the time labels near the viewport. The first tap, title pacing and remote repeat interval are unchanged.

After the opening window, regular pages cover 16 hours with eight hours of overlap. The first catch-up request still reaches back up to six hours. On the low-memory tier the Modern Guide reuses shared coverage, reads only the missing hours when possible and releases the far end of the browsed rows. Now and Next, pinned schedule or catch-up ranges and shows crossing the boundary stay available. If coverage changes during a partial read, the repository can retry the full page. This changes the working set in memory and leaves the saved guide intact.

## Emulator comparison

Two virtual CPUs, 1,536 MiB RAM, Android TV API 36, 1920 × 1080. The 192 MiB standard and 384 MiB large heap limits both fall below the app's 512 MiB threshold. Offline debug QA APK with incremental Kotlin and Compose builds of the affected classes. The candidate also includes the merge of dev at 7e76e57bb. Both versions used the same local channel and programme fixtures. The tests excluded preview playback, provider refresh and cloud sync.

The saved list contained 61,797 synthetic channels. The viewport read covered 40 rows with deterministic listings. Tests started on channel 2 at programme 72, on Sunday afternoon in New York.

- Six hours of history, two days ahead and 15-minute shows. Hold Left for 23 moves to programme 49.
- Stress case with 72 hours of history, three days ahead and hourly shows. Hold Left for 71 moves to programme 1.
- Three walks for each combination. Each began with a fresh Android frame counter, one Left press, a 480 ms delay then 308 ms between repeats. Check the final selection, press Back and check programme 72. No UI polling during frame timing. The long walk ran before then after. The shorter walk ran after then before.

Frame p95 and p99 are in ms for passes 1, 2 and 3. Slow UI and late frames use Android's totals. The last two columns use only the repeats held in the detailed frame history.

| Hours | Build | Frame p95 | Frame p99 | Slow UI | Late frames | Median UI per full shift | Mean UI per sampled repeat |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 72 | Before | 53 / 38 / 36 | 93 / 48 / 48 | 193 | 353/673 (52.5%) | 35.5 ms | 14.5 ms |
| 72 | After | 38 / 32 / 32 | 48 / 34 / 34 | 150 | 311/628 (49.5%) | 19.8 ms | 11.7 ms |
| 6 | Before | 61 / 32 / 34 | 81 / 73 / 53 | 17 | 85/286 (29.7%) | — | 11.7 ms |
| 6 | After | 46 / 42 / 34 | 150 / 73 / 57 | 18 | 85/291 (29.2%) | — | 12.3 ms |

Each sampled repeat sums the main-thread time from HandleInputStart through SyncQueued across frames that began in the following 300 ms. It can cover several frames. This measures UI work, and cannot establish input latency, time to display or memory in bytes. The 72-hour walks use repeat indices 28–70 and the six-hour walks use 1–22. Full shifts compare the four regular eight-hour transitions per long pass, at indices 35, 43, 51, 59 before and 37, 45, 53, 61 after. The short walk fits inside the first archive read.

[Frame totals by pass](rolling-frames.csv) · [Individual sampled repeats](rolling-steps.csv)

### Interpreting the results

The median main-thread work across 12 full shifts fell 44% and the median frame p95 moved from 38 to 32 ms on the long walk. On the six-hour fixture each version had 85 late frames, while the median p95 moved from 34 to 42 ms and the median p99 stayed at 73 ms. Repeat 1, the first catch-up move, remained the most expensive part of the short walk. It took 146, 83 and 59 ms of UI work before and 165, 83 and 62 ms after. Cold and warm runs can differ substantially.

## Repeated six-hour walks

For a separate check, the earlier build stayed open after the navigation checks for three more walks. The candidate was reinstalled and then ran two sets of three. Finally the earlier build was reinstalled for three more walks. This series had a different warm-up history and varying host load. The first walk after accessibility checks rendered only 53 frames on the earlier build. During the candidate relaunch, reading the saved listings took 2,416 ms compared with 228 ms in the first series.

| Series | Frame p95 | Frame p99 | Slow UI | Late frames |
| --- | --- | --- | --- | --- |
| Before, continued | 44 / 44 / 44 | 89 / 53 / 77 | 19 | 34 / 29 / 31 of 53 / 97 / 98 |
| After, first three | 77 / 69 / 97 | 150 / 133 / 150 | 47 | 32 / 34 / 41 of 51 / 101 / 102 |
| After, continued | 42 / 61 / 77 | 113 / 77 / 109 | 46 | 30 / 38 / 43 of 98 / 102 / 126 |
| Before, reinstalled | 133 / 44 / 57 | 150 / 65 / 81 | 32 | 33 / 28 / 33 of 55 / 102 / 101 |

The candidate showed slower frames on the short walks in this series. The first archive jump can still hitch. These measurements support reducing the work per full page change on deep walks. The six-hour results are mixed and warrant further profiling.

## Navigation checks

A separate run polled the selected cell and title through accessibility. All 14 alternating single taps per history length showed the expected selection and title. The 71-step and 23-step holds moved in order. The title caught up at release and both nine-tap bursts ended at the expected show.

The 95th percentile for observing the focused programme during held Left was 188 → 95 ms on the 71-step walk and 232 → 130 ms on the 23-step walk. These include polling overhead. One walk per configuration, with extra host delay at the start of the earlier short run.

In the hourly fixture, the cursor moved from 72 to 51, crossed midnight to 91, reversed to 79 and advanced to 88. Back returned to 72. Right, Down and Back injected during separate page changes each left the expected programme and channel selected after settling.

## Cache exercise on the host JVM

A deterministic exercise used the timeline and range cache with 40 channels, a 64-channel / 6,000 extra listing budget and two live listings per channel. It stepped from now to 72 hours ago and then forward to 60 hours ahead. At each read it checked the requested shows and live pair. The new version also had to drop unrelated hours. The exercise counts entries across all rows, including repeated reads. These are simulated cache counts, separate from the emulator frame tests.

| Programme length | Page requests before → after | Entries read before → after | Peak retained entries before → after |
| --- | --- | --- | --- |
| 60 minutes | 31 → 27 | 26,640 → 8,320 | 5,520 → 720 |
| 15 minutes | 31 → 27 | 106,560 → 33,280 | 5,840 → 2,640 |

The host suite passed all 41 checks across GuideTimelineTest, GuideRenderWindowTest, GuideRowStepsTest and GuideRangeCacheTest. This includes partial overlap, changing coverage, a programme spanning the boundary and pinned hours. An emulator with a synthetic feed and variable host load cannot predict every TV's frame times.
