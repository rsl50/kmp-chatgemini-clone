package br.com.robsonlima.chatgpt

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import androidx.compose.ui.unit.dp
import br.com.robsonlima.chatgpt.di.appModules
import br.com.robsonlima.chatgpt.ui.ChatScreen
import org.koin.core.context.startKoin
import org.koin.core.logger.PrintLogger
import java.io.File

fun main() {
    val apiKey = resolveOpenAiApiKey()

    if (apiKey.isBlank()) {
        println(
            "[KmpChatGptClone] AVISO: OPENAI_API_KEY vazia. " +
                "Use local.properties na raiz, variável de ambiente ou -DOPENAI_API_KEY na run configuration."
        )
    } else {
        println("[KmpChatGptClone] OPENAI_API_KEY carregada (${apiKey.length} caracteres)")
    }

    startKoin {
        logger(PrintLogger())
        properties(mapOf("OPENAI_API_KEY" to apiKey))
        modules(appModules)
    }

    application {
        val windowState = rememberWindowState(width = 900.dp, height = 700.dp)
        Window(
            onCloseRequest = ::exitApplication,
            title = "KMP ChatGPT Clone",
            state = windowState
        ) {
            ChatScreen()
        }
    }
}

private fun resolveOpenAiApiKey(): String = sequenceOf(
    System.getenv("OPENAI_API_KEY"),
    System.getProperty("OPENAI_API_KEY"),
    readLocalProperty("OPENAI_API_KEY"),
).firstOrNull { !it.isNullOrBlank() }.orEmpty()

private fun readLocalProperty(key: String): String? {
    val candidates = listOf(
        File("local.properties"),
        File("../local.properties"),
        File("../../local.properties"),
    )
    for (file in candidates) {
        if (!file.isFile) continue
        file.readLines().forEach { line ->
            val trimmed = line.trim()
            if (trimmed.isEmpty() || trimmed.startsWith("#") || !trimmed.contains("=")) return@forEach
            val parts = trimmed.split("=", limit = 2)
            if (parts[0].trim() == key) {
                println("[KmpChatGptClone] OPENAI_API_KEY lida de ${file.absolutePath}")
                return parts[1].trim()
            }
        }
    }
    return null
}
