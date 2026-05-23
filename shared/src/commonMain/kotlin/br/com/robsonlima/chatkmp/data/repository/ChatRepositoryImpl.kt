package br.com.robsonlima.chatkmp.data.repository

import br.com.robsonlima.chatkmp.data.remote.GeminiApiService
import br.com.robsonlima.chatkmp.data.remote.dto.GeminiContent
import br.com.robsonlima.chatkmp.data.remote.dto.GeminiPart
import br.com.robsonlima.chatkmp.data.remote.dto.GeminiRequest
import br.com.robsonlima.chatkmp.domain.model.Message
import br.com.robsonlima.chatkmp.domain.model.MessageRole
import br.com.robsonlima.chatkmp.domain.repository.ChatRepository
import kotlinx.coroutines.flow.Flow

/**
 * [ChatRepository] implementation backed by [GeminiApiService].
 *
 * Maps domain [Message] and [MessageRole] values to Gemini `contents` and delegates streaming
 * to the remote API.
 *
 * @param apiService Low-level Gemini HTTP client.
 */
class ChatRepositoryImpl(
    private val apiService: GeminiApiService
) : ChatRepository {

    override suspend fun sendMessage(messages: List<Message>): Flow<String> {
        val geminiContents = messages.map { msg ->
            GeminiContent(
                role = when (msg.role) {
                    MessageRole.USER -> "user"
                    MessageRole.ASSISTANT -> "model"
                    MessageRole.SYSTEM -> "user" // Gemini trata system instructions de forma diferente, mas simplificando como user aqui
                },
                parts = listOf(GeminiPart(text = msg.content))
            )
        }

        val request = GeminiRequest(contents = geminiContents)
        return apiService.streamCompletion(request)
    }
}
