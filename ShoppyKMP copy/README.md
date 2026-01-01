# 🛒 Shoppy KMP - Voice-Powered Shopping Assistant

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android-green?style=for-the-badge&logo=android" alt="Android"/>
  <img src="https://img.shields.io/badge/Language-Kotlin-purple?style=for-the-badge&logo=kotlin" alt="Kotlin"/>
  <img src="https://img.shields.io/badge/UI-Jetpack%20Compose-blue?style=for-the-badge&logo=jetpackcompose" alt="Jetpack Compose"/>
  <img src="https://img.shields.io/badge/AI-ElevenLabs-black?style=for-the-badge" alt="ElevenLabs"/>
</p>

A voice-powered shopping assistant Android app that uses conversational AI to help users find and browse products. Built with Kotlin, Jetpack Compose, and ElevenLabs Conversational AI SDK.

---

## 📱 Demo

| Voice Conversation | Product Search | Dark/Light Mode |
|:------------------:|:--------------:|:---------------:|
| Tap the orb to start talking | Ask to find products | Toggle theme anytime |

**Original Web Demo:** [https://shoppy-v1-ivory.vercel.app](https://shoppy-v1-ivory.vercel.app)

---

## ✨ Features

| Feature | Description |
|---------|-------------|
| 🎤 **Voice Conversation** | Real-time voice chat with AI using ElevenLabs Conversational AI |
| 🔍 **Product Search** | Search products via Google Shopping (Serper.dev API) |
| 🎠 **3D Product Carousel** | Swipeable product cards with 3D rotation effects |
| 🔮 **Animated Orb** | Voice indicator that pulses based on audio levels |
| 🌊 **Pixel Canvas Background** | Audio-reactive animated background |
| ⌨️ **Typewriter Effect** | Streaming text responses with retro typing animation |
| 🌓 **Dark/Light Mode** | Theme toggle with VT323 retro font styling |
| 🔇 **Mute/Unmute** | Control microphone during conversation |

---

## 🛠️ Tech Stack

### Core Technologies

| Technology | Purpose |
|------------|---------|
| **Kotlin** | Primary programming language |
| **Jetpack Compose** | Modern declarative UI framework |
| **Kotlin Coroutines** | Asynchronous programming |
| **StateFlow** | Reactive state management |
| **ViewModel** | UI state holder with lifecycle awareness |

### APIs & SDKs

| Service | Purpose |
|---------|---------|
| **ElevenLabs Android SDK** | Conversational AI with voice input/output |
| **Serper.dev API** | Google Shopping product search |

### Libraries

| Library | Version | Purpose |
|---------|---------|---------|
| `io.elevenlabs:elevenlabs-android` | 0.7.0 | ElevenLabs Conversational AI SDK |
| `io.ktor:ktor-client-*` | 2.3.7 | HTTP client for API calls |
| `org.jetbrains.kotlinx:kotlinx-serialization-json` | 1.6.2 | JSON serialization |
| `io.coil-kt:coil-compose` | 2.5.0 | Image loading |
| `androidx.datastore:datastore-preferences` | 1.0.0 | Theme preference persistence |

---

## 🏗️ Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                        UI Layer                              │
│  ┌──────────────────────────────────────────────────────┐   │
│  │              ShoppyAssistantScreen                    │   │
│  │  ┌─────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐  │   │
│  │  │   Orb   │ │PixelCanvas│ │ Carousel │ │ Response │  │   │
│  │  └─────────┘ └──────────┘ └──────────┘ └──────────┘  │   │
│  └──────────────────────────────────────────────────────┘   │
│                            │                                 │
│                   collectAsState()                           │
│                            ▼                                 │
├─────────────────────────────────────────────────────────────┤
│                    ViewModel Layer                           │
│  ┌──────────────────────────────────────────────────────┐   │
│  │                   ShoppyViewModel                     │   │
│  │  ┌─────────────┐  ┌─────────────┐  ┌──────────────┐  │   │
│  │  │ StateFlows  │  │  ElevenLabs │  │   Actions    │  │   │
│  │  │ - products  │  │   Session   │  │ - start()    │  │   │
│  │  │ - status    │  │             │  │ - end()      │  │   │
│  │  │ - audio     │  │             │  │ - mute()     │  │   │
│  │  └─────────────┘  └─────────────┘  └──────────────┘  │   │
│  └──────────────────────────────────────────────────────┘   │
│                            │                                 │
├─────────────────────────────────────────────────────────────┤
│                      Data Layer                              │
│  ┌────────────────────┐    ┌────────────────────────────┐   │
│  │ ProductSearchService│    │    ElevenLabs SDK          │   │
│  │   (Serper API)      │    │  (Conversational AI)       │   │
│  └────────────────────┘    └────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
```

---

## 📁 Project Structure

```
app/src/main/
├── kotlin/com/shoppy/kmp/
│   ├── MainActivity.kt              # Entry point, permissions handling
│   │
│   ├── data/
│   │   ├── model/
│   │   │   └── Product.kt            # Product data class
│   │   └── api/
│   │       └── ProductSearchService.kt # Serper API integration
│   │
│   ├── ui/
│   │   ├── theme/
│   │   │   ├── Color.kt              # Color definitions
│   │   │   ├── Type.kt               # Typography (VT323 font)
│   │   │   └── Theme.kt              # Dark/Light theme
│   │   │
│   │   ├── components/
│   │   │   ├── Orb.kt                # Animated voice indicator
│   │   │   ├── PixelCanvas.kt        # Audio-reactive background
│   │   │   ├── ProductsCarousel.kt   # 3D product carousel
│   │   │   ├── ResponseText.kt       # Typewriter text effect
│   │   │   └── ControlBar.kt         # Mute/End buttons
│   │   │
│   │   └── screens/
│   │       └── ShoppyAssistantScreen.kt # Main screen assembly
│   │
│   └── viewmodel/
│       └── ShoppyViewModel.kt        # State management & ElevenLabs
│
├── res/
│   ├── font/
│   │   └── vt323_regular.ttf         # Retro monospace font
│   └── values/
│       └── strings.xml
│
└── AndroidManifest.xml               # Permissions & app config
```

---

## ⚙️ Setup Instructions

### Prerequisites

- Android Studio Hedgehog (2023.1.1) or newer
- JDK 17+
- Android SDK 26+ (Android 8.0 Oreo)
- Physical Android device (recommended for voice features)

### Step 1: Clone the Repository

```bash
git clone https://github.com/your-username/shoppy-kmp.git
cd shoppy-kmp
```

### Step 2: Configure API Keys

Add the following to your `local.properties` file:

```properties
ELEVENLABS_AGENT_ID=your_agent_id_here
SERPER_API_KEY=your_serper_api_key_here
```

Or add directly to `app/build.gradle.kts`:

```kotlin
android {
    defaultConfig {
        buildConfigField("String", "ELEVENLABS_AGENT_ID", "\"your_agent_id\"")
        buildConfigField("String", "SERPER_API_KEY", "\"your_serper_key\"")
    }
}
```

### Step 3: Build & Run

```bash
./gradlew assembleDebug
```

Or use Android Studio:
1. Open project in Android Studio
2. Sync Gradle files
3. Click **Run ▶️**
4. Select your device/emulator

---

## 🔑 API Configuration

### ElevenLabs Setup

1. Create an account at [elevenlabs.io](https://elevenlabs.io)
2. Go to **Conversational AI → Agents**
3. Create a new agent or use existing one
4. Copy the **Agent ID**
5. Configure the `searchProducts` client tool:

| Field | Value |
|-------|-------|
| **Tool Name** | `searchProducts` |
| **Type** | Client Tool |
| **Parameter** | `query` (string, required) |
| **Description** | Search for products when user wants to find, buy, or compare products |

### Serper.dev Setup

1. Sign up at [serper.dev](https://serper.dev)
2. Get your API key from the dashboard
3. The free tier includes 2,500 searches/month

### API Endpoint Details

**Serper Shopping API:**
```
POST https://google.serper.dev/shopping
Headers:
  - Content-Type: application/json
  - X-API-KEY: <your_api_key>
Body:
  { "q": "search query" }
```

---

## 🔐 Required Permissions

```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.RECORD_AUDIO" />
<uses-permission android:name="android.permission.MODIFY_AUDIO_SETTINGS" />
```

| Permission | Purpose | Type |
|------------|---------|------|
| `INTERNET` | API calls to ElevenLabs and Serper | Normal |
| `RECORD_AUDIO` | Voice input for conversation | Dangerous (Runtime) |
| `MODIFY_AUDIO_SETTINGS` | Audio playback configuration | Normal |

---

## 🎨 UI Components

### 1. Animated Orb (`Orb.kt`)

The central voice indicator that responds to user interaction and audio levels.

**States:**
| State | Visual |
|-------|--------|
| Idle | Static orb waiting for tap |
| Connecting | Subtle pulse animation |
| Listening | Pulses based on VAD score |
| Speaking | Wave/ripple animation |

**Key Code:**
```kotlin
@Composable
fun Orb(
    connectionStatus: String,
    isSpeaking: Boolean,
    audioLevel: Float,  // 0.0 to 1.0
    onClick: () -> Unit
)
```

### 2. Pixel Canvas (`PixelCanvas.kt`)

Audio-reactive background with flickering pixel grid effect.

**Features:**
- Grid of small squares that flicker randomly
- Intensity increases with audio level
- Grayscale aesthetic matching the retro theme

### 3. Products Carousel (`ProductsCarousel.kt`)

3D rotating carousel for displaying search results.

**Features:**
- HorizontalPager for swipe navigation
- 3D rotation using `graphicsLayer`
- Product cards with image, title, price, rating
- Click to open product link in browser

**3D Effect:**
```kotlin
Modifier.graphicsLayer {
    rotationY = pageOffset * -30f  // Max 30 degrees rotation
    cameraDistance = 12f * density  // Perspective depth
    alpha = 1f - (pageOffset.absoluteValue * 0.3f)  // Fade edges
}
```

### 4. Response Text (`ResponseText.kt`)

Typewriter effect for AI responses.

**Features:**
- Characters appear one at a time (30ms delay)
- Blinking cursor while streaming
- VT323 retro font styling
- Scrollable for long responses

---

## 📊 State Management

The app uses **ViewModel + StateFlow** pattern for reactive state management:

```kotlin
class ShoppyViewModel : ViewModel() {
    // Connection state: "disconnected", "connecting", "connected"
    private val _connectionStatus = MutableStateFlow("disconnected")
    val connectionStatus: StateFlow<String> = _connectionStatus
    
    // AI speaking state
    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking
    
    // Microphone muted state
    private val _isMuted = MutableStateFlow(false)
    val isMuted: StateFlow<Boolean> = _isMuted
    
    // AI response text
    private val _responseText = MutableStateFlow("")
    val responseText: StateFlow<String> = _responseText
    
    // Search results
    private val _products = MutableStateFlow<List<Product>>(emptyList())
    val products: StateFlow<List<Product>> = _products
    
    // Audio level for animations (0.0 - 1.0)
    private val _audioLevel = MutableStateFlow(0f)
    val audioLevel: StateFlow<Float> = _audioLevel
    
    // Actions
    fun startConversation(context: Context) { ... }
    fun endConversation() { ... }
    fun toggleMute() { ... }
}
```

**Usage in Compose:**
```kotlin
@Composable
fun ShoppyAssistantScreen(viewModel: ShoppyViewModel) {
    val connectionStatus by viewModel.connectionStatus.collectAsState()
    val products by viewModel.products.collectAsState()
    val audioLevel by viewModel.audioLevel.collectAsState()
    
    // UI components use these state values
}
```

---

## 🔄 How It Works

### Conversation Flow

```
1. User taps Orb
        ↓
2. App requests RECORD_AUDIO permission
        ↓
3. ElevenLabs ConversationClient.startSession()
        ↓
4. User speaks: "Find me wireless headphones"
        ↓
5. ElevenLabs transcribes and processes
        ↓
6. AI decides to call "searchProducts" tool
        ↓
7. App receives tool call with query parameter
        ↓
8. App calls Serper API: POST /shopping
        ↓
9. Products returned to ElevenLabs
        ↓
10. AI describes products via voice
        ↓
11. UI shows product carousel
```

### ElevenLabs SDK Integration

```kotlin
val config = ConversationConfig(
    agentId = BuildConfig.ELEVENLABS_AGENT_ID,
    
    onConnect = { conversationId ->
        _connectionStatus.value = "connected"
    },
    
    onModeChange = { mode ->
        _isSpeaking.value = (mode == Mode.SPEAKING)
    },
    
    onStatusChange = { status ->
        _connectionStatus.value = status.name.lowercase()
    },
    
    onAgentResponse = { response ->
        _responseText.value = response
    },
    
    onVadScore = { score ->
        _audioLevel.value = score  // 0.0 to 1.0
    },
    
    clientTools = mapOf(
        "searchProducts" to searchProductsTool
    )
)

val session = ConversationClient.startSession(config, context)
```

### Client Tool Implementation

```kotlin
"searchProducts" to object : ClientTool {
    override suspend fun execute(parameters: Map<String, Any>): ClientToolResult {
        val query = parameters["query"] as? String ?: ""
        Log.d("SHOPPY", "Searching for: $query")
        
        // Call Serper API
        val products = productSearchService.searchProducts(query)
        
        // Update UI state
        _products.value = products
        
        // Return results to AI for voice response
        val resultText = products.take(5).joinToString(", ") { 
            "${it.title} - ${it.price}" 
        }
        return ClientToolResult(resultText.ifEmpty { "No products found" })
    }
}
```

---

## 🧪 Testing

### Manual Testing Checklist

- [ ] Tap orb to start conversation
- [ ] Grant microphone permission
- [ ] Speak and verify AI responds with voice
- [ ] Say "Find me wireless headphones"
- [ ] Verify product carousel appears
- [ ] Swipe through product cards
- [ ] Tap product card to open link in browser
- [ ] Toggle mute button
- [ ] End conversation
- [ ] Switch dark/light mode
- [ ] Verify theme persists after app restart
- [ ] Test permission denial scenario

### Test on Physical Device

Voice features work best on real Android devices:

```bash
# Enable USB debugging on phone
# Settings → Developer Options → USB Debugging → ON

# Connect via USB and verify
adb devices

# Install and run
./gradlew installDebug
```

---

## 📦 Build APK

### Debug Build

```bash
./gradlew assembleDebug

# Output location:
# app/build/outputs/apk/debug/app-debug.apk
```

### Release Build

```bash
# Requires signing configuration in build.gradle.kts
./gradlew assembleRelease

# Output location:
# app/build/outputs/apk/release/app-release.apk
```

### Locate APK in Android Studio

1. Build → Build Bundle(s) / APK(s) → Build APK(s)
2. Click "locate" in the notification popup

---

## 🐛 Troubleshooting

| Issue | Solution |
|-------|----------|
| Voice not working on emulator | Use a physical Android device - emulator microphones are unreliable |
| Products not showing | Verify `searchProducts` tool is configured in ElevenLabs dashboard |
| "Permission denied" error | Go to Settings → Apps → Shoppy → Permissions → Enable Microphone |
| Build fails with dependency errors | Run `./gradlew clean` then `./gradlew build` |
| API key not found | Check BuildConfig fields in `app/build.gradle.kts` |
| App crashes on start | Check Logcat for errors - common issue is missing permissions in manifest |
| No audio playback | Ensure device volume is up and not in silent mode |
| Orb not responding | Check if ElevenLabs session connected successfully in logs |

### Debug Logging

Filter Logcat by tag `SHOPPY_DEBUG` to see:
- When conversation starts/connects
- When tools are called
- API responses
- State changes

---

## 📚 Resources

### Documentation
- [ElevenLabs Kotlin SDK](https://elevenlabs.io/docs/agents-platform/libraries/kotlin)
- [Serper.dev API Docs](https://serper.dev/docs)
- [Jetpack Compose](https://developer.android.com/jetpack/compose)
- [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-guide.html)
- [ViewModel Guide](https://developer.android.com/topic/libraries/architecture/viewmodel)
- [StateFlow Guide](https://developer.android.com/kotlin/flow/stateflow-and-sharedflow)

### GitHub Repositories
- [ElevenLabs Android SDK](https://github.com/elevenlabs/elevenlabs-android)
- [Ktor Client](https://github.com/ktorio/ktor)
- [Coil Image Loading](https://github.com/coil-kt/coil)

---

## 🙏 Credits

| Resource | Credit |
|----------|--------|
| Original Web App | Shoppy v1 (Next.js) |
| Voice AI Platform | [ElevenLabs](https://elevenlabs.io) |
| Product Search API | [Serper.dev](https://serper.dev) |
| Retro Font | [VT323](https://fonts.google.com/specimen/VT323) by Peter Hull |
| Icons | Material Design Icons |

---

## 📄 License

This project is for educational purposes as part of the Agent.AI Bootcamp.

---

## 👩‍💻 Author

**Hitakshi**  
B.Tech CSE (Data Science) - 5th Semester  
SRM Institute of Science and Technology, Delhi NCR Campus

**Project:** Shoppy KMP - Kotlin Multiplatform Port  
**Mentored by:** Akash (The Xenonite)  
**Bootcamp:** Agent.AI

---

## 📈 Project Stats

| Metric | Value |
|--------|-------|
| **Total Tasks** | 20 |
| **Completed** | ✅ 18 |
| **Lines of Kotlin** | ~2000+ |
| **UI Components** | 8 |
| **APIs Integrated** | 2 |
| **Development Time** | Dec 10-15, 2025 |

---

<p align="center">
  Made with ❤️ using Kotlin & Jetpack Compose
</p>

<p align="center">
  <a href="https://shoppy-v1-ivory.vercel.app">View Original Demo</a> •
  <a href="https://elevenlabs.io">ElevenLabs</a> •
  <a href="https://serper.dev">Serper.dev</a>
</p>
