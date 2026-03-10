package com.example.testkmp.core.config

internal expect fun platformAppSecretsProvider(): AppSecretsProvider

internal fun normalizedSecretOrNull(rawValue: String?): String? {
    val trimmed = rawValue?.trim().orEmpty()
    if (trimmed.isEmpty()) return null

    val unquoted = if (trimmed.length >= 2 && trimmed.first() == '"' && trimmed.last() == '"') {
        trimmed.substring(1, trimmed.length - 1)
    } else {
        trimmed
    }

    if (unquoted.isBlank()) return null
    if (unquoted.contains("$(")) return null

    return unquoted
}

internal fun maskedSecretPreview(secret: String): String {
    if (secret.isBlank()) return "empty"
    val prefix = secret.take(4)
    val suffix = secret.takeLast(4)
    return "$prefix…$suffix (len=${secret.length})"
}
