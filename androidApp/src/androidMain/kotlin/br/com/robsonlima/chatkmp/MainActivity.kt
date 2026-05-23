package br.com.robsonlima.chatkmp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import br.com.robsonlima.chatkmp.ui.ChatScreen
import br.com.robsonlima.chatkmp.ui.theme.AppTheme

/**
 * Android host activity for the shared [ChatScreen].
 *
 * Koin is initialized in [ChatApplication] before this activity is created.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppTheme {
                ChatScreen()
            }
        }
    }
}
