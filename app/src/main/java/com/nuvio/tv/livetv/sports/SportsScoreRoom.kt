package com.nuvio.tv.livetv.sports

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * What the players have in the corners where scores show while you watch (scoring alerts at the top right, pinned scoreboards
 * at the top left), so the scores can stand beside it instead of on it.
 */
internal object SportsScoreRoom {
    /** Left and right edges, in pixels, of what stands on the scoring alerts' side: the game card, the game panel, a menu. */
    val alertSide = mutableStateMapOf<Any, Pair<Float, Float>>()
    /** Where the on-screen clock ends when it is in the top left corner, in pixels (0: it isn't there). */
    val clockBottom = MutableStateFlow(0)
    /** The movie player shows something of its own over the picture (its pause screen, the parental guide…). */
    val playerCovered = MutableStateFlow(false)

    /**
     * How far in from its edge a scoring alert moves, on a screen [screen] wide, to stand clear of [taken] (left and right
     * edges). It never moves so far that its own [alert] width runs off the other side. [rtl]: alerts are on the left.
     */
    fun push(taken: Collection<Pair<Float, Float>>, screen: Int, alert: Int, rtl: Boolean): Int {
        val used = if (rtl) taken.maxOfOrNull { it.second } ?: 0f else screen - (taken.minOfOrNull { it.first } ?: screen.toFloat())
        return used.toInt().coerceIn(0, (screen - alert).coerceAtLeast(0))
    }
}

/** Scoring alerts stand beside this, not on it, while it is on screen. */
@Composable
internal fun Modifier.scoringAlertsKeepClear(): Modifier {
    val key = remember { Any() }
    DisposableEffect(key) { onDispose { SportsScoreRoom.alertSide.remove(key) } }
    return onGloballyPositioned {
        val left = it.positionInWindow().x
        SportsScoreRoom.alertSide[key] = left to left + it.size.width
    }
}

/** The movie player's hook: pinned scoreboards are out of the way while [covered]. */
@Composable
fun HidePinnedScores(covered: Boolean) {
    DisposableEffect(covered) {
        SportsScoreRoom.playerCovered.value = covered
        onDispose { SportsScoreRoom.playerCovered.value = false }
    }
}
