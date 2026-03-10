package com.example.testkmp.core.config

import platform.Foundation.NSBundle
import platform.Foundation.NSProcessInfo

private class IOSAppSecretsProvider : AppSecretsProvider {
    override fun token(name: SecretName): SecretValue? {
        val value = when (name) {
            SecretName.REPLICATE_API_TOKEN -> {
                normalizedSecretOrNull(processEnvironmentToken("REPLICATE_API_TOKEN"))
                    ?: normalizedSecretOrNull(infoPlistToken("REPLICATE_API_TOKEN"))
            }
        }

        return value?.let(::SecretValue)
    }

    override fun diagnostics(name: SecretName): SecretDiagnostics {
        val environmentToken = when (name) {
            SecretName.REPLICATE_API_TOKEN -> normalizedSecretOrNull(processEnvironmentToken("REPLICATE_API_TOKEN"))
        }

        if (environmentToken != null) {
            return SecretDiagnostics(
                source = SecretSource.ENVIRONMENT,
                preview = maskedSecretPreview(environmentToken),
                details = "Loaded from REPLICATE_API_TOKEN environment variable",
            )
        }

        val infoToken = when (name) {
            SecretName.REPLICATE_API_TOKEN -> normalizedSecretOrNull(infoPlistToken("REPLICATE_API_TOKEN"))
        }

        if (infoToken != null) {
            return SecretDiagnostics(
                source = SecretSource.CONFIG,
                preview = maskedSecretPreview(infoToken),
                details = "Loaded from Info.plist key REPLICATE_API_TOKEN",
            )
        }

        return SecretDiagnostics(
            source = SecretSource.MISSING,
            preview = "nil",
            details = "No token found in env or Info.plist",
        )
    }

    private fun processEnvironmentToken(key: String): String? {
        val env = NSProcessInfo.processInfo.environment
        return env[key] as? String
    }

    private fun infoPlistToken(key: String): String? {
        return NSBundle.mainBundle.objectForInfoDictionaryKey(key) as? String
    }
}

internal actual fun platformAppSecretsProvider(): AppSecretsProvider = IOSAppSecretsProvider()
