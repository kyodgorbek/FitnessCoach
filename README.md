# 🏋️ AI Fitness Coach

An open-source, production-grade AI-powered personal fitness coaching app for Android — built with
Kotlin, Jetpack Compose, Groq LLM (free tier), and Clean Architecture.

![Platform](https://img.shields.io/badge/platform-Android%208.0%2B-brightgreen)
![Kotlin](https://img.shields.io/badge/kotlin-2.0.0-blue)
![Compose](https://img.shields.io/badge/Jetpack%20Compose-2024.06-orange)
![CI](https://img.shields.io/badge/CI-GitHub%20Actions-blue)
![License](https://img.shields.io/badge/license-MIT-lightgrey)

---

## ✨ Features

| Feature | Details |
|---|---|
| 🧠 AI Chat Coach | Real-time streaming responses via Groq LLM (llama3-8b-8192) |
| 🎙️ Voice-First Interaction | **New Phase 2**: Integrated Groq Whisper-v3 for hands-free chat and logging |
| 🥗 Nutrition AI | **New Phase 2**: Voice-activated meal logging with automated macro-parsing |
| 🏋️ Workout Generator | Personalised weekly plans generated via structured prompt engineering |
| 📊 Progress Tracking | Weight log, workout count, streaks — visualised as a canvas line chart |
| 🎨 Aura Design System | **New Phase 2**: Context-aware dynamic theming (Electric Blue, Zen Green, Onyx) |
| 🏆 Gamified Milestones | **New Phase 2**: Interactive achievement system for long-term habit building |
| 🔥 Daily Recommendations | AI-powered coaching tips adapted to user history |
| 📅 Weekly Plan Builder | Full weekly schedule with exercise sets/reps/rest breakdown |
| 🌙 Dark / Light mode | Dynamic theming via Material3 dynamic colours |
| 📶 Offline-first | Room DB caches chat history, workout plans, and progress data |

---

## 🚀 Phase 2: Intelligence & Aesthetics

The latest update introduces the **Aura Intelligence Layer**, elevating the app from a tracker to a true intelligent companion.

### 🎙️ Whisper-v3 Voice Capture
- **Real-time Transcription**: Uses `groq-whisper-large-v3` for sub-400ms transcription latency.
- **Natural Language Meal Logging**: Users can describe meals informally (e.g., *"two eggs and a coffee"*), and the AI extracts precise macros.
- **Voice-Enabled Coaching**: Fully hands-free engagement with the AI Fitness Coach via the updated `AudioRecorder` engine.

### 🎨 Aura Design System
- **Contextual Luminosity**: Dynamic switching between Onyx (Dark) and Snow (Light) modes.
- **Performance Auras**: Users can select "Auras" that change the entire app's accent and vibration:
  - **Electric Blue**: Focus and high intensity.
  - **Zen Green**: Recovery and mobility.
  - **Onyx Black**: Ultimate concentration.

---

## 🧠 AI Integration — Groq

This app uses the [Groq API](https://console.groq.com) — the world's fastest LLM inference platform.

- **Model**: `llama3-8b-8192` (free tier, ~600 tokens/sec)
- **Voice Engine**: `whisper-large-v3` (Phase 2 integration)
- **Streaming**: SSE via Ktor `ByteReadChannel` with delta-chunk parsing
- **Prompt engineering**: Separate templates per use-case (coaching, workout gen, nutrition)
- **Context management**: Last 10 messages injected per request (RAG-lite)
- **Retry strategy**: Ktor `HttpTimeout` plugin (60s request / 15s connect)

---

## 🏗 Architecture

```
MVI · Multi-Module Clean Architecture
┌─────────────────────────────────────┐
│ Compose UI  (feature_chat, workout…)│
│     ↓ Intent          ↑ UiState     │
│        ViewModel (StateFlow)        │
│     ↓ invoke          ↑ Flow<T>     │
│           UseCase                   │
│     ↓ call            ↑ Flow<T>     │
│         Repository Interface        │
└─────────────────────────────────────┘
         ↓                   ↑
  GroqApiService (Ktor)   Room DB
```

### Modules

| Module | Responsibility |
|---|---|
| `:app` | Entry point, navigation, DI initialisation |
| `:core` | Theme, NetworkResult, AudioRecorder (Phase 2), shared utilities |
| `:domain` | Models, Repository interfaces, UseCases |
| `:data` | Ktor API client, Room DB, Repository impls |
| `:feature_chat` | ChatViewModel (MVI), Voice-enabled ChatScreen |
| `:feature_nutrition` | **New Phase 2**: Meal logging UI with Voice Integration |
| `:feature_workout` | WorkoutViewModel, WorkoutPlanScreen |
| `:feature_progress` | ProgressViewModel, ProgressScreen + chart |
| `:di` | Koin modules (network, database, repo, VM) |

---

## 🧪 Testing

A full testing pyramid is implemented across all modules.

### Unit Tests (JVM — runs without a device)

| Module | Test File | Coverage |
|---|---|---|
| `:domain` | `SendChatMessageUseCaseTest` | Ordering guarantee, stream chunks, error propagation |
| `:domain` | `GenerateWorkoutPlanUseCaseTest` | Parameter forwarding, defaults, error handling |
| `:domain` | `ObserveMessagesUseCaseTest` | Session filtering, ordering, reactive updates |
| `:domain` | `DomainModelTest` | Data class equality, defaults, copy() |
| `:data` | `ChatRepositoryImplTest` | Mapping, persistence, context injection |
| `:data` | `ProgressRepositoryImplTest` | Mapping, streak window calculation |
| `:data` | `MappersTest` | Round-trip fidelity for all entity ↔ domain mappers |
| `:data` | `PromptTemplatesTest` | All prompts contain required fields and JSON schema |
| `:data` | `GroqApiServiceTest` | SSE parsing, DONE sentinel, null delta, empty stream |
| `:core` | `NetworkResultTest` | Sealed class discrimination, map() transforms |
| `:feature_chat" | `ChatViewModelTest` | MVI intents, streaming state, error/session lifecycle |
| `:feature_workout` | `WorkoutViewModelTest` | Generate/save/complete/select/error intents |
| `:feature_progress` | `ProgressViewModelTest` | State updates, logWeight, streak, reactive flow |

### Instrumented Tests (requires device or emulator)

| Module | Test File | Coverage |
|---|---|---|
| `:data` | `FitnessDatabaseTest` | Room DAO integration — all three DAOs on in-memory DB |
| `:feature_chat` | `ChatScreenTest` | Compose UI — button states, input, streaming bubbles |
| `:feature_workout` | `WorkoutPlanScreenTest` | Expand/collapse cards, exercise rendering, mark-complete |

### Run tests

```bash
# All unit tests
./gradlew testDebugUnitTest

# Single module
./gradlew :domain:testDebugUnitTest

# Instrumented (needs connected device or running emulator)
./gradlew connectedDebugAndroidTest
```

### Test libraries

| Library | Purpose |
|---|---|
| `JUnit 4` | Test runner and assertions |
| `MockK` | Kotlin-idiomatic mocking |
| `Turbine` | Flow / StateFlow assertion helper |
| `kotlinx-coroutines-test` | `runTest`, `StandardTestDispatcher` |
| `Ktor MockEngine` | Mock HTTP responses without a real server |
| `Room in-memory DB` | DAO integration tests without disk I/O |
| `Compose UI Test` | `createComposeRule`, `performClick`, `assertIsDisplayed` |

---

## ⚙️ CI/CD — GitHub Actions

Four automated workflows keep the project green at every stage of development.

### Workflows

| Workflow | File | Trigger | What it does |
|---|---|---|---|
| **CI** | `ci.yml` | Push to `main` / `develop` | Lint → unit tests → debug APK → instrumented tests (API 34 emulator) |
| **PR Validation** | `pr.yml` | Every pull request | Fast gate: lint + unit tests + compile check + PR comment with test results |
| **CD Release** | `cd.yml` | Git tag `v*.*.*` | Signs release APK + AAB → GitHub Release → Play Store internal track |
| **Nightly** | `nightly.yml` | 02:00 UTC daily | Full matrix: unit tests per module + instrumented on API 26, 30 and 34 |

---

## ⚙️ CI pipeline diagram

```
Pull Request
    │
    ▼
pr.yml ──── Lint
         ├── Unit Tests  ──── PR comment with results
         └── assembleDebug

Push to main / develop
    │
    ▼
ci.yml ──── Lint
         ├── Unit Tests  ──── Coverage report artifact
         ├── assembleDebug ── APK artifact (14-day retention)
         └── connectedTest ── Emulator API 34

Git Tag v*.*.*
    │
    ▼
cd.yml ──── testReleaseUnitTest
         ├── assembleRelease (signed)
         ├── bundleRelease (AAB signed)
         ├── GitHub Release (with changelog)
         └── Play Store internal track

Nightly @ 02:00 UTC
    │
    ▼
nightly.yml ── Unit tests (matrix: all modules)
             └── Instrumented (matrix: API 26 · 30 · 34)
```

### Required GitHub Secrets

Go to: **Repository → Settings → Secrets and variables → Actions**

| Secret | Required for | Description |
|---|---|---|
| `GROQ_API_KEY` | CI + CD | Your Groq API key from [console.groq.com](https://console.groq.com) |
| `KEYSTORE_BASE64` | CD | Base64-encoded release keystore: `base64 -i release.jks` |
| `KEY_ALIAS` | CD | Keystore key alias |
| `KEY_PASSWORD` | CD | Key password |
| `STORE_PASSWORD` | CD | Keystore store password |
| `PLAY_SERVICE_ACCOUNT_JSON` | CD (optional) | Google Play service account JSON for Play Store upload |

---

## ⚙️ Setup

### 1. Get a free Groq API key

Create an account at [console.groq.com](https://console.groq.com) → API Keys → Create Key.

### 2. Add key to `local.properties`

```properties
sdk.dir=/path/to/your/Android/sdk
GROQ_API_KEY=gsk_xxxxxxxxxxxxxxxxxxxxxxxxxxxx
```

> ⚠️ Never commit `local.properties` — it is already in `.gitignore`.

### 3. Build & run

```bash
./gradlew assembleDebug
# or open in Android Studio Hedgehog+
```

**Minimum requirements**: Android 8.0 (API 26), Android Studio Hedgehog, JDK 17.

---

## 📱 Screens

| Screen | Description |
|---|---|
| **Chat** | **Updated**: Whisper-enabled voice bubbles, streaming text response. |
| **Nutrition** | **New Module**: AI-powered meal logging timeline with voice-activated macro parsing. |
| **Profile & Aura** | **New Module**: Dynamic theme/Aura selector and Achievement tracking. |
| **Workout Plans** | Generated AI plans with expandable day cards, mark-complete action. |
| **Progress** | Stats (workouts, streak, weight), canvas line chart, weight logger. |

---

## 🤝 Contributing

1. Fork the repo
2. Create a feature branch: `git checkout -b feature/my-feature`
3. Write unit tests for any new UseCase
4. Ensure `./gradlew testDebugUnitTest` passes locally before opening a PR
5. Submit a pull request — CI will run automatically

---

## 📝 CV / Portfolio Bullet Points

- Built AI-powered Android fitness app using Groq LLM with real-time SSE streaming, implementing custom Ktor `ByteReadChannel` delta-chunk parsing for sub-100ms first-token latency
- **Integrated Groq Whisper-v3 voice engine** for sub-400ms hands-free transcription across Chat and Nutrition modules, optimizing hardware `AudioRecorder` lifecycle
- Designed scalable **multi-module Clean Architecture** (`:core` · `:data` · `:domain` · 4 feature modules) enabling independent compilation and parallel team development
- Implemented offline-first data strategy with Room for chat history (RAG-lite context injection), workout caching, and reactive state via Kotlin `Flow`
- Developed production Jetpack Compose UI with **Aura Dynamic Theming**, animated typing indicators, `AnimatedVisibility` transitions, and Material3 luminosity control
- Integrated Koin with KSP for compile-time DI across 7 Gradle modules, removing runtime reflection overhead and improving build performance
- Achieved full testing pyramid: 100+ unit tests with MockK + Turbine, Room DAO integration tests, and Compose UI tests — all enforced by a 4-workflow GitHub Actions CI/CD pipeline

---

## 📄 License

MIT License — see [LICENSE](LICENSE)
