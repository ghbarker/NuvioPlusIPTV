package com.nuvio.tv.livetv.data

import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteStatement
import com.nuvio.tv.livetv.model.EpgProgram
import com.nuvio.tv.livetv.model.LiveTvLoadReport
import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.io.File
import java.net.URL
import java.util.zip.GZIPInputStream

/**
 * Test app only: stores one made-up guide's listings several ways, in a database of its own, and
 * says how long the storing alone took each time. Shows how much of storing is the box's storage,
 * how much the database's own work, and what a row for each channel instead of each show would cost.
 */
internal object StoreTrial {
    private const val COLUMNS = 14
    private const val ROWS = 999 / COLUMNS
    private const val NAMES = "gid, start, stop, title, descr, cat, ep, icon, year, people, provider_id, provider_source, english_title, only_non_english"
    private const val VALUES = "(?,?,?,?,?,?,?,?,?,?,?,?,?,?)"
    private const val TABLE = "CREATE TABLE listings (gid INTEGER NOT NULL, start INTEGER NOT NULL, stop INTEGER NOT NULL, " +
        "title TEXT NOT NULL, descr TEXT, cat TEXT, ep TEXT, icon TEXT, year INTEGER, people TEXT, provider_id TEXT, " +
        "provider_source TEXT, english_title TEXT, only_non_english INTEGER NOT NULL DEFAULT 0)"

    private fun say(text: String) = LiveTvLoadReport.add("Store trial: $text")

    private fun bind(stmt: SQLiteStatement, offset: Int, gid: Long, p: EpgProgram) {
        stmt.bindLong(offset + 1, gid)
        stmt.bindLong(offset + 2, p.startMs); stmt.bindLong(offset + 3, p.stopMs); stmt.bindString(offset + 4, p.title)
        p.description?.let { stmt.bindString(offset + 5, it) } ?: stmt.bindNull(offset + 5)
        p.category?.let { stmt.bindString(offset + 6, it) } ?: stmt.bindNull(offset + 6)
        p.episode?.let { stmt.bindString(offset + 7, it) } ?: stmt.bindNull(offset + 7)
        p.icon?.let { stmt.bindString(offset + 8, it) } ?: stmt.bindNull(offset + 8)
        p.year?.let { stmt.bindLong(offset + 9, it.toLong()) } ?: stmt.bindNull(offset + 9)
        if (p.people.isEmpty()) stmt.bindNull(offset + 10) else stmt.bindString(offset + 10, p.people.joinToString("\u001F"))
        stmt.bindNull(offset + 11)
        stmt.bindNull(offset + 12)
        p.englishTitle?.let { stmt.bindString(offset + 13, if (it == p.title) "" else it) } ?: stmt.bindNull(offset + 13)
        stmt.bindLong(offset + 14, if (p.onlyNonEnglishTitles) 1L else 0L)
    }

    /** Stores the way the app does: 71 shows to a statement, saved every 50,000 shows. */
    private class Rows(private val db: SQLiteDatabase) {
        private var full: SQLiteStatement? = null
        private val gids = LongArray(ROWS)
        private val shows = arrayOfNulls<EpgProgram>(ROWS)
        private var size = 0
        private var sinceSaved = 0

        init { db.beginTransaction() }

        private fun statement(count: Int): SQLiteStatement =
            db.compileStatement("INSERT INTO listings ($NAMES) VALUES " + List(count) { VALUES }.joinToString(","))

        fun add(gid: Long, list: List<EpgProgram>) {
            for (p in list) {
                gids[size] = gid
                shows[size++] = p
                if (size == ROWS) flush()
            }
            sinceSaved += list.size
            if (sinceSaved >= 50_000) {
                flush()
                sinceSaved = 0
                db.setTransactionSuccessful(); db.endTransaction(); db.beginTransaction()
            }
        }

        private fun flush() {
            if (size == 0) return
            val whole = size == ROWS
            val stmt = if (whole) full ?: statement(ROWS).also { full = it } else statement(size)
            for (i in 0 until size) bind(stmt, i * COLUMNS, gids[i], shows[i]!!)
            stmt.executeInsert()
            stmt.clearBindings()
            if (!whole) stmt.close()
            shows.fill(null, 0, size)
            size = 0
        }

        fun finish() {
            flush()
            db.setTransactionSuccessful(); db.endTransaction()
            full?.close()
        }
    }

    private fun read(guide: File, take: (String, List<EpgProgram>) -> Unit) {
        BufferedInputStream(GZIPInputStream(BufferedInputStream(guide.inputStream(), 64 * 1024), 64 * 1024)).use { input ->
            XmltvParserStep2.parse(input, 0L, Long.MAX_VALUE / 2, onPrograms = take) { channels -> channels.keys.toHashSet() }
        }
    }

    private fun setting(db: SQLiteDatabase, name: String): String =
        runCatching { db.rawQuery("PRAGMA $name", null).use { c -> if (c.moveToFirst()) c.getString(0) else "?" } }.getOrDefault("?")

    private inline fun millis(block: () -> Unit): Long {
        val at = System.nanoTime()
        block()
        return (System.nanoTime() - at) / 1_000_000
    }

    private fun one(kind: String, guide: File, file: File) {
        SQLiteDatabase.deleteDatabase(file)
        System.gc()
        Thread.sleep(2_000)
        val memory = kind == "in memory"
        val blobs = kind == "one row per channel"
        val db = if (memory) SQLiteDatabase.create(null) else SQLiteDatabase.openOrCreateDatabase(file, null)
        try {
            if (!memory) db.enableWriteAheadLogging()
            if (kind == "synchronous off") runCatching { db.execSQL("PRAGMA synchronous=OFF") }
            db.execSQL(if (blobs) "CREATE TABLE days (id INTEGER PRIMARY KEY, gid INTEGER NOT NULL, shows BLOB NOT NULL)" else TABLE)
            if (!blobs && kind != "no index") db.execSQL("CREATE INDEX listings_gid_start ON listings(gid, start)")
            val settings = listOf("journal_mode", "synchronous", "page_size", "wal_autocheckpoint").joinToString { "$it=${setting(db, it)}" }
            var storeNanos = 0L
            var gid = 0L
            var count = 0
            val whole = millis {
                if (blobs) {
                    db.beginTransaction()
                    val insert = db.compileStatement("INSERT INTO days (gid, shows) VALUES (?, ?)")
                    read(guide) { _, list ->
                        val at = System.nanoTime()
                        val bytes = ByteArrayOutputStream(list.size * 320)
                        DataOutputStream(bytes).use { out ->
                            out.writeInt(list.size)
                            for (p in list) {
                                out.writeLong(p.startMs); out.writeLong(p.stopMs)
                                out.writeUTF(p.title); out.writeUTF(p.description.orEmpty())
                                out.writeUTF(p.category.orEmpty()); out.writeUTF(p.episode.orEmpty())
                                out.writeInt(p.year ?: 0)
                            }
                        }
                        insert.bindLong(1, ++gid)
                        insert.bindBlob(2, bytes.toByteArray())
                        insert.executeInsert()
                        count += list.size
                        storeNanos += System.nanoTime() - at
                    }
                    storeNanos += millis { db.setTransactionSuccessful(); db.endTransaction(); insert.close() } * 1_000_000
                } else {
                    val rows = Rows(db)
                    read(guide) { _, list ->
                        val at = System.nanoTime()
                        rows.add(++gid, list)
                        count += list.size
                        storeNanos += System.nanoTime() - at
                    }
                    storeNanos += millis { rows.finish() } * 1_000_000
                }
            }
            val main = file.length() shr 20
            val log = File(file.path + "-wal").length() shr 20
            val tidy = if (memory) 0L else millis {
                runCatching { db.rawQuery("PRAGMA wal_checkpoint(TRUNCATE)", null).use { it.moveToFirst() } }
            }
            say("$kind: storing ${storeNanos / 1_000_000} ms of $whole ms with reading, $count shows in $gid channels; " +
                "file $main MB + $log MB waiting, moved over in $tidy ms; $settings")
            if (kind == "as now") {
                val remove = millis {
                    var from = 1L
                    while (from <= gid) {
                        db.beginTransaction()
                        try {
                            db.execSQL("DELETE FROM listings WHERE gid BETWEEN $from AND ${from + 39}")
                            db.setTransactionSuccessful()
                        } finally {
                            db.endTransaction()
                        }
                        from += 40
                    }
                }
                say("$kind: removing them all again, 40 channels at a time with no pauses: $remove ms")
            }
            if (kind == "no index") say("$kind: dropping the whole table instead: ${millis { db.execSQL("DROP TABLE listings") }} ms")
        } finally {
            runCatching { db.close() }
            SQLiteDatabase.deleteDatabase(file)
        }
    }

    fun run(base: String, dir: File) {
        try {
            val guide = File(dir, "store-trial.xml.gz")
            URL("$base/guide1.xml.gz").openStream().use { input -> guide.outputStream().use { input.copyTo(it) } }
            say("started")
            for (kind in listOf("as now", "in memory", "no index", "synchronous off", "one row per channel", "as now")) {
                one(kind, guide, File(dir, "store-trial.db"))
            }
            guide.delete()
            say("done")
        } catch (t: Throwable) {
            say("failed (${t.javaClass.simpleName}: ${t.message?.take(120)})")
        }
    }
}
