# Recipic Native Android — Testing Report

This report records **only actually executed tests** across JVM unit suites, live Express backend integration checks, SQLite Room migration/integrity audits, binary APK security inspections, and physical Android device runs. Unexecuted test cases are explicitly marked `NOT EXECUTED` rather than reported as passing.

---

## 1. JVM Unit Tests (`:app:testDebugUnitTest`)
- **Execution Command:** `.\gradlew.bat :app:testDebugUnitTest --no-daemon --max-workers=2` (JDK 17)
- **Result:** **PASS — 49 / 49 tests passed, 0 failures, 0 errors, 0 skipped (14 suites)**

| Test Suite | Tests | Status | Coverage Summary |
|---|---:|---|---|
| `BackendConfigurationTest` | 4 | PASS | Rejects cleartext `http://` & blank URLs in release, accepts LAN in debug, fail-fast `BackendNotConfiguredException`, all 4 feature error classifiers |
| `ChatParserTest` | 5 | PASS | Input bounds, multi-turn history dedup, recipe/profile context, multi-dish parsing, markdown `**bold**` cleanup |
| `ChatRepositoryTest` | 2 | PASS | Multi-turn Room persistence, retry without duplicating user bubbles |
| `YouTubeEmbedHelperTest` | 5 | PASS | 11-char ID validation, `autoplay=0` embed HTML, top-frame URL allowlist, DTO dedup, HTML entity & emoji decoding |
| `OnlineImageValidatorTest` | 3 | PASS | Trusted HTTPS allowlist, mandatory attribution, protein/dish contradiction rejection |
| `ScanRepositoryTest` | 4 | PASS | Stable `scanId` upserts, manual correction preserving `recognizedDishName`, offline no-fake-scan, cross-table `scan_history` + `saved_recipes` photo protection |
| `ImageFormatValidatorTest` | 5 | PASS | JPEG/PNG/WebP magic-byte detection, aspect-preserving resize math, payload limits |
| `RecognitionParserTest` | 4 | PASS | Identified/non-food/unclear parsing, safe error sanitization |
| `RecipeRepositoryTest` | 3 | PASS | Deduplicated saves by `id`/`scanId`, scan-to-recipe linking, safe photo reference cleanup |
| `RecipeResponseParserTest` | 3 | PASS | Strict recipe JSON validation, null-cost honesty, error classification |
| `RecipeMathTest` | 5 | PASS | Proportional serving scaling, transparent PHP cost breakdown summing |
| `AllergySafetyValidatorTest` | 3 | PASS | Blocks substitutions matching user allergies |
| `CookingTimerEngineTest` | 2 | PASS | Wall-clock countdown sync across backgrounding/restarts, pause/resume |
| `RecipicLocalizationTest` | 1 | PASS | Full non-blank string parity across English (`en`), Tagalog (`tl`), and Cebuano (`ceb`) |

---

## 2. Static Analysis & Build Verification
- **`:app:compileDebugKotlin` & `:app:compileReleaseKotlin`:** **PASS** (`0` errors)
- **`:app:lintDebug`:** **PASS** (`0` errors, `0` fatal, `33` non-blocking baseline warnings)
- **`:app:lintVitalRelease`:** **PASS** (`0` errors)
- **`:app:assembleDebug`:** **PASS** — `app-debug.apk` (`47,228,982 bytes` / `45.04 MB`, Debug-signed v2)
- **`:app:assembleRelease`:** **PASS** — `app-release-unsigned.apk` (`27,234,828 bytes` / `25.97 MB`, R8-minified to 1 DEX, `android:debuggable=false`, HTTPS-only `network_security_config`, preserved `@JavascriptInterface` YouTube bridge, `0` secrets or private IPs in DEX)

---

## 3. Database Migration & Integrity Audit (`node:sqlite`)
- **v1 → v2 → v3 → v4 Migration Chain Test:** **PASS**
  - Seeded Milestone 1 `user_profile`, `scan_history`, `saved_recipes`, `chat_conversations`, and `chat_messages` rows from exported `1.json`.
  - Applied exact SQL from `MIGRATION_1_2`, `MIGRATION_2_3`, and `MIGRATION_3_4`.
  - Verified **8 / 8 tables** match Room's exported `4.json` column-for-column; `recognizedDishName`, `selectedServings`, and `updatedAt` backfilled with zero row loss; `PRAGMA integrity_check = ok`.
- **Pulled Device Room v4 Snapshot (`59KNPFFE4DIVS8DA`, post-Milestone 4):** **PASS**
  - `PRAGMA integrity_check = ok`, `PRAGMA user_version = 4`, `0` orphaned `chat_messages`, `0` duplicate `saved_recipes`, `1` persisted `recipeContextJson`, `5` attributed Wikimedia Commons `online_image_cache` rows.

---

## 4. Live Express Backend Integration Audit (`m5_backend_api_audit.mjs`)
- **Result:** **PASS — 14 / 14 checks passed**, zero secret or stack-trace leaks, Expo contract preserved.

| Test Case | Expected | Actual Result |
|---|---|---|
| `GET /api/health` | HTTP 200 with boolean config flags | **PASS** — HTTP 200 (`gemini=true`, `yt=true`, `pixabay=false`, `wikimedia=true`) |
| `POST /api/food/recognize` (valid `adobo.png`) | HTTP 200 `status=identified` | **PASS** — HTTP 200, `status=identified`, `dish="Chicken Adobo"` |
| `POST /api/food/recognize` (invalid `image/gif`) | HTTP 400 `VALIDATION_ERROR` | **PASS** — HTTP 400 `VALIDATION_ERROR` (`1,417ms`) |
| Malformed JSON body | HTTP 400 `VALIDATION_ERROR` | **PASS** — HTTP 400 `VALIDATION_ERROR` (`260ms`) |
| `POST /api/recipe/generate` (valid + allergies) | HTTP 200 valid recipe JSON | **PASS** — HTTP 200 (`4,533ms`), `Chicken Adobo`, 10 ingredients, 5 steps, 2 substitutions |
| `POST /api/recipe/generate` (empty dish / bad servings) | HTTP 400 `VALIDATION_ERROR` | **PASS** — HTTP 400 `VALIDATION_ERROR` (`298ms`) |
| `POST /api/chat` (multi-dish + Expo compatibility) | HTTP 200 with both `recommendedRecipe` & `recommendedRecipes` | **PASS** — HTTP 200 (`2,494ms`), `replyLen=749`, `expoField=true`, `multiRecs=2` |
| `POST /api/chat` (whitespace message) | HTTP 400 `VALIDATION_ERROR` | **PASS** — HTTP 400 `VALIDATION_ERROR` (`5ms`) |
| `GET /api/videos/search` (`Chicken Adobo`) | HTTP 200 with real YouTube IDs | **PASS** — HTTP 200 (`1,649ms`), 3 real tutorials (`e0Yjljw2awA`, etc.) |
| `GET /api/videos/search` (missing query) | HTTP 400 `VALIDATION_ERROR` | **PASS** — HTTP 400 `VALIDATION_ERROR` (`4ms`) |
| `GET /api/images/recipe` (`Tinolang Manok`) | HTTP 200 with verified Wikimedia photo & attribution | **PASS** — HTTP 200 (`623ms`), `Wikimedia Commons`, `Photo by Joy D. Ganaden (CC BY-SA 4.0)` |
| `GET /api/images/recipe` (non-existent dish) | HTTP 200 `image=null` | **PASS** — HTTP 200 (`5ms`), `image=null` |
| `GET /api/images/recipe` (1-char query) | HTTP 400 `VALIDATION_ERROR` | **PASS** — HTTP 400 `VALIDATION_ERROR` (`4ms`) |
| Unknown route (`GET /api/nonexistent-route-test`) | HTTP 404 JSON `NOT_FOUND` | **PASS** — HTTP 404 (`3ms`), `NOT_FOUND` |

---

## 5. Physical Android Device Verification

### 5.1 Completed Physical Verification (Milestones 1–4)
Executed live on physical Android devices (`9XTKFMFYFY557LEI` for Milestones 1–3; `59KNPFFE4DIVS8DA`, model `2412DPC0AG`, Android 15, `1220 × 2712` for Milestone 4) with **`0` fatal `com.recipic.app` crashes**:
- **Milestone 1:** Splash, 8-screen onboarding, Home search & filters, 5-tab navigation, Light/Dark themes, EN/TL/CEB localization, Room v1 persistence — **PASS**.
- **Milestone 2:** Live CameraX viewfinder & capture (flash toggle, clean release), Android Photo Picker, live Gemini recognition (`Chicken Adobo`, `Bulalo`), manual correction, non-food/error states, Room v2 `scan_history` — **PASS**.
- **Milestone 3:** Live Gemini recipe generation, Adjust Servings, Allergy-safe Substitutions, PHP Cost Breakdown, Recipe Saved Confirmation, constrained Cooking Mode navigation, live wall-clock Cooking Timer surviving restarts, Cooking Complete, My Recipes — **PASS**.
- **Milestone 4:** Multi-turn AI Chat (`2,703ms`–`6,638ms`), `Ask AI about this recipe` context + peanut allergy refusal warning, 3-dish online photo matching with Wikimedia attribution, YouTube search (3 dishes), live in-app WebView YouTube playback (`YouTube IFrame ready` → `state=1` `Playing`, `0:10 / 4:37`, pause/resume), native external `Watch on YouTube` launch (`com.google.android.youtube`), offline error cards + duplicate-free `Retry` recovery (`1,918ms`), Light/Dark/EN/TL/CEB, cold restart (`733ms`–`826ms`) — **PASS**.

### 5.2 Milestone 5 Post-Hardening Physical Device Re-Verification
- **Status:** **NOT EXECUTED** — `adb devices -l` reported zero connected Android devices during Milestone 5 post-build verification, and `app-release-unsigned.apk` requires a real local release signing keystore (`keystore.properties`) before Android allows device installation.
- **Ready-to-Run Verification Script:** `m5_device_verification.mjs` is prepared to test in-place Milestone 4 → Milestone 5 upgrade (`adb install -r`), full 20-step E2E journey, fresh install, and signed release APK installation once the phone is reconnected via USB.

---

## 6. Known Limitations
1. **Production HTTPS Backend Not Yet Deployed:** Live AI/YouTube/image calls currently run against the local LAN Express backend (`http://192.168.254.161:4000`) in Debug builds; Release builds require setting `RECIPIC_RELEASE_API_BASE_URL=https://...` once deployed.
2. **Release APK Currently Unsigned:** No release keystore (`keystore.properties`) was present in the workspace, so `:app:assembleRelease` produced `app-release-unsigned.apk`.
3. **Pixabay Key Optional:** `PIXABAY_API_KEY` is currently unset; Wikimedia Commons fallback provides verified dish photos with full Creative Commons attribution.
4. **Milestone 5 Device Re-Run Pending USB Reconnect:** Reconnect the physical phone to run post-hardening upgrade & signed release installation tests.
