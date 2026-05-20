package br.com.robsonlima.chatgpt

import androidx.compose.ui.window.ComposeUIViewController
import br.com.robsonlima.chatgpt.di.appModules
import br.com.robsonlima.chatgpt.ui.ChatScreen
import org.koin.core.context.startKoin
import platform.UIKit.UIViewController

fun MainViewController(): UIViewController {
    startKoin {
        modules(appModules)
    }
    return ComposeUIViewController { ChatScreen() }
}
