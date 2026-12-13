# Recipic — Public Release Testing & Verification Report

**Test Date:** 2026-12-13  
**Native Android Project:** `D:\ReciPic\resipic\native-android` (`com.recipic.app`, v`1.0.0`, `versionCode 1`, `minSdk 26`, `compileSdk 36`, `targetSdk 36`)  
**Physical Test Device:** Samsung Galaxy A14 (`SM_A145F`, serial `RR8W7073FKA`, Android 14, `1080×2408`, 450 dpi)  
**Backend Verification Target:** Hardened local Express backend (`D:\ReciPic\resipic\backend`, Node.js + TypeScript, live Gemini `gemini-3.5-flash-lite` + YouTube Data API v3 + Wikimedia Commons API)

---

## 1. Automated Static, Build & Unit Test Verification

| Check | Command | Exact Observed Result | Status |
|---|---|---|---|
| Backend TypeScript Check | `npm run typecheck` (`backend/`) | Exit `0`, 0 errors | **PASS** |
| Backend Production Build | `npm run build` (`backend/`) | Exit `0`, `dist/server.js` generated | **PASS** |
| Native Android JVM Unit Tests | `.\gradlew.bat :app:testDebugUnitTest --no-daemon --max-workers=2` | **15 suites, 52/52 tests passed**, 0 failures, 0 errors, 0 skipped | **PASS** |
| Debug APK Assembly (API 36) | `.\gradlew.bat :app:assembleDebug --no-daemon --max-workers=2` | Exit `0`, `47,470,398` bytes | **PASS** |
| Release AAB Bundle + R8 + `lintVitalRelease` | `.\gradlew.bat :app:bundleRelease --no-daemon --max-workers=2` | Exit `0`, `lintVitalRelease` 0 errors, `30,345,512` bytes (unsigned) | **PASS** |
| Release APK + R8 + Resource Shrinking | `.\gradlew.bat :app:assembleRelease --no-daemon --max-workers=2` | Exit `0`, `27,267,568` bytes (unsigned, 42.6% smaller than debug) | **PASS** |
| Android Lint (Debug Full Analysis) | `.\gradlew.bat :app:lintDebug --no-daemon --max-workers=2` | **0 Errors**, 31 non-blocking warnings (mostly newer-dependency version hints; 0 security/orientation errors) | **PASS** |

---

## 2. Hardened Express Backend Live Endpoint Verification

| Endpoint / Check | Observed HTTP Status / Result | Status |
|---|---|---|
| `GET /api/health` | `200`, `ok: true`, `geminiConfigured: true`, `youtubeConfigured: true`, `aiReportingEnabled: true` | **PASS** |
| Security Headers | `X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY`, `X-Powered-By` absent | **PASS** |
| `GET /privacy` & `GET /terms` | `200` (`10,857` bytes HTML Privacy Policy; `6,494` bytes HTML Terms of Use) | **PASS** |
| `POST /api/reports/ai-content` (valid) | `201 Created`, `X-RateLimit-Limit: 10`, `X-RateLimit-Remaining: 9`, durable JSONL write confirmed | **PASS** |
| `POST /api/reports/ai-content` (invalid) | `400 VALIDATION_ERROR` (rejected cleanly via Zod before disk write) | **PASS** |
| Public HTTPS Cloud Deployment | No cloud CLI/account configured on workstation (`render`, `railway`, `fly`, `gcloud`, `docker` unavailable) | **BLOCKED (User Action Required)** |

---

## 3. Binary Manifest, Security & Signing Verification (`app-release-unsigned.aab` & `.apk`)

| Verification Check | Observed Result (`aapt2` / In-Memory ZIP Scan / `jarsigner` / `apksigner`) | Status |
|---|---|---|
| Package Identity & Version | `com.recipic.app`, `versionCode=1`, `versionName=1.0.0` | **PASS** |
| Target & Compile SDK | `compileSdkVersion=36`, `targetSdkVersion=36` (Android 16), `minSdk=26` | **PASS** |
| Manifest Permissions | Only `android.permission.INTERNET` and `android.permission.CAMERA` (+ AndroidX internal permission) | **PASS** |
| Debuggable / Backup / Orientation Lock | `debuggable=false`, `allowBackup=false`, `screenOrientation` lock removed | **PASS** |
| Secret & LAN IP Leak Scan (AAB: 122 entries; APK: 120 entries) | `AIza=0`, `GEMINI_API_KEY=0`, `YOUTUBE_API_KEY=0`, `PIXABAY_API_KEY=0`, `192.168.254.161=0`, `api.recipic.app=0` | **PASS** |
| R8 Preservation of YouTube JS Bridge | `RecipicYouTubeBridge`, `onPlayerReady`, `onPlayerError`, `onPlayerStateChange` preserved in DEX (`True`) | **PASS** |
| Release Upload Key Signature | `jarsigner`: `jar is unsigned.`; `apksigner`: `DOES NOT VERIFY` (no upload keystore exists yet) | **UNSIGNED (User Action Required)** |

---

## 4. Physical Android Device Verification (`RR8W7073FKA`, Samsung Galaxy A14)

Verified on upgraded API 36 `app-debug.apk` over USB + Wi-Fi LAN against the live hardened Express backend:

| Workflow Tested on Physical Phone | Observed Result | Status |
|---|---|---|
| Upgrade Install (`adb install -r`) & Room v4 Persistence | Preserved existing profile (`Angkol`, avatar, Low-carb preference, 6 servings) with `0` migration errors | **PASS** |
| Home Dashboard, Scan Landing, My Recipes, Profile Tabs | All 5 tabs rendered cleanly; exact Figma layouts preserved; `0` crashes in `logcat` | **PASS** |
| Recipe Details & Cooking Mode (`Chicken Adobo`) | Recipe header, timing pills, servings/cost cards, allergy notice, Cooking Mode Step 1/4, timer row, and bottom buttons verified cleanly | **PASS** |
| Live Gemini AI Chat + Retry Recovery | Initial transient upstream `502` handled cleanly with inline Retry card; tapping **Retry** returned real personalized Gemini 3.5 Flash-Lite response with raw-meat food safety guidance + verified Wikimedia Commons Chicken Adobo photo card | **PASS** |
| Live In-App AI Content Reporting (End-to-End) | Tapped **Report** on AI reply -> opened `RecipicAiReportDialog` without leaving chat -> tapped **Submit Report** -> received real server receipt `Reference ID: rpt_mxlp36x4_7317528f` -> verified `1` durable JSONL record on backend disk | **PASS** |
| Live YouTube Cooking Videos | Opened **Watch Cooking Videos** from `Chicken Adobo` -> loaded live YouTube results (`How to Cook Dry Chicken Adobo ... WAIS NA NANAY · 4:37`) with real thumbnails & `Watch on YouTube` button | **PASS** |
| Profile -> Privacy Policy Screen | Verified updated local storage, third-party services, AI content safety reports, and honest pending hosted-URL notice | **PASS** |
| Crash & Fatal Exception Check (`adb logcat -d -s AndroidRuntime:E`) | `CRASH_LINES=0` for `com.recipic.app` | **PASS** |
| Signed Release Binary Against Deployed Public HTTPS Backend | Blocked until user deploys HTTPS backend and generates upload keystore | **BLOCKED (User Action Required)** |
