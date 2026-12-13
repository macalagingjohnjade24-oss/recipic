# Recipic Native Android — Database Documentation

Recipic persists all user state locally using **AndroidX Room (SQLite)** inside app-private storage (`databases/recipic.db`).

- **Database Class:** `com.recipic.app.data.local.RecipicDatabase`
- **Current Schema Version:** `4`
- **Exported Schemas:** `app/schemas/com.recipic.app.data.local.RecipicDatabase/{1,2,3,4}.json`
- **Migration Policy:** Strictly **non-destructive additive migrations** (`MIGRATION_1_2`, `MIGRATION_2_3`, `MIGRATION_3_4`). Destructive fallback migrations are **not** enabled.

---

## 1. Entity & Table Reference

### 1.1 `user_profile` (`UserProfileEntity`)
Stores the single local user profile (no account or login required).

| Column | SQL Type | Constraints / Default | Purpose |
|---|---|---|---|
| `id` | `INTEGER` | `PRIMARY KEY` (`1`) | Singleton profile row |
| `nickname` | `TEXT` | `NOT NULL` (`"Alex"`) | Personalized display name |
| `profileImageUri` | `TEXT` | Nullable | Optional local avatar URI |
| `cookingExperience` | `TEXT` | `NOT NULL` (`"Beginner"`) | `"Beginner"`, `"Intermediate"`, or `"Experienced"` |
| `onboardingCompleted` | `INTEGER` | `NOT NULL` (`0`) | Gates first-launch onboarding vs direct Home entry |
| `createdAt` | `TEXT` | `NOT NULL` | ISO-8601 creation timestamp |
| `updatedAt` | `TEXT` | `NOT NULL` | ISO-8601 last update timestamp |

### 1.2 `user_preferences` (`UserPreferencesEntity`)
Stores persisted personalization and app appearance/language choices.

| Column | SQL Type | Constraints / Default | Purpose |
|---|---|---|---|
| `id` | `INTEGER` | `PRIMARY KEY` (`1`) | Singleton preferences row |
| `language` | `TEXT` | `NOT NULL` (`"en"`) | `"en"`, `"tl"`, or `"ceb"` |
| `theme` | `TEXT` | `NOT NULL` (`"system"`) | `"light"`, `"dark"`, or `"system"` |
| `defaultServings` | `INTEGER` | `NOT NULL` (`4`) | Default serving size for recipe generation |
| `dietaryPreferencesJson` | `TEXT` | `NOT NULL` | JSON array of dietary preferences |
| `allergiesJson` | `TEXT` | `NOT NULL` | JSON array of allergens (enforced in AI & substitutions) |
| `notificationsJson` | `TEXT` | `NOT NULL` | Notification toggle settings |
| `soundHapticsJson` | `TEXT` | `NOT NULL` | Sound/haptic toggle settings |

### 1.3 `scan_history` (`ScanHistoryEntity`)
Stores AI food scans and user confirmations/manual corrections using stable scan IDs.

| Column | SQL Type | Constraints / Default | Purpose |
|---|---|---|---|
| `id` | `TEXT` | `PRIMARY KEY` | Stable `scan-{epoch}-{uuid8}` ID preventing duplicate upserts |
| `dishName` | `TEXT` | `NOT NULL` | Confirmed dish name (AI or manually corrected) |
| `recognizedDishName` | `TEXT` | `NOT NULL` (`""`) | Original AI-recognized dish name preserved across manual edits |
| `description` | `TEXT` | `NOT NULL` | Dish summary |
| `category` | `TEXT` | `NOT NULL` | Dish category (e.g., `"Filipino Ulam"`) |
| `visibleIngredientsJson` | `TEXT` | `NOT NULL` (`"[]"`) | JSON list of visible ingredients |
| `source` | `TEXT` | `NOT NULL` (`"ai"`) | `"ai"` or `"manual"` |
| `confirmed` | `INTEGER` | `NOT NULL` (`1`) | Confirmation state |
| `recipeId` | `TEXT` | Nullable | Linked generated recipe ID |
| `imageUri` | `TEXT` | Nullable | App-private `file://` URI inside `filesDir/recipic_scans/` |
| `recipeDataJson` | `TEXT` | Nullable | Cached full `RecipeModel` JSON generated from this scan |
| `scannedAt` | `TEXT` | `NOT NULL` | Original scan timestamp (preserved on updates) |
| `status` | `TEXT` | `NOT NULL` (`"identified"`) | `"identified"` or `"manual"` (non-food/errors never inserted) |
| `confidenceLabel` | `TEXT` | `NOT NULL` (`""`) | Non-fabricated match confidence label |
| `alternativesJson` | `TEXT` | `NOT NULL` (`"[]"`) | JSON list of alternative dish suggestions |
| `updatedAt` | `TEXT` | `NOT NULL` (`""`) | Last modification timestamp |

### 1.4 `saved_recipes` (`SavedRecipeEntity`)
Stores recipes explicitly saved by the user to **My Recipes**.

| Column | SQL Type | Constraints / Default | Purpose |
|---|---|---|---|
| `id` | `TEXT` | `PRIMARY KEY` | Stable recipe ID (deduplicated by `id` and `scanId`) |
| `scanId` | `TEXT` | Nullable | Optional link back to originating `scan_history.id` |
| `dishName` | `TEXT` | `NOT NULL` | Recipe title |
| `description` | `TEXT` | `NOT NULL` | Recipe summary |
| `category` | `TEXT` | `NOT NULL` | Category filter key |
| `recipeDataJson` | `TEXT` | `NOT NULL` | Serialized `RecipeModel` (ingredients, steps, costs, substitutions, attribution) |
| `imageUri` | `TEXT` | Nullable | Local scan photo URI or verified online photo URL |
| `createdAt` | `TEXT` | `NOT NULL` | Initial save timestamp |
| `selectedServings` | `INTEGER` | `NOT NULL` (`4`) | User's adjusted serving count persisted with the recipe |
| `updatedAt` | `TEXT` | `NOT NULL` (`""`) | Last save/update timestamp |

### 1.5 `cooking_timer_state` (`CookingTimerEntity`)
Stores active wall-clock timer state for Cooking Mode so running/paused timers reconstruct accurately after app backgrounding or process death.

| Column | SQL Type | Constraints | Purpose |
|---|---|---|---|
| `id` | `INTEGER` | `PRIMARY KEY` (`1`) | Singleton active cooking timer |
| `recipeId` | `TEXT` | `NOT NULL` | Associated recipe ID |
| `recipeTitle` | `TEXT` | `NOT NULL` | Associated recipe name |
| `stepIndex` | `INTEGER` | `NOT NULL` | Zero-based cooking step index |
| `stepTitle` | `TEXT` | `NOT NULL` | Current step title |
| `totalDurationSec` | `INTEGER` | `NOT NULL` | Step timer total duration |
| `remainingSec` | `INTEGER` | `NOT NULL` | Snapshot remaining seconds |
| `phase` | `TEXT` | `NOT NULL` | `"IDLE"`, `"RUNNING"`, `"PAUSED"`, or `"COMPLETED"` |
| `endTimestampMs` | `INTEGER` | `NOT NULL` | Epoch-millisecond deadline used for wall-clock recalculation |
| `lastUpdatedMs` | `INTEGER` | `NOT NULL` | Snapshot write timestamp |
| `completionAlertShown` | `INTEGER` | `NOT NULL` | Prevents duplicate completion alerts |

### 1.6 `chat_conversations` (`ChatConversationEntity`)
Stores AI Cooking Assistant conversation threads.

| Column | SQL Type | Constraints | Purpose |
|---|---|---|---|
| `id` | `TEXT` | `PRIMARY KEY` | `conv-{epoch}-{uuid8}` conversation identifier |
| `title` | `TEXT` | `NOT NULL` | Conversation title (recipe name or truncated first question) |
| `recipeContextJson` | `TEXT` | Nullable | Serialized `ChatRecipeContext` preserved across restarts |
| `createdAt` | `TEXT` | `NOT NULL` | Creation timestamp |
| `updatedAt` | `TEXT` | `NOT NULL` | Last activity timestamp (used for descending sort) |

### 1.7 `chat_messages` (`ChatMessageEntity`)
Stores ordered user and assistant turns within each conversation.

| Column | SQL Type | Constraints | Purpose |
|---|---|---|---|
| `id` | `TEXT` | `PRIMARY KEY` | `msg-u-...` / `msg-a-...` (reused on retry to prevent duplicates) |
| `conversationId` | `TEXT` | `NOT NULL` | Logical foreign key to `chat_conversations.id` |
| `sender` | `TEXT` | `NOT NULL` | `"user"` or `"assistant"` |
| `message` | `TEXT` | `NOT NULL` | Message body |
| `recommendedRecipeJson` | `TEXT` | Nullable | Primary recommended dish JSON (backward-compatible) |
| `recommendedRecipesJson` | `TEXT` | Nullable | JSON array of up to 4 enriched dish recommendations with online photo attribution |
| `videoSuggestionJson` | `TEXT` | Nullable | AI video search suggestion reference |
| `resolvedVideosJson` | `TEXT` | Nullable | Persisted verified `YouTubeVideoItem` list |
| `createdAt` | `TEXT` | `NOT NULL` | Message timestamp (used for chronological `ASC` sort) |

### 1.8 `online_image_cache` (`OnlineImageCacheEntity`)
Caches verified online dish photo metadata for 24 hours to avoid redundant Wikimedia/Pixabay API calls.

| Column | SQL Type | Constraints | Purpose |
|---|---|---|---|
| `cacheKey` | `TEXT` | `PRIMARY KEY` | Normalized `"{dishName}::{category}"` lowercase key |
| `dishName` | `TEXT` | `NOT NULL` | Matched dish name |
| `imageUrl` | `TEXT` | `NOT NULL` | Verified HTTPS photo URL |
| `provider` | `TEXT` | `NOT NULL` | `"Pixabay"` or `"Wikimedia Commons"` |
| `photographer` | `TEXT` | `NOT NULL` | Author/photographer credit |
| `license` | `TEXT` | Nullable | License identifier (e.g., `"CC BY 2.0"`, `"CC BY-SA 4.0"`) |
| `licenseUrl` | `TEXT` | Nullable | License reference URL |
| `sourceUrl` | `TEXT` | `NOT NULL` | Source page URL |
| `attribution` | `TEXT` | `NOT NULL` | Formatted human-readable attribution line |
| `width` / `height` | `INTEGER` | `NOT NULL` | Image dimensions |
| `fetchedAtMs` | `INTEGER` | `NOT NULL` | Cache insertion timestamp (expired rows pruned after 24h) |

---

## 2. Logical Table Relationships & Cross-Record Safety
- `saved_recipes.scanId` → `scan_history.id` (optional 1-to-1 / many-to-1 link preserved across saves; AI Chat-generated recipes use `scanId = null` so no fake scans are ever created).
- `scan_history.recipeId` → `saved_recipes.id` (links a scanned dish back to its generated recipe).
- `chat_messages.conversationId` → `chat_conversations.id` (1-to-many; deleting a conversation deletes its messages inside a single Room transaction).
- **Shared Photo Protection:** Both `ScanRepository.deleteScanSafely()` and `RecipeRepository.deleteScanHistoryEntry()` / `removeSavedRecipe()` execute inside `database.withTransaction` and check **both** `scanHistoryDao.countByImageUri(uri) == 0` **and** `savedRecipeDao.countByImageUri(uri) == 0` before deleting an app-private photo from `filesDir/recipic_scans/`.

---

## 3. Data Access Objects (`Daos.kt`)
- `UserProfileDao`: `observeProfile()`, `getProfile()`, `upsert()`
- `UserPreferencesDao`: `observePreferences()`, `getPreferences()`, `upsert()`
- `SavedRecipeDao`: `observeSavedRecipes()`, `getById()`, `getByScanId()`, `countByImageUri()`, `upsert()`, `deleteById()`
- `ScanHistoryDao`: `observeScanHistory()`, `getAll()`, `getById()`, `countByImageUri()`, `upsert()`, `deleteById()`, `deleteAll()`
- `ChatDao`: `observeConversations()`, `getLatestConversation()`, `getConversationById()`, `upsertConversation()`, `observeMessages()`, `getMessagesOnce()`, `getMessageById()`, `upsertMessage()`, `deleteMessagesForConversation()`, `deleteConversation()`
- `OnlineImageCacheDao`: `getByKey()`, `upsert()`, `deleteExpired(cutoffMs)`
- `CookingTimerDao`: `observeTimer()`, `getTimer()`, `upsert()`, `clear()`

---

## 4. Migration History

| Migration | Milestone | Schema Changes | Data Preservation |
|---|---|---|---|
| **v1 (Initial)** | Milestone 1 | Created `user_profile`, `user_preferences`, `saved_recipes`, `scan_history`, `chat_conversations`, `chat_messages` | Initial schema |
| **`MIGRATION_1_2`** | Milestone 2 | Added `recognizedDishName`, `status`, `confidenceLabel`, `alternativesJson`, `updatedAt` to `scan_history` and backfilled existing rows | Zero rows deleted; original `dishName` copied to `recognizedDishName` |
| **`MIGRATION_2_3`** | Milestone 3 | Added `selectedServings`, `updatedAt` to `saved_recipes`; created `cooking_timer_state` | Zero rows deleted; backfilled `updatedAt` from `createdAt` |
| **`MIGRATION_3_4`** | Milestone 4 | Added `recipeContextJson` to `chat_conversations`; added `recommendedRecipesJson`, `resolvedVideosJson` to `chat_messages`; created `online_image_cache` | Zero rows deleted; all Milestone 1–3 records preserved |
