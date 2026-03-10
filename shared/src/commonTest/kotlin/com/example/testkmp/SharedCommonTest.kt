package com.example.testkmp

import com.example.testkmp.core.platform.ClockProvider
import com.example.testkmp.core.platform.ConnectivityProvider
import com.example.testkmp.core.platform.DeviceInfoProvider
import com.example.testkmp.core.platform.KeyValueStorage
import com.example.testkmp.core.platform.PlatformServices
import com.example.testkmp.domain.interop.SkieSmokeFacade
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SharedCommonTest {

    @Test
    fun loadPlatformSummary_usesInjectedPlatformServices() = runTest {
        val facade = SkieSmokeFacade(
            services = PlatformServices(
                clockProvider = object : ClockProvider {
                    override fun currentTimeMillis(): Long = 1234L
                },
                deviceInfoProvider = object : DeviceInfoProvider {
                    override val osName: String = "TestOS"
                    override val osVersion: String = "1.0"
                },
                keyValueStorage = InMemoryStorage(),
                connectivityProvider = AlwaysOnlineConnectivity(),
            )
        )

        val summary = facade.loadPlatformSummary()

        assertEquals("TestOS 1.0", summary)
    }

    @Test
    fun observeHeartbeat_emitsClockValues() = runTest {
        val facade = SkieSmokeFacade(
            services = PlatformServices(
                clockProvider = object : ClockProvider {
                    override fun currentTimeMillis(): Long = 777L
                },
                deviceInfoProvider = object : DeviceInfoProvider {
                    override val osName: String = "TestOS"
                    override val osVersion: String = "1.0"
                },
                keyValueStorage = InMemoryStorage(),
                connectivityProvider = AlwaysOnlineConnectivity(),
            )
        )

        val firstBeat = facade.observeHeartbeat(intervalMillis = 10).first()

        assertEquals(777L, firstBeat)
        assertTrue(firstBeat > 0)
    }
}

private class InMemoryStorage : KeyValueStorage {
    private val storage = mutableMapOf<String, String>()

    override fun getString(key: String): String? = storage[key]

    override fun putString(key: String, value: String) {
        storage[key] = value
    }

    override fun remove(key: String) {
        storage.remove(key)
    }
}

private class AlwaysOnlineConnectivity : ConnectivityProvider {
    override fun isOnline(): Boolean = true
}