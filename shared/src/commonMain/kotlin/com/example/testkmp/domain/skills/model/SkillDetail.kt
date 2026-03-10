package com.example.testkmp.domain.skills.model

data class SkillDetail(
    val id: String,
    val name: String,
    val summary: String,
    val sourceLabel: String,
    val isOfficial: Boolean,
    val repositoryFullName: String,
    val skillFilePath: String,
    val markdownBody: String,
    val references: List<SkillReference> = emptyList(),
    val headings: List<String> = emptyList(),
)

data class SkillReference(
    val title: String,
    val url: String,
)
