# My Sports leaves a strip of the previous row below the spotlight

## Reproduction

1. Open the modern My Sports screen with enough followed teams to fill several rows.
2. Move down one row from the first game. Wait for the highlight to settle.
3. Look between the spotlight and the focused row heading, then at the date and channel labels on the second row.

The preceding row's date text can remain visible below the spotlight. The second visible row loses its caption or date at the bottom of the screen. The intended two-row layout should keep both rows readable at standard sizing.

## Android TV emulator comparison

These captures use a small Compose test screen with placeholder games and a fixed spotlight. Red marks the focused card. The screen reproduces the old focus handler and exercises the revised Sports column. It isolates the layout from provider content, live scores and artwork.

At 1920 × 1080, after a single Down press the old row moved to the top and then drifted down 35 pixels. The revised heading settled at offset 0, with two 322-pixel rows. The same alignment held in the final run with Home's smooth animation enabled. The captures show the settled layout, not a measurement of frame rate.

| Before | After |
| --- | --- |
| ![Previous row date showing under the spotlight](before.png) | ![Both rows are fully visible](after.png) |

Related report and previous fix [#381](https://github.com/homelessbrian/NuvioPlusIPTV/pull/381). The two-row layout was introduced in [7b5cc8c44](https://github.com/homelessbrian/NuvioPlusIPTV/commit/7b5cc8c44062288d24eddf7de1b54901e16c5b45).
