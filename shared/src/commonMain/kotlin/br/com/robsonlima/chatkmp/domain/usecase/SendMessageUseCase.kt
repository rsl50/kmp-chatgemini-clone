package br.com.robsonlima.chatkmp.domain.usecase

import br.com.robsonlima.chatkmp.domain.model.Message
import br.com.robsonlima.chatkmp.domain.repository.ChatRepository
import kotlinx.coroutines.flow.Flow

class SendMessageUseCase(
    private val repository: ChatRepository
) {
    suspend operator fun invoke(messages: List<Message>): Flow<String> {
        return repository.sendMessage(messages)
    }
}
