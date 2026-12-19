# Keep the original Live TV group and row when using a backup

Android TV · comparison base `02c347cf7` on `homelessbrian/NuvioPlusIPTV` dev

A backup from another provider has a different channel key. Returning from full screen could take the viewer to the replacement feed’s playlist instead of the group they originally selected.

## Reproduction and expected result

1. Open a station in a custom group or Favorites with a backup from another playlist.
2. Switch to that backup in full screen, then to a second backup. Return to the guide.
3. Check the original group and row are selected. Press OK to expand the preview and verify the backup stays selected. Repeat with automatic failover.

## Regression check

34 JVM tests passed across PreviousChannelTest, GuideStationsTest, BackupChannelNameTest and GuideSearchRestoreTest. New tests cover chained backups, custom placements, Favorites, ordinary groups and invalid return targets. Compiled both TV UI paths against the app dependencies. Live-provider failover and remote navigation still need an end-to-end device check.
