# Recipic Backend API Documentation

All external AI, YouTube, and image-search API calls are routed through the Express + TypeScript backend (`D:\ReciPic\resipic\backend`) so that no API credentials are ever embedded inside the Android APK.

- **Local Development Base URL:** `http://192.168.254.161:4000` (configurable via `RECIPIC_DEBUG_API_BASE_URL`)
- **Release Base URL Requirement:** Must be a deployed `https://` URL configured via `RECIPIC_RELEASE_API_BASE_URL` (cleartext HTTP is prohibited in release builds).
- **Content-Type:** `application/json` (max body size: `12mb`)
- **Standard Error Shape:**
  ```json
  {
    "code": "VALIDATION_ERROR | AI_NOT_CONFIGURED | YOUTUBE_NOT_CONFIGURED | YOUTUBE_QUOTA_EXCEEDED | RATE_LIMITED | TIMEOUT | INVALID_RESPONSE | NOT_FOUND | SERVER_ERROR",
    "error": "Human-readable safe error message (never exposes secrets or stack traces)"
  }
  ```

---

## 1. `GET /api/health`
**Purpose:** Reports backend liveness and server-side integration configuration flags (boolean only, zero secrets).

- **Authentication / Server Env:** None required for health probe.
- **200 OK Response:**
  ```json
  {
    "ok": true,
    "service": "recipic-backend",
    "geminiConfigured": true,
    "youtubeConfigured": true,
    "pixabayConfigured": false,
    "wikimediaFallbackAvailable": true,
    "timestamp": "2026-12-13T07:23:42.144Z"
  }
  ```

---

## 2. `POST /api/food/recognize`
**Purpose:** Analyzes a preprocessed food photograph using Gemini (`GEMINI_MODEL`) and classifies it as an identified dish, non-food image, or unclear image.

- **Server Configuration Required:** `GEMINI_API_KEY` (returns `503` / `AI_NOT_CONFIGURED` if unset).
- **Request Body:**
  | Field | Type | Constraints |
  |---|---|---|
  | `imageBase64` | `string` | Required; base64 string (100 to 7,500,000 chars; decoded size 128 B – 5 MB) |
  | `mimeType` | `string` | Required; one of `"image/jpeg"`, `"image/png"`, `"image/webp"` |
  | `language` | `string` | Optional; `"en"` (default), `"tl"`, or `"ceb"` |
- **200 OK Response:**
  ```json
  {
    "status": "identified",
    "isFood": true,
    "imageQuality": "clear",
    "dishName": "Chicken Adobo",
    "description": "Savory Filipino braised chicken simmered in soy sauce, vinegar, and garlic.",
    "category": "Filipino Ulam",
    "visibleIngredients": ["Chicken", "Garlic", "Bay leaves", "Soy sauce glaze"],
    "alternatives": [{ "dishName": "Pork Adobo", "reason": "Similar dark braised sauce" }],
    "alternativeNames": ["Adobong Manok"],
    "confidenceLabel": "Likely match",
    "needsConfirmation": true,
    "uncertaintyNote": ""
  }
  ```
  `status` is `"identified"`, `"non_food"`, or `"unclear"`.
- **Error Responses:** `400 VALIDATION_ERROR` (unsupported MIME, oversized/corrupt payload, malformed JSON), `429 RATE_LIMITED`, `503 AI_NOT_CONFIGURED`, `504 TIMEOUT`, `500/502 SERVER_ERROR`.

---

## 3. `POST /api/recipe/generate`
**Purpose:** Generates a structured, personalized recipe tailored to servings, skill level, dietary preferences, allergies, and language (`GEMINI_MODEL`).

- **Server Configuration Required:** `GEMINI_API_KEY`.
- **Request Body:**
  | Field | Type | Constraints |
  |---|---|---|
  | `dishName` | `string` | Required; 1–120 chars |
  | `recognitionDescription` | `string` | Optional; <= 600 chars |
  | `servings` | `integer` | Optional; 1–20 (default `4`) |
  | `cookingExperience` | `string` | Optional; `"Beginner"` (default), `"Intermediate"`, `"Experienced"` |
  | `dietaryPreferences` | `string[]` | Optional; default `[]` |
  | `allergies` | `string[]` | Optional; default `[]` |
  | `language` | `string` | Optional; `"en"` (default), `"tl"`, `"ceb"` |
  | `visibleIngredients` | `string[]` | Optional; default `[]` |
- **200 OK Response:**
  ```json
  {
    "recipe": {
      "dishName": "Chicken Adobo",
      "description": "...",
      "category": "Filipino Ulam",
      "difficulty": "Intermediate",
      "preparationTime": 10,
      "cookingTime": 35,
      "totalTime": 45,
      "servings": 4,
      "estimatedCostPHP": 265,
      "ingredients": [
        { "id": "ing-1", "name": "Chicken thighs", "quantity": 1, "unit": "kg", "optional": false, "estimatedCostPHP": 210, "unitPriceNote": "approx. ₱210/kg" }
      ],
      "instructions": [
        { "step": 1, "title": "Marinate chicken", "description": "...", "durationMinutes": 15, "tip": "..." }
      ],
      "substitutions": [
        { "original": "Cane vinegar", "substitute": "Calamansi juice", "explanation": "...", "flavorNote": "...", "quantityGuidance": "1:1" }
      ],
      "tips": ["..."],
      "allergens": ["Soy"]
    }
  }
  ```
- **Error Responses:** `400 VALIDATION_ERROR`, `429 RATE_LIMITED`, `503 AI_NOT_CONFIGURED`, `504 TIMEOUT`, `502 INVALID_RESPONSE`.

---

## 4. `POST /api/chat`
**Purpose:** Context-aware multi-turn AI Cooking Assistant (`GEMINI_CHAT_MODEL`) supporting active recipe context, dietary/allergy guidance, multi-dish recommendations, and video tutorial suggestions.

- **Server Configuration Required:** `GEMINI_API_KEY`.
- **Request Body:**
  | Field | Type | Constraints |
  |---|---|---|
  | `message` | `string` | Required; 1–2000 chars |
  | `history` | `Array<{ role: "user" \| "assistant", content: string }>` | Optional; max 20 turns, each content <= 4000 chars |
  | `context` | `object` | Optional: `nickname`, `cookingExperience`, `dietaryPreferences`, `allergies`, `language`, `defaultServings`, `currentRecipe` (`{ dishName, servings, category?, ingredients }`) |
- **200 OK Response:**
  ```json
  {
    "reply": "Assistant cooking answer...",
    "recommendedRecipe": {
      "dishName": "Classic Chicken Adobo",
      "description": "...",
      "category": "Filipino Ulam",
      "difficulty": "Beginner",
      "prepTime": 10,
      "cookTime": 35,
      "servings": 4,
      "estimatedCostPHP": 220,
      "ingredientPreview": ["Chicken", "Soy sauce", "Vinegar"],
      "allergens": ["Soy"]
    },
    "recommendedRecipes": [ /* up to 4 distinct dishes; recommendedRecipe mirrors recommendedRecipes[0] ?? null for Expo compatibility */ ],
    "videoSuggestion": {
      "dishName": "Chicken Adobo",
      "query": "Chicken Adobo cooking tutorial"
    }
  }
  ```
- **Error Responses:** `400 VALIDATION_ERROR`, `429 RATE_LIMITED`, `503 AI_NOT_CONFIGURED`, `504 TIMEOUT`.

---

## 5. `GET /api/videos/search` (alias: `GET /api/videos`)
**Purpose:** Searches real YouTube cooking tutorials via YouTube Data API v3. Rate-limited to 25 requests/minute per client.

- **Server Configuration Required:** `YOUTUBE_API_KEY`.
- **Query Parameters:**
  | Param | Type | Constraints |
  |---|---|---|
  | `q` | `string` | Optional (at least one of `q` or `dish` required); <= 120 chars |
  | `dish` | `string` | Optional; <= 120 chars |
  | `maxResults` | `integer` | Optional; 1–10 (default `6`) |
  | `language` | `string` | Optional; `"en"` (default), `"tl"`, `"ceb"` |
- **200 OK Response:**
  ```json
  {
    "query": "Chicken Adobo cooking tutorial",
    "dish": "Chicken Adobo",
    "searchUrl": "https://www.youtube.com/results?search_query=Chicken+Adobo+cooking+tutorial",
    "apiConfigured": true,
    "cached": false,
    "videos": [
      {
        "videoId": "e0Yjljw2awA",
        "title": "How to Cook Dry Chicken Adobo | ...",
        "description": "...",
        "channelName": "WAIS NA NANAY",
        "thumbnailUrl": "https://i.ytimg.com/vi/e0Yjljw2awA/hqdefault.jpg",
        "duration": "4:37",
        "publishedAt": "2023-...",
        "embeddable": true,
        "ageRestricted": false,
        "url": "https://www.youtube.com/watch?v=e0Yjljw2awA"
      }
    ]
  }
  ```
- **Error Responses:** `400 VALIDATION_ERROR`, `429 RATE_LIMITED` / `YOUTUBE_QUOTA_EXCEEDED`, `503 YOUTUBE_NOT_CONFIGURED`, `504 TIMEOUT`.

---

## 6. `GET /api/images/recipe` (and `GET /api/images/cache/:filename`)
**Purpose:** Finds a verified dish-specific online food photograph using Pixabay (when `PIXABAY_API_KEY` is configured) or the documented Wikimedia Commons API fallback. Never fabricates matches; returns `image: null` when no trustworthy match exists. Rate-limited to 30 requests/minute per client.

- **Query Parameters:**
  | Param | Type | Constraints |
  |---|---|---|
  | `dish` | `string` | Required; 2–120 chars |
  | `ingredients` | `string` | Optional; comma-separated list (<= 400 chars) |
  | `category` | `string` | Optional; <= 60 chars |
  | `language` | `string` | Optional; `"en"` (default), `"tl"`, `"ceb"` |
- **200 OK Response:**
  ```json
  {
    "success": true,
    "cached": false,
    "providerConfigured": { "pixabay": false, "wikimedia": true },
    "image": {
      "imageUrl": "https://upload.wikimedia.org/...",
      "dishName": "Tinolang Manok",
      "provider": "Wikimedia Commons",
      "photographer": "Joy D. Ganaden",
      "license": "CC BY-SA 4.0",
      "licenseUrl": "https://creativecommons.org/licenses/by-sa/4.0",
      "sourceUrl": "https://commons.wikimedia.org/wiki/File:...",
      "attribution": "Photo by Joy D. Ganaden (CC BY-SA 4.0) via Wikimedia Commons",
      "width": 1200,
      "height": 900
    }
  }
  ```
  When no valid dish match exists, `"image": null` is returned with HTTP `200`.
- **Error Responses:** `400 VALIDATION_ERROR`, `429 RATE_LIMITED`.
