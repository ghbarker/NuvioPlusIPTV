package com.nuvio.tv.livetv.data

import android.util.Xml
import com.nuvio.tv.livetv.model.EpgProgram
import com.nuvio.tv.livetv.model.LiveTvLoadReport
import org.xmlpull.v1.XmlPullParser
import java.io.BufferedInputStream
import java.io.File
import java.io.InputStream
import java.util.zip.GZIPInputStream

/**
 * Measuring build only: reads a downloaded guide file again, one part at a time, with nothing
 * stored. Each pass does everything the one before it does plus one part, so a part's time is the
 * difference between two passes. Run after an update, so it adds nothing to the update's own time.
 */
internal object GuideParts {
    private fun gcMs(): Long = runCatching { android.os.Debug.getRuntimeStat("art.gc.gc-time").toLong() }.getOrDefault(0L)

    private class Timed<T>(val value: T, val ms: Long, val gcMs: Long)

    private inline fun <T> timed(block: () -> T): Timed<T> {
        val gc = gcMs()
        val at = System.nanoTime()
        val value = block()
        return Timed(value, (System.nanoTime() - at) / 1_000_000, gcMs() - gc)
    }

    private fun open(file: File): InputStream {
        val input = BufferedInputStream(file.inputStream(), 64 * 1024)
        input.mark(2)
        val b1 = input.read()
        val b2 = input.read()
        input.reset()
        return if (b1 == 0x1f && b2 == 0x8b) BufferedInputStream(GZIPInputStream(input, 64 * 1024)) else input
    }

    private fun drain(input: InputStream): Long = input.use {
        val buffer = ByteArray(8 * 1024)
        var total = 0L
        while (true) {
            val read = it.read(buffer)
            if (read < 0) break
            total += read
        }
        total
    }

    /** Takes the XML apart and nothing else. Returns how many shows the file lists. */
    private fun walk(file: File): Int = open(file).use { input ->
        val parser = Xml.newPullParser()
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
        runCatching { parser.setFeature("http://xmlpull.org/v1/doc/features.html#relaxed", true) }
        parser.setInput(input, null)
        var shows = 0
        runCatching {
            var event = parser.eventType
            while (event != XmlPullParser.END_DOCUMENT) {
                if (event == XmlPullParser.START_TAG && parser.name == "programme") shows++
                event = parser.next()
            }
        }
        shows
    }

    fun run(
        name: String,
        file: File,
        windowStartMs: Long,
        windowEndMs: Long,
        wanted: Set<String>,
        tidy: (List<EpgProgram>) -> List<EpgProgram>,
    ) {
        val raw = timed { drain(file.inputStream()) }
        val unzip = timed { drain(open(file)) }
        val xml = timed { walk(file) }
        var kept = 0
        var tidyNanos = 0L
        val full = timed {
            open(file).use { input ->
                XmltvParser.parse(
                    input, windowStartMs, windowEndMs,
                    keepUnlisted = { it in wanted },
                    onPrograms = { _, shows ->
                        kept += shows.size
                        val at = System.nanoTime()
                        tidy(shows)
                        tidyNanos += System.nanoTime() - at
                    },
                    selectLater = { it.id in wanted },
                ) { channels -> if (channels.isEmpty()) null else wanted }
            }
        }
        // The two times each show carries, on their own.
        var sum = 0L
        val sample = "20261224120000 +0000"
        val dates = timed { repeat(xml.value * 2) { sum += XmltvParser.parseTime(sample) ?: 0L } }
        val tidyMs = tidyNanos / 1_000_000
        LiveTvLoadReport.add(
            "Guide parts \"$name\": file ${raw.value / 1024 / 1024} MB, unzipped ${unzip.value / 1024 / 1024} MB, " +
                "${xml.value} shows in file, $kept kept (check ${sum != 0L})"
        )
        LiveTvLoadReport.add(
            "Guide parts \"$name\": passes: file read ${raw.ms} ms, unzip ${unzip.ms} ms, unzip+XML ${xml.ms} ms, " +
                "whole reading ${full.ms - tidyMs} ms (plus tidying $tidyMs ms), dates alone ${dates.ms} ms"
        )
        LiveTvLoadReport.add(
            "Guide parts \"$name\": garbage collection during: unzip ${unzip.gcMs} ms, unzip+XML ${xml.gcMs} ms, whole reading ${full.gcMs} ms"
        )
    }
}
