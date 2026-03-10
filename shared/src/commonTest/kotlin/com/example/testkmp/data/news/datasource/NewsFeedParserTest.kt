package com.example.testkmp.data.news.datasource

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class NewsFeedParserTest {

    @Test
    fun parse_rssItems_stripsCDataFromTitle() {
        val xml = """
            <rss>
              <channel>
                <item>
                  <title><![CDATA[Our First Proof submissions]]></title>
                  <link>https://openai.com/news/first-proof</link>
                  <description>Research update</description>
                </item>
              </channel>
            </rss>
        """.trimIndent()

        val articles = NewsFeedParser.parse(xml = xml, sourceName = "OpenAI")

        assertEquals(1, articles.size)
        assertEquals("Our First Proof submissions", articles.first().title)
    }

    @Test
    fun parse_rssItems_extractsTitleSummaryLinkAndDate() {
        val xml = """
            <rss>
              <channel>
                <item>
                  <title>OpenAI update</title>
                  <link>https://openai.com/news/a</link>
                  <description><![CDATA[<p>Hello <b>world</b></p>]]></description>
                  <pubDate>Tue, 21 Jan 2025 13:15:30 GMT</pubDate>
                </item>
              </channel>
            </rss>
        """.trimIndent()

        val articles = NewsFeedParser.parse(xml = xml, sourceName = "OpenAI")

        assertEquals(1, articles.size)
        val article = articles.first()
        assertEquals("OpenAI update", article.title)
        assertEquals("https://openai.com/news/a", article.url)
        assertTrue(article.summary.contains("Hello world"))
        assertEquals("OpenAI", article.sourceName)
        assertTrue(article.publishedAtEpochMillis != null)
    }

    @Test
    fun parse_atomEntry_extractsHrefLinkAndSummaryFallback() {
        val xml = """
            <feed>
              <entry>
                <title>Model release</title>
                <link href="https://example.com/model-release" />
                <summary>Release notes &amp; details</summary>
                <updated>2025-02-01T10:30:00Z</updated>
              </entry>
            </feed>
        """.trimIndent()

        val articles = NewsFeedParser.parse(xml = xml, sourceName = "HF")

        assertEquals(1, articles.size)
        val article = articles.first()
        assertEquals("Model release", article.title)
        assertEquals("https://example.com/model-release", article.url)
        assertEquals("Release notes & details", article.summary)
        assertTrue(article.publishedAtEpochMillis != null)
    }
}
