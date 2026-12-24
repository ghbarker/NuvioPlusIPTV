package com.nuvio.tv.livetv.data

import com.nuvio.tv.livetv.model.EpgProgram
import com.nuvio.tv.livetv.model.LiveTvLoadReport
import java.io.BufferedInputStream
import java.io.File
import java.io.InputStream
import java.net.URL
import java.util.zip.GZIPInputStream

/**
 * Test app only: reads made-up guide files with today's parser, with the small per-show changes,
 * and with the trial byte reader, and says how long each took and whether the listings match.
 */
internal object ParserTrial {
    private val FILES = listOf("guide1.xml.gz", "rich.xml.gz")
    private const val ROUNDS = 3

    private fun say(text: String) = LiveTvLoadReport.add("Trial: $text")

    private fun open(file: File): InputStream =
        BufferedInputStream(GZIPInputStream(BufferedInputStream(file.inputStream(), 64 * 1024), 64 * 1024))

    /** How many listings a reading gave, and a number that changes if any of them differs. */
    private class Result {
        var shows = 0
        var mark = 0L
        fun add(id: String, show: EpgProgram) {
            shows++
            mark = (mark * 31 + id.hashCode()) * 31 + show.hashCode()
        }
    }

    private fun interface Reader { fun read(file: File, wanted: Set<String>, result: Result) }

    private val readers: List<Pair<String, Reader>> = listOf(
        "today" to Reader { file, wanted, result ->
            open(file).use { input ->
                XmltvParser.parse(input, 0L, Long.MAX_VALUE / 2, onPrograms = { id, list -> list.forEach { result.add(id, it) } }) { wanted }
            }
        },
        "step 2" to Reader { file, wanted, result ->
            open(file).use { input ->
                XmltvParserStep2.parse(input, 0L, Long.MAX_VALUE / 2, onPrograms = { id, list -> list.forEach { result.add(id, it) } }) { wanted }
            }
        },
        "new reader, 1 thread" to Reader { file, wanted, result ->
            open(file).use { parseBytes(it, 0L, Long.MAX_VALUE / 2, wanted, 1) { id, show -> result.add(id, show) } }
        },
        "new reader, 3 threads" to Reader { file, wanted, result ->
            open(file).use { parseBytes(it, 0L, Long.MAX_VALUE / 2, wanted, 3) { id, show -> result.add(id, show) } }
        },
    )

    fun run(base: String, dir: File) {
        try {
            say("started, ${Runtime.getRuntime().availableProcessors()} cores, ${Runtime.getRuntime().maxMemory() shr 20} MB app limit")
            for (name in FILES) {
                val file = File(dir, name)
                URL("$base/$name").openStream().use { input -> file.outputStream().use { input.copyTo(it) } }
                val wanted = HashSet<String>()
                open(file).use { input ->
                    XmltvParser.parse(input, 0L, 0L) { channels -> wanted += channels.keys; emptySet() }
                }
                say("$name: ${file.length() shr 20} MB zipped, ${wanted.size} channels")
                val times = readers.map { ArrayList<Long>() }
                var today: Result? = null
                repeat(ROUNDS) { round ->
                    // A different one goes first each round, so no reader always has the same place.
                    for (step in readers.indices) {
                        val which = (step + round) % readers.size
                        val (label, reader) = readers[which]
                        System.gc()
                        Thread.sleep(2_000)
                        val result = Result()
                        val started = System.nanoTime()
                        reader.read(file, wanted, result)
                        val took = (System.nanoTime() - started) / 1_000_000
                        times[which] += took
                        if (which == 0) today = result
                        say("$name, round ${round + 1}, $label: $took ms, ${result.shows} shows, mark ${java.lang.Long.toHexString(result.mark)}")
                    }
                }
                val results = readers.indices.joinToString("; ") { "${readers[it].first} ${times[it].sorted()[ROUNDS / 2]} ms" }
                say("$name, middle of $ROUNDS: $results (today read ${today?.shows} shows)")
                file.delete()
            }
            say("done")
        } catch (t: Throwable) {
            say("failed (${t.javaClass.simpleName}: ${t.message?.take(120)})")
        }
    }
}
