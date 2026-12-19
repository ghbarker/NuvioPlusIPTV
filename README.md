# Modern Guide navigation across days

TV • 19 December 2026 • Changes through ghbarker/NuvioPlusIPTV@d5593413b

These screens use synthetic channels and listings. Each programme has an hourly slot number so a skipped or repeated show is easy to spot.

## Before

Guide days ahead is set to three. The test starts at 4 PM on Sunday in New York. Repeated Right presses stop on the 11 PM show although the local database has later listings for the channel.

![Before, the last visible show ends at midnight](before.png)

## After

The highlight passes midnight on the same channel. The local weekday is part of each time on the next day. The third row deliberately has no further data. The fourth row has one two-hour programme spanning midnight.

![After, the Guide passes midnight](midnight.png)

On a second fixture, Browse by channel name is enabled and the archive is limited to 24 hours. The selection moves from Sunday 4 PM to Saturday 4 PM. Ten extra repeats stay on the oldest available listing. Back returns to the current listing on the same channel.

![Yesterday with the local weekday on every tick](yesterday.png)

## Reversing at the far end

On 6a28c7d1b, after returning ten hours from Wednesday’s final partial slot, the highlight is fully on screen at 06:00. Its measured horizontal bounds were 602 to 983 pixels on this 1920-pixel display.

![Wednesday at 06:00 after reversing](reverse.png)

## Sustained Left measurements

A separate fixture has 72 hours of archived one-hour programmes. These trials used the same offline Android TV API 36 emulator, 2 virtual CPUs, 1,536 MiB configured RAM, 61,797 synthetic channels and the same saved display preferences. Preview playback was off. The before build used the existing Modern Guide and the after build loaded the freshly compiled Guide classes into the same local QA app. The initial open and a repeat after Back are shown separately.

The input harness sent Left down, began repeats after 480 ms and spaced the repeats approximately 308 ms apart. It sampled the Guide title using Android UI automation and verified focus at the end. Each run visited slots 72 through 0 in order, followed by four further repeats at the oldest listing. Time to the selected title is an observed UI automation measurement. It includes polling overhead. Android frame statistics cover the hold and settling interval.

| Run | Observed title p50 | Observed title p95 | Frame p95 | Janky frames |
| --- | ---: | ---: | ---: | ---: |
| Before, first | 75 ms | 189 ms | 85 ms | 207 / 445 (46.52%) |
| Before, repeat | 80 ms | 182 ms | 81 ms | 174 / 413 (42.13%) |
| After, first | 59 ms | 93 ms | 48 ms | 120 / 281 (42.70%) |
| After, repeat | 58.5 ms | 99 ms | 48 ms | 96 / 269 (35.69%) |

[Per-step samples](steps.csv) include the initial key and the repeats at the boundary. A blank time means the selection stayed put. The p95 title values use sorted changed titles at index floor(0.95 × sample count), starting from index zero.

Android still flagged slow frames. These two runs per version describe the fixture only. The older reported jump back to live did not recur on this baseline or the updated version.


[Follow-up on held Left, delayed input and measured frame times](scrolling.md)
[Title updates during rapid scrolling and tests of single taps](title-updates.md)

[Archive paging, frame timings and the original build reinstalled for comparison](paging.md)

[Directional paging, focus checks and cache retention on low-memory TVs](rolling.md)

[Entering catch-up and timing the first move](entry.md)
