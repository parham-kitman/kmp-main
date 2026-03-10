package com.example.testkmp.data.mcpservers.datasource

import com.example.testkmp.core.network.ApiEndpoint
import com.example.testkmp.core.network.ApiResponse
import com.example.testkmp.core.network.NetworkClient
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class GitHubMCPRemoteDataSourceTest {

    @Test
    fun fetchCuratedEntries_parsesWongStyleMarkdown() = runTest {
        val network = RecordingNetworkClient(
            responseByRoute = mapOf(
                route("raw.githubusercontent.com", "/wong2/awesome-mcp-servers/main/README.md") to """
                    ## MCP Servers

                    - [Filesystem MCP](https://github.com/modelcontextprotocol/servers) - Read and write workspace files.
                    - [Postgres MCP](https://github.com/acme/mcp-postgres) - Postgres database tools.
                """.trimIndent(),
                route("raw.githubusercontent.com", "/appcypher/awesome-mcp-servers/main/README.md") to """
                    ## Empty
                """.trimIndent(),
            ),
        )

        val dataSource = GitHubMCPRemoteDataSource(network)

        val entries = dataSource.fetchCuratedEntries(limit = 20)

        assertTrue(entries.any { it.repositoryFullName == "modelcontextprotocol/servers" && it.displayName == "Filesystem MCP" })
        assertTrue(entries.any { it.repositoryFullName == "acme/mcp-postgres" && it.displayName == "Postgres MCP" })
    }

    @Test
    fun fetchCuratedEntries_parsesAppcypherStyleMarkdown() = runTest {
        val network = RecordingNetworkClient(
            responseByRoute = mapOf(
                route("raw.githubusercontent.com", "/wong2/awesome-mcp-servers/main/README.md") to """
                    ## Empty
                """.trimIndent(),
                route("raw.githubusercontent.com", "/appcypher/awesome-mcp-servers/main/README.md") to """
                    ## MCP Servers

                    - Useful tools [GitHub MCP](https://github.com/acme/github-mcp) - SCM and repository automation.
                    - Useful tools [Web MCP](https://github.com/acme/web-mcp) - Browser and scraping tools.
                """.trimIndent(),
            ),
        )

        val dataSource = GitHubMCPRemoteDataSource(network)

        val entries = dataSource.fetchCuratedEntries(limit = 20)

        val githubMcp = entries.firstOrNull { it.repositoryFullName == "acme/github-mcp" }
        assertNotNull(githubMcp)
        assertEquals("GitHub MCP", githubMcp.displayName)
        assertEquals("SCM and repository automation.", githubMcp.summary)

        assertTrue(entries.any { it.repositoryFullName == "acme/web-mcp" && it.displayName == "Web MCP" })
    }

    @Test
    fun fetchCuratedEntries_dedupesAcrossSources_andMergesSourceLabels() = runTest {
        val network = RecordingNetworkClient(
            responseByRoute = mapOf(
                route("raw.githubusercontent.com", "/wong2/awesome-mcp-servers/main/README.md") to """
                    - [GitHub MCP](https://github.com/acme/github-mcp) - Official automation tools.
                    - [Filesystem MCP](https://github.com/acme/filesystem-mcp) - File operations.
                """.trimIndent(),
                route("raw.githubusercontent.com", "/appcypher/awesome-mcp-servers/main/README.md") to """
                    - Additional list [GitHub MCP](https://github.com/acme/github-mcp) - Duplicate from another source.
                """.trimIndent(),
            ),
        )

        val dataSource = GitHubMCPRemoteDataSource(network)

        val entries = dataSource.fetchCuratedEntries(limit = 20)

        assertEquals(2, entries.size)
        val deduped = entries.firstOrNull { it.repositoryFullName == "acme/github-mcp" }
        assertNotNull(deduped)
        assertEquals(
            "wong2/awesome-mcp-servers + appcypher/awesome-mcp-servers",
            deduped.sourceListIdentifier,
        )
    }

    private fun route(host: String, path: String): String = "$host|$path"

    private class RecordingNetworkClient(
        private val responseByRoute: Map<String, String>,
    ) : NetworkClient {
        override suspend fun request(endpoint: ApiEndpoint): ApiResponse {
            val key = "${endpoint.host}|${endpoint.path}"
            val body = responseByRoute[key] ?: error("No fake response for route $key")
            return ApiResponse(
                statusCode = 200,
                body = body.encodeToByteArray(),
                headers = emptyMap(),
            )
        }
    }
}
