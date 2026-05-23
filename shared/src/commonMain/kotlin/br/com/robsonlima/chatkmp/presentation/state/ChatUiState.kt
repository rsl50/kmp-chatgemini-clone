package br.com.robsonlima.chatkmp.presentation.state

import br.com.robsonlima.chatkmp.domain.model.Message

/**
 * Immutable UI state for the chat screen (MVI single source of truth).
 *
 * Observed by [br.com.robsonlima.chatkmp.ui.ChatScreen] via [br.com.robsonlima.chatkmp.presentation.viewmodel.ChatViewModel.uiState].
 *
 * @property messages Committed transcript (user and completed assistant turns).
 * @property currentInput Text in the composer field.
 * @property isLoading `true` while waiting for or receiving a streamed reply.
 * @property streamingContent In-progress assistant text; cleared when the stream completes.
 * @property errorMessage User-visible error, or `null` when there is no error.
 */
data class ChatUiState(
    val messages: List<Message> = emptyList(),
    val currentInput: String = "",
    val isLoading: Boolean = false,
    val streamingContent: String = "",
    val errorMessage: String? = null
)

/**
 * User and system intents handled by [br.com.robsonlima.chatkmp.presentation.viewmodel.ChatViewModel].
 */
sealed class ChatEvent {

    /** Updates [ChatUiState.currentInput] as the user types. */
    data class OnInputChanged(val text: String) : ChatEvent()

    /** Sends [ChatUiState.currentInput] and starts streaming the assistant reply. */
    data object OnSendMessage : ChatEvent()

    /** Resets the chat to an empty [ChatUiState]. */
    data object OnClearChat : ChatEvent()

    /** Surfaces an error in [ChatUiState.errorMessage] and stops loading. */
    data class OnError(val message: String) : ChatEvent()
}
