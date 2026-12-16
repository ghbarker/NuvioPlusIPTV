# TV Guide and My Sports reports

The screenshots use a local, signed-out Android TV test fixture with synthetic channels, listings, and games. The warm Guide tests ran on an API 36 x86_64 emulator configured with two cores, 1.5 GiB of RAM, and 1080p output.

## Guide shows a blank list while opening

The report showed the Modern Guide header and clock at about 2.4 seconds, followed by the first channel rows at about 8.8 seconds. To reproduce, open Live TV from the sidebar with the Guide selected, return Home, then reopen Live TV and watch the area below the time ruler while the channel list is prepared.

The patch displays the translated loading message during channel preparation, sizes the category drawer when it opens, and starts Channels-tab logo prefetch when that tab is selected. Group counts and playlist order are collected in one pass.

The category-accounting benchmark used 61,797 synthetic channels. Its median was 4.1 ms before and 1.2 ms afterward, with matching category counts and order. Warm on-screen reopen medians were approximately 1.1 seconds before and 1.2 seconds afterward. The longer reported delay remains unreproduced on this emulator.

[Rows after the control reopened](guide-control.png) · [Rows after the patched build reopened](guide-patched.png)

## Guide filter controls can return to older choices

Open Live TV display, choose Look & filters, then press the Language or Provider listings tile repeatedly. Each press formerly advanced the choice and launched a separate write, which could race with another choice or an older settings update.

Language and Provider listings open menus of explicit choices. Filter edits are applied in order using the existing saved preferences. In the emulator, selecting Unknown language and Has listings, leaving the panel, and opening it again retained both selections.

[Language dropdown](language-dropdown.png) · [Saved choices after reopening](saved-filters.png)

## Held Up skips categories

In the Modern Guide's category drawer, move down several categories. Hold Up while the category list has focus. The reported behavior moved focus to the Guide tab before reaching the top of the categories.

The patched build moved from fixture group 007 to 005 in the Guide drawer and from group 005 to 003 in the Channels tab during the held-key checks.

[Guide drawer focus after held Up](guide-held-up.png) · [Channels-tab focus after held Up](channels-held-up.png)

## My Sports shows part of the preceding row

In My Sports, focus a game in Live and today, then move down to a card in Live & Upcoming. The previous row could leave a strip of text or artwork immediately below the spotlight while the focused row stayed farther down.

The paired captures show the original clipped strip and a complete focused row after the patch during equivalent vertical navigation with local fixture games.

[Before, preceding row peeks through](sports-before.png) · [After, one complete row is in view](sports-after.png)

## Has listings drops a custom-group copy with an assigned guide

Copy a channel into a custom group. Assign a working EPG mapping to the copy while its original channel has no listings. Select Has listings in Provider listings, then open the custom group.

The regression fixture checks both directions: a copy with listings and an original without them, and a copy with no listings whose original has them. The custom group shows the qualifying copy and its count is one. The All channels result shows the qualifying original feed. Copies with no independent guide continue to inherit their original feed's listings.
