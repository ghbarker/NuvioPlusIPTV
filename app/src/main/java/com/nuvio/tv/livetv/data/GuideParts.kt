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

    /** The XML walk again, also making the strings the reading makes: every text and the shows' attributes. */
    private fun strings(file: File): Long = open(file).use { input ->
        val parser = Xml.newPullParser()
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
        runCatching { parser.setFeature("http://xmlpull.org/v1/doc/features.html#relaxed", true) }
        parser.setInput(input, null)
        var made = 0L
        runCatching {
            var event = parser.eventType
            while (event != XmlPullParser.END_DOCUMENT) {
                if (event == XmlPullParser.TEXT) made += parser.text.length
                else if (event == XmlPullParser.START_TAG) {
                    for (i in 0 until parser.attributeCount) made += parser.getAttributeValue(i).length
                }
                event = parser.next()
            }
        }
        made
    }

    private fun stat(name: String): Long = runCatching { android.os.Debug.getRuntimeStat(name).toLong() }.getOrDefault(0L)

    /**
     * Splits the reading of one guide further: with strings shared three ways, and once under
     * Android's sampling profiler, which says which methods the time goes to.
     */
    fun profile(file: File, windowStartMs: Long, windowEndMs: Long, wanted: Set<String>, trace: File) {
        fun read(): Int {
            var kept = 0
            open(file).use { input ->
                XmltvParser.parse(
                    input, windowStartMs, windowEndMs,
                    keepUnlisted = { it in wanted },
                    onPrograms = { _, shows -> kept += shows.size },
                    selectLater = { it.id in wanted },
                ) { channels -> if (channels.isEmpty()) null else wanted }
            }
            return kept
        }
        val normal = XmltvParser.share
        try {
            val text = timed { strings(file) }
            LiveTvLoadReport.add("Guide profile: unzip+XML+strings ${text.ms} ms (gc ${text.gcMs} ms, ${text.value / 1024 / 1024} M characters)")
            repeat(2) { round ->
                listOf("as now", "own pool", "not shared").forEach { way ->
                    XmltvParser.share = when (way) {
                        "as now" -> normal
                        "own pool" -> HashMap<String, String>().let { pool ->
                            { value: String -> pool[value] ?: value.also { if (pool.size < 50_000) pool[it] = it } }
                        }
                        else -> { value: String -> value }
                    }
                    System.gc()
                    Thread.sleep(2_000)
                    val bytes = stat("art.gc.bytes-allocated")
                    val count = stat("art.gc.gc-count")
                    val pass = timed { read() }
                    LiveTvLoadReport.add(
                        "Guide profile: round ${round + 1}, $way: whole reading ${pass.ms} ms, gc ${pass.gcMs} ms " +
                            "in ${stat("art.gc.gc-count") - count} runs, ${(stat("art.gc.bytes-allocated") - bytes) / 1024 / 1024} MB made, ${pass.value} kept"
                    )
                }
            }
            XmltvParser.share = normal
            System.gc()
            Thread.sleep(2_000)
            android.os.Debug.startMethodTracingSampling(trace.absolutePath, 64 * 1024 * 1024, 1_000)
            val traced = try { timed { read() } } finally { android.os.Debug.stopMethodTracing() }
            LiveTvLoadReport.add("Guide profile: under the profiler ${traced.ms} ms, wrote ${trace.name} (${trace.length() / 1024} KB)")
        } finally {
            XmltvParser.share = normal
        }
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
