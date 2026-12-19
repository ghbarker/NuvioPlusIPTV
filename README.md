# TV Guide opening during refresh

December 19, 2026. The report described a blank channel list and missing programme cells when entering Live TV from the Home side menu. It also described a much quicker return after updates finished.

## What changed at the refresh boundary

The app logs the size of its published programme map at the end of matching. During the fourth visit, that count went from **0** in the control to **40** in the updated build. Both runs used a previously populated SQLite guide. This count measures the in-memory display projection. It does not count matches on disk.

The Android UI sampler did not see a fully blank grid after the first rows appeared in either run. A data publication can fall between frames or between samples. This test establishes what the repository published and does not reproduce the full reported wait.

## Setup

Isolated Android TV API 36 x86_64 emulator, two virtual CPUs, 1,536 MiB configured RAM, 384 MiB app heap. Modern Guide, Home at startup, duplicate grouping on, autoplay off, local-only fixtures with 61,797 channels across two playlists, two XMLTV file timestamps changed to force a refresh. No live providers, account or sync.

The control was a prebuilt TV test APK from the earlier Guide work. Its Guide list, repository, and grid sources match dev at 02c347cf7. The full updated emulator build uses that dev base and includes the independent Sports card colour fix. Builds differ outside the Guide and the host was also building during the control. This is a functional check, not a speed benchmark.

## Observed times in milliseconds

Times start at the side-menu action. The probe reads Android accessibility nodes, sends Down after the first three channel names appear and checks the second row in the focus or selection state. One press per visit in both runs. The matching pass took 42.8 s and 38.9 s, respectively.

| Visit | Channel before | Channel after | Listing before | Listing after | Row 2 before | Row 2 after |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| First open | 1072 | 906 | 1190 | 1075 | 1490 | 1391 |
| Return during refresh | 260 | 240 | 352 | 286 | 543 | 518 |
| Return during refresh | 159 | 130 | 254 | 235 | 496 | 481 |
| Return and wait for refresh | 196 | 126 | 330 | 210 | 660 | 446 |
| Return after refresh | 155 | 140 | 245 | 243 | 514 | 511 |
| Restart with saved rows | 474 | 323 | 768 | 490 | 768 | 891 |
| Return after restart | 124 | 169 | 226 | 259 | 468 | 488 |

## Guide on the second row

| Control | Updated |
| --- | --- |
| ![Control](before.png) | ![Updated](after.png) |
