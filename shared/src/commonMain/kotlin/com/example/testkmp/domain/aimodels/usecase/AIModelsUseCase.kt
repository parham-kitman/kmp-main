package com.example.testkmp.domain.aimodels.usecase

import com.example.testkmp.data.aimodels.datasource.HuggingFaceAIModelsDataSource
import com.example.testkmp.data.aimodels.datasource.HuggingFaceAIModelsRemoteDataSource
import com.example.testkmp.data.aimodels.datasource.ReplicateAIModelsDataSource
import com.example.testkmp.data.aimodels.datasource.ReplicateAIModelsRemoteDataSource
import com.example.testkmp.data.aimodels.repository.AIModelsRepository
import com.example.testkmp.data.aimodels.repository.DefaultAIModelsRepository
import com.example.testkmp.core.network.platformNetworkClient
import com.example.testkmp.domain.aimodels.model.AIModelCatalogSource
import com.example.testkmp.domain.aimodels.model.AIModelDetail
import com.example.testkmp.domain.aimodels.model.AIModelSearchQuery
import com.example.testkmp.domain.aimodels.model.AIModelSortOrder
import com.example.testkmp.domain.aimodels.model.AIModelsUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

interface AIModelsUseCase {
    val state: StateFlow<AIModelsUiState>
    suspend fun loadInitial()
    suspend fun search(query: AIModelSearchQuery)
    suspend fun loadDetail(modelId: String, source: AIModelCatalogSource): AIModelDetail
}

fun createAIModelsUseCase(): AIModelsUseCase = DefaultAIModelsUseCase(
    repository = DefaultAIModelsRepository(
        huggingFaceDataSource = HuggingFaceAIModelsRemoteDataSource(platformNetworkClient()),
        replicateDataSource = ReplicateAIModelsRemoteDataSource(platformNetworkClient()),
    ),
    rankingPolicy = DefaultAIModelSearchRankingPolicy(),
)

class AIModelsUseCaseFactory {
    fun make(): AIModelsUseCase = createAIModelsUseCase()
}

internal fun createAIModelsUseCase(
    repository: AIModelsRepository,
    rankingPolicy: AIModelSearchRankingPolicy = DefaultAIModelSearchRankingPolicy(),
): AIModelsUseCase = DefaultAIModelsUseCase(repository, rankingPolicy)

internal class DefaultAIModelsUseCase(
    private val repository: AIModelsRepository,
    private val rankingPolicy: AIModelSearchRankingPolicy,
) : AIModelsUseCase {
    private val mutableState = MutableStateFlow(AIModelsUiState())
    override val state: StateFlow<AIModelsUiState> = mutableState.asStateFlow()

    override suspend fun loadInitial() {
        mutableState.value = mutableState.value.copy(loading = true, errorMessage = null)
        try {
            val models = rankingPolicy.rank(
                models = repository.fetchModels(),
                rawQuery = "",
                sortOrder = AIModelSortOrder.RELEVANCE,
            )
            mutableState.value = AIModelsUiState(
                loading = false,
                models = models,
                errorMessage = null,
            )
        } catch (error: CancellationException) {
            mutableState.value = mutableState.value.copy(loading = false)
            throw error
        } catch (error: Throwable) {
            mutableState.value = mutableState.value.copy(
                loading = false,
                errorMessage = error.message ?: "Unknown error",
            )
        }
    }

    override suspend fun search(query: AIModelSearchQuery) {
        mutableState.value = mutableState.value.copy(loading = true, errorMessage = null)
        try {
            val models = rankingPolicy.rank(
                models = repository.searchModels(query),
                rawQuery = query.query,
                sortOrder = query.sortOrder,
            )
            mutableState.value = AIModelsUiState(
                loading = false,
                models = models,
                errorMessage = null,
            )
        } catch (error: CancellationException) {
            mutableState.value = mutableState.value.copy(loading = false)
            throw error
        } catch (error: Throwable) {
            mutableState.value = mutableState.value.copy(
                loading = false,
                errorMessage = error.message ?: "Unknown error",
            )
        }
    }

    override suspend fun loadDetail(modelId: String, source: AIModelCatalogSource): AIModelDetail {
        return repository.fetchModelDetail(modelId, source)
    }
}
