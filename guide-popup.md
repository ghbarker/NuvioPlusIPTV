# Fix clipped focus rings and off-center labels in TV guide filters

Android TV · comparison base `02c347cf7` on `homelessbrian/NuvioPlusIPTV` dev

In the scaled TV guide, the Provider listings popup could extend past the tile. The focused label and tick sat against the top edge and the outline was cut off on the sides.

## Reproduction and expected result

1. Open the modern TV guide display settings and select Look & filters.
2. Open Provider listings with Has listings selected. Navigate through the four options.
3. Check the popup width against its tile and verify both sides of the focus ring and the vertical alignment of the label and checkmark.

## Regression check

Compiled the TV guide display code and ran the 11 guide filter tests. Captured the original and updated dropdown in an isolated API 36 Android TV Compose harness using a scaled guide and simplified surrounding TV controls. No physical TV confirmation.

## Emulator captures

The screenshots isolate the guide dropdown and value tile with a simplified focus control at 1.5× guide density inside a 2× display. These are component captures with synthetic content.

| Before | After |
| --- | --- |
| ![Before](menu-before.png) | ![After](menu-after.png) |
