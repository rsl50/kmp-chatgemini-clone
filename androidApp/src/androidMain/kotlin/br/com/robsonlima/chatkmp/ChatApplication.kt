package br.com.robsonlima.chatkmp

import android.app.Application
import br.com.robsonlima.chatkmp.di.appModules
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

/**
 * Application class that starts Koin with Android-specific configuration.
 *
 * Injects `GEMINI_API_KEY` from [BuildConfig] (sourced from `local.properties` at build time)
 * into Koin properties for [br.com.robsonlima.chatkmp.data.remote.GeminiApiService].
 */
class ChatApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger(Level.DEBUG)
            androidContext(this@ChatApplication)
            properties(mapOf("GEMINI_API_KEY" to BuildConfig.GEMINI_API_KEY))
            modules(appModules)
        }
    }
}
