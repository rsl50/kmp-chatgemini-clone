package br.com.robsonlima.chatkmp.domain.model

/**
 * A chat session grouping an ordered list of [Message] instances.
 *
 * Reserved for future features such as conversation history, titles, and multi-thread UI.
 * The current app uses a flat message list in [br.com.robsonlima.chatkmp.presentation.state.ChatUiState].
 *
 * @property id Unique identifier for this conversation.
 * @property title Human-readable label (e.g. first user prompt or generated summary).
 * @property messages Ordered transcript from oldest to newest.
 */
data class Conversation(
    val id: String,
    val title: String,
    val messages: List<Message> = emptyList()
)
