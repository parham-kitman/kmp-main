package com.example.testkmp.core.network

import kotlinx.browser.window
import kotlinx.coroutines.await
import org.khronos.webgl.Int8Array
import org.w3c.fetch.Headers
import org.w3c.fetch.RequestInit

internal actual fun platformNetworkClient(): NetworkClient = WasmFetchNetworkClient()

private class WasmFetchNetworkClient : NetworkClient {
    override suspend fun request(endpoint: ApiEndpoint): ApiResponse {
        val url = buildUrl(endpoint)
        val requestInit = RequestInit(
            method = endpoint.method.name,
            headers = Headers().apply {
                endpoint.headers.forEach { (name, value) ->
                    set(name, value)
                }
            },
            body = endpoint.body?.decodeToString(),
        )

        val response = try {
            window.fetch(url, requestInit).await()
        } catch (error: Throwable) {
            throw NetworkError.RequestFailed(error)
        }

        val status = response.status.toInt()
        val bodyArrayBuffer = try {
            response.arrayBuffer().await()
        } catch (error: Throwable) {
            throw NetworkError.InvalidResponse
        }

        if (status !in 200..299) {
            throw NetworkError.UnsuccessfulStatusCode(status)
        }

        val jsBytes = Int8Array(bodyArrayBuffer)
        val bytes = ByteArray(jsBytes.length) { index -> jsBytes[index] }

        return ApiResponse(
            statusCode = status,
            body = bytes,
            headers = emptyMap(),
        )
    }
}

private fun buildUrl(endpoint: ApiEndpoint): String {
    val normalizedPath = endpoint.path.trim().trimStart('/')
    val query = endpoint.queryItems.joinToString("&") {
        "${it.name}=${it.value}"
    }
    val querySuffix = if (query.isBlank()) "" else "?$query"
    return "${endpoint.scheme}://${endpoint.host}/$normalizedPath$querySuffix"
}
