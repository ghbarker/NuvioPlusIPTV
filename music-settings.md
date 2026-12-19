# Fix TV Music settings crashing before the first Music visit

Android TV · comparison base `02c347cf7` on `homelessbrian/NuvioPlusIPTV` dev

Turning on Music in Settings immediately composed the options and accessed the global Music runtime. On a cold profile that threw `IllegalStateException: Music is closed` in `MusicSettingsBody`. Reported on Amazon AFTR, Android 9, TV test build 507781.

## Reproduction and expected result

1. Start the app with Music disabled and do not visit the Music tab.
2. Enable Music in Settings and change audio quality.
3. Switch Music off and on, then switch profiles and return. The app should stay open and each profile should retain its own choice.

## Regression check

MusicColdSettingsTest passed on an API 36 Android TV emulator using the settings body and preference store with isolated controls and player dependencies. Covered enabling before first visit, saving a quality change, disabling and re-enabling, and profile isolation. Compiled the changed sources against the TV app dependencies. No physical Fire TV retest.
