package com.nuvio.tv.livetv.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.nuvio.tv.livetv.model.EpgSource
import com.nuvio.tv.livetv.model.LiveTvLoadReport
import com.nuvio.tv.livetv.model.PlaylistSource
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** Measuring build only: adb sets up made-up sources and starts updates. */
class GuideMeasureReceiver : BroadcastReceiver() {
    @EntryPoint @InstallIn(SingletonComponent::class)
    interface Parts { fun repository(): LiveTvRepository; fun preferences(): LiveTvPreferences }

    override fun onReceive(context: Context, intent: Intent) {
        val parts = EntryPointAccessors.fromApplication(context.applicationContext, Parts::class.java)
        val step = intent.getStringExtra("step")
        LiveTvLoadReport.add("Measure: $step")
        when (step) {
            "way" -> {
                XmltvParser.quickReading = intent.getStringExtra("way") != "careful"
                LiveTvLoadReport.add("Measure: guides are read the ${if (XmltvParser.quickReading) "quick" else "careful"} way")
            }
            "readers" -> CoroutineScope(Dispatchers.IO).launch { ReaderTrial.run(context.applicationContext, intent.getStringExtra("base")!!) }
            "load" -> parts.repository().ensureLoaded()
            "update" -> parts.repository().refreshEpgOnly()
            // What "Update Everything Now" does: downloads everything, reads only guide files that changed.
            "everything" -> parts.repository().refreshAll()
            // A second playlist that uses more of the guides' channels; only it is downloaded.
            "more" -> CoroutineScope(Dispatchers.IO).launch {
                val base = intent.getStringExtra("base")!!
                parts.preferences().updatePlaylists { it.filter { p -> p.id != "measure2" } + PlaylistSource("measure2", "Measure 2", "$base/list2.m3u", useEmbeddedEpg = false) }
                LiveTvLoadReport.add("Measure: second playlist saved")
                parts.repository().reloadAfterSync(setOf("measure2"))
            }
            "setup" -> CoroutineScope(Dispatchers.IO).launch {
                val base = intent.getStringExtra("base")!!
                parts.preferences().updatePlaylists { listOf(PlaylistSource("measure", "Measure", "$base/list.m3u", useEmbeddedEpg = false)) }
                parts.preferences().updateEpgSources { (1..3).map { EpgSource("measure$it", "Guide $it", "$base/guide$it.xml.gz") } }
                LiveTvLoadReport.add("Measure: sources saved")
            }
        }
    }
}
