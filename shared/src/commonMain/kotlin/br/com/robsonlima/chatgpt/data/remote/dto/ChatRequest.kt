package br.com.robsonlima.chatgpt.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ChatRequest(
    val model: String = "gpt-3.5-turbo",
    val messages: List<MessageDto>,
    val stream: Boolean = true,
    @SerialName("max_tokens")
    val maxTokens: Int = 1024,
    val temperature: Double = 0.7
)

@Serializable
data class MessageDto(
    val role: String,
    val content: String
)
