package com.example.testkmp.core.network

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.request
import io.ktor.client.request.setBody
import io.ktor.http.URLProtocol
import io.ktor.http.appendPathSegments
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException

internal class KtorNetworkClient(
    private val httpClient: HttpClient,
) : NetworkClient {
    override suspend fun request(endpoint: ApiEndpoint): ApiResponse {
        val response = try {
            httpClient.request {
                configureFrom(endpoint)
            }
        } catch (error: CancellationException) {
            throw error
        } catch (error: Throwable) {
            throw NetworkError.RequestFailed(error)
        }

        val statusCode = response.status.value
        val body = try {
            response.body<ByteArray>()
        } catch (error: Throwable) {
            throw NetworkError.InvalidResponse
        }

        if (!response.status.isSuccess()) {
            throw NetworkError.UnsuccessfulStatusCode(statusCode)
        }

        return ApiResponse(
            statusCode = statusCode,
            body = body,
            headers = response.headers.entries().associate { (name, values) -> name to values.joinToString(",") },
        )
    }
}

private fun HttpRequestBuilder.configureFrom(endpoint: ApiEndpoint) {
    url {
        protocol = URLProtocol.createOrDefault(endpoint.scheme)
        host = endpoint.host

        val normalizedPath = endpoint.path.trim().trimStart('/').trimEnd('/')
        if (normalizedPath.isNotEmpty()) {
            appendPathSegments(normalizedPath.split('/'))
        }

        endpoint.queryItems.forEach { item ->
            parameters.append(item.name, item.value)
        }
    }

    method = endpoint.method.toKtorMethod()
    endpoint.headers.forEach { (name, value) ->
        headers.append(name, value)
    }

    if (endpoint.body != null) {
        setBody(endpoint.body)
    }
}

private fun HttpMethod.toKtorMethod(): io.ktor.http.HttpMethod {
    return when (this) {
        HttpMethod.GET -> io.ktor.http.HttpMethod.Get
        HttpMethod.POST -> io.ktor.http.HttpMethod.Post
        HttpMethod.PUT -> io.ktor.http.HttpMethod.Put
        HttpMethod.PATCH -> io.ktor.http.HttpMethod.Patch
        HttpMethod.DELETE -> io.ktor.http.HttpMethod.Delete
    }
}

internal expect fun platformHttpClient(): HttpClient
