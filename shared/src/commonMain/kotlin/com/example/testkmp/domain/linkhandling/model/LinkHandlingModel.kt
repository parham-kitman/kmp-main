package com.example.testkmp.domain.linkhandling.model

enum class LinkFeature {
    AI_MODELS,
    MCP_SERVERS,
    SKILLS,
    NEWS,
    UNKNOWN,
}

data class LinkOpenContext(
    val feature: LinkFeature = LinkFeature.UNKNOWN,
    val source: String? = null,
)

enum class LinkOpenMode {
    IN_APP,
    EXTERNAL,
    BLOCK,
}

data class LinkOpenDecision(
    val mode: LinkOpenMode,
    val normalizedUrl: String? = null,
    val reason: String? = null,
)
