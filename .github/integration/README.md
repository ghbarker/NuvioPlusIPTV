# Personal integration APK

Open [Personal integration APK](https://github.com/ghbarker/NuvioPlusIPTV/actions/workflows/personal-integration.yml) on the fork. Choose **Run workflow** on `dev` to build immediately. GitHub also checks nightly at 09:17 UTC and after changes to the integration workflow or its helper files. The nightly check skips the build when the inputs match the published version.

Each build starts at [Brian’s dev branch](https://github.com/homelessbrian/NuvioPlusIPTV/tree/dev) and merges all open PRs by `ghbarker` targeting that branch, oldest first. Merged PRs arrive through upstream. Closed, unmerged PRs drop out on the next build. Commit feature work to the individual PR branches. The workflow regenerates [test/all-features](https://github.com/ghbarker/NuvioPlusIPTV/tree/test/all-features) and records the exact upstream and PR commits in `.integration-build.json`. A merge conflict, build failure or change to the inputs during the build leaves the previous published branch in place.

## Install on Android TV

Open the latest successful run that built an APK, download the **Nuvio-Integration** artifact, unzip it and sideload the APK. It appears as **Nuvio + IPTV Integration** and uses `com.nuvio.livetv.integration` with its own app data. Configure a playlist and EPG in this install to test the guide and sports changes. Newer artifacts update the integration install in place. The in-app updater is disabled for this variant. The artifact includes the source commit, PR list, SHA-256 checksum and corresponding OpenVPN 2 source and is retained for 30 days.

## Credentials

The workflow requires no user-supplied secret. GitHub supplies its job token. The build uses the project's checked-in fork testing keystore. The publication job uses repository contents write access to update the test branch. The APK is available from GitHub Actions.

The default build uses the public sports feed. Upstream's private sports feed and keyed sync use `LIVETV_APP_KEY`. TMDB lookups use `TMDB_API_KEY`, and built-in account sign-in requires a configured Supabase URL and publishable client key. This workflow embeds none of those optional credentials. The guide and Sports Hub recheck PRs can be tested with a configured provider on the TV.
