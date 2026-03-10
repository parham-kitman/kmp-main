package com.example.testkmp.data.playground.service

import com.example.testkmp.domain.playground.model.InferenceRuntime
import com.example.testkmp.domain.playground.model.LocalInferenceError
import com.example.testkmp.domain.playground.model.ModelAvailability
import com.example.testkmp.domain.playground.model.ModelAvailabilityStatus
import com.example.testkmp.domain.playground.model.PlaygroundInferenceRequest
import com.example.testkmp.domain.playground.model.PlaygroundInferenceResponse
import com.example.testkmp.domain.playground.interop.PlaygroundLocalInferenceAdapterRegistry

internal actual fun platformLocalInferenceService(): LocalInferenceService = IOSLocalInferenceService()

private class IOSLocalInferenceService : LocalInferenceService {
    override fun modelAvailability(): ModelAvailability {
        return PlaygroundLocalInferenceAdapterRegistry.currentOrNull()?.modelAvailability()
            ?: ModelAvailability(
                status = ModelAvailabilityStatus.UNAVAILABLE,
                runtime = InferenceRuntime.ON_DEVICE,
                reason = "iOS Foundation Models adapter is not wired yet",
            )
    }

    override suspend fun respond(request: PlaygroundInferenceRequest): PlaygroundInferenceResponse {
        return PlaygroundLocalInferenceAdapterRegistry.currentOrNull()?.respond(request)
            ?: throw LocalInferenceError.ModelUnavailable("iOS Foundation Models adapter is not wired yet")
    }
}
