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
            "trial" -> {
                val base = intent.getStringExtra("base")!!
                val dir = context.cacheDir
                Thread({ ParserTrial.run(base, dir) }, "nuvio-parser-trial").start()
            }
            "store" -> {
                val base = intent.getStringExtra("base")!!
                val dir = context.cacheDir
                Thread({ StoreTrial.run(base, dir) }, "nuvio-store-trial").start()
            }
            "load" -> parts.repository().ensureLoaded()
            "update" -> parts.repository().refreshEpgOnly()
            "parts" -> parts.repository().measureParts()
            "profile" -> parts.repository().measureProfile(java.io.File(context.getExternalFilesDir(null), "guide-parts.trace"))
            "setup" -> CoroutineScope(Dispatchers.IO).launch {
                val base = intent.getStringExtra("base")!!
                parts.preferences().updatePlaylists { listOf(PlaylistSource("measure", "Measure", "$base/list.m3u", useEmbeddedEpg = false)) }
                parts.preferences().updateEpgSources { (1..3).map { EpgSource("measure$it", "Guide $it", "$base/guide$it.xml.gz") } }
                LiveTvLoadReport.add("Measure: sources saved")
            }
        }
    }
}
