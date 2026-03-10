package com.example.testkmp.core.config

private class WasmAppSecretsProvider : AppSecretsProvider {
    override fun token(name: SecretName): SecretValue? = null

    override fun diagnostics(name: SecretName): SecretDiagnostics = SecretDiagnostics(
        source = SecretSource.MISSING,
        preview = "nil",
        details = "No web secret provider configured",
    )
}

internal actual fun platformAppSecretsProvider(): AppSecretsProvider = WasmAppSecretsProvider()
