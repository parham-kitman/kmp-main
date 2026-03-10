package com.example.testkmp.data.news.datasource

import com.example.testkmp.core.network.ApiEndpoint
import com.example.testkmp.core.network.NetworkClient
import com.example.testkmp.domain.news.model.NewsArticle
import kotlinx.coroutines.CancellationException
import kotlinx.datetime.Instant

internal interface NewsFeedDataSource {
    suspend fun fetchArticles(source: NewsSource): List<NewsArticle>
}

internal data class NewsSource(
    val name: String,
    val host: String,
    val path: String,
    val scheme: String = "https",
)

internal class NewsFeedRemoteDataSource(
    private val networkClient: NetworkClient,
) : NewsFeedDataSource {
    override suspend fun fetchArticles(source: NewsSource): List<NewsArticle> {
        val endpoint = ApiEndpoint(
            scheme = source.scheme,
            host = source.host,
            path = source.path,
        )

        return try {
            val response = networkClient.request(endpoint)
            val xml = response.body.decodeToString()
            NewsFeedParser.parse(xml = xml, sourceName = source.name)
        } catch (error: CancellationException) {
            throw error
        }
    }
}

internal object NewsFeedParser {
    fun parse(xml: String, sourceName: String): List<NewsArticle> {
        val fromRssItems = RSS_ITEM_REGEX.findAll(xml).mapNotNull { match ->
            articleFromRssItem(match.value, sourceName)
        }

        val fromAtomEntries = ATOM_ENTRY_REGEX.findAll(xml).mapNotNull { match ->
            articleFromAtomEntry(match.value, sourceName)
        }

        return (fromRssItems + fromAtomEntries).toList()
    }

    private fun articleFromRssItem(itemXml: String, sourceName: String): NewsArticle? {
        val title = extractFirstTagValue(itemXml, "title")?.decodeXmlEntities()?.trim().orEmpty()
        val link = extractFirstTagValue(itemXml, "link")?.decodeXmlEntities()?.trim().orEmpty()
        val summary = (
            extractFirstTagValue(itemXml, "description")
                ?: extractFirstTagValue(itemXml, "summary")
                ?: extractFirstTagValue(itemXml, "content")
            )
            ?.stripHtml()
            ?.decodeXmlEntities()
            ?.collapseSpaces()
            ?.trim()
            .orEmpty()
        val published = extractFirstTagValue(itemXml, "pubDate")
            ?: extractFirstTagValue(itemXml, "published")
            ?: extractFirstTagValue(itemXml, "updated")

        if (title.isBlank() || link.isBlank()) return null

        return NewsArticle(
            id = link.lowercase(),
            title = title,
            summary = if (summary.isBlank()) "No summary available" else summary,
            url = link,
            sourceName = sourceName,
            publishedAtEpochMillis = parsePublishedDate(published),
        )
    }

    private fun articleFromAtomEntry(entryXml: String, sourceName: String): NewsArticle? {
        val title = extractFirstTagValue(entryXml, "title")?.decodeXmlEntities()?.trim().orEmpty()
        val hrefLink = extractFirstLinkHref(entryXml)?.decodeXmlEntities()?.trim()
        val textLink = extractFirstTagValue(entryXml, "link")?.decodeXmlEntities()?.trim()
        val link = hrefLink ?: textLink.orEmpty()
        val summary = (
            extractFirstTagValue(entryXml, "summary")
                ?: extractFirstTagValue(entryXml, "content")
                ?: extractFirstTagValue(entryXml, "description")
            )
            ?.stripHtml()
            ?.decodeXmlEntities()
            ?.collapseSpaces()
            ?.trim()
            .orEmpty()
        val published = extractFirstTagValue(entryXml, "published")
            ?: extractFirstTagValue(entryXml, "updated")
            ?: extractFirstTagValue(entryXml, "pubDate")

        if (title.isBlank() || link.isBlank()) return null

        return NewsArticle(
            id = link.lowercase(),
            title = title,
            summary = if (summary.isBlank()) "No summary available" else summary,
            url = link,
            sourceName = sourceName,
            publishedAtEpochMillis = parsePublishedDate(published),
        )
    }

    private fun extractFirstTagValue(xml: String, tagName: String): String? {
        val regex = Regex("""(?is)<$tagName\b[^>]*>(.*?)</$tagName>""")
        return regex.find(xml)?.groupValues?.getOrNull(1)
    }

    private fun extractFirstLinkHref(xml: String): String? {
        val regex = Regex("""(?is)<link\b[^>]*href\s*=\s*['\"]([^'\"]+)['\"][^>]*/?>""")
        return regex.find(xml)?.groupValues?.getOrNull(1)
    }

    private fun parsePublishedDate(rawValue: String?): Long? {
        val value = rawValue?.trim()?.takeIf { it.isNotEmpty() } ?: return null

        parseInstantOrNull(value)?.let { return it.toEpochMilliseconds() }

        RFC_1123_REGEX.matchEntire(value)?.let { match ->
            val day = match.groupValues[1].toIntOrNull() ?: return@let null
            val monthText = match.groupValues[2]
            val month = MONTHS[monthText] ?: return@let null
            val year = match.groupValues[3].toIntOrNull() ?: return@let null
            val hour = match.groupValues[4].toIntOrNull() ?: return@let null
            val minute = match.groupValues[5].toIntOrNull() ?: return@let null
            val second = match.groupValues[6].toIntOrNull() ?: return@let null

            val isoNormalized = buildString {
                append(year.toString().padStart(4, '0'))
                append('-')
                append(month.toString().padStart(2, '0'))
                append('-')
                append(day.toString().padStart(2, '0'))
                append('T')
                append(hour.toString().padStart(2, '0'))
                append(':')
                append(minute.toString().padStart(2, '0'))
                append(':')
                append(second.toString().padStart(2, '0'))
                append('Z')
            }
            return parseInstantOrNull(isoNormalized)?.toEpochMilliseconds()
        }

        return null
    }

    private fun parseInstantOrNull(value: String): Instant? {
        return try {
            Instant.parse(value)
        } catch (_: Throwable) {
            null
        }
    }

    private val RSS_ITEM_REGEX = Regex("""(?is)<item\b[^>]*>.*?</item>""")
    private val ATOM_ENTRY_REGEX = Regex("""(?is)<entry\b[^>]*>.*?</entry>""")
    private val HTML_REGEX = Regex("""(?is)<[^>]+>""")
    private val SPACE_REGEX = Regex("""\s+""")
    private val RFC_1123_REGEX = Regex("""(?i)^[A-Za-z]{3},\s*(\d{1,2})\s+([A-Za-z]{3})\s+(\d{4})\s+(\d{2}):(\d{2}):(\d{2})\s+[A-Za-z+-0-9:]+$""")
    private val MONTHS = mapOf(
        "Jan" to 1,
        "Feb" to 2,
        "Mar" to 3,
        "Apr" to 4,
        "May" to 5,
        "Jun" to 6,
        "Jul" to 7,
        "Aug" to 8,
        "Sep" to 9,
        "Oct" to 10,
        "Nov" to 11,
        "Dec" to 12,
    )

    private fun String.stripHtml(): String {
        return this
            .replace("<![CDATA[", "")
            .replace("]]>", "")
            .let { HTML_REGEX.replace(it, " ") }
    }
    private fun String.collapseSpaces(): String = SPACE_REGEX.replace(this, " ")
    private fun String.decodeXmlEntities(): String {
        return this
            .replace("<![CDATA[", "")
            .replace("]]>", "")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
    }
}
