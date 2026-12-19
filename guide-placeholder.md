# Exclude unscheduled event placeholders from Has listings

Android TV · comparison base `02c347cf7` on `homelessbrian/NuvioPlusIPTV` dev

An idle ESPN+ slot marked “No scheduled event” with “Waiting for the next scheduled live broadcast” counted as a real programme. Multiple empty slots remained visible under Has listings.

## Reproduction and expected result

1. Use an event feed whose guide repeats “No scheduled event” with a description over the next 24 hours.
2. Choose Look & filters → Provider listings → Has listings and wait for the scan.
3. The slot should appear under Channel name or placeholder only instead. Add a real game in the same window and verify the channel returns to Has listings.

## Regression check

All 11 GuideChannelFiltersTest cases passed on the JVM. The new test covers the reported title with details, spacing, capitalization, a trailing period, and a real game surrounded by filler. No live provider credentials or downloads used.
