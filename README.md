# One press of Up can skip poster rows in a Home collection

Reported on Android TV in a collection displayed as Rows. Reproduced on TV dev at `519d331f3` with numbered local posters. Each press was one D-pad down/up pair with no repeats.

1. Open a Home collection with a dozen rows. Start on the first poster.
2. Tap Down six times. Pause between taps and let the collection scroll.
3. Tap Up three times to get to row 4. Press Up once more and wait one second.

Expected focus to move to row 3 and stay there. On the original build the highlight reached row 3, then moved to row 1 by itself. When returning from details, the saved row could make the same extra request. How far the list has scrolled and when Android prepares the nearby rows affect when it happens.

| Starting poster | Original after one Up | Fixed after one Up |
| --- | --- | --- |
| ![Row 4](start.png) | ![Row 1](before.png) | ![Row 3](after.png) |

## Measured focus changes

| Starting state | Original | Fixed |
| --- | --- | --- |
| Row 4 after a fresh visit | Row 3 after 5 ms, row 1 after 149 ms | Row 3 after 4 ms, still on row 3 at 967 ms |
| Row 6 after restoring poster 3.2 | Row 5 after 7 ms, poster 3.2 after 173 ms | Row 5 after 7 ms, still on row 5 at 962 ms |

Times are relative to each individual key injection in one paired run. Instrumentation recorded the poster focus callbacks on a two-core, 1536 MiB Android TV emulator using the app's collection rows. Poster artwork is intentionally omitted in this offline fixture.
