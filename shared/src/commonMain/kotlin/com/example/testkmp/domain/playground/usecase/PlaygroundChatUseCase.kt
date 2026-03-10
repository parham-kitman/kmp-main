package com.example.testkmp.domain.playground.usecase

import com.example.testkmp.data.playground.service.LocalInferenceService
import com.example.testkmp.data.playground.service.platformLocalInferenceService
import com.example.testkmp.domain.playground.model.LocalInferenceError
import com.example.testkmp.domain.playground.model.ModelAvailability
import com.example.testkmp.domain.playground.model.ModelAvailabilityStatus
import com.example.testkmp.domain.playground.model.PlaygroundInferenceRequest
import com.example.testkmp.domain.playground.model.PlaygroundInferenceResponse

interface PlaygroundChatUseCase {
    fun modelAvailability(): ModelAvailability
    suspend fun send(prompt: String): String
    suspend fun send(request: PlaygroundInferenceRequest): PlaygroundInferenceResponse
}

fun createPlaygroundChatUseCase(): PlaygroundChatUseCase = DefaultPlaygroundChatUseCase(
    service = platformLocalInferenceService(),
)

class PlaygroundChatUseCaseFactory {
    fun make(): PlaygroundChatUseCase = createPlaygroundChatUseCase()
}

internal fun createPlaygroundChatUseCase(
    service: LocalInferenceService,
): PlaygroundChatUseCase = DefaultPlaygroundChatUseCase(service)

internal class DefaultPlaygroundChatUseCase(
    private val service: LocalInferenceService,
) : PlaygroundChatUseCase {
    override fun modelAvailability(): ModelAvailability = service.modelAvailability()

    override suspend fun send(prompt: String): String {
        return send(PlaygroundInferenceRequest(prompt = prompt)).text
    }

    override suspend fun send(request: PlaygroundInferenceRequest): PlaygroundInferenceResponse {
        val sanitizedPrompt = request.prompt.trim()
        if (sanitizedPrompt.isEmpty()) {
            throw LocalInferenceError.EmptyResponse
        }

        val availability = service.modelAvailability()
        if (availability.status == ModelAvailabilityStatus.UNAVAILABLE) {
            throw LocalInferenceError.ModelUnavailable(
                reason = availability.reason ?: "Model is unavailable",
            )
        }

        val response = service.respond(
            request = request.copy(prompt = sanitizedPrompt),
        )
        if (response.text.isBlank()) {
            throw LocalInferenceError.EmptyResponse
        }

        return response
    }
}
