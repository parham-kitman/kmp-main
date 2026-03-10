package com.example.testkmp.data.playground.service

import com.example.testkmp.domain.playground.model.ModelAvailability
import com.example.testkmp.domain.playground.model.PlaygroundInferenceRequest
import com.example.testkmp.domain.playground.model.PlaygroundInferenceResponse

internal interface LocalInferenceService {
    fun modelAvailability(): ModelAvailability
    suspend fun respond(request: PlaygroundInferenceRequest): PlaygroundInferenceResponse
}
