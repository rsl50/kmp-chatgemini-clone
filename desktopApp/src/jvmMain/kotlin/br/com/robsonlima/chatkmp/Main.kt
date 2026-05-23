package br.com.robsonlima.chatkmp

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import androidx.compose.ui.unit.dp
import br.com.robsonlima.chatkmp.di.appModules
import br.com.robsonlima.chatkmp.ui.ChatScreen
import org.koin.core.context.startKoin
import org.koin.core.logger.PrintLogger
import java.io.File

/**
 * Desktop (JVM) entry point: resolves the Gemini API key, starts Koin, and launches a Compose window.
 */
fun main() {
    val apiKey = resolveGoogleAiStudioApiKey()

    if (apiKey.isBlank()) {
        println(
            "[KmpGeminiClone] AVISO: GEMINI_API_KEY vazia. " +
                "Use local.properties na raiz, variável de ambiente ou -DGEMINI_API_KEY na run configuration."
        )
    } else {
        println("[KmpGeminiClone] GEMINI_API_KEY carregada (${apiKey.length} caracteres)")
    }

    startKoin {
        logger(PrintLogger())
        properties(mapOf("GEMINI_API_KEY" to apiKey))
        modules(appModules)
    }

    application {
        val windowState = rememberWindowState(width = 900.dp, height = 700.dp)
        Window(
            onCloseRequest = ::exitApplication,
            title = "KMP Gemini Clone",
            state = windowState
        ) {
            ChatScreen()
        }
    }
}

/**
 * Resolves `GEMINI_API_KEY` from environment variable, JVM system property, or `local.properties`.
 *
 * Search order: `GEMINI_API_KEY` env → `-DGEMINI_API_KEY` → `local.properties` in cwd or parents.
 */
private fun resolveGoogleAiStudioApiKey(): String = sequenceOf(
    System.getenv("GEMINI_API_KEY"),
    System.getProperty("GEMINI_API_KEY"),
    readLocalProperty("GEMINI_API_KEY"),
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
                println("[KmpGeminiClone] GEMINI_API_KEY lida de ${file.absolutePath}")
                return parts[1].trim()
            }
        }
    }
    return null
}
