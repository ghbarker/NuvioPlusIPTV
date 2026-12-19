# Modern Guide title updates during rapid scrolling

19 December 2026 · Android TV · cc9efd095 compared with e7e0457b3

Single presses and reversals show the selection immediately. Taps in the same direction within 170 ms defer the panel until there is a pause. During a hold the panel follows on key-up. If the selection stops moving, a 375 ms fallback covers the edge of the Guide or a lost key-up. All paging and actions still use the highlighted programme.

## Method

Two-core 1,536 MiB Android TV emulator, API 36, 1920 × 1080, offline. Both versions used the same incremental TV QA build with the Guide UI classes replaced. A synthetic 61,797-channel fixture supplied deterministic programme titles and times. Preview playback and refresh were off. No streaming was measured.

* 6 hours of history, two days ahead, 15-minute programmes. Start on channel 2 at slot 72 and go back 23 programmes.
* 72 hours of history, three days ahead, 60-minute programmes. Start at the same position and go back 71 programmes.

For each run hold Left from the current show. Send the first repeat after 480 ms, then repeat every 308 ms. Back returns to the current show. The direct tests measure Android frame stats without UI polling during the walk. Check the selected title after each walk.

## Frame timing

Before and After each use three runs with a fresh fixture per build. Control reinstalls the earlier build over the same fixture to check for drift. Times are in milliseconds. The slow UI column counts frames that Android attributed to a slow UI thread. The last column sums Android's late frames over all frames for each group. Counts can vary with how often the UI redraws.

| Hours | Version | p95 | p99 | Slow UI | Late frames |
| ---: | --- | --- | --- | --- | --- |
| 6 | Before | 69 / 53 / 61 | 109 / 85 / 117 | 19 / 15 / 20 | 105/291 (36.1%) |
| 6 | After | 61 / 48 / 46 | 97 / 73 / 69 | 11 / 10 / 10 | 93/296 (31.4%) |
| 6 | Control | 105 / 65 | 129 / 113 | 35 / 17 | 87/162 (53.7%) |
| 72 | Before | 73 / 46 / 32 | 113 / 61 / 34 | 127 / 95 / 85 | 435/665 (65.4%) |
| 72 | After | 48 / 34 / 53 | 65 / 42 / 101 | 100 / 87 / 91 | 409/660 (62.0%) |
| 72 | Control | 34 / 53 | 65 / 93 | 94 / 99 | 284/451 (63.0%) |

## Remote checks

These separate walks use Android accessibility queries. Times include the polling and tree traversal overhead. Each single tap alternates between Right and Left every 520 ms. During a hold, read the actual focused cell independently of the panel. The title count is the number of distinct titles observed during movement. The last two columns compare the final title slot with the final focused cell. The burst is nine quick taps of Right at 112 ms intervals.

| Hours | Version | Correct single taps | Tap title p50 / p95 (ms) | Correct held steps | Focus p50 / p95 (ms) | Titles during hold | Hold title / cell | Burst title / cell |
| ---: | --- | ---: | --- | ---: | --- | ---: | --- | --- |
| 6 | Before | 14/14 | 85 / 95 | 23/23 | 124 / 159 | 23 | 49/49 | 81/81 |
| 6 | After | 14/14 | 83.5 / 105 | 23/23 | 128 / 172 | 1 | 49/49 | 81/81 |
| 72 | Before | 14/14 | 78.5 / 168 | 71/71 | 76 / 106 | 71 | 1/1 | 81/81 |
| 72 | After | 14/14 | 81 / 161 | 71/71 | 83 / 117 | 1 | 1/1 | 81/81 |

These small samples share a busy host. The runs describe the local emulator, and the differences between runs make the exact timing gain uncertain. Single taps use the current selection directly with no added timer. The panel can keep showing the last settled programme throughout a continuous hold.

## Direction changes and release

After reinstalling the updated build, start each check on channel 2, slot 72 in the 72-hour fixture. Sample the header separately from the cell and check both again after settling.

* Hold Left for three steps and release. The panel caught up to slot 69 on release. Repeat while withholding the release event. The panel still reached slot 69 while the key was down.
* Tap Right six times quickly. The final cell and title both showed slot 78. A gap longer than 170 ms between taps allowed an intermediate update.
* Tap Right five times, then Left once. The reversal showed slot 76 on the first sample and stayed there.
* Tap Down five times. The first tap showed channel 3 and the panel settled on channel 7, slot 72 with the cursor.

In the separate 23- and 71-step walks above the updated title was observed 65 and 44 ms after key-up. Reducing intermediate title changes helped the short test most. The long test still missed frame deadlines, and its frame times overlapped with the control. The separate polling runs measured slightly slower median focus times on the updated version.
