package com.recipic.app.data.repository

import android.util.Log
import androidx.room.withTransaction
import com.recipic.app.data.local.CookingTimerEntity
import com.recipic.app.data.local.RecipicDatabase
import com.recipic.app.data.local.SavedRecipeEntity
import com.recipic.app.data.local.ScanHistoryEntity
import com.recipic.app.data.model.ConfirmedScanHandoff
import com.recipic.app.data.model.CookingExperience
import com.recipic.app.data.model.LanguageCode
import com.recipic.app.data.model.RecipeImageMetadata
import com.recipic.app.data.model.RecipeModel
import com.recipic.app.data.recipe.ClassifiedRecipeError
import com.recipic.app.data.recipe.CookingTimerEngine
import com.recipic.app.data.recipe.CookingTimerSnapshot
import com.recipic.app.data.recipe.ParsedRecipeResult
import com.recipic.app.data.recipe.RecipeFailureKind
import com.recipic.app.data.recipe.RecipeResponseParser
import com.recipic.app.data.recipe.TimerPhase
import com.recipic.app.data.remote.GenerateRecipeRequestDto
import com.recipic.app.data.remote.RecipicApiService
import com.recipic.app.data.scan.ImagePreprocessor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.Instant
import java.util.UUID

data class SavedRecipeRecord(
    val recipe: RecipeModel,
    val scanId: String? = null,
    val selectedServings: Int = recipe.servings,
    val createdAt: String = "",
)

data class RecipeGenerationResult(
    val recipe: RecipeModel? = null,
    val scanId: String? = null,
    val error: ClassifiedRecipeError? = null,
    val healthCheckMs: Long = 0,
    val apiMs: Long = 0,
    val totalMs: Long = 0,
)

/**
 * Abstraction over Room recipe, scan-link, and timer persistence for clean JVM unit testing.
 */
interface RecipePersistenceStore {
    fun observeSavedRecipes(): Flow<List<SavedRecipeEntity>>
    suspend fun getSavedById(id: String): SavedRecipeEntity?
    suspend fun getSavedByScanId(scanId: String): SavedRecipeEntity?
    suspend fun countSavedByImageUri(imageUri: String): Int
    suspend fun upsertSaved(entity: SavedRecipeEntity)
    suspend fun deleteSavedById(id: String)

    suspend fun getScanById(scanId: String): ScanHistoryEntity?
    suspend fun getAllScans(): List<ScanHistoryEntity>
    suspend fun countScansByImageUri(imageUri: String): Int
    suspend fun upsertScan(entity: ScanHistoryEntity)
    suspend fun deleteScanById(scanId: String)
    suspend fun deleteAllScans()

    suspend fun getTimer(): CookingTimerEntity?
    suspend fun upsertTimer(entity: CookingTimerEntity)
    suspend fun clearTimer()

    suspend fun <T> runInTransaction(block: suspend () -> T): T
}

class RoomRecipePersistenceStore(
    private val database: RecipicDatabase,
) : RecipePersistenceStore {
    private val savedDao = database.savedRecipeDao()
    private val scanDao = database.scanHistoryDao()
    private val timerDao = database.cookingTimerDao()

    override fun observeSavedRecipes(): Flow<List<SavedRecipeEntity>> = savedDao.observeSavedRecipes()
    override suspend fun getSavedById(id: String): SavedRecipeEntity? = savedDao.getById(id)
    override suspend fun getSavedByScanId(scanId: String): SavedRecipeEntity? = savedDao.getByScanId(scanId)
    override suspend fun countSavedByImageUri(imageUri: String): Int = savedDao.countByImageUri(imageUri)
    override suspend fun upsertSaved(entity: SavedRecipeEntity) = savedDao.upsert(entity)
    override suspend fun deleteSavedById(id: String) = savedDao.deleteById(id)

    override suspend fun getScanById(scanId: String): ScanHistoryEntity? = scanDao.getById(scanId)
    override suspend fun getAllScans(): List<ScanHistoryEntity> = scanDao.getAll()
    override suspend fun countScansByImageUri(imageUri: String): Int = scanDao.countByImageUri(imageUri)
    override suspend fun upsertScan(entity: ScanHistoryEntity) = scanDao.upsert(entity)
    override suspend fun deleteScanById(scanId: String) = scanDao.deleteById(scanId)
    override suspend fun deleteAllScans() = scanDao.deleteAll()

    override suspend fun getTimer(): CookingTimerEntity? = timerDao.getTimer()
    override suspend fun upsertTimer(entity: CookingTimerEntity) = timerDao.upsert(entity)
    override suspend fun clearTimer() = timerDao.clear()

    override suspend fun <T> runInTransaction(block: suspend () -> T): T = database.withTransaction(block)
}

/**
 * Handles Gemini AI recipe generation via Express `POST /api/recipe/generate`, Room saved recipe
 * deduplication, scan-to-recipe linking, process-death handoff recovery, and wall-clock timer storage.
 */
class RecipeRepository(
    private val apiService: RecipicApiService,
    private val store: RecipePersistenceStore,
    private val imagePreprocessor: ImagePreprocessor?,
    private val json: Json,
) {
    fun observeSavedRecords(): Flow<List<SavedRecipeRecord>> =
        store.observeSavedRecipes().map { entities ->
            entities.mapNotNull { entity -> entity.toSavedRecordOrNull() }
        }

    suspend fun getSavedRecordById(recipeId: String): SavedRecipeRecord? = withContext(Dispatchers.IO) {
        store.getSavedById(recipeId)?.toSavedRecordOrNull()
    }

    suspend fun getSavedRecordByScanId(scanId: String): SavedRecipeRecord? = withContext(Dispatchers.IO) {
        store.getSavedByScanId(scanId)?.toSavedRecordOrNull()
    }

    suspend fun getGeneratedRecipeForScan(scanId: String): RecipeModel? = withContext(Dispatchers.IO) {
        val scan = store.getScanById(scanId) ?: return@withContext null
        val raw = scan.recipeDataJson ?: return@withContext null
        runCatching { json.decodeFromString<RecipeModel>(raw) }.getOrNull()
    }

    /**
     * Reconstructs [ConfirmedScanHandoff] directly from Room `scan_history` when navigating by
     * `scanId` or recovering after Android process recreation.
     */
    suspend fun loadConfirmedScanHandoff(
        scanId: String,
        userState: PersistedUserState,
    ): ConfirmedScanHandoff? = withContext(Dispatchers.IO) {
        val scan = store.getScanById(scanId) ?: return@withContext null
        val ingredients = runCatching {
            json.decodeFromString<List<String>>(scan.visibleIngredientsJson)
        }.getOrDefault(emptyList())
        ConfirmedScanHandoff(
            scanId = scan.id,
            confirmedDishName = scan.dishName,
            recognizedDishName = scan.recognizedDishName.ifBlank { scan.dishName },
            description = scan.description,
            category = scan.category,
            imageUri = scan.imageUri,
            visibleIngredients = ingredients,
            confidenceLabel = scan.confidenceLabel,
            source = scan.source,
            preferredServings = userState.defaultServings,
            cookingExperience = userState.cookingExperience.label,
            dietaryPreferences = userState.dietaryPreferences,
            allergies = userState.allergies,
            language = userState.language.code,
            confirmedAt = scan.updatedAt.ifBlank { scan.scannedAt },
        )
    }

    /**
     * Calls Express `GET /api/health` then `POST /api/recipe/generate` using the confirmed dish name
     * and user preferences. Attaches the validated recipe to `scan_history` (without auto-saving to
     * `saved_recipes` — saving remains an explicit user action).
     */
    suspend fun generateRecipe(
        handoff: ConfirmedScanHandoff,
        servings: Int,
        cookingExperience: CookingExperience,
        dietaryPreferences: List<String>,
        allergies: List<String>,
        language: LanguageCode,
        imageAttribution: RecipeImageMetadata? = null,
    ): RecipeGenerationResult = withContext(Dispatchers.IO) {
        val tTotalStart = System.currentTimeMillis()

        // 1. Fail fast if backend is unreachable or Gemini is unconfigured
        val tHealthStart = System.currentTimeMillis()
        val health = runCatching { apiService.getHealth() }.getOrElse { err ->
            val classified = RecipeResponseParser.classifyThrowable(err, json)
            val healthMs = System.currentTimeMillis() - tHealthStart
            Log.w(TAG, "Backend health check failed before recipe generation kind=${classified.kind} (${healthMs}ms)")
            return@withContext RecipeGenerationResult(
                scanId = handoff.scanId,
                error = classified,
                healthCheckMs = healthMs,
                totalMs = System.currentTimeMillis() - tTotalStart,
            )
        }
        val healthMs = System.currentTimeMillis() - tHealthStart

        if (!health.ok) {
            return@withContext RecipeGenerationResult(
                scanId = handoff.scanId,
                error = ClassifiedRecipeError(
                    kind = RecipeFailureKind.UPSTREAM_ERROR,
                    safeMessage = "The Recipic backend is temporarily unavailable. Please try again.",
                ),
                healthCheckMs = healthMs,
                totalMs = System.currentTimeMillis() - tTotalStart,
            )
        }
        if (!health.geminiConfigured) {
            return@withContext RecipeGenerationResult(
                scanId = handoff.scanId,
                error = ClassifiedRecipeError(
                    kind = RecipeFailureKind.AI_NOT_CONFIGURED,
                    safeMessage = "AI recipe generation is not configured on the backend server.",
                ),
                healthCheckMs = healthMs,
                totalMs = System.currentTimeMillis() - tTotalStart,
            )
        }

        // 2. Call existing Express POST /api/recipe/generate
        val cleanDietary = dietaryPreferences
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.equals("No specific preference", ignoreCase = true) && !it.equals("No restrictions", ignoreCase = true) }
        val cleanAllergies = allergies.map { it.trim() }.filter { it.isNotEmpty() }

        val request = GenerateRecipeRequestDto(
            dishName = handoff.confirmedDishName.trim(),
            recognitionDescription = handoff.description.trim().takeIf { it.isNotEmpty() },
            servings = servings.coerceIn(1, 20),
            cookingExperience = cookingExperience.label,
            dietaryPreferences = cleanDietary,
            allergies = cleanAllergies,
            language = language.code,
            visibleIngredients = handoff.visibleIngredients,
        )

        val tApiStart = System.currentTimeMillis()
        val envelope = try {
            apiService.generateRecipe(request)
        } catch (err: Throwable) {
            val apiMs = System.currentTimeMillis() - tApiStart
            val classified = RecipeResponseParser.classifyThrowable(err, json)
            Log.w(TAG, "Recipe generation API failed scanId=${handoff.scanId} kind=${classified.kind} http=${classified.httpStatus} (${apiMs}ms)")
            return@withContext RecipeGenerationResult(
                scanId = handoff.scanId,
                error = classified,
                healthCheckMs = healthMs,
                apiMs = apiMs,
                totalMs = System.currentTimeMillis() - tTotalStart,
            )
        }
        val apiMs = System.currentTimeMillis() - tApiStart

        val wasManuallyCorrected = handoff.source.equals("manual", ignoreCase = true) ||
            !handoff.confirmedDishName.equals(handoff.recognizedDishName, ignoreCase = true)

        val existingScan = store.getScanById(handoff.scanId)
        val stableRecipeId = existingScan?.recipeId?.takeIf { it.isNotBlank() }
            ?: "recipe-${handoff.scanId}"

        val parsed = RecipeResponseParser.parseGeneratedRecipe(
            dto = envelope.recipe,
            recipeId = stableRecipeId,
            confirmedDishName = handoff.confirmedDishName,
            wasManuallyCorrected = wasManuallyCorrected,
            scanImageUri = handoff.imageUri,
            userAllergies = cleanAllergies,
            imageAttribution = imageAttribution,
        )

        if (parsed is ParsedRecipeResult.Invalid) {
            return@withContext RecipeGenerationResult(
                scanId = handoff.scanId,
                error = ClassifiedRecipeError(
                    kind = RecipeFailureKind.INVALID_RESPONSE,
                    safeMessage = parsed.reason,
                ),
                healthCheckMs = healthMs,
                apiMs = apiMs,
                totalMs = System.currentTimeMillis() - tTotalStart,
            )
        }

        val recipe = (parsed as ParsedRecipeResult.Valid).recipe

        // Link the generated recipe to scan_history only for genuine scans (never fabricate scan rows for AI Chat)
        if (!handoff.source.equals("chat", ignoreCase = true) && !handoff.scanId.startsWith("chat-")) {
            attachRecipeToScan(handoff.scanId, recipe)
        }

        val totalMs = System.currentTimeMillis() - tTotalStart
        Log.i(
            TAG,
            "Recipe generated scanId=${handoff.scanId} dish=${recipe.dishName} ingredients=${recipe.ingredients.size} " +
                "steps=${recipe.instructions.size} subs=${recipe.substitutions.size} health=${healthMs}ms api=${apiMs}ms total=${totalMs}ms"
        )

        RecipeGenerationResult(
            recipe = recipe,
            scanId = handoff.scanId,
            healthCheckMs = healthMs,
            apiMs = apiMs,
            totalMs = totalMs,
        )
    }

    suspend fun attachRecipeToScan(scanId: String, recipe: RecipeModel) = store.runInTransaction {
        val existing = store.getScanById(scanId) ?: return@runInTransaction
        val now = Instant.now().toString()
        store.upsertScan(
            existing.copy(
                recipeId = recipe.id,
                recipeDataJson = json.encodeToString(recipe),
                updatedAt = now,
            )
        )
    }

    /**
     * Intentionally saves a recipe to `saved_recipes`, deduplicating by recipe ID or source scanId
     * and preserving the user's selected serving count.
     */
    suspend fun saveRecipe(
        recipe: RecipeModel,
        scanId: String? = null,
        selectedServings: Int = recipe.servings,
    ): SavedRecipeEntity = store.runInTransaction {
        val now = Instant.now().toString()
        val existingById = store.getSavedById(recipe.id)
        val existingByScan = if (existingById == null && !scanId.isNullOrBlank()) {
            store.getSavedByScanId(scanId)
        } else {
            null
        }
        val existing = existingById ?: existingByScan
        val effectiveId = existing?.id ?: recipe.id.ifBlank {
            "recipe-${System.currentTimeMillis()}-${UUID.randomUUID().toString().take(6)}"
        }
        val normalizedRecipe = recipe.copy(id = effectiveId)
        val entity = SavedRecipeEntity(
            id = effectiveId,
            scanId = scanId ?: existing?.scanId,
            dishName = normalizedRecipe.dishName,
            description = normalizedRecipe.description,
            category = normalizedRecipe.category,
            recipeDataJson = json.encodeToString(normalizedRecipe),
            imageUri = normalizedRecipe.imageUri ?: existing?.imageUri,
            createdAt = existing?.createdAt ?: now,
            selectedServings = selectedServings.coerceIn(1, 20),
            updatedAt = now,
        )
        store.upsertSaved(entity)
        entity
    }

    suspend fun removeSavedRecipe(recipeId: String) = store.runInTransaction {
        val existing = store.getSavedById(recipeId) ?: return@runInTransaction
        store.deleteSavedById(recipeId)
        val uri = existing.imageUri
        if (!uri.isNullOrBlank() &&
            store.countSavedByImageUri(uri) == 0 &&
            store.countScansByImageUri(uri) == 0
        ) {
            imagePreprocessor?.deleteFileIfManaged(uri)
        }
    }

    suspend fun deleteScanHistoryEntry(scanId: String) = withContext(Dispatchers.IO) {
        val unreferencedUri = store.runInTransaction {
            val target = store.getScanById(scanId) ?: return@runInTransaction null
            store.deleteScanById(scanId)
            val uri = target.imageUri
            if (!uri.isNullOrBlank() &&
                store.countScansByImageUri(uri) == 0 &&
                store.countSavedByImageUri(uri) == 0
            ) {
                uri
            } else {
                null
            }
        }
        if (unreferencedUri != null) {
            imagePreprocessor?.deleteFileIfManaged(unreferencedUri)
        }
    }

    suspend fun clearAllScanHistory() = withContext(Dispatchers.IO) {
        val candidateUris = store.runInTransaction {
            val all = store.getAllScans()
            val uris = all.mapNotNull { it.imageUri }.distinct()
            store.deleteAllScans()
            uris.filter { uri -> store.countSavedByImageUri(uri) == 0 }
        }
        candidateUris.forEach { uri ->
            imagePreprocessor?.deleteFileIfManaged(uri)
        }
    }

    // --- Wall-clock Cooking Timer persistence ---

    suspend fun loadTimerSnapshot(): CookingTimerSnapshot? = withContext(Dispatchers.IO) {
        val entity = store.getTimer() ?: return@withContext null
        val phase = runCatching { TimerPhase.valueOf(entity.phase) }.getOrDefault(TimerPhase.IDLE)
        val raw = CookingTimerSnapshot(
            recipeId = entity.recipeId,
            recipeTitle = entity.recipeTitle,
            stepIndex = entity.stepIndex,
            stepTitle = entity.stepTitle,
            totalDurationSec = entity.totalDurationSec,
            remainingSec = entity.remainingSec,
            phase = phase,
            endTimestampMs = entity.endTimestampMs,
            lastUpdatedMs = entity.lastUpdatedMs,
            completionAlertShown = entity.completionAlertShown,
        )
        CookingTimerEngine.syncWithClock(raw)
    }

    suspend fun persistTimerSnapshot(snapshot: CookingTimerSnapshot) = withContext(Dispatchers.IO) {
        store.upsertTimer(
            CookingTimerEntity(
                id = 1,
                recipeId = snapshot.recipeId,
                recipeTitle = snapshot.recipeTitle,
                stepIndex = snapshot.stepIndex,
                stepTitle = snapshot.stepTitle,
                totalDurationSec = snapshot.totalDurationSec,
                remainingSec = snapshot.remainingSec,
                phase = snapshot.phase.name,
                endTimestampMs = snapshot.endTimestampMs,
                lastUpdatedMs = snapshot.lastUpdatedMs,
                completionAlertShown = snapshot.completionAlertShown,
            )
        )
    }

    suspend fun clearTimerSnapshot() = withContext(Dispatchers.IO) {
        store.clearTimer()
    }

    private fun SavedRecipeEntity.toSavedRecordOrNull(): SavedRecipeRecord? {
        val decoded = runCatching { json.decodeFromString<RecipeModel>(recipeDataJson) }.getOrNull()
            ?: return null
        return SavedRecipeRecord(
            recipe = decoded.copy(id = id, imageUri = decoded.imageUri ?: imageUri),
            scanId = scanId,
            selectedServings = selectedServings.coerceIn(1, 20),
            createdAt = createdAt,
        )
    }

    companion object {
        private const val TAG = "RecipicRecipeRepo"
    }
}
