package com.example.testkmp.core.config

internal interface AppSecretsProvider {
    fun token(name: SecretName): SecretValue?
    fun diagnostics(name: SecretName): SecretDiagnostics
}

internal enum class SecretName {
    REPLICATE_API_TOKEN,
}

internal data class SecretValue(
    val raw: String,
)

internal data class SecretDiagnostics(
    val source: SecretSource,
    val preview: String,
    val details: String,
) {
    val isConfigured: Boolean
        get() = source != SecretSource.MISSING
}

internal enum class SecretSource {
    ENVIRONMENT,
    CONFIG,
    MISSING,
}
