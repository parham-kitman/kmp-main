package com.example.testkmp.data.aimodels.datasource

import com.example.testkmp.core.config.AppSecretsProvider
import com.example.testkmp.core.config.SecretDiagnostics
import com.example.testkmp.core.config.SecretName
import com.example.testkmp.core.config.SecretSource
import com.example.testkmp.core.config.SecretValue
import com.example.testkmp.core.network.ApiEndpoint
import com.example.testkmp.core.network.ApiResponse
import com.example.testkmp.core.network.NetworkClient
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class ReplicateAIModelsRemoteDataSourceTest {

    @Test
    fun listPublicModels_parsesCursorAndAppliesTokenHeader() = runTest {
        val network = RecordingNetworkClient(
            responseByPath = mapOf(
                "/v1/models" to """
                    {
                      "results": [
                        {
                          "owner": "stability-ai",
                          "name": "sdxl",
                          "description": "Image model",
                          "task": "text-to-image",
                          "run_count": 12,
                          "tags": ["text-to-image", "image"]
                        }
                      ],
                      "next": "https://api.replicate.com/v1/models?cursor=abc123"
                    }
                """.trimIndent()
            )
        )

        val datasource = ReplicateAIModelsRemoteDataSource(
            networkClient = network,
            secrets = StaticSecretsProvider("test-token")
        )

        val page = datasource.listPublicModels(cursor = null)

        assertEquals(1, page.results.size)
        assertEquals("stability-ai/sdxl", page.results.first().id)
        assertEquals("text-to-image", page.results.first().pipelineTag)
        assertEquals("abc123", page.nextCursor)
        assertEquals("Token test-token", network.lastEndpoint?.headers?.get("Authorization"))
        assertEquals("latest_version_created_at", network.lastEndpoint?.queryItems?.firstOrNull { it.name == "sort_by" }?.value)
        assertEquals("desc", network.lastEndpoint?.queryItems?.firstOrNull { it.name == "sort_direction" }?.value)
    }

    @Test
    fun fetchModel_mapsDetailFields() = runTest {
        val network = RecordingNetworkClient(
            responseByPath = mapOf(
                "/v1/models/owner-x/model-y" to """
                    {
                      "owner": "owner-x",
                      "name": "model-y",
                      "description": "A replicate model",
                      "task": "image-to-image",
                      "run_count": 345,
                      "private": false,
                      "disabled": true,
                                            "license_url": "https://replicate.com/license",
                                            "latest_version": {
                                                "id": "ver-42",
                                                "created_at": "2025-01-02T03:04:05.000Z"
                                            },
                      "tags": ["image-to-image", "diffusion"]
                    }
                """.trimIndent()
            )
        )

        val datasource = ReplicateAIModelsRemoteDataSource(
            networkClient = network,
            secrets = StaticSecretsProvider(null)
        )

        val detail = datasource.fetchModel(owner = "owner-x", name = "model-y")

        assertEquals("owner-x/model-y", detail.id)
        assertEquals("model-y", detail.name)
        assertEquals("Replicate", detail.provider)
        assertEquals("A replicate model", detail.subtitle)
        assertEquals("owner-x", detail.author)
        assertEquals("image-to-image", detail.pipelineTag)
        assertEquals(345, detail.runs)
        assertEquals(false, detail.isPrivate)
        assertEquals(true, detail.isDisabled)
        assertEquals("https://replicate.com/license", detail.license)
        assertEquals("ver-42", detail.revision)
        assertEquals(Instant.parse("2025-01-02T03:04:05.000Z").toEpochMilliseconds(), detail.lastUpdatedEpochMillis)
        assertEquals(listOf("image-to-image", "diffusion"), detail.tags)
        assertNull(network.lastEndpoint?.headers?.get("Authorization"))
    }

    @Test
    fun fetchModel_mapsDefaultExampleIntoReplicateExample() = runTest {
        val network = RecordingNetworkClient(
            responseByPath = mapOf(
                "/v1/models/owner-z/model-z" to """
                    {
                      "owner": "owner-z",
                      "name": "model-z",
                      "description": "A replicate model",
                      "task": "text-to-image",
                      "default_example": {
                        "id": "pred-1",
                        "status": "succeeded",
                        "created_at": "2025-01-02T03:00:00.000Z",
                        "completed_at": "2025-01-02T03:00:10.000Z",
                        "input": {
                          "prompt": "a cat",
                          "steps": 30
                        },
                        "metrics": {
                          "predict_time": 2.31,
                          "total_time": 4.2
                        },
                        "output": ["https://example.com/image.png"]
                      }
                    }
                """.trimIndent()
            )
        )

        val datasource = ReplicateAIModelsRemoteDataSource(
            networkClient = network,
            secrets = StaticSecretsProvider(null)
        )

        val detail = datasource.fetchModel(owner = "owner-z", name = "model-z")
        val example = assertNotNull(detail.replicateExample)

        assertEquals("pred-1", example.id)
        assertEquals("succeeded", example.status)
        assertEquals(Instant.parse("2025-01-02T03:00:00.000Z").toEpochMilliseconds(), example.createdAtEpochMillis)
        assertEquals(Instant.parse("2025-01-02T03:00:10.000Z").toEpochMilliseconds(), example.completedAtEpochMillis)
        assertEquals(listOf("https://example.com/image.png"), example.outputUrls)
        assertEquals("a cat", example.inputKeyValues.first { it.key == "prompt" }.value)
        assertEquals("30", example.inputKeyValues.first { it.key == "steps" }.value)
        assertEquals("2.31", example.metricsKeyValues.first { it.key == "predict_time" }.value)
    }

    private class RecordingNetworkClient(
        private val responseByPath: Map<String, String>
    ) : NetworkClient {
        var lastEndpoint: ApiEndpoint? = null

        override suspend fun request(endpoint: ApiEndpoint): ApiResponse {
            lastEndpoint = endpoint
            val json = responseByPath[endpoint.path]
                ?: error("No fake response for path ${endpoint.path}")

            return ApiResponse(
                statusCode = 200,
                body = json.encodeToByteArray(),
                headers = emptyMap(),
            )
        }
    }

    private class StaticSecretsProvider(
        private val token: String?
    ) : AppSecretsProvider {
        override fun token(name: SecretName): SecretValue? {
            return token?.let(::SecretValue)
        }

        override fun diagnostics(name: SecretName): SecretDiagnostics {
            return if (token == null) {
                SecretDiagnostics(SecretSource.MISSING, "nil", "missing")
            } else {
                SecretDiagnostics(SecretSource.CONFIG, "****", "configured")
            }
        }
    }
}
