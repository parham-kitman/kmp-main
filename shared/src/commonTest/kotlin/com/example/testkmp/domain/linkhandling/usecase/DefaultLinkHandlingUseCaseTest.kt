package com.example.testkmp.domain.linkhandling.usecase

import com.example.testkmp.domain.linkhandling.model.LinkFeature
import com.example.testkmp.domain.linkhandling.model.LinkOpenContext
import com.example.testkmp.domain.linkhandling.model.LinkOpenMode
import kotlin.test.Test
import kotlin.test.assertEquals

class DefaultLinkHandlingUseCaseTest {

    private val useCase: LinkHandlingUseCase = createLinkHandlingUseCase()

    @Test
    fun decide_httpUrl_returnsInAppWithNormalizedUrl() {
        val decision = useCase.decide(
            rawUrl = "https://example.com/news",
            context = LinkOpenContext(feature = LinkFeature.NEWS, source = "ios"),
        )

        assertEquals(LinkOpenMode.IN_APP, decision.mode)
        assertEquals("https://example.com/news", decision.normalizedUrl)
        assertEquals(null, decision.reason)
    }

    @Test
    fun decide_mailtoUrl_returnsExternal() {
        val decision = useCase.decide(
            rawUrl = "mailto:support@example.com",
            context = LinkOpenContext(feature = LinkFeature.SKILLS, source = "ios"),
        )

        assertEquals(LinkOpenMode.EXTERNAL, decision.mode)
        assertEquals("mailto:support@example.com", decision.normalizedUrl)
    }

    @Test
    fun decide_emptyUrl_returnsBlocked() {
        val decision = useCase.decide(rawUrl = "   ")

        assertEquals(LinkOpenMode.BLOCK, decision.mode)
        assertEquals(null, decision.normalizedUrl)
        assertEquals("Empty URL", decision.reason)
    }

    @Test
    fun decide_missingScheme_returnsBlocked() {
        val decision = useCase.decide(rawUrl = "example.com/path")

        assertEquals(LinkOpenMode.BLOCK, decision.mode)
        assertEquals(null, decision.normalizedUrl)
        assertEquals("Missing URL scheme", decision.reason)
    }
}
