package br.com.robsonlima.chatgpt.data.remote

import br.com.robsonlima.chatgpt.data.remote.dto.ChatRequest
import br.com.robsonlima.chatgpt.data.remote.dto.ChatResponse
import br.com.robsonlima.chatgpt.data.remote.dto.OpenAiErrorResponse
import io.ktor.client.HttpClient
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.json.Json

class OpenAiApiService(
    private val httpClient: HttpClient,
    private val apiKey: String
) {
    companion object {
        private const val BASE_URL = "https://api.openai.com/v1/chat/completions"
        private const val TAG = "OpenAiApiService"
    }

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    fun streamCompletion(request: ChatRequest): Flow<String> = flow {
        if (apiKey.isBlank()) {
            throw IllegalStateException(
                "OPENAI_API_KEY não configurada. Defina no ambiente, em local.properties ou na run configuration do Gradle."
            )
        }

        log("POST $BASE_URL (model=${request.model}, stream=${request.stream})")

        val response = httpClient.post(BASE_URL) {
            contentType(ContentType.Application.Json)
            header(HttpHeaders.Authorization, "Bearer $apiKey")
            setBody(request)
        }

        val body = response.bodyAsText()
        log("HTTP ${response.status.value} — body length=${body.length}")

        if (!response.status.isSuccess()) {
            throw apiException(response.status, body)
        }

        if (body.isBlank()) {
            throw IllegalStateException("A API retornou corpo vazio.")
        }

        var emitted = 0

        if (body.contains("data: ")) {
            body.lines().forEach { line ->
                val trimmed = line.trim()
                if (trimmed.startsWith("data: ") && trimmed != "data: [DONE]") {
                    val jsonChunk = trimmed.removePrefix("data: ")
                    parseChunk(jsonChunk)?.let { content ->
                        emitted++
                        emit(content)
                    }
                }
            }
        } else {
            parseNonStreamBody(body)?.let { content ->
                emitted++
                emit(content)
            }
        }

        log("Chunks emitidos: $emitted")
        if (emitted == 0) {
            throw IllegalStateException(
                "Nenhum conteúdo na resposta da API. Trecho: ${body.take(300)}"
            )
        }
    }

    private fun parseChunk(jsonChunk: String): String? {
        return runCatching {
            val parsed = json.decodeFromString<ChatResponse>(jsonChunk)
            parsed.choices.firstOrNull()?.delta?.content
        }.onFailure { e ->
            log("Falha ao parsear chunk SSE: ${e.message} | $jsonChunk")
        }.getOrNull()?.takeIf { it.isNotEmpty() }
    }

    private fun parseNonStreamBody(body: String): String? {
        runCatching {
            json.decodeFromString<OpenAiErrorResponse>(body).error?.message
        }.getOrNull()?.let { message ->
            throw IllegalStateException(message)
        }

        return runCatching {
            json.decodeFromString<ChatResponse>(body)
                .choices.firstOrNull()?.message?.content
        }.getOrNull()?.takeIf { it.isNotEmpty() }
    }

    private fun apiException(status: HttpStatusCode, body: String): IllegalStateException {
        val apiMessage = runCatching {
            json.decodeFromString<OpenAiErrorResponse>(body).error?.message
        }.getOrNull()

        val message = apiMessage ?: body.take(300)
        log("Erro da API ($status): $message")
        return IllegalStateException("API ${status.value}: $message")
    }

    private fun log(message: String) {
        println("[$TAG] $message")
    }
}
