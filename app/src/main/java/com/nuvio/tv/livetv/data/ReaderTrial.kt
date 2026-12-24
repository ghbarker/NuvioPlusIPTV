package com.nuvio.tv.livetv.data

import android.content.Context
import com.nuvio.tv.livetv.model.LiveTvLoadReport
import java.io.File
import java.net.URL
import java.util.zip.GZIPInputStream

/** Measuring build only: reads the same guide file the careful way and the quick way, and times both. */
internal object ReaderTrial {
    fun run(context: Context, base: String) {
        try {
            for (name in listOf("guide1.xml.gz", "rich.xml.gz")) {
                val file = File(context.cacheDir, "reader-trial-$name")
                URL("$base/$name").openStream().use { input -> file.outputStream().use { input.copyTo(it, 1 shl 16) } }
                LiveTvLoadReport.add("Readers: $name is ${file.length() shr 20} MB zipped")
                for (wanted in listOf("every channel", "1 channel in 10")) repeat(3) { round ->
                    // Alternating order, so neither way always goes first or second.
                    for (quick in if (round % 2 == 0) listOf(false, true) else listOf(true, false)) {
                        val count = GuideReadCount()
                        var shows = 0
                        var mark = 0L
                        Runtime.getRuntime().gc()
                        val t0 = System.nanoTime()
                        val result = GZIPInputStream(file.inputStream(), 1 shl 16).use { input ->
                            XmltvParser.read(
                                input, 0L, Long.MAX_VALUE,
                                onPrograms = { id, list -> shows += list.size; for (p in list) mark = mark * 31 + p.hashCode() + id.hashCode() },
                                byBytes = quick, count = count
                            ) { channels -> if (wanted == "every channel") null else channels.keys.filterIndexedTo(HashSet()) { i, _ -> i % 10 == 0 } }
                        }
                        val ms = (System.nanoTime() - t0) / 1_000_000
                        LiveTvLoadReport.add(
                            "Readers: $name, $wanted, round ${round + 1}, ${if (quick) "quick" else "careful"} way: $ms ms, $shows shows, mark $mark, " +
                                "by bytes ${count.quick}, by the XML parser ${count.careful}, passed over ${count.passedOver}, handed over ${count.handedOver}, error ${result.error}"
                        )
                    }
                }
                file.delete()
            }
            LiveTvLoadReport.add("Readers: done")
        } catch (e: Exception) {
            LiveTvLoadReport.add("Readers: failed, ${e.javaClass.simpleName}: ${e.message}")
        }
    }
}
