package com.example.testkmp.domain.news.model

data class NewsUiState(
    val loading: Boolean = false,
    val articles: List<NewsArticle> = emptyList(),
    val errorMessage: String? = null,
)
