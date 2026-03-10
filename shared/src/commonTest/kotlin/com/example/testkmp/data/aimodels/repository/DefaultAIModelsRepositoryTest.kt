package com.example.testkmp.data.aimodels.repository

import com.example.testkmp.data.aimodels.datasource.HuggingFaceAIModelsDataSource
import com.example.testkmp.data.aimodels.datasource.ReplicateAIModelsDataSource
import com.example.testkmp.data.aimodels.datasource.ReplicateModelsPage
import com.example.testkmp.domain.aimodels.model.AIModel
import com.example.testkmp.domain.aimodels.model.AIModelCatalogSource
import com.example.testkmp.domain.aimodels.model.AIModelDetail
import com.example.testkmp.domain.aimodels.model.AIModelSearchQuery
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class DefaultAIModelsRepositoryTest {

    @Test
    fun fetchModels_usesDefaultHuggingFaceQueryAndLimit() = runTest {
        val huggingFace = FakeHuggingFaceDataSource()
        val repository = DefaultAIModelsRepository(
            huggingFaceDataSource = huggingFace,
            replicateDataSource = FakeReplicateDataSource(),
        )

        repository.fetchModels()

        assertEquals("instruct", huggingFace.lastSearchQuery)
        assertEquals(20, huggingFace.lastSearchLimit)
        assertEquals(null, huggingFace.lastSearchPipelineTag)
    }

    @Test
    fun searchReplicate_filtersAndDedupesAndRespectsLimit() = runTest {
        val repository = DefaultAIModelsRepository(
            huggingFaceDataSource = FakeHuggingFaceDataSource(),
            replicateDataSource = FakeReplicateDataSource(
                pages = listOf(
                    ReplicateModelsPage(
                        results = listOf(
                            model(id = "a/one", name = "One", summary = "chat model", pipelineTag = "text-generation"),
                            model(id = "a/one", name = "One duplicate", summary = "chat model", pipelineTag = "text-generation"),
                            model(id = "b/two", name = "Two", summary = "image model", pipelineTag = "image-to-image"),
                        ),
                        nextCursor = "cursor-2",
                    ),
                    ReplicateModelsPage(
                        results = listOf(
                            model(id = "c/three", name = "Three", summary = "chat assistant", pipelineTag = "text-generation"),
                        ),
                        nextCursor = null,
                    ),
                ),
            ),
        )

        val results = repository.searchModels(
            AIModelSearchQuery(
                query = "chat",
                limit = 2,
                pipelineTag = "text-generation",
                source = AIModelCatalogSource.REPLICATE,
            ),
        )

        assertEquals(listOf("a/one", "c/three"), results.map { it.id })
    }

    @Test
    fun fetchReplicateDetail_requiresOwnerNameFormat() = runTest {
        val repository = DefaultAIModelsRepository(
            huggingFaceDataSource = FakeHuggingFaceDataSource(),
            replicateDataSource = FakeReplicateDataSource(),
        )

        assertFailsWith<IllegalArgumentException> {
            repository.fetchModelDetail(
                modelId = "invalid-id",
                source = AIModelCatalogSource.REPLICATE,
            )
        }
    }

    private fun model(
        id: String,
        name: String,
        summary: String,
        pipelineTag: String?,
    ): AIModel = AIModel(
        id = id,
        name = name,
        provider = "Replicate",
        summary = summary,
        pipelineTag = pipelineTag,
    )

    private class FakeHuggingFaceDataSource : HuggingFaceAIModelsDataSource {
        var lastSearchQuery: String? = null
        var lastSearchLimit: Int? = null
        var lastSearchPipelineTag: String? = null

        override suspend fun searchModels(query: String, limit: Int, pipelineTag: String?): List<AIModel> {
            lastSearchQuery = query
            lastSearchLimit = limit
            lastSearchPipelineTag = pipelineTag
            return emptyList()
        }

        override suspend fun fetchModelDetail(modelId: String): AIModelDetail {
            return AIModelDetail(id = modelId, name = modelId, provider = "HF")
        }
    }

    private class FakeReplicateDataSource(
        private val pages: List<ReplicateModelsPage> = emptyList(),
    ) : ReplicateAIModelsDataSource {
        private var index = 0

        override suspend fun listPublicModels(cursor: String?): ReplicateModelsPage {
            if (index >= pages.size) return ReplicateModelsPage(emptyList(), null)
            return pages[index++]
        }

        override suspend fun fetchModel(owner: String, name: String): AIModelDetail {
            return AIModelDetail(id = "$owner/$name", name = name, provider = "Replicate")
        }
    }
}
