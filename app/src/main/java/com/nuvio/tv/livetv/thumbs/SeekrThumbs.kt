package com.nuvio.tv.livetv.thumbs

import android.content.Context
import android.graphics.Bitmap
import android.os.SystemClock
import com.nuvio.tv.livetv.model.LiveTvLoadReport
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import tv.seekr.previews.android.Seekr
import tv.seekr.previews.android.SeekrTrack
import tv.seekr.previews.android.SeekrTrackResult
import tv.seekr.previews.core.RejectReason
import tv.seekr.previews.core.SeekrContent
import kotlin.math.abs

/**
 * Seekr's pictures for the movie or episode in the main player, used where this TV has none of its
 * own. Nothing is asked until the user seeks. Only the lookup and picture download parts of Seekr's
 * library are used: nothing is ever uploaded. Everything here runs on the main thread.
 */
object SeekrThumbs {
    /** Shorter videos (trailers, clips) carry a title's number without being that title. */
    private const val MIN_DURATION_MS = 5 * 60_000L
    /** How far from where it was fetched a picture may still be shown, while the next one loads. */
    private const val NEAR_MS = 30_000L

    private class Title(val content: SeekrContent, val durationMs: Long) {
        val name = "$content|$durationMs"
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val gate = SeekrGate { SystemClock.elapsedRealtime() }
    private val _version = MutableStateFlow(0)
    /** Goes up when a picture arrives, so the preview redraws. */
    val version: StateFlow<Int> = _version.asStateFlow()

    private var client: Seekr? = null
    private var clientKey = ""
    private var title: Title? = null
    private var track: SeekrTrack? = null
    private var lookup: Job? = null
    private var picture: Job? = null
    private var shown: Pair<Long, Bitmap>? = null
    private var wantedMs = 0L

    /** The main player is on [content] (null: nothing Seekr can know). Sends nothing by itself. */
    internal fun open(content: SeekrContent?, durationMs: Long) {
        if (content == null || durationMs < MIN_DURATION_MS) { close(); return }
        val old = title
        // The player's duration settles by a few milliseconds: still the same video.
        if (old != null && old.content == content && abs(old.durationMs - durationMs) < 2_000L) return
        close()
        title = Title(content, durationMs)
    }

    fun close() {
        lookup?.cancel()
        picture?.cancel()
        lookup = null
        picture = null
        title = null
        track = null
        shown = null
    }

    /** The user is seeking to [positionMs]. */
    fun want(context: Context, positionMs: Long) {
        val settings = SeekrSettings.load(context)
        val t = title ?: return
        if (!settings.ready) return
        wantedMs = positionMs
        if (settings.apiKey != clientKey) {
            clientKey = settings.apiKey
            client = Seekr.create(apiKey = settings.apiKey)
            gate.reset()
            lookup?.cancel()
            lookup = null
            track = null
            shown = null
        }
        val ready = track
        if (ready != null) { fetch(ready, positionMs); return }
        val seekr = client ?: return
        if (lookup?.isActive == true || !gate.mayLook(t.name)) return
        lookup = scope.launch {
            val result = try {
                seekr.lookupTrack(t.content, t.durationMs, positionMs)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                SeekrTrackResult.Unavailable
            }
            when (result) {
                is SeekrTrackResult.Found -> {
                    LiveTvLoadReport.add("Seekr: pictures found" + if (result.track.exact) "" else " (from a different length of this video)")
                    track = result.track
                    fetch(result.track, wantedMs)
                }
                SeekrTrackResult.NoPreviews -> note(t, SeekrAnswer.NO_PICTURES, "no pictures for this title")
                is SeekrTrackResult.RateLimited -> note(t, SeekrAnswer.LIMIT, "the limit for this key is used up", result.retryAfterSec)
                is SeekrTrackResult.Rejected -> when (result.reason) {
                    RejectReason.Other -> note(t, SeekrAnswer.NO_PICTURES, "the lookup was refused")
                    else -> note(t, SeekrAnswer.KEY_REFUSED, "the key was refused (${result.reason})")
                }
                SeekrTrackResult.Unavailable -> note(t, SeekrAnswer.UNREACHABLE, "couldn't be reached")
            }
        }
    }

    private fun note(t: Title, answer: SeekrAnswer, what: String, retryAfterSec: Int? = null) {
        gate.answer(t.name, answer, retryAfterSec)
        LiveTvLoadReport.add("Seekr: $what")
    }

    private fun fetch(from: SeekrTrack, positionMs: Long) {
        picture?.cancel()
        picture = scope.launch {
            try {
                var thumb = from.thumbnailFor(positionMs) ?: return@launch
                if (seekrUseNext(positionMs, thumb.cueStartMs, thumb.cueEndMs)) {
                    thumb = from.thumbnailFor(thumb.cueEndMs) ?: thumb
                }
                shown = positionMs to thumb.bitmap
                _version.value++
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
        }
    }

    /** The picture for [positionMs], or null while there is none. Never blocks. */
    fun frame(positionMs: Long): Bitmap? =
        shown?.takeIf { abs(it.first - positionMs) <= NEAR_MS }?.second
}
