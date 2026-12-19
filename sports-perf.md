# Reduce repeated Sports Hub work during D-pad navigation

Android TV · comparison base `02c347cf7` on `homelessbrian/NuvioPlusIPTV` dev

Moving through Sports felt less responsive than Home. Even when only the highlighted game changed, the parent recomposed on each focus move. Low-memory All Events also prepared artwork for up to ten games per section.

## Reproduction and expected result

1. Populate Sports with several rows of games and show the highlight banner.
2. Move down six rows and back up six. Track parent and banner recompositions caused by selection changes.
3. Repeat horizontally. The banner should follow each selection without rebuilding the parent for that selection.

## Regression check

API 36 Android TV emulator, isolated Compose benchmark with simple cards and 50 rows of 100 games for the vertical run. Across 12 vertical moves, selection-driven parent recompositions fell from 12 to 0 and the banner updated 12 times in both runs. Horizontal moves showed the same recomposition counts. Initial cards drawn stayed at 10 vertically. Seven focused Sports tests passed. These are component counts, with no measured device FPS or RAM claim.
