package com.example.testkmp.core.network

internal interface NetworkClient {
    suspend fun request(endpoint: ApiEndpoint): ApiResponse
}

internal data class ApiEndpoint(
    val scheme: String = "https",
    val host: String,
    val path: String,
    val queryItems: List<QueryItem> = emptyList(),
    val method: HttpMethod = HttpMethod.GET,
    val headers: Map<String, String> = emptyMap(),
    val body: ByteArray? = null,
    val timeoutMillis: Long = 30_000,
)

internal data class QueryItem(
    val name: String,
    val value: String,
)

internal enum class HttpMethod {
    GET,
    POST,
    PUT,
    PATCH,
    DELETE,
}

internal data class ApiResponse(
    val statusCode: Int,
    val body: ByteArray,
    val headers: Map<String, String> = emptyMap(),
)

internal sealed class NetworkError : Throwable() {
    data object InvalidUrl : NetworkError()
    data class RequestFailed(val causeError: Throwable) : NetworkError()
    data object InvalidResponse : NetworkError()
    data class UnsuccessfulStatusCode(val statusCode: Int) : NetworkError()
    data class DecodingFailed(val causeError: Throwable) : NetworkError()
}
