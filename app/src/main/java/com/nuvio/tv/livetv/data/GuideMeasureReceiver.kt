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
            "load" -> parts.repository().ensureLoaded()
            "update" -> {
                GuideClearSwitches.after = intent.getBooleanExtra("after", false)
                GuideClearSwitches.later = intent.getBooleanExtra("later", false) || GuideClearSwitches.after
                GuideClearSwitches.quick = intent.getBooleanExtra("quick", false)
                GuideClearSwitches.early = intent.getBooleanExtra("early", false)
                LiveTvLoadReport.add("Measure: later=${GuideClearSwitches.later} quick=${GuideClearSwitches.quick} early=${GuideClearSwitches.early} after=${GuideClearSwitches.after}")
                parts.repository().refreshEpgOnly()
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
