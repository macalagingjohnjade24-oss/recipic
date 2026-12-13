# Recipic — Known Limitations & Pre-Submission Disclosures

This document honestly records every current technical, operational, and human-account limitation prior to public Google Play launch.

---

## 1. Human / External Account Blockers (Required Before Play Store Upload)

1. **Production HTTPS Backend Not Yet Deployed:**
   - Deployment blueprints (`backend/Dockerfile`, `render.yaml`, `fly.toml`, `railway.json`) and hardened Express code are ready and verified locally, but no cloud hosting CLI or account session (`render`, `railway`, `fly`, `gcloud`) is signed in on this machine.
   - Until deployed, the release `.aab`/`.apk` has `RECIPIC_RELEASE_API_BASE_URL=""` and cleanly throws `BackendNotConfiguredException` for online AI calls while keeping local recipes, preferences, and cooking mode functional.
2. **Release Upload Keystore Not Yet Created (`UNSIGNED` Artifacts):**
   - `native-android/release/app-release-unsigned.aab` and `app-release-unsigned.apk` are **unsigned** because no private upload keystore (`keystore.properties` / `*.jks`) exists on this machine and personal certificate details/passwords must be supplied securely by the publisher via `native-android/scripts/create-upload-keystore.ps1`.
3. **Legal Identity, Support Email & Public Privacy Policy URL Pending:**
   - Placeholders marked `[USER_REQUIRED: ...]` remain in `public-web/privacy-policy.html`, `public-web/terms-of-use.html`, `backend/public/*.html`, and the Markdown legal docs until the publisher fills in their real legal/developer name, active support email, and hosted HTTPS URL.
4. **Google Play Console Account, Testing Track & Submission Pending:**
   - Publishing requires a verified Google Play Developer account (`$25` one-time registration fee), **Google Play App Signing** enrollment, Store Listing / Data Safety / IARC completion, and (for personal developer accounts created after Nov 13, 2023) **12 opted-in testers continuously testing for 14 days** before Production access is granted.

---

## 2. Operational & Technical Limitations of Recipic v1.0.0

1. **Upstream AI & YouTube Quota Limits:**
   - **Google Gemini API:** Free Tier keys are rate-limited and subject to Google's Free Tier product-improvement terms; transient `502`/`503` bursts can occasionally occur under upstream load (mitigated by backend single transient retry + in-app Retry buttons). Upgrading to Paid Gemini API billing with a monthly spend cap is strongly recommended before opening public Play Store traffic.
   - **YouTube Data API v3:** Default free quota is `10,000 units/day` (`search.list` = 100 units, ~100 uncached unique dish searches/day across all users). Mitigated by a 10-minute server cache and an external YouTube search fallback when quota is exceeded.
2. **In-Memory Rate Limiter Scope:**
   - The Express backend's per-IP rate limits, concurrency semaphore, and UTC daily budget counter live in process memory (`rateLimit.ts`), which is ideal for a single-instance deployment (Render Starter / Fly 1 VM / Railway single service). If scaled horizontally across multiple replicas later, migrate rate-limit counters to Redis and AI safety reports (`ai-content-reports.jsonl`) to a managed database (e.g., PostgreSQL / Supabase).
3. **Approximate AI Outputs & Offline Scope:**
   - AI dish recognition, generated recipes, allergen tags, and PHP ingredient cost estimates are heuristic guides—not live grocery prices or clinical allergy certifications.
   - Local saved recipes, bundled Filipino recipes, cooking mode, timers, and user preferences work completely offline; AI Food Scanning, AI Recipe Generation, AI Chat, YouTube search, and AI safety report submission require internet connectivity.
4. **Non-Blocking Android Lint Warnings:**
   - `:app:lintDebug` reports `0` errors and `31` non-blocking warnings (primarily `GradleDependency` version-update hints, 2 `MonochromeLauncherIcon` optional themed-icon hints, and 1 `DataExtractionRules` API-31+ supplemental backup rule notice alongside `android:allowBackup="false"`). None block release bundling or Google Play submission.
5. **Play Store Profile Screenshot Privacy Note:**
   - `store-assets/screenshots/08_profile.png` (and the small top-right avatar on `01_home.png` / `02_scan.png`) currently reflects the local test device's nickname (`Angkol`) and personal avatar photo. Before uploading screenshots to the public Google Play Store, swap to a generic demo nickname/avatar if you prefer not to show a personal photo publicly.
