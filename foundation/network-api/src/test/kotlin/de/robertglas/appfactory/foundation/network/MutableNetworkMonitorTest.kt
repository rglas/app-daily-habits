package de.robertglas.appfactory.foundation.network

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MutableNetworkMonitorTest {
    @Test
    fun updatesOnlineState() = runTest {
        val monitor = MutableNetworkMonitor(initialOnline = true)
        assertTrue(monitor.isOnline.first())

        monitor.setOnline(false)
        assertFalse(monitor.isOnline.first())
    }
}
