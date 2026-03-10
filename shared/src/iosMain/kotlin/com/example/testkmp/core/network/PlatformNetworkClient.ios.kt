package com.example.testkmp.core.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.darwin.Darwin

internal actual fun platformNetworkClient(): NetworkClient = defaultNetworkClient()

internal actual fun platformHttpClient(): HttpClient = HttpClient(Darwin) {
	expectSuccess = false
}
