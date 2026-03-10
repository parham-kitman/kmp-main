package com.example.testkmp.domain.aimodels.model

data class AIModel(
    val id: String,
    val name: String,
    val provider: String,
    val imageUrl: String? = null,
    val author: String? = null,
    val tags: List<String> = emptyList(),
    val summary: String,
    val pipelineTag: String? = null,
    val likes: Int? = null,
    val downloads: Int? = null,
    val runs: Int? = null,
    val lastUpdatedEpochMillis: Long? = null,
    val gated: String? = null,
    val rankingScore: Double? = null,
    val rankingReasons: List<String> = emptyList(),
)
