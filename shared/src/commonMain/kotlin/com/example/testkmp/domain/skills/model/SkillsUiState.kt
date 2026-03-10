package com.example.testkmp.domain.skills.model

data class SkillsUiState(
    val loading: Boolean = false,
    val skills: List<Skill> = emptyList(),
    val errorMessage: String? = null,
)
