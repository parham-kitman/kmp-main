package com.example.testkmp.domain.playground.model

data class PlaygroundInferenceRequest(
    val prompt: String,
    val systemPrompt: String? = null,
    val temperature: Double? = null,
    val maxOutputTokens: Long? = null,
)

enum class PlaygroundFinishReason {
    STOP,
    LENGTH,
    SAFETY,
    OTHER,
}

data class PlaygroundInferenceResponse(
    val text: String,
    val modelId: String? = null,
    val finishReason: PlaygroundFinishReason = PlaygroundFinishReason.OTHER,
)
