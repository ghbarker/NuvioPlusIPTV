# Music and NuTube choices missing from Android TV backups

On the Android TV development branch at 7e76e57bb, Music and NuTube keep playback and display preferences in separate per-profile stores. Profiles & Sync lists the existing master switches but omits these stores. This leaves a gap in [per-setting sync and profile sharing](https://github.com/homelessbrian/NuvioPlusIPTV/blob/7e76e57bbfda0ccaa62f39b1bbec2fdd45ff986b/README.md#L216).

1. Change Music audio quality to Low and enable Hide Shorts in NuTube.
2. Open Settings → Account → Profiles & Sync → Choices for each setting. Look for either preference.
3. Save a .nptv file, change those two preferences, then restore the file.

Expected both preferences to be selectable and restored. Neither has a field in the previous settings catalog, so neither is included in the file. The omission is deterministic and independent of the playlist.

## Android TV comparison

These are isolated Compose test captures on API 36, using the catalog, sorting and labels from each revision. The test starts at On Demand, uses simplified row styling and default values, and shows one expanded group at a time. It does not use a live account.

[Before](before.png) · [After](after.png) · [Music](music.png) · [NuTube](nutube.png)

The candidate passed 54 JVM tests, including a .nptv encode/decode round trip. Four emulator checks cover the settings list and labels. A two-device account sync and a physical TV file restore still need verification.
