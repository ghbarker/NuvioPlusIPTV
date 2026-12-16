# Modern Guide closes its group drawer after a search

1. Open the Modern Guide with a populated playlist. From All channels, open the groups drawer and choose Search at its top.
2. Search for a current programme. In the local fixture, MotoGP returns multiple matches.
3. From a current programme in those results press Back. Wait for the focus change to settle.

Expected the drawer to open and allow choosing another group. The drawer disappears because no list item represents Search. The highlight stays on the programme.

Tested the same group-list path on an API 36 Android TV emulator, 1080p, two cores and 1.5 GiB RAM. Both captures include the same independent preview layout under review in [#383](https://github.com/homelessbrian/NuvioPlusIPTV/pull/383). The focus change alone restores the drawer.

### Before

![Back leaves focus on the programme](before.png)

### After

![Back focuses Search](after.png)

[All channels after selection](restored.png)
