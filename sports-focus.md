# Keep the first Live and Today game in place on Down from Full screen

Android TV · comparison base `02c347cf7` on `homelessbrian/NuvioPlusIPTV` dev

Full screen sits above the second card. Directional focus selected that card on Down and shifted the row one position before the viewer pressed Right.

## Reproduction and expected result

1. Open My Sports with multiple Live and Today cards and focus Full screen.
2. Press Down once. The first game should remain visible and focused.
3. Move right, go up, then down again. The last chosen game should regain focus. Remove that game while outside the row and repeat to check the leading visible fallback.

## Regression check

API 36 Android TV emulator with the Compose row and simple game cards. Verified first entry, re-entry after deliberate horizontal movement and removal of the saved game. The isolated Sports suite passed all seven tests. The separate screenshot test compares the original and corrected focus order.

## Emulator captures

The screenshots isolate the row’s actual focus and scroll logic with numbered placeholder cards. These are component captures with synthetic content.

| Before | After |
| --- | --- |
| ![Before](row-before.png) | ![After](row-after.png) |
