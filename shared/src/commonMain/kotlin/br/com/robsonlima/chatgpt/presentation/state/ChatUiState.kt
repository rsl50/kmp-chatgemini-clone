package br.com.robsonlima.chatgpt.presentation.state

import br.com.robsonlima.chatgpt.domain.model.Message

data class ChatUiState(
    val messages: List<Message> = emptyList(),
    val currentInput: String = "",
    val isLoading: Boolean = false,
    val streamingContent: String = "",
    val errorMessage: String? = null
)

sealed class ChatEvent {
    data class OnInputChanged(val text: String) : ChatEvent()
    object OnSendMessage : ChatEvent()
    object OnClearChat : ChatEvent()
    data class OnError(val message: String) : ChatEvent()
}
