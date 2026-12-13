# Recipic — Google Play Public Release Checklist

This step-by-step release checklist tracks every engineering, security, legal, backend, signing, testing, and Google Play Console requirement for publishing **Recipic** (`com.recipic.app`, v`1.0.0`, `versionCode 1`).

---

## Phase A — Completed Autonomous Engineering & Pre-Release Verification

- [x] **Native Android Technology:** Kotlin + Jetpack Compose + Room v4 + CameraX + Android Photo Picker + Retrofit/OkHttp + Coil 3 (`native-android/`). Zero Expo/React Native code in the Android APK/AAB.
- [x] **Android 16 (API 36) Compliance:** `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, edge-to-edge system bar insets verified, `screenOrientation` portrait lock removed for Android 16 large-screen adaptability.
- [x] **Backend Production Hardening:** `trust proxy`, HTTP security headers, `8mb` JSON cap, per-IP global + per-route sliding-window rate limiters, `MAX_CONCURRENT_AI_REQUESTS` concurrency guard, `DAILY_AI_REQUEST_LIMIT` daily cost cap, graceful `SIGINT`/`SIGTERM` shutdown.
- [x] **Production Deployment Blueprints Ready:** `backend/Dockerfile`, `backend/.dockerignore`, `backend/render.yaml`, `backend/fly.toml`, `backend/railway.json`, `backend/.env.example`.
- [x] **Google Play AI-Generated Content Policy Compliance:**
  - [x] Durable backend endpoint `POST /api/reports/ai-content` (HTTP 201, non-PII JSONL storage).
  - [x] In-app **Report** dialog on AI Chat assistant messages and AI-generated recipes without leaving the app (localized EN/TL/CEB).
  - [x] Strengthened food-safety, raw-meat temperature, spoiled-food, and allergy guardrails in `geminiService.ts` + client `AllergySafetyValidator`.
- [x] **Privacy & Legal Assets Ready:** Deployable responsive HTML5 pages in `native-android/public-web/` (and mirrored in `backend/public/` for `/privacy` & `/terms`), plus Markdown policies and Data Safety draft (`docs/GOOGLE_PLAY_DATA_SAFETY.md`).
- [x] **Store Graphics & Screenshots Ready:**
  - [x] `store-assets/ic_play_store_512.png` (`512×512`, 32-bit PNG, 9.3 KB).
  - [x] `store-assets/feature_graphic_1024x500.png` (`1024×500`, 24-bit PNG, no alpha, 761 KB).
  - [x] 8 verified `1080×2408` device screenshots in `store-assets/screenshots/` (`01_home.png` – `08_profile.png`).
- [x] **Quality Gates Verified:**
  - [x] `52/52` JVM unit tests passing across `15` suites.
  - [x] `:app:lintDebug` (`0` errors) and `:app:lintVitalRelease` (`0` errors).
  - [x] `npm run typecheck` and `npm run build` passing in `backend/`.
  - [x] Release R8 `.aab` and `.apk` built (`native-android/release/`) with `SHA256SUMS.txt`.
  - [x] Full in-memory ZIP/DEX security scan passed (`0` API keys, `0` private LAN IPs, `debuggable=false`, `allowBackup=false`, YouTube JS bridge preserved).
  - [x] Physical Android verification on Samsung Galaxy A14 (`SM_A145F`, Android 14): `0` crashes, live Gemini Chat, live YouTube Videos, live end-to-end In-App AI Report (`Reference ID` verified on disk).

---

## Phase B — Required Human / Account Actions Before Uploading to Google Play

- [ ] **1. Replace Legal & Contact Placeholders:** Replace every `[USER_REQUIRED: ...]` marker in:
  - `native-android/public-web/privacy-policy.html` & `terms-of-use.html`
  - `backend/public/privacy-policy.html` & `terms-of-use.html`
  - `native-android/docs/PRIVACY_POLICY.md`, `TERMS_OF_USE.md`, and `PLAY_STORE_LISTING.md`
- [ ] **2. Deploy Express Backend Over Public HTTPS:**
  - Deploy `backend/` to Render (`render.yaml`), Railway (`railway.json`), Fly.io (`fly.toml`), or Google Cloud Run (`Dockerfile`).
  - Configure server-side environment secrets (`GEMINI_API_KEY`, `YOUTUBE_API_KEY`, optional `PIXABAY_API_KEY`) and recommended Paid Gemini billing + budget alert.
  - Verify `GET https://<your-host>/api/health` and `GET https://<your-host>/privacy` return HTTP `200`.
- [ ] **3. Generate Private Upload Keystore & Sign Release Bundle:**
  - Run `native-android/scripts/create-upload-keystore.ps1` (do NOT commit `.jks` or `keystore.properties`; store encrypted backups offline).
  - Build the signed production `.aab` pointing to your deployed HTTPS backend and Privacy Policy URL:
    ```powershell
    cd D:\ReciPic\resipic\native-android
    $env:JAVA_HOME = 'C:\Users\Administrator\.jdks\temurin-17'
    .\gradlew.bat :app:bundleRelease -PRECIPIC_RELEASE_API_BASE_URL=https://<your-host> -PRECIPIC_PRIVACY_POLICY_URL=https://<your-host>/privacy --no-daemon --max-workers=2
    ```
  - Verify signature with `jarsigner -verify -verbose -certs app\build\outputs\bundle\release\app-release.aab`.
- [ ] **4. Test Signed Release Build Against Deployed HTTPS Backend:**
  - Build signed APK (`:app:assembleRelease`) or extract universal APK via `bundletool` and test Food Scan, Recipe Generation, AI Chat, AI Safety Report, YouTube playback, and Privacy Policy link on a physical Android phone over mobile data / external Wi-Fi (NOT local LAN).
- [ ] **5. Google Play Console Setup & Testing Track:**
  - Register Google Play Developer account (`$25` one-time fee) and complete identity verification.
  - Create app `Recipic` (`com.recipic.app`), enroll in **Google Play App Signing**.
  - Upload Play Store listing copy, `ic_play_store_512.png`, `feature_graphic_1024x500.png`, and clean phone screenshots (replace `08_profile.png` with a demo nickname/avatar if you do not want your personal avatar on the public listing).
  - Complete **Data Safety**, **Privacy Policy URL**, **App Access** (no login required), **Ads** (`No`), **Target Audience** (`13+`), **Content Rating (IARC)**, and **AI-Generated Content** disclosures using `docs/GOOGLE_PLAY_DATA_SAFETY.md`.
  - Upload the **signed** `app-release.aab` to **Internal Testing**, verify Play Store install & all live HTTPS features, then run **Closed Testing** (**12 opted-in testers continuously for 14 days** is mandatory for new personal Play Developer accounts created after November 13, 2023).
- [ ] **6. Submit for Production Review:**
  - Promote the tested release to **Production** (recommended staged rollout: `10% -> 25% -> 50% -> 100%`) and monitor Android Vitals crash/ANR rates and backend AI report logs.
