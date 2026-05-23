package br.com.robsonlima.chatkmp.data.remote

import br.com.robsonlima.chatkmp.data.remote.dto.GeminiRequest
import br.com.robsonlima.chatkmp.data.remote.dto.GeminiResponse
import io.ktor.client.HttpClient
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.json.Json

/**
 * HTTP client wrapper for Google AI Studio (Gemini) streaming completions.
 *
 * Uses `streamGenerateContent` with Server-Sent Events (`alt=sse`). Each `data:` line
 * is parsed as [GeminiResponse] and the first text part is emitted to the [Flow].
 *
 * @param httpClient Ktor [HttpClient] configured in [br.com.robsonlima.chatkmp.di.networkModule].
 * @param apiKey Google AI Studio API key; must be non-blank or [streamCompletion] fails fast.
 */
class GeminiApiService(
    private val httpClient: HttpClient,
    private val apiKey: String
) {
    companion object {
        private const val MODEL = "gemini-2.5-flash"
        private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL"
        private const val TAG = "GeminiApiService"
    }

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    /**
     * Calls Gemini with streaming enabled and emits assistant text fragments.
     *
     * @param request Conversation encoded as [GeminiRequest].
     * @return Cold [Flow] of decoded text chunks from SSE or a single JSON fallback.
     * @throws IllegalStateException If [apiKey] is blank or the HTTP status is not successful.
     */
    fun streamCompletion(request: GeminiRequest): Flow<String> = flow {
        if (apiKey.isBlank()) {
            throw IllegalStateException(
                "GEMINI_API_KEY não configurada. Obtenha em Google AI Studio e defina no ambiente, em local.properties ou na run configuration do Gradle."
            )
        }

        val url = "$BASE_URL:streamGenerateContent?alt=sse&key=$apiKey"
        log("POST $BASE_URL (model=$MODEL, stream=true)")

        val response = httpClient.post(url) {
            contentType(ContentType.Application.Json)
            setBody(request)
        }

        val body = response.bodyAsText()

        if (!response.status.isSuccess()) {
            throw IllegalStateException("API Gemini Erro (${response.status.value}): $body")
        }

        var emitted = 0
        body.lines().forEach { line ->
            val trimmed = line.trim()
            if (trimmed.startsWith("data: ")) {
                val jsonChunk = trimmed.removePrefix("data: ")
                parseChunk(jsonChunk)?.let { content ->
                    emitted++
                    emit(content)
                }
            }
        }

        if (emitted == 0 && body.isNotBlank()) {
            // Tenta parsear como resposta única se não for SSE
            parseSingleResponse(body)?.let {
                emit(it)
                emitted++
            }
        }

        log("Chunks emitidos: $emitted")
    }

    private fun parseChunk(jsonChunk: String): String? {
        return runCatching {
            val parsed = json.decodeFromString<GeminiResponse>(jsonChunk)
            parsed.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
        }.getOrNull()
    }

    private fun parseSingleResponse(body: String): String? {
        return runCatching {
            val parsed = json.decodeFromString<GeminiResponse>(body)
            parsed.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
        }.getOrNull()
    }

    private fun log(message: String) {
        println("[$TAG] $message")
    }
}
