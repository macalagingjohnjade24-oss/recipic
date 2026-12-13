# Recipic Native Android — Release Notes

## Version `1.0.0` (Version Code `1`)
- **Application ID:** `com.recipic.app`
- **Build Date:** December 13, 2026
- **Minimum Android Version:** Android 8.0 Oreo (API 26)
- **Target / Compile SDK:** Android 15 (API 35)
- **Technology:** Native Kotlin `2.1.21` + Jetpack Compose + Room v4 + CameraX + Retrofit/OkHttp + Coil 3

---

## Completed Features (Milestones 1–5)
1. **Onboarding & Personalization (Milestone 1):** Splash screen, 8-screen Figma onboarding flow, local Room profile/preferences without login, Home recipe discovery & filtering, 5-tab floating navigation, Light/Dark/System themes, and English/Tagalog/Cebuano localization.
2. **AI Food Scanning (Milestone 2):** Live CameraX viewfinder & capture, permission-free Android Photo Picker, off-main-thread EXIF/resize/JPEG preprocessing, Gemini food recognition via Express, manual dish correction preserving original AI recognition, Non-Food / Unclear / Error / Troubleshooting states, and Room `scan_history` with app-private photo storage.
3. **AI Recipe Generation & Cooking Experience (Milestone 3):** Gemini recipe generation tailored to servings, skill, diet, allergies, and language; proportional serving scaling; allergy-filtered ingredient substitutions; transparent PHP cost breakdown; step-by-step Cooking Mode; wall-clock persisted Cooking Timer; Cooking Complete; and My Recipes collection.
4. **AI Cooking Assistant, YouTube Playback & Online Dish Photos (Milestone 4):** Multi-turn Gemini chat with recipe-context handoff, conversation manager, allergy safety warnings, YouTube Data API v3 cooking tutorial search, in-app WebView YouTube IFrame playback (`autoplay=0`, thumbnail tap → in-app player, single `Watch on YouTube` external action), verified Wikimedia Commons/Pixabay dish-specific photos with license attribution, 24-hour Room image caching, and duplicate-free offline retry.
5. **Release Hardening & QA (Milestone 5):**
   - R8 full-mode minification and resource shrinking (`25.97 MB` release APK vs `45.04 MB` debug APK) with `@JavascriptInterface`, Retrofit, and Kotlinx Serialization keep rules.
   - Strict separation of Debug (LAN HTTP allowed) and Release (HTTPS-only `cleartextTrafficPermitted="false"`, zero private LAN IPs or invented placeholder URLs, fail-fast `BackendNotConfiguredException`).
   - Optional local `keystore.properties` / environment-variable release signing configuration without hardcoding credentials.
   - Cross-table photo reference safety (`scan_history` + `saved_recipes`) on scan deletion.
   - Disabled unencrypted `android:allowBackup`, bounded Coil 3 disk cache (50 MB), decoded HTML entities in YouTube titles, and cleaned markdown bold markers in chat replies.

---

## Build Artifacts

| Variant | File Path | Size | Debuggable | Network Policy | Signing Status |
|---|---|---:|---|---|---|
| **Debug APK** | `app\build\outputs\apk\debug\app-debug.apk` | `45.04 MB` (`47,228,982 B`) | `true` | Debug LAN HTTP (`192.168.254.161`) + HTTPS | **Debug-signed** (`CN=Android Debug`, APK Sig v2) |
| **Release APK** | `app\build\outputs\apk\release\app-release-unsigned.apk` | `25.97 MB` (`27,234,828 B`) | `false` | **HTTPS-only** (`cleartextTrafficPermitted="false"`) | **UNSIGNED** (requires local `keystore.properties`) |

---

## Signing Status & How to Produce a Signed Release APK
No release keystore was committed or present in the workspace, so the current release artifact is **intentionally unsigned** (never signed with a debug key or fabricated credentials).

To generate a signed release APK ready for installation on Android devices:
1. Create a release keystore once with `keytool` (keep the `.jks` file private and outside Git).
2. Copy `keystore.properties.example` to `keystore.properties` and enter your local keystore path, alias, and passwords.
3. Supply your deployed HTTPS backend URL in `local.properties` (`RECIPIC_RELEASE_API_BASE_URL=https://...`).
4. Run `.\gradlew.bat :app:assembleRelease --no-daemon` to generate `app\build\outputs\apk\release\app-release.apk`.
5. Verify the signature with `apksigner verify --verbose app\build\outputs\apk\release\app-release.apk`.

---

## Backend Deployment Requirements for Production Release
- Deploy `D:\ReciPic\resipic\backend` behind HTTPS (TLS 1.2+) on a public host (e.g., Render, Railway, Fly.io, Cloud Run, or VPS with Nginx/Caddy).
- Configure server-side environment variables only on the backend host:
  - `GEMINI_API_KEY`, `GEMINI_MODEL=gemini-3.5-flash-lite`, `GEMINI_CHAT_MODEL=gemini-3.5-flash-lite`
  - `YOUTUBE_API_KEY`
  - `PIXABAY_API_KEY` (optional; Wikimedia Commons fallback is active automatically)
- Rebuild the release APK with `-PRECIPIC_RELEASE_API_BASE_URL=https://your-deployed-backend.example.com`.

---

## Known Limitations
- Release APK is built and R8-verified (`app-release-unsigned.apk`), awaiting the developer's private release keystore for signing and a deployed HTTPS backend URL for live production API traffic.
- Milestone 5 post-hardening physical device re-installation was not executed because no Android device was connected via ADB at the end of the Milestone 5 build run (Milestones 1–4 were verified on physical Android hardware with `0` crashes).
