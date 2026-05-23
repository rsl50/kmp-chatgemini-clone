package br.com.robsonlima.chatkmp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.robsonlima.chatkmp.domain.model.Message
import br.com.robsonlima.chatkmp.domain.model.MessageRole
import br.com.robsonlima.chatkmp.domain.usecase.SendMessageUseCase
import br.com.robsonlima.chatkmp.presentation.state.ChatEvent
import br.com.robsonlima.chatkmp.presentation.state.ChatUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/**
 * MVI [ViewModel] for the shared chat feature.
 *
 * Reduces [ChatEvent] into [ChatUiState], streams Gemini tokens into [ChatUiState.streamingContent],
 * and appends a final assistant [Message] when the flow completes.
 *
 * @param sendMessageUseCase Domain entry point for outbound messages.
 */
@OptIn(ExperimentalUuidApi::class)
class ChatViewModel(
    private val sendMessageUseCase: SendMessageUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())

    /** Observable chat UI state for Compose collectors. */
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    /**
     * Dispatches a [ChatEvent] to the appropriate handler.
     *
     * @param event Intent from the UI layer.
     */
    fun onEvent(event: ChatEvent) {
        when (event) {
            is ChatEvent.OnInputChanged -> onInputChanged(event.text)
            is ChatEvent.OnSendMessage -> onSendMessage()
            is ChatEvent.OnClearChat -> onClearChat()
            is ChatEvent.OnError -> onError(event.message)
        }
    }

    private fun onInputChanged(text: String) {
        _uiState.update { it.copy(currentInput = text, errorMessage = null) }
    }

    private fun onSendMessage() {
        val input = _uiState.value.currentInput.trim()
        if (input.isBlank() || _uiState.value.isLoading) return

        val userMessage = Message(
            id = Uuid.random().toString(),
            content = input,
            role = MessageRole.USER,
            timestamp = System.currentTimeMillis()
        )

        val updatedMessages = _uiState.value.messages + userMessage

        _uiState.update {
            it.copy(
                messages = updatedMessages,
                currentInput = "",
                isLoading = true,
                streamingContent = "",
                errorMessage = null
            )
        }

        viewModelScope.launch {
            var accumulatedContent = ""

            sendMessageUseCase(updatedMessages)
                .catch { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            streamingContent = "",
                            errorMessage = "Erro: ${e.message ?: "Falha ao conectar com a API"}"
                        )
                    }
                }
                .onCompletion {
                    if (accumulatedContent.isNotEmpty()) {
                        val assistantMessage = Message(
                            id = Uuid.random().toString(),
                            content = accumulatedContent,
                            role = MessageRole.ASSISTANT,
                            timestamp = System.currentTimeMillis()
                        )
                        _uiState.update {
                            it.copy(
                                messages = it.messages + assistantMessage,
                                isLoading = false,
                                streamingContent = ""
                            )
                        }
                    } else {
                        _uiState.update { state ->
                            state.copy(
                                isLoading = false,
                                streamingContent = "",
                                errorMessage = state.errorMessage
                                    ?: "Nenhuma resposta recebida. Verifique GEMINI_API_KEY no Google AI Studio e o painel Run do IDE."
                            )
                        }
                    }
                }
                .collect { chunk ->
                    accumulatedContent += chunk
                    _uiState.update { it.copy(streamingContent = accumulatedContent) }
                }
        }
    }

    private fun onClearChat() {
        _uiState.update { ChatUiState() }
    }

    private fun onError(message: String) {
        _uiState.update { it.copy(errorMessage = message, isLoading = false) }
    }
}
