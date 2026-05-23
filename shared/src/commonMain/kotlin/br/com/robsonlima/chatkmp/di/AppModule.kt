package br.com.robsonlima.chatkmp.di

import br.com.robsonlima.chatkmp.data.remote.GeminiApiService
import br.com.robsonlima.chatkmp.data.repository.ChatRepositoryImpl
import br.com.robsonlima.chatkmp.domain.repository.ChatRepository
import br.com.robsonlima.chatkmp.domain.usecase.SendMessageUseCase
import br.com.robsonlima.chatkmp.presentation.viewmodel.ChatViewModel
import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.plugins.logging.SIMPLE
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/**
 * Koin module providing [HttpClient], JSON negotiation, logging, and [GeminiApiService].
 *
 * Expects a Koin property `GEMINI_API_KEY` to be set by each platform entry point
 * ([br.com.robsonlima.chatkmp.ChatApplication], desktop [main], iOS [MainViewController]).
 */
val networkModule = module {
    single {
        HttpClient {
            install(ContentNegotiation) {
                json(Json {
                    prettyPrint = true
                    isLenient = true
                    ignoreUnknownKeys = true
                    encodeDefaults = true
                })
            }
            install(Logging) {
                logger = Logger.SIMPLE
                level = LogLevel.ALL
            }
        }
    }

    single { GeminiApiService(get(), getProperty("GEMINI_API_KEY", "")) }
}

/** Binds [ChatRepository] to [ChatRepositoryImpl]. */
val repositoryModule = module {
    single<ChatRepository> { ChatRepositoryImpl(get()) }
}

/** Provides [SendMessageUseCase] as a factory (new instance per injection site if needed). */
val useCaseModule = module {
    factory { SendMessageUseCase(get()) }
}

/** Registers [ChatViewModel] for Compose `koinViewModel()`. */
val viewModelModule = module {
    viewModel { ChatViewModel(get()) }
}

/**
 * All shared Koin modules; pass to `startKoin { modules(appModules) }` on each platform.
 */
val appModules = listOf(
    networkModule,
    repositoryModule,
    useCaseModule,
    viewModelModule
)
