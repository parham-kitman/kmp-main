package com.example.testkmp.domain.playground.usecase

import com.example.testkmp.data.playground.service.LocalInferenceService
import com.example.testkmp.domain.playground.model.InferenceRuntime
import com.example.testkmp.domain.playground.model.LocalInferenceError
import com.example.testkmp.domain.playground.model.ModelAvailability
import com.example.testkmp.domain.playground.model.ModelAvailabilityStatus
import com.example.testkmp.domain.playground.model.PlaygroundFinishReason
import com.example.testkmp.domain.playground.model.PlaygroundInferenceRequest
import com.example.testkmp.domain.playground.model.PlaygroundInferenceResponse
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class DefaultPlaygroundChatUseCaseTest {

    @Test
    fun send_blankPrompt_throwsEmptyResponse() = runTest {
        val useCase = createPlaygroundChatUseCase(
            service = FakeLocalInferenceService(
                availability = ModelAvailability(
                    status = ModelAvailabilityStatus.AVAILABLE,
                    runtime = InferenceRuntime.ON_DEVICE,
                ),
                response = PlaygroundInferenceResponse(text = "ok"),
            ),
        )

        assertFailsWith<LocalInferenceError.EmptyResponse> {
            useCase.send("   ")
        }
    }

    @Test
    fun send_request_returnsResponseText() = runTest {
        val useCase = createPlaygroundChatUseCase(
            service = FakeLocalInferenceService(
                availability = ModelAvailability(
                    status = ModelAvailabilityStatus.AVAILABLE,
                    runtime = InferenceRuntime.ON_DEVICE,
                ),
                response = PlaygroundInferenceResponse(
                    text = "Hello from model",
                    modelId = "test-model",
                    finishReason = PlaygroundFinishReason.STOP,
                ),
            ),
        )

        val response = useCase.send(
            PlaygroundInferenceRequest(prompt = "Hello")
        )

        assertEquals("Hello from model", response.text)
        assertEquals("test-model", response.modelId)
    }
}

private class FakeLocalInferenceService(
    private val availability: ModelAvailability,
    private val response: PlaygroundInferenceResponse,
) : LocalInferenceService {
    override fun modelAvailability(): ModelAvailability = availability

    override suspend fun respond(request: PlaygroundInferenceRequest): PlaygroundInferenceResponse = response
}
