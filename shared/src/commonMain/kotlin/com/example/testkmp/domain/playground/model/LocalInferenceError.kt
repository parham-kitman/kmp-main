package com.example.testkmp.domain.playground.model

sealed class LocalInferenceError : Throwable() {
    data class ModelUnavailable(val reason: String) : LocalInferenceError()
    data object RequestInProgress : LocalInferenceError()
    data object EmptyResponse : LocalInferenceError()
}
