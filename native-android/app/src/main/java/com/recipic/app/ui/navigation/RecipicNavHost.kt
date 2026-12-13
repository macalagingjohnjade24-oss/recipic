package com.recipic.app.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.recipic.app.data.local.ScanHistoryEntity
import com.recipic.app.data.model.AppearanceMode
import com.recipic.app.data.model.ChatConversationModel
import com.recipic.app.data.model.ChatMessageModel
import com.recipic.app.data.model.ChatRecipeContext
import com.recipic.app.data.model.CookingExperience
import com.recipic.app.data.model.LanguageCode
import com.recipic.app.data.model.NotificationSettings
import com.recipic.app.data.model.RecipeModel
import com.recipic.app.data.model.SoundHapticsSettings
import com.recipic.app.data.model.YouTubeVideoItem
import com.recipic.app.data.recipe.CookingTimerSnapshot
import com.recipic.app.data.repository.AiReportCategory
import com.recipic.app.data.repository.AiReportContentType
import com.recipic.app.data.repository.AiReportTarget
import com.recipic.app.data.repository.PersistedUserState
import com.recipic.app.data.repository.SavedRecipeRecord
import com.recipic.app.data.scan.ScanFailureKind
import com.recipic.app.i18n.RecipicStrings
import com.recipic.app.ui.components.AiReportDialogUiState
import com.recipic.app.ui.components.RecipicAiReportDialog
import com.recipic.app.ui.components.RecipicFloatingTabBar
import com.recipic.app.ui.screens.chat.ChatScreen
import com.recipic.app.ui.screens.chat.ChatUiState
import com.recipic.app.ui.screens.chat.ChatViewModel
import com.recipic.app.ui.screens.cooking.CookingCompleteScreen
import com.recipic.app.ui.screens.cooking.CookingModeScreen
import com.recipic.app.ui.screens.cooking.CookingTimerScreen
import com.recipic.app.ui.screens.home.HomeScreen
import com.recipic.app.ui.screens.onboarding.OnboardingIntroScreen
import com.recipic.app.ui.screens.onboarding.OnboardingSetupScreen
import com.recipic.app.ui.screens.onboarding.SplashScreen
import com.recipic.app.ui.screens.recipe.ActiveRecipeUiState
import com.recipic.app.ui.screens.recipe.AdjustServingsScreen
import com.recipic.app.ui.screens.recipe.CostBreakdownScreen
import com.recipic.app.ui.screens.recipe.RecipeDetailScreen
import com.recipic.app.ui.screens.recipe.RecipeGenerateScreen
import com.recipic.app.ui.screens.recipe.RecipeGenerationDraft
import com.recipic.app.ui.screens.recipe.RecipeSavedScreen
import com.recipic.app.ui.screens.recipe.RecipeViewModel
import com.recipic.app.ui.screens.recipe.SubstitutionsScreen
import com.recipic.app.ui.screens.scan.AnalyzingFoodScreen
import com.recipic.app.ui.screens.scan.CameraScanScreen
import com.recipic.app.ui.screens.scan.FoodResultScreen
import com.recipic.app.ui.screens.scan.GallerySelectionScreen
import com.recipic.app.ui.screens.scan.ManualCorrectionScreen
import com.recipic.app.ui.screens.scan.PhotoPreviewScreen
import com.recipic.app.ui.screens.scan.ScanErrorScreen
import com.recipic.app.ui.screens.scan.ScanLandingScreen
import com.recipic.app.ui.screens.scan.ScanPhase
import com.recipic.app.ui.screens.scan.ScanUiState
import com.recipic.app.ui.screens.scan.ScanViewModel
import com.recipic.app.ui.screens.profile.EditProfileScreen
import com.recipic.app.ui.screens.profile.ProfileAboutScreen
import com.recipic.app.ui.screens.profile.ProfileAiDisclaimerScreen
import com.recipic.app.ui.screens.profile.ProfileAllergiesScreen
import com.recipic.app.ui.screens.profile.ProfileAppearanceScreen
import com.recipic.app.ui.screens.profile.ProfileDietaryScreen
import com.recipic.app.ui.screens.profile.ProfileHelpScreen
import com.recipic.app.ui.screens.profile.ProfileHowItWorksScreen
import com.recipic.app.ui.screens.profile.ProfileLanguageScreen
import com.recipic.app.ui.screens.profile.ProfileNotificationsScreen
import com.recipic.app.ui.screens.profile.ProfilePrivacyScreen
import com.recipic.app.ui.screens.profile.ProfileScreen
import com.recipic.app.ui.screens.profile.ProfileServingsScreen
import com.recipic.app.ui.screens.profile.ProfileSoundHapticsScreen
import com.recipic.app.ui.screens.tabs.MyRecipesScreen
import com.recipic.app.ui.screens.video.CookingVideosScreen
import com.recipic.app.ui.screens.video.VideoPlayerScreen
import com.recipic.app.ui.screens.video.VideoSearchUiState
import com.recipic.app.ui.screens.video.VideoViewModel
import com.recipic.app.ui.theme.RecipicTheme

/**
 * Navigation Graph (Milestones 1 + 2 + 3):
 * - Splash -> 8-screen Figma Onboarding OR directly to Home
 * - Functional 5-tab floating navigation bar (Home, Scan, AI Chat, My Recipes, Profile)
 * - Complete Milestone 2 AI Food Scanning flow (CameraX, Photo Picker, Preview, Gemini, Correction, Errors)
 * - Complete Milestone 3 Recipe Generation, Recipe Details, Servings, Substitutions, Cost Breakdown,
 *   Saved Confirmation, Cooking Mode, Wall-Clock Live Timer, Cooking Complete, and Room My Recipes.
 */
@Composable
fun RecipicNavHost(
    userState: PersistedUserState,
    savedRecipes: List<RecipeModel>,
    savedRecords: List<SavedRecipeRecord>,
    scanHistory: List<ScanHistoryEntity>,
    scanUiState: ScanUiState,
    scanViewModel: ScanViewModel,
    generationDraft: RecipeGenerationDraft,
    activeRecipeState: ActiveRecipeUiState,
    timerState: CookingTimerSnapshot,
    recipeViewModel: RecipeViewModel,
    chatUiState: ChatUiState,
    chatMessages: List<ChatMessageModel>,
    chatConversations: List<ChatConversationModel>,
    chatViewModel: ChatViewModel,
    videoSearchState: VideoSearchUiState,
    selectedVideo: YouTubeVideoItem?,
    videoViewModel: VideoViewModel,
    aiReportState: AiReportDialogUiState,
    strings: RecipicStrings,
    onOpenAiReport: (AiReportTarget) -> Unit,
    onSubmitAiReport: (AiReportCategory, String) -> Unit,
    onDismissAiReport: () -> Unit,
    onCompleteOnboarding: suspend (
        nickname: String,
        avatarUri: String?,
        experience: CookingExperience,
        dietary: List<String>,
        allergies: List<String>,
    ) -> Unit,
    onChangeAppearance: (AppearanceMode) -> Unit,
    onChangeLanguage: (LanguageCode) -> Unit,
    onChangeDefaultServings: (Int) -> Unit,
    onUpdateProfile: suspend (nickname: String, avatarUri: String?, experience: CookingExperience) -> Unit,
    onUpdateDietary: suspend (List<String>) -> Unit,
    onUpdateAllergies: suspend (List<String>) -> Unit,
    onUpdateNotifications: suspend (NotificationSettings) -> Unit,
    onUpdateSoundHaptics: suspend (SoundHapticsSettings) -> Unit,
    onResetPreferences: () -> Unit,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: RecipicRoutes.SPLASH
    val tabs = RecipicRoutes.primaryTabs(strings)
    val isImeOpen = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    val showTabBar = currentRoute in RecipicRoutes.primaryTabRoutes && !isImeOpen

    fun navigateToTab(targetRoute: String) {
        if (targetRoute == currentRoute) return
        navController.navigate(targetRoute) {
            popUpTo(RecipicRoutes.TAB_HOME) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun launchAnalysisFlow() {
        navController.navigate(RecipicRoutes.FOOD_ANALYZING) {
            launchSingleTop = true
        }
        scanViewModel.startAnalysis(language = userState.language) { phase ->
            val destination = when (phase) {
                ScanPhase.SUCCESS -> RecipicRoutes.FOOD_RESULT
                ScanPhase.NON_FOOD -> RecipicRoutes.foodStatus("non_food")
                ScanPhase.UNCLEAR -> RecipicRoutes.foodStatus("unclear")
                else -> RecipicRoutes.foodStatus("error")
            }
            navController.navigate(destination) {
                popUpTo(RecipicRoutes.FOOD_ANALYZING) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    val colors = RecipicTheme.colors

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = RecipicRoutes.SPLASH,
                modifier = Modifier.weight(1f),
            ) {
                composable(RecipicRoutes.SPLASH) {
                    SplashScreen(
                        isHydrated = userState.isHydrated,
                        onboardingCompleted = userState.onboardingCompleted,
                        strings = strings,
                        onNavigateToOnboarding = {
                            navController.navigate(RecipicRoutes.ONBOARDING_INTRO) {
                                popUpTo(RecipicRoutes.SPLASH) { inclusive = true }
                                launchSingleTop = true
                            }
                        },
                        onNavigateToHome = {
                            navController.navigate(RecipicRoutes.TAB_HOME) {
                                popUpTo(RecipicRoutes.SPLASH) { inclusive = true }
                                launchSingleTop = true
                            }
                        },
                    )
                }

                composable(RecipicRoutes.ONBOARDING_INTRO) {
                    OnboardingIntroScreen(
                        strings = strings,
                        onContinueToSetup = {
                            navController.navigate(RecipicRoutes.ONBOARDING_SETUP) {
                                launchSingleTop = true
                            }
                        },
                    )
                }

                composable(RecipicRoutes.ONBOARDING_SETUP) {
                    OnboardingSetupScreen(
                        strings = strings,
                        initialNickname = userState.nickname,
                        initialAvatarUri = userState.profileImageUri,
                        initialExperience = userState.cookingExperience,
                        initialDietary = userState.dietaryPreferences,
                        initialAllergies = userState.allergies,
                        onPersistSetup = onCompleteOnboarding,
                        onBackToIntro = { navController.popBackStack() },
                        onStartExploring = {
                            navController.navigate(RecipicRoutes.TAB_HOME) {
                                popUpTo(0) { inclusive = true }
                                launchSingleTop = true
                            }
                        },
                    )
                }

                composable(RecipicRoutes.TAB_HOME) {
                    HomeScreen(
                        userState = userState,
                        savedRecipes = savedRecipes,
                        scanHistory = scanHistory,
                        strings = strings,
                        onOpenScanTab = { navigateToTab(RecipicRoutes.TAB_SCAN) },
                        onOpenProfileTab = { navigateToTab(RecipicRoutes.TAB_PROFILE) },
                        onOpenRecipe = { recipeId ->
                            recipeViewModel.openRecipeById(recipeId)
                            navController.navigate(RecipicRoutes.recipeDetail(recipeId)) {
                                launchSingleTop = true
                            }
                        },
                        onOpenScannedDish = { scanId ->
                            scanViewModel.openHistoricalScan(scanId, userState) {
                                navController.navigate(RecipicRoutes.FOOD_RESULT) {
                                    launchSingleTop = true
                                }
                            }
                        },
                    )
                }

                composable(RecipicRoutes.TAB_SCAN) {
                    ScanLandingScreen(
                        userState = userState,
                        strings = strings,
                        onOpenProfileTab = { navigateToTab(RecipicRoutes.TAB_PROFILE) },
                        onOpenCamera = {
                            scanViewModel.resetTransientScan()
                            navController.navigate(RecipicRoutes.FOOD_CAMERA) {
                                launchSingleTop = true
                            }
                        },
                        onOpenGallery = {
                            scanViewModel.resetTransientScan()
                            navController.navigate(RecipicRoutes.FOOD_GALLERY) {
                                launchSingleTop = true
                            }
                        },
                    )
                }

                composable(RecipicRoutes.TAB_CHAT) {
                    ChatScreen(
                        uiState = chatUiState,
                        messages = chatMessages,
                        conversations = chatConversations,
                        userState = userState,
                        strings = strings,
                        onUpdateDraft = chatViewModel::updateDraftInput,
                        onSendDraft = { chatViewModel.sendCurrentDraft(userState) },
                        onSendSuggested = { suggestion ->
                            chatViewModel.sendPrompt(suggestion, userState)
                        },
                        onRetryFailed = { chatViewModel.retryFailedPrompt(userState) },
                        onStartNewConversation = { chatViewModel.startNewConversation() },
                        onSelectConversation = chatViewModel::selectConversation,
                        onClearConversation = chatViewModel::clearActiveConversation,
                        onDeleteConversation = chatViewModel::deleteConversation,
                        onClearRecipeContext = chatViewModel::clearActiveRecipeContext,
                        onOpenRecommendedRecipe = { rec ->
                            val draftId = recipeViewModel.prepareGenerationFromRecommendation(rec, userState)
                            navController.navigate(RecipicRoutes.recipeGenerate(draftId)) {
                                launchSingleTop = true
                            }
                        },
                        onOpenCookingVideos = { dishName ->
                            videoViewModel.openSearchForDish(dishName, userState.language)
                            navController.navigate(RecipicRoutes.videos(dishName)) {
                                launchSingleTop = true
                            }
                        },
                        onOpenVideoPlayer = { video ->
                            videoViewModel.selectVideoForPlayer(video)
                            navController.navigate(RecipicRoutes.videoPlayer(video.videoId)) {
                                launchSingleTop = true
                            }
                        },
                        onReportAiMessage = { msg ->
                            onOpenAiReport(
                                AiReportTarget(
                                    contentType = AiReportContentType.CHAT_MESSAGE,
                                    contentId = msg.id,
                                    dishName = msg.recommendedRecipes.firstOrNull()?.dishName
                                        ?: chatUiState.activeRecipeContext?.dishName,
                                    excerpt = msg.message,
                                )
                            )
                        },
                    )
                }

                composable(RecipicRoutes.TAB_RECIPES) {
                    MyRecipesScreen(
                        savedRecords = savedRecords,
                        scanHistory = scanHistory,
                        strings = strings,
                        onOpenSavedRecipe = { recipeId, scanId ->
                            recipeViewModel.openRecipeById(recipeId, scanId)
                            navController.navigate(RecipicRoutes.recipeDetail(recipeId, scanId)) {
                                launchSingleTop = true
                            }
                        },
                        onRemoveSavedRecipe = { recipeId ->
                            recipeViewModel.removeSavedRecipeById(recipeId)
                        },
                        onOpenScannedDish = { scanId ->
                            scanViewModel.openHistoricalScan(scanId, userState) {
                                navController.navigate(RecipicRoutes.FOOD_RESULT) {
                                    launchSingleTop = true
                                }
                            }
                        },
                        onOpenScanLinkedRecipe = { recipeId, scanId ->
                            recipeViewModel.openRecipeById(recipeId, scanId)
                            navController.navigate(RecipicRoutes.recipeDetail(recipeId, scanId)) {
                                launchSingleTop = true
                            }
                        },
                        onDeleteScanEntry = { scanId ->
                            recipeViewModel.deleteScanHistoryEntry(scanId)
                        },
                        onClearAllScanHistory = {
                            recipeViewModel.clearAllScanHistory()
                        },
                        onOpenScanTab = { navigateToTab(RecipicRoutes.TAB_SCAN) },
                    )
                }

                composable(RecipicRoutes.TAB_PROFILE) {
                    ProfileScreen(
                        userState = userState,
                        strings = strings,
                        onOpenEditProfile = {
                            navController.navigate(RecipicRoutes.PROFILE_EDIT) { launchSingleTop = true }
                        },
                        onOpenDietary = {
                            navController.navigate(RecipicRoutes.PROFILE_DIETARY) { launchSingleTop = true }
                        },
                        onOpenAllergies = {
                            navController.navigate(RecipicRoutes.PROFILE_ALLERGIES) { launchSingleTop = true }
                        },
                        onOpenLanguage = {
                            navController.navigate(RecipicRoutes.PROFILE_LANGUAGE) { launchSingleTop = true }
                        },
                        onOpenServings = {
                            navController.navigate(RecipicRoutes.PROFILE_SERVINGS) { launchSingleTop = true }
                        },
                        onOpenNotifications = {
                            navController.navigate(RecipicRoutes.PROFILE_NOTIFICATIONS) { launchSingleTop = true }
                        },
                        onOpenAppearance = {
                            navController.navigate(RecipicRoutes.PROFILE_APPEARANCE) { launchSingleTop = true }
                        },
                        onOpenSoundHaptics = {
                            navController.navigate(RecipicRoutes.PROFILE_SOUND_HAPTICS) { launchSingleTop = true }
                        },
                        onOpenHelpSupport = {
                            navController.navigate(RecipicRoutes.PROFILE_HELP) { launchSingleTop = true }
                        },
                        onOpenAbout = {
                            navController.navigate(RecipicRoutes.PROFILE_ABOUT) { launchSingleTop = true }
                        },
                        onOpenHowItWorks = {
                            navController.navigate(RecipicRoutes.PROFILE_HOW_IT_WORKS) { launchSingleTop = true }
                        },
                        onOpenPrivacy = {
                            navController.navigate(RecipicRoutes.PROFILE_PRIVACY) { launchSingleTop = true }
                        },
                        onOpenAiDisclaimer = {
                            navController.navigate(RecipicRoutes.PROFILE_AI_DISCLAIMER) { launchSingleTop = true }
                        },
                        onClearScanHistory = { recipeViewModel.clearAllScanHistory() },
                        onResetPreferences = onResetPreferences,
                    )
                }

                // --- Milestone 2: AI Food Scanning Full-Screen Workflow ---

                composable(RecipicRoutes.FOOD_CAMERA) {
                    CameraScanScreen(
                        strings = strings,
                        isPersistingPhoto = scanUiState.isPersistingPhoto,
                        createTempCaptureFile = { scanViewModel.createTempCameraFile() },
                        onPhotoCaptured = { scanId, uri ->
                            scanViewModel.acceptPhotoUri(
                                sourceUri = uri,
                                forcedScanId = scanId,
                                deleteSourceIfTemp = true,
                                onReady = {
                                    navController.navigate(RecipicRoutes.FOOD_PREVIEW) {
                                        launchSingleTop = true
                                    }
                                },
                                onInvalidImage = {
                                    navController.navigate(RecipicRoutes.foodStatus("error")) {
                                        launchSingleTop = true
                                    }
                                },
                            )
                        },
                        onGalleryPhotoPicked = { uri ->
                            scanViewModel.acceptPhotoUri(
                                sourceUri = uri,
                                addToGalleryStrip = true,
                                onReady = {
                                    navController.navigate(RecipicRoutes.FOOD_PREVIEW) {
                                        launchSingleTop = true
                                    }
                                },
                                onInvalidImage = {
                                    navController.navigate(RecipicRoutes.foodStatus("error")) {
                                        launchSingleTop = true
                                    }
                                },
                            )
                        },
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(RecipicRoutes.FOOD_GALLERY) {
                    GallerySelectionScreen(
                        strings = strings,
                        pickedUris = scanUiState.pickedGalleryUris,
                        scanHistory = scanHistory,
                        isPersistingPhoto = scanUiState.isPersistingPhoto,
                        onPickerPhotoSelected = { uri, onPersisted ->
                            scanViewModel.acceptPhotoUri(
                                sourceUri = uri,
                                addToGalleryStrip = true,
                                onReady = onPersisted,
                                onInvalidImage = {
                                    navController.navigate(RecipicRoutes.foodStatus("error")) {
                                        launchSingleTop = true
                                    }
                                },
                            )
                        },
                        onConfirmSelection = { uriString ->
                            scanViewModel.selectPersistedPhotoForPreview(uriString)
                            navController.navigate(RecipicRoutes.FOOD_PREVIEW) {
                                launchSingleTop = true
                            }
                        },
                        onCancel = { navController.popBackStack() },
                    )
                }

                composable(RecipicRoutes.FOOD_PREVIEW) {
                    PhotoPreviewScreen(
                        imageUri = scanUiState.selectedImageUri,
                        isBusy = scanUiState.isBusy,
                        strings = strings,
                        onRetake = {
                            navController.navigate(RecipicRoutes.FOOD_CAMERA) {
                                popUpTo(RecipicRoutes.FOOD_PREVIEW) { inclusive = true }
                                launchSingleTop = true
                            }
                        },
                        onChooseAnotherUri = { uri ->
                            scanViewModel.acceptPhotoUri(
                                sourceUri = uri,
                                addToGalleryStrip = true,
                                onInvalidImage = {
                                    navController.navigate(RecipicRoutes.foodStatus("error")) {
                                        launchSingleTop = true
                                    }
                                },
                            )
                        },
                        onAnalyze = { launchAnalysisFlow() },
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(RecipicRoutes.FOOD_ANALYZING) {
                    AnalyzingFoodScreen(
                        imageUri = scanUiState.selectedImageUri,
                        phase = scanUiState.phase,
                        strings = strings,
                        onCancel = {
                            scanViewModel.cancelOngoingAnalysis()
                            navController.popBackStack()
                        },
                    )
                }

                composable(RecipicRoutes.FOOD_RESULT) {
                    FoodResultScreen(
                        result = scanUiState.activeResult,
                        confirmedHandoff = scanUiState.confirmedHandoff,
                        isSaving = scanUiState.isSavingConfirmation,
                        strings = strings,
                        onConfirmCurrentDish = {
                            val current = scanUiState.activeResult ?: return@FoodResultScreen
                            scanViewModel.confirmOrCorrectDish(
                                dishName = current.dishName,
                                source = current.source,
                                userState = userState,
                            )
                        },
                        onSelectAlternativeDish = { altDish ->
                            scanViewModel.confirmOrCorrectDish(
                                dishName = altDish,
                                source = "manual",
                                userState = userState,
                            )
                        },
                        onOpenManualCorrection = {
                            navController.navigate(RecipicRoutes.FOOD_CORRECT) {
                                launchSingleTop = true
                            }
                        },
                        onGenerateRecipe = {
                            val handoff = scanUiState.confirmedHandoff
                            val scanId = handoff?.scanId ?: scanUiState.activeResult?.scanId
                            if (!scanId.isNullOrBlank()) {
                                recipeViewModel.prepareGenerationFromHandoff(
                                    handoff = handoff,
                                    scanId = scanId,
                                    userState = userState,
                                )
                                navController.navigate(RecipicRoutes.recipeGenerate(scanId)) {
                                    launchSingleTop = true
                                }
                            }
                        },
                        onOpenTroubleshooting = {
                            navController.navigate(RecipicRoutes.foodStatus("troubleshooting")) {
                                launchSingleTop = true
                            }
                        },
                        onScanAnother = {
                            scanViewModel.resetTransientScan()
                            navController.navigate(RecipicRoutes.TAB_SCAN) {
                                popUpTo(RecipicRoutes.TAB_HOME) { inclusive = false }
                                launchSingleTop = true
                            }
                        },
                        onBackToHome = {
                            navController.navigate(RecipicRoutes.TAB_HOME) {
                                popUpTo(RecipicRoutes.TAB_HOME) { inclusive = false }
                                launchSingleTop = true
                            }
                        },
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(RecipicRoutes.FOOD_CORRECT) {
                    ManualCorrectionScreen(
                        activeResult = scanUiState.activeResult,
                        isSaving = scanUiState.isSavingConfirmation,
                        strings = strings,
                        onConfirmCorrectedDish = { correctedName ->
                            scanViewModel.confirmOrCorrectDish(
                                dishName = correctedName,
                                source = "manual",
                                userState = userState,
                                onSaved = {
                                    navController.navigate(RecipicRoutes.FOOD_RESULT) {
                                        popUpTo(RecipicRoutes.FOOD_CORRECT) { inclusive = true }
                                        launchSingleTop = true
                                    }
                                },
                            )
                        },
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(
                    route = RecipicRoutes.FOOD_STATUS,
                    arguments = listOf(navArgument("mode") { type = NavType.StringType }),
                ) { entry ->
                    val mode = entry.arguments?.getString("mode") ?: "error"
                    ScanErrorScreen(
                        mode = mode,
                        error = scanUiState.error,
                        hasPreservedPhoto = !scanUiState.selectedImageUri.isNullOrBlank(),
                        strings = strings,
                        onRetrySamePhoto = {
                            navController.popBackStack()
                            launchAnalysisFlow()
                        },
                        onOpenCamera = {
                            navController.navigate(RecipicRoutes.FOOD_CAMERA) {
                                popUpTo(RecipicRoutes.FOOD_STATUS) { inclusive = true }
                                launchSingleTop = true
                            }
                        },
                        onChooseAnotherUri = { uri ->
                            scanViewModel.acceptPhotoUri(
                                sourceUri = uri,
                                addToGalleryStrip = true,
                                onReady = {
                                    navController.navigate(RecipicRoutes.FOOD_PREVIEW) {
                                        popUpTo(RecipicRoutes.FOOD_STATUS) { inclusive = true }
                                        launchSingleTop = true
                                    }
                                },
                                onInvalidImage = {
                                    // Stay on status screen displaying invalid image feedback
                                },
                            )
                        },
                        onEnterManually = {
                            navController.navigate(RecipicRoutes.FOOD_CORRECT) {
                                launchSingleTop = true
                            }
                        },
                        onOpenDiagnosticMode = { nextMode ->
                            when (nextMode) {
                                "non_food" -> scanViewModel.setDiagnosticErrorKind(ScanFailureKind.NON_FOOD)
                                "unclear" -> scanViewModel.setDiagnosticErrorKind(ScanFailureKind.UNCLEAR)
                                else -> scanViewModel.setDiagnosticErrorKind(ScanFailureKind.NETWORK_UNAVAILABLE)
                            }
                            navController.navigate(RecipicRoutes.foodStatus(nextMode)) {
                                launchSingleTop = true
                            }
                        },
                        onReturnToScan = {
                            scanViewModel.resetTransientScan()
                            navController.navigate(RecipicRoutes.TAB_SCAN) {
                                popUpTo(RecipicRoutes.TAB_HOME) { inclusive = false }
                                launchSingleTop = true
                            }
                        },
                        onReturnHome = {
                            navController.navigate(RecipicRoutes.TAB_HOME) {
                                popUpTo(RecipicRoutes.TAB_HOME) { inclusive = false }
                                launchSingleTop = true
                            }
                        },
                        onBack = { navController.popBackStack() },
                    )
                }

                // --- Milestone 3: AI Recipe Generation, Recipe Details, & Cooking Experience ---

                composable(
                    route = RecipicRoutes.RECIPE_GENERATE,
                    arguments = listOf(navArgument("scanId") { type = NavType.StringType }),
                ) { entry ->
                    val scanId = entry.arguments?.getString("scanId").orEmpty()
                    LaunchedEffect(scanId) {
                        if (generationDraft.handoff?.scanId != scanId) {
                            val matchingHandoff = scanUiState.confirmedHandoff?.takeIf { it.scanId == scanId }
                            recipeViewModel.prepareGenerationFromHandoff(
                                handoff = matchingHandoff,
                                scanId = scanId,
                                userState = userState,
                            )
                        }
                    }
                    RecipeGenerateScreen(
                        draft = generationDraft,
                        strings = strings,
                        onUpdateServings = recipeViewModel::updateDraftServings,
                        onUpdateExperience = recipeViewModel::updateDraftExperience,
                        onToggleDietary = recipeViewModel::toggleDraftDietary,
                        onToggleAllergy = recipeViewModel::toggleDraftAllergy,
                        onUpdateLanguage = recipeViewModel::updateDraftLanguage,
                        onGenerate = {
                            recipeViewModel.startRecipeGeneration { generatedRecipeId ->
                                navController.navigate(
                                    RecipicRoutes.recipeDetail(generatedRecipeId, scanId),
                                ) {
                                    popUpTo(RecipicRoutes.RECIPE_GENERATE) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        },
                        onCancelGeneration = recipeViewModel::cancelGeneration,
                        onBack = {
                            recipeViewModel.cancelGeneration()
                            navController.popBackStack()
                        },
                    )
                }

                composable(
                    route = RecipicRoutes.RECIPE_DETAIL,
                    arguments = listOf(
                        navArgument("recipeId") { type = NavType.StringType },
                        navArgument("scanId") {
                            type = NavType.StringType
                            defaultValue = ""
                        },
                    ),
                ) { entry ->
                    val recipeId = entry.arguments?.getString("recipeId").orEmpty()
                    val scanId = entry.arguments?.getString("scanId").orEmpty().ifBlank { null }
                    LaunchedEffect(recipeId, scanId) {
                        recipeViewModel.openRecipeById(recipeId, scanId)
                    }
                    RecipeDetailScreen(
                        state = activeRecipeState,
                        userAllergies = userState.allergies,
                        strings = strings,
                        onOpenAdjustServings = {
                            navController.navigate(RecipicRoutes.recipeServings(recipeId)) {
                                launchSingleTop = true
                            }
                        },
                        onOpenCostBreakdown = {
                            navController.navigate(RecipicRoutes.recipeCost(recipeId)) {
                                launchSingleTop = true
                            }
                        },
                        onOpenSubstitutions = {
                            navController.navigate(RecipicRoutes.recipeSubstitutions(recipeId)) {
                                launchSingleTop = true
                            }
                        },
                        onToggleIngredient = recipeViewModel::toggleIngredientChecked,
                        onToggleSave = {
                            recipeViewModel.toggleSaveActiveRecipe(
                                onSavedNewly = {
                                    navController.navigate(RecipicRoutes.RECIPE_SAVED) {
                                        launchSingleTop = true
                                    }
                                },
                            )
                        },
                        onStartCooking = {
                            recipeViewModel.startCookingMode()
                            navController.navigate(RecipicRoutes.cookingMode(recipeId)) {
                                launchSingleTop = true
                            }
                        },
                        onAskAiAboutRecipe = {
                            val active = activeRecipeState.effectiveRecipe
                            if (active != null) {
                                chatViewModel.openWithRecipeContext(
                                    ChatRecipeContext(
                                        recipeId = active.id,
                                        dishName = active.dishName,
                                        servings = activeRecipeState.selectedServings,
                                        category = active.category,
                                        ingredients = active.ingredients.map { it.name },
                                    )
                                )
                                navController.navigate(RecipicRoutes.TAB_CHAT) {
                                    popUpTo(RecipicRoutes.TAB_HOME) { inclusive = false }
                                    launchSingleTop = true
                                }
                            }
                        },
                        onWatchCookingVideos = {
                            val active = activeRecipeState.effectiveRecipe
                            if (active != null) {
                                videoViewModel.openSearchForDish(active.dishName, userState.language)
                                navController.navigate(RecipicRoutes.videos(active.dishName)) {
                                    launchSingleTop = true
                                }
                            }
                        },
                        onReportAiRecipe = { recipe ->
                            onOpenAiReport(
                                AiReportTarget(
                                    contentType = AiReportContentType.GENERATED_RECIPE,
                                    contentId = recipe.id,
                                    dishName = recipe.dishName,
                                    excerpt = "${recipe.dishName}: ${recipe.description}",
                                )
                            )
                        },
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(
                    route = RecipicRoutes.RECIPE_SERVINGS,
                    arguments = listOf(navArgument("recipeId") { type = NavType.StringType }),
                ) { entry ->
                    val recipeId = entry.arguments?.getString("recipeId").orEmpty()
                    AdjustServingsScreen(
                        state = activeRecipeState,
                        strings = strings,
                        onChangeServings = recipeViewModel::setSelectedServings,
                        onStartCooking = {
                            recipeViewModel.startCookingMode()
                            navController.navigate(RecipicRoutes.cookingMode(recipeId)) {
                                launchSingleTop = true
                            }
                        },
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(
                    route = RecipicRoutes.RECIPE_SUBSTITUTIONS,
                    arguments = listOf(navArgument("recipeId") { type = NavType.StringType }),
                ) {
                    SubstitutionsScreen(
                        state = activeRecipeState,
                        userAllergies = userState.allergies,
                        strings = strings,
                        onToggleSubstitution = recipeViewModel::toggleSubstitution,
                        onBackToRecipe = { navController.popBackStack() },
                    )
                }

                composable(
                    route = RecipicRoutes.RECIPE_COST,
                    arguments = listOf(navArgument("recipeId") { type = NavType.StringType }),
                ) { entry ->
                    val recipeId = entry.arguments?.getString("recipeId").orEmpty()
                    CostBreakdownScreen(
                        state = activeRecipeState,
                        strings = strings,
                        onOpenAdjustServings = {
                            navController.navigate(RecipicRoutes.recipeServings(recipeId)) {
                                launchSingleTop = true
                            }
                        },
                        onBackToRecipe = { navController.popBackStack() },
                    )
                }

                composable(RecipicRoutes.RECIPE_SAVED) {
                    RecipeSavedScreen(
                        state = activeRecipeState,
                        strings = strings,
                        onViewSavedRecipes = {
                            navController.navigate(RecipicRoutes.TAB_RECIPES) {
                                popUpTo(RecipicRoutes.TAB_HOME) { inclusive = false }
                                launchSingleTop = true
                            }
                        },
                        onBackToRecipe = { navController.popBackStack() },
                    )
                }

                composable(
                    route = RecipicRoutes.COOKING_MODE,
                    arguments = listOf(navArgument("recipeId") { type = NavType.StringType }),
                ) { entry ->
                    val recipeId = entry.arguments?.getString("recipeId").orEmpty()
                    LaunchedEffect(recipeId) {
                        if (activeRecipeState.originalRecipe?.id != recipeId) {
                            recipeViewModel.openRecipeById(recipeId)
                        }
                    }
                    CookingModeScreen(
                        state = activeRecipeState,
                        timerState = timerState,
                        strings = strings,
                        onPreviousStep = recipeViewModel::goToPreviousStep,
                        onNextStep = {
                            recipeViewModel.goToNextStep {
                                navController.navigate(RecipicRoutes.COOKING_COMPLETE) {
                                    launchSingleTop = true
                                }
                            }
                        },
                        onToggleStepCompleted = recipeViewModel::toggleStepCompleted,
                        onOpenTimer = {
                            recipeViewModel.openTimerForCurrentStep()
                            navController.navigate(RecipicRoutes.COOKING_TIMER) {
                                launchSingleTop = true
                            }
                        },
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(RecipicRoutes.COOKING_TIMER) {
                    CookingTimerScreen(
                        timerState = timerState,
                        strings = strings,
                        onStartOrResume = recipeViewModel::startOrResumeTimer,
                        onPause = recipeViewModel::pauseTimer,
                        onReset = recipeViewModel::resetTimer,
                        onAdjustSeconds = recipeViewModel::adjustTimerSeconds,
                        onSyncClock = recipeViewModel::syncTimerNow,
                        onReturnToCooking = { navController.popBackStack() },
                    )
                }

                composable(RecipicRoutes.COOKING_COMPLETE) {
                    CookingCompleteScreen(
                        state = activeRecipeState,
                        strings = strings,
                        onBackToRecipe = {
                            val popped = navController.popBackStack(
                                route = RecipicRoutes.RECIPE_DETAIL,
                                inclusive = false,
                            )
                            if (!popped) navController.popBackStack()
                        },
                        onReturnHome = {
                            navController.navigate(RecipicRoutes.TAB_HOME) {
                                popUpTo(RecipicRoutes.TAB_HOME) { inclusive = false }
                                launchSingleTop = true
                            }
                        },
                    )
                }

                // --- Milestone 4: YouTube Cooking Videos Search & In-App Embedded Player ---

                composable(
                    route = RecipicRoutes.VIDEOS,
                    arguments = listOf(
                        navArgument("dish") {
                            type = NavType.StringType
                            defaultValue = ""
                        },
                    ),
                ) { entry ->
                    val dish = entry.arguments?.getString("dish").orEmpty()
                    LaunchedEffect(dish) {
                        if (dish.isNotBlank() &&
                            !videoSearchState.dishTitle.equals(dish, ignoreCase = true)
                        ) {
                            videoViewModel.openSearchForDish(dish, userState.language)
                        }
                    }
                    CookingVideosScreen(
                        state = videoSearchState,
                        strings = strings,
                        onUpdateQuery = videoViewModel::updateQueryInput,
                        onSubmitSearch = { videoViewModel.submitCustomSearch(userState.language) },
                        onRetry = { videoViewModel.retrySearch(userState.language) },
                        onOpenInAppPlayer = { video ->
                            videoViewModel.selectVideoForPlayer(video)
                            navController.navigate(RecipicRoutes.videoPlayer(video.videoId)) {
                                launchSingleTop = true
                            }
                        },
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(
                    route = RecipicRoutes.VIDEO_PLAYER,
                    arguments = listOf(navArgument("videoId") { type = NavType.StringType }),
                ) { entry ->
                    val videoId = entry.arguments?.getString("videoId").orEmpty()
                    val resolvedVideo = selectedVideo?.takeIf { it.videoId == videoId }
                        ?: videoViewModel.resolveVideoForPlayer(videoId)
                    VideoPlayerScreen(
                        video = resolvedVideo,
                        requestedVideoId = videoId,
                        strings = strings,
                        onBack = { navController.popBackStack() },
                    )
                }

                // --- Profile & Preferences Sub-Screens (Figma Section 10, nodes 2:110 - 2:135) ---

                composable(RecipicRoutes.PROFILE_EDIT) {
                    EditProfileScreen(
                        userState = userState,
                        strings = strings,
                        onSave = onUpdateProfile,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(RecipicRoutes.PROFILE_DIETARY) {
                    ProfileDietaryScreen(
                        userState = userState,
                        strings = strings,
                        onSave = onUpdateDietary,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(RecipicRoutes.PROFILE_ALLERGIES) {
                    ProfileAllergiesScreen(
                        userState = userState,
                        strings = strings,
                        onSave = onUpdateAllergies,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(RecipicRoutes.PROFILE_LANGUAGE) {
                    ProfileLanguageScreen(
                        userState = userState,
                        strings = strings,
                        onSelectLanguage = onChangeLanguage,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(RecipicRoutes.PROFILE_SERVINGS) {
                    ProfileServingsScreen(
                        userState = userState,
                        strings = strings,
                        onSaveServings = onChangeDefaultServings,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(RecipicRoutes.PROFILE_APPEARANCE) {
                    ProfileAppearanceScreen(
                        userState = userState,
                        strings = strings,
                        onSelectAppearance = onChangeAppearance,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(RecipicRoutes.PROFILE_NOTIFICATIONS) {
                    ProfileNotificationsScreen(
                        userState = userState,
                        strings = strings,
                        onSave = onUpdateNotifications,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(RecipicRoutes.PROFILE_SOUND_HAPTICS) {
                    ProfileSoundHapticsScreen(
                        userState = userState,
                        strings = strings,
                        onSave = onUpdateSoundHaptics,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(RecipicRoutes.PROFILE_HELP) {
                    ProfileHelpScreen(
                        strings = strings,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(RecipicRoutes.PROFILE_ABOUT) {
                    ProfileAboutScreen(
                        strings = strings,
                        onOpenHowItWorks = {
                            navController.navigate(RecipicRoutes.PROFILE_HOW_IT_WORKS) { launchSingleTop = true }
                        },
                        onOpenAiDisclaimer = {
                            navController.navigate(RecipicRoutes.PROFILE_AI_DISCLAIMER) { launchSingleTop = true }
                        },
                        onOpenPrivacy = {
                            navController.navigate(RecipicRoutes.PROFILE_PRIVACY) { launchSingleTop = true }
                        },
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(RecipicRoutes.PROFILE_HOW_IT_WORKS) {
                    ProfileHowItWorksScreen(
                        strings = strings,
                        onTryScan = { navigateToTab(RecipicRoutes.TAB_SCAN) },
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(RecipicRoutes.PROFILE_PRIVACY) {
                    ProfilePrivacyScreen(
                        strings = strings,
                        onBack = { navController.popBackStack() },
                    )
                }

                composable(RecipicRoutes.PROFILE_AI_DISCLAIMER) {
                    ProfileAiDisclaimerScreen(
                        strings = strings,
                        onBack = { navController.popBackStack() },
                    )
                }
            }

            if (showTabBar) {
                RecipicFloatingTabBar(
                    tabs = tabs,
                    selectedRoute = currentRoute,
                    onSelect = { tab -> navigateToTab(tab.route) },
                )
            }
        }

        if (aiReportState.target != null) {
            RecipicAiReportDialog(
                state = aiReportState,
                strings = strings,
                onSubmit = onSubmitAiReport,
                onDismiss = onDismissAiReport,
            )
        }
    }
}
