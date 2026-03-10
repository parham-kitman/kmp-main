package com.example.testkmp.data.mcpservers.repository

import com.example.testkmp.data.mcpservers.cache.MCPServersCacheStore
import com.example.testkmp.data.mcpservers.datasource.GitHubCuratedMCPEntry
import com.example.testkmp.data.mcpservers.datasource.GitHubMCPDataSource
import com.example.testkmp.domain.mcpservers.model.MCPServer
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DefaultMCPServersRepositoryTest {

    @Test
    fun fetchServers_mergesSeedAndDiscovered_andDedupesById() = runTest {
        val cache = FakeMCPServersCacheStore()
        val repository = DefaultMCPServersRepository(
            dataSource = FakeGitHubMCPDataSource(
                entries = listOf(
                    GitHubCuratedMCPEntry(
                        repositoryFullName = "modelcontextprotocol/servers",
                        displayName = "MCP Servers Duplicate",
                        repositoryUrl = "https://github.com/modelcontextprotocol/servers",
                        summary = "Duplicate official entry",
                        sourceListIdentifier = "github/search",
                    ),
                    GitHubCuratedMCPEntry(
                        repositoryFullName = "acme/mcp-postgres",
                        displayName = "MCP Postgres",
                        repositoryUrl = "https://github.com/acme/mcp-postgres",
                        summary = "Postgres database MCP server",
                        sourceListIdentifier = "github/search",
                    ),
                ),
            ),
            cacheStore = cache,
        )

        val servers = repository.fetchServers()

        assertTrue(servers.any { it.id == "modelcontextprotocol/servers" })
        assertTrue(servers.any { it.id == "acme/mcp-postgres" })
        assertEquals(1, servers.count { it.id == "modelcontextprotocol/servers" })
        assertTrue(cache.replacedServers.isNotEmpty())
    }

    @Test
    fun fetchServers_returnsSeedWhenDataSourceFails() = runTest {
        val cache = FakeMCPServersCacheStore()
        val repository = DefaultMCPServersRepository(
            dataSource = FakeGitHubMCPDataSource(error = IllegalStateException("boom")),
            cacheStore = cache,
        )

        val servers = repository.fetchServers()

        assertTrue(servers.isNotEmpty())
        assertTrue(servers.any { it.id == "modelcontextprotocol/servers" })
        assertTrue(servers.any { it.sourceLabel == "Seed" || it.sourceLabel == "Official" })
    }

    @Test
    fun fetchServers_usesCachedSecondaryWhenRemoteFails() = runTest {
        val cachedServer = MCPServer(
            id = "acme/cached-server",
            name = "Cached Server",
            category = "Curated",
            capabilities = listOf("tools"),
            summary = "Cached summary",
            repositoryUrl = "https://github.com/acme/cached-server",
            sourceLabel = "cache",
        )
        val cache = FakeMCPServersCacheStore(initialServers = listOf(cachedServer))

        val repository = DefaultMCPServersRepository(
            dataSource = FakeGitHubMCPDataSource(error = IllegalStateException("boom")),
            cacheStore = cache,
        )

        val servers = repository.fetchServers()

        assertTrue(servers.any { it.id == "acme/cached-server" })
        assertTrue(servers.any { it.id == "modelcontextprotocol/servers" })
    }

    private class FakeGitHubMCPDataSource(
        private val entries: List<GitHubCuratedMCPEntry> = emptyList(),
        private val error: Throwable? = null,
    ) : GitHubMCPDataSource {
        override suspend fun fetchCuratedEntries(limit: Int): List<GitHubCuratedMCPEntry> {
            error?.let { throw it }
            return entries.take(limit)
        }
    }

    private class FakeMCPServersCacheStore(
        initialServers: List<MCPServer> = emptyList(),
    ) : MCPServersCacheStore {
        private var servers: List<MCPServer> = initialServers
        var replacedServers: List<MCPServer> = emptyList()

        override fun fetchServers(): List<MCPServer> = servers

        override fun replaceServers(servers: List<MCPServer>) {
            this.servers = servers
            this.replacedServers = servers
        }
    }
}
