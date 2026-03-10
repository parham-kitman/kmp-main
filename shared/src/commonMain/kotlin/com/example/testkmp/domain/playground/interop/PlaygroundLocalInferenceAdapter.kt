package com.example.testkmp.domain.playground.interop

import com.example.testkmp.domain.playground.model.ModelAvailability
import com.example.testkmp.domain.playground.model.PlaygroundInferenceRequest
import com.example.testkmp.domain.playground.model.PlaygroundInferenceResponse

interface PlaygroundLocalInferenceAdapter {
    fun modelAvailability(): ModelAvailability
    suspend fun respond(request: PlaygroundInferenceRequest): PlaygroundInferenceResponse
}

object PlaygroundLocalInferenceAdapterRegistry {
    private var adapter: PlaygroundLocalInferenceAdapter? = null

    fun register(adapter: PlaygroundLocalInferenceAdapter) {
        this.adapter = adapter
    }

    fun clear() {
        adapter = null
    }

    internal fun currentOrNull(): PlaygroundLocalInferenceAdapter? = adapter
}
