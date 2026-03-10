package com.example.testkmp.core.platform

data class PlatformServices(
    val clockProvider: ClockProvider,
    val deviceInfoProvider: DeviceInfoProvider,
    val keyValueStorage: KeyValueStorage,
    val connectivityProvider: ConnectivityProvider,
)

expect fun platformServices(): PlatformServices
