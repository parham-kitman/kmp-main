package com.example.testkmp.domain.skills.usecase

import com.example.testkmp.core.db.createSharedCacheDriver
import com.example.testkmp.core.network.platformNetworkClient
import com.example.testkmp.data.skills.cache.SqlDelightSkillsCacheStore
import com.example.testkmp.data.skills.datasource.GitHubSkillsRemoteDataSource
import com.example.testkmp.data.skills.repository.DefaultSkillsRepository
import com.example.testkmp.data.skills.repository.SkillsRepository
import com.example.testkmp.domain.skills.model.SkillDetail
import com.example.testkmp.domain.skills.model.SkillsUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

interface SkillsUseCase {
    val state: StateFlow<SkillsUiState>
    suspend fun loadSkills()
    suspend fun loadSkillDetail(skillId: String): SkillDetail
}

fun createSkillsUseCase(): SkillsUseCase = DefaultSkillsUseCase(
    repository = DefaultSkillsRepository(
        dataSource = GitHubSkillsRemoteDataSource(platformNetworkClient()),
        cacheStore = SqlDelightSkillsCacheStore(
            driver = createSharedCacheDriver(),
        ),
    ),
)

class SkillsUseCaseFactory {
    fun make(): SkillsUseCase = createSkillsUseCase()
}

internal fun createSkillsUseCase(repository: SkillsRepository): SkillsUseCase {
    return DefaultSkillsUseCase(repository)
}

internal class DefaultSkillsUseCase(
    private val repository: SkillsRepository,
) : SkillsUseCase {
    private val mutableState = MutableStateFlow(SkillsUiState())
    override val state: StateFlow<SkillsUiState> = mutableState.asStateFlow()

    override suspend fun loadSkills() {
        mutableState.value = mutableState.value.copy(loading = true, errorMessage = null)
        try {
            val skills = repository.fetchSkills()
            mutableState.value = SkillsUiState(
                loading = false,
                skills = skills,
                errorMessage = null,
            )
        } catch (error: CancellationException) {
            mutableState.value = mutableState.value.copy(loading = false)
            throw error
        } catch (error: Throwable) {
            mutableState.value = mutableState.value.copy(
                loading = false,
                errorMessage = error.message ?: "Unknown error",
            )
        }
    }

    override suspend fun loadSkillDetail(skillId: String): SkillDetail {
        return repository.fetchSkillDetail(skillId)
    }
}
