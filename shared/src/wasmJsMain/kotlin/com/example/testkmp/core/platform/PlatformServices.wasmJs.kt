package com.example.testkmp.core.platform

import kotlinx.datetime.Clock

actual fun platformServices(): PlatformServices = PlatformServices(
    clockProvider = WasmClockProvider(),
    deviceInfoProvider = WasmDeviceInfoProvider(),
    keyValueStorage = InMemoryKeyValueStorage(),
    connectivityProvider = AlwaysOnlineConnectivityProvider(),
)

private class WasmClockProvider : ClockProvider {
    override fun currentTimeMillis(): Long = Clock.System.now().toEpochMilliseconds()
}

private class WasmDeviceInfoProvider : DeviceInfoProvider {
    override val osName: String = "Web"
    override val osVersion: String = "WasmJs"
}

private class InMemoryKeyValueStorage : KeyValueStorage {
    private val storage = mutableMapOf<String, String>()

    override fun getString(key: String): String? = storage[key]

    override fun putString(key: String, value: String) {
        storage[key] = value
    }

    override fun remove(key: String) {
        storage.remove(key)
    }
}

private class AlwaysOnlineConnectivityProvider : ConnectivityProvider {
    override fun isOnline(): Boolean = true
}
