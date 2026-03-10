package com.example.testkmp.data.mcpservers.datasource

import com.example.testkmp.core.network.ApiEndpoint
import com.example.testkmp.core.network.NetworkClient
import com.example.testkmp.core.network.QueryItem
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

internal interface GitHubMCPDataSource {
    suspend fun fetchCuratedEntries(limit: Int): List<GitHubCuratedMCPEntry>
}

internal data class GitHubCuratedMCPEntry(
    val repositoryFullName: String,
    val displayName: String,
    val repositoryUrl: String,
    val summary: String?,
    val sourceListIdentifier: String,
)

internal class GitHubMCPRemoteDataSource(
    private val networkClient: NetworkClient,
) : GitHubMCPDataSource {
    private val json = Json { ignoreUnknownKeys = true }

    private data class CuratedSource(
        val owner: String,
        val repository: String,
        val parser: CuratedMarkdownParser,
    )

    private val sources = listOf(
        CuratedSource(
            owner = "wong2",
            repository = "awesome-mcp-servers",
            parser = Wong2AwesomeMarkdownParser,
        ),
        CuratedSource(
            owner = "appcypher",
            repository = "awesome-mcp-servers",
            parser = AppcypherAwesomeMarkdownParser,
        ),
    )

    override suspend fun fetchCuratedEntries(limit: Int): List<GitHubCuratedMCPEntry> {
        val resolvedLimit = limit.coerceAtLeast(1)
        val entriesBySource = mutableListOf<List<GitHubCuratedMCPEntry>>()

        for (source in sources) {
            try {
                val markdown = fetchReadmeMarkdown(source.owner, source.repository)
                val parsed = source.parser.parse(
                    markdown = markdown,
                    limit = resolvedLimit,
                    sourceListIdentifier = "${source.owner}/${source.repository}",
                )
                entriesBySource += parsed
            } catch (error: CancellationException) {
                throw error
            } catch (_: Throwable) {
                // Keep source-level resilience; try other sources.
            }
        }

        val curated = balancedDedupedEntries(entriesBySource, resolvedLimit)
        if (curated.isNotEmpty()) return curated

        return try {
            fetchFromSearchApi(resolvedLimit)
        } catch (error: CancellationException) {
            throw error
        } catch (_: Throwable) {
            emptyList()
        }
    }

    private suspend fun fetchReadmeMarkdown(owner: String, repository: String): String {
        val endpoint = ApiEndpoint(
            host = "raw.githubusercontent.com",
            path = "/$owner/$repository/main/README.md",
        )
        val response = networkClient.request(endpoint)
        return response.body.decodeToString()
    }

    private fun balancedDedupedEntries(
        entriesBySource: List<List<GitHubCuratedMCPEntry>>,
        limit: Int,
    ): List<GitHubCuratedMCPEntry> {
        if (entriesBySource.isEmpty()) return emptyList()

        val positions = IntArray(entriesBySource.size)
        val indexByRepo = mutableMapOf<String, Int>()
        val sourcePriorityByRepo = mutableMapOf<String, Int>()
        val result = mutableListOf<GitHubCuratedMCPEntry>()

        while (result.size < limit) {
            var madeProgress = false

            for (sourceIndex in entriesBySource.indices) {
                val sourceEntries = entriesBySource[sourceIndex]
                var position = positions[sourceIndex]

                while (position < sourceEntries.size) {
                    val entry = sourceEntries[position]
                    position += 1
                    val key = entry.repositoryFullName.lowercase()

                    val existingIndex = indexByRepo[key]
                    if (existingIndex != null) {
                        val existing = result[existingIndex]
                        val existingPriority = sourcePriorityByRepo[key] ?: Int.MAX_VALUE
                        val incomingPriority = sourceIndex

                        val mergedSource = mergeSourceLabel(
                            existing = existing.sourceListIdentifier,
                            incoming = entry.sourceListIdentifier,
                        )

                        val preferred = if (incomingPriority < existingPriority) {
                            sourcePriorityByRepo[key] = incomingPriority
                            entry
                        } else {
                            sourcePriorityByRepo[key] = existingPriority
                            existing.copy(summary = existing.summary ?: entry.summary)
                        }

                        result[existingIndex] = preferred.copy(sourceListIdentifier = mergedSource)
                        madeProgress = true
                        continue
                    }

                    indexByRepo[key] = result.size
                    sourcePriorityByRepo[key] = sourceIndex
                    result += entry
                    positions[sourceIndex] = position
                    madeProgress = true
                    break
                }

                positions[sourceIndex] = position
                if (result.size >= limit) break
            }

            if (!madeProgress) break
        }

        return result
    }

    private fun mergeSourceLabel(existing: String, incoming: String): String {
        if (existing == incoming) return existing

        val labels = existing.split(" + ").map { it.trim() }.filter { it.isNotEmpty() }.toMutableList()
        incoming.split(" + ").map { it.trim() }.filter { it.isNotEmpty() }.forEach { label ->
            if (!labels.contains(label)) labels += label
        }

        labels.sortBy { label ->
            sources.indexOfFirst { "${it.owner}/${it.repository}" == label }.let { if (it == -1) Int.MAX_VALUE else it }
        }

        return labels.joinToString(" + ")
    }

    private suspend fun fetchFromSearchApi(limit: Int): List<GitHubCuratedMCPEntry> {
        val endpoint = ApiEndpoint(
            host = "api.github.com",
            path = "/search/repositories",
            queryItems = listOf(
                QueryItem(name = "q", value = "topic:mcp-server OR mcp server in:description"),
                QueryItem(name = "sort", value = "stars"),
                QueryItem(name = "order", value = "desc"),
                QueryItem(name = "per_page", value = limit.coerceIn(1, 100).toString()),
            ),
            headers = mapOf("Accept" to "application/vnd.github+json"),
        )

        val response = networkClient.request(endpoint)
        val root = json.parseToJsonElement(response.body.decodeToString()).jsonObject
        val items = root["items"]?.jsonArray ?: return emptyList()

        return items.mapNotNull { itemElement ->
            val item = itemElement.jsonObject
            val fullName = item.stringOrNull("full_name") ?: return@mapNotNull null
            val htmlUrl = item.stringOrNull("html_url") ?: "https://github.com/$fullName"
            val displayName = item.stringOrNull("name") ?: fullName.substringAfterLast('/')
            val summary = item.stringOrNull("description")

            GitHubCuratedMCPEntry(
                repositoryFullName = fullName,
                displayName = displayName,
                repositoryUrl = htmlUrl,
                summary = summary,
                sourceListIdentifier = "github/search",
            )
        }
    }
}

private interface CuratedMarkdownParser {
    fun parse(markdown: String, limit: Int, sourceListIdentifier: String): List<GitHubCuratedMCPEntry>
}

private object Wong2AwesomeMarkdownParser : CuratedMarkdownParser {
    private val bulletRegex = Regex(
        pattern = """(?ms)^\s*-\s*(?:\*\*)?\[([^\]]+)]\(([^)]+)\)(?:\*\*)?\s*(?:[-–—]\s*(.*?))?(?=^\s*-\s|^##\s|\z)""",
        options = setOf(RegexOption.MULTILINE),
    )

    override fun parse(markdown: String, limit: Int, sourceListIdentifier: String): List<GitHubCuratedMCPEntry> {
        val seen = mutableSetOf<String>()
        val entries = mutableListOf<GitHubCuratedMCPEntry>()

        for (match in bulletRegex.findAll(markdown)) {
            val title = match.groups[1]?.value?.trim().orEmpty()
            val repositoryUrl = match.groups[2]?.value?.trim().orEmpty()
            val repoFullName = GitHubMarkdownParserUtilities.extractRepoFullName(repositoryUrl) ?: continue
            val summary = GitHubMarkdownParserUtilities.cleanedSummary(match.groups[3]?.value)

            val key = repoFullName.lowercase()
            if (!seen.add(key)) continue

            entries += GitHubCuratedMCPEntry(
                repositoryFullName = repoFullName,
                displayName = title,
                repositoryUrl = repositoryUrl,
                summary = summary,
                sourceListIdentifier = sourceListIdentifier,
            )

            if (entries.size >= limit) break
        }

        return entries
    }
}

private object AppcypherAwesomeMarkdownParser : CuratedMarkdownParser {
    private val bulletRegex = Regex(
        pattern = """(?ms)^\s*-\s+(.*?)(?=^\s*-\s+|^##\s|\z)""",
        options = setOf(RegexOption.MULTILINE),
    )
    private val githubLinkRegex = Regex("""\[([^\]]+)]\((https?://github\.com/[^)\s]+)\)""")

    override fun parse(markdown: String, limit: Int, sourceListIdentifier: String): List<GitHubCuratedMCPEntry> {
        val seen = mutableSetOf<String>()
        val entries = mutableListOf<GitHubCuratedMCPEntry>()

        for (bulletMatch in bulletRegex.findAll(markdown)) {
            val body = bulletMatch.groups[1]?.value ?: continue
            val linkMatch = githubLinkRegex.find(body) ?: continue

            val title = linkMatch.groups[1]?.value?.trim().orEmpty()
            val repositoryUrl = linkMatch.groups[2]?.value?.trim().orEmpty()
            val repoFullName = GitHubMarkdownParserUtilities.extractRepoFullName(repositoryUrl) ?: continue
            val rawSummary = body.substring(linkMatch.range.last + 1)
            val summary = GitHubMarkdownParserUtilities.cleanedSummary(rawSummary)

            val key = repoFullName.lowercase()
            if (!seen.add(key)) continue

            entries += GitHubCuratedMCPEntry(
                repositoryFullName = repoFullName,
                displayName = title,
                repositoryUrl = repositoryUrl,
                summary = summary,
                sourceListIdentifier = sourceListIdentifier,
            )

            if (entries.size >= limit) break
        }

        return entries
    }
}

private object GitHubMarkdownParserUtilities {
    private val repoRegex = Regex("""https?://github\.com/([A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+)(?:[/?#].*)?$""")

    fun extractRepoFullName(url: String): String? {
        return repoRegex.find(url)?.groupValues?.getOrNull(1)
    }

    fun cleanedSummary(rawSummary: String?): String? {
        var summary = rawSummary?.trim().orEmpty()
        if (summary.isEmpty()) return null

        summary = summary.replace("\n", " ")
        summary = Regex("""\[([^\]]+)]\([^)]+\)""").replace(summary, "$1")
        summary = Regex("""\*\*|__|`|\*""").replace(summary, "")
        summary = Regex("""<[^>]+>""").replace(summary, "")
        summary = Regex("""^[\s\-–—:•.)]+""").replace(summary, "")
        summary = Regex("""\s+""").replace(summary, " ").trim()

        return summary.takeIf { it.isNotEmpty() }
    }
}

private fun kotlinx.serialization.json.JsonObject.stringOrNull(key: String): String? {
    val value = this[key]?.jsonPrimitive?.content ?: return null
    return value.takeIf { it.isNotBlank() && it != "null" }
}
