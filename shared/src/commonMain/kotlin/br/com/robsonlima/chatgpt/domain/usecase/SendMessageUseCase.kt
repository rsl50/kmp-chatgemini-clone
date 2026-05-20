package br.com.robsonlima.chatgpt.domain.usecase

import br.com.robsonlima.chatgpt.domain.model.Message
import br.com.robsonlima.chatgpt.domain.repository.ChatRepository
import kotlinx.coroutines.flow.Flow

class SendMessageUseCase(
    private val repository: ChatRepository
) {
    suspend operator fun invoke(messages: List<Message>): Flow<String> {
        return repository.sendMessage(messages)
    }
}
