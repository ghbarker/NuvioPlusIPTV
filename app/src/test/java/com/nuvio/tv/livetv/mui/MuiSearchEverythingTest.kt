package com.nuvio.tv.livetv.mui

import com.nuvio.tv.livetv.model.LiveTvSettings
import com.nuvio.tv.settings.sharing.SharingCatalog
import com.nuvio.tv.settings.sharing.SharingOrder
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MuiSearchEverythingTest {
    @Test fun moviesAndShowsStayInEverythingUntilSwitchedOff() {
        assertTrue(muiSearchEverythingScope(LiveTvSettings()).catalog)
        assertTrue(muiSearchEverythingScope(LiveTvSettings(searchEverythingCatalog = "on")).catalog)
        val off = muiSearchEverythingScope(LiveTvSettings(searchEverythingCatalog = "off"))
        assertFalse(off.catalog)
        assertTrue(off.live)
        assertTrue(off.onDemand)
    }

    @Test fun everythingNeverSearchesNothing() {
        val scope = muiSearchEverythingScope(
            LiveTvSettings(searchEverythingCatalog = "off", showInSidebar = false, onDemandEnabled = false)
        )
        assertEquals(Triple(false, true, false), Triple(scope.live, scope.catalog, scope.onDemand))
    }

    @Test fun theSwitchCanBeSharedAndCopied() {
        assertTrue(SharingOrder.shown(SharingCatalog.byId.getValue("live/search_everything_catalog")))
    }
}
