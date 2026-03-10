package com.example.testkmp.data.news.repository

import com.example.testkmp.data.news.datasource.NewsFeedDataSource
import com.example.testkmp.data.news.datasource.NewsSource
import com.example.testkmp.domain.news.model.NewsArticle
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

internal interface NewsRepository {
    suspend fun fetchArticles(): List<NewsArticle>
}

internal class DefaultNewsRepository(
    private val dataSource: NewsFeedDataSource,
    private val sources: List<NewsSource> = TrustedNewsSources.trustedAi,
) : NewsRepository {
    override suspend fun fetchArticles(): List<NewsArticle> = coroutineScope {
        val errors = mutableListOf<Throwable>()

        val results = sources.map { source ->
            async {
                try {
                    Result.success(dataSource.fetchArticles(source))
                } catch (error: CancellationException) {
                    throw error
                } catch (error: Throwable) {
                    Result.failure(error)
                }
            }
        }.awaitAll()

        val allArticles = buildList {
            for (result in results) {
                result.onSuccess { addAll(it) }
                result.onFailure { errors += it }
            }
        }

        val merged = dedupeAndSort(allArticles)
        if (merged.isEmpty() && errors.isNotEmpty()) {
            throw errors.first()
        }

        merged
    }

    private fun dedupeAndSort(articles: List<NewsArticle>): List<NewsArticle> {
        val deduped = mutableListOf<NewsArticle>()
        val seen = mutableSetOf<String>()

        for (article in articles) {
            val key = article.url.lowercase()
            if (!seen.add(key)) continue
            deduped += article
        }

        return deduped.sortedWith(
            Comparator { lhs, rhs ->
                when {
                    lhs.publishedAtEpochMillis != null && rhs.publishedAtEpochMillis != null -> {
                        rhs.publishedAtEpochMillis.compareTo(lhs.publishedAtEpochMillis)
                    }

                    lhs.publishedAtEpochMillis != null -> -1
                    rhs.publishedAtEpochMillis != null -> 1
                    else -> lhs.title.lowercase().compareTo(rhs.title.lowercase())
                }
            },
        )
    }
}

internal object TrustedNewsSources {
    val trustedAi: List<NewsSource> = listOf(
        NewsSource(
            name = "Hugging Face",
            host = "huggingface.co",
            path = "/blog/feed.xml",
        ),
        NewsSource(
            name = "OpenAI",
            host = "openai.com",
            path = "/news/rss.xml",
        ),
        NewsSource(
            name = "OpenAI Research",
            host = "raw.githubusercontent.com",
            path = "/Olshansk/rss-feeds/main/feeds/feed_openai_research.xml",
        ),
        NewsSource(
            name = "Anthropic News",
            host = "raw.githubusercontent.com",
            path = "/Olshansk/rss-feeds/main/feeds/feed_anthropic_news.xml",
        ),
        NewsSource(
            name = "Anthropic Engineering",
            host = "raw.githubusercontent.com",
            path = "/Olshansk/rss-feeds/main/feeds/feed_anthropic_engineering.xml",
        ),
        NewsSource(
            name = "Anthropic Research",
            host = "raw.githubusercontent.com",
            path = "/Olshansk/rss-feeds/main/feeds/feed_anthropic_research.xml",
        ),
        NewsSource(
            name = "Claude Code Changelog",
            host = "raw.githubusercontent.com",
            path = "/Olshansk/rss-feeds/main/feeds/feed_anthropic_changelog_claude_code.xml",
        ),
    )
}
