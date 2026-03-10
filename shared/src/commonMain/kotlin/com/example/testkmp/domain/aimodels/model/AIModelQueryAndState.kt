package com.example.testkmp.domain.aimodels.model

data class AIModelSearchQuery(
    val query: String,
    val limit: Int,
    val pipelineTag: String? = null,
    val source: AIModelCatalogSource = AIModelCatalogSource.HUGGING_FACE,
    val sortOrder: AIModelSortOrder = AIModelSortOrder.RELEVANCE,
)

enum class AIModelSortOrder {
    RELEVANCE,
    POPULARITY,
    NEWEST,
    NAME_ASC,
}

data class AIModelsUiState(
    val loading: Boolean = false,
    val models: List<AIModel> = emptyList(),
    val errorMessage: String? = null,
)
