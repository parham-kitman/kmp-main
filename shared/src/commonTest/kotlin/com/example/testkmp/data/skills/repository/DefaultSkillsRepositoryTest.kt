package com.example.testkmp.data.skills.repository

import com.example.testkmp.data.skills.cache.SkillsCacheStore
import com.example.testkmp.data.skills.datasource.GitHubSkillIndexEntry
import com.example.testkmp.data.skills.datasource.GitHubSkillsDataSource
import com.example.testkmp.data.skills.datasource.SkillsSource
import com.example.testkmp.data.skills.datasource.SkillsSourceKind
import com.example.testkmp.domain.skills.model.Skill
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class DefaultSkillsRepositoryTest {

    @Test
    fun fetchSkills_dedupesByRepositoryAndPath_andCaches() = runTest {
        val source = SkillsSource(owner = "openai", repository = "skills", kind = SkillsSourceKind.OFFICIAL)
        val cache = FakeSkillsCacheStore()
        val repository = DefaultSkillsRepository(
            dataSource = FakeGitHubSkillsDataSource(
                indexBySource = mapOf(
                    source.repositoryFullName to listOf(
                        GitHubSkillIndexEntry(
                            source = source,
                            repositoryFullName = source.repositoryFullName,
                            skillFilePath = "skills/writing/email/skill.md",
                            displayName = "Email",
                            category = "Writing",
                            branch = "main",
                        ),
                        GitHubSkillIndexEntry(
                            source = source,
                            repositoryFullName = source.repositoryFullName,
                            skillFilePath = "skills/writing/email/skill.md",
                            displayName = "Email Duplicate",
                            category = "Writing",
                            branch = "main",
                        ),
                    ),
                ),
            ),
            cacheStore = cache,
            sources = listOf(source),
        )

        val skills = repository.fetchSkills()

        assertEquals(1, skills.size)
        assertEquals("Email", skills.first().name)
        assertEquals(1, cache.replacedSkills.size)
    }

    @Test
    fun fetchSkills_usesCacheWhenRemoteFails() = runTest {
        val cached = Skill(
            id = "openai/skills:skills/writing/email/skill.md",
            name = "Cached Skill",
            summary = "Writing",
            category = "Writing",
            sourceLabel = "Official",
            isOfficial = true,
            repositoryFullName = "openai/skills",
            skillFilePath = "skills/writing/email/skill.md",
            branch = "main",
        )

        val source = SkillsSource(owner = "openai", repository = "skills", kind = SkillsSourceKind.OFFICIAL)
        val repository = DefaultSkillsRepository(
            dataSource = FakeGitHubSkillsDataSource(error = IllegalStateException("boom")),
            cacheStore = FakeSkillsCacheStore(initialSkills = listOf(cached)),
            sources = listOf(source),
        )

        val skills = repository.fetchSkills()

        assertEquals(1, skills.size)
        assertEquals("Cached Skill", skills.first().name)
    }

    @Test
    fun fetchSkillDetail_loadsFromEncodedSkillId_withoutIndexFetch() = runTest {
        val source = SkillsSource(owner = "openai", repository = "skills", kind = SkillsSourceKind.OFFICIAL)
        val dataSource = FakeGitHubSkillsDataSource()
        val repository = DefaultSkillsRepository(
            dataSource = dataSource,
            cacheStore = FakeSkillsCacheStore(),
            sources = listOf(source),
        )

        val detail = repository.fetchSkillDetail("openai/skills:skills/writing/email/skill.md")

        assertEquals("Email", detail.name)
        assertEquals("Writing", detail.summary)
        assertEquals(0, dataSource.indexFetchCount)
        assertEquals(1, dataSource.markdownFetchCount)
    }

    private class FakeGitHubSkillsDataSource(
        private val indexBySource: Map<String, List<GitHubSkillIndexEntry>> = emptyMap(),
        private val error: Throwable? = null,
    ) : GitHubSkillsDataSource {
        var indexFetchCount: Int = 0
        var markdownFetchCount: Int = 0

        override suspend fun fetchSkillIndex(source: SkillsSource): List<GitHubSkillIndexEntry> {
            indexFetchCount += 1
            error?.let { throw it }
            return indexBySource[source.repositoryFullName].orEmpty()
        }

        override suspend fun fetchSkillMarkdown(entry: GitHubSkillIndexEntry): String {
            markdownFetchCount += 1
            return """
                ---
                name: ${entry.displayName}
                description: ${entry.category}
                ---

                ## Instructions
                Body
            """.trimIndent()
        }
    }

    private class FakeSkillsCacheStore(
        initialSkills: List<Skill> = emptyList(),
    ) : SkillsCacheStore {
        private var skills: List<Skill> = initialSkills
        var replacedSkills: List<Skill> = emptyList()

        override fun fetchSkills(): List<Skill> = skills

        override fun replaceSkills(skills: List<Skill>) {
            this.skills = skills
            this.replacedSkills = skills
        }
    }
}
