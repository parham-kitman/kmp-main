package com.example.testkmp.domain.news.usecase

import com.example.testkmp.core.network.platformNetworkClient
import com.example.testkmp.data.news.datasource.NewsFeedRemoteDataSource
import com.example.testkmp.data.news.repository.DefaultNewsRepository
import com.example.testkmp.data.news.repository.NewsRepository
import com.example.testkmp.domain.news.model.NewsUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

interface NewsUseCase {
    val state: StateFlow<NewsUiState>
    suspend fun loadArticles()
}

fun createNewsUseCase(): NewsUseCase = DefaultNewsUseCase(
    repository = DefaultNewsRepository(
        dataSource = NewsFeedRemoteDataSource(platformNetworkClient()),
    ),
)

class NewsUseCaseFactory {
    fun make(): NewsUseCase = createNewsUseCase()
}

internal fun createNewsUseCase(repository: NewsRepository): NewsUseCase {
    return DefaultNewsUseCase(repository)
}

internal class DefaultNewsUseCase(
    private val repository: NewsRepository,
) : NewsUseCase {
    private val mutableState = MutableStateFlow(NewsUiState())
    override val state: StateFlow<NewsUiState> = mutableState.asStateFlow()

    override suspend fun loadArticles() {
        mutableState.value = mutableState.value.copy(loading = true, errorMessage = null)

        try {
            val articles = repository.fetchArticles()
            mutableState.value = NewsUiState(
                loading = false,
                articles = articles,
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
