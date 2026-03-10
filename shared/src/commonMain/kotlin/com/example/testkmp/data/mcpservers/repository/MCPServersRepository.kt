package com.example.testkmp.data.mcpservers.repository

import com.example.testkmp.data.mcpservers.cache.MCPServersCacheStore
import com.example.testkmp.data.mcpservers.datasource.GitHubCuratedMCPEntry
import com.example.testkmp.data.mcpservers.datasource.GitHubMCPDataSource
import com.example.testkmp.domain.mcpservers.model.MCPServer
import kotlinx.coroutines.CancellationException

internal interface MCPServersRepository {
    suspend fun fetchServers(): List<MCPServer>
}

internal class DefaultMCPServersRepository(
    private val dataSource: GitHubMCPDataSource,
    private val cacheStore: MCPServersCacheStore,
) : MCPServersRepository {
    private val defaultLimit = 100

    override suspend fun fetchServers(): List<MCPServer> {
        val curated = curatedSeedServers
        val cached = readCachedServersSafely()

        return try {
            val discovered = dataSource.fetchCuratedEntries(limit = defaultLimit).map { it.toDomain() }
            val merged = mergeServers(primary = curated, secondary = discovered)
            writeCachedServersSafely(merged)
            merged
        } catch (error: CancellationException) {
            throw error
        } catch (_: Throwable) {
            if (cached.isNotEmpty()) {
                mergeServers(primary = curated, secondary = cached)
            } else {
                writeCachedServersSafely(curated)
                curated
            }
        }
    }

    private fun readCachedServersSafely(): List<MCPServer> {
        return try {
            cacheStore.fetchServers()
        } catch (_: Throwable) {
            emptyList()
        }
    }

    private fun writeCachedServersSafely(servers: List<MCPServer>) {
        try {
            cacheStore.replaceServers(servers)
        } catch (_: Throwable) {
            // Ignore cache persistence failures; network/source data remains primary.
        }
    }

    private fun mergeServers(primary: List<MCPServer>, secondary: List<MCPServer>): List<MCPServer> {
        val seen = linkedSetOf<String>()
        val merged = mutableListOf<MCPServer>()

        for (server in primary + secondary) {
            val key = server.id.lowercase()
            if (!seen.add(key)) continue
            merged += server
        }

        return merged.sortedWith(
            compareBy<MCPServer> { it.category.lowercase() }
                .thenBy { it.name.lowercase() },
        )
    }

    private fun GitHubCuratedMCPEntry.toDomain(): MCPServer {
        val normalizedSummary = (summary ?: "").lowercase()

        return MCPServer(
            id = repositoryFullName,
            name = displayName,
            category = resolvedCategory(normalizedSummary),
            capabilities = resolvedCapabilities(normalizedSummary),
            summary = summary ?: "Curated MCP server from GitHub discovery.",
            repositoryUrl = repositoryUrl,
            sourceLabel = sourceListIdentifier,
        )
    }

    private fun resolvedCategory(summary: String): String {
        return when {
            summary.contains("github") || summary.contains("gitlab") || summary.contains("scm") -> "SCM"
            summary.contains("postgres") || summary.contains("sqlite") || summary.contains("mysql") || summary.contains("database") || summary.contains("vector") -> "Databases"
            summary.contains("slack") || summary.contains("notion") || summary.contains("jira") || summary.contains("discord") -> "Productivity"
            summary.contains("browser") || summary.contains("web") || summary.contains("crawl") || summary.contains("scrape") -> "Web"
            summary.contains("filesystem") || summary.contains("file system") || summary.contains("developer") -> "Developer Tools"
            else -> "Curated"
        }
    }

    private fun resolvedCapabilities(summary: String): List<String> {
        val values = linkedSetOf<String>()
        val keywordMappings = listOf(
            "filesystem" to "filesystem",
            "file system" to "filesystem",
            "github" to "github",
            "gitlab" to "gitlab",
            "search" to "search",
            "browser" to "browser",
            "web" to "browser",
            "postgres" to "postgres",
            "sqlite" to "sqlite",
            "slack" to "slack",
            "notion" to "notion",
            "jira" to "jira",
            "discord" to "discord",
            "vector" to "vector",
            "tool" to "tools",
        )

        for ((keyword, mapped) in keywordMappings) {
            if (summary.contains(keyword)) {
                values += mapped
            }
        }

        if (values.isEmpty()) {
            values += "tools"
        }

        return values.toList()
    }

    private val curatedSeedServers: List<MCPServer>
        get() = listOf(
            MCPServer(
                id = "modelcontextprotocol/servers",
                name = "modelcontextprotocol/servers",
                category = "Official",
                capabilities = listOf("filesystem", "search", "tools"),
                summary = "Reference MCP server collection maintained by the MCP project.",
                repositoryUrl = "https://github.com/modelcontextprotocol/servers",
                sourceLabel = "Official",
            ),
            MCPServer(
                id = "filesystem",
                name = "Filesystem MCP",
                category = "Developer Tools",
                capabilities = listOf("read", "write", "search"),
                summary = "Read and write workspace files in a controlled sandbox.",
                sourceLabel = "Seed",
            ),
            MCPServer(
                id = "github",
                name = "GitHub MCP",
                category = "SCM",
                capabilities = listOf("repos", "issues", "pull requests"),
                summary = "Browse repositories and manage collaboration workflows.",
                sourceLabel = "Seed",
            ),
        )
}
