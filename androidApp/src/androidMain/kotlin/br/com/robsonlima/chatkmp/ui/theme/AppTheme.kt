package br.com.robsonlima.chatkmp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF19C37D),
    background = Color(0xFF343541),
    surface = Color(0xFF202123),
    onPrimary = Color.White,
    onBackground = Color(0xFFECECF1),
    onSurface = Color(0xFFECECF1)
)

/**
 * Android Material 3 theme wrapper aligned with the Gemini-inspired dark palette.
 *
 * [ChatScreen] applies its own colors; this theme mainly sets defaults for Material components
 * used outside the shared module on Android.
 *
 * @param darkTheme Currently unused; always applies [DarkColorScheme].
 * @param content Root composable content.
 */
@Composable
fun AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        content = content
    )
}
