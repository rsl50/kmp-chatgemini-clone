package br.com.robsonlima.chatgpt

import android.app.Application
import br.com.robsonlima.chatgpt.di.appModules
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

class ChatApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger(Level.DEBUG)
            androidContext(this@ChatApplication)
            properties(mapOf("OPENAI_API_KEY" to BuildConfig.OPENAI_API_KEY))
            modules(appModules)
        }
    }
}
