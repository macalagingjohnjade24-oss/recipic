# AI Prompt & Verification Log — Recipic

- **Student Name:** John Jade L. Macalaging
- **Course:** ITMSD 1 — AI-Powered Native Android Mobile Application (DOrSU FaCET, AY 2026–2027)
- **Application:** Recipic (`com.recipic.app`, v1.0.0) — Native Android (Kotlin + Jetpack Compose + Room + CameraX + Retrofit)
- **AI Tracks Implemented:** Track A (Conversational Cooking Assistant) + Track B (Multimodal Food Vision Scan) + Track C (Embedded Structured Recipe Generation)
- **AI Engine & Deployment:** Google Gemini API (`gemini-3.5-flash-lite`) via HTTPS Express backend hosted on Render (`https://recipic-kzn4.onrender.com`)
- **Figma Design Reference:** `https://www.figma.com/design/R9SFjwiZc9vk1JkLsxl9H3/RECIPIC-APP?node-id=0-1`
- **Source Repository:** `https://github.com/macalagingjohnjade24-oss/recipic`

---

## 1. Key AI Engineering Prompts Used in Antigravity

### Prompt 1 — Figma Design System Audit & Native Compose Architecture
> *"Inspect the RECIPIC-APP Figma file (393×852 Android reference) and build a native Kotlin + Jetpack Compose application in `native-android/` using Room, ViewModel/StateFlow, Retrofit/OkHttp, CameraX, and the Android Photo Picker. Preserve exact Recipic color tokens, Inter typography, floating five-tab navigation, Light/Dark themes, and English/Tagalog/Cebuano localization without embedding any API keys inside the APK."*

- **How output was verified/refined:** Every Figma section (`03 Onboarding`, `04 AI Food Scanning`, `05 Recipe Details`, `06 Cooking Experience`, `07 AI Cooking Assistant`, `08 YouTube Videos`, `10 Profile & Preferences`) was inspected via Figma MCP node screenshots and mapped to reusable Compose components (`RecipicChrome`, `RecipicButtons`, `RecipicCards`, `RecipicInputs`).

### Prompt 2 — Multimodal Food Vision & Safe Structured JSON Pipeline (Track B)
> *"Implement CameraX capture and Android Photo Picker selection, resize food photos off the main thread (preserving EXIF orientation and staying under payload limits), send Base64 images to `POST /api/food/recognize`, validate Gemini's structured JSON (`identified`, `non_food`, `unclear`, qualitative confidence labels, visible ingredients, alternatives), allow manual dish correction, and persist scans to Room with stable `scanId` upserts."*

- **How output was verified/refined:** Enforced strict Zod schema validation on the backend (`geminiService.ts`) and Kotlin unit tests (`RecognitionParserTest`, `ImageFormatValidatorTest`, `ScanRepositoryTest`) so non-food, blurry, or offline failures never save fake scan records.

### Prompt 3 — Embedded AI Recipe Generation, Allergy Safety & Multi-Turn Chat (Tracks A & C)
> *"Connect confirmed scans to `POST /api/recipe/generate` and build a multi-turn AI Cooking Assistant (`POST /api/chat`) that injects the user's cooking experience, dietary preferences, allergies, language, and active recipe context. Never fabricate YouTube links or recipe photos—fetch verified YouTube tutorials via YouTube Data API v3 and licensed dish photos with attribution via Wikimedia Commons."*

- **How output was verified/refined:** Added client-side `AllergySafetyValidator` + server-side food-safety prompt rules (raw poultry/meat safe cooking guidance, allergy label disclaimers, no invented percentages or live grocery price claims), plus in-app AI content reporting (`POST /api/reports/ai-content`).

### Prompt 4 — Production Hardening, API 36 Compliance & Standalone Signed APK
> *"Upgrade native Android target/compile SDK to API 36 (Android 16), remove portrait lock for large-screen adaptability, harden the Express backend with rate limits, concurrency caps, and security headers, deploy over HTTPS on Render, sign `Macalaging_Recipic.apk` with a private upload keystore, and verify zero leaked API keys in Git and DEX bytecode."*

---

## 2. Real Bugs, Layout Issues & AI Failures Caught and Fixed

1. **Cooking Mode Bottom Button Overflow on Physical Android Screen**
   - *Symptom observed on device:* In Cooking Mode, the orange `Next Step` button extended past the right screen edge and the previous-step button lacked a clearly visible icon.
   - *Root cause & fix:* Refactored the footer into a constrained horizontal `Row` (`fillMaxWidth()`, proper horizontal padding, `navigationBarsPadding()`), fixed-width previous icon button, and `weight(1f)` primary `Next Step` button so both controls align cleanly across screen widths.

2. **Gemini Model Availability & Quota Failures (`404` & `429`)**
   - *Symptom observed during live API verification:* `gemini-2.5-flash` returned HTTP `404` (retired on the active API project) and `gemini-4-neon` returned HTTP `429` (zero Free Tier generation quota).
   - *Root cause & fix:* Verified `GenerateContent` with text, vision, and `responseMimeType: "application/json"` on `gemini-3.5-flash-lite`, updated `GEMINI_MODEL` and `GEMINI_CHAT_MODEL` independently while keeping transient 503 same-model retry and inline UI Retry buttons.

3. **Profile Screen Visual Mismatch vs. Figma Specification**
   - *Symptom observed on device:* Earlier placeholder Profile UI included a debug LAN card and differed from Figma Section 10 (`2:108` Light / `2:109` Dark).
   - *Root cause & fix:* Inspected exact Figma frames `2:108–2:135` via Figma MCP, removed `PlaceholderTabScreens.kt` and debug network banners, rebuilt `ProfileScreen.kt` + 13 sub-screens (`ProfilePreferenceScreens.kt`, `ProfileInfoScreens.kt`), and verified Light/Dark/EN/TL/CEB on the Galaxy A14.

4. **Render Cloud Deployment `MODULE_NOT_FOUND: dist/server.js`**
   - *Symptom observed on Render:* First Render deploy ran only `npm install` (default), skipping TypeScript compilation so `node dist/server.js` failed on startup.
   - *Root cause & fix:* Updated Render Build Command to `npm install --include=dev && npm run build` so `tsc` compiles `dist/server.js` reliably even under `NODE_ENV=production`.

5. **Windows PowerShell Binary Screenshot Corruption (`exec-out > file.png`)**
   - *Symptom observed during visual verification:* Redirecting `adb exec-out screencap -p > shot.png` in Windows PowerShell 5.1 wrote UTF-16LE encoded text instead of raw PNG bytes.
   - *Root cause & fix:* Switched screenshot capture to `adb shell screencap -p /sdcard/shot.png` + `adb pull`, then visually inspected all 8 `1080×2408` PNGs to confirm zero corruption or UI clipping.

---

## 3. Pre-Submission Testing & Device Verification Evidence

- **Physical Device:** Samsung Galaxy A14 (`SM_A145F`, Android 14, `1080×2408`, 450 dpi).
- **Automated Verification:**
  - **JVM Unit Tests (`:app:testDebugUnitTest`):** `52/52` passed across `15` suites (`0` failures), covering recognition parsing, recipe math/scaling, allergy filtering, timer wall-clock accuracy, YouTube embed validation, online image attribution, localization, backend HTTPS guard, and AI safety reporting.
  - **Android Lint (`:app:lintDebug` & `:app:lintVitalRelease`):** `0` errors.
  - **Backend TypeScript Build (`backend/`):** `npm run typecheck` and `npm run build` passed (`0` errors).
- **Standalone Release APK Verification (`release/Macalaging_Recipic.apk`):**
  - **Size & Hash:** `27,311,646` bytes (`26.05 MB`, R8 minified & shrunk); SHA-256 `3dc7e38b1ad508177229ef9cabbd1645015e8e1468b2e3c109a85759adddae17`.
  - **Cryptographic Signature (`apksigner`):** `Verifies` (APK Signature Schemes v2 & v3, RSA 2048, `CN=John Jade L. Macalaging, OU=BSIT, O=DOrSU, L=City of Mati, ST=Davao Oriental, C=PH`).
  - **Binary & Repository Security Scan:** `0` embedded API keys (`AIza=0`, `GEMINI_API_KEY=0`, `YOUTUBE_API_KEY=0`), `0` private LAN IPs (`192.168.254.161=0`), `debuggable=false`, `allowBackup=false`, `targetSdk=36`, YouTube JS bridge preserved under R8, `.env` and `keystore.properties` excluded in `.gitignore`.
  - **Live Standalone Device Verification (Local Laptop Server OFF — Port 4000 Closed):**
    - Clean install on Samsung Galaxy A14 (`Performing Streamed Install -> Success`).
    - Completed first-launch onboarding -> Home Dashboard.
    - Verified live Gemini AI Chat response over Render HTTPS (`https://recipic-kzn4.onrender.com/api/chat`, `1.68s`) and live YouTube cooking videos (`https://recipic-kzn4.onrender.com/api/videos/search`, `1.18s`).
    - Verified `Profile -> Privacy Policy -> Open Full Privacy Policy Online` (`https://recipic-kzn4.onrender.com/privacy`, HTTP `200`).
    - Verified Room SQLite persistence across `am force-stop` cold restart (skips onboarding, restores saved profile and chat).
    - Checked `adb logcat -d -s AndroidRuntime:E` -> **`0` crashes**.
