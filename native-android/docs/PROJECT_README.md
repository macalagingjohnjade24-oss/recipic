# Recipic — Native Android Application

**Recipic** is an AI-powered food recognition, recipe generation, and cooking assistant application for Android, built natively with **Kotlin** and **Jetpack Compose** following the approved Figma `RECIPIC-APP` (`393 × 852`) design system.

---

## 1. Main Application Features
- **First-Time Onboarding (No Account Required):** Splash screen, 3-step intro with Figma Skip Introduction, Personal Setup (nickname & skill level), Dietary Preferences, Allergies & Food Restrictions, and Setup Complete persisted locally in Room.
- **Home & Recipe Discovery:** Personalized greeting, live recipe search, category filters (`Filipino Ulam`, `Rice Meals`, `Noodles`, `Vegetables`, `Desserts`), Featured & Popular Recipes, and Recently Scanned history.
- **AI Food Scanning:** CameraX live viewfinder (flash toggle, lens switch), permission-free Android Photo Picker (`PickVisualMedia`), off-main-thread EXIF/resize/JPEG preprocessing, Gemini dish recognition via Express, manual dish correction (preserving original recognized dish name), and Non-Food / Unclear / Error / Troubleshooting states.
- **AI Recipe Generation & Cooking Experience:** Personalized Gemini recipes respecting servings, cooking skill, dietary preferences, allergies, and language; proportional serving scaling; allergy-filtered ingredient substitutions; transparent PHP cost breakdown; step-by-step Cooking Mode; wall-clock Cooking Timer persisting across restarts; Cooking Completion; and **My Recipes** collection + **Scan History**.
- **AI Cooking Assistant:** Multi-turn context-aware Gemini chat with active recipe context (`Ask AI about this recipe`), conversation switching/creation/deletion, allergy safety warnings, multi-dish recommendation cards with verified online photos (Pixabay / Wikimedia Commons attribution), real YouTube video cards, and duplicate-free offline retry.
- **YouTube Cooking Videos & In-App Playback:** Live YouTube Data API v3 cooking tutorial search, tapping a thumbnail/card opens Recipic's embedded official YouTube IFrame WebView player (`autoplay=0`, native controls), while preserving the single visible **`Watch on YouTube`** button for external launch.
- **Themes & Localization:** Light Mode, Dark Mode, and System theme; full **English (`en`)**, **Tagalog (`tl`)**, and **Cebuano (`ceb`)** localization.

---

## 2. Native Technology Stack
- **Language & UI:** Kotlin `2.1.21`, Jetpack Compose (BOM), Material 3, Inter typography, Brand Orange `#F24E0F`
- **Android SDK & Build:** Gradle `8.13` (Kotlin DSL), Android Gradle Plugin `8.10.1`, `compileSdk = 35`, `targetSdk = 35`, `minSdk = 26`, JVM Target `17`
- **Persistence:** AndroidX Room `version = 4` (SQLite) with non-destructive additive migrations (`MIGRATION_1_2`, `MIGRATION_2_3`, `MIGRATION_3_4`)
- **Networking & Serialization:** Retrofit 2, OkHttp 4, Kotlinx Serialization JSON, Kotlin Coroutines + `StateFlow`
- **Camera & Media:** CameraX (`camera-core`, `camera-camera2`, `camera-lifecycle`, `camera-view`), Android Photo Picker, Coil 3 (bounded 50 MB disk cache + 20% memory cache), Android `WebView` (YouTube IFrame API)
- **Backend Proxy (`D:\ReciPic\resipic\backend`):** Node.js, Express, TypeScript, Zod validation, Google Gemini (`gemini-3.5-flash-lite`), YouTube Data API v3, Pixabay / Wikimedia Commons API

---

## 3. Folder Structure

```text
D:\ReciPic\resipic\native-android\
├── app\
│   ├── build.gradle.kts                 # App module config, BuildConfig URLs, R8 & optional release signing
│   ├── proguard-rules.pro               # R8 keep rules (Serialization, Retrofit, WebView @JavascriptInterface)
│   ├── schemas\                         # Exported Room JSON schemas (v1, v2, v3, v4)
│   └── src\
│       ├── debug\res\xml\               # Debug-only LAN cleartext network_security_config.xml
│       ├── main\
│       │   ├── AndroidManifest.xml      # INTERNET + CAMERA only, allowBackup=false
│       │   ├── java\com\recipic\app\
│       │   │   ├── MainActivity.kt & RecipicApplication.kt
│       │   │   ├── data\                # local (Room), model, remote (Retrofit), repository, chat, image, recipe, scan, video
│       │   │   ├── di\AppContainer.kt
│       │   │   ├── i18n\RecipicStrings.kt
│       │   │   └── ui\                  # theme, components, navigation, screens (onboarding, home, scan, recipe, cooking, chat, video, tabs)
│       │   └── res\                     # Release HTTPS-only network_security_config.xml, drawables, fonts, adaptive icons
│       └── test\java\com\recipic\app\   # 14 JUnit test suites (49 unit tests)
├── docs\                                # Final project documentation suite (7 guides)
├── gradle\libs.versions.toml            # Version catalog
├── gradle.properties                    # Public URL defaults (release URL blank by default)
├── local.properties.example             # Local SDK + backend URL override template
└── keystore.properties.example          # Local release signing template (git-ignored)
```

---

## 4. Development Environment Requirements
- **JDK:** JDK 17 (e.g., Eclipse Temurin 17 or Android Studio bundled JBR)
- **Android SDK:** Platform 35, Build-Tools 35.x, Platform-Tools (`adb`)
- **Backend Runtime:** Node.js 20+ running `D:\ReciPic\resipic\backend` with valid `GEMINI_API_KEY` and `YOUTUBE_API_KEY` in `backend/.env`

---

## 5. How to Configure the Backend URL
- **Debug Builds:** Defaults to `RECIPIC_DEBUG_API_BASE_URL=http://192.168.254.161:4000` in `gradle.properties`. Override locally in `local.properties` if your PC's LAN IP changes.
- **Release Builds:** Release enforces HTTPS-only traffic (`cleartextTrafficPermitted="false"`). Configure your deployed HTTPS backend URL in `local.properties` or via Gradle flag:
  ```powershell
  .\gradlew.bat :app:assembleRelease -PRECIPIC_RELEASE_API_BASE_URL=https://your-backend.example.com --no-daemon
  ```
  If omitted, the release APK builds cleanly without inventing a domain and gracefully informs users when live AI/YouTube endpoints are tapped.

---

## 6. How to Build, Test, and Install the APK
```powershell
cd D:\ReciPic\resipic\native-android
$env:JAVA_HOME = 'C:\Users\Administrator\.jdks\temurin-17'

.\gradlew.bat :app:compileDebugKotlin --no-daemon
.\gradlew.bat :app:testDebugUnitTest --no-daemon
.\gradlew.bat :app:lintDebug --no-daemon
.\gradlew.bat :app:assembleDebug --no-daemon
.\gradlew.bat :app:assembleRelease --no-daemon

# Install Debug APK on a USB-connected Android device
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

**Generated APK Locations:**
- Debug APK: `app\build\outputs\apk\debug\app-debug.apk`
- Release APK: `app\build\outputs\apk\release\app-release-unsigned.apk` (or `app-release.apk` once `keystore.properties` is configured)

---

## 7. Additional Documentation
- [System Architecture](SYSTEM_ARCHITECTURE.md)
- [Database Documentation](DATABASE_DOCUMENTATION.md)
- [API Documentation](API_DOCUMENTATION.md)
- [Installation Guide](INSTALLATION_GUIDE.md)
- [Testing Report](TESTING_REPORT.md)
- [Release Notes](RELEASE_NOTES.md)
