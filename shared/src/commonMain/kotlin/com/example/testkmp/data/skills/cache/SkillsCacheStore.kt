package com.example.testkmp.data.skills.cache

import app.cash.sqldelight.db.SqlDriver
import com.example.testkmp.db.cache.SharedCacheDatabase
import com.example.testkmp.domain.skills.model.Skill
import kotlinx.datetime.Clock

internal interface SkillsCacheStore {
    fun fetchSkills(): List<Skill>
    fun replaceSkills(skills: List<Skill>)
}

internal class SqlDelightSkillsCacheStore(
    driver: SqlDriver,
) : SkillsCacheStore {
    private val database = SharedCacheDatabase(driver)
    private val queries = database.skillsQueries

    override fun fetchSkills(): List<Skill> {
        return queries.selectAll().executeAsList().map { row ->
            Skill(
                id = row.id,
                name = row.name,
                summary = row.summary,
                category = row.category,
                sourceLabel = row.source_label,
                isOfficial = row.is_official != 0L,
                repositoryFullName = row.repository_full_name,
                skillFilePath = row.skill_file_path,
                branch = row.branch,
            )
        }
    }

    override fun replaceSkills(skills: List<Skill>) {
        queries.transaction {
            queries.deleteAll()
            val now = Clock.System.now().toEpochMilliseconds()
            skills.forEach { skill ->
                queries.insertOrReplace(
                    id = skill.id,
                    name = skill.name,
                    summary = skill.summary,
                    category = skill.category,
                    source_label = skill.sourceLabel,
                    is_official = if (skill.isOfficial) 1L else 0L,
                    repository_full_name = skill.repositoryFullName,
                    skill_file_path = skill.skillFilePath,
                    branch = skill.branch,
                    updated_at_millis = now,
                )
            }
        }
    }
}
