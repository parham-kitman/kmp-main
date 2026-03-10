package com.example.testkmp.data.aimodels.repository

import com.example.testkmp.data.aimodels.datasource.HuggingFaceAIModelsDataSource
import com.example.testkmp.data.aimodels.datasource.ReplicateAIModelsDataSource
import com.example.testkmp.domain.aimodels.model.AIModel
import com.example.testkmp.domain.aimodels.model.AIModelCatalogSource
import com.example.testkmp.domain.aimodels.model.AIModelDetail
import com.example.testkmp.domain.aimodels.model.AIModelSearchQuery

internal interface AIModelsRepository {
    suspend fun fetchModels(): List<AIModel>
    suspend fun searchModels(query: AIModelSearchQuery): List<AIModel>
    suspend fun fetchModelDetail(modelId: String, source: AIModelCatalogSource): AIModelDetail
}

internal class DefaultAIModelsRepository(
    private val huggingFaceDataSource: HuggingFaceAIModelsDataSource,
    private val replicateDataSource: ReplicateAIModelsDataSource,
) : AIModelsRepository {
    private val defaultQuery = "instruct"
    private val defaultLimit = 20

    override suspend fun fetchModels(): List<AIModel> {
        return searchModels(
            query = AIModelSearchQuery(
                query = defaultQuery,
                limit = defaultLimit,
                source = AIModelCatalogSource.HUGGING_FACE,
            ),
        )
    }

    override suspend fun searchModels(query: AIModelSearchQuery): List<AIModel> {
        val normalizedQuery = query.query.trim()
        val normalizedQueryLower = normalizedQuery.lowercase()
        val resolvedLimit = query.limit.coerceAtLeast(1)

        return when (query.source) {
            AIModelCatalogSource.HUGGING_FACE -> {
                val resolvedQuery = if (normalizedQuery.isBlank()) defaultQuery else normalizedQuery
                huggingFaceDataSource.searchModels(
                    query = resolvedQuery,
                    limit = resolvedLimit,
                    pipelineTag = query.pipelineTag,
                )
            }

            AIModelCatalogSource.REPLICATE -> {
                val collected = mutableListOf<AIModel>()
                val seenModelIds = mutableSetOf<String>()
                var cursor: String? = null
                var visitedPageCount = 0
                val maxPagesToScan = 25

                while (collected.size < resolvedLimit && visitedPageCount < maxPagesToScan) {
                    val page = replicateDataSource.listPublicModels(cursor)

                    val filtered = page.results.filter { model ->
                        val queryPasses = if (normalizedQueryLower.isBlank()) {
                            true
                        } else {
                            val haystack = listOf(
                                model.id,
                                model.name,
                                model.author.orEmpty(),
                                model.summary,
                                model.tags.joinToString(" "),
                            ).joinToString(" ").lowercase()
                            haystack.contains(normalizedQueryLower)
                        }

                        val taskPasses = query.pipelineTag?.let { model.pipelineTag == it } ?: true
                        queryPasses && taskPasses
                    }

                    for (model in filtered) {
                        if (seenModelIds.add(model.id)) {
                            collected += model
                            if (collected.size >= resolvedLimit) break
                        }
                    }

                    val next = page.nextCursor ?: break
                    cursor = next
                    visitedPageCount += 1
                }

                collected.take(resolvedLimit)
            }
        }
    }

    override suspend fun fetchModelDetail(modelId: String, source: AIModelCatalogSource): AIModelDetail {
        return when (source) {
            AIModelCatalogSource.HUGGING_FACE -> huggingFaceDataSource.fetchModelDetail(modelId)
            AIModelCatalogSource.REPLICATE -> {
                val (owner, name) = parseReplicateModelIdentifier(modelId)
                replicateDataSource.fetchModel(owner = owner, name = name)
            }
        }
    }

    private fun parseReplicateModelIdentifier(modelId: String): Pair<String, String> {
        val parts = modelId.split('/', limit = 2)
        require(parts.size == 2 && parts[0].isNotBlank() && parts[1].isNotBlank()) {
            "Replicate model id must be in owner/name format."
        }
        return parts[0] to parts[1]
    }
}
