package com.recipic.app.data.repository

import android.net.Uri
import android.util.Log
import androidx.room.withTransaction
import com.recipic.app.data.local.RecipicDatabase
import com.recipic.app.data.local.ScanHistoryEntity
import com.recipic.app.data.model.ConfirmedScanHandoff
import com.recipic.app.data.model.LanguageCode
import com.recipic.app.data.remote.AlternativeDishDto
import com.recipic.app.data.remote.HealthResponseDto
import com.recipic.app.data.remote.RecipicApiService
import com.recipic.app.data.remote.RecognizeFoodRequestDto
import com.recipic.app.data.scan.AlternativeDishItem
import com.recipic.app.data.scan.ClassifiedScanError
import com.recipic.app.data.scan.ImagePreprocessor
import com.recipic.app.data.scan.ParsedRecognitionOutcome
import com.recipic.app.data.scan.PersistedScanPhoto
import com.recipic.app.data.scan.RecognitionParser
import com.recipic.app.data.scan.ScanFailureKind
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.Instant
import java.util.UUID

/**
 * Abstraction over Room scan_history DAO operations so production uses Room transactions
 * and JVM unit tests can assert scanId stability, duplicate prevention, and correction updates.
 */
interface ScanHistoryStore {
    fun observeAll(): Flow<List<ScanHistoryEntity>>
    suspend fun getById(id: String): ScanHistoryEntity?
    suspend fun countByImageUri(imageUri: String): Int
    suspend fun countSavedByImageUri(imageUri: String): Int = 0
    suspend fun upsert(entity: ScanHistoryEntity)
    suspend fun deleteById(id: String)
    suspend fun <T> runInTransaction(block: suspend () -> T): T
}

class RoomScanHistoryStore(
    private val database: RecipicDatabase,
) : ScanHistoryStore {
    private val dao = database.scanHistoryDao()
    private val savedDao = database.savedRecipeDao()

    override fun observeAll(): Flow<List<ScanHistoryEntity>> = dao.observeScanHistory()

    override suspend fun getById(id: String): ScanHistoryEntity? = dao.getById(id)

    override suspend fun countByImageUri(imageUri: String): Int = dao.countByImageUri(imageUri)

    override suspend fun countSavedByImageUri(imageUri: String): Int = savedDao.countByImageUri(imageUri)

    override suspend fun upsert(entity: ScanHistoryEntity) = dao.upsert(entity)

    override suspend fun deleteById(id: String) = dao.deleteById(id)

    override suspend fun <T> runInTransaction(block: suspend () -> T): T =
        database.withTransaction(block)
}

data class ScanTimingMetrics(
    val healthCheckMs: Long = 0,
    val decodeMs: Long = 0,
    val resizeCompressMs: Long = 0,
    val encodeMs: Long = 0,
    val apiRequestMs: Long = 0,
    val parseMs: Long = 0,
    val persistMs: Long = 0,
    val totalMs: Long = 0,
    val originalBytes: Int = 0,
    val processedBytes: Int = 0,
    val processedDimensions: String = "",
)

data class ScanExecutionResult(
    val scanId: String,
    val imageUri: String,
    val outcome: ParsedRecognitionOutcome? = null,
    val error: ClassifiedScanError? = null,
    val timings: ScanTimingMetrics = ScanTimingMetrics(),
)

/**
 * Coordinates image persistence, health checks, Gemini food recognition via the Express backend,
 * and transactional Room scan_history persistence with stable scan IDs.
 */
class ScanRepository(
    private val apiService: RecipicApiService,
    private val historyStore: ScanHistoryStore,
    private val imagePreprocessor: ImagePreprocessor?,
    private val json: Json,
) {
    fun generateScanId(): String =
        "scan-${System.currentTimeMillis()}-${UUID.randomUUID().toString().take(8)}"

    fun observeScanHistory(): Flow<List<ScanHistoryEntity>> = historyStore.observeAll()

    suspend fun getScanById(scanId: String): ScanHistoryEntity? = withContext(Dispatchers.IO) {
        historyStore.getById(scanId)
    }

    suspend fun persistSelectedPhoto(
        sourceUri: Uri,
        scanId: String,
        deleteSourceIfTemp: Boolean = false,
    ): PersistedScanPhoto {
        val prep = requireNotNull(imagePreprocessor) { "ImagePreprocessor is required on Android." }
        return prep.persistScanPhoto(
            sourceUri = sourceUri,
            scanId = scanId,
            deleteSourceIfTemp = deleteSourceIfTemp,
        )
    }

    fun createTempCameraFile(scanId: String) =
        requireNotNull(imagePreprocessor).createTempCameraFile(scanId)

    fun cleanupStaleTempFiles() {
        imagePreprocessor?.cleanupStaleTempFiles()
    }

    suspend fun checkBackendHealth(): Result<HealthResponseDto> = withContext(Dispatchers.IO) {
        runCatching { apiService.getHealth() }
    }

    /**
     * Full recognition pipeline:
     * 1. GET /api/health reachability & Gemini config check
     * 2. Off-main-thread decode, EXIF correction, <=1536px resize, adaptive JPEG compression & base64
     * 3. POST /api/food/recognize
     * 4. Strict response parsing (never fabricates dish names, confidence %, or ingredients)
     * 5. Transactional Room upsert ONLY for identified dishes (never saves non-food or errors)
     */
    suspend fun recognizeFood(
        scanId: String,
        imageUri: String,
        language: LanguageCode,
        onStageChanged: (ScanPipelineStage) -> Unit = {},
    ): ScanExecutionResult = withContext(Dispatchers.IO) {
        val tTotalStart = System.currentTimeMillis()

        // 1. Verify backend availability before encoding/uploading large payloads
        onStageChanged(ScanPipelineStage.CHECKING_BACKEND)
        val tHealthStart = System.currentTimeMillis()
        val healthResult = runCatching { apiService.getHealth() }
        val healthMs = System.currentTimeMillis() - tHealthStart

        val health = healthResult.getOrElse { err ->
            val classified = RecognitionParser.classifyThrowable(err, json)
            Log.w(TAG, "Backend health check failed scanId=$scanId kind=${classified.kind} (${healthMs}ms)")
            return@withContext ScanExecutionResult(
                scanId = scanId,
                imageUri = imageUri,
                error = classified,
                timings = ScanTimingMetrics(
                    healthCheckMs = healthMs,
                    totalMs = System.currentTimeMillis() - tTotalStart,
                ),
            )
        }
        if (!health.ok) {
            return@withContext ScanExecutionResult(
                scanId = scanId,
                imageUri = imageUri,
                error = ClassifiedScanError(
                    kind = ScanFailureKind.UPSTREAM_ERROR,
                    safeMessage = "The Recipic backend reported an unhealthy state. Please retry shortly.",
                ),
                timings = ScanTimingMetrics(
                    healthCheckMs = healthMs,
                    totalMs = System.currentTimeMillis() - tTotalStart,
                ),
            )
        }
        if (!health.geminiConfigured) {
            return@withContext ScanExecutionResult(
                scanId = scanId,
                imageUri = imageUri,
                error = ClassifiedScanError(
                    kind = ScanFailureKind.AI_NOT_CONFIGURED,
                    safeMessage = "AI food recognition is not configured on the backend server right now.",
                ),
                timings = ScanTimingMetrics(
                    healthCheckMs = healthMs,
                    totalMs = System.currentTimeMillis() - tTotalStart,
                ),
            )
        }

        // 2. Preprocess image off main thread
        onStageChanged(ScanPipelineStage.PREPARING_IMAGE)
        val prep = requireNotNull(imagePreprocessor) { "ImagePreprocessor is required on Android." }
        val prepared = try {
            prep.prepareForRecognition(imageUri)
        } catch (err: Throwable) {
            val classified = RecognitionParser.classifyThrowable(err, json)
            return@withContext ScanExecutionResult(
                scanId = scanId,
                imageUri = imageUri,
                error = classified,
                timings = ScanTimingMetrics(
                    healthCheckMs = healthMs,
                    totalMs = System.currentTimeMillis() - tTotalStart,
                ),
            )
        }

        // 3. Submit to Express POST /api/food/recognize
        onStageChanged(ScanPipelineStage.ANALYZING)
        val tApiStart = System.currentTimeMillis()
        val dto = try {
            apiService.recognizeFood(
                RecognizeFoodRequestDto(
                    imageBase64 = prepared.base64,
                    mimeType = prepared.mimeType.mimeType,
                    language = language.code,
                )
            )
        } catch (err: Throwable) {
            val apiMs = System.currentTimeMillis() - tApiStart
            val classified = RecognitionParser.classifyThrowable(err, json)
            Log.w(
                TAG,
                "Recognition API failed scanId=$scanId kind=${classified.kind} http=${classified.httpStatus} (${apiMs}ms)"
            )
            return@withContext ScanExecutionResult(
                scanId = scanId,
                imageUri = imageUri,
                error = classified,
                timings = ScanTimingMetrics(
                    healthCheckMs = healthMs,
                    decodeMs = prepared.decodeMs,
                    resizeCompressMs = prepared.resizeCompressMs,
                    encodeMs = prepared.encodeMs,
                    apiRequestMs = apiMs,
                    totalMs = System.currentTimeMillis() - tTotalStart,
                    originalBytes = prepared.originalBytes,
                    processedBytes = prepared.processedBytes,
                    processedDimensions = "${prepared.processedWidth}x${prepared.processedHeight}",
                ),
            )
        }
        val apiMs = System.currentTimeMillis() - tApiStart

        // 4. Parse response strictly
        val tParseStart = System.currentTimeMillis()
        val parsed = RecognitionParser.parseResponse(dto)
        val parseMs = System.currentTimeMillis() - tParseStart

        // 5. Persist identified dishes ONLY (never persist non-food / unclear / invalid errors)
        var persistMs = 0L
        if (parsed is ParsedRecognitionOutcome.Identified) {
            val tPersistStart = System.currentTimeMillis()
            upsertIdentifiedScan(
                scanId = scanId,
                imageUri = imageUri,
                identified = parsed,
            )
            persistMs = System.currentTimeMillis() - tPersistStart
        }

        val totalMs = System.currentTimeMillis() - tTotalStart
        val timings = ScanTimingMetrics(
            healthCheckMs = healthMs,
            decodeMs = prepared.decodeMs,
            resizeCompressMs = prepared.resizeCompressMs,
            encodeMs = prepared.encodeMs,
            apiRequestMs = apiMs,
            parseMs = parseMs,
            persistMs = persistMs,
            totalMs = totalMs,
            originalBytes = prepared.originalBytes,
            processedBytes = prepared.processedBytes,
            processedDimensions = "${prepared.processedWidth}x${prepared.processedHeight}",
        )

        Log.i(
            TAG,
            "Recognition completed scanId=$scanId outcome=${parsed::class.simpleName} " +
                "health=${healthMs}ms decode=${prepared.decodeMs}ms resize=${prepared.resizeCompressMs}ms " +
                "encode=${prepared.encodeMs}ms api=${apiMs}ms parse=${parseMs}ms persist=${persistMs}ms total=${totalMs}ms"
        )

        if (parsed is ParsedRecognitionOutcome.InvalidResponse) {
            return@withContext ScanExecutionResult(
                scanId = scanId,
                imageUri = imageUri,
                error = ClassifiedScanError(
                    kind = ScanFailureKind.UPSTREAM_ERROR,
                    safeMessage = parsed.reason,
                ),
                timings = timings,
            )
        }

        ScanExecutionResult(
            scanId = scanId,
            imageUri = imageUri,
            outcome = parsed,
            timings = timings,
        )
    }

    /**
     * Upserts an AI-identified scan record using its stable [scanId].
     * Retrying the same scanId replaces the existing row in place rather than duplicating it.
     */
    suspend fun upsertIdentifiedScan(
        scanId: String,
        imageUri: String?,
        identified: ParsedRecognitionOutcome.Identified,
    ): ScanHistoryEntity = historyStore.runInTransaction {
        val now = Instant.now().toString()
        val existing = historyStore.getById(scanId)
        val altDtos = identified.alternatives.map { AlternativeDishDto(it.dishName, it.reason) }
        val entity = ScanHistoryEntity(
            id = scanId,
            dishName = identified.dishName,
            recognizedDishName = identified.dishName,
            description = identified.description,
            category = identified.category,
            visibleIngredientsJson = json.encodeToString(identified.visibleIngredients),
            source = "ai",
            confirmed = false,
            recipeId = existing?.recipeId,
            imageUri = imageUri ?: existing?.imageUri,
            recipeDataJson = existing?.recipeDataJson,
            scannedAt = existing?.scannedAt ?: now,
            status = "identified",
            confidenceLabel = identified.confidenceLabel,
            alternativesJson = json.encodeToString(altDtos),
            updatedAt = now,
        )
        historyStore.upsert(entity)
        entity
    }

    /**
     * Confirms either an AI match or a manual dish correction using the EXACT SAME [scanId].
     * Never inserts a duplicate row and never overwrites unrelated historical scans.
     */
    suspend fun confirmOrCorrectScan(
        scanId: String,
        confirmedDishName: String,
        source: String, // "ai" | "manual"
        description: String,
        category: String,
        imageUri: String?,
        visibleIngredients: List<String>,
        confidenceLabel: String,
        alternatives: List<AlternativeDishItem>,
        userState: PersistedUserState,
    ): ConfirmedScanHandoff = historyStore.runInTransaction {
        val cleanName = confirmedDishName.trim()
        require(cleanName.isNotEmpty()) { "Confirmed dish name cannot be blank." }
        val now = Instant.now().toString()
        val existing = historyStore.getById(scanId)
        val recognizedName = existing?.recognizedDishName?.takeIf { it.isNotBlank() } ?: cleanName
        val effectiveImageUri = imageUri ?: existing?.imageUri
        val effectiveDescription = description.trim().ifEmpty {
            existing?.description.orEmpty()
        }
        val effectiveCategory = category.trim().ifEmpty {
            existing?.category?.takeIf { it.isNotBlank() } ?: "Filipino Ulam"
        }
        val effectiveConfidence = if (source == "manual") {
            "Confirmed by you"
        } else {
            confidenceLabel.ifBlank { existing?.confidenceLabel.orEmpty() }
        }
        val altDtos = alternatives.map { AlternativeDishDto(it.dishName, it.reason) }

        val updatedEntity = ScanHistoryEntity(
            id = scanId,
            dishName = cleanName,
            recognizedDishName = recognizedName,
            description = effectiveDescription,
            category = effectiveCategory,
            visibleIngredientsJson = if (visibleIngredients.isNotEmpty()) {
                json.encodeToString(visibleIngredients)
            } else {
                existing?.visibleIngredientsJson ?: "[]"
            },
            source = source,
            confirmed = true,
            recipeId = existing?.recipeId,
            imageUri = effectiveImageUri,
            recipeDataJson = existing?.recipeDataJson,
            scannedAt = existing?.scannedAt ?: now,
            status = if (source == "manual") "manual" else "identified",
            confidenceLabel = effectiveConfidence,
            alternativesJson = if (altDtos.isNotEmpty()) {
                json.encodeToString(altDtos)
            } else {
                existing?.alternativesJson ?: "[]"
            },
            updatedAt = now,
        )
        historyStore.upsert(updatedEntity)

        ConfirmedScanHandoff(
            scanId = scanId,
            confirmedDishName = cleanName,
            recognizedDishName = recognizedName,
            description = effectiveDescription,
            category = effectiveCategory,
            imageUri = effectiveImageUri,
            visibleIngredients = visibleIngredients.ifEmpty {
                decodeStringList(updatedEntity.visibleIngredientsJson)
            },
            confidenceLabel = effectiveConfidence,
            source = source,
            preferredServings = userState.defaultServings,
            cookingExperience = userState.cookingExperience.label,
            dietaryPreferences = userState.dietaryPreferences,
            allergies = userState.allergies,
            language = userState.language.code,
            confirmedAt = now,
        )
    }

    /**
     * Deletes a scan history record and only removes its app-private photo if neither another
     * scan record nor any saved recipe still references the same file URI.
     */
    suspend fun deleteScanSafely(scanId: String): String? = withContext(Dispatchers.IO) {
        val unreferencedImageUri = historyStore.runInTransaction {
            val target = historyStore.getById(scanId) ?: return@runInTransaction null
            historyStore.deleteById(scanId)
            val uri = target.imageUri
            if (!uri.isNullOrBlank() &&
                historyStore.countByImageUri(uri) == 0 &&
                historyStore.countSavedByImageUri(uri) == 0
            ) {
                uri
            } else {
                null
            }
        }
        if (unreferencedImageUri != null) {
            imagePreprocessor?.deleteFileIfManaged(unreferencedImageUri)
        }
        unreferencedImageUri
    }

    fun decodeStringList(rawJson: String): List<String> = runCatching {
        json.decodeFromString<List<String>>(rawJson)
    }.getOrDefault(emptyList())

    fun decodeAlternatives(rawJson: String): List<AlternativeDishItem> = runCatching {
        json.decodeFromString<List<AlternativeDishDto>>(rawJson).map {
            AlternativeDishItem(it.dishName, it.reason)
        }
    }.getOrDefault(emptyList())

    companion object {
        private const val TAG = "RecipicScanRepo"
    }
}

enum class ScanPipelineStage {
    CHECKING_BACKEND,
    PREPARING_IMAGE,
    ANALYZING,
}
