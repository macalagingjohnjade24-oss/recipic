# Recipic — Version 1.0.0 Public Release Notes

- **Version Name:** `1.0.0`
- **Version Code:** `1`
- **Android Package:** `com.recipic.app`
- **Minimum Android Version:** Android 8.0 (API 26)
- **Target Android Version:** Android 16 (API 36)

---

## What's Included in v1.0.0

### Core Features
- **Zero-Account Onboarding & Personalization:** Start cooking immediately with customizable nickname, optional local profile photo, cooking experience, dietary preferences, food allergies/restrictions, default servings, appearance (Light / Dark / System), and language (**English**, **Tagalog**, **Cebuano**).
- **Home Dashboard & Discovery:** Personalized greeting, dish & ingredient search, category filters, featured recipes, popular recipes, and recently scanned dishes.
- **AI Food Scanning (CameraX + Android Photo Picker):** Take a photo with flash/lens controls or pick a photo privately via the Android system Photo Picker, identify dishes via Google Gemini, review alternatives or manually correct the dish, and save scans locally.
- **AI Recipe Generation & Kitchen Tools:** Generate structured beginner-friendly recipes tailored to your profile, scale ingredient quantities for any table size (`1–20` servings), apply allergy-filtered Filipino pantry substitutions, view approximate PHP cost breakdowns, and check off ingredients.
- **Guided Cooking Mode & Live Timer:** Step-by-step cooking screen with per-step ingredient reminders and a persistent wall-clock cooking timer.
- **Context-Aware AI Cooking Assistant:** Multi-turn Gemini chat saved locally in Room SQLite with recipe-aware prompts, dish recommendations paired with licensed Wikimedia Commons / Pixabay photographs and attribution, and verified YouTube tutorial suggestions.
- **In-App YouTube Cooking Videos:** Browse real YouTube cooking tutorials and watch inside Recipic via the official YouTube Embedded Player or open directly in the YouTube app.
- **My Recipes & Scan History:** Offline-ready saved recipe library, scan history management, and clean Figma-aligned Profile & Preferences screens.

### Public Release Hardening & Compliance (v1.0.0)
- Upgraded native build target to **Android 16 (API 36)** with enforced edge-to-edge system bar insets and large-screen adaptability.
- Added **Google Play–compliant in-app AI content safety reporting** on AI Chat messages and AI-generated recipes backed by `POST /api/reports/ai-content`.
- Hardened the Express AI backend with reverse-proxy IP awareness, security response headers, layered per-IP rate limits, in-flight AI concurrency caps, daily global AI request budget guards, and graceful shutdown.
- Enabled full **R8 code minification and resource shrinking** for release `.aab` and `.apk` builds while enforcing HTTPS-only networking and zero embedded API credentials.

---

## Short Google Play "What's New" Blurb (<= 500 chars)

```text
Welcome to Recipic 1.0!
• Snap or pick a food photo to identify dishes with AI
• Generate beginner-friendly Filipino & everyday recipes with serving scaling, pantry swaps, and approximate PHP budget guides
• Cook step by step with built-in timers and watch real YouTube tutorials in-app
• Ask the AI Cooking Assistant questions anytime in English, Tagalog, or Cebuano
• Save recipes offline with full Light & Dark mode support
```
