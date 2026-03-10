package com.example.testkmp.core.network

internal expect fun platformNetworkClient(): NetworkClient

internal fun defaultNetworkClient(): NetworkClient = KtorNetworkClient(platformHttpClient())

internal class UnsupportedPlatformNetworkClient(
    private val platformName: String,
) : NetworkClient {
    override suspend fun request(endpoint: ApiEndpoint): ApiResponse {
        throw NetworkError.RequestFailed(
            IllegalStateException("NetworkClient adapter is not implemented yet for $platformName."),
        )
    }
}
