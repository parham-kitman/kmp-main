package com.example.testkmp.data.skills.datasource

import com.example.testkmp.domain.skills.model.SkillReference

internal data class ParsedSkillMarkdown(
    val name: String,
    val summary: String,
    val references: List<SkillReference>,
    val headings: List<String>,
    val body: String,
)

internal object SkillMarkdownParser {
    fun parse(markdown: String, fallbackName: String): ParsedSkillMarkdown {
        val frontmatter = extractFrontmatter(markdown)
        val name = frontmatter["name"] ?: fallbackName
        val strippedBody = strippedMarkdown(markdown)
        val summary = frontmatter["description"] ?: firstParagraph(strippedBody) ?: "Skill instructions"
        val references = markdownLinks(markdown)
        val headings = markdownHeadings(markdown)

        return ParsedSkillMarkdown(
            name = name,
            summary = summary,
            references = references,
            headings = headings,
            body = strippedBody,
        )
    }

    private fun extractFrontmatter(markdown: String): Map<String, String> {
        val match = FRONTMATTER_REGEX.find(markdown) ?: return emptyMap()
        val block = match.groupValues.getOrNull(1).orEmpty()
        if (block.isBlank()) return emptyMap()

        val result = mutableMapOf<String, String>()
        block.lineSequence().forEach { line ->
            val parts = line.split(':', limit = 2)
            if (parts.size != 2) return@forEach

            val key = parts[0].trim()
            val value = parts[1].trim().trim('"', '\'')
            if (key.isNotEmpty() && value.isNotEmpty()) {
                result[key] = value
            }
        }

        return result
    }

    private fun markdownLinks(markdown: String): List<SkillReference> {
        return MARKDOWN_LINK_REGEX.findAll(markdown).mapNotNull { match ->
            val title = match.groupValues.getOrNull(1)?.trim().orEmpty()
            val url = match.groupValues.getOrNull(2)?.trim().orEmpty()
            if (title.isBlank() || url.isBlank()) return@mapNotNull null

            SkillReference(
                title = title,
                url = url,
            )
        }.toList()
    }

    private fun markdownHeadings(markdown: String): List<String> {
        return HEADING_REGEX.findAll(markdown).mapNotNull { match ->
            match.groupValues.getOrNull(1)?.trim()?.takeIf { it.isNotEmpty() }
        }.toList()
    }

    private fun firstParagraph(content: String): String? {
        return content.lineSequence()
            .map { it.trim() }
            .firstOrNull { it.isNotEmpty() }
    }

    private fun strippedMarkdown(markdown: String): String {
        var result = markdown
        result = FRONTMATTER_WITH_TRAILING_NEWLINES_REGEX.replace(result, "")
        result = MARKDOWN_LINK_REGEX.replace(result) { match ->
            match.groupValues.getOrNull(1).orEmpty()
        }
        result = MARKDOWN_CONTROL_REGEX.replace(result, "")
        result = MANY_NEWLINES_REGEX.replace(result, "\n\n")
        return result.trim()
    }

    private val FRONTMATTER_REGEX = Regex("(?s)^---\\n(.*?)\\n---")
    private val FRONTMATTER_WITH_TRAILING_NEWLINES_REGEX = Regex("(?s)^---\\n.*?\\n---\\n?")
    private val MARKDOWN_LINK_REGEX = Regex("\\[([^\\]]+)]\\((https?://[^)\\s]+)\\)")
    private val HEADING_REGEX = Regex("(?m)^##+\\s+(.+)$")
    private val MARKDOWN_CONTROL_REGEX = Regex("`|\\*\\*|__|#")
    private val MANY_NEWLINES_REGEX = Regex("\\n{3,}")
}
