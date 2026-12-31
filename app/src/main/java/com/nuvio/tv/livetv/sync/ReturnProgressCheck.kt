package com.nuvio.tv.livetv.sync

import com.nuvio.tv.core.tracking.TrackingRefreshIntent

/**
 * Asks MDBList for new watch progress once each time the app comes back from the background.
 *
 * Nuvio's own check on return is automatic, and MDBList skips an automatic check for 15 minutes
 * after the last one, so a position saved on another TV in that time stayed unseen. The check
 * only downloads progress again when MDBList reports that it changed.
 */
class ReturnProgressCheck(private val refresh: (TrackingRefreshIntent) -> Unit) {
    private var wasAway = false

    fun onLeft() {
        wasAway = true
    }

    fun onReturn() {
        if (!wasAway) return
        wasAway = false
        refresh(TrackingRefreshIntent.INVALIDATED)
    }
}
