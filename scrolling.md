# Holding Left in Modern Guide

TV · 19 December 2026 · Compare 6a28c7d1b with cc9efd095

Offline Android TV emulator running API 36 at 1920 × 1080, two virtual CPUs, 1,536 MiB of RAM. Both versions used an incremental Kotlin/Compose build in the same TV QA APK. A local synthetic fixture supplied 61,797 channels and deterministic listings. Preview playback was off.

From the current show on channel 2 at 4:12 PM, hold Left through catch-up. The first repeat comes after 480 ms, then every 308 ms. Each run uses the same remote cadence. The first measured title walk follows launch. The other three passes return to the current programme using Back.

Two checks run separately per configuration.

* The title check samples the selected header using Android UI automation with a 32 ms wait between reads, including the cost of accessibility queries. It walks to the oldest show and adds four extra repeats. The full ordered sequence is checked.
* The frame check sends D-pad events directly without polling the UI. It stops one show before the limit to exclude stationary text animation. Android gfxinfo records frame timing, then the selected title is checked. Each count covers the same number of remote steps, but the number of frames drawn can vary.

The sample size is small. The emulator shares the host with other work, so the absolute timing will vary. These are UI results and say nothing about streaming playback or provider performance.

[Title samples](focus.csv) · [Frame counts and percentiles](frames.csv)

## 6 hours of history with 15-minute shows

| Build | Run | Ordered steps | Title p50 | Title p95 | Direct frame p95 | Direct frame p99 | Direct janky / drawn |
|---|---:|---:|---:|---:|---:|---:|---:|
| Before | 1 | 24/24 | 62 ms | 92 ms | 44 ms | 81 ms | 29/93 |
| Before | 2 | 24/24 | 62 ms | 77 ms | 48 ms | 109 ms | 35/98 |
| After | 1 | 24/24 | 61 ms | 75 ms | 34 ms | 57 ms | 31/95 |
| After | 2 | 24/24 | 56.5 ms | 69 ms | 32 ms | 48 ms | 31/94 |

## 72 hours of history with 60-minute shows

| Build | Run | Ordered steps | Title p50 | Title p95 | Direct frame p95 | Direct frame p99 | Direct janky / drawn |
|---|---:|---:|---:|---:|---:|---:|---:|
| Before | 1 | 72/72 | 64 ms | 129 ms | 34 ms | 46 ms | 115/205 |
| Before | 2 | 72/72 | 61.5 ms | 112 ms | 34 ms | 38 ms | 105/201 |
| After | 1 | 72/72 | 60 ms | 78 ms | 32 ms | 34 ms | 119/214 |
| After | 2 | 72/72 | 55 ms | 67 ms | 34 ms | 46 ms | 133/217 |


## What changed

Across the two 72-show walks, the median observed update at six-hour page boundaries went from 112 and 102 ms to 55 and 54 ms. The boundary sample uses moves 3, 9, 15 and every sixth move through 69. The read window now shifts between repeats while an explicit request for missing listings can still start immediately.

All 192 observed steps on the updated build landed in order. Four extra repeats on each pass stayed at the limit. In a separate check the next key was sent about 18 ms after releasing Left at the first page boundary. Right selected the next show, Down selected the same time on the next channel, and Back returned to the current show on that channel.

The six-hour workload had lower 95th- and 99th-percentile direct frame times. The long workload showed a clearer improvement in title response than in frame time. Android flagged 220 of 406 frames (54.2%) before and 252 of 431 (58.5%) after across its two direct runs. The long walk can still stutter.

## Delayed remote input

From slot 72, hold Left. Give the second repeat a timestamp 190 ms before delivery. That makes the second and third repeats about 308 ms apart at the remote and 118 ms apart at the app. Send a fourth repeat after 60 ms. Three repeats should advance the selection. The fourth falls inside the 250 ms interval.

The earlier build stopped one step short on slot 70 in three trials. The updated build reached slot 69 in both trials with the same 72-hour fixture.

Two additional 72-hour frame runs after reinstalling the earlier build recorded 120/217 and 111/200 late frames. The 95th percentile was 34 ms in both runs. These checks are separate from the original paired table above.
