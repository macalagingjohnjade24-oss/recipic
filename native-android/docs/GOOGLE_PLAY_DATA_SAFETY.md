# Recipic — Google Play Data Safety, Content Rating & Policy Compliance Guide

This document maps Recipic's **actual implemented code behavior** (`native-android/` + `backend/`) directly to the Google Play Console **Data Safety** form, **AI-Generated Content** policy, **Target Audience**, and **IARC Content Rating** questionnaires.

---

## 1. Code-Grounded Data Collection & Handling Audit

| Data Type | Collected by App / Sent Off Device? | Ephemeral Processing? | Shared with Third Parties? | Purpose | Code Reference |
|---|---|---|---|---|---|
| **Photos (Food photos for scanning)** | **Yes** — only when user taps **Analyze Food** | **Yes** (processed transiently in backend memory and forwarded to Google Gemini API; not stored on backend disk/DB) | Processed by Google Gemini API as AI service provider | App functionality (AI dish recognition) | `ScanRepository.kt`, `apiController.ts` (`POST /api/food/recognize`) |
| **User Profile Photo (Avatar)** | **No** — stored locally on device only | N/A | **No** | Local personalization only | `UserPreferencesRepository.kt` |
| **Other User-Generated Content (Chat prompts, dish names, optional AI safety reports)** | **Yes** — chat questions/history & dish queries sent transiently to Gemini/YouTube/Wikimedia; optional AI safety reports persisted in backend JSONL without PII | Chat/recipe prompts: **Yes** (transient). AI safety reports: **No** (stored until reviewed/deleted, no PII) | Chat/recipe prompts processed by Google Gemini API; dish queries sent to YouTube Data API v3 & Wikimedia Commons API; safety reports NOT shared | App functionality; Fraud prevention, security, and compliance (AI safety review) | `ChatRepository.kt`, `RecipeRepository.kt`, `AiContentReportRepository.kt`, `reportService.ts` |
| **Cooking Preferences & Allergies (Optional nickname, experience, dietary prefs, allergies, language)** | **Yes** — sent transiently with AI Recipe / Chat requests when user invokes AI features | **Yes** (not persisted on backend) | Processed by Google Gemini API as AI service provider | App functionality & Personalization | `ChatRepository.kt`, `RecipeRepository.kt` |
| **Personal Info (Real name, email, phone, address, account ID)** | **No** — Recipic has no login or user accounts | N/A | **No** | N/A | No auth SDK or account table |
| **Location (Approximate or Precise)** | **No** | N/A | **No** | N/A | Zero location permissions in `AndroidManifest.xml` |
| **Financial / Payment Info** | **No** | N/A | **No** | N/A | No billing/IAP SDK |
| **Contacts, Calendar, SMS, Call Logs, Audio/Mic** | **No** | N/A | **No** | N/A | Zero permissions in `AndroidManifest.xml` |
| **Device or Other IDs / Advertising ID** | **No** — Recipic collects no AAID, IMEI, or analytics device ID (Note: YouTube embedded WebView communicates directly with Google/YouTube when a user opens the video player) | N/A | Refer to Google/YouTube policy for embedded player | N/A | `VideoPlayerScreen.kt` |
| **Crash Logs / Diagnostics / Analytics SDKs** | **No** — no Firebase Analytics, Crashlytics, or third-party trackers installed | N/A | **No** | N/A | `app/build.gradle.kts` |

---

## 2. Recommended Google Play Console Data Safety Form Answers

1. **Does your app collect or share any of the required user data types?**  
   - **Yes** (because user-submitted food photos, cooking prompts/preferences, and optional AI content safety reports leave the device to Recipic's backend / Gemini API).
2. **Is all of the user data collected by your app encrypted in transit?**  
   - **Yes** — release builds strictly enforce HTTPS (`cleartextTrafficPermitted="false"` in `network_security_config.xml` and Gradle rejects non-HTTPS `RECIPIC_RELEASE_API_BASE_URL`).
3. **Do you provide a way for users to request that their data is deleted?**  
   - **Account deletion:** Recipic does **not** allow users to create accounts (`No account creation`).  
   - **Other data deletion:** Provide the hosted Privacy Policy URL explaining in-app deletion controls (Clear Scan History, Reset Preferences, Delete Saved Recipes, Clear/Delete Chat Conversations, uninstall) and email deletion by `reportId` for optional AI safety reports.
4. **Data Types to Declare in Play Console:**
   - **Photos and videos -> Photos:** Collected (`Yes`), Shared (`No` — Google Gemini is a service provider processing transiently; verify Play's latest service-provider guidance during submission), Processed ephemerally (`Yes`), User choice (`Optional — only when user scans food`), Purpose (`App functionality`).
   - **App activity / Messages -> Other user-generated content (or Other in-app search history):** Collected (`Yes` — AI chat prompts, dish search queries, optional AI safety reports), Optional (`Yes`), Purpose (`App functionality`, `Fraud prevention, security, and compliance`).
5. **Advertising & Tracking:**
   - **Contains ads:** **No** (no ad SDKs present).
   - **Uses Advertising ID:** **No**.

---

## 3. Google Play AI-Generated Content Policy Compliance

Google Play's Generative AI policy requires user-facing safeguards for apps powered by generative AI (Google Gemini):

| Policy Requirement | Recipic Implementation Status | Code Evidence |
|---|---|---|
| **In-app reporting / flagging without leaving the app** | **Implemented & verified** | Subtle **Report** action on every AI Chat assistant reply (`ChatScreen.kt`) and **Report AI-generated recipe** row on AI-generated recipes (`RecipeDetailScreen.kt`) opening `RecipicAiReportDialog.kt` -> `POST /api/reports/ai-content` (durable backend JSONL storage + reference ID receipt). |
| **Allergy & food-safety disclaimers** | **Implemented** | Prominent `AllergySafetyValidator` warnings on recipes & chat cards, dedicated `ProfileAiDisclaimerScreen.kt`, strengthened backend food-safety & raw-meat temperature system instructions in `geminiService.ts`. |
| **Prevention of harmful / unsafe outputs** | **Implemented** | System prompt guardrails in `geminiService.ts` refuse dangerous/harmful/non-food instructions, warn against spoiled ingredients, and resist prompt injection. |
| **No deceptive claims of accuracy** | **Implemented** | Qualitative confidence labels only (no invented numeric percentages), explicit "Approximate estimate only" labels on PHP costs, mandatory user dish confirmation before recipe generation. |

---

## 4. Target Audience, Permissions & IARC Content Rating Draft

- **Target Age Group:** `13+` / General Audience (do **not** select "Under 13" / Families unless you complete Google Play Families compliance and remove external YouTube links).
- **App Category:** `Food & Drink`
- **Contains Ads:** `No`
- **In-App Purchases:** `No`
- **Permissions Declaration (`AndroidManifest.xml`):**
  - `android.permission.INTERNET` — standard network permission (no special Play Console declaration required).
  - `android.permission.CAMERA` (`android.hardware.camera`, `required="false"`) — runtime-requested solely for food scanning.
  - **No** `READ_MEDIA_IMAGES`, `READ_MEDIA_VIDEO`, `MANAGE_EXTERNAL_STORAGE`, `ACCESS_FINE_LOCATION`, or background services -> clean, minimal Play Console permission review.
- **IARC Content Rating Questionnaire Guidance:**
  - Violence / Fear / Sexual Content / Gambling / Profanity / Controlled Substances: **No**
  - User-to-user social interaction (chat with other humans): **No** (AI assistant only; private local threads)
  - Shares user location: **No**
  - Digital purchases: **No**
  - Unrestricted web browsing: **No** (WebView strictly restricted to `https://www.youtube.com/embed/{videoId}` with top-frame navigation lock; external YouTube/Privacy links open device browser/app).
  - Expected IARC Rating: **Everyone / PEGI 3** (or **Parental Guidance / Teen** if IARC flags generative AI interaction — answer the AI/online content prompt truthfully in Play Console).
