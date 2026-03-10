package com.example.testkmp.domain.playground.model

enum class ModelAvailabilityStatus {
    AVAILABLE,
    UNAVAILABLE,
}

enum class InferenceRuntime {
    ON_DEVICE,
    REMOTE,
    UNKNOWN,
}

data class ModelCapability(
    val modelId: String? = null,
    val supportsStreaming: Boolean = false,
    val maxContextTokens: Long? = null,
    val maxOutputTokens: Long? = null,
)

data class ModelAvailability(
    val status: ModelAvailabilityStatus,
    val runtime: InferenceRuntime = InferenceRuntime.UNKNOWN,
    val capability: ModelCapability? = null,
    val reason: String? = null,
)
