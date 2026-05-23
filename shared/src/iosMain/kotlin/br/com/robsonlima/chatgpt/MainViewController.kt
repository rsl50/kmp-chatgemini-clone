package br.com.robsonlima.chatkmp

import androidx.compose.ui.window.ComposeUIViewController
import br.com.robsonlima.chatkmp.di.appModules
import br.com.robsonlima.chatkmp.ui.ChatScreen
import org.koin.core.context.startKoin
import platform.UIKit.UIViewController

/**
 * iOS entry point: bootstraps Koin and returns a [UIViewController] hosting [ChatScreen].
 *
 * Called from SwiftUI/UIKit in the `iosApp` target. Koin is started once per controller creation;
 * ensure the host app does not call this repeatedly without guarding initialization if needed.
 *
 * @return A Compose-backed view controller ready to embed in the iOS hierarchy.
 */
fun MainViewController(): UIViewController {
    startKoin {
        modules(appModules)
    }
    return ComposeUIViewController { ChatScreen() }
}
