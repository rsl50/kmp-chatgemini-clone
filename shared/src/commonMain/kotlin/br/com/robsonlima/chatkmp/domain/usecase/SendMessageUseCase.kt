package br.com.robsonlima.chatkmp.domain.usecase

import br.com.robsonlima.chatkmp.domain.model.Message
import br.com.robsonlima.chatkmp.domain.repository.ChatRepository
import kotlinx.coroutines.flow.Flow

/**
 * Domain use case that delegates outbound chat to [ChatRepository].
 *
 * Keeps presentation ([br.com.robsonlima.chatkmp.presentation.viewmodel.ChatViewModel])
 * independent of Gemini/Ktor details.
 *
 * @param repository Source of streamed completions.
 */
class SendMessageUseCase(
    private val repository: ChatRepository
) {

    /**
     * Streams an assistant reply for the given conversation history.
     *
     * @param messages Messages to send, including the new user turn.
     * @return Token chunks from the assistant response.
     */
    suspend operator fun invoke(messages: List<Message>): Flow<String> {
        return repository.sendMessage(messages)
    }
}
