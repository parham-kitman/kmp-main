package com.example.testkmp.domain.mcpservers.model

data class MCPServersUiState(
    val loading: Boolean = false,
    val servers: List<MCPServer> = emptyList(),
    val errorMessage: String? = null,
)
