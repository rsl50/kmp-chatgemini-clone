package br.com.robsonlima.chatgpt.domain.repository

import br.com.robsonlima.chatgpt.domain.model.Message
import kotlinx.coroutines.flow.Flow

interface ChatRepository {
    suspend fun sendMessage(messages: List<Message>): Flow<String>
}
