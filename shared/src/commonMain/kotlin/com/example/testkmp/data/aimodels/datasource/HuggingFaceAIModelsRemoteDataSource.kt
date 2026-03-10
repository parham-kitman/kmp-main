package com.example.testkmp.data.aimodels.datasource

import com.example.testkmp.core.network.ApiEndpoint
import com.example.testkmp.core.network.NetworkClient
import com.example.testkmp.domain.aimodels.model.AIModel
import com.example.testkmp.domain.aimodels.model.AIModelDetail
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.datetime.Instant

internal class HuggingFaceAIModelsRemoteDataSource(
    private val networkClient: NetworkClient,
) : HuggingFaceAIModelsDataSource {
    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun searchModels(query: String, limit: Int, pipelineTag: String?): List<AIModel> {
        val endpoint = ApiEndpoint(
            host = "huggingface.co",
            path = "/api/models",
            queryItems = buildList {
                add(com.example.testkmp.core.network.QueryItem("search", query))
                add(com.example.testkmp.core.network.QueryItem("limit", limit.toString()))
                add(com.example.testkmp.core.network.QueryItem("full", "true"))
                if (!pipelineTag.isNullOrBlank()) {
                    add(com.example.testkmp.core.network.QueryItem("pipeline_tag", pipelineTag))
                }
            },
        )

        val response = networkClient.request(endpoint)
        val jsonArray = json.parseToJsonElement(response.body.decodeToString()).jsonArray
        return jsonArray.mapNotNull { element -> element.toAiModelOrNull() }
    }

    override suspend fun fetchModelDetail(modelId: String): AIModelDetail {
        val endpoint = ApiEndpoint(
            host = "huggingface.co",
            path = "/api/models/$modelId",
            queryItems = listOf(com.example.testkmp.core.network.QueryItem("full", "true")),
        )

        val response = networkClient.request(endpoint)
        val root = json.parseToJsonElement(response.body.decodeToString()).jsonObject

        val id = root.stringOrNull("id") ?: modelId
        val tags = root.stringArrayOrEmpty("tags")
        val cardData = root.objectOrNull("cardData")

        val subtitle = cardData?.stringOrNull("summary")
            ?: cardData?.stringOrNull("model_description")
            ?: root.stringOrNull("pipeline_tag")

        val safetensorsObject = root.objectOrNull("safetensors")
        val safetensorsTotalBytes = safetensorsObject?.longOrNull("total")
        val usedStorageBytes = root.longOrNull("usedStorage")
        val precisionEntry = safetensorsObject
            ?.objectOrNull("parameters")
            ?.maxLongEntryOrNull()
        val parameterCount = cardData?.longOrNull("params") ?: precisionEntry?.second
        val configObject = root.objectOrNull("config")

        val name = id.substringAfterLast('/')

        return AIModelDetail(
            id = id,
            name = name,
            provider = "Hugging Face",
            imageUrl = root.stringOrNull("thumbnail") ?: cardData?.stringOrNull("thumbnail"),
            subtitle = subtitle,
            author = root.stringOrNull("author"),
            libraryName = cardData?.stringOrNull("library_name") ?: root.stringOrNull("library_name"),
            revision = root.stringOrNull("sha") ?: root.stringOrNull("lastModified"),
            pipelineTag = root.stringOrNull("pipeline_tag"),
            tags = tags,
            likes = root.intOrNull("likes"),
            downloads = root.intOrNull("downloads"),
            runs = null,
            isPrivate = root.booleanOrNull("private"),
            isDisabled = root.booleanOrNull("disabled"),
            inferenceStatus = root.stringOrNull("inference"),
            createdAtEpochMillis = root.stringOrNull("createdAt")?.toIso8601EpochMillisOrNull(),
            lastUpdatedEpochMillis = root.stringOrNull("lastModified")?.toIso8601EpochMillisOrNull(),
            gated = root.primitiveOrNull("gated")?.contentOrNullSafe(),
            license = cardData?.stringOrNull("license"),
            languages = cardData?.stringArrayOrEmpty("language") ?: emptyList(),
            fileCount = root.arrayOrNull("siblings")?.size ?: 0,
            spaceCount = root.arrayOrNull("spaces")?.size ?: 0,
            safetensorsTotalBytes = safetensorsTotalBytes,
            usedStorageBytes = usedStorageBytes,
            parameterCount = parameterCount,
            precisionType = precisionEntry?.first?.uppercase(),
            modelType = configObject?.stringOrNull("model_type") ?: root.stringOrNull("pipeline_tag"),
            architectures = configObject?.stringArrayOrEmpty("architectures") ?: emptyList(),
            replicateExample = null,
        )
    }

    private fun JsonElement.toAiModelOrNull(): AIModel? {
        val root = this as? JsonObject ?: return null
        val id = root.stringOrNull("id") ?: return null
        val name = id.substringAfterLast('/')
        val pipelineTag = root.stringOrNull("pipeline_tag")
        val tags = root.stringArrayOrEmpty("tags")
        val cardData = root.objectOrNull("cardData")
        val summary = cardData?.stringOrNull("summary")
            ?: cardData?.stringOrNull("model_description")
            ?: pipelineTag?.let { "Pipeline: $it" }
            ?: "Hugging Face model"

        return AIModel(
            id = id,
            name = name,
            provider = "Hugging Face",
            imageUrl = root.stringOrNull("thumbnail") ?: cardData?.stringOrNull("thumbnail"),
            author = root.stringOrNull("author"),
            tags = tags,
            summary = summary,
            pipelineTag = pipelineTag,
            likes = root.intOrNull("likes"),
            downloads = root.intOrNull("downloads"),
            runs = null,
            lastUpdatedEpochMillis = null,
            gated = root.primitiveOrNull("gated")?.contentOrNullSafe(),
        )
    }
}

private fun JsonObject.stringOrNull(key: String): String? {
    return primitiveOrNull(key)?.contentOrNullSafe()?.takeIf { it.isNotBlank() }
}

private fun JsonObject.intOrNull(key: String): Int? {
    return primitiveOrNull(key)?.intOrNull
}

private fun JsonObject.longOrNull(key: String): Long? {
    val primitive = primitiveOrNull(key) ?: return null
    return primitive.longOrNull
        ?: primitive.intOrNull?.toLong()
        ?: primitive.contentOrNullSafe()?.toLongOrNull()
}

private fun JsonObject.booleanOrNull(key: String): Boolean? {
    return primitiveOrNull(key)?.booleanOrNull
}

private fun JsonObject.primitiveOrNull(key: String): JsonPrimitive? {
    return this[key]?.jsonPrimitive
}

private fun JsonObject.arrayOrNull(key: String): JsonArray? {
    return this[key] as? JsonArray
}

private fun JsonObject.objectOrNull(key: String): JsonObject? {
    return this[key] as? JsonObject
}

private fun JsonObject.stringArrayOrEmpty(key: String): List<String> {
    val array = arrayOrNull(key) ?: return emptyList()
    return array.mapNotNull { it.jsonPrimitive.contentOrNullSafe()?.takeIf { value -> value.isNotBlank() } }
}

private fun JsonPrimitive.contentOrNullSafe(): String? {
    val value = content
    return if (value == "null") null else value
}

private fun JsonObject.maxLongEntryOrNull(): Pair<String, Long>? {
    var maxEntry: Pair<String, Long>? = null
    for ((key, element) in this) {
        val primitive = element as? JsonPrimitive ?: continue
        val parsed = primitive.longOrNull
            ?: primitive.intOrNull?.toLong()
            ?: primitive.contentOrNullSafe()?.toScaledLongOrNull()
            ?: continue
        if (maxEntry == null || parsed > maxEntry.second) {
            maxEntry = key to parsed
        }
    }
    return maxEntry
}

private fun String.toScaledLongOrNull(): Long? {
    val normalized = trim().replace(",", "")
    if (normalized.isEmpty()) return null

    val multiplier = when (normalized.last().uppercaseChar()) {
        'K' -> 1_000L
        'M' -> 1_000_000L
        'B' -> 1_000_000_000L
        'T' -> 1_000_000_000_000L
        else -> 1L
    }

    val numericPart = if (multiplier == 1L) normalized else normalized.dropLast(1)
    if (numericPart.isEmpty()) return null

    val dotIndex = numericPart.indexOf('.')
    if (dotIndex < 0) {
        val integerValue = numericPart.toLongOrNull() ?: return null
        return integerValue * multiplier
    }

    val integerPartRaw = numericPart.substring(0, dotIndex)
    val fractionalPartRaw = numericPart.substring(dotIndex + 1).take(12)

    val integerPart = if (integerPartRaw.isEmpty()) 0L else integerPartRaw.toLongOrNull() ?: return null
    val fractionalDigits = fractionalPartRaw.filter { it.isDigit() }

    var result = integerPart * multiplier
    if (fractionalDigits.isNotEmpty()) {
        val fractionalValue = fractionalDigits.toLongOrNull() ?: return null
        var scale = 1L
        repeat(fractionalDigits.length) { scale *= 10L }
        result += (fractionalValue * multiplier) / scale
    }

    return result
}

private fun String.toIso8601EpochMillisOrNull(): Long? {
    val trimmed = trim()
    if (trimmed.isEmpty()) return null
    return runCatching { Instant.parse(trimmed).toEpochMilliseconds() }.getOrNull()
}
