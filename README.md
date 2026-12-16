# TV Guide keeps scrolling beyond the hidden end of a title

## Reproduce

1. Use a 1080p TV Guide with the details panel visible. Select a programme whose title extends just past the panel edge.
2. Stop pressing the remote. Observe the end of the title as soon as the last characters are revealed, then wait 12 seconds without moving focus.
3. Repeat with a narrow selected programme cell and a longer title. Move focus away during a pass and back to the first row.

The full line travels past the edge after every character has already been visible. The viewer sees the end and beginning separated by an empty gap, and the Guide keeps submitting frames until the duplicate copy reaches the original position. The expected behavior is to show the hidden suffix and let the line settle.

## Same selected programme at 3.2 seconds

[Before](before-end.png) · [After](after-end.png)

## Same selected programme at 12 seconds

[Before](before-wrap.png) · [After](after-rest.png)

The unchanged header is still moving at 12 seconds. The shorter pass has shown the suffix, held it for 2.5 seconds and returned to the start. All screenshots show synthetic data on a signed-out emulator. The clock and current-time marker reflect the individual runs.

## Measurement

Same two-core Android TV API 36 x86_64 emulator, 1.5 GiB, 1920 × 1080, software graphics. Two runs per version, ordered original / changed / changed / original. Used local unminified fullRelease test APKs with identical synthetic channel and XMLTV input and preview off. The first build used the stock marquee path. The second used the shorter scroll. Timing covers the active motion only. App CPU time includes all work in the fixed observation window, including the time after motion stops.

* Header, about 30 seconds observed. Motion fell from 25.9 s to 1.2 s. Mean app CPU time fell from 21.48 to 1.07 CPU seconds.
* Selected cell, about 13 seconds observed. Motion fell from 8.6 s to 3.8 s. Mean app CPU time fell from 7.39 to 1.91 CPU seconds.

The samples cover two specific title widths. Hardware GPU costs will vary. Rapid navigation was a separate test and showed no consistent improvement.
