package com.example.testkmp.data.aimodels.datasource

import com.example.testkmp.core.config.AppSecretsProvider
import com.example.testkmp.core.config.SecretName
import com.example.testkmp.core.config.platformAppSecretsProvider
import com.example.testkmp.core.network.ApiEndpoint
import com.example.testkmp.core.network.NetworkClient
import com.example.testkmp.core.network.NetworkError
import com.example.testkmp.core.network.QueryItem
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

internal class ReplicateAIModelsRemoteDataSource(
    private val networkClient: NetworkClient,
    private val secrets: AppSecretsProvider = platformAppSecretsProvider(),
) : ReplicateAIModelsDataSource {
    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun listPublicModels(cursor: String?): ReplicateModelsPage {
        val endpoint = ApiEndpoint(
            host = "api.replicate.com",
            path = "/v1/models",
            queryItems = buildList {
                add(QueryItem("sort_by", "latest_version_created_at"))
                add(QueryItem("sort_direction", "desc"))
                if (!cursor.isNullOrBlank()) add(QueryItem("cursor", cursor))
            },
            headers = replicateHeaders(),
        )

        val response = requestWithReplicateErrorMapping(endpoint)
        val root = json.parseToJsonElement(response.body.decodeToString()).jsonObject
        val results = root["results"]?.jsonArray.orEmpty().mapNotNull { item ->
            (item as? JsonObject)?.toAiModelOrNull()
        }

        val nextCursor = extractCursor(root.stringOrNull("next"))
        return ReplicateModelsPage(results = results, nextCursor = nextCursor)
    }

    override suspend fun fetchModel(owner: String, name: String): AIModelDetail {
        val endpoint = ApiEndpoint(
            host = "api.replicate.com",
            path = "/v1/models/$owner/$name",
            headers = replicateHeaders(),
        )

        val response = requestWithReplicateErrorMapping(endpoint)
        val root = json.parseToJsonElement(response.body.decodeToString()).jsonObject
        val id = "${owner}/${name}"
        val tags = root.stringArrayOrEmpty("tags")
        val inferredTask = inferReplicatePipelineTag(
            owner = owner,
            name = name,
            description = root.stringOrNull("description")
        )
        val pipelineTag = root.stringOrNull("pipeline_tag") ?: root.stringOrNull("task") ?: inferredTask
        val example = root.objectOrNull("default_example")?.toReplicateExampleOrNull()

        return AIModelDetail(
            id = id,
            name = root.stringOrNull("name") ?: name,
            provider = "Replicate",
            imageUrl = root.stringOrNull("cover_image_url"),
            subtitle = root.stringOrNull("description"),
            author = root.stringOrNull("owner") ?: owner,
            libraryName = null,
            revision = root.objectOrNull("latest_version")?.stringOrNull("id"),
            pipelineTag = pipelineTag,
            tags = tags,
            likes = null,
            downloads = null,
            runs = root.intOrNull("run_count"),
            isPrivate = root.booleanOrNull("private"),
            isDisabled = root.booleanOrNull("disabled"),
            inferenceStatus = null,
            createdAtEpochMillis = null,
            lastUpdatedEpochMillis = root.objectOrNull("latest_version")
                ?.stringOrNull("created_at")
                ?.toIso8601EpochMillisOrNull(),
            gated = null,
            license = root.stringOrNull("license") ?: root.stringOrNull("license_url"),
            languages = emptyList(),
            fileCount = 0,
            spaceCount = 0,
            safetensorsTotalBytes = null,
            usedStorageBytes = null,
            parameterCount = null,
            precisionType = null,
            modelType = root.stringOrNull("task"),
            architectures = emptyList(),
            replicateExample = example,
        )
    }

    private fun JsonObject.toAiModelOrNull(): AIModel? {
        val owner = stringOrNull("owner") ?: return null
        val name = stringOrNull("name") ?: return null
        val id = "$owner/$name"
        val task = stringOrNull("pipeline_tag")
            ?: stringOrNull("task")
            ?: inferReplicatePipelineTag(
            owner = owner,
            name = name,
            description = stringOrNull("description")
            )

        return AIModel(
            id = id,
            name = name,
            provider = "Replicate",
            imageUrl = stringOrNull("cover_image_url"),
            author = owner,
            tags = stringArrayOrEmpty("tags"),
            summary = stringOrNull("description") ?: "Replicate model",
            pipelineTag = task,
            likes = null,
            downloads = null,
            runs = intOrNull("run_count"),
            lastUpdatedEpochMillis = objectOrNull("latest_version")
                ?.stringOrNull("created_at")
                ?.toIso8601EpochMillisOrNull(),
            gated = null,
        )
    }

    private fun replicateHeaders(): Map<String, String> {
        val token = secrets.token(SecretName.REPLICATE_API_TOKEN)?.raw
        return buildMap {
            put("Accept", "application/json")
            if (!token.isNullOrBlank()) {
                put("Authorization", "Token $token")
            }
        }
    }

    private fun extractCursor(nextUrl: String?): String? {
        if (nextUrl.isNullOrBlank()) return null
        val query = nextUrl.substringAfter('?', missingDelimiterValue = "")
        if (query.isBlank()) return null

        return query
            .split('&')
            .firstOrNull { it.startsWith("cursor=") }
            ?.substringAfter('=')
            ?.takeIf { it.isNotBlank() }
    }

    private suspend fun requestWithReplicateErrorMapping(endpoint: ApiEndpoint): com.example.testkmp.core.network.ApiResponse {
        return try {
            networkClient.request(endpoint)
        } catch (error: NetworkError.UnsuccessfulStatusCode) {
            throw IllegalStateException(messageForStatus(error.statusCode), error)
        } catch (error: NetworkError.RequestFailed) {
            throw IllegalStateException("Replicate request failed. Check internet connectivity and try again.", error)
        }
    }

    private fun messageForStatus(statusCode: Int): String {
        val tokenConfigured = secrets.diagnostics(SecretName.REPLICATE_API_TOKEN).isConfigured
        return when (statusCode) {
            401, 403 -> {
                if (tokenConfigured) {
                    "Replicate authentication failed. Check REPLICATE_API_TOKEN value."
                } else {
                    "Replicate API token is missing. Configure REPLICATE_API_TOKEN in environment or Info.plist."
                }
            }

            429 -> "Replicate rate limit reached. Please try again shortly."
            in 500..599 -> "Replicate service is temporarily unavailable (HTTP $statusCode)."
            else -> "Replicate request failed with HTTP $statusCode."
        }
    }
}

private fun JsonObject.toReplicateExampleOrNull(): com.example.testkmp.domain.aimodels.model.AIModelReplicateExample? {
    val inputPairs = objectOrNull("input")
        ?.toSortedKeyValueList()
        .orEmpty()
    val metricPairs = objectOrNull("metrics")
        ?.toSortedKeyValueList()
        .orEmpty()
    val outputUrls = arrayOrNull("output")
        ?.mapNotNull { (it as? JsonPrimitive)?.contentOrNullSafe() }
        .orEmpty()

    if (inputPairs.isEmpty() && metricPairs.isEmpty() && outputUrls.isEmpty()) {
        return null
    }

    return com.example.testkmp.domain.aimodels.model.AIModelReplicateExample(
        id = stringOrNull("id"),
        status = stringOrNull("status"),
        createdAtEpochMillis = stringOrNull("created_at")?.toIso8601EpochMillisOrNull(),
        completedAtEpochMillis = stringOrNull("completed_at")?.toIso8601EpochMillisOrNull(),
        inputKeyValues = inputPairs,
        metricsKeyValues = metricPairs,
        outputUrls = outputUrls,
    )
}

private fun JsonObject.toSortedKeyValueList(): List<com.example.testkmp.domain.aimodels.model.AIModelKeyValue> {
    return entries
        .map { (key, value) ->
            com.example.testkmp.domain.aimodels.model.AIModelKeyValue(
                key = key,
                value = value.toDisplayString(),
            )
        }
        .sortedBy { it.key }
}

private fun JsonElement.toDisplayString(): String {
    val primitive = this as? JsonPrimitive
    if (primitive != null) {
        primitive.booleanOrNull?.let { return it.toString() }
        primitive.intOrNull?.let { return it.toString() }
        primitive.contentOrNullSafe()?.let { return it }
    }

    val objectValue = this as? JsonObject
    if (objectValue != null) {
        return objectValue.entries.joinToString(separator = ", ") { "${it.key}: ${it.value.toDisplayString()}" }
    }

    val arrayValue = this as? JsonArray
    if (arrayValue != null) {
        return arrayValue.joinToString(separator = ", ") { it.toDisplayString() }
    }

    return toString()
}

private fun inferReplicatePipelineTag(owner: String, name: String, description: String?): String? {
    val text = listOf(owner, name, description.orEmpty()).joinToString(" ").lowercase()

    return when {
        text.contains("text to image") || text.contains("txt2img") || text.contains("diffusion") -> "text-to-image"
        text.contains("image to image") || text.contains("img2img") || text.contains("inpaint") || text.contains("upscal") -> "image-to-image"
        text.contains("text to video") || text.contains("video generation") -> "text-to-video"
        text.contains("video") -> "video-classification"
        text.contains("speech") || text.contains("asr") || text.contains("transcrib") -> "automatic-speech-recognition"
        text.contains("text to speech") || text.contains("tts") || text.contains("voice") -> "text-to-speech"
        text.contains("audio") -> "audio-classification"
        text.contains("embed") || text.contains("feature") -> "feature-extraction"
        text.contains("classif") -> "text-classification"
        text.contains("summar") -> "summarization"
        text.contains("translat") -> "translation"
        text.contains("question answering") || text.contains("q&a") || text.contains("qa") -> "question-answering"
        text.contains("llm") || text.contains("chat") || text.contains("instruct") || text.contains("text generation") -> "text-generation"
        text.contains("segment") -> "image-segmentation"
        text.contains("detect") -> "object-detection"
        else -> null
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

private fun JsonObject.stringArrayOrEmpty(key: String): List<String> {
    val array = this[key] as? JsonArray ?: return emptyList()
    return array.mapNotNull { item ->
        item.jsonPrimitive.contentOrNullSafe()?.takeIf { it.isNotBlank() }
    }
}

private fun JsonObject.objectOrNull(key: String): JsonObject? {
    return this[key] as? JsonObject
}

private fun JsonObject.arrayOrNull(key: String): JsonArray? {
    return this[key] as? JsonArray
}

private fun JsonObject.primitiveOrNull(key: String): JsonPrimitive? {
    return this[key]?.jsonPrimitive
}

private fun JsonPrimitive.contentOrNullSafe(): String? {
    val value = content
    return if (value == "null") null else value
}

private fun String.toIso8601EpochMillisOrNull(): Long? {
    val trimmed = trim()
    if (trimmed.isEmpty()) return null
    return runCatching { Instant.parse(trimmed).toEpochMilliseconds() }.getOrNull()
}
