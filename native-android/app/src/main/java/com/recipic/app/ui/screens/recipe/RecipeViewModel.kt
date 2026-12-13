package com.recipic.app.ui.screens.recipe

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.recipic.app.data.local.SeedRecipes
import com.recipic.app.data.model.ChatRecommendedRecipeItem
import com.recipic.app.data.model.ConfirmedScanHandoff
import com.recipic.app.data.model.CookingExperience
import com.recipic.app.data.model.LanguageCode
import com.recipic.app.data.model.RecipeImageMetadata
import com.recipic.app.data.model.RecipeModel
import com.recipic.app.data.model.RecipeSubstitution
import com.recipic.app.data.recipe.AllergySafetyValidator
import com.recipic.app.data.recipe.ClassifiedRecipeError
import com.recipic.app.data.recipe.CookingTimerEngine
import com.recipic.app.data.recipe.CookingTimerSnapshot
import com.recipic.app.data.recipe.RecipeMath
import com.recipic.app.data.recipe.TimerPhase
import com.recipic.app.data.repository.PersistedUserState
import com.recipic.app.data.repository.RecipeRepository
import com.recipic.app.data.repository.SavedRecipeRecord
import com.recipic.app.di.AppContainer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class GenerationPhase {
    READY,
    GENERATING,
    SUCCESS,
    ERROR,
}

data class RecipeGenerationDraft(
    val handoff: ConfirmedScanHandoff? = null,
    val imageAttribution: RecipeImageMetadata? = null,
    val servings: Int = 4,
    val cookingExperience: CookingExperience = CookingExperience.BEGINNER,
    val dietaryPreferences: List<String> = listOf("No specific preference"),
    val allergies: List<String> = emptyList(),
    val language: LanguageCode = LanguageCode.EN,
    val phase: GenerationPhase = GenerationPhase.READY,
    val error: ClassifiedRecipeError? = null,
    val lastLatencyMs: Long = 0L,
)

data class ActiveRecipeUiState(
    val originalRecipe: RecipeModel? = null,
    val sourceScanId: String? = null,
    val selectedServings: Int = 4,
    val checkedIngredientIds: Set<String> = emptySet(),
    val appliedSubstitutions: Map<String, RecipeSubstitution> = emptyMap(),
    val isSaved: Boolean = false,
    val isSaving: Boolean = false,
    val currentStepIndex: Int = 0,
    val completedSteps: Set<Int> = emptySet(),
) {
    /**
     * Effective recipe reflecting explicit user-applied ingredient substitutions without mutating
     * [originalRecipe]. Serving scaling always runs against [originalRecipe.servings].
     */
    val effectiveRecipe: RecipeModel?
        get() {
            val base = originalRecipe ?: return null
            if (appliedSubstitutions.isEmpty()) return base
            var ingredients = base.ingredients
            appliedSubstitutions.values.forEach { sub ->
                ingredients = AllergySafetyValidator.applySubstitutionToIngredients(ingredients, sub)
            }
            return base.copy(ingredients = ingredients)
        }
}

class RecipeViewModel(
    private val recipeRepository: RecipeRepository,
) : ViewModel() {

    val savedRecords: StateFlow<List<SavedRecipeRecord>> = recipeRepository
        .observeSavedRecords()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    private val _generationDraft = MutableStateFlow(RecipeGenerationDraft())
    val generationDraft: StateFlow<RecipeGenerationDraft> = _generationDraft.asStateFlow()

    private val _activeRecipeState = MutableStateFlow(ActiveRecipeUiState())
    val activeRecipeState: StateFlow<ActiveRecipeUiState> = _activeRecipeState.asStateFlow()

    private val _timerState = MutableStateFlow(CookingTimerSnapshot())
    val timerState: StateFlow<CookingTimerSnapshot> = _timerState.asStateFlow()

    private var generationJob: Job? = null
    private var generationRequestId: Long = 0L
    private var timerTickerJob: Job? = null

    init {
        restorePersistedTimer()
    }

    // --- Confirmed Scan -> Recipe Generation Setup ---

    fun prepareGenerationFromHandoff(
        handoff: ConfirmedScanHandoff?,
        scanId: String?,
        userState: PersistedUserState,
    ) {
        if (handoff != null) {
            seedDraftFromHandoff(handoff, userState)
            return
        }
        if (!scanId.isNullOrBlank()) {
            viewModelScope.launch {
                val recovered = recipeRepository.loadConfirmedScanHandoff(scanId, userState)
                if (recovered != null) {
                    seedDraftFromHandoff(recovered, userState)
                }
            }
        }
    }

    /**
     * Prepares recipe generation directly from an AI Cooking Assistant recommendation card
     * without fabricating any scan_history entry, preserving verified online photo + attribution.
     */
    fun prepareGenerationFromRecommendation(
        rec: ChatRecommendedRecipeItem,
        userState: PersistedUserState,
    ): String {
        val chatDraftId = "chat-${System.currentTimeMillis()}-${rec.dishName.hashCode().toUInt().toString(16)}"
        val handoff = ConfirmedScanHandoff(
            scanId = chatDraftId,
            confirmedDishName = rec.dishName,
            recognizedDishName = rec.dishName,
            description = rec.description,
            category = rec.category,
            imageUri = rec.imageMetadata?.imageUrl,
            visibleIngredients = rec.ingredientPreview,
            confidenceLabel = "AI Recommendation",
            source = "chat",
            preferredServings = rec.servings ?: userState.defaultServings,
            cookingExperience = userState.cookingExperience.label,
            dietaryPreferences = userState.dietaryPreferences,
            allergies = userState.allergies,
            language = userState.language.code,
            confirmedAt = "",
        )
        _generationDraft.value = RecipeGenerationDraft(
            handoff = handoff,
            imageAttribution = rec.imageMetadata,
            servings = (rec.servings ?: userState.defaultServings).coerceIn(1, 20),
            cookingExperience = userState.cookingExperience,
            dietaryPreferences = userState.dietaryPreferences,
            allergies = userState.allergies,
            language = userState.language,
            phase = GenerationPhase.READY,
            error = null,
        )
        return chatDraftId
    }

    private fun seedDraftFromHandoff(
        handoff: ConfirmedScanHandoff,
        userState: PersistedUserState,
    ) {
        val current = _generationDraft.value
        if (current.handoff?.scanId == handoff.scanId &&
            current.handoff.confirmedDishName == handoff.confirmedDishName &&
            current.phase == GenerationPhase.GENERATING
        ) {
            return // Preserve active in-flight generation
        }
        _generationDraft.value = RecipeGenerationDraft(
            handoff = handoff,
            servings = userState.defaultServings.coerceIn(1, 20),
            cookingExperience = userState.cookingExperience,
            dietaryPreferences = userState.dietaryPreferences,
            allergies = userState.allergies,
            language = userState.language,
            phase = GenerationPhase.READY,
            error = null,
        )
    }

    fun updateDraftServings(servings: Int) {
        _generationDraft.update { it.copy(servings = servings.coerceIn(1, 20)) }
    }

    fun updateDraftExperience(exp: CookingExperience) {
        _generationDraft.update { it.copy(cookingExperience = exp) }
    }

    fun toggleDraftDietary(option: String) {
        _generationDraft.update { current ->
            val updated = if (option.equals("No restrictions", ignoreCase = true) ||
                option.equals("No specific preference", ignoreCase = true)
            ) {
                listOf(option)
            } else {
                val cleaned = current.dietaryPreferences.filterNot {
                    it.equals("No restrictions", ignoreCase = true) ||
                        it.equals("No specific preference", ignoreCase = true)
                }.toMutableList()
                if (cleaned.contains(option)) cleaned.remove(option) else cleaned.add(option)
                if (cleaned.isEmpty()) listOf("No restrictions") else cleaned
            }
            current.copy(dietaryPreferences = updated)
        }
    }

    fun toggleDraftAllergy(allergy: String) {
        _generationDraft.update { current ->
            val list = current.allergies.toMutableList()
            if (list.contains(allergy)) list.remove(allergy) else list.add(allergy)
            current.copy(allergies = list)
        }
    }

    fun updateDraftLanguage(language: LanguageCode) {
        _generationDraft.update { it.copy(language = language) }
    }

    fun startRecipeGeneration(
        onSuccess: (recipeId: String) -> Unit,
    ) {
        val draft = _generationDraft.value
        val handoff = draft.handoff ?: return
        if (generationJob?.isActive == true) return // Prevent duplicate submissions

        val reqToken = ++generationRequestId
        _generationDraft.update { it.copy(phase = GenerationPhase.GENERATING, error = null) }

        generationJob = viewModelScope.launch {
            try {
                val result = recipeRepository.generateRecipe(
                    handoff = handoff,
                    servings = draft.servings,
                    cookingExperience = draft.cookingExperience,
                    dietaryPreferences = draft.dietaryPreferences,
                    allergies = draft.allergies,
                    language = draft.language,
                    imageAttribution = draft.imageAttribution,
                )

                if (generationRequestId != reqToken) return@launch

                if (result.error != null || result.recipe == null) {
                    _generationDraft.update {
                        it.copy(
                            phase = GenerationPhase.ERROR,
                            error = result.error,
                            lastLatencyMs = result.totalMs,
                        )
                    }
                    return@launch
                }

                val generated = result.recipe
                val isChatDraft = handoff.source.equals("chat", ignoreCase = true) || handoff.scanId.startsWith("chat-")
                val existingSaved = recipeRepository.getSavedRecordById(generated.id)
                    ?: if (!isChatDraft) recipeRepository.getSavedRecordByScanId(handoff.scanId) else null

                _activeRecipeState.value = ActiveRecipeUiState(
                    originalRecipe = generated,
                    sourceScanId = if (isChatDraft) null else handoff.scanId,
                    selectedServings = generated.servings,
                    checkedIngredientIds = emptySet(),
                    appliedSubstitutions = emptyMap(),
                    isSaved = existingSaved != null,
                    currentStepIndex = 0,
                    completedSteps = emptySet(),
                )
                _generationDraft.update {
                    it.copy(
                        phase = GenerationPhase.SUCCESS,
                        error = null,
                        lastLatencyMs = result.totalMs,
                    )
                }
                onSuccess(generated.id)
            } catch (_: CancellationException) {
                // Safely cancelled when user leaves generation screen
            }
        }
    }

    fun cancelGeneration() {
        generationRequestId++
        generationJob?.cancel()
        generationJob = null
        _generationDraft.update { current ->
            if (current.phase == GenerationPhase.GENERATING) {
                current.copy(phase = GenerationPhase.READY)
            } else {
                current
            }
        }
    }

    // --- Active Recipe Loading, Serving Scaling, Checklist, Substitutions, Save ---

    fun openRecipeById(recipeId: String, sourceScanId: String? = null) {
        if (recipeId.isBlank()) return
        val current = _activeRecipeState.value
        if (current.originalRecipe?.id == recipeId) {
            refreshSavedFlag(recipeId)
            return
        }

        viewModelScope.launch {
            val savedRecord = recipeRepository.getSavedRecordById(recipeId)
            if (savedRecord != null) {
                _activeRecipeState.value = ActiveRecipeUiState(
                    originalRecipe = savedRecord.recipe,
                    sourceScanId = savedRecord.scanId ?: sourceScanId,
                    selectedServings = savedRecord.selectedServings.coerceIn(1, 20),
                    checkedIngredientIds = emptySet(),
                    appliedSubstitutions = emptyMap(),
                    isSaved = true,
                    currentStepIndex = 0,
                    completedSteps = emptySet(),
                )
                return@launch
            }

            if (!sourceScanId.isNullOrBlank()) {
                val fromScan = recipeRepository.getGeneratedRecipeForScan(sourceScanId)
                if (fromScan != null) {
                    val savedByScan = recipeRepository.getSavedRecordByScanId(sourceScanId)
                    _activeRecipeState.value = ActiveRecipeUiState(
                        originalRecipe = fromScan,
                        sourceScanId = sourceScanId,
                        selectedServings = savedByScan?.selectedServings ?: fromScan.servings,
                        checkedIngredientIds = emptySet(),
                        appliedSubstitutions = emptyMap(),
                        isSaved = savedByScan != null,
                        currentStepIndex = 0,
                        completedSteps = emptySet(),
                    )
                    return@launch
                }
            }

            val seed = SeedRecipes.findById(recipeId)
            if (seed != null) {
                _activeRecipeState.value = ActiveRecipeUiState(
                    originalRecipe = seed,
                    sourceScanId = null,
                    selectedServings = seed.servings,
                    checkedIngredientIds = emptySet(),
                    appliedSubstitutions = emptyMap(),
                    isSaved = false,
                    currentStepIndex = 0,
                    completedSteps = emptySet(),
                )
            }
        }
    }

    private fun refreshSavedFlag(recipeId: String) {
        viewModelScope.launch {
            val saved = recipeRepository.getSavedRecordById(recipeId) != null
            _activeRecipeState.update { it.copy(isSaved = saved) }
        }
    }

    fun setSelectedServings(servings: Int) {
        val clamped = servings.coerceIn(1, 20)
        _activeRecipeState.update { it.copy(selectedServings = clamped) }
        val snap = _activeRecipeState.value
        val effective = snap.effectiveRecipe
        // If already saved in My Recipes, update the persisted serving count cleanly
        if (snap.isSaved && effective != null) {
            viewModelScope.launch {
                recipeRepository.saveRecipe(
                    recipe = effective,
                    scanId = snap.sourceScanId,
                    selectedServings = clamped,
                )
            }
        }
    }

    fun toggleIngredientChecked(ingredientKey: String) {
        _activeRecipeState.update { current ->
            val next = current.checkedIngredientIds.toMutableSet()
            if (!next.add(ingredientKey)) next.remove(ingredientKey)
            current.copy(checkedIngredientIds = next)
        }
    }

    /**
     * Explicit opt-in substitution toggle — never mutates [ActiveRecipeUiState.originalRecipe].
     * Changes persist to Room only when the user explicitly saves the recipe.
     */
    fun toggleSubstitution(substitution: RecipeSubstitution) {
        val key = "${substitution.original.lowercase()}|${substitution.substitute.lowercase()}"
        _activeRecipeState.update { current ->
            val next = current.appliedSubstitutions.toMutableMap()
            if (next.containsKey(key)) {
                next.remove(key)
            } else {
                next[key] = substitution
            }
            current.copy(appliedSubstitutions = next)
        }
    }

    fun isSubstitutionApplied(substitution: RecipeSubstitution): Boolean {
        val key = "${substitution.original.lowercase()}|${substitution.substitute.lowercase()}"
        return _activeRecipeState.value.appliedSubstitutions.containsKey(key)
    }

    fun toggleSaveActiveRecipe(onSavedNewly: () -> Unit = {}) {
        val snap = _activeRecipeState.value
        val recipeToSave = snap.effectiveRecipe ?: return
        if (snap.isSaving) return

        _activeRecipeState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            try {
                if (snap.isSaved) {
                    recipeRepository.removeSavedRecipe(recipeToSave.id)
                    _activeRecipeState.update { it.copy(isSaved = false, isSaving = false) }
                } else {
                    val savedEntity = recipeRepository.saveRecipe(
                        recipe = recipeToSave,
                        scanId = snap.sourceScanId,
                        selectedServings = snap.selectedServings,
                    )
                    _activeRecipeState.update { current ->
                        current.copy(
                            originalRecipe = current.originalRecipe?.copy(id = savedEntity.id),
                            isSaved = true,
                            isSaving = false,
                        )
                    }
                    onSavedNewly()
                }
            } catch (_: Throwable) {
                _activeRecipeState.update { it.copy(isSaving = false) }
            }
        }
    }

    fun removeSavedRecipeById(recipeId: String) {
        viewModelScope.launch {
            recipeRepository.removeSavedRecipe(recipeId)
            _activeRecipeState.update { current ->
                if (current.originalRecipe?.id == recipeId) {
                    current.copy(isSaved = false)
                } else {
                    current
                }
            }
        }
    }

    fun deleteScanHistoryEntry(scanId: String) {
        viewModelScope.launch {
            recipeRepository.deleteScanHistoryEntry(scanId)
        }
    }

    fun clearAllScanHistory() {
        viewModelScope.launch {
            recipeRepository.clearAllScanHistory()
        }
    }

    // --- Cooking Mode Step Navigation ---

    fun startCookingMode() {
        _activeRecipeState.update { current ->
            val maxIndex = (current.originalRecipe?.instructions?.size ?: 1) - 1
            current.copy(currentStepIndex = current.currentStepIndex.coerceIn(0, maxIndex.coerceAtLeast(0)))
        }
    }

    fun goToNextStep(onFinishCooking: () -> Unit) {
        val snap = _activeRecipeState.value
        val steps = snap.originalRecipe?.instructions ?: return
        if (steps.isEmpty()) return
        if (snap.currentStepIndex >= steps.lastIndex) {
            _activeRecipeState.update { it.copy(completedSteps = it.completedSteps + snap.currentStepIndex) }
            onFinishCooking()
        } else {
            _activeRecipeState.update { it.copy(currentStepIndex = snap.currentStepIndex + 1) }
        }
    }

    fun goToPreviousStep() {
        _activeRecipeState.update { current ->
            if (current.currentStepIndex > 0) {
                current.copy(currentStepIndex = current.currentStepIndex - 1)
            } else {
                current
            }
        }
    }

    fun toggleStepCompleted(stepIndex: Int) {
        _activeRecipeState.update { current ->
            val next = current.completedSteps.toMutableSet()
            if (!next.add(stepIndex)) next.remove(stepIndex)
            current.copy(completedSteps = next)
        }
    }

    // --- Live Wall-Clock Cooking Timer ---

    private fun restorePersistedTimer() {
        viewModelScope.launch {
            val persisted = recipeRepository.loadTimerSnapshot() ?: return@launch
            _timerState.value = persisted
            if (persisted.phase == TimerPhase.RUNNING) {
                ensureTimerTickerRunning()
            } else if (persisted.phase == TimerPhase.COMPLETED && !persisted.completionAlertShown) {
                triggerCompletionAlertOnce()
            }
        }
    }

    fun openTimerForCurrentStep() {
        val snap = _activeRecipeState.value
        val recipe = snap.originalRecipe ?: return
        val step = recipe.instructions.getOrNull(snap.currentStepIndex) ?: return
        val existing = _timerState.value

        // Keep running/paused timer intact if already tracking this exact recipe step
        if (existing.recipeId == recipe.id &&
            existing.stepIndex == snap.currentStepIndex &&
            (existing.phase == TimerPhase.RUNNING || existing.phase == TimerPhase.PAUSED)
        ) {
            val synced = CookingTimerEngine.syncWithClock(existing)
            _timerState.value = synced
            if (synced.phase == TimerPhase.RUNNING) {
                ensureTimerTickerRunning()
            }
            return
        }

        val fresh = CookingTimerEngine.createForStep(
            recipeId = recipe.id,
            recipeTitle = recipe.dishName,
            stepIndex = snap.currentStepIndex,
            stepTitle = step.title,
            durationMinutes = step.durationMinutes,
        )
        _timerState.value = fresh
        persistTimerAsync(fresh)
    }

    fun startOrResumeTimer() {
        val next = CookingTimerEngine.startOrResume(_timerState.value)
        _timerState.value = next
        persistTimerAsync(next)
        ensureTimerTickerRunning()
    }

    fun pauseTimer() {
        val next = CookingTimerEngine.pause(_timerState.value)
        _timerState.value = next
        timerTickerJob?.cancel()
        persistTimerAsync(next)
    }

    fun resetTimer() {
        val next = CookingTimerEngine.reset(_timerState.value)
        _timerState.value = next
        timerTickerJob?.cancel()
        persistTimerAsync(next)
    }

    fun adjustTimerSeconds(deltaSec: Int) {
        val next = CookingTimerEngine.adjustDurationSeconds(_timerState.value, deltaSec)
        _timerState.value = next
        persistTimerAsync(next)
    }

    fun syncTimerNow() {
        val current = _timerState.value
        if (current.phase != TimerPhase.RUNNING) return
        val synced = CookingTimerEngine.syncWithClock(current)
        _timerState.value = synced
        if (synced.phase == TimerPhase.COMPLETED) {
            timerTickerJob?.cancel()
            triggerCompletionAlertOnce()
        }
    }

    private fun ensureTimerTickerRunning() {
        if (timerTickerJob?.isActive == true) return
        timerTickerJob = viewModelScope.launch {
            while (isActive) {
                val current = _timerState.value
                if (current.phase != TimerPhase.RUNNING) break
                val synced = CookingTimerEngine.syncWithClock(current)
                _timerState.value = synced
                if (synced.phase == TimerPhase.COMPLETED) {
                    triggerCompletionAlertOnce()
                    break
                }
                delay(400L)
            }
        }
    }

    private fun triggerCompletionAlertOnce() {
        val current = _timerState.value
        if (current.completionAlertShown) return
        val marked = current.copy(completionAlertShown = true)
        _timerState.value = marked
        persistTimerAsync(marked)
        runCatching {
            val tone = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 75)
            tone.startTone(ToneGenerator.TONE_PROP_BEEP2, 400)
            viewModelScope.launch {
                delay(550L)
                runCatching { tone.release() }
            }
        }
    }

    private fun persistTimerAsync(snapshot: CookingTimerSnapshot) {
        viewModelScope.launch {
            recipeRepository.persistTimerSnapshot(snapshot)
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerTickerJob?.cancel()
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            RecipeViewModel(container.recipeRepository) as T
    }
}
