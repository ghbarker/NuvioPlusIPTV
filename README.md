# Android TV guide memory and player controls

## Reproduction

1. On a TV with a 384 MiB app heap, start a fresh process with a populated local guide. Open the Modern Guide with a large group. Leave the cursor still for 55 seconds.
2. Inspect the repository's published programme map and Android process memory. Scroll down through several screens, then reverse direction.
3. Open a movie or episode in the internal player. Wait for playback, pause with the controls hidden and immediately press Right. Also try Back followed immediately by Right from the expanded More menu.
4. Return to Home and the guide. Check that visible listings are restored from the same guide generation.

The old guide fills an all-channel Now/Next map in the background even when the user stays on the first few rows. It can stay resident throughout on-demand playback. On a quick Pause → Right the seek bar can also handle Right before Play receives focus. The expected behavior is to keep the visible schedule available and navigate the transport buttons without changing the paused position.

## Guide comparison

The [numeric samples](samples.csv) compare the earlier playback branch at `04595a6e9` with `79d70f0d3`. Each ran three cold app launches in a separate offline Android TV emulator session with identical synthetic data. API 36, x86-64, two virtual CPUs, software graphics, 384 MiB app heap, 61,797 channels and 297,474 persisted listings. The guest had a populated database before launch. The first build ran first. Timing includes the screen capture interval.

| Median | Before | After |
| --- | ---: | ---: |
| Time until programme titles appeared | 16.43 s | 14.79 s |
| Keys in the published programme map at 55 s | 30,617 | 40 |
| Programme references at 55 s | 61,563 | 409 |
| Total PSS at 55 s | 378.6 MiB | 356.0 MiB |
| Java heap used at 55 s | 90.1 MiB | 70.5 MiB |
| Process CPU time by 55 s | 26.5 s | 22.0 s |
| Total PSS after 112 Down inputs | 382.4 MiB | 384.5 MiB |
| Total PSS after reversing with 40 Up inputs | 388.8 MiB | 370.8 MiB |
| Janky frames during navigation | 17.1% | 17.2% |

The revised guide held 63 keys after scrolling. Keys measure the published map, and several channels can share one programme object. Total PSS includes swap. The start time ranges overlap. The measurements show no improvement in scroll jank.

| After scrolling | Cold launch with the English filter |
| --- | --- |
| ![Focus and guide rows after scrolling](scroll.png) | ![Guide with the English filter active](english.png) |

## Internal player

The separate 15-minute local-video comparison used dev `519d331f3` with the required icon import and the earlier playback revision `094c1ce21`. Total PSS was 388.2 → 355.6 MiB at 15 minutes. Resident PSS was 229.1 → 210.9 MiB. The guide and player runs have different baselines and their savings cannot be added. The long run predates the final Back handling and cold-start changes.

| Pause → Right on dev | Pause → Right with the fix |
| --- | --- |
| ![Seek advanced ten seconds and focus ended on Play](before.png) | ![Audio has focus and the position is unchanged](after.png) |

The top-left time is burned into the synthetic clip. On the left the player position jumped ahead of the paused frame. A follow-up at `04595a6e9` also checked three Back → Right sequences from More. Each reached Audio with the position unchanged.

| Expanded More | Back → Right |
| --- | --- |
| ![Expanded controls](more.png) | ![Audio focused at the same time](back-right.png) |

These are offline emulator observations. Physical Fire TV memory, hardware decoding and the cause of any prior process exits have not been established.

