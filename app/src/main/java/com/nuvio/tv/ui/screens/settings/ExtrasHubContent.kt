package com.nuvio.tv.ui.screens.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.nuvio.tv.R
import com.nuvio.tv.ui.theme.NuvioTheme
import com.nuvio.vpn.android.R as VpnR

/**
 * "Live TV & extras": the one entry in Nuvio's settings menu for everything this app adds. It lists
 * plain categories; each opens one of the existing pages. Those pages keep their own
 * [SettingsCategory], so search and links from elsewhere still land on them.
 */
internal val EXTRAS_PAGES: Set<SettingsCategory> = setOf(
    SettingsCategory.SHARING, SettingsCategory.SIDE_MENU, SettingsCategory.REMOTE_BUTTONS,
    SettingsCategory.LIVE_TV, SettingsCategory.ON_DEMAND, SettingsCategory.DOWNLOADS,
    SettingsCategory.SPORTS, SettingsCategory.MUSIC, SettingsCategory.NUTUBE,
    SettingsCategory.CALENDAR, SettingsCategory.VPN,
)

/** The menu entry that is lit while this page shows. */
internal val SettingsCategory.railCategory: SettingsCategory
    get() = if (this in EXTRAS_PAGES) SettingsCategory.EXTRAS else this

/** One page a category leads to. [liveTab] and [liveSection] pick the place inside Live TV. */
internal data class ExtrasPage(
    val category: SettingsCategory,
    @StringRes val title: Int,
    val liveTab: LiveTvPage? = null,
    val liveSection: String? = null,
)

internal data class ExtrasGroup(@StringRes val title: Int, val pages: List<ExtrasPage>)

private fun liveTab(tab: LiveTvPage, @StringRes title: Int) = ExtrasPage(SettingsCategory.LIVE_TV, title, tab)

internal val EXTRAS_GROUPS: List<ExtrasGroup> = listOf(
    ExtrasGroup(R.string.extras_channels, listOf(liveTab(LiveTvPage.MAIN, R.string.extras_channels))),
    ExtrasGroup(R.string.extras_guide, listOf(liveTab(LiveTvPage.GUIDE, R.string.extras_guide))),
    ExtrasGroup(
        R.string.extras_watching, listOf(
            liveTab(LiveTvPage.PLAYBACK, R.string.extras_picture_sound),
            ExtrasPage(SettingsCategory.REMOTE_BUTTONS, R.string.remote_buttons_title),
        )
    ),
    ExtrasGroup(R.string.iptv_settings_sports, listOf(ExtrasPage(SettingsCategory.SPORTS, R.string.iptv_settings_sports))),
    ExtrasGroup(R.string.extras_movies, listOf(ExtrasPage(SettingsCategory.ON_DEMAND, R.string.extras_movies))),
    ExtrasGroup(
        R.string.extras_recordings, listOf(
            liveTab(LiveTvPage.RECORDINGS, R.string.iptv_settings_recordings),
            ExtrasPage(SettingsCategory.DOWNLOADS, R.string.dls_title),
        )
    ),
    ExtrasGroup(
        R.string.extras_media, listOf(
            ExtrasPage(SettingsCategory.MUSIC, R.string.media_music_enabled),
            ExtrasPage(SettingsCategory.NUTUBE, R.string.media_videos_enabled),
        )
    ),
    ExtrasGroup(
        R.string.extras_home, listOf(
            ExtrasPage(SettingsCategory.SIDE_MENU, R.string.iptv_settings_menu_and_features),
            ExtrasPage(SettingsCategory.CALENDAR, R.string.calendar_title),
            liveTab(LiveTvPage.INTEGRATION, R.string.extras_live_in_nuvio),
        )
    ),
    ExtrasGroup(
        R.string.extras_parental,
        listOf(ExtrasPage(SettingsCategory.LIVE_TV, R.string.extras_parental, LiveTvPage.MAIN, "parental"))
    ),
    ExtrasGroup(R.string.extras_internet, listOf(ExtrasPage(SettingsCategory.VPN, VpnR.string.vpn_profiles_title))),
    ExtrasGroup(R.string.extras_sync, listOf(ExtrasPage(SettingsCategory.SHARING, R.string.settings_sharing_title))),
)

/** The categories with only the pages this profile and build have. */
internal fun extrasGroups(available: Set<SettingsCategory>): List<ExtrasGroup> =
    EXTRAS_GROUPS.map { group -> group.copy(pages = group.pages.filter { it.category in available }) }
        .filter { it.pages.isNotEmpty() }

/** What the list remembers while one of its pages shows, so Back returns to the row it was opened from. */
internal class ExtrasHubState {
    var expanded by mutableStateOf<Int?>(null)
    var lastRow: Int = 0
}

/**
 * How to arrive at the right place inside a page: Live TV's tab, and the parental section. It reuses
 * the settings search's jump; a tab alone needs no row to land on, so it starts as already landed.
 */
internal fun ExtrasPage.jump(sectionTitle: String): SettingsSearchJump? {
    val tab = liveTab ?: return null
    val destination = SettingsSearchDestination(category, liveSection, tab)
    return if (liveSection != null) SettingsSearchJump(destination, sectionTitle)
    else SettingsSearchJump(destination, "").apply { placed = true; landed = true }
}

private data class ExtrasRow(val key: Int, @StringRes val title: Int, val page: ExtrasPage?, val group: Int, val indented: Boolean)

@Composable
internal fun ExtrasHubContent(
    state: ExtrasHubState,
    available: Set<SettingsCategory>,
    initialFocusRequester: FocusRequester?,
    onOpen: (SettingsCategory, SettingsSearchJump?) -> Unit,
) {
    val groups = extrasGroups(available)
    val parentalTitle = stringResource(R.string.iptv_settings_parental_controls)
    val rows = buildList {
        groups.forEach { group ->
            val only = group.pages.singleOrNull()
            add(ExtrasRow(group.title, group.title, only, group.title, false))
            if (only == null && state.expanded == group.title) {
                // A page can carry its category's name, so child keys are kept apart from the categories'.
                group.pages.forEach { add(ExtrasRow(-it.title, it.title, it, group.title, true)) }
            }
        }
    }
    val last = rows.indexOfFirst { it.key == state.lastRow }.coerceAtLeast(0)
    val list = rememberLazyListState(initialFirstVisibleItemIndex = remember { (last - 2).coerceAtLeast(0) })
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(NuvioTheme.spacing.md)) {
        SettingsDetailHeader(title = stringResource(R.string.extras_title), subtitle = stringResource(R.string.extras_subtitle))
        LazyColumn(
            state = list,
            modifier = Modifier.fillMaxWidth().weight(1f),
            contentPadding = PaddingValues(bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(NuvioTheme.spacing.xs),
        ) {
            itemsIndexed(rows, key = { _, row -> row.key }) { index, row ->
                val focus = if (index == last && initialFocusRequester != null) Modifier.focusRequester(initialFocusRequester) else Modifier
                SettingsActionRow(
                    title = stringResource(row.title),
                    subtitle = null,
                    modifier = focus.padding(start = if (row.indented) 32.dp else 0.dp),
                    trailingIcon = when {
                        row.page != null -> Icons.Default.ChevronRight
                        state.expanded == row.group -> Icons.Default.ExpandLess
                        else -> Icons.Default.ExpandMore
                    },
                    onClick = {
                        state.lastRow = row.key
                        val page = row.page
                        if (page != null) onOpen(page.category, page.jump(parentalTitle))
                        else state.expanded = if (state.expanded == row.group) null else row.group
                    },
                )
            }
        }
    }
}
