package com.recipic.app.ui.screens.scan

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.recipic.app.data.model.ConfirmedScanHandoff
import com.recipic.app.data.model.LanguageCode
import com.recipic.app.data.repository.PersistedUserState
import com.recipic.app.data.repository.ScanPipelineStage
import com.recipic.app.data.repository.ScanRepository
import com.recipic.app.data.repository.ScanTimingMetrics
import com.recipic.app.data.scan.AlternativeDishItem
import com.recipic.app.data.scan.ClassifiedScanError
import com.recipic.app.data.scan.ParsedRecognitionOutcome
import com.recipic.app.data.scan.RecognitionParser
import com.recipic.app.data.scan.ScanFailureKind
import com.recipic.app.di.AppContainer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import java.io.File

enum class ScanPhase {
    IDLE,
    PREPARING_IMAGE,
    CHECKING_BACKEND,
    ANALYZING,
    SUCCESS,
    NON_FOOD,
    UNCLEAR,
    NETWORK_ERROR,
    API_ERROR,
}

data class ActiveScanResult(
    val scanId: String,
    val imageUri: String?,
    val dishName: String,
    val recognizedDishName: String,
    val description: String,
    val category: String,
    val confidenceLabel: String,
    val imageQuality: String,
    val visibleIngredients: List<String>,
    val alternatives: List<AlternativeDishItem>,
    val alternativeNames: List<String>,
    val uncertaintyNote: String,
    val source: String, // "ai" | "manual"
    val isConfirmed: Boolean,
)

data class ScanUiState(
    val activeScanId: String? = null,
    val selectedImageUri: String? = null,
    val phase: ScanPhase = ScanPhase.IDLE,
    val activeResult: ActiveScanResult? = null,
    val error: ClassifiedScanError? = null,
    val lastTimings: ScanTimingMetrics? = null,
    val confirmedHandoff: ConfirmedScanHandoff? = null,
    val pickedGalleryUris: List<String> = emptyList(),
    val isPersistingPhoto: Boolean = false,
    val isSavingConfirmation: Boolean = false,
) {
    val isBusy: Boolean
        get() = isPersistingPhoto ||
            isSavingConfirmation ||
            phase == ScanPhase.PREPARING_IMAGE ||
            phase == ScanPhase.CHECKING_BACKEND ||
            phase == ScanPhase.ANALYZING
}

/**
 * Shared ViewModel managing the entire native AI Food Scanning lifecycle across Camera, Gallery,
 * Preview, Analyzing, Result, Manual Correction, and Error/Troubleshooting routes.
 *
 * Guarantees:
 * - Single active scanId per selected/captured photo (preserved across retries & corrections).
 * - Duplicate-submission prevention via generation tokens & job cancellation.
 * - Safe off-main-thread image persistence & preprocessing.
 * - Typed ConfirmedScanHandoff ready for Milestone 3 recipe generation.
 */
class ScanViewModel(
    private val scanRepository: ScanRepository,
    private val json: Json,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScanUiState())
    val uiState: StateFlow<ScanUiState> = _uiState.asStateFlow()

    private var analysisJob: Job? = null
    private var requestGeneration: Long = 0L

    fun createTempCameraFile(): Pair<String, File> {
        val scanId = scanRepository.generateScanId()
        return scanId to scanRepository.createTempCameraFile(scanId)
    }

    /**
     * Validates and copies a captured or gallery-picked image into app-private storage,
     * issuing a fresh stable scanId. Invokes [onReady] on success or [onInvalidImage] on failure.
     */
    fun acceptPhotoUri(
        sourceUri: Uri,
        forcedScanId: String? = null,
        deleteSourceIfTemp: Boolean = false,
        addToGalleryStrip: Boolean = false,
        onReady: (persistedUri: String) -> Unit = {},
        onInvalidImage: (ClassifiedScanError) -> Unit = {},
    ) {
        if (_uiState.value.isPersistingPhoto) return
        cancelOngoingAnalysis()
        val scanId = forcedScanId ?: scanRepository.generateScanId()

        _uiState.update { it.copy(isPersistingPhoto = true, error = null) }

        viewModelScope.launch {
            try {
                val persisted = scanRepository.persistSelectedPhoto(
                    sourceUri = sourceUri,
                    scanId = scanId,
                    deleteSourceIfTemp = deleteSourceIfTemp,
                )
                _uiState.update { current ->
                    val updatedGallery = if (addToGalleryStrip) {
                        (listOf(persisted.fileUriString) + current.pickedGalleryUris)
                            .distinct()
                            .take(12)
                    } else {
                        current.pickedGalleryUris
                    }
                    current.copy(
                        activeScanId = scanId,
                        selectedImageUri = persisted.fileUriString,
                        phase = ScanPhase.IDLE,
                        activeResult = null,
                        error = null,
                        confirmedHandoff = null,
                        pickedGalleryUris = updatedGallery,
                        isPersistingPhoto = false,
                    )
                }
                onReady(persisted.fileUriString)
            } catch (err: Throwable) {
                val classified = RecognitionParser.classifyThrowable(err, json)
                _uiState.update { current ->
                    current.copy(
                        phase = ScanPhase.API_ERROR,
                        error = classified,
                        isPersistingPhoto = false,
                    )
                }
                onInvalidImage(classified)
            }
        }
    }

    /**
     * Selects an already-persisted local image URI (e.g. from the Gallery Selection grid)
     * and assigns a stable scanId before entering Photo Preview.
     */
    fun selectPersistedPhotoForPreview(imageUri: String) {
        cancelOngoingAnalysis()
        val scanId = scanRepository.generateScanId()
        _uiState.update { current ->
            current.copy(
                activeScanId = scanId,
                selectedImageUri = imageUri,
                phase = ScanPhase.IDLE,
                activeResult = null,
                error = null,
                confirmedHandoff = null,
            )
        }
    }

    /**
     * Starts food recognition for the currently selected photo using the active stable scanId.
     * Prevents duplicate concurrent requests and ignores cancelled/stale completions.
     */
    fun startAnalysis(
        language: LanguageCode,
        onComplete: (ScanPhase) -> Unit,
    ) {
        val snapshot = _uiState.value
        val imageUri = snapshot.selectedImageUri
        if (imageUri.isNullOrBlank()) {
            val err = ClassifiedScanError(
                kind = ScanFailureKind.INVALID_IMAGE,
                safeMessage = "No food photo selected. Please take or choose a photo first.",
            )
            _uiState.update { it.copy(phase = ScanPhase.API_ERROR, error = err) }
            onComplete(ScanPhase.API_ERROR)
            return
        }
        if (analysisJob?.isActive == true) {
            return // Prevent duplicate simultaneous submissions
        }

        val scanId = snapshot.activeScanId ?: scanRepository.generateScanId()
        val generation = ++requestGeneration

        _uiState.update {
            it.copy(
                activeScanId = scanId,
                phase = ScanPhase.CHECKING_BACKEND,
                error = null,
                confirmedHandoff = null,
            )
        }

        analysisJob = viewModelScope.launch {
            try {
                val execution = scanRepository.recognizeFood(
                    scanId = scanId,
                    imageUri = imageUri,
                    language = language,
                    onStageChanged = { stage ->
                        if (requestGeneration != generation) return@recognizeFood
                        val mappedPhase = when (stage) {
                            ScanPipelineStage.CHECKING_BACKEND -> ScanPhase.CHECKING_BACKEND
                            ScanPipelineStage.PREPARING_IMAGE -> ScanPhase.PREPARING_IMAGE
                            ScanPipelineStage.ANALYZING -> ScanPhase.ANALYZING
                        }
                        _uiState.update { it.copy(phase = mappedPhase) }
                    },
                )

                // Guard against late responses after cancellation or newer scan
                if (requestGeneration != generation) return@launch

                if (execution.error != null) {
                    val failurePhase = when (execution.error.kind) {
                        ScanFailureKind.NETWORK_UNAVAILABLE,
                        ScanFailureKind.TIMEOUT,
                        -> ScanPhase.NETWORK_ERROR
                        else -> ScanPhase.API_ERROR
                    }
                    _uiState.update {
                        it.copy(
                            phase = failurePhase,
                            error = execution.error,
                            lastTimings = execution.timings,
                        )
                    }
                    onComplete(failurePhase)
                    return@launch
                }

                when (val outcome = execution.outcome) {
                    is ParsedRecognitionOutcome.Identified -> {
                        val result = ActiveScanResult(
                            scanId = scanId,
                            imageUri = imageUri,
                            dishName = outcome.dishName,
                            recognizedDishName = outcome.dishName,
                            description = outcome.description,
                            category = outcome.category,
                            confidenceLabel = outcome.confidenceLabel,
                            imageQuality = outcome.imageQuality,
                            visibleIngredients = outcome.visibleIngredients,
                            alternatives = outcome.alternatives,
                            alternativeNames = outcome.alternativeNames,
                            uncertaintyNote = outcome.uncertaintyNote,
                            source = "ai",
                            isConfirmed = false,
                        )
                        _uiState.update {
                            it.copy(
                                activeScanId = scanId,
                                phase = ScanPhase.SUCCESS,
                                activeResult = result,
                                error = null,
                                lastTimings = execution.timings,
                            )
                        }
                        onComplete(ScanPhase.SUCCESS)
                    }

                    is ParsedRecognitionOutcome.NonFood -> {
                        _uiState.update {
                            it.copy(
                                phase = ScanPhase.NON_FOOD,
                                activeResult = null,
                                error = ClassifiedScanError(
                                    kind = ScanFailureKind.NON_FOOD,
                                    safeMessage = outcome.note.ifBlank {
                                        "Try uploading a clear photograph of food."
                                    },
                                ),
                                lastTimings = execution.timings,
                            )
                        }
                        onComplete(ScanPhase.NON_FOOD)
                    }

                    is ParsedRecognitionOutcome.Unclear -> {
                        _uiState.update {
                            it.copy(
                                phase = ScanPhase.UNCLEAR,
                                activeResult = ActiveScanResult(
                                    scanId = scanId,
                                    imageUri = imageUri,
                                    dishName = outcome.suggestedDishName,
                                    recognizedDishName = outcome.suggestedDishName,
                                    description = outcome.note,
                                    category = "Filipino Ulam",
                                    confidenceLabel = "",
                                    imageQuality = outcome.imageQuality,
                                    visibleIngredients = emptyList(),
                                    alternatives = outcome.alternatives,
                                    alternativeNames = emptyList(),
                                    uncertaintyNote = outcome.note,
                                    source = "ai",
                                    isConfirmed = false,
                                ),
                                error = ClassifiedScanError(
                                    kind = ScanFailureKind.UNCLEAR,
                                    safeMessage = outcome.note.ifBlank {
                                        "Move to brighter light, hold your phone steady, and keep one dish in focus."
                                    },
                                ),
                                lastTimings = execution.timings,
                            )
                        }
                        onComplete(ScanPhase.UNCLEAR)
                    }

                    else -> {
                        _uiState.update {
                            it.copy(
                                phase = ScanPhase.API_ERROR,
                                error = ClassifiedScanError(
                                    kind = ScanFailureKind.UPSTREAM_ERROR,
                                    safeMessage = "Something went wrong while analyzing your photo. Please try again.",
                                ),
                                lastTimings = execution.timings,
                            )
                        }
                        onComplete(ScanPhase.API_ERROR)
                    }
                }
            } catch (_: CancellationException) {
                // Intentionally cancelled by user navigation; do not write stale results
            }
        }
    }

    fun cancelOngoingAnalysis() {
        requestGeneration++
        analysisJob?.cancel()
        analysisJob = null
        _uiState.update { current ->
            if (current.phase == ScanPhase.CHECKING_BACKEND ||
                current.phase == ScanPhase.PREPARING_IMAGE ||
                current.phase == ScanPhase.ANALYZING
            ) {
                current.copy(phase = ScanPhase.IDLE)
            } else {
                current
            }
        }
    }

    /**
     * Confirms the current AI identification OR saves a manual dish correction into Room
     * using the exact same scanId (no duplicate rows) and prepares Milestone 3's ConfirmedScanHandoff.
     */
    fun confirmOrCorrectDish(
        dishName: String,
        source: String, // "ai" | "manual"
        userState: PersistedUserState,
        onSaved: (ConfirmedScanHandoff) -> Unit = {},
    ) {
        val cleanName = dishName.trim()
        if (cleanName.isEmpty() || _uiState.value.isSavingConfirmation) return

        val snapshot = _uiState.value
        val active = snapshot.activeResult
        val scanId = active?.scanId ?: snapshot.activeScanId ?: scanRepository.generateScanId()
        val imageUri = active?.imageUri ?: snapshot.selectedImageUri

        _uiState.update { it.copy(isSavingConfirmation = true) }

        viewModelScope.launch {
            try {
                val handoff = scanRepository.confirmOrCorrectScan(
                    scanId = scanId,
                    confirmedDishName = cleanName,
                    source = source,
                    description = active?.description.orEmpty(),
                    category = active?.category ?: "Filipino Ulam",
                    imageUri = imageUri,
                    visibleIngredients = active?.visibleIngredients.orEmpty(),
                    confidenceLabel = active?.confidenceLabel.orEmpty(),
                    alternatives = active?.alternatives.orEmpty(),
                    userState = userState,
                )

                val updatedResult = (active ?: ActiveScanResult(
                    scanId = scanId,
                    imageUri = imageUri,
                    dishName = cleanName,
                    recognizedDishName = handoff.recognizedDishName,
                    description = handoff.description,
                    category = handoff.category,
                    confidenceLabel = handoff.confidenceLabel,
                    imageQuality = "clear",
                    visibleIngredients = handoff.visibleIngredients,
                    alternatives = emptyList(),
                    alternativeNames = emptyList(),
                    uncertaintyNote = "",
                    source = source,
                    isConfirmed = true,
                )).copy(
                    scanId = scanId,
                    imageUri = imageUri,
                    dishName = cleanName,
                    confidenceLabel = handoff.confidenceLabel,
                    source = source,
                    isConfirmed = true,
                )

                _uiState.update {
                    it.copy(
                        activeScanId = scanId,
                        selectedImageUri = imageUri,
                        phase = ScanPhase.SUCCESS,
                        activeResult = updatedResult,
                        confirmedHandoff = handoff,
                        error = null,
                        isSavingConfirmation = false,
                    )
                }
                onSaved(handoff)
            } catch (err: Throwable) {
                _uiState.update {
                    it.copy(
                        isSavingConfirmation = false,
                        error = RecognitionParser.classifyThrowable(err, json),
                    )
                }
            }
        }
    }

    /**
     * Loads an existing Room scan history record into active state (used when tapping
     * a dish in Home's Recently Scanned list).
     */
    fun openHistoricalScan(
        scanId: String,
        userState: PersistedUserState,
        onLoaded: () -> Unit,
    ) {
        cancelOngoingAnalysis()
        viewModelScope.launch {
            val entity = scanRepository.getScanById(scanId) ?: return@launch
            val ingredients = scanRepository.decodeStringList(entity.visibleIngredientsJson)
            val alternatives = scanRepository.decodeAlternatives(entity.alternativesJson)
            val result = ActiveScanResult(
                scanId = entity.id,
                imageUri = entity.imageUri,
                dishName = entity.dishName,
                recognizedDishName = entity.recognizedDishName.ifBlank { entity.dishName },
                description = entity.description,
                category = entity.category,
                confidenceLabel = entity.confidenceLabel.ifBlank {
                    if (entity.source == "manual") "Confirmed by you" else "Possible match"
                },
                imageQuality = "clear",
                visibleIngredients = ingredients,
                alternatives = alternatives,
                alternativeNames = emptyList(),
                uncertaintyNote = "",
                source = entity.source,
                isConfirmed = entity.confirmed,
            )
            val handoff = if (entity.confirmed) {
                ConfirmedScanHandoff(
                    scanId = entity.id,
                    confirmedDishName = entity.dishName,
                    recognizedDishName = result.recognizedDishName,
                    description = entity.description,
                    category = entity.category,
                    imageUri = entity.imageUri,
                    visibleIngredients = ingredients,
                    confidenceLabel = result.confidenceLabel,
                    source = entity.source,
                    preferredServings = userState.defaultServings,
                    cookingExperience = userState.cookingExperience.label,
                    dietaryPreferences = userState.dietaryPreferences,
                    allergies = userState.allergies,
                    language = userState.language.code,
                    confirmedAt = entity.updatedAt.ifBlank { entity.scannedAt },
                )
            } else {
                null
            }
            _uiState.update { current ->
                current.copy(
                    activeScanId = entity.id,
                    selectedImageUri = entity.imageUri,
                    phase = ScanPhase.SUCCESS,
                    activeResult = result,
                    confirmedHandoff = handoff,
                    error = null,
                )
            }
            onLoaded()
        }
    }

    fun resetTransientScan(keepGalleryHistory: Boolean = true) {
        cancelOngoingAnalysis()
        _uiState.update { current ->
            ScanUiState(
                pickedGalleryUris = if (keepGalleryHistory) current.pickedGalleryUris else emptyList(),
            )
        }
    }

    fun setDiagnosticErrorKind(kind: ScanFailureKind) {
        _uiState.update { current ->
            current.copy(
                error = ClassifiedScanError(
                    kind = kind,
                    safeMessage = "",
                )
            )
        }
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            ScanViewModel(container.scanRepository, container.json) as T
    }
}
