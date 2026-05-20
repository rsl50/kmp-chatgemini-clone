package br.com.robsonlima.chatgpt.di

import br.com.robsonlima.chatgpt.data.remote.OpenAiApiService
import br.com.robsonlima.chatgpt.data.repository.ChatRepositoryImpl
import br.com.robsonlima.chatgpt.domain.repository.ChatRepository
import br.com.robsonlima.chatgpt.domain.usecase.SendMessageUseCase
import br.com.robsonlima.chatgpt.presentation.viewmodel.ChatViewModel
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

val networkModule = module {
    single {
        HttpClient {
            install(ContentNegotiation) {
                json(Json {
                    prettyPrint = true
                    isLenient = true
                    ignoreUnknownKeys = true
                    // OpenAI exige "model" e "stream" no body; defaults do Kotlin não podem ser omitidos.
                    encodeDefaults = true
                })
            }
            install(Logging) {
                logger = Logger.SIMPLE
                level = LogLevel.ALL
            }
        }
    }

    single { OpenAiApiService(get(), getProperty("OPENAI_API_KEY", "")) }
}

val repositoryModule = module {
    single<ChatRepository> { ChatRepositoryImpl(get()) }
}

val useCaseModule = module {
    factory { SendMessageUseCase(get()) }
}

val viewModelModule = module {
    viewModel { ChatViewModel(get()) }
}

val appModules = listOf(
    networkModule,
    repositoryModule,
    useCaseModule,
    viewModelModule
)
