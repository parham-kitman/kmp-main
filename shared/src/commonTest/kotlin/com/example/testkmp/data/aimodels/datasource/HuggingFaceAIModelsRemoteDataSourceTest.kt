package com.example.testkmp.data.aimodels.datasource

import com.example.testkmp.core.network.ApiEndpoint
import com.example.testkmp.core.network.ApiResponse
import com.example.testkmp.core.network.NetworkClient
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class HuggingFaceAIModelsRemoteDataSourceTest {

    @Test
    fun fetchModelDetail_mapsConfigAndStorage_whenSafetensorsMissing() = runTest {
        val network = RecordingNetworkClient(
            responseByPath = mapOf(
                "/api/models/meta-llama/Llama-3.1-8B-Instruct" to """
                    {
                      "id": "meta-llama/Llama-3.1-8B-Instruct",
                      "private": false,
                      "pipeline_tag": "text-generation",
                      "library_name": "transformers",
                      "tags": ["text-generation", "en"],
                      "downloads": 5882431,
                      "likes": 5477,
                      "author": "meta-llama",
                      "sha": "0e9e39f249a16976918f6564b8830bc894c89659",
                      "createdAt": "2024-07-23T12:00:00.000Z",
                      "lastModified": "2024-09-25T17:00:57.000Z",
                      "gated": "manual",
                      "disabled": false,
                      "config": {
                        "architectures": ["LlamaForCausalLM"],
                        "model_type": "llama"
                      },
                      "cardData": {
                        "language": ["en", "de", "fr"],
                        "license": "llama3.1",
                        "pipeline_tag": "text-generation"
                      },
                      "spaces": ["s1", "s2", "s3"],
                      "siblings": [{"rfilename":"a"}, {"rfilename":"b"}],
                      "usedStorage": 32123357950
                    }
                """.trimIndent()
            )
        )

        val datasource = HuggingFaceAIModelsRemoteDataSource(networkClient = network)

        val detail = datasource.fetchModelDetail("meta-llama/Llama-3.1-8B-Instruct")

        assertEquals("meta-llama/Llama-3.1-8B-Instruct", detail.id)
        assertEquals("transformers", detail.libraryName)
        assertEquals("text-generation", detail.pipelineTag)
        assertEquals(32123357950, detail.usedStorageBytes)
        assertEquals(3, detail.spaceCount)
        assertEquals(2, detail.fileCount)
        assertEquals("llama", detail.modelType)
        assertEquals(listOf("LlamaForCausalLM"), detail.architectures)
        assertEquals(listOf("en", "de", "fr"), detail.languages)
        assertEquals("llama3.1", detail.license)
        assertEquals(Instant.parse("2024-07-23T12:00:00.000Z").toEpochMilliseconds(), detail.createdAtEpochMillis)
        assertEquals(Instant.parse("2024-09-25T17:00:57.000Z").toEpochMilliseconds(), detail.lastUpdatedEpochMillis)
        assertNull(detail.safetensorsTotalBytes)
        assertNull(detail.parameterCount)
        assertNull(detail.precisionType)
    }

    @Test
    fun fetchModelDetail_mapsSafetensorsPrecisionAndParameterCount_whenPresent() = runTest {
        val network = RecordingNetworkClient(
            responseByPath = mapOf(
                "/api/models/acme/model-x" to """
                    {
                      "id": "acme/model-x",
                      "pipeline_tag": "text-generation",
                      "config": {
                        "architectures": ["SomeArch"],
                        "model_type": "decoder"
                      },
                      "safetensors": {
                        "total": "16067172352",
                        "parameters": {
                          "F16": "8.03B",
                          "BF16": "1.2B"
                        }
                      },
                      "usedStorage": "17000000000"
                    }
                """.trimIndent()
            )
        )

        val datasource = HuggingFaceAIModelsRemoteDataSource(networkClient = network)

        val detail = datasource.fetchModelDetail("acme/model-x")

        assertEquals(16067172352, detail.safetensorsTotalBytes)
        assertEquals(17000000000, detail.usedStorageBytes)
        assertEquals(8030000000, detail.parameterCount)
        assertEquals("F16", detail.precisionType)
        assertEquals("decoder", detail.modelType)
        assertEquals(listOf("SomeArch"), detail.architectures)
    }

    private class RecordingNetworkClient(
        private val responseByPath: Map<String, String>
    ) : NetworkClient {
        override suspend fun request(endpoint: ApiEndpoint): ApiResponse {
            val json = responseByPath[endpoint.path]
                ?: error("No fake response for path ${endpoint.path}")

            return ApiResponse(
                statusCode = 200,
                body = json.encodeToByteArray(),
                headers = emptyMap(),
            )
        }
    }
}
