// Prototype only: reads XMLTV shows straight from bytes. Handles the common shapes (entities, CDATA, comments
// between elements, any attribute order); it is not a replacement for the current parser's tolerance of broken files.
package com.nuvio.tv.livetv.data

import com.nuvio.tv.livetv.model.EpgProgram
import com.nuvio.tv.livetv.model.SUB_TITLE_MARK
import java.io.InputStream
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.Executors
import java.util.concurrent.Future

private fun b(s: String) = s.toByteArray()
/** Arrays.equals over ranges, which TV boxes before Android 13 don't have. */
private fun sameBytes(x: ByteArray, xFrom: Int, xTo: Int, y: ByteArray, yFrom: Int, yTo: Int): Boolean {
    if (xTo - xFrom != yTo - yFrom || yTo > y.size || xTo > x.size) return false
    for (i in 0 until xTo - xFrom) if (x[xFrom + i] != y[yFrom + i]) return false
    return true
}
private val PROG = b("<programme")
private val END = b("</programme>")

/** Byte-keyed table, so a repeated category or episode number is not decoded again. */
private class BytePool {
    private val keys = arrayOfNulls<ByteArray>(1 shl 16)
    private val values = arrayOfNulls<String>(1 shl 16)
    private var size = 0
    fun get(a: ByteArray, from: Int, to: Int, make: () -> String): String {
        var h = 0
        for (i in from until to) h = 31 * h + a[i]
        var slot = h and 0xffff
        while (true) {
            val k = keys[slot] ?: break
            if (sameBytes(k, 0, k.size, a, from, to)) return values[slot]!!
            slot = (slot + 1) and 0xffff
        }
        val v = make()
        if (size < 40_000) { keys[slot] = a.copyOfRange(from, to); values[slot] = v; size++ }
        return v
    }
}

private class ChunkParser(private val windowStart: Long, private val windowEnd: Long, private val wanted: Set<String>) {
    private val categories = BytePool()
    private val episodes = BytePool()
    private lateinit var a: ByteArray
    private var lastId: ByteArray = ByteArray(0)
    private var lastName = ""
    private var lastWanted = false

    private fun find(needle: ByteArray, from: Int, to: Int): Int {
        val first = needle[0]
        var i = from
        val last = to - needle.size
        while (i <= last) {
            if (a[i] == first) {
                var j = 1
                while (j < needle.size && a[i + j] == needle[j]) j++
                if (j == needle.size) return i
            }
            i++
        }
        return -1
    }
    private fun next(c: Char, from: Int, to: Int): Int { val x = c.code.toByte(); var i = from; while (i < to && a[i] != x) i++; return i }
    private fun starts(at: Int, s: String): Boolean { for (i in s.indices) if (at + i >= a.size || a[at + i] != s[i].code.toByte()) return false; return true }

    private fun decode(from: Int, to: Int): String {
        var i = from
        while (i < to && a[i] != '&'.code.toByte() && a[i] != '<'.code.toByte()) i++
        if (i == to) return String(a, from, to - from, Charsets.UTF_8)
        val out = StringBuilder(to - from)
        var plain = from
        i = from
        while (i < to) {
            if (a[i] == '&'.code.toByte()) {
                val semi = next(';', i + 1, minOf(to, i + 12))
                if (semi < to && a[semi] == ';'.code.toByte()) {
                    val name = String(a, i + 1, semi - i - 1)
                    val ch: Int? = when {
                        name == "amp" -> '&'.code; name == "lt" -> '<'.code; name == "gt" -> '>'.code
                        name == "quot" -> '"'.code; name == "apos" -> '\''.code
                        name.startsWith("#x") -> name.substring(2).toIntOrNull(16)
                        name.startsWith("#") -> name.substring(1).toIntOrNull()
                        else -> null
                    }
                    if (ch != null) { out.append(String(a, plain, i - plain, Charsets.UTF_8)).appendCodePoint(ch); i = semi + 1; plain = i; continue }
                }
            } else if (starts(i, "<![CDATA[")) {
                val end = find(b("]]>"), i + 9, to).let { if (it < 0) to else it }
                out.append(String(a, plain, i - plain, Charsets.UTF_8)).append(String(a, i + 9, end - i - 9, Charsets.UTF_8))
                i = minOf(to, end + 3); plain = i; continue
            }
            i++
        }
        out.append(String(a, plain, to - plain, Charsets.UTF_8))
        return out.toString()
    }

    /** Value of attribute [name] inside the tag [from, to): sets [vFrom], [vTo]. */
    private var vFrom = 0
    private var vTo = 0
    private fun attr(name: String, from: Int, to: Int): Boolean {
        var i = from
        while (i < to && a[i] > ' '.code.toByte()) i++
        while (i < to) {
            while (i < to && (a[i] <= ' '.code.toByte() && a[i] >= 0)) i++
            val n = i
            while (i < to && a[i] != '='.code.toByte()) i++
            if (i >= to) return false
            val nameEnd = i
            i++
            val q = a[i]; val s = ++i
            while (i < to && a[i] != q) i++
            if (nameEnd - n == name.length && starts(n, name)) { vFrom = s; vTo = i; return true }
            i++
        }
        return false
    }

    fun parse(bytes: ByteArray, length: Int, out: (String, EpgProgram) -> Unit) {
        a = bytes
        var at = 0
        while (true) {
            val p = find(PROG, at, length)
            if (p < 0) return
            val end = find(END, p, length)
            if (end < 0) return
            at = end + END.size
            val tagEnd = next('>', p, end)
            if (!attr("channel", p, tagEnd)) continue
            if (!(vTo - vFrom == lastId.size && sameBytes(lastId, 0, lastId.size, a, vFrom, vTo))) {
                lastId = a.copyOfRange(vFrom, vTo); lastName = decode(vFrom, vTo); lastWanted = lastName in wanted
            }
            if (!lastWanted) continue
            val start = if (attr("start", p, tagEnd)) XmltvParser.parseTime(String(a, vFrom, vTo - vFrom, Charsets.ISO_8859_1)) else null
            val stop = if (attr("stop", p, tagEnd)) XmltvParser.parseTime(String(a, vFrom, vTo - vFrom, Charsets.ISO_8859_1)) else null
            if (start == null || stop == null || start >= windowEnd || stop <= windowStart) continue
            show(start, stop, tagEnd + 1, end, out)
        }
    }

    private fun show(start: Long, stop: Long, from: Int, end: Int, out: (String, EpgProgram) -> Unit) {
        var title: String? = null; var titleLang: String? = null
        var english: String? = null; var alternatives = 0
        var desc: String? = null; var category: String? = null; var episode: String? = null; var sub: String? = null
        var icon: String? = null; var date: String? = null; var people: ArrayList<String>? = null; var isNew = false
        var i = from
        while (i < end) {
            i = next('<', i, end)
            if (i >= end) break
            if (starts(i, "<!--")) { i = find(b("-->"), i, end).let { if (it < 0) end else it + 3 }; continue }
            val tagEnd = next('>', i, end)
            var n = i + 1
            while (n < tagEnd && a[n] != ' '.code.toByte() && a[n] != '/'.code.toByte()) n++
            val nameLen = n - i - 1
            val selfClosed = a[tagEnd - 1] == '/'.code.toByte()
            val textFrom = tagEnd + 1
            var textTo = textFrom
            if (!selfClosed) {
                // the matching close tag: the next "</name"
                var j = textFrom
                while (j < end) {
                    j = next('<', j, end)
                    if (j + 1 < end && a[j + 1] == '/'.code.toByte() && sameBytes(a, j + 2, j + 2 + nameLen, a, i + 1, n)) break
                    if (j < end && starts(j, "<![CDATA[")) j = find(b("]]>"), j, end).let { if (it < 0) end else it + 3 } else j++
                }
                textTo = minOf(j, end)
            }
            fun text() = decode(textFrom, textTo)
            when {
                nameLen == 5 && starts(i + 1, "title") -> {
                    val lang = if (attr("lang", i, tagEnd)) String(a, vFrom, vTo - vFrom).substringBefore('-').lowercase() else null
                    val t = text().trim()
                    if (title == null) { title = t; titleLang = lang } else alternatives++
                    if (english == null && lang == "en" && t.isNotEmpty()) english = t
                }
                nameLen == 4 && starts(i + 1, "desc") -> if (desc == null) desc = text()
                nameLen == 8 && starts(i + 1, "category") -> if (category == null) category = categories.get(a, textFrom, textTo) { text().trim() }
                nameLen == 11 && starts(i + 1, "episode-num") -> {
                    val system = if (attr("system", i, tagEnd)) String(a, vFrom, vTo - vFrom) else null
                    if (system == "onscreen" || system == null) episode = episodes.get(a, textFrom, textTo) { text().trim() }
                    else if (system == "xmltv_ns" && episode == null) {
                        val parts = text().trim().split('.')
                        val s = parts.getOrNull(0)?.substringBefore('/')?.trim()?.toIntOrNull()
                        val e = parts.getOrNull(1)?.substringBefore('/')?.trim()?.toIntOrNull()
                        episode = when { s != null && s >= 100 -> null; s != null && e != null -> "S${s + 1} E${e + 1}"; e != null -> "E${e + 1}"; else -> null }
                    }
                }
                nameLen == 9 && starts(i + 1, "sub-title") -> if (sub == null) sub = text()
                nameLen == 4 && starts(i + 1, "icon") -> if (attr("src", i, tagEnd)) icon = decode(vFrom, vTo)
                nameLen == 4 && starts(i + 1, "date") -> if (date == null) date = text()
                nameLen == 3 && starts(i + 1, "new") -> isNew = true
                nameLen == 7 && starts(i + 1, "credits") -> {
                    var j = textFrom
                    while (j < textTo) {
                        j = next('<', j, textTo); if (j >= textTo) break
                        if (starts(j, "<actor") || starts(j, "<director")) {
                            val s = next('>', j, textTo) + 1; val e = next('<', s, textTo)
                            val who = decode(s, e).trim()
                            if (who.isNotEmpty()) (people ?: ArrayList<String>().also { people = it }) += who
                            j = e
                        }
                        j++
                    }
                }
            }
            i = if (selfClosed) tagEnd + 1 else next('>', textTo, end) + 1
        }
        val year = date?.trim()?.takeIf { it.length == 4 }?.toIntOrNull()?.takeIf { it in 1900..2100 } ?: year(title) ?: year(desc)
        val s = sub?.trim()?.takeIf { it.isNotBlank() }?.let { if (it.length > 120) it.take(120).trimEnd() else it }
        val d = desc
        val full = when { s == null -> d?.takeIf { it.isNotBlank() }; d.isNullOrBlank() -> "$SUB_TITLE_MARK$s"; else -> "$SUB_TITLE_MARK$s\n$d" }
        fun shown(t: String): String { val m = if (isNew) "$t (New)" else t; return if (m.length <= 80) m else m }
        val t = shown(title.orEmpty().ifBlank { "No information" })
        out(lastName, EpgProgram(start, stop, t, full?.let { if (it.length > 800) it.take(800).trimEnd() + "…" else it }, category, episode, icon, year,
            people?.take(12) ?: emptyList(), englishTitle = english?.let { if (it == title) t else shown(it) },
            onlyNonEnglishTitles = titleLang != null && titleLang != "en" && english == null))
    }

    private fun year(t: String?): Int? {
        if (t == null) return null
        var i = t.indexOf('(')
        while (i >= 0) {
            if (i + 5 < t.length && t[i + 5] == ')') {
                val y = t.substring(i + 1, i + 5).toIntOrNull()
                if (y != null && y in 1900..2099) return y
            }
            i = t.indexOf('(', i + 1)
        }
        return null
    }
}

/** Splits the unzipped stream into pieces that end on a whole show. */
private inline fun chunks(input: InputStream, size: Int, take: (ByteArray, Int) -> Unit) {
    var buf = ByteArray(size)
    var have = 0
    while (true) {
        val r = input.read(buf, have, buf.size - have)
        if (r > 0) have += r
        if (r >= 0 && have < buf.size) continue
        var cut = have
        if (r >= 0) {
            cut = -1
            var i = have - END.size
            while (i >= 0) { if (buf[i] == END[0] && sameBytes(buf, i, i + END.size, END, 0, END.size)) { cut = i + END.size; break }; i-- }
            if (cut < 0) { buf = buf.copyOf(buf.size * 2); continue }
        }
        val following = ByteArray(maxOf(size, have - cut + 1))
        System.arraycopy(buf, cut, following, 0, have - cut)
        take(buf, cut)
        buf = following
        have -= cut
        if (r < 0) return
    }
}

internal fun parseBytes(input: InputStream, windowStart: Long, windowEnd: Long, wanted: Set<String>, threads: Int, out: (String, EpgProgram) -> Unit) {
    if (threads <= 1) {
        val parser = ChunkParser(windowStart, windowEnd, wanted)
        chunks(input, 256 * 1024) { a, n -> parser.parse(a, n, out) }
        return
    }
    val workers = Executors.newFixedThreadPool(threads)
    val local = ThreadLocal.withInitial { ChunkParser(windowStart, windowEnd, wanted) }
    val pending = ArrayBlockingQueue<Future<ArrayList<Pair<String, EpgProgram>>>>(threads * 2)
    fun drain() = pending.take().get().forEach { out(it.first, it.second) }
    chunks(input, 256 * 1024) { a, n ->
        if (pending.remainingCapacity() == 0) drain()
        pending.put(workers.submit<ArrayList<Pair<String, EpgProgram>>> {
            ArrayList<Pair<String, EpgProgram>>(700).also { list -> local.get().parse(a, n) { id, p -> list.add(id to p) } }
        })
    }
    while (pending.isNotEmpty()) drain()
    workers.shutdown()
}
