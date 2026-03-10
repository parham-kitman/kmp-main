package com.example.testkmp.data.aimodels.datasource

import com.example.testkmp.domain.aimodels.model.AIModel
import com.example.testkmp.domain.aimodels.model.AIModelDetail

internal interface HuggingFaceAIModelsDataSource {
    suspend fun searchModels(query: String, limit: Int, pipelineTag: String?): List<AIModel>
    suspend fun fetchModelDetail(modelId: String): AIModelDetail
}

internal interface ReplicateAIModelsDataSource {
    suspend fun listPublicModels(cursor: String?): ReplicateModelsPage
    suspend fun fetchModel(owner: String, name: String): AIModelDetail
}

internal data class ReplicateModelsPage(
    val results: List<AIModel>,
    val nextCursor: String?,
)
