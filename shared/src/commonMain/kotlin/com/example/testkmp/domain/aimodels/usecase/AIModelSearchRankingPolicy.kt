package com.example.testkmp.domain.aimodels.usecase

import com.example.testkmp.domain.aimodels.model.AIModel
import com.example.testkmp.domain.aimodels.model.AIModelSortOrder
import kotlin.math.ln

internal interface AIModelSearchRankingPolicy {
    fun rank(models: List<AIModel>, rawQuery: String, sortOrder: AIModelSortOrder): List<AIModel>
}

internal class DefaultAIModelSearchRankingPolicy : AIModelSearchRankingPolicy {
    override fun rank(models: List<AIModel>, rawQuery: String, sortOrder: AIModelSortOrder): List<AIModel> {
        if (models.isEmpty()) return emptyList()

        val query = rawQuery.trim().lowercase()
        val maxPopularity = models.maxOfOrNull { popularityValue(it) } ?: 1.0

        val rankedModels = models
            .map { model ->
                val relevance = relevanceScore(model, query)
                val popularity = (popularityValue(model) / maxPopularity).coerceIn(0.0, 1.0)
                val freshness = freshnessScore(model.lastUpdatedEpochMillis)
                val providerConfidence = providerConfidenceScore(model.provider)

                val score =
                    (relevance * 0.45) +
                    (popularity * 0.30) +
                    (freshness * 0.20) +
                    (providerConfidence * 0.05)

                model.copy(
                    rankingScore = score,
                    rankingReasons = rankingReasons(
                        relevance = relevance,
                        popularity = popularity,
                        freshness = freshness,
                        providerConfidence = providerConfidence,
                        hasQuery = query.isNotBlank(),
                    ),
                )
            }

        return rankedModels.sortedWith(comparatorFor(sortOrder))
    }

    private fun comparatorFor(sortOrder: AIModelSortOrder): Comparator<AIModel> {
        return when (sortOrder) {
            AIModelSortOrder.RELEVANCE -> {
                compareByDescending<AIModel> { it.rankingScore ?: 0.0 }
                    .thenByDescending { popularityValue(it) }
                    .thenBy { it.name.lowercase() }
            }

            AIModelSortOrder.POPULARITY -> {
                compareByDescending<AIModel> { popularityValue(it) }
                    .thenByDescending { it.rankingScore ?: 0.0 }
                    .thenBy { it.name.lowercase() }
            }

            AIModelSortOrder.NEWEST -> {
                compareByDescending<AIModel> { it.lastUpdatedEpochMillis ?: Long.MIN_VALUE }
                    .thenByDescending { it.rankingScore ?: 0.0 }
                    .thenBy { it.name.lowercase() }
            }

            AIModelSortOrder.NAME_ASC -> {
                compareBy<AIModel> { it.name.lowercase() }
                    .thenByDescending { it.rankingScore ?: 0.0 }
            }
        }
    }

    private fun popularityValue(model: AIModel): Double {
        val likes = model.likes?.toDouble() ?: 0.0
        val downloads = model.downloads?.toDouble() ?: 0.0
        val runs = model.runs?.toDouble() ?: 0.0
        return ln(1.0 + likes + downloads + runs)
    }

    private fun relevanceScore(model: AIModel, query: String): Double {
        if (query.isBlank()) return 0.6

        val name = model.name.lowercase()
        val summary = model.summary.lowercase()
        val author = model.author?.lowercase().orEmpty()
        val tags = model.tags.joinToString(" ").lowercase()
        val id = model.id.lowercase()

        return when {
            name == query -> 1.0
            name.contains(query) -> 0.95
            id.contains(query) -> 0.90
            author.contains(query) -> 0.82
            tags.contains(query) -> 0.75
            summary.contains(query) -> 0.68
            else -> 0.40
        }
    }

    private fun freshnessScore(lastUpdatedEpochMillis: Long?): Double {
        if (lastUpdatedEpochMillis == null) return 0.45

        val now = platformCurrentTimeMillis()
        val ageMillis = (now - lastUpdatedEpochMillis).coerceAtLeast(0L)
        val ageDays = ageMillis / MILLIS_PER_DAY

        return when {
            ageDays <= 7L -> 1.0
            ageDays <= 30L -> 0.85
            ageDays <= 90L -> 0.65
            ageDays <= 365L -> 0.45
            else -> 0.30
        }
    }

    private fun providerConfidenceScore(provider: String): Double {
        val normalized = provider.lowercase()
        return when {
            normalized.contains("hugging face") -> 0.90
            normalized.contains("replicate") -> 0.85
            else -> 0.75
        }
    }

    private fun rankingReasons(
        relevance: Double,
        popularity: Double,
        freshness: Double,
        providerConfidence: Double,
        hasQuery: Boolean,
    ): List<String> {
        val reasons = mutableListOf<String>()

        if (hasQuery && relevance >= 0.90) reasons += "strong query match"
        if (popularity >= 0.70) reasons += "high popularity"
        if (freshness >= 0.85) reasons += "recently updated"
        if (providerConfidence >= 0.85) reasons += "trusted provider"

        if (reasons.isEmpty()) reasons += "balanced relevance and quality"
        return reasons
    }

    private companion object {
        const val MILLIS_PER_DAY = 24L * 60L * 60L * 1000L
    }
}

internal expect fun platformCurrentTimeMillis(): Long
