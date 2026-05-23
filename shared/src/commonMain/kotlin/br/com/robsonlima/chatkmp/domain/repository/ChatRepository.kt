package br.com.robsonlima.chatkmp.domain.repository

import br.com.robsonlima.chatkmp.domain.model.Message
import kotlinx.coroutines.flow.Flow

/**
 * Abstraction for sending chat messages and receiving streamed assistant replies.
 *
 * Implementations live in the data layer and must not leak transport details (HTTP, SSE, etc.)
 * into the domain layer.
 */
interface ChatRepository {

    /**
     * Sends the full conversation context and streams the assistant response in chunks.
     *
     * The returned [Flow] emits partial text tokens as they arrive from the remote model.
     * Collectors should concatenate chunks to build the final assistant [Message].
     *
     * @param messages Complete history to send, including the latest user message.
     * @return A cold [Flow] of text fragments; collection triggers the network request.
     * @throws Exception Implementations may propagate network, serialization, or API errors.
     */
    suspend fun sendMessage(messages: List<Message>): Flow<String>
}
