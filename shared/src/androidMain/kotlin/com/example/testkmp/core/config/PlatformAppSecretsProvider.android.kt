package com.example.testkmp.core.config

private class AndroidAppSecretsProvider : AppSecretsProvider {
    override fun token(name: SecretName): SecretValue? {
        val value = when (name) {
            SecretName.REPLICATE_API_TOKEN -> {
                normalizedSecretOrNull(System.getenv("REPLICATE_API_TOKEN"))
                    ?: normalizedSecretOrNull(System.getProperty("REPLICATE_API_TOKEN"))
            }
        }

        return value?.let(::SecretValue)
    }

    override fun diagnostics(name: SecretName): SecretDiagnostics {
        val envToken = when (name) {
            SecretName.REPLICATE_API_TOKEN -> normalizedSecretOrNull(System.getenv("REPLICATE_API_TOKEN"))
        }

        if (envToken != null) {
            return SecretDiagnostics(
                source = SecretSource.ENVIRONMENT,
                preview = maskedSecretPreview(envToken),
                details = "Loaded from REPLICATE_API_TOKEN environment variable",
            )
        }

        val propToken = when (name) {
            SecretName.REPLICATE_API_TOKEN -> normalizedSecretOrNull(System.getProperty("REPLICATE_API_TOKEN"))
        }

        if (propToken != null) {
            return SecretDiagnostics(
                source = SecretSource.CONFIG,
                preview = maskedSecretPreview(propToken),
                details = "Loaded from JVM property REPLICATE_API_TOKEN",
            )
        }

        return SecretDiagnostics(
            source = SecretSource.MISSING,
            preview = "nil",
            details = "No token found in env or JVM properties",
        )
    }
}

internal actual fun platformAppSecretsProvider(): AppSecretsProvider = AndroidAppSecretsProvider()
