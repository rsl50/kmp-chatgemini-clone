package br.com.robsonlima.chatkmp

import androidx.compose.ui.window.ComposeUIViewController
import br.com.robsonlima.chatkmp.di.appModules
import br.com.robsonlima.chatkmp.ui.ChatScreen
import org.koin.core.context.startKoin
import platform.UIKit.UIViewController

fun MainViewController(): UIViewController {
    startKoin {
        modules(appModules)
    }
    return ComposeUIViewController { ChatScreen() }
}
