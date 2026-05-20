package br.com.robsonlima.chatgpt.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Message(
    val id: String,
    val content: String,
    val role: MessageRole,
    val timestamp: Long = 0L
)

enum class MessageRole {
    USER, ASSISTANT, SYSTEM
}
