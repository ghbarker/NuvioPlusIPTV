# Updated EPG descriptions stay stale in the TV Guide

On a saved Live TV lineup, a manual refresh reparses unchanged XMLTV files. The Guide can still show the previous description after a successful refresh when the channel, programme title and start time stay the same.

## Reproduction

1. Open a channel with a current programme and read its description. Leave the programme selected.
2. In the XMLTV source, change only that programme's description. Leave a second XMLTV source unchanged.
3. Run **Update playlists & EPG** from the TV Guide. Wait for the update to finish.
4. Inspect the description, then repeat without changing either source.

The description should match the updated XMLTV immediately. The ordinary refresh should still fetch both files, rematch channels and use stored listings when valid. **Full EPG Scan** should read both files from scratch.

## Evidence

These screenshots use synthetic channels. The test changed the description of Fixture Programme 00033 Slot 09 A from “Deterministic local guide text.” to “Deterministic local guide text. Updated fixture revision.”

Before the fix, the Guide kept the original description until the app was reopened. Both baseline runs and both runs with only the XMLTV reuse change showed the previous text after the source changed. The same programme showed the updated text after relaunch. The cache fix refreshed the selection in place, including when the change was reversed.

### Before the fix, after updating

![Old text after a successful guide refresh](before.png)

### After the fix, after updating

![New text without changing channel or reopening the Guide](after.png)

## Test environment

Locally built, minified Android TV fullRelease APKs based on dev 516667624 plus pending TV work. API 36 x86_64 emulator, two cores, 1536 MiB RAM, 1080p, software rendering. No account, real provider or private channel data. The paired test used two playlists and two XMLTV sources with 61,797 channels and 30,617 guide mappings. All mappings remained present. The test did not cover playback or physical Fire TV hardware.
