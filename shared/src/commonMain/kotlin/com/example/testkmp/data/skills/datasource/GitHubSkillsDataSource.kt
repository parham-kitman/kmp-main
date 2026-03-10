package com.example.testkmp.data.skills.datasource

import com.example.testkmp.core.network.ApiEndpoint
import com.example.testkmp.core.network.NetworkClient
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

internal interface GitHubSkillsDataSource {
    suspend fun fetchSkillIndex(source: SkillsSource): List<GitHubSkillIndexEntry>
    suspend fun fetchSkillMarkdown(entry: GitHubSkillIndexEntry): String
}

internal enum class SkillsSourceKind {
    OFFICIAL,
    COMMUNITY,
}

internal data class SkillsSource(
    val owner: String,
    val repository: String,
    val kind: SkillsSourceKind,
    val skillsRootPath: String? = "skills",
) {
    val repositoryFullName: String = "$owner/$repository"
    val sourceLabel: String = if (kind == SkillsSourceKind.OFFICIAL) "Official" else repositoryFullName
}

internal data class GitHubSkillIndexEntry(
    val source: SkillsSource,
    val repositoryFullName: String,
    val skillFilePath: String,
    val displayName: String,
    val category: String,
    val branch: String,
)

internal class GitHubSkillsRemoteDataSource(
    private val networkClient: NetworkClient,
) : GitHubSkillsDataSource {
    private val json = Json { ignoreUnknownKeys = true }
    private val preferredBranches = listOf("main", "master")

    override suspend fun fetchSkillIndex(source: SkillsSource): List<GitHubSkillIndexEntry> {
        val (treeNodes, branch) = fetchTree(source)
        val normalizedRootPath = source.skillsRootPath?.trim('/')?.lowercase()

        return treeNodes
            .asSequence()
            .filter { node ->
                val normalizedPath = node.path.lowercase()
                val isSkillFile = node.type == "blob" && normalizedPath.endsWith("skill.md")
                if (!isSkillFile) return@filter false

                normalizedRootPath == null || normalizedPath.startsWith("$normalizedRootPath/")
            }
            .map { node ->
                val relativePathParts = relativePathParts(node.path, source)
                GitHubSkillIndexEntry(
                    source = source,
                    repositoryFullName = source.repositoryFullName,
                    skillFilePath = node.path,
                    displayName = displayName(relativePathParts),
                    category = category(relativePathParts),
                    branch = branch,
                )
            }
            .toList()
    }

    override suspend fun fetchSkillMarkdown(entry: GitHubSkillIndexEntry): String {
        val endpoint = ApiEndpoint(
            host = "raw.githubusercontent.com",
            path = "/${entry.source.owner}/${entry.source.repository}/${entry.branch}/${entry.skillFilePath}",
        )

        val response = networkClient.request(endpoint)
        return response.body.decodeToString()
    }

    private suspend fun fetchTree(source: SkillsSource): Pair<List<GitTreeNode>, String> {
        var lastError: Throwable? = null

        for (branch in preferredBranches) {
            try {
                val endpoint = ApiEndpoint(
                    host = "api.github.com",
                    path = "/repos/${source.owner}/${source.repository}/git/trees/$branch",
                    queryItems = listOf(
                        com.example.testkmp.core.network.QueryItem(name = "recursive", value = "1"),
                    ),
                    headers = mapOf("Accept" to "application/vnd.github+json"),
                )
                val response = networkClient.request(endpoint)
                val root = json.parseToJsonElement(response.body.decodeToString()).jsonObject
                val tree = root["tree"]?.jsonArray.orEmpty().mapNotNull { element ->
                    val node = element.jsonObject
                    val path = node.stringOrNull("path") ?: return@mapNotNull null
                    val type = node.stringOrNull("type") ?: return@mapNotNull null
                    GitTreeNode(path = path, type = type)
                }
                return tree to branch
            } catch (error: CancellationException) {
                throw error
            } catch (error: Throwable) {
                lastError = error
            }
        }

        throw lastError ?: IllegalStateException("Unable to fetch GitHub tree index for ${source.repositoryFullName}.")
    }

    private fun relativePathParts(path: String, source: SkillsSource): List<String> {
        val allParts = path.split('/').filter { it.isNotBlank() }
        val root = source.skillsRootPath?.trim('/')?.lowercase().orEmpty()
        if (root.isEmpty()) return allParts

        val rootParts = root.split('/').filter { it.isNotBlank() }
        if (allParts.size < rootParts.size) return allParts

        val matchesRoot = rootParts.indices.all { index ->
            allParts[index].lowercase() == rootParts[index]
        }

        return if (matchesRoot) allParts.drop(rootParts.size) else allParts
    }

    private fun displayName(relativeParts: List<String>): String {
        if (relativeParts.size < 2) return "Skill"
        return humanReadable(relativeParts[relativeParts.size - 2])
    }

    private fun category(relativeParts: List<String>): String {
        if (relativeParts.size < 3) return "General"
        return humanReadable(relativeParts[0])
    }

    private fun humanReadable(raw: String): String {
        val cleaned = raw
            .trim()
            .trim('.')
            .replace('-', ' ')
            .replace('_', ' ')

        return cleaned
            .split(' ')
            .filter { it.isNotBlank() }
            .joinToString(" ") { token ->
                token.lowercase().replaceFirstChar { it.titlecase() }
            }
            .ifBlank { "General" }
    }
}

private data class GitTreeNode(
    val path: String,
    val type: String,
)

private fun kotlinx.serialization.json.JsonObject.stringOrNull(key: String): String? {
    val value = this[key]?.jsonPrimitive?.content ?: return null
    return value.takeIf { it.isNotBlank() && it != "null" }
}
