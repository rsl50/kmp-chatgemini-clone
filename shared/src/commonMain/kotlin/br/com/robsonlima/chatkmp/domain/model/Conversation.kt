package br.com.robsonlima.chatkmp.domain.model

data class Conversation(
    val id: String,
    val title: String,
    val messages: List<Message> = emptyList()
)
