package com.example.testkmp.domain.news.model

data class NewsArticle(
    val id: String,
    val title: String,
    val summary: String,
    val url: String,
    val sourceName: String,
    val publishedAtEpochMillis: Long? = null,
)
