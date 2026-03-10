package com.example.testkmp.data.news.repository

import com.example.testkmp.data.news.datasource.NewsFeedDataSource
import com.example.testkmp.data.news.datasource.NewsSource
import com.example.testkmp.domain.news.model.NewsArticle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class DefaultNewsRepositoryTest {

    @Test
    fun fetchArticles_dedupesByUrl_andSortsNewestFirst() = runTest {
        val sourceA = NewsSource(name = "A", host = "a.example", path = "/feed.xml")
        val sourceB = NewsSource(name = "B", host = "b.example", path = "/feed.xml")
        val repository = DefaultNewsRepository(
            dataSource = FakeNewsFeedDataSource(
                resultsBySource = mapOf(
                    sourceA.name to listOf(
                        article(url = "https://x.com/2", title = "Two", publishedAt = 2000),
                        article(url = "https://x.com/1", title = "One", publishedAt = 1000),
                    ),
                    sourceB.name to listOf(
                        article(url = "https://x.com/2", title = "Duplicate Two", publishedAt = 2000),
                        article(url = "https://x.com/3", title = "Three", publishedAt = null),
                    ),
                ),
            ),
            sources = listOf(sourceA, sourceB),
        )

        val articles = repository.fetchArticles()

        assertEquals(3, articles.size)
        assertEquals("https://x.com/2", articles[0].url)
        assertEquals("https://x.com/1", articles[1].url)
        assertEquals("https://x.com/3", articles[2].url)
    }

    @Test
    fun fetchArticles_throwsWhenAllSourcesFailAndNoArticles() = runTest {
        val sourceA = NewsSource(name = "A", host = "a.example", path = "/feed.xml")
        val sourceB = NewsSource(name = "B", host = "b.example", path = "/feed.xml")

        val repository = DefaultNewsRepository(
            dataSource = FakeNewsFeedDataSource(
                errorBySource = mapOf(
                    sourceA.name to IllegalStateException("source-a-failed"),
                    sourceB.name to IllegalStateException("source-b-failed"),
                ),
            ),
            sources = listOf(sourceA, sourceB),
        )

        val error = assertFailsWith<IllegalStateException> { repository.fetchArticles() }
        assertEquals("source-a-failed", error.message)
    }

    private class FakeNewsFeedDataSource(
        private val resultsBySource: Map<String, List<NewsArticle>> = emptyMap(),
        private val errorBySource: Map<String, Throwable> = emptyMap(),
    ) : NewsFeedDataSource {
        override suspend fun fetchArticles(source: NewsSource): List<NewsArticle> {
            errorBySource[source.name]?.let { throw it }
            return resultsBySource[source.name].orEmpty()
        }
    }

    private fun article(
        url: String,
        title: String,
        publishedAt: Long?,
    ): NewsArticle {
        return NewsArticle(
            id = url.lowercase(),
            title = title,
            summary = title,
            url = url,
            sourceName = "source",
            publishedAtEpochMillis = publishedAt,
        )
    }
}
