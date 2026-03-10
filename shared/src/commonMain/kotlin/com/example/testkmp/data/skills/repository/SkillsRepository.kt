package com.example.testkmp.data.skills.repository

import com.example.testkmp.data.skills.cache.SkillsCacheStore
import com.example.testkmp.data.skills.datasource.GitHubSkillIndexEntry
import com.example.testkmp.data.skills.datasource.GitHubSkillsDataSource
import com.example.testkmp.data.skills.datasource.SkillMarkdownParser
import com.example.testkmp.data.skills.datasource.SkillsSource
import com.example.testkmp.data.skills.datasource.SkillsSourceKind
import com.example.testkmp.domain.skills.model.Skill
import com.example.testkmp.domain.skills.model.SkillDetail
import kotlinx.coroutines.CancellationException

internal interface SkillsRepository {
    suspend fun fetchSkills(): List<Skill>
    suspend fun fetchSkillDetail(skillId: String): SkillDetail
}

internal class DefaultSkillsRepository(
    private val dataSource: GitHubSkillsDataSource,
    private val cacheStore: SkillsCacheStore,
    private val sources: List<SkillsSource> = listOf(
        SkillsSource(owner = "anthropics", repository = "skills", kind = SkillsSourceKind.OFFICIAL, skillsRootPath = "skills"),
        SkillsSource(owner = "openai", repository = "skills", kind = SkillsSourceKind.OFFICIAL, skillsRootPath = "skills"),
        SkillsSource(owner = "openclaw", repository = "openclaw", kind = SkillsSourceKind.COMMUNITY, skillsRootPath = "skills"),
    ),
) : SkillsRepository {
    private val maxItemsPerSource = 250

    override suspend fun fetchSkills(): List<Skill> {
        val cached = readCachedSkillsSafely()

        var firstError: Throwable? = null
        val discovered = mutableListOf<GitHubSkillIndexEntry>()

        for (source in sources) {
            try {
                discovered += dataSource.fetchSkillIndex(source).take(maxItemsPerSource)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Throwable) {
                if (firstError == null) firstError = error
            }
        }

        val mapped = mapSkills(dedupe(discovered))
        if (mapped.isNotEmpty()) {
            writeCachedSkillsSafely(mapped)
            return mapped
        }

        if (cached.isNotEmpty()) {
            return cached
        }

        throw firstError ?: IllegalStateException("No skills discovered.")
    }

    override suspend fun fetchSkillDetail(skillId: String): SkillDetail {
        val decoded = parseSkillId(skillId)
        val source = sourceForRepository(
            repositoryFullName = decoded.repositoryFullName,
            isOfficialHint = null,
        )
        val skill = decoded.toSkill(source)

        val entry = GitHubSkillIndexEntry(
            source = source,
            repositoryFullName = skill.repositoryFullName,
            skillFilePath = skill.skillFilePath,
            displayName = skill.name,
            category = skill.category,
            branch = skill.branch,
        )

        val markdown = dataSource.fetchSkillMarkdown(entry)
        val parsed = SkillMarkdownParser.parse(
            markdown = markdown,
            fallbackName = skill.name,
        )

        return SkillDetail(
            id = skill.id,
            name = parsed.name,
            summary = parsed.summary,
            sourceLabel = skill.sourceLabel,
            isOfficial = skill.isOfficial,
            repositoryFullName = skill.repositoryFullName,
            skillFilePath = skill.skillFilePath,
            markdownBody = parsed.body,
            references = parsed.references,
            headings = parsed.headings,
        )
    }

    private fun parseSkillId(skillId: String): ParsedSkillId {
        val separatorIndex = skillId.indexOf(':')
        require(separatorIndex in 1 until skillId.lastIndex) {
            "Skill id must be in repository/path format: $skillId"
        }

        val repositoryFullName = skillId.substring(0, separatorIndex)
        val skillFilePath = skillId.substring(separatorIndex + 1)
        require('/' in repositoryFullName && skillFilePath.isNotBlank()) {
            "Skill id must be in repository/path format: $skillId"
        }

        return ParsedSkillId(
            repositoryFullName = repositoryFullName,
            skillFilePath = skillFilePath,
        )
    }

    private fun sourceForRepository(
        repositoryFullName: String,
        isOfficialHint: Boolean?,
    ): SkillsSource {
        return sources.firstOrNull { it.repositoryFullName.equals(repositoryFullName, ignoreCase = true) }
            ?: repositoryFullName.split('/', limit = 2).takeIf { it.size == 2 }?.let { parts ->
                SkillsSource(
                    owner = parts[0],
                    repository = parts[1],
                    kind = when (isOfficialHint) {
                        true -> SkillsSourceKind.OFFICIAL
                        false -> SkillsSourceKind.COMMUNITY
                        null -> if (repositoryFullName in officialRepositoryFullNames) {
                            SkillsSourceKind.OFFICIAL
                        } else {
                            SkillsSourceKind.COMMUNITY
                        }
                    },
                    skillsRootPath = "skills",
                )
            }
            ?: SkillsSource(
                owner = "anthropics",
                repository = "skills",
                kind = SkillsSourceKind.OFFICIAL,
                skillsRootPath = "skills",
            )
    }

    private fun sourceFor(skill: Skill): SkillsSource {
        return sourceForRepository(
            repositoryFullName = skill.repositoryFullName,
            isOfficialHint = skill.isOfficial,
        )
    }

    private fun mapSkills(entries: List<GitHubSkillIndexEntry>): List<Skill> {
        return entries.map { entry ->
            Skill(
                id = "${entry.repositoryFullName}:${entry.skillFilePath}",
                name = entry.displayName,
                summary = entry.category,
                category = entry.category,
                sourceLabel = entry.source.sourceLabel,
                isOfficial = entry.source.kind == SkillsSourceKind.OFFICIAL,
                repositoryFullName = entry.repositoryFullName,
                skillFilePath = entry.skillFilePath,
                branch = entry.branch,
            )
        }
            .sortedWith(
                compareByDescending<Skill> { it.isOfficial }
                    .thenBy { it.category.lowercase() }
                    .thenBy { it.name.lowercase() },
            )
    }

    private fun dedupe(entries: List<GitHubSkillIndexEntry>): List<GitHubSkillIndexEntry> {
        val seen = linkedSetOf<String>()
        val result = mutableListOf<GitHubSkillIndexEntry>()

        for (entry in entries) {
            val key = "${entry.repositoryFullName.lowercase()}:${entry.skillFilePath.lowercase()}"
            if (!seen.add(key)) continue
            result += entry
        }

        return result
    }

    private fun readCachedSkillsSafely(): List<Skill> {
        return try {
            cacheStore.fetchSkills()
        } catch (_: Throwable) {
            emptyList()
        }
    }

    private fun writeCachedSkillsSafely(skills: List<Skill>) {
        try {
            cacheStore.replaceSkills(skills)
        } catch (_: Throwable) {
            // Ignore cache write failures.
        }
    }

    private val officialRepositoryFullNames = setOf(
        "anthropics/skills",
        "openai/skills",
    )

    private data class ParsedSkillId(
        val repositoryFullName: String,
        val skillFilePath: String,
    ) {
        fun toSkill(source: SkillsSource): Skill {
            val rawParts = skillFilePath.split('/').filter { it.isNotBlank() }
            val normalizedParts = if (rawParts.firstOrNull()?.equals("skills", ignoreCase = true) == true) {
                rawParts.drop(1)
            } else {
                rawParts
            }

            val category = if (normalizedParts.size >= 3) {
                normalizedParts.first().humanReadableSegment()
            } else {
                "General"
            }
            val name = if (normalizedParts.size >= 2) {
                normalizedParts[normalizedParts.size - 2].humanReadableSegment()
            } else {
                "Skill"
            }

            return Skill(
                id = "$repositoryFullName:$skillFilePath",
                name = name,
                summary = category,
                category = category,
                sourceLabel = source.sourceLabel,
                isOfficial = source.kind == SkillsSourceKind.OFFICIAL,
                repositoryFullName = repositoryFullName,
                skillFilePath = skillFilePath,
                branch = "main",
            )
        }
    }
}

private fun String.humanReadableSegment(): String {
    return trim()
        .trim('.')
        .replace('-', ' ')
        .replace('_', ' ')
        .split(' ')
        .filter { it.isNotBlank() }
        .joinToString(" ") { token -> token.lowercase().replaceFirstChar { it.titlecase() } }
        .ifBlank { "General" }
}
