package com.example.testkmp

import com.example.testkmp.domain.interop.SkieSmokeFacade
import kotlinx.coroutines.flow.Flow

class SkieSmokeApi {
    private val facade: SkieSmokeFacade = SkieSmokeFacade()

    suspend fun loadPlatformSummary(): String = facade.loadPlatformSummary()

    fun observeHeartbeat(intervalMillis: Long = 1000): Flow<Long> =
        facade.observeHeartbeat(intervalMillis)
}
