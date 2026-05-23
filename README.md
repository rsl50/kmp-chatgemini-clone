<div align="center">

# 🤖 KMP Gemini Clone

**Um clone de chat com Gemini construído com Kotlin Multiplatform + Compose Multiplatform**

[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Compose Multiplatform](https://img.shields.io/badge/Compose%20Multiplatform-1.7.0-4285F4?logo=jetpackcompose&logoColor=white)](https://www.jetbrains.com/lp/compose-multiplatform/)
[![Ktor](https://img.shields.io/badge/Ktor-3.0.1-087CFA?logo=ktor&logoColor=white)](https://ktor.io)
[![Koin](https://img.shields.io/badge/Koin-4.0.0-F5A623)](https://insert-koin.io)
[![License](https://img.shields.io/badge/License-MIT-green)](LICENSE)

> Inspirado em [felipeAguiarCode/node-react-chatgpt-clone](https://github.com/felipeAguiarCode/node-react-chatgpt-clone), reescrito do zero em Kotlin Multiplatform com **Claude Code and Cursor** — **um único codebase, múltiplas plataformas**.

<p align="center">  
   <img src="https://github.com/rsl50/kmp-chatgemini-clone/blob/master/assets/preview.png" width="80%"/>
</p>
</div>

---

## 📱 Plataformas Suportadas

| Plataforma | Status | Notas |
|-----------|--------|-------|
| Android | ✅ Produção | API 24+ |
| iOS | ✅ Produção | iOS 16+ |
| Desktop (JVM) | ✅ Produção | Windows / macOS / Linux |

---

## 🏗️ Arquitetura

Este projeto adota **Clean Architecture** com separação em camadas bem definidas, combinada com o padrão de UI **MVI (Model-View-Intent)**.

```
┌─────────────────────────────────────────────────────┐
│                     Presentation                     │
│   ChatScreen (Compose)  ←→  ChatViewModel (MVI)     │
│        ChatUiState            ChatEvent              │
├─────────────────────────────────────────────────────┤
│                       Domain                         │
│   SendMessageUseCase  ←  ChatRepository (interface)  │
│   Message / Conversation / MessageRole               │
├─────────────────────────────────────────────────────┤
│                        Data                          │
│   ChatRepositoryImpl  →  GeminiApiService            │
│   GeminiRequest / GeminiResponse DTOs  (Ktor + SSE)  │
└─────────────────────────────────────────────────────┘
```

### Diagrama de Módulos

```
root
├── shared/                  ← Kotlin Multiplatform Library
│   └── commonMain/          ← 100% do código de negócio e UI
│       ├── data/
│       │   ├── remote/dto/  ← GeminiRequest, GeminiResponse
│       │   └── repository/  ← ChatRepositoryImpl
│       ├── domain/
│       │   ├── model/       ← Message, Conversation, MessageRole
│       │   ├── repository/  ← ChatRepository (interface)
│       │   └── usecase/     ← SendMessageUseCase
│       ├── presentation/
│       │   ├── state/       ← ChatUiState, ChatEvent
│       │   └── viewmodel/   ← ChatViewModel
│       ├── di/              ← Koin modules
│       └── ui/              ← ChatScreen.kt (Compose Multiplatform)
│   ├── androidMain/         ← HttpClient OkHttp, plataforma Android
│   ├── iosMain/             ← MainViewController, HttpClient Darwin
│   └── desktopMain/         ← HttpClient Java
│
├── androidApp/              ← Android Application
│   ├── MainActivity.kt
│   ├── ChatApplication.kt   ← Koin init
│   └── ui/theme/AppTheme.kt
│
└── desktopApp/              ← Compose Desktop Entry Point
    └── Main.kt
```

---

## 🔄 Fluxo de Dados (MVI)

```
User Input
    │
    ▼
ChatEvent.OnSendMessage
    │
    ▼
ChatViewModel
    │─── SendMessageUseCase ──► ChatRepository ──► Google AI Studio / Gemini API (SSE Stream)
    │                                                       │
    │◄──────────────────── Flow<String> (chunks) ──────────┘
    │
    ▼
ChatUiState (streamingContent atualizado em tempo real)
    │
    ▼
ChatScreen recomposição reativa
```

O ViewModel consome o **Flow de streaming** do Gemini SSE, acumulando tokens em `streamingContent` para exibição em tempo real — replicando a experiência de chat com resposta progressiva.

---

## 🛠️ Stack Tecnológica

| Categoria | Tecnologia | Função |
|----------|-----------|--------|
| Linguagem | Kotlin 2.0.21 | Toda a lógica |
| UI | Compose Multiplatform 1.7.0 | Interface declarativa multiplataforma |
| Rede | Ktor Client 3.0.1 | HTTP + SSE streaming |
| Serialização | kotlinx.serialization 1.7.3 | JSON parsing |
| DI | Koin 4.0.0 | Injeção de dependências |
| Async | Kotlin Coroutines + Flow | Concorrência e streaming |
| ViewModel | lifecycle-viewmodel-compose | Gerenciamento de estado |
| IA | Google AI Studio (Gemini) | Modelo `gemini-2.5-flash` |

---

## 🚀 Como Executar

### Pré-requisitos

- **JDK 17+**
- **Android Studio Koala** ou superior (com plugin KMP instalado)
- **Xcode 15+** (somente para iOS)
- **Chave de API do Google AI Studio** — [obtenha aqui](https://aistudio.google.com/apikey)

### 1. Clone o repositório

```bash
git clone https://github.com/seu-usuario/kmp-gemini-clone.git
cd kmp-gemini-clone
```

### 2. Configure a API Key

Crie o arquivo `local.properties` na raiz (nunca commite este arquivo):

```properties
sdk.dir=/caminho/para/seu/android/sdk
GEMINI_API_KEY=sua-chave-google-ai-studio-aqui
```

### 3. Android

```bash
./gradlew :androidApp:installDebug
```

Ou abra o projeto no Android Studio e execute a configuração `androidApp`.

### 4. Desktop

```bash
./gradlew :desktopApp:run
```

Para gerar instalador nativo:

```bash
./gradlew :desktopApp:packageDistributionForCurrentOS
```

### 5. iOS

Abra `iosApp/iosApp.xcodeproj` no Xcode e execute no simulador ou device.

> ⚠️ Necessário rodar `./gradlew :shared:assembleXCFramework` antes de abrir no Xcode.

---

## 📁 Comparação com o Projeto Original

| Aspecto | Original (Node + React) | Esta versão (KMP) |
|--------|------------------------|-------------------|
| Backend | Node.js + Express | Ktor Client (direto do app) |
| Frontend | React (web) | Compose Multiplatform |
| Linguagem | JavaScript | Kotlin |
| Plataformas | Web browser | Android + iOS + Desktop |
| Arquitetura | MVC simples | Clean Architecture + MVI |
| Estado | useState React | StateFlow + ViewModel |
| DI | Nenhum | Koin |
| Streaming | Axios chunks | Ktor SSE + Kotlin Flow |
| Reatividade | React re-render | Compose recomposição |
| Provedor de IA | OpenAI | Google AI Studio (Gemini) |

---

## 🧩 Decisões Arquiteturais

### Por que Clean Architecture?
Separa claramente as responsabilidades: a camada de domínio não conhece Ktor, Koin ou Compose — apenas interfaces puras. Isso torna o código testável e facilmente substituível.

### Por que MVI em vez de MVVM clássico?
Com Compose Multiplatform, o MVI se encaixa naturalmente: **uma única fonte de verdade** (`ChatUiState`), **eventos imutáveis** (`ChatEvent`) e **estado derivado** via `StateFlow`. Isso elimina bugs de estado inconsistente em múltiplas plataformas.

### Por que Ktor em vez de OkHttp direto?
Ktor é o único cliente HTTP com suporte nativo a todas as plataformas KMP (Android, iOS, Desktop, Web). O engine é trocado por plataforma enquanto a API permanece idêntica.

### Por que Koin em vez de Hilt?
Hilt é Android-only. Koin funciona em todas as plataformas KMP com a mesma API, mantendo os módulos de DI no `commonMain`.

### Por que Google AI Studio (Gemini)?
A API Gemini oferece streaming via SSE, boa relação custo/desempenho com modelos como `gemini-2.5-flash` e chaves gratuitas para desenvolvimento via [Google AI Studio](https://aistudio.google.com/).

---

## 🤝 Contribuindo

1. Fork o projeto
2. Crie sua branch: `git checkout -b feature/minha-feature`
3. Commit: `git commit -m 'feat: adiciona X'`
4. Push: `git push origin feature/minha-feature`
5. Abra um Pull Request

---

## 📄 Licença

Distribuído sob a licença MIT. Veja `LICENSE` para mais informações.

---

<div align="center">
  Feito com ❤️ por <strong>Robson Lima</strong> • Senior Android Developer & Tech Lead
</div>
