package com.example.testkmp.domain.interop

import com.example.testkmp.core.platform.PlatformServices
import com.example.testkmp.core.platform.platformServices
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class SkieSmokeFacade(
    private val services: PlatformServices = platformServices(),
) {

    suspend fun loadPlatformSummary(): String {
        delay(100)
        val device = services.deviceInfoProvider
        return "${device.osName} ${device.osVersion}"
    }

    fun observeHeartbeat(intervalMillis: Long = 1000): Flow<Long> = flow {
        while (true) {
            emit(services.clockProvider.currentTimeMillis())
            delay(intervalMillis)
        }
    }
}
