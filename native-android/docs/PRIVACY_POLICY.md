# Recipic — Privacy Policy

- **Application:** Recipic (Native Android Application, Package ID `com.recipic.app`)
- **Publisher / Developer:** John Jade L. Macalaging
- **Privacy & Support Email:** macalagingjohnjade24@gmail.com
- **Hosted Public URL:** `[PENDING_STEP_2: Insert Live HTTPS URL after deploying backend /privacy]`
- **Effective Date:** December 13, 2026

> Deployable HTML version: `native-android/public-web/privacy-policy.html` (also served at `GET /privacy` by the Recipic Express backend once deployed over HTTPS).

---

## 1. Overview & No-Account Design

Recipic is a Filipino-first, beginner-friendly cooking companion built natively for Android. Recipic does **not** require user registration, login, email verification, phone numbers, or payment credentials. Recipic does **not** serve third-party advertisements, does **not** embed third-party ad networks or analytics trackers, and does **not** sell user data.

---

## 2. Information Stored Locally on Your Device

All personal cooking preferences and personal cooking records are stored locally on your Android device in app-private Room SQLite storage (`recipic_database`) and app-private file storage (`filesDir/recipic_scans/`):

| Local Data Category | Examples | Leaves Device? |
|---|---|---|
| Profile details | Optional nickname, optional profile photo URI | Profile photo NEVER leaves the device; nickname is sent only inside optional AI Chat personalization context if entered |
| Cooking preferences | Cooking experience, dietary preferences, food allergies/restrictions, default servings, language (`en`/`tl`/`ceb`), appearance theme, notification/sound toggles | Cooking context fields are sent transiently over HTTPS only when you trigger Recipe Generation or AI Chat |
| Saved recipes & timer | Saved recipes, applied pantry swaps, adjusted servings, cooking timer state | Stays locally on device |
| Scan history | Confirmed dish names, visible ingredients, app-private copy of scanned food photo | Stays locally on device (food photo is sent once transiently when you tap **Analyze Food**) |
| AI chat conversations | Chat threads, messages, cached Wikimedia/Pixabay food photo attribution metadata | Recent turns (up to 12) are sent transiently to Gemini only when you send a follow-up message in that thread |

---

## 3. Information Processed Over HTTPS by Recipic's Backend & Third-Party Services

When you actively use online AI or discovery features, Recipic communicates exclusively over HTTPS (enforced in release builds via `network_security_config.xml`) with Recipic's Express backend:

1. **AI Food Scanning (`POST /api/food/recognize`):** Sends a locally resized food image (JPEG/PNG/WebP, max 5 MB) and your selected language code to the Recipic backend, which forwards the image to **Google Gemini API** (`gemini-3.5-flash-lite`) to identify the dish and visible ingredients. The Recipic backend processes images strictly in memory and does **not** store uploaded user food photos on disk or in a database.
2. **AI Recipe Generation (`POST /api/recipe/generate`):** Sends the confirmed dish name, target servings, cooking experience, dietary preferences, allergies, visible ingredient hints, and language code to Google Gemini via the Recipic backend to build a structured recipe.
3. **AI Cooking Assistant (`POST /api/chat`):** Sends your cooking question, up to 12 recent turns of the active conversation, optional nickname, cooking preferences, allergies, language, and optional currently open recipe summary to Google Gemini via the Recipic backend.
4. **YouTube Cooking Videos (`GET /api/videos/search` & In-App Embedded Player):** Sends dish names or cooking search queries to **YouTube Data API v3** via the Recipic backend (short-lived 10-minute server cache of public video metadata). When you play a video inside Recipic or tap **Watch on YouTube**, the official YouTube Embedded IFrame Player (`https://www.youtube.com/embed/{videoId}`) or external YouTube app/browser connects directly to YouTube/Google under the [Google Privacy Policy](https://policies.google.com/privacy) and [YouTube Terms of Service](https://www.youtube.com/t/terms).
5. **Online Recipe Photo Discovery (`GET /api/images/recipe`):** Sends recommended dish names and category/ingredient keywords to **Wikimedia Commons API** (and optionally **Pixabay API** when configured server-side) to fetch licensed public food photographs with creator attribution.
6. **Optional In-App AI Content Safety Reports (`POST /api/reports/ai-content`):** If you choose to tap **Report** on an AI chat message or AI-generated recipe, Recipic submits only: content type (`chat_message` or `generated_recipe`), safety category, brief AI output excerpt (max 500 characters), optional user note (max 500 characters), dish name (if applicable), language code, and app version. User nicknames, IP addresses, and Android device identifiers are **excluded** from stored report records.

---

## 4. Android Permissions Used

- **`android.permission.CAMERA` (Optional):** Requested at runtime only when you choose **Take a Photo** inside Scan. You can deny this permission and still choose photos via the Android system Photo Picker or browse local recipes.
- **`android.permission.INTERNET`:** Required for HTTPS communication with the Recipic backend and the official YouTube embedded player.
- **Gallery Selection (Android Photo Picker):** Uses `ActivityResultContracts.PickVisualMedia`, granting Recipic access solely to the specific photo you select without requesting broad media storage permissions (`READ_MEDIA_IMAGES` / `READ_EXTERNAL_STORAGE` are not requested).

---

## 5. Data Retention & Deletion Controls

- **Delete Local Data Inside Recipic:**
  - *Profile -> Clear Scan History* removes scan history entries and unreferenced scan images.
  - *Profile -> Reset App Preferences* restores profile/cooking settings to defaults.
  - *My Recipes* allows deleting individual saved recipes.
  - *AI Chat -> Menu* allows clearing or deleting conversations.
- **Erase All On-Device Data:** Uninstalling Recipic or clearing Android App Storage permanently deletes the local Room database and all app-private scan photos.
- **Delete a Submitted AI Content Safety Report:** Email your report reference ID (e.g., `rpt_...`) to `macalagingjohnjade24@gmail.com` to request deletion from the backend safety review log.

---

## 6. Children's Privacy

Recipic is intended for general home-cooking audiences and is not directed to children under 13 (or the applicable digital age of consent in your jurisdiction). Recipic does not offer user accounts and does not knowingly collect personal data from children.

---

## 7. Security Safeguards

- Production Android release builds forbid cleartext HTTP traffic (`cleartextTrafficPermitted="false"`) and require HTTPS.
- All third-party API credentials (`GEMINI_API_KEY`, `YOUTUBE_API_KEY`, optional `PIXABAY_API_KEY`) live strictly on the backend server and are never compiled into the Android APK/AAB.
- `android:allowBackup="false"` prevents unencrypted ADB cloud backups of local app storage.

---

## 8. Contact & Policy Updates

Material changes to this Privacy Policy will be reflected by updating the effective date above and publishing the revised policy at the hosted URL.

**Publisher / Privacy Contact:**  
John Jade L. Macalaging  
macalagingjohnjade24@gmail.com
