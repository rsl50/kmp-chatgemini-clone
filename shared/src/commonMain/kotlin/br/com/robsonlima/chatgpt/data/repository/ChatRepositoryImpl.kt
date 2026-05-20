package br.com.robsonlima.chatgpt.data.repository

import br.com.robsonlima.chatgpt.data.remote.OpenAiApiService
import br.com.robsonlima.chatgpt.data.remote.dto.ChatRequest
import br.com.robsonlima.chatgpt.data.remote.dto.MessageDto
import br.com.robsonlima.chatgpt.domain.model.Message
import br.com.robsonlima.chatgpt.domain.model.MessageRole
import br.com.robsonlima.chatgpt.domain.repository.ChatRepository
import kotlinx.coroutines.flow.Flow

class ChatRepositoryImpl(
    private val apiService: OpenAiApiService
) : ChatRepository {

    override suspend fun sendMessage(messages: List<Message>): Flow<String> {
        val dtoMessages = messages.map { msg ->
            MessageDto(
                role = when (msg.role) {
                    MessageRole.USER -> "user"
                    MessageRole.ASSISTANT -> "assistant"
                    MessageRole.SYSTEM -> "system"
                },
                content = msg.content
            )
        }

        val request = ChatRequest(messages = dtoMessages)
        return apiService.streamCompletion(request)
    }
}
