package com.example.testkmp.domain.aimodels.usecase

import com.example.testkmp.data.aimodels.repository.AIModelsRepository
import com.example.testkmp.domain.aimodels.model.AIModel
import com.example.testkmp.domain.aimodels.model.AIModelCatalogSource
import com.example.testkmp.domain.aimodels.model.AIModelDetail
import com.example.testkmp.domain.aimodels.model.AIModelSearchQuery
import com.example.testkmp.domain.aimodels.model.AIModelSortOrder
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class DefaultAIModelsUseCaseTest {

    @Test
    fun loadInitial_updatesStateWithModels() = runTest {
        val expected = listOf(AIModel(id = "m1", name = "Model 1", provider = "HF", summary = "s"))
        val useCase = createAIModelsUseCase(
            repository = object : AIModelsRepository {
                override suspend fun fetchModels(): List<AIModel> = expected
                override suspend fun searchModels(query: AIModelSearchQuery): List<AIModel> = emptyList()
                override suspend fun fetchModelDetail(modelId: String, source: AIModelCatalogSource): AIModelDetail {
                    return AIModelDetail(id = modelId, name = modelId, provider = "HF")
                }
            },
        )

        useCase.loadInitial()

        assertEquals(false, useCase.state.value.loading)
        assertEquals(expected.map { it.id }, useCase.state.value.models.map { it.id })
        kotlin.test.assertTrue(useCase.state.value.models.all { it.rankingScore != null })
        assertEquals(null, useCase.state.value.errorMessage)
    }

    @Test
    fun search_failure_setsErrorMessage() = runTest {
        val useCase = createAIModelsUseCase(
            repository = object : AIModelsRepository {
                override suspend fun fetchModels(): List<AIModel> = emptyList()
                override suspend fun searchModels(query: AIModelSearchQuery): List<AIModel> {
                    error("search failed")
                }
                override suspend fun fetchModelDetail(modelId: String, source: AIModelCatalogSource): AIModelDetail {
                    return AIModelDetail(id = modelId, name = modelId, provider = "HF")
                }
            },
        )

        useCase.search(AIModelSearchQuery(query = "abc", limit = 10))

        assertEquals(false, useCase.state.value.loading)
        assertEquals("search failed", useCase.state.value.errorMessage)
    }

    @Test
    fun search_success_ranksAndAddsReasons() = runTest {
        val useCase = createAIModelsUseCase(
            repository = object : AIModelsRepository {
                override suspend fun fetchModels(): List<AIModel> = emptyList()
                override suspend fun searchModels(query: AIModelSearchQuery): List<AIModel> {
                    return listOf(
                        AIModel(
                            id = "replicate/alpha-image",
                            name = "Alpha Image",
                            provider = "Replicate",
                            summary = "Image model",
                            tags = listOf("text-to-image"),
                            runs = 1000,
                            lastUpdatedEpochMillis = 0L,
                        ),
                        AIModel(
                            id = "hf/mistral-7b-instruct",
                            name = "Mistral 7B Instruct",
                            provider = "Hugging Face",
                            summary = "Instruction tuned LLM",
                            tags = listOf("chat", "instruct"),
                            downloads = 600_000,
                            lastUpdatedEpochMillis = 4102444800000L, // far future to keep freshness deterministic
                        ),
                    )
                }
                override suspend fun fetchModelDetail(modelId: String, source: AIModelCatalogSource): AIModelDetail {
                    return AIModelDetail(id = modelId, name = modelId, provider = "HF")
                }
            },
        )

        useCase.search(AIModelSearchQuery(query = "instruct", limit = 10))

        val models = useCase.state.value.models
        assertEquals("hf/mistral-7b-instruct", models.first().id)
        kotlin.test.assertTrue(models.first().rankingScore != null)
        kotlin.test.assertTrue(models.first().rankingReasons.isNotEmpty())
    }

    @Test
    fun search_popularitySort_ordersByPopularity() = runTest {
        val useCase = createAIModelsUseCase(
            repository = object : AIModelsRepository {
                override suspend fun fetchModels(): List<AIModel> = emptyList()
                override suspend fun searchModels(query: AIModelSearchQuery): List<AIModel> {
                    return listOf(
                        AIModel(
                            id = "replicate/high-runs",
                            name = "High Runs",
                            provider = "Replicate",
                            summary = "Popular model",
                            runs = 500_000,
                        ),
                        AIModel(
                            id = "hf/high-downloads",
                            name = "High Downloads",
                            provider = "Hugging Face",
                            summary = "Also popular",
                            downloads = 20_000,
                        ),
                    )
                }

                override suspend fun fetchModelDetail(modelId: String, source: AIModelCatalogSource): AIModelDetail {
                    return AIModelDetail(id = modelId, name = modelId, provider = "HF")
                }
            },
        )

        useCase.search(
            AIModelSearchQuery(
                query = "",
                limit = 10,
                sortOrder = AIModelSortOrder.POPULARITY,
            ),
        )

        val models = useCase.state.value.models
        assertEquals("replicate/high-runs", models.first().id)
    }
}
