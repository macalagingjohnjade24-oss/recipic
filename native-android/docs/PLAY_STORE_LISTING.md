# Recipic — Google Play Store Listing Copy & Store Assets

All copy below accurately describes **implemented Recipic features only** (no fabricated capabilities, no fake ratings or awards, no misleading allergy or pricing promises).

---

## 1. Store Listing Metadata

- **App Name (<= 30 chars):** `Recipic` *(7 characters)*
- **Alternative Subtitle-Style Title (<= 30 chars):** `Recipic: AI Recipe & Food Scan` *(30 characters)*
- **Category:** `Food & Drink`
- **Tags / Keywords:** `Cooking`, `Recipes`, `Filipino Food`, `AI Cooking Assistant`, `Kitchen Timer`
- **Default Language:** `English (United States)` (`en-US`)
- **Additional In-App Supported Languages:** Tagalog / Filipino (`tl`), Cebuano / Bisaya (`ceb`)
- **Developer / Publisher Name:** `John Jade L. Macalaging`
- **Support Contact Email:** `macalagingjohnjade24@gmail.com`
- **Website (Optional):** Leave blank or insert your live backend/web URL
- **Privacy Policy URL (Required):** `[PENDING_STEP_2: https://<your-deployed-backend>/privacy]`

---

## 2. Short Description (<= 80 characters)

- **English (78 chars):**  
  `Snap a food photo to identify dishes, cook step by step, and save recipes.`
- **Tagalog / Filipino (77 chars):**  
  `Kumuha ng larawan ng pagkain para matukoy ang ulam at matutong magluto.`
- **Cebuano / Bisaya (78 chars):**  
  `Pagkuha og litrato sa pagkaon aron mailhan ang sud-an ug makakat-on pagluto.`

---

## 3. Full Description (English, Play Store Ready)

```text
Discover food. Learn to cook.

Recipic is a Filipino-first, beginner-friendly cooking companion built natively for Android. Take a photo of a dish, confirm what's on your plate, generate clear step-by-step recipes, and cook with confidence—no account or sign-up required.

KEY FEATURES

• AI Food Scanning (Camera & Gallery)
Snap a dish with your camera or choose a photo from your phone using the privacy-friendly Android Photo Picker. Recipic identifies Filipino and everyday international dishes, shows visible ingredients and alternative matches, and lets you confirm or manually correct the dish before generating a recipe.

• Beginner-Friendly AI Recipe Generation
Turn confirmed scans or AI recommendations into complete, easy-to-follow recipes tailored to your cooking experience, serving size, dietary preferences, allergies, and preferred language.

• Smart Kitchen Tools
- Adjust Servings: Dynamically scale ingredient quantities and approximate cost estimates for your table.
- Pantry Substitutions: Explore practical local swaps with allergy safety filtering.
- Approximate Budget Breakdown: View rough estimated costs in Philippine pesos (PHP) to help plan home-cooked meals (estimates only, not live store prices).
- Interactive Ingredient Checklist: Check off ingredients as you prep.

• Guided Cooking Mode & Built-In Timer
Follow one clear step at a time with ingredient reminders and a built-in cooking timer that stays accurate even when you switch screens.

• AI Cooking Assistant
Ask questions about ingredients, pantry swaps, cooking techniques, or the recipe you're viewing. Continue multi-turn conversations saved locally on your device, explore dish recommendations with real food photography, and report any unsafe AI output directly inside the app.

• YouTube Cooking Videos
Browse verified YouTube cooking tutorials for your dish and watch inside Recipic using the official embedded YouTube player or open directly on YouTube.

• Offline-Ready Collection & Local Privacy
Your saved recipes, scan history, preferences, and chat threads stay stored locally on your Android device. Switch anytime between Light Mode, Dark Mode, or System appearance, and use Recipic in English, Tagalog, or Cebuano.

IMPORTANT SAFETY NOTICE
AI dish recognition, recipes, allergen notes, and PHP cost estimates are helpful guides and may occasionally be inaccurate. Always inspect product labels for food allergies and follow safe food-handling and cooking temperature practices.
```

---

## 4. Graphic & Screenshot Assets (`native-android/store-assets/`)

| Asset | Required Google Play Spec | File Path | Status |
|---|---|---|---|
| **App Icon** | `512 × 512 px`, 32-bit PNG, <= 1 MB | `native-android/store-assets/ic_play_store_512.png` | Generated & visually verified (`512×512`, 32-bit ARGB, 9.3 KB) |
| **Feature Graphic** | `1024 × 500 px`, 24-bit PNG / JPEG (no alpha), <= 1 MB | `native-android/store-assets/feature_graphic_1024x500.png` | Generated & visually verified (`1024×500`, 24-bit RGB, 761 KB) |
| **Phone Screenshots** | 2–8 clean screenshots (`16:9` / `9:16`, 320–3840 px) | `native-android/store-assets/screenshots/` (`01_home.png` – `08_profile.png`) | **8 verified `1080×2408` PNGs captured from Samsung Galaxy A14** (`01_home.png`, `02_scan.png`, `03_recipe_detail.png`, `04_cooking_mode.png`, `05_ai_chat.png`, `06_cooking_videos.png`, `07_my_recipes.png`, `08_profile.png`). *Note: `01_home.png`, `02_scan.png`, and `08_profile.png` currently display the local device's profile nickname/avatar — optionally recapture with a generic demo profile before publishing.* |
