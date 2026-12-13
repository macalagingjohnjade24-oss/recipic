# Recipic — 5–7 Minute Live Device Demo & Oral Defense Cheat Sheet

## Pre-Defense 2-Minute Checklist (Do This Before Your Turn!)
1. **Wake Render Free Tier:** Open `https://recipic-kzn4.onrender.com/api/health` on your phone browser — confirm it returns `{"ok":true,"geminiConfigured":true,"youtubeConfigured":true,...}` so your demo has zero cold-start delay!
2. **Test Both Connections:** Verify your phone has stable Wi-Fi or Mobile Data (no laptop server needed!).
3. **Prepare 1 Clear Food Photo** in your gallery (e.g., Chicken Adobo or Sinigang) AND optionally a real food plate if available for CameraX live scan.

---

## 3–4 Minute Live Device Walkthrough Script

| Time | Screen / Action | What to Point Out to Your Instructor |
|---|---|---|
| **0:00 – 0:40** | **Home Dashboard** | Point out exact Figma design fidelity, personalized greeting, category filter chips, Featured/Popular Filipino dishes, Light/Dark & EN/TL/CEB support, and floating 5-tab thumb-zone navigation. |
| **0:40 – 1:40** | **Track B: AI Food Scan** (`Scan` tab → CameraX or Photo Picker → Preview → Analyze) | Show CameraX viewfinder (flash/lens toggle) or privacy-preserving Android Photo Picker (no storage permission needed). Explain local EXIF fix & resize before Base64 HTTPS upload. Show structured Gemini Vision result card (dish name, qualitative confidence, visible ingredients, alternatives, manual correction option) + saved Scan History. |
| **1:40 – 2:30** | **Track C: Embedded AI Recipe + Cooking Mode** (Confirm Dish → Generate Recipe → Recipe Details → Servings/Cost/Substitutions → Cooking Mode & Timer) | Show structured JSON recipe rendered into native Compose cards (ingredients checklist, dynamic serving math, allergy-filtered pantry swaps, approximate PHP cost guide, step-by-step Cooking Mode with persistent wall-clock timer). |
| **2:30 – 3:15** | **Track A: AI Cooking Assistant & YouTube Videos** (`AI Chat` tab → Ask question + follow-up → Recipe/Video card) | Show multi-turn conversation memory using your profile preferences & allergies, real dish photography with Wikimedia attribution, in-app **Report** safety dialog, and real YouTube cooking tutorials playing inside the restricted YouTube IFrame WebView. |
| **3:15 – 3:45** | **Offline Persistence & Profile** (Close & reopen app → `My Recipes` / `Profile`) | Show Room SQLite persistence across app restarts (saved recipes, scan history, chats, preferences) + toggle Dark Mode or Tagalog/Cebuano live. |

---

## Likely Instructor Q&A & Exact Technical Answers

1. **"How do you protect your Gemini and YouTube API keys?"**
   - *"Zero API keys exist in GitHub or inside `Macalaging_Recipic.apk`. Instead of compiling keys into `BuildConfig`, the Android app calls our Express + TypeScript backend hosted over HTTPS on Render (`https://recipic-kzn4.onrender.com`). `GEMINI_API_KEY` and `YOUTUBE_API_KEY` stay strictly in Render's server environment variables, and our release build enforces `cleartextTrafficPermitted="false"` plus rate limits and concurrency caps."*

2. **"How do you prevent Gemini from breaking your UI with unformatted markdown?"**
   - *"We instruct Gemini with `responseMimeType: "application/json"` and strict schemas for Food Recognition, Recipe Generation, and Chat, then validate every response with Zod on the backend and Kotlinx Serialization on Android. Invalid or partial responses fail gracefully into typed error states with Retry rather than crashing."*

3. **"How does local persistence work?"**
   - *"We use Room SQLite (`RecipicDatabase`, schema v4 with non-destructive migrations `MIGRATION_1_2` through `MIGRATION_3_4`) observed via Kotlin `Flow` and `StateFlow` in ViewModels. Onboarding state, user preferences, saved recipes, scan history, chat conversations, image cache, and cooking timers all survive force-stop restarts."*

4. **"How do you handle allergies, food safety, and offline / error states?"**
   - *"We combine backend food-safety system instructions with client-side `AllergySafetyValidator` warnings that flag conflicting ingredients and block unsafe substitutions. Every network screen has loading, empty, timeout, rate-limit, non-food, unclear-image, and offline error cards with Retry—never faking live AI responses. We also built an in-app AI safety reporting flow (`POST /api/reports/ai-content`)."*

5. **"What real bugs did you catch and fix during device testing?"**
   - Mention 2–3 concrete ones from `AI_LOG.md`: Cooking Mode `Next Step` button overflow fix, migrating from retired `gemini-2.5-flash` / zero-quota `gemini-4-neon` to `gemini-3.5-flash-lite`, rebuilding Profile screens to match Figma Section 10 pixel-for-pixel, and fixing Render's build command (`npm install --include=dev && npm run build`).
