package com.nuvio.tv.livetv.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import com.nuvio.tv.R
import com.nuvio.tv.livetv.model.BackupOrder
import com.nuvio.tv.livetv.model.BackupSection
import com.nuvio.tv.livetv.model.LiveChannel
import com.nuvio.tv.livetv.model.LiveTvSettings
import com.nuvio.tv.ui.screens.settings.livetvQualityHeading
import java.util.Locale

/**
 * Both backup lists (Right twice, the bar's Backups button): a game's other channels and this
 * channel's own copies together, under the headings chosen in Channel Order.
 * Headings show only when there are two or more.
 */
@Composable
internal fun rememberBackupSections(
    copies: List<LiveChannel>,
    gameChannels: List<LiveChannel>,
    settings: LiveTvSettings,
    playlistNames: Map<String, String>,
    countries: Map<String, String> = emptyMap()
): List<BackupSection> {
    val other = stringResource(R.string.livetv_backups_quality_other)
    val countryName = countryNames()
    return remember(copies, gameChannels, settings.backupGroupBy, settings.backupSourceOrder, settings.backupQualityOrder, playlistNames, other, countries, countryName) {
        val all = (gameChannels + copies).distinctBy { it.key }
        byCountry(all, copies, countries, countryName) { list ->
            BackupOrder.organize(list, settings, playlistNames) { q -> livetvQualityHeading(q, other) }
        }
    }
}

/** A country code as its name in the app's language; "" is "Unknown country". */
@Composable
internal fun countryNames(): (String) -> String {
    val unknown = stringResource(R.string.livetv_backups_country_unknown)
    val locale = androidx.compose.ui.platform.LocalConfiguration.current.locales[0]
    return remember(unknown, locale) { { code -> if (code.isEmpty()) unknown else Locale("", code).getDisplayCountry(locale) } }
}

/**
 * The first copy's country keeps the headings [organize] gives (with any game channels); each
 * other country follows under its own name, in the order the copies came. One country: as before.
 */
internal fun byCountry(
    all: List<LiveChannel>,
    copies: List<LiveChannel>,
    countries: Map<String, String>,
    countryName: (String) -> String,
    organize: (List<LiveChannel>) -> List<BackupSection>
): List<BackupSection> {
    fun countryOf(ch: LiveChannel) = countries[ch.key].orEmpty()
    val own = copies.firstOrNull()?.let(::countryOf).orEmpty()
    val abroad = copies.filter { countryOf(it) != own }
    val abroadKeys = abroad.mapTo(HashSet()) { it.key }
    val home = all.filter { it.key !in abroadKeys }
    val sections = organize(home)
    val first = if (sections.size < 2) {
        val title = if (abroad.isEmpty()) "" else countryName(own)
        listOf(BackupSection("all", title, false, sections.firstOrNull()?.channels ?: home))
    } else sections
    return first + abroad.groupBy(::countryOf).map { (code, list) ->
        val ordered = organize(list).flatMap { it.channels }
        BackupSection("c:$code", countryName(code), false, ordered.ifEmpty { list })
    }
}

/** Copies of the playing channel, marked "Same channel" when a game's other channels share the list. */
internal fun sameChannelKeys(copies: List<LiveChannel>, gameChannels: List<LiveChannel>, playingKey: String?): Set<String> =
    if (gameChannels.isEmpty()) emptySet() else copies.mapNotNullTo(HashSet()) { c -> c.key.takeIf { it != playingKey } }
