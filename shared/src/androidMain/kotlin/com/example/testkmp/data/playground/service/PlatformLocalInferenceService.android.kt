package com.example.testkmp.data.playground.service

import com.example.testkmp.domain.playground.model.InferenceRuntime
import com.example.testkmp.domain.playground.model.LocalInferenceError
import com.example.testkmp.domain.playground.model.ModelAvailability
import com.example.testkmp.domain.playground.model.ModelAvailabilityStatus
import com.example.testkmp.domain.playground.model.PlaygroundInferenceRequest
import com.example.testkmp.domain.playground.model.PlaygroundInferenceResponse

internal actual fun platformLocalInferenceService(): LocalInferenceService = AndroidLocalInferenceService()

private class AndroidLocalInferenceService : LocalInferenceService {
    override fun modelAvailability(): ModelAvailability = ModelAvailability(
        status = ModelAvailabilityStatus.UNAVAILABLE,
        runtime = InferenceRuntime.ON_DEVICE,
        reason = "Android local inference adapter is not wired yet",
    )

    override suspend fun respond(request: PlaygroundInferenceRequest): PlaygroundInferenceResponse {
        throw LocalInferenceError.ModelUnavailable("Android local inference adapter is not wired yet")
    }
}
