package com.example.testkmp.domain.mcpservers.usecase

import com.example.testkmp.data.mcpservers.repository.MCPServersRepository
import com.example.testkmp.domain.mcpservers.model.MCPServer
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DefaultMCPServersUseCaseTest {

    @Test
    fun loadServers_success_updatesStateWithServers() = runTest {
        val expected = listOf(
            MCPServer(
                id = "acme/mcp-search",
                name = "MCP Search",
                category = "Developer Tools",
                capabilities = listOf("search"),
                summary = "Search tool",
                repositoryUrl = "https://github.com/acme/mcp-search",
                sourceLabel = "github/search",
            ),
        )

        val useCase = createMCPServersUseCase(
            repository = object : MCPServersRepository {
                override suspend fun fetchServers(): List<MCPServer> = expected
            },
        )

        useCase.loadServers()

        assertEquals(false, useCase.state.value.loading)
        assertEquals(expected, useCase.state.value.servers)
        assertEquals(null, useCase.state.value.errorMessage)
    }

    @Test
    fun loadServers_failure_setsErrorMessage() = runTest {
        val useCase = createMCPServersUseCase(
            repository = object : MCPServersRepository {
                override suspend fun fetchServers(): List<MCPServer> {
                    error("mcp-fetch-failed")
                }
            },
        )

        useCase.loadServers()

        assertEquals(false, useCase.state.value.loading)
        assertTrue(useCase.state.value.servers.isEmpty())
        assertEquals("mcp-fetch-failed", useCase.state.value.errorMessage)
    }
}
