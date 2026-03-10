package com.example.testkmp.data.mcpservers.cache

import app.cash.sqldelight.db.SqlDriver
import com.example.testkmp.db.cache.SharedCacheDatabase
import com.example.testkmp.domain.mcpservers.model.MCPServer
import kotlinx.datetime.Clock

internal interface MCPServersCacheStore {
    fun fetchServers(): List<MCPServer>
    fun replaceServers(servers: List<MCPServer>)
}

internal class SqlDelightMCPServersCacheStore(
    driver: SqlDriver,
) : MCPServersCacheStore {
    private val database = SharedCacheDatabase(driver)
    private val queries = database.mcpServersQueries
    private val capabilitiesDelimiter = "\u001F"

    override fun fetchServers(): List<MCPServer> {
        return queries.selectAll().executeAsList().map { row ->
            MCPServer(
                id = row.id,
                name = row.name,
                category = row.category,
                capabilities = decodeCapabilities(row.capabilities_json),
                summary = row.summary,
                repositoryUrl = row.repository_url,
                sourceLabel = row.source_label,
            )
        }
    }

    override fun replaceServers(servers: List<MCPServer>) {
        queries.transaction {
            queries.deleteAll()
            val now = currentTimeMillis()
            servers.forEach { server ->
                queries.insertOrReplace(
                    id = server.id,
                    name = server.name,
                    category = server.category,
                    capabilities_json = encodeCapabilities(server.capabilities),
                    summary = server.summary,
                    repository_url = server.repositoryUrl,
                    source_label = server.sourceLabel,
                    updated_at_millis = now,
                )
            }
        }
    }

    private fun encodeCapabilities(values: List<String>): String {
        return values
            .map { it.replace(capabilitiesDelimiter, "") }
            .joinToString(separator = capabilitiesDelimiter)
    }

    private fun decodeCapabilities(value: String): List<String> {
        if (value.isBlank()) return emptyList()
        return value
            .split(capabilitiesDelimiter)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
    }

    private fun currentTimeMillis(): Long = Clock.System.now().toEpochMilliseconds()
}
