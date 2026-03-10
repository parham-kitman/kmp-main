package com.example.testkmp.domain.aimodels.model

data class AIModelDetail(
    val id: String,
    val name: String,
    val provider: String,
    val imageUrl: String? = null,
    val subtitle: String? = null,
    val author: String? = null,
    val libraryName: String? = null,
    val revision: String? = null,
    val pipelineTag: String? = null,
    val tags: List<String> = emptyList(),
    val likes: Int? = null,
    val downloads: Int? = null,
    val runs: Int? = null,
    val isPrivate: Boolean? = null,
    val isDisabled: Boolean? = null,
    val inferenceStatus: String? = null,
    val createdAtEpochMillis: Long? = null,
    val lastUpdatedEpochMillis: Long? = null,
    val gated: String? = null,
    val license: String? = null,
    val languages: List<String> = emptyList(),
    val fileCount: Int = 0,
    val spaceCount: Int = 0,
    val safetensorsTotalBytes: Long? = null,
    val usedStorageBytes: Long? = null,
    val parameterCount: Long? = null,
    val precisionType: String? = null,
    val modelType: String? = null,
    val architectures: List<String> = emptyList(),
    val replicateExample: AIModelReplicateExample? = null,
)

data class AIModelReplicateExample(
    val id: String? = null,
    val status: String? = null,
    val createdAtEpochMillis: Long? = null,
    val completedAtEpochMillis: Long? = null,
    val inputKeyValues: List<AIModelKeyValue> = emptyList(),
    val metricsKeyValues: List<AIModelKeyValue> = emptyList(),
    val outputUrls: List<String> = emptyList(),
)

data class AIModelKeyValue(
    val key: String,
    val value: String,
)
