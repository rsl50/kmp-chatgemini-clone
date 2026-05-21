package br.com.robsonlima.chatkmp.domain.repository

import br.com.robsonlima.chatkmp.domain.model.Message
import kotlinx.coroutines.flow.Flow

interface ChatRepository {
    suspend fun sendMessage(messages: List<Message>): Flow<String>
}
