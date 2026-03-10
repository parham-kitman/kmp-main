package com.example.testkmp.core.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp

internal actual fun platformNetworkClient(): NetworkClient = defaultNetworkClient()

internal actual fun platformHttpClient(): HttpClient = HttpClient(OkHttp) {
	expectSuccess = false
}
