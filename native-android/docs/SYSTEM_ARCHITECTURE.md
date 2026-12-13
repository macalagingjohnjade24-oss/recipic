# Recipic Native Android — System Architecture

This document describes the **actual implemented architecture** of the Recipic native Android application (`D:\ReciPic\resipic\native-android`) and its Express AI backend (`D:\ReciPic\resipic\backend`).

---

## 1. High-Level Architecture Diagram

```mermaid
flowchart TD
    subgraph Android["Native Android Application (Kotlin + Jetpack Compose)"]
        UI["Compose Presentation Layer<br/>5-Tab Floating Nav · Onboarding · Home · Scan · Recipe · Cooking · Chat · Videos · Player · Profile"]
        VM["ViewModels + StateFlow<br/>ScanViewModel · RecipeViewModel · ChatViewModel · VideoViewModel"]
        DI["AppContainer (Manual DI)<br/>RecipicApplication (Bounded Coil 3 ImageLoader)"]

        subgraph Repos["Repository & Domain Layer"]
            UPR["UserPreferencesRepository"]
            SR["ScanRepository + ImagePreprocessor"]
            RR["RecipeRepository + RecipeMath + AllergySafetyValidator + CookingTimerEngine"]
            CR["ChatRepository + ChatParser"]
            VR["VideoRepository + YouTubeEmbedHelper"]
            OIR["OnlineImageRepository + OnlineImageValidator"]
        end

        subgraph NativeMedia["Device Hardware & WebView"]
            CX["CameraX (Preview + ImageCapture)"]
            PP["Android Photo Picker (PickVisualMedia)"]
            WV["Android WebView (Official YouTube IFrame Player API + RecipicYouTubeBridge)"]
        end

        subgraph Storage["Local Persistence"]
            ROOM["Room SQLite Database v4 (recipic.db)<br/>MIGRATION_1_2 → MIGRATION_2_3 → MIGRATION_3_4"]
            FILES["App-Private Storage<br/>filesDir/recipic_scans/ · cacheDir/coil_image_cache/"]
        end

        NET["Retrofit 2 + OkHttp + Kotlinx Serialization<br/>ApiClientFactory (HTTPS-only Release / LAN Debug)"]
    end

    subgraph Backend["Express + TypeScript Backend (backend/)"]
        API["Express Router (/api/*)<br/>Zod Input Validation · Rate Limiter · Safe Error Handler"]
        GS["geminiService.ts<br/>Food Recognition · Recipe Generation · Multi-Turn Chat"]
        YS["youtubeService.ts<br/>YouTube Data API v3 Search & Metadata"]
        IS["imageSearchService.ts<br/>Pixabay API + Wikimedia Commons Fallback + Local Cache"]
    end

    subgraph External["External APIs (Server-Side Secrets Only)"]
        GEM["Google Gemini API<br/>(GEMINI_MODEL / GEMINI_CHAT_MODEL)"]
        YT["YouTube Data API v3"]
        WIKI["Pixabay API / Wikimedia Commons API"]
    end

    UI --> VM
    UI --> CX
    UI --> PP
    UI --> WV
    VM --> DI
    DI --> Repos
    UPR --> ROOM
    SR --> ROOM
    SR --> FILES
    SR --> NET
    RR --> ROOM
    RR --> NET
    CR --> ROOM
    CR --> OIR
    CR --> VR
    CR --> NET
    VR --> NET
    OIR --> ROOM
    OIR --> NET
    NET -->|"JSON over HTTP (Debug LAN) / HTTPS (Release)"| API
    API --> GS --> GEM
    API --> YS --> YT
    API --> IS --> WIKI
```

---

## 2. Android Presentation Layer (`ui/`)
- **Single-Activity Jetpack Compose Architecture:** `MainActivity.kt` hosts `RecipicTheme` and `RecipicNavHost.kt` (Navigation Compose).
- **Theme & Design System (`ui/theme/`, `ui/components/`):**
  - Faithfully implements the Figma `RECIPIC-APP` (`393 × 852`) design system: brand orange `#F24E0F`, Light/Dark/System palettes, Inter font family (`inter_regular`, `inter_medium`, `inter_semibold`, `inter_bold`), reusable buttons, cards, chrome, inputs, dialogs, and custom vector icons.
  - Persistent 5-tab floating navigation bar (`Home`, `Scan`, `AI Chat`, `My Recipes`, `Profile`), automatically hidden when the IME software keyboard is open so the chat composer sits flush above the keyboard.
- **Localization (`i18n/RecipicStrings.kt`):**
  - `@Immutable interface RecipicStrings` with full **English (`en`)**, **Tagalog (`tl`)**, and **Cebuano (`ceb`)** implementations switched reactively via `UserPreferencesRepository`.
- **Implemented Screen Groups:**
  - `ui/screens/onboarding/`: `SplashScreen`, `OnboardingIntroScreen` (3 intro steps + Figma Skip Introduction), `OnboardingSetupScreen` (Personal Setup, Dietary Preferences, Allergies & Restrictions, Setup Complete).
  - `ui/screens/home/`: `HomeScreen` (greeting, recipe search, category filters, featured/popular recipes, recently scanned).
  - `ui/screens/scan/`: `ScanLandingScreen`, `CameraScanScreen`, `GallerySelectionScreen`, `PhotoPreviewScreen`, `AnalyzingFoodScreen`, `FoodResultScreen`, `ManualCorrectionScreen`, `ScanErrorScreen` (non-food, unclear, network/API error, troubleshooting).
  - `ui/screens/recipe/`: `RecipeGenerateScreen`, `RecipeDetailScreen`, `AdjustServingsScreen`, `SubstitutionsScreen`, `CostBreakdownScreen`, `RecipeSavedScreen`.
  - `ui/screens/cooking/`: `CookingModeScreen`, `CookingTimerScreen`, `CookingCompleteScreen`.
  - `ui/screens/chat/`: `ChatScreen` (multi-turn assistant, recipe-context banner, recipe & video recommendation cards, conversation manager dialog, offline/error retry).
  - `ui/screens/video/`: `CookingVideosScreen`, `VideoResultCard`, `VideoPlayerScreen`.
  - `ui/screens/tabs/`: `MyRecipesScreen` (Saved Recipes + Scan History tabs), `PlaceholderTabScreens.kt` (`ProfileTabScreen`).

---

## 3. State Management & Manual Dependency Injection
- **`AppContainer` (`di/AppContainer.kt`):** Instantiated once in `RecipicApplication.onCreate()`. Wires `Json`, `OkHttpClient`, `RecipicApiService`, `RecipicDatabase`, `ImagePreprocessor`, and all 6 repositories. On startup, launches an IO coroutine to ensure default profile/preferences exist, clean up stale temp camera captures, and prune expired 24-hour online image cache entries.
- **ViewModels (`StateFlow`):**
  - `ScanViewModel`: manages selected photo URI, camera/picker handoff, recognition pipeline stages, manual dish correction, and `ConfirmedScanHandoff`.
  - `RecipeViewModel`: manages recipe generation draft (from scan OR AI chat recommendation), active recipe details, serving scaling, substitutions, cost calculation, saved recipes, and wall-clock cooking timer state.
  - `ChatViewModel`: manages active conversation ID, message stream, recipe context attachment, draft input, multi-turn submission, and duplicate-free failed-turn retry.
  - `VideoViewModel`: manages dish/query YouTube searches, result list, loading/empty/error states, and selected video handoff to `VideoPlayerScreen`.

---

## 4. Repositories, Domain Logic & Pure JVM Parsers (`data/`)
All non-Android parsing, validation, scaling, allergy checking, timer calculation, HTML entity decoding, and error classification live in pure Kotlin objects with JVM unit tests (`app/src/test/`):
- **Scanning (`data/scan/`):** `ImageFormatValidator` (header magic bytes for JPEG/PNG/WebP, aspect-preserving target dimensions), `ImagePreprocessor` (off-main-thread EXIF rotation, <= 1536px resize, adaptive JPEG compression <= 1.5 MB, app-private persistence in `filesDir/recipic_scans/`), `RecognitionParser`.
- **Recipes & Cooking (`data/recipe/`):** `RecipeResponseParser`, `RecipeMath` (proportional serving scaling & transparent PHP cost summing), `AllergySafetyValidator` (filters out unsafe substitutions matching user allergies), `CookingTimerEngine` (wall-clock `endTimestampMs` countdown surviving app backgrounding/restarts).
- **AI Chat (`data/chat/`):** `ChatParser` (validates user input, trims history to 12 turns, strips trailing duplicates, attaches profile + `currentRecipe` context, parses multi-dish recommendations, cleans markdown bold markers, sanitizes error messages).
- **YouTube Videos (`data/video/`):** `YouTubeEmbedHelper` (strict 11-char video ID regex, official embed HTML builder with `autoplay=0`, `controls=1`, `strict-origin-when-cross-origin`, top-frame URL allowlist, HTML entity decoder, embed error code classification).
- **Online Recipe Images (`data/image/`):** `OnlineImageValidator` (HTTPS allowlist, mandatory provider/attribution check, dish-family and protein contradiction guard rejecting mismatched photos).

---

## 5. Device Hardware, Media & WebView Integration
- **CameraX (`CameraScanScreen.kt`):** Uses `ProcessCameraProvider`, `PreviewView`, `Preview`, and `ImageCapture` (`CAPTURE_MODE_MINIMIZE_LATENCY`) with flash toggle, lens flip, double-tap guard, and `DisposableEffect` cleanup (`unbindAll()`) on exit.
- **Android Photo Picker:** Uses `ActivityResultContracts.PickVisualMedia` (`ImageOnly`), requiring **zero** `READ_EXTERNAL_STORAGE` or `READ_MEDIA_IMAGES` permissions.
- **In-App YouTube Player (`VideoPlayerScreen.kt`):**
  - Hosts the official YouTube IFrame Player API inside a lifecycle-managed Android `WebView` (`ON_PAUSE` / `ON_RESUME` / `destroy()` on dispose).
  - Restricts `shouldOverrideUrlLoading` top-frame navigation via `YouTubeEmbedHelper.isAllowedTopFrameUrl`, disables file/content access and mixed content, disables autoplay (`autoplay=0`), and receives read-only status callbacks (`onPlayerReady`, `onPlayerStateChange`, `onPlayerError`) via `@JavascriptInterface` (`RecipicYouTubeBridge`, preserved in `proguard-rules.pro`).
  - Tapping a video card thumbnail opens `VideoPlayerScreen`; the single visible **`Watch on YouTube`** button launches the official `https://www.youtube.com/watch?v={videoId}` URL externally via `ACTION_VIEW`.
- **Image Loading & Caching (`RecipicApplication.kt`):**
  - Coil 3 (`SingletonImageLoader.Factory`) backed by OkHttp with bounded memory cache (20% of available memory) and bounded 50 MB disk cache (`cacheDir/coil_image_cache`).
  - `OnlineImageRepository` adds a 24-hour Room metadata cache (`online_image_cache`) and in-flight request deduplication (`ConcurrentHashMap<String, CompletableDeferred>`).

---

## 6. Express Backend & External AI Integrations (`backend/`)
- **Runtime:** Node.js + Express + TypeScript (`backend/src/server.ts`), exposing `/api/*` with Zod request validation, per-route rate limiting (`videos/search`: 25 req/min; `images/recipe`: 30 req/min), 12 MB JSON limit, and safe JSON error handling (`errorHandler.ts`, never leaking stack traces or keys).
- **Gemini Integration (`geminiService.ts`):** Uses server-side `GEMINI_API_KEY` with independent `GEMINI_MODEL` (food recognition & recipe generation) and `GEMINI_CHAT_MODEL` (AI Cooking Assistant), currently both configured to `gemini-3.5-flash-lite`.
- **YouTube Integration (`youtubeService.ts`):** Uses server-side `YOUTUBE_API_KEY` against YouTube Data API v3 (`search` + `videos` contentDetails/status), returning verified video IDs, titles, channels, thumbnails, ISO durations, and embeddable flags with server-side caching.
- **Online Image Search (`imageSearchService.ts`):** Prefers official Pixabay API when `PIXABAY_API_KEY` is configured and falls back cleanly to the documented Wikimedia Commons API with proper User-Agent identification, license/author attribution, and dish-relevance scoring.
