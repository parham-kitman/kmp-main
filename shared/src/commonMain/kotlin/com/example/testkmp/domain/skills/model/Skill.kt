package com.example.testkmp.domain.skills.model

data class Skill(
    val id: String,
    val name: String,
    val summary: String,
    val category: String,
    val sourceLabel: String,
    val isOfficial: Boolean,
    val repositoryFullName: String,
    val skillFilePath: String,
    val branch: String,
)
