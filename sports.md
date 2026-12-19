# My Sports shows Full screen for an unrelated Live TV preview

**Android TV** · Modern My Sports · source baseline `02c347cf7` on dev

## Reproduce

1. Enable the Sports video window and start a regular preview from Home or the TV Guide.
2. Open My Sports while the player still has that channel. Use a station listed for a game later in the day.
3. Highlight the upcoming game.

**Before** The top area offers Full screen for the preview and can label the upcoming game Now playing. A tuned channel was enough to show the window, and the previous resolver could choose the nearest upcoming event.

**Expected** Keep the highlighted game in the spotlight. When a current listing identifies a live game, show its video controls and playing badge. Preserve controls for channels deliberately opened in Sports.

## Reproduction evidence

The isolated Android TV component test uses the same channel in all three cases. The first two captures have an upcoming event. The third has a live event and a current guide listing.

| Before | After | Live game after |
| --- | --- | --- |
| ![Upcoming game marked Now playing](before.png) | ![Upcoming game in spotlight](after.png) | ![Live game with controls](live.png) |

Android TV API 36 emulator, build from source. The comparison exercises the old and new My Sports header branches, event resolution and card composables with fixture data. The harness substitutes the stream surface, network services, theme and shared UI primitives. It checks visibility of Full screen in each state. No account data or live streams were used.

