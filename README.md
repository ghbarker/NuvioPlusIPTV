# TV cold-start loading screen

During a cold launch, the TV app could keep the launcher visible while it prepared the activity and started account sync. The request was to show the loading screen before starting that work.

## Reproduce

1. Install the control or patched TV benchmark build on the same Android TV emulator.
2. Restore the same local test checkpoint. It contains 61,797 synthetic channels and opens the app on Live TV.
3. Force-stop the app, launch it from the TV launcher, and observe when the first loading frame appears.
4. Wait for the Guide to populate, then press Home and reopen the app to check resume.

## Before and after

| Control loading screen | Patched first loading frame |
| --- | --- |
| ![Control loading screen](before.png) | ![Patched first loading frame](after.png) |

Both APKs were built from TV dev at `be835767f`. The patched APK also includes startup commit `f44a1ca0f`. The API 36 x86_64 Android TV emulator used two cores, 1.5 GiB RAM, and 1080p output. The trial restored the same checkpoint separately for each build and used a signed-out, offline fixture.

| Android-reported time to the first app frame | Control | Patched |
| --- | ---: | ---: |
| Trial 1 | 3,655 ms | 2,287 ms |
| Trial 2 | 2,543 ms | 1,376 ms |
| Trial 3 | 1,584 ms | 1,106 ms |
| Median | 2,543 ms | 1,376 ms |

The recorded patched launch queued the loading buffer at trace timestamp 88.1577 s. The deferred startup section began at 88.1723 s. This verifies the draw order independently of the timing samples.

Both builds opened the populated Guide, loaded all 61,797 saved channels, and reported Now & Next for 30,617 channels. Each resumed the existing process after returning from the launcher. The packaged pre-Android 12 launch drawable also contains the centered logo layer.

[Timing data](timings.json)
