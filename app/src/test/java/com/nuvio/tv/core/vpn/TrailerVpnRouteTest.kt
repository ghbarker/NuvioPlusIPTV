package com.nuvio.tv.core.vpn

import com.nuvio.tv.livetv.data.OutsideVpn
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
class TrailerVpnRouteTest {

    private val base = OkHttpClient()
    private var profile = 1
    private val realProfile = TrailerVpnRoute.activeProfile

    @Before
    fun setUp() {
        TrailerVpnRoute.activeProfile = { profile }
        TrailerVpnRoute.initialize(RuntimeEnvironment.getApplication())
    }

    @After
    fun tearDown() {
        profile = 1
        TrailerVpnRoute.setOutsideVpn(false)
        TrailerVpnRoute.activeProfile = realProfile
    }

    @Test
    fun `off until chosen, and only for the profile that chose it`() {
        assertFalse(TrailerVpnRoute.outsideVpn())
        TrailerVpnRoute.setOutsideVpn(true)
        assertTrue(TrailerVpnRoute.outsideVpn())
        profile = 2
        assertFalse(TrailerVpnRoute.outsideVpn())
    }

    @Test
    fun `a trailer lookup keeps the normal client while the option is off`() = runBlocking {
        withContext(TrailerVpnRoute.lookupContext()) {
            assertSame(base, TrailerVpnRoute.client(base))
        }
    }

    @Test
    fun `only trailer lookups leave the VPN`() = runBlocking {
        TrailerVpnRoute.setOutsideVpn(true)
        assertSame(base, TrailerVpnRoute.client(base))
        withContext(TrailerVpnRoute.lookupContext()) {
            val outside = TrailerVpnRoute.client(base)
            assertSame(OutsideVpn.socketFactory, outside.socketFactory)
            assertNotSame(base.connectionPool, outside.connectionPool)
        }
        assertSame(base, TrailerVpnRoute.client(base))
    }

    @Test
    fun `work started in its own scope still counts as the lookup`() = runBlocking {
        TrailerVpnRoute.setOutsideVpn(true)
        withContext(TrailerVpnRoute.lookupContext()) {
            val carried = CoroutineScope(Dispatchers.IO + TrailerVpnRoute.carry())
                .async { TrailerVpnRoute.client(base).socketFactory }
            assertEquals(OutsideVpn.socketFactory, carried.await())
        }
        val notCarried = CoroutineScope(Dispatchers.IO + TrailerVpnRoute.carry())
            .async { TrailerVpnRoute.client(base) }
        assertSame(base, notCarried.await())
    }
}
