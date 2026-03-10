package com.example.testkmp.domain.mcpservers.usecase

import com.example.testkmp.core.db.createSharedCacheDriver
import com.example.testkmp.core.network.platformNetworkClient
import com.example.testkmp.data.mcpservers.cache.SqlDelightMCPServersCacheStore
import com.example.testkmp.data.mcpservers.datasource.GitHubMCPRemoteDataSource
import com.example.testkmp.data.mcpservers.repository.DefaultMCPServersRepository
import com.example.testkmp.data.mcpservers.repository.MCPServersRepository
import com.example.testkmp.domain.mcpservers.model.MCPServersUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

interface MCPServersUseCase {
    val state: StateFlow<MCPServersUiState>
    suspend fun loadServers()
}

fun createMCPServersUseCase(): MCPServersUseCase = DefaultMCPServersUseCase(
    repository = DefaultMCPServersRepository(
        dataSource = GitHubMCPRemoteDataSource(platformNetworkClient()),
        cacheStore = SqlDelightMCPServersCacheStore(
            driver = createSharedCacheDriver(),
        ),
    ),
)

class MCPServersUseCaseFactory {
    fun make(): MCPServersUseCase = createMCPServersUseCase()
}

internal fun createMCPServersUseCase(repository: MCPServersRepository): MCPServersUseCase {
    return DefaultMCPServersUseCase(repository)
}

internal class DefaultMCPServersUseCase(
    private val repository: MCPServersRepository,
) : MCPServersUseCase {
    private val mutableState = MutableStateFlow(MCPServersUiState())
    override val state: StateFlow<MCPServersUiState> = mutableState.asStateFlow()

    override suspend fun loadServers() {
        mutableState.value = mutableState.value.copy(loading = true, errorMessage = null)
        try {
            val servers = repository.fetchServers()
            mutableState.value = MCPServersUiState(
                loading = false,
                servers = servers,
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
}
