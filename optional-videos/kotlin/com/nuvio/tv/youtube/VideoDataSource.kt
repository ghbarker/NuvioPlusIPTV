/*
 * Copyright (C) 2026 ghbarker
 * Originally developed for Nuvio + IPTV
 * https://github.com/homelessbrian/NuvioPlusIPTV
 *
 * SPDX-License-Identifier: GPL-3.0-only
 */
package com.nuvio.tv.youtube

import android.net.Uri
import androidx.media3.datasource.ByteArrayDataSource
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.TransferListener
import java.io.IOException

/** Use the same source selection for previews and playback. Never forward private URIs to a network. */
@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
internal fun videoDataSource(headers: Map<String, String>): DataSource.Factory {
    val http = DefaultHttpDataSource.Factory().setDefaultRequestProperties(headers)
    return DataSource.Factory { VideoSource(http.createDataSource()) }
}

@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
internal class VideoSource(private val http: DataSource, private val allowLocalMusic: Boolean = false) : DataSource {
    private val local = ByteArrayDataSource { uri ->
        if (uri.authority != "local") throw IOException("Invalid video reference")
        YouTubeMpdServer.resolve(uri.pathSegments) ?: throw IOException("Video reference expired")
    }
    private var active: DataSource? = null

    override fun open(dataSpec: DataSpec): Long {
        check(active == null)
        val source = when (dataSpec.uri.scheme) {
            "https" -> http
            "http" -> if (allowLocalMusic) http else throw IOException("Unsupported video reference")
            "nuvio-video" -> local
            else -> throw IOException("Unsupported video reference")
        }
        ForcedForbidden.check(dataSpec)
        if (TestSwitch.on("shortlive") && dataSpec.uri.toString().contains("/hls_playlist/")) {
            val short = ShortLiveWindow.open(source, dataSpec)
            active = short
            return short.open(dataSpec)
        }
        active = source
        return source.open(dataSpec)
    }

    override fun addTransferListener(listener: TransferListener) {
        local.addTransferListener(listener)
        http.addTransferListener(listener)
    }

    override fun read(target: ByteArray, offset: Int, length: Int) =
        checkNotNull(active).read(target, offset, length)
    override fun getUri(): Uri? = active?.uri
    override fun getResponseHeaders(): Map<String, List<String>> = active?.responseHeaders.orEmpty()
    override fun close() {
        val source = active
        active = null
        source?.close()
    }
}

/** Device test build only: keeps the last 6 parts of a live playlist, like a stream without rewind. */
@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
private object ShortLiveWindow {
    fun open(source: DataSource, spec: DataSpec): DataSource {
        val body = try {
            source.open(spec)
            String(androidx.media3.datasource.DataSourceUtil.readToEnd(source), Charsets.UTF_8)
        } finally {
            source.close()
        }
        return ByteArrayDataSource(trim(body).toByteArray(Charsets.UTF_8))
    }

    private fun trim(body: String): String {
        val lines = body.lines()
        val parts = lines.indices.filter { lines[it].startsWith("#EXTINF") }
        if (parts.size <= 6) return body
        val cut = parts[parts.size - 6]
        val dropped = parts.size - 6
        val gaps = lines.subList(0, cut).count { it.trim() == "#EXT-X-DISCONTINUITY" }
        val head = lines.subList(0, parts.first()).filterNot {
            it.startsWith("#EXT-X-PROGRAM-DATE-TIME") || it.startsWith("#EXT-X-PLAYLIST-TYPE") ||
                it.trim() == "#EXT-X-DISCONTINUITY"
        }.map {
            when {
                it.startsWith("#EXT-X-MEDIA-SEQUENCE:") ->
                    "#EXT-X-MEDIA-SEQUENCE:" + (it.substringAfter(':').trim().toLong() + dropped)
                it.startsWith("#EXT-X-DISCONTINUITY-SEQUENCE:") ->
                    "#EXT-X-DISCONTINUITY-SEQUENCE:" + (it.substringAfter(':').trim().toLong() + gaps)
                else -> it
            }
        }
        android.util.Log.i("ShortLive", "kept 6 of ${parts.size} parts")
        return (head + lines.subList(cut, lines.size)).joinToString("\n")
    }
}

/** Device test build only: YouTube's first client answers 403 from 25 seconds after its first request. */
@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
private object ForcedForbidden {
    @Volatile private var firstAt = 0L
    fun check(spec: DataSpec) {
        if (!TestSwitch.on("force403")) return
        val uri = spec.uri
        if (uri.scheme != "https" || uri.host?.endsWith("googlevideo.com") != true) return
        val client = Regex("[?&/]c[=/]([A-Za-z0-9_]+)").find(uri.toString())?.groupValues?.get(1)
        val now = android.os.SystemClock.elapsedRealtime()
        if (client != "VISIONOS") { android.util.Log.i("Forced403", "request by $client allowed"); return }
        if (firstAt == 0L) firstAt = now
        if (now - firstAt < 25_000L) return
        android.util.Log.i("Forced403", "403 for $client")
        throw androidx.media3.datasource.HttpDataSource.InvalidResponseCodeException(
            403, "Forced", null, emptyMap(), spec, ByteArray(0))
    }
}

/** Device test build only: a check is on while its file is in the app's own folder. */
private object TestSwitch {
    fun on(name: String) =
        java.io.File("/sdcard/Android/data/com.nuvio.devicetest.nt4/files/$name").exists()
}
