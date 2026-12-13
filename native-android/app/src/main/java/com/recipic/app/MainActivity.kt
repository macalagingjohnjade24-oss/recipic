package com.recipic.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.recipic.app.data.local.ScanHistoryEntity
import com.recipic.app.data.model.AppearanceMode
import com.recipic.app.data.model.CookingExperience
import com.recipic.app.data.model.LanguageCode
import com.recipic.app.data.model.NotificationSettings
import com.recipic.app.data.model.RecipeModel
import com.recipic.app.data.model.SoundHapticsSettings
import com.recipic.app.data.repository.AiReportCategory
import com.recipic.app.data.repository.AiReportSubmitResult
import com.recipic.app.data.repository.AiReportTarget
import com.recipic.app.data.repository.PersistedUserState
import com.recipic.app.di.AppContainer
import com.recipic.app.i18n.RecipicLocalization
import com.recipic.app.ui.components.AiReportDialogUiState
import com.recipic.app.ui.navigation.RecipicNavHost
import com.recipic.app.ui.screens.chat.ChatViewModel
import com.recipic.app.ui.screens.recipe.RecipeViewModel
import com.recipic.app.ui.screens.scan.ScanViewModel
import com.recipic.app.ui.screens.video.VideoViewModel
import com.recipic.app.ui.theme.RecipicTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AppShellViewModel(
    private val container: AppContainer,
) : ViewModel() {
    val userState: StateFlow<PersistedUserState> = container.userRepository
        .observeUserState()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = PersistedUserState(isHydrated = false),
        )

    val savedRecipes: StateFlow<List<RecipeModel>> = container.userRepository
        .observeSavedRecipes()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    val scanHistory: StateFlow<List<ScanHistoryEntity>> = container.userRepository
        .observeScanHistory()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    private val _aiReportState = MutableStateFlow(AiReportDialogUiState())
    val aiReportState: StateFlow<AiReportDialogUiState> = _aiReportState.asStateFlow()

    fun openAiReportDialog(target: AiReportTarget) {
        _aiReportState.value = AiReportDialogUiState(target = target)
    }

    fun dismissAiReportDialog() {
        _aiReportState.value = AiReportDialogUiState()
    }

    fun submitAiReport(category: AiReportCategory, userNote: String) {
        val current = _aiReportState.value
        val target = current.target ?: return
        if (current.isSubmitting) return

        _aiReportState.update { it.copy(isSubmitting = true, errorMessage = null) }
        viewModelScope.launch {
            when (
                val result = container.aiReportRepository.submitReport(
                    target = target,
                    category = category,
                    userNote = userNote,
                    language = userState.value.language,
                )
            ) {
                is AiReportSubmitResult.Success -> {
                    _aiReportState.update {
                        it.copy(
                            isSubmitting = false,
                            submittedReportId = result.reportId,
                            errorMessage = null,
                        )
                    }
                }
                is AiReportSubmitResult.Failure -> {
                    _aiReportState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = result.safeMessage,
                        )
                    }
                }
            }
        }
    }

    suspend fun completeOnboarding(
        nickname: String,
        avatarUri: String?,
        experience: CookingExperience,
        dietary: List<String>,
        allergies: List<String>,
    ) {
        container.userRepository.completeOnboarding(
            nickname = nickname,
            profileImageUri = avatarUri,
            cookingExperience = experience,
            dietaryPreferences = dietary,
            allergies = allergies,
        )
    }

    fun setAppearanceMode(mode: AppearanceMode) {
        viewModelScope.launch {
            container.userRepository.updateAppearance(mode)
        }
    }

    fun setLanguage(language: LanguageCode) {
        viewModelScope.launch {
            container.userRepository.updateLanguage(language)
        }
    }

    fun setDefaultServings(servings: Int) {
        viewModelScope.launch {
            container.userRepository.updateDefaultServings(servings)
        }
    }

    suspend fun updateProfile(
        nickname: String,
        avatarUri: String?,
        experience: CookingExperience,
    ) {
        container.userRepository.updateProfile(
            nickname = nickname,
            profileImageUri = avatarUri,
            cookingExperience = experience,
        )
    }

    suspend fun updateDietaryPreferences(dietary: List<String>) {
        container.userRepository.updateDietaryPreferences(dietary)
    }

    suspend fun updateAllergies(allergies: List<String>) {
        container.userRepository.updateAllergies(allergies)
    }

    suspend fun updateNotifications(settings: NotificationSettings) {
        container.userRepository.updateNotifications(settings)
    }

    suspend fun updateSoundHaptics(settings: SoundHapticsSettings) {
        container.userRepository.updateSoundHaptics(settings)
    }

    fun resetPreferences() {
        viewModelScope.launch {
            container.userRepository.resetPreferences()
        }
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            AppShellViewModel(container) as T
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as RecipicApplication).container
        val shellViewModel = ViewModelProvider(
            this,
            AppShellViewModel.Factory(container),
        )[AppShellViewModel::class.java]
        val scanViewModel = ViewModelProvider(
            this,
            ScanViewModel.Factory(container),
        )[ScanViewModel::class.java]
        val recipeViewModel = ViewModelProvider(
            this,
            RecipeViewModel.Factory(container),
        )[RecipeViewModel::class.java]
        val chatViewModel = ViewModelProvider(
            this,
            ChatViewModel.Factory(container),
        )[ChatViewModel::class.java]
        val videoViewModel = ViewModelProvider(
            this,
            VideoViewModel.Factory(container),
        )[VideoViewModel::class.java]

        setContent {
            val userState by shellViewModel.userState.collectAsStateWithLifecycle()
            val savedRecipes by shellViewModel.savedRecipes.collectAsStateWithLifecycle()
            val savedRecords by recipeViewModel.savedRecords.collectAsStateWithLifecycle()
            val scanHistory by shellViewModel.scanHistory.collectAsStateWithLifecycle()
            val scanUiState by scanViewModel.uiState.collectAsStateWithLifecycle()
            val generationDraft by recipeViewModel.generationDraft.collectAsStateWithLifecycle()
            val activeRecipeState by recipeViewModel.activeRecipeState.collectAsStateWithLifecycle()
            val timerState by recipeViewModel.timerState.collectAsStateWithLifecycle()
            val chatUiState by chatViewModel.uiState.collectAsStateWithLifecycle()
            val chatMessages by chatViewModel.messages.collectAsStateWithLifecycle()
            val chatConversations by chatViewModel.conversations.collectAsStateWithLifecycle()
            val videoSearchState by videoViewModel.searchState.collectAsStateWithLifecycle()
            val selectedVideo by videoViewModel.selectedVideo.collectAsStateWithLifecycle()
            val aiReportState by shellViewModel.aiReportState.collectAsStateWithLifecycle()
            val strings = RecipicLocalization.forLanguage(userState.language)

            val systemDark = isSystemInDarkTheme()
            val isDarkActive = when (userState.appearanceMode) {
                AppearanceMode.LIGHT -> false
                AppearanceMode.DARK -> true
                AppearanceMode.SYSTEM -> systemDark
            }

            LaunchedEffect(isDarkActive) {
                val barStyle = if (isDarkActive) {
                    SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT,
                    )
                }
                enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
            }

            RecipicTheme(appearanceMode = userState.appearanceMode) {
                RecipicNavHost(
                    userState = userState,
                    savedRecipes = savedRecipes,
                    savedRecords = savedRecords,
                    scanHistory = scanHistory,
                    scanUiState = scanUiState,
                    scanViewModel = scanViewModel,
                    generationDraft = generationDraft,
                    activeRecipeState = activeRecipeState,
                    timerState = timerState,
                    recipeViewModel = recipeViewModel,
                    chatUiState = chatUiState,
                    chatMessages = chatMessages,
                    chatConversations = chatConversations,
                    chatViewModel = chatViewModel,
                    videoSearchState = videoSearchState,
                    selectedVideo = selectedVideo,
                    videoViewModel = videoViewModel,
                    aiReportState = aiReportState,
                    strings = strings,
                    onOpenAiReport = shellViewModel::openAiReportDialog,
                    onSubmitAiReport = shellViewModel::submitAiReport,
                    onDismissAiReport = shellViewModel::dismissAiReportDialog,
                    onCompleteOnboarding = shellViewModel::completeOnboarding,
                    onChangeAppearance = shellViewModel::setAppearanceMode,
                    onChangeLanguage = shellViewModel::setLanguage,
                    onChangeDefaultServings = shellViewModel::setDefaultServings,
                    onUpdateProfile = shellViewModel::updateProfile,
                    onUpdateDietary = shellViewModel::updateDietaryPreferences,
                    onUpdateAllergies = shellViewModel::updateAllergies,
                    onUpdateNotifications = shellViewModel::updateNotifications,
                    onUpdateSoundHaptics = shellViewModel::updateSoundHaptics,
                    onResetPreferences = shellViewModel::resetPreferences,
                )
            }
        }
    }
}
