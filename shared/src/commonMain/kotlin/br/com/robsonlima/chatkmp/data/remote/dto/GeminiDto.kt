package br.com.robsonlima.chatkmp.data.remote.dto

import kotlinx.serialization.Serializable

/**
 * Request body for the Gemini `streamGenerateContent` endpoint.
 *
 * @see <a href="https://ai.google.dev/api/generate-content">Generate content API</a>
 */
@Serializable
data class GeminiRequest(
    val contents: List<GeminiContent>
)

/**
 * One turn in the Gemini `contents` array (`user` or `model` role).
 *
 * @property role `"user"` or `"model"`; omitted for the first user message in some payloads.
 * @property parts Text segments that make up this turn.
 */
@Serializable
data class GeminiContent(
    val role: String? = null,
    val parts: List<GeminiPart>
)

/**
 * A text part inside [GeminiContent].
 */
@Serializable
data class GeminiPart(
    val text: String
)

/**
 * Parsed chunk or full response from Gemini (SSE `data:` lines or single JSON body).
 */
@Serializable
data class GeminiResponse(
    val candidates: List<GeminiCandidate>? = null,
    val usageMetadata: GeminiUsageMetadata? = null
)

/**
 * One generated candidate in a [GeminiResponse].
 */
@Serializable
data class GeminiCandidate(
    val content: GeminiContent? = null,
    val finishReason: String? = null,
    val index: Int? = null
)

/**
 * Token usage metadata returned by the API when available.
 */
@Serializable
data class GeminiUsageMetadata(
    val promptTokenCount: Int? = null,
    val candidatesTokenCount: Int? = null,
    val totalTokenCount: Int? = null
)
