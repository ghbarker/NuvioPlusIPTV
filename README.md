# Modern Guide startup and first Down press

19 December 2026 · Android TV

The reference is homelessbrian/NuvioPlusIPTV dev at `308cbb83c`. The combined build includes the startup fix at `f2a425931` (including #405) plus #406, #407 and #408. Both full builds used the embedded Android compilation profile. These measurements include the other Guide changes.

## Matched comparison

| Measurement | Dev median | Candidate median | Target | Runs meeting target |
| --- | --- | --- | --- | --- |
| First channel (ms) | 3611 | 3012 | < 5000 | 3/3 |
| First three (ms) | 3639 | 3030 |  |  |
| First listing (ms) | 3749 | 3144 |  |  |
| Down to row 2 (ms) | 5579 | 3386 | < 5000 | 3/3 |
| Down presses | 2 | 1 | 1 | 3/3 |
| Restart (ms) | 3548 | 1822 | < 3000 | 3/3 |
| Home return (ms) | 133 | 128 | < 300 | 3/3 |
| Peak RSS (MiB) | 443.92 | 435.71 | < 450 | 3/3 |
| PSS at 30 s (MiB) | 316.75 | 313.15 |  |  |
| CPU time near 5 s (s) | 3.94 | 3.02 |  |  |
| CPU time at 30 s (s) | 5.33 | 5.74 |  |  |

## Individual runs

| Run | First channel (ms) | First three (ms) | First listing (ms) | Down to row 2 (ms) | Down presses | Restart (ms) | Home return (ms) | Peak RSS (MiB) | PSS at 30 s (MiB) | CPU time near 5 s (s) | CPU time at 30 s (s) |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| ref1 | 3659 | 3688 | 3785 | 5579 | 2 | 3524 | 133 | 431.66 | 322.53 | 4.1 | 5.58 |
| ref2 | 3494 | 3512 | 3622 | 5462 | 2 | 3666 | 378 | 482.47 | 316.41 | 3.87 | 5.19 |
| ref3 | 3611 | 3639 | 3749 | 5672 | 2 | 3548 | 130 | 443.92 | 316.75 | 3.94 | 5.33 |
| fixed5a | 3012 | 3030 | 3144 | 3386 | 1 | 1831 | 115 | 423.8 | 310.2 | 3.02 | 5.74 |
| fixed5b | 3095 | 3105 | 3175 | 3402 | 1 | 1707 | 223 | 435.71 | 317.88 | 3.2 | 5.75 |
| fixed5c | 2144 | 2156 | 2258 | 2503 | 1 | 1822 | 128 | 448.46 | 313.15 | 3.0 | 5.53 |

## Method

- Headless Android TV emulator, API 36, two virtual CPUs, 1,536 MiB configured RAM, 384 MiB large heap. The emulator was restarted with the same hardware configuration between the reference and the final build. Guest networking was disabled. No user session, VPN traffic or profile sync.
- The same 29 Guide and display preferences were used throughout. Forced Live TV as the start page with no autoplay. The channel data and programmes are synthetic. This is an offline startup test with 61,797 saved feeds and 297,474 programme entries. It excludes playlist downloads and provider playback.
- Every run starts from an identical seeded app data archive. Cold starts include launching the process, with saved channels and guide but no opening snapshot. Restart means a new process with the saved opening snapshot. Home return means switching back from Home without restarting.
- The probe uses the Android uptime clock while scanning the accessibility tree to detect the first channel. This measurement can differ from the first rendered frame or the end of an animation. It sends Down when three rows are reported, verifies the second channel by its identity and retries after 1.4 seconds if necessary. A second press means the first move was not observed before the retry. The retry interval is included in the movement time.
- Memory and CPU are measured in a separate launch without UI automation. Peak resident memory is the kernel VmHWM through 30 seconds. PSS is sampled once at the end. CPU time is process user plus system time at 100 clock ticks per second. The shorter sample covers the initial launch window. The longer sample includes the delayed update check.
- Results are snapshots from an emulator and are sensitive to scheduling. A median is not a worst-case bound. All examples below use synthetic channels.

## Additional focus check

These screenshots show where focus finally settled on a separate restart with saved Guide rows. The input traces show how many presses were necessary to reach the same channel.

| Before · two presses | After · one press |
| --- | --- |
| ![Focus after the second press](before.png) | ![Focus after the first press](after.png) |
| [Before trace](before.txt) | [After trace](after.txt) |

On dev the first press left row 1 selected. The probe retried and reached row 2. The updated build reached row 2 with one press, stayed there as listings settled, then reached row 5 with another three presses.
