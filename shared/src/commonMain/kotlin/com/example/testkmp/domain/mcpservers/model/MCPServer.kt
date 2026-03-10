package com.example.testkmp.domain.mcpservers.model

data class MCPServer(
    val id: String,
    val name: String,
    val category: String,
    val capabilities: List<String>,
    val summary: String,
    val repositoryUrl: String? = null,
    val sourceLabel: String = "Curated",
)
