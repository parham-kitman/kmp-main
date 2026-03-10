package com.example.testkmp.data.skills.datasource

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SkillMarkdownParserTest {

    @Test
    fun parse_extractsFrontmatterHeadingsAndReferences() {
        val markdown = """
            ---
            name: Repo Analyzer
            description: Analyze repositories effectively.
            ---

            ## Instructions
            Follow [GitHub Docs](https://docs.github.com).

            ## Examples
            Use [Sample](https://example.com/sample).
        """.trimIndent()

        val parsed = SkillMarkdownParser.parse(markdown, fallbackName = "Fallback")

        assertEquals("Repo Analyzer", parsed.name)
        assertEquals("Analyze repositories effectively.", parsed.summary)
        assertEquals(listOf("Instructions", "Examples"), parsed.headings)
        assertEquals(2, parsed.references.size)
        assertTrue(parsed.body.contains("Follow GitHub Docs."))
    }

    @Test
    fun parse_usesFallbackNameWhenFrontmatterMissing() {
        val markdown = """
            # Title

            First paragraph summary.
        """.trimIndent()

        val parsed = SkillMarkdownParser.parse(markdown, fallbackName = "Fallback")

        assertEquals("Fallback", parsed.name)
        assertEquals("Title", parsed.summary)
    }
}
