package com.example.testkmp.domain.linkhandling.usecase

import com.example.testkmp.domain.linkhandling.model.LinkOpenContext
import com.example.testkmp.domain.linkhandling.model.LinkOpenDecision
import com.example.testkmp.domain.linkhandling.model.LinkOpenMode

interface LinkHandlingUseCase {
    fun decide(rawUrl: String, context: LinkOpenContext = LinkOpenContext()): LinkOpenDecision
}

fun createLinkHandlingUseCase(): LinkHandlingUseCase = DefaultLinkHandlingUseCase()

class LinkHandlingUseCaseFactory {
    fun make(): LinkHandlingUseCase = createLinkHandlingUseCase()
}

internal class DefaultLinkHandlingUseCase : LinkHandlingUseCase {
    override fun decide(rawUrl: String, context: LinkOpenContext): LinkOpenDecision {
        val trimmedUrl = rawUrl.trim()
        if (trimmedUrl.isEmpty()) {
            return LinkOpenDecision(
                mode = LinkOpenMode.BLOCK,
                reason = "Empty URL",
            )
        }

        val scheme = trimmedUrl.substringBefore(":", missingDelimiterValue = "").lowercase()
        if (scheme.isEmpty()) {
            return LinkOpenDecision(
                mode = LinkOpenMode.BLOCK,
                reason = "Missing URL scheme",
            )
        }

        return when (scheme) {
            "http", "https" -> LinkOpenDecision(
                mode = LinkOpenMode.IN_APP,
                normalizedUrl = trimmedUrl,
            )

            "mailto", "tel", "sms" -> LinkOpenDecision(
                mode = LinkOpenMode.EXTERNAL,
                normalizedUrl = trimmedUrl,
            )

            else -> LinkOpenDecision(
                mode = LinkOpenMode.EXTERNAL,
                normalizedUrl = trimmedUrl,
            )
        }
    }
}
