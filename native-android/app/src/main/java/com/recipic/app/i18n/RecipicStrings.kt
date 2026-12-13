package com.recipic.app.i18n

import androidx.compose.runtime.Immutable
import com.recipic.app.data.model.LanguageCode
import java.time.LocalTime
import kotlin.math.roundToInt

@Immutable
interface RecipicStrings {
    // 5 Primary Tabs
    val tabHome: String
    val tabScan: String
    val tabChat: String
    val tabRecipes: String
    val tabProfile: String

    // Common
    val back: String
    val continueLabel: String
    val cancel: String
    val viewRecipe: String
    val resetFilters: String
    val carouselLabel: String
    val estSuffix: String
    val minSuffix: String
    val servingsSuffix: String

    // Onboarding (8 screens)
    val splashTagline: String
    val slide1Eyebrow: String
    val slide1Title: String
    val slide1Sub: String
    val slide1Cta: String
    val slide2Eyebrow: String
    val slide2Title: String
    val slide2Sub: String
    val slide2Cta: String
    val slide3Eyebrow: String
    val slide3Title: String
    val slide3Sub: String
    val slide3Cta: String
    val skipIntro: String
    val step1Header: String
    val step1Eyebrow: String
    val step1Title: String
    val step1Sub: String
    val profilePicture: String
    val profilePictureSub: String
    val nicknameLabel: String
    val nicknamePlaceholder: String
    val experienceLabel: String
    val expBeginner: String
    val expBeginnerSub: String
    val expIntermediate: String
    val expIntermediateSub: String
    val expExperienced: String
    val expExperiencedSub: String
    val step2Header: String
    val step2Eyebrow: String
    val step2Title: String
    val step2Sub: String
    val step3Header: String
    val step3Eyebrow: String
    val step3Title: String
    val step3Sub: String
    val allergyCalloutTitle: String
    val allergyCalloutDesc: String
    val finishSetup: String
    val completeEyebrow: String
    val completeTitle: String
    val completeSub: String
    val startExploring: String
    val saveErrorTitle: String
    val saveErrorDesc: String

    // Home Dashboard
    val homeEyebrow: String
    val homeTitle: String
    val greetingMorning: String
    val greetingAfternoon: String
    val greetingEvening: String
    val homeSearchPlaceholder: String
    val bannerEyebrow: String
    val bannerTitle: String
    val bannerSub: String
    val scanFood: String
    val popularRecipes: String
    val seeAll: String
    val featuredRecipe: String
    val recentlyScanned: String
    val noResultsEyebrow: String
    val noResultsTitle: String
    val noResultsSub: String
    val noScansYetTitle: String
    val noScansYetSub: String

    // Other Tabs
    val scanEyebrow: String
    val scanTitle: String
    val scanSub: String
    val scanUploadGallery: String
    val scanTipTitle: String
    val scanTipSub: String
    // Milestone 2 — AI Food Scanning Flow
    val cameraHint: String
    val cameraPermissionTitle: String
    val cameraPermissionDesc: String
    val cameraPermissionPermanentDesc: String
    val grantCameraPermission: String
    val openSettings: String
    val notNow: String
    val cameraErrorTitle: String
    val cameraErrorDesc: String
    val galleryHeader: String
    val galleryEyebrow: String
    val galleryTitle: String
    val gallerySub: String
    val galleryBrowseButton: String
    val galleryBrowseMoreButton: String
    val galleryEmptyEyebrow: String
    val galleryEmptyTitle: String
    val galleryEmptyDesc: String
    val galleryConfirmSelection: String
    val previewHeader: String
    val previewEyebrow: String
    val previewTitle: String
    val previewSub: String
    val retakePhoto: String
    val chooseAnotherPhoto: String
    val analyzeFood: String
    val analyzingHeader: String
    val analyzingTitle: String
    val analyzingCheckingBackend: String
    val analyzingPreparingPhoto: String
    val analyzingWithGemini: String
    val resultHeader: String
    val resultConfirmQuestion: String
    val resultYesCorrect: String
    val resultChooseAnother: String
    val resultNotSureTitle: String
    val resultNotSureSub: String
    val resultOtherPossibilities: String
    val resultAlsoKnownAs: String
    val resultVisibleIngredients: String
    val resultConfirmMatchTitle: String
    val resultConfirmedEyebrow: String
    val resultConfirmedTitle: String
    val resultConfirmedDesc: String
    val resultScanAnother: String
    val resultBackHome: String
    val resultEmptyTitle: String
    val resultEmptyDesc: String
    val correctHeader: String
    val correctEyebrow: String
    val correctTitle: String
    val correctSub: String
    val correctPlaceholder: String
    val correctSuggestedTitle: String
    val correctConfirmDish: String
    val statusHeader: String
    val statusNonFoodEyebrow: String
    val statusNonFoodTitle: String
    val statusNonFoodDesc: String
    val statusUnclearEyebrow: String
    val statusUnclearTitle: String
    val statusUnclearDesc: String
    val statusNetworkEyebrow: String
    val statusNetworkTitle: String
    val statusNetworkDesc: String
    val statusTimeoutEyebrow: String
    val statusTimeoutTitle: String
    val statusTimeoutDesc: String
    val statusRateLimitEyebrow: String
    val statusRateLimitTitle: String
    val statusRateLimitDesc: String
    val statusConfigEyebrow: String
    val statusConfigTitle: String
    val statusConfigDesc: String
    val statusInvalidEyebrow: String
    val statusInvalidTitle: String
    val statusInvalidDesc: String
    val statusErrorEyebrow: String
    val statusErrorTitle: String
    val statusErrorDesc: String
    val statusTipTitle: String
    val statusTipDesc: String
    val statusTryAgain: String
    val statusUploadAnother: String
    val statusEnterManually: String
    val statusReturnHome: String
    val statusReturnScan: String
    val troubleshootEyebrow: String
    val troubleshootTitle: String
    val troubleshootSub: String
    val troubleshootNoFood: String
    val troubleshootNoFoodSub: String
    val troubleshootUnclear: String
    val troubleshootUnclearSub: String
    val troubleshootNetwork: String
    val troubleshootNetworkSub: String
    val troubleshootPermissions: String
    val troubleshootPermissionsSub: String
    val troubleshootStartAgain: String
    val recentScanSubtitle: String
    // Milestone 3 — AI Recipe Generation, Recipe Details, Servings, Substitutions, Cost, Cooking Mode, Timer, My Recipes
    val generateRecipeCta: String
    val generateHeader: String
    val generateEyebrow: String
    val generateTitle: String
    val generateSub: String
    val generatingEyebrow: String
    val generatingTitle: String
    val generatingSub: String
    val generateErrorEyebrow: String
    val generateErrorTitle: String
    val generateReviewPrefs: String
    val recipeHeader: String
    val prepLabel: String
    val cookLabel: String
    val totalLabel: String
    val adjustServingsLink: String
    val costBreakdownLink: String
    val ingredientsTitle: String
    val instructionsTitle: String
    val tipsTitle: String
    val startCooking: String
    val saveRecipe: String
    val savedRecipeLabel: String
    val removeSaved: String
    val substitutionsLabel: String
    val servingsHeader: String
    val servingsTitle: String
    val servingsSub: String
    val backToRecipe: String
    val substitutionsHeader: String
    val substitutionsEyebrow: String
    val substitutionsTitle: String
    val substitutionsSubPrefix: String
    val substitutionsEmptyTitle: String
    val substitutionsEmptyDesc: String
    val substitutionsApply: String
    val substitutionsApplied: String
    val substitutionsAllergyBlockedNote: String
    val substitutionsCalloutTitle: String
    val substitutionsCalloutDesc: String
    val costHeader: String
    val costTitle: String
    val costSub: String
    val costTotalLabel: String
    val costPerServingLabel: String
    val costUnavailable: String
    val costEstimateNoteTitle: String
    val costEstimateNoteDesc: String
    val savedHeader: String
    val savedEyebrow: String
    val savedTitle: String
    val savedDescSuffix: String
    val viewSavedRecipes: String
    val cookingHeader: String
    val cookingStepOf: String
    val cookingAboutMinutes: String
    val cookingStepTipFallback: String
    val cookingStepIngredients: String
    val openCookingTimer: String
    val markStepDone: String
    val stepMarkedDone: String
    val nextStep: String
    val finishCooking: String
    val timerHeader: String
    val timerTitle: String
    val timerSub: String
    val timerReady: String
    val timerRunning: String
    val timerPaused: String
    val timerComplete: String
    val timerStart: String
    val timerPause: String
    val timerResume: String
    val timerReset: String
    val returnToCooking: String
    val completeHeader: String
    val completeStepsBadge: String
    val completeCookingTitle: String
    val completeCookingDescSuffix: String
    val myRecipesSearchPlaceholder: String
    val savedRecipesTab: String
    val scanHistoryTab: String
    val savedRecipesSection: String
    val manageLabel: String
    val doneLabel: String
    val scanHistoryTitle: String
    val scanHistorySub: String
    val scanHistoryEmptyTitle: String
    val scanHistoryEmptySub: String
    val clearScanHistory: String
    val clearScanHistorySub: String
    val clearScanConfirmTitle: String
    val clearScanConfirmBody: String
    val clearAllLabel: String
    val recipeAllergyWarningTitle: String
    val recipeAllergyWarningPrefix: String
    val chatHeader: String
    val chatTitle: String
    val chatWelcome: String
    val chatPlaceholder: String
    val recipesEyebrow: String
    val recipesTitle: String
    val recipesSub: String
    val recipesEmptyTitle: String
    val recipesEmptySub: String
    val profileHeader: String
    val profileHello: String
    val profileJourney: String
    val profileAppearance: String
    val profileLanguage: String
    val profileDefaultServings: String
    val profileDietary: String
    val profileAllergies: String
    val profileExperience: String
    val watchOnYouTube: String
    // Milestone 4 — AI Cooking Assistant, YouTube Videos, In-App Player, Dish-Specific Online Images
    val chatEyebrow: String
    val chatAssistantName: String
    val chatTryAsking: String
    val chatTypingTitle: String
    val chatTypingSub: String
    val chatErrorEyebrow: String
    val chatErrorTitle: String
    val chatErrorRetry: String
    val chatNewConversation: String
    val chatConversationsTitle: String
    val chatClearConversation: String
    val chatDeleteConversation: String
    val chatClearConfirmTitle: String
    val chatClearConfirmBody: String
    val chatContextBannerPrefix: String
    val chatViewFullRecipe: String
    val chatFindCookingVideos: String
    val chatAskAboutRecipe: String
    val chatWatchCookingVideos: String
    val chatNoConversations: String
    val chatSendContentDesc: String
    val chatImageUnavailable: String
    val videosHeader: String
    val videosEyebrow: String
    val videosTitleSuffix: String
    val videosSubtitle: String
    val videosSearchPlaceholder: String
    val videosLoadingTitle: String
    val videosLoadingSub: String
    val videosEmptyTitle: String
    val videosEmptySub: String
    val videosSearchYouTube: String
    val videosErrorTitle: String
    val videosErrorSub: String
    val videosViewRecipeInstructions: String
    val videosGuideBadge: String
    val playerHeader: String
    val playerLoading: String
    val playerPlaying: String
    val playerPaused: String
    val playerReady: String
    val playerErrorInvalidId: String
    val playerErrorEmbedDisabled: String
    val playerErrorUnavailable: String
    val playerErrorAgeRestricted: String
    val playerErrorNetwork: String
    val playerOpenExternalError: String
    // Profile & Preferences (Figma Section 10, nodes 2:108 - 2:135)
    val profileMyProfile: String
    val profileEditProfile: String
    val profileEditProfileSub: String
    val profilePersonalInfo: String
    val profileCookingPreferences: String
    val profileAppSettings: String
    val profileNotifications: String
    val profileSoundHaptics: String
    val profileSupportInfo: String
    val profileHelpSupport: String
    val profileAbout: String
    val profileHowItWorks: String
    val profilePrivacy: String
    val profileAiDisclaimer: String
    val profileDataStorage: String
    val profileResetPrefs: String
    val profileResetConfirmTitle: String
    val profileResetConfirmBody: String
    val profileResetAction: String
    val profileClearHistoryDone: String
    val profileResetDone: String
    val profileLightMode: String
    val profileDarkMode: String
    val profileSystemDefault: String
    val profileSaveChanges: String
    val profileSaveLanguage: String
    val profileSaveServings: String
    val profileSavePreferences: String
    val profileSaveAllergies: String
    val profileSaveSettings: String
    val profileBackToProfile: String
    // Public Release — In-App AI Content Reporting & Privacy Policy
    val reportActionLabel: String
    val reportRecipeActionTitle: String
    val reportRecipeActionSub: String
    val reportDialogTitle: String
    val reportDialogSub: String
    val reportCatUnsafeCooking: String
    val reportCatAllergySafety: String
    val reportCatHarmful: String
    val reportCatMisleading: String
    val reportCatOther: String
    val reportNotePlaceholder: String
    val reportSubmitLabel: String
    val reportErrorTitle: String
    val reportSuccessTitle: String
    val reportSuccessBody: String
    val reportReferencePrefix: String
    val profileOpenPrivacyOnline: String
    val profilePrivacyOnlinePending: String
}

object RecipicLocalization {
    private val en: RecipicStrings = object : RecipicStrings {
        override val tabHome = "Home"
        override val tabScan = "Scan"
        override val tabChat = "AI Chat"
        override val tabRecipes = "My Recipes"
        override val tabProfile = "Profile"
        override val back = "Back"
        override val continueLabel = "Continue"
        override val cancel = "Cancel"
        override val viewRecipe = "View Recipe"
        override val resetFilters = "Reset Filters"
        override val carouselLabel = "Carousel"
        override val estSuffix = "est."
        override val minSuffix = "min"
        override val servingsSuffix = "servings"
        override val splashTagline = "Discover food. Learn to cook."
        override val slide1Eyebrow = "GET STARTED  /  01"
        override val slide1Title = "Discover What's on Your Plate"
        override val slide1Sub = "Take a photo of any dish and let Recipic help you identify it and discover how to make it."
        override val slide1Cta = "Get Started"
        override val slide2Eyebrow = "GET STARTED  /  02"
        override val slide2Title = "Learn Recipes Step by Step"
        override val slide2Sub = "Get ingredients, simple cooking instructions, and helpful tips designed for beginners."
        override val slide2Cta = "Continue"
        override val slide3Eyebrow = "GET STARTED  /  03"
        override val slide3Title = "Your Friendly Kitchen Companion"
        override val slide3Sub = "Ask questions, explore ingredients, and get cooking suggestions whenever you need help."
        override val slide3Cta = "Set Up My Profile"
        override val skipIntro = "Skip Introduction"
        override val step1Header = "Profile setup"
        override val step1Eyebrow = "SETUP  /  01 OF 03"
        override val step1Title = "Tell us about yourself"
        override val step1Sub = "A few details help tailor your cooking experience."
        override val profilePicture = "Profile picture"
        override val profilePictureSub = "Optional · Add a photo later"
        override val nicknameLabel = "Nickname"
        override val nicknamePlaceholder = "Enter your nickname"
        override val experienceLabel = "Cooking experience"
        override val expBeginner = "Beginner"
        override val expBeginnerSub = "Help me learn the basics"
        override val expIntermediate = "Intermediate"
        override val expIntermediateSub = "I know my way around a kitchen"
        override val expExperienced = "Experienced"
        override val expExperiencedSub = "I cook often and confidently"
        override val step2Header = "Preferences"
        override val step2Eyebrow = "SETUP  /  02 OF 03"
        override val step2Title = "How do you like to eat?"
        override val step2Sub = "Choose as many preferences as you like. You can change them later."
        override val step3Header = "Food restrictions"
        override val step3Eyebrow = "SETUP  /  03 OF 03"
        override val step3Title = "Allergies & restrictions"
        override val step3Sub = "Choose ingredients you'd like to avoid so Recipic can personalize suggestions."
        override val allergyCalloutTitle = "Verify allergens yourself"
        override val allergyCalloutDesc = "AI can miss allergens. Always check labels, cross-contact risks, and ingredient lists before cooking."
        override val finishSetup = "Finish Setup"
        override val completeEyebrow = "SETUP COMPLETE"
        override val completeTitle = "You're Ready to Cook!"
        override val completeSub = "Let's discover something delicious today."
        override val startExploring = "Start Exploring"
        override val saveErrorTitle = "Could not save your preferences"
        override val saveErrorDesc = "Please tap Finish Setup again to save your cooking profile."
        override val homeEyebrow = "YOUR DAILY KITCHEN"
        override val homeTitle = "What's cooking today?"
        override val greetingMorning = "Good morning"
        override val greetingAfternoon = "Good afternoon"
        override val greetingEvening = "Good evening"
        override val homeSearchPlaceholder = "Search recipes, dishes, or ingredients…"
        override val bannerEyebrow = "PHOTO → RECIPE"
        override val bannerTitle = "Have a food photo?"
        override val bannerSub = "Discover what's on your plate and learn how to cook it."
        override val scanFood = "Scan Food"
        override val popularRecipes = "Popular recipes"
        override val seeAll = "See all"
        override val featuredRecipe = "Featured recipe"
        override val recentlyScanned = "Recently scanned"
        override val noResultsEyebrow = "NO SEARCH RESULTS"
        override val noResultsTitle = "No matching recipes found"
        override val noResultsSub = "Try another dish name, ingredient, or reset the category filter."
        override val noScansYetTitle = "No dishes scanned yet"
        override val noScansYetSub = "Scan a food photo to see your recent dishes here"
        override val scanEyebrow = "AI FOOD RECOGNITION"
        override val scanTitle = "Scan your food"
        override val scanSub = "Take or upload a photo. I'll suggest what it might be."
        override val scanUploadGallery = "Upload from Gallery"
        override val scanTipTitle = "For the best match"
        override val scanTipSub = "Frame one dish, use good light, and keep the food in focus."
        override val cameraHint = "Place one dish inside the frame"
        override val cameraPermissionTitle = "Camera access needed"
        override val cameraPermissionDesc = "Recipic needs camera access so you can take a photo of your dish for AI recognition."
        override val cameraPermissionPermanentDesc = "Camera access is currently disabled for Recipic. Open Android App Settings to allow camera access, or choose a photo from your gallery instead."
        override val grantCameraPermission = "Allow Camera"
        override val openSettings = "Open App Settings"
        override val notNow = "Not Now"
        override val cameraErrorTitle = "Camera unavailable"
        override val cameraErrorDesc = "Could not start the camera preview on this device. Try again or upload a photo from your gallery."
        override val galleryHeader = "Select a photo"
        override val galleryEyebrow = "PHOTO PICKER"
        override val galleryTitle = "Your gallery"
        override val gallerySub = "Choose one clear image of the dish."
        override val galleryBrowseButton = "Browse Device Photos"
        override val galleryBrowseMoreButton = "Choose Another Device Photo"
        override val galleryEmptyEyebrow = "ANDROID PHOTO PICKER"
        override val galleryEmptyTitle = "Select a dish photo from your phone"
        override val galleryEmptyDesc = "Tap Browse Device Photos above to open the Android Photo Picker, then confirm your selection."
        override val galleryConfirmSelection = "Confirm Selection"
        override val previewHeader = "Photo preview"
        override val previewEyebrow = "REVIEW YOUR PHOTO"
        override val previewTitle = "Ready to analyze?"
        override val previewSub = "Make sure the dish is clear and centered."
        override val retakePhoto = "Retake"
        override val chooseAnotherPhoto = "Choose Another Photo"
        override val analyzeFood = "Analyze Food"
        override val analyzingHeader = "Analyzing"
        override val analyzingTitle = "Analyzing your food..."
        override val analyzingCheckingBackend = "Checking connection to Recipic AI..."
        override val analyzingPreparingPhoto = "Preparing and optimizing your photo..."
        override val analyzingWithGemini = "Looking for visual clues and comparing dishes. This may take a moment."
        override val resultHeader = "Scan result"
        override val resultConfirmQuestion = "Is this the correct dish?"
        override val resultYesCorrect = "Yes, That's Correct"
        override val resultChooseAnother = "Choose Another Dish"
        override val resultNotSureTitle = "Not Sure"
        override val resultNotSureSub = "See other possibilities or enter the dish name"
        override val resultOtherPossibilities = "Other possibilities"
        override val resultAlsoKnownAs = "Also known as"
        override val resultVisibleIngredients = "Visible ingredients"
        override val resultConfirmMatchTitle = "Please confirm the match"
        override val resultConfirmedEyebrow = "CONFIRMED & SAVED TO SCAN HISTORY"
        override val resultConfirmedTitle = "Dish confirmed"
        override val resultConfirmedDesc = "Saved with your photo in Scan History. Tap Generate Recipe below to build step-by-step instructions."
        override val resultScanAnother = "Scan Another Dish"
        override val resultBackHome = "Back to Home"
        override val resultEmptyTitle = "No scan result found"
        override val resultEmptyDesc = "Take or upload a food photo to identify a dish."
        override val correctHeader = "Correct dish"
        override val correctEyebrow = "MANUAL MATCH"
        override val correctTitle = "Choose the right dish"
        override val correctSub = "Search for a dish or select one of the suggestions."
        override val correctPlaceholder = "Type the dish name…"
        override val correctSuggestedTitle = "Suggested dishes"
        override val correctConfirmDish = "Confirm Dish"
        override val statusHeader = "Scan status"
        override val statusNonFoodEyebrow = "NO DISH FOUND"
        override val statusNonFoodTitle = "We couldn't identify a dish in this image."
        override val statusNonFoodDesc = "Try uploading a clear photograph of food."
        override val statusUnclearEyebrow = "UNCLEAR PHOTO"
        override val statusUnclearTitle = "This photo is difficult to read."
        override val statusUnclearDesc = "Move to brighter light, hold your phone steady, and keep one dish in focus."
        override val statusNetworkEyebrow = "NETWORK UNAVAILABLE"
        override val statusNetworkTitle = "Could not reach Recipic AI."
        override val statusNetworkDesc = "Your photo is preserved so you can retry once your Wi-Fi connection and backend server are reachable."
        override val statusTimeoutEyebrow = "REQUEST TIMED OUT"
        override val statusTimeoutTitle = "Analysis took too long."
        override val statusTimeoutDesc = "Your photo is still ready. Check your connection and try again."
        override val statusRateLimitEyebrow = "SERVICE BUSY"
        override val statusRateLimitTitle = "AI recognition is temporarily busy."
        override val statusRateLimitDesc = "Your photo is preserved. Wait a moment and tap Try Again."
        override val statusConfigEyebrow = "AI SETUP REQUIRED"
        override val statusConfigTitle = "AI recognition is not configured."
        override val statusConfigDesc = "Food recognition requires server-side AI credentials. Retry once configured or enter the dish name manually."
        override val statusInvalidEyebrow = "INVALID IMAGE"
        override val statusInvalidTitle = "This image cannot be analyzed."
        override val statusInvalidDesc = "Please choose a valid JPEG, PNG, or WebP photograph under 5 MB."
        override val statusErrorEyebrow = "ANALYSIS ERROR"
        override val statusErrorTitle = "Something went wrong while analyzing your photo."
        override val statusErrorDesc = "Your photo can be analyzed again. Check your connection before retrying."
        override val statusTipTitle = "A good scan starts with a clear photo"
        override val statusTipDesc = "Use natural light and avoid shadows, blur, or a busy background."
        override val statusTryAgain = "Try Again"
        override val statusUploadAnother = "Upload Another Photo"
        override val statusEnterManually = "Enter Dish Manually"
        override val statusReturnHome = "Return Home"
        override val statusReturnScan = "Return to Scan"
        override val troubleshootEyebrow = "SCAN RECOVERY"
        override val troubleshootTitle = "Couldn't confirm a match"
        override val troubleshootSub = "Choose the message that best describes the issue."
        override val troubleshootNoFood = "No food detected"
        override val troubleshootNoFoodSub = "Photo didn't clearly show a prepared dish"
        override val troubleshootUnclear = "Unclear photo"
        override val troubleshootUnclearSub = "Blurry, dark, distant, or obstructed dish"
        override val troubleshootNetwork = "Request failed"
        override val troubleshootNetworkSub = "Backend server or Wi-Fi connection issue"
        override val troubleshootPermissions = "Camera permission settings"
        override val troubleshootPermissionsSub = "Open Android app permissions settings"
        override val troubleshootStartAgain = "Start Again"
        override val recentScanSubtitle = "View scan result"
        override val generateRecipeCta = "Generate Recipe"
        override val generateHeader = "Generate recipe"
        override val generateEyebrow = "AI RECIPE GENERATOR"
        override val generateTitle = "Customize your recipe"
        override val generateSub = "Review your preferences before Recipic builds step-by-step instructions."
        override val generatingEyebrow = "PREPARING YOUR RECIPE"
        override val generatingTitle = "Creating your recipe..."
        override val generatingSub = "Building ingredients, beginner-friendly steps, swaps, and cost estimates."
        override val generateErrorEyebrow = "GENERATION FAILED"
        override val generateErrorTitle = "Could not generate recipe"
        override val generateReviewPrefs = "Recipe preferences"
        override val recipeHeader = "Recipe"
        override val prepLabel = "Prep"
        override val cookLabel = "Cook"
        override val totalLabel = "Total"
        override val adjustServingsLink = "Adjust Servings"
        override val costBreakdownLink = "Cost breakdown"
        override val ingredientsTitle = "Ingredients"
        override val instructionsTitle = "Instructions"
        override val tipsTitle = "Cooking tips"
        override val startCooking = "Start Cooking"
        override val saveRecipe = "Save Recipe"
        override val savedRecipeLabel = "Saved"
        override val removeSaved = "Remove"
        override val substitutionsLabel = "Substitutions"
        override val servingsHeader = "Adjust servings"
        override val servingsTitle = "Cook for your table"
        override val servingsSub = "Quantities and the estimated cost update as you change portions."
        override val backToRecipe = "Back to Recipe"
        override val substitutionsHeader = "Substitutions"
        override val substitutionsEyebrow = "PANTRY SWAPS"
        override val substitutionsTitle = "Make it with what you have"
        override val substitutionsSubPrefix = "Try these substitutions for"
        override val substitutionsEmptyTitle = "No safe substitutions available"
        override val substitutionsEmptyDesc = "No allergy-safe ingredient swaps were returned for this recipe."
        override val substitutionsApply = "Apply Swap"
        override val substitutionsApplied = "Applied"
        override val substitutionsAllergyBlockedNote = "Some swaps were hidden to protect against your listed allergies."
        override val substitutionsCalloutTitle = "Check for allergens"
        override val substitutionsCalloutDesc = "Substitutes may contain different allergens or cross-contact risks. Always read labels."
        override val costHeader = "Estimated cost"
        override val costTitle = "Budget breakdown"
        override val costSub = "Approximate prices in Philippine pesos. Your local market price may vary."
        override val costTotalLabel = "Estimated total"
        override val costPerServingLabel = "Per serving"
        override val costUnavailable = "Unavailable"
        override val costEstimateNoteTitle = "Approximate estimate only"
        override val costEstimateNoteDesc = "These PHP figures are AI estimates, not live supermarket prices. Items without estimates are marked unavailable."
        override val savedHeader = "Saved to collection"
        override val savedEyebrow = "COLLECTION UPDATED"
        override val savedTitle = "Recipe saved to My Recipes."
        override val savedDescSuffix = "is now available in your saved recipe collection."
        override val viewSavedRecipes = "View Saved Recipes"
        override val cookingHeader = "Cooking mode"
        override val cookingStepOf = "STEP %d OF %d"
        override val cookingAboutMinutes = "About %d minutes"
        override val cookingStepTipFallback = "Read the next step before you continue."
        override val cookingStepIngredients = "Ingredients in this step"
        override val openCookingTimer = "Open Cooking Timer"
        override val markStepDone = "Mark step complete"
        override val stepMarkedDone = "Step completed"
        override val nextStep = "Next Step"
        override val finishCooking = "Finish Cooking"
        override val timerHeader = "Cooking timer"
        override val timerTitle = "Cooking timer"
        override val timerSub = "Keep track of the time while you cook."
        override val timerReady = "Ready to start"
        override val timerRunning = "Running"
        override val timerPaused = "Paused"
        override val timerComplete = "Time's up!"
        override val timerStart = "Start"
        override val timerPause = "Pause"
        override val timerResume = "Resume"
        override val timerReset = "Reset"
        override val returnToCooking = "Return to Cooking"
        override val completeHeader = "Cooking complete"
        override val completeStepsBadge = "%d OF %d STEPS COMPLETE"
        override val completeCookingTitle = "Great job! You've finished cooking."
        override val completeCookingDescSuffix = "is ready to enjoy."
        override val myRecipesSearchPlaceholder = "Search saved recipes…"
        override val savedRecipesTab = "Saved Recipes"
        override val scanHistoryTab = "Scan History"
        override val savedRecipesSection = "Saved recipes"
        override val manageLabel = "Manage"
        override val doneLabel = "Done"
        override val scanHistoryTitle = "Scan history"
        override val scanHistorySub = "Return to dishes you've identified with Recipic."
        override val scanHistoryEmptyTitle = "No scanned dishes yet"
        override val scanHistoryEmptySub = "Scan a food photo to keep your dish history here."
        override val clearScanHistory = "Clear Scan History"
        override val clearScanHistorySub = "Review before clearing"
        override val clearScanConfirmTitle = "Clear scan history?"
        override val clearScanConfirmBody = "This removes your scan history entries. Saved recipes in My Recipes will remain intact."
        override val clearAllLabel = "Clear All"
        override val recipeAllergyWarningTitle = "Allergy alert"
        override val recipeAllergyWarningPrefix = "This dish may conflict with your listed allergies:"
        override val chatHeader = "AI Cooking Assistant"
        override val chatTitle = "Your friendly kitchen companion."
        override val chatWelcome = "Hi! I'm your Recipic cooking assistant. I can help you discover recipes, understand ingredients, and learn cooking techniques."
        override val chatPlaceholder = "Ask me anything about cooking…"
        override val recipesEyebrow = "YOUR COLLECTION"
        override val recipesTitle = "My Recipes"
        override val recipesSub = "Your favorite dishes, ready whenever you are."
        override val recipesEmptyTitle = "Your recipe collection is waiting!"
        override val recipesEmptySub = "Save recipes you love and find them here whenever you need them."
        override val profileHeader = "Profile"
        override val profileHello = "Hello"
        override val profileJourney = "Your cooking journey starts here."
        override val profileAppearance = "Appearance"
        override val profileLanguage = "Preferred Language"
        override val profileDefaultServings = "Default Servings"
        override val profileDietary = "Dietary Preferences"
        override val profileAllergies = "Allergies & Restrictions"
        override val profileExperience = "Cooking Experience"
        override val watchOnYouTube = "Watch on YouTube"
        override val chatEyebrow = "Recipic AI"
        override val chatAssistantName = "Recipic Assistant"
        override val chatTryAsking = "Try asking"
        override val chatTypingTitle = "Recipic is typing..."
        override val chatTypingSub = "Reading your question."
        override val chatErrorEyebrow = "REQUEST FAILED"
        override val chatErrorTitle = "Couldn't get an answer."
        override val chatErrorRetry = "Retry"
        override val chatNewConversation = "New Conversation"
        override val chatConversationsTitle = "Conversations"
        override val chatClearConversation = "Clear Conversation"
        override val chatDeleteConversation = "Delete"
        override val chatClearConfirmTitle = "Clear this conversation?"
        override val chatClearConfirmBody = "This removes all messages in the current chat thread. Your saved recipes and scan history stay intact."
        override val chatContextBannerPrefix = "Recipe context"
        override val chatViewFullRecipe = "View Full Recipe"
        override val chatFindCookingVideos = "Find Cooking Videos"
        override val chatAskAboutRecipe = "Ask AI about this recipe"
        override val chatWatchCookingVideos = "Watch Cooking Videos"
        override val chatNoConversations = "No previous conversations yet."
        override val chatSendContentDesc = "Send message"
        override val chatImageUnavailable = "Dish photo unavailable"
        override val videosHeader = "Cooking Videos"
        override val videosEyebrow = "YOUTUBE RECOMMENDATIONS"
        override val videosTitleSuffix = "Videos"
        override val videosSubtitle = "Beginner-friendly cooking tutorials for this dish."
        override val videosSearchPlaceholder = "Search cooking videos…"
        override val videosLoadingTitle = "Finding cooking videos..."
        override val videosLoadingSub = "Fetching verified tutorials from YouTube."
        override val videosEmptyTitle = "No cooking videos found right now."
        override val videosEmptySub = "You can still follow the recipe instructions or try searching YouTube."
        override val videosSearchYouTube = "Search YouTube"
        override val videosErrorTitle = "Couldn't load cooking videos."
        override val videosErrorSub = "Check your connection and try the video search again."
        override val videosViewRecipeInstructions = "View Recipe Instructions"
        override val videosGuideBadge = "YOUTUBE · VIDEO GUIDE"
        override val playerHeader = "Cooking Video"
        override val playerLoading = "Loading YouTube player..."
        override val playerPlaying = "Playing"
        override val playerPaused = "Paused"
        override val playerReady = "Tap play to watch"
        override val playerErrorInvalidId = "This video link appears invalid."
        override val playerErrorEmbedDisabled = "The creator disabled embedded playback for this video. You can still watch it directly on YouTube."
        override val playerErrorUnavailable = "This video is private, deleted, or unavailable right now."
        override val playerErrorAgeRestricted = "This video requires sign-in on YouTube to watch."
        override val playerErrorNetwork = "Could not load the embedded YouTube player. Check your connection or open it on YouTube."
        override val playerOpenExternalError = "Could not open YouTube on this device."
        override val profileMyProfile = "My Profile"
        override val profileEditProfile = "Edit Profile"
        override val profileEditProfileSub = "Nickname and profile photo"
        override val profilePersonalInfo = "Personal Information"
        override val profileCookingPreferences = "Cooking Preferences"
        override val profileAppSettings = "App Settings"
        override val profileNotifications = "Notifications"
        override val profileSoundHaptics = "Sound and Haptics"
        override val profileSupportInfo = "Support and Information"
        override val profileHelpSupport = "Help and Support"
        override val profileAbout = "About Recipic"
        override val profileHowItWorks = "How Recipic Works"
        override val profilePrivacy = "Privacy Policy"
        override val profileAiDisclaimer = "AI Disclaimer"
        override val profileDataStorage = "Data and Storage"
        override val profileResetPrefs = "Reset App Preferences"
        override val profileResetConfirmTitle = "Reset app preferences?"
        override val profileResetConfirmBody = "This restores language, appearance, default servings, dietary preferences, and allergies to their defaults."
        override val profileResetAction = "Reset Preferences"
        override val profileClearHistoryDone = "Scan history cleared."
        override val profileResetDone = "Preferences restored to defaults."
        override val profileLightMode = "Light Mode"
        override val profileDarkMode = "Dark Mode"
        override val profileSystemDefault = "System Default"
        override val profileSaveChanges = "Save Changes"
        override val profileSaveLanguage = "Save Language"
        override val profileSaveServings = "Save Serving Size"
        override val profileSavePreferences = "Save Preferences"
        override val profileSaveAllergies = "Save Allergies"
        override val profileSaveSettings = "Save Settings"
        override val profileBackToProfile = "Back to Profile"
        override val reportActionLabel = "Report"
        override val reportRecipeActionTitle = "Report AI-generated recipe"
        override val reportRecipeActionSub = "Flag unsafe cooking advice, allergy issues, or inaccurate content"
        override val reportDialogTitle = "Report AI content"
        override val reportDialogSub = "Help keep Recipic safe. Reports exclude your nickname and device ID."
        override val reportCatUnsafeCooking = "Unsafe cooking instructions"
        override val reportCatAllergySafety = "Allergy or dietary safety issue"
        override val reportCatHarmful = "Harmful or inappropriate content"
        override val reportCatMisleading = "Misleading or inaccurate information"
        override val reportCatOther = "Other concern"
        override val reportNotePlaceholder = "Optional details to help review this report…"
        override val reportSubmitLabel = "Submit Report"
        override val reportErrorTitle = "Report not sent"
        override val reportSuccessTitle = "Report received"
        override val reportSuccessBody = "Thank you for helping improve AI cooking safety in Recipic."
        override val reportReferencePrefix = "Reference ID:"
        override val profileOpenPrivacyOnline = "Open Full Privacy Policy Online"
        override val profilePrivacyOnlinePending = "The hosted HTTPS Privacy Policy link will appear here once published."
    }

    private val tl: RecipicStrings = object : RecipicStrings {
        override val tabHome = "Home"
        override val tabScan = "I-scan"
        override val tabChat = "AI Chat"
        override val tabRecipes = "Mga Resipi"
        override val tabProfile = "Profile"
        override val back = "Bumalik"
        override val continueLabel = "Magpatuloy"
        override val cancel = "Kanselahin"
        override val viewRecipe = "Tingnan ang Resipi"
        override val resetFilters = "I-reset ang Filter"
        override val carouselLabel = "Carousel"
        override val estSuffix = "tantiya"
        override val minSuffix = "min"
        override val servingsSuffix = "servings"
        override val splashTagline = "Tuklasin ang pagkain. Matutong magluto."
        override val slide1Eyebrow = "MAGSIMULA  /  01"
        override val slide1Title = "Alamin ang Nasa Plato Mo"
        override val slide1Sub = "Kumuha ng larawan ng kahit anong ulam at tutulungan ka ng Recipic na tukuyin at lutuin ito."
        override val slide1Cta = "Magsimula"
        override val slide2Eyebrow = "MAGSIMULA  /  02"
        override val slide2Title = "Matutong Magluto nang Sunod-sunod"
        override val slide2Sub = "Makakuha ng kumpletong sangkap, malinaw na hakbang, at tip na angkop sa baguhan."
        override val slide2Cta = "Magpatuloy"
        override val slide3Eyebrow = "MAGSIMULA  /  03"
        override val slide3Title = "Ang Iyong Kasama sa Kusina"
        override val slide3Sub = "Magtanong tungkol sa sangkap, kapalit sa kusina, at mga mungkahi sa pagluluto anumang oras."
        override val slide3Cta = "I-set Up ang Profile Ko"
        override val skipIntro = "Laktawan ang Panimula"
        override val step1Header = "Pag-set up ng profile"
        override val step1Eyebrow = "SETUP  /  01 NG 03"
        override val step1Title = "Magpakilala sa amin"
        override val step1Sub = "Makakatulong ito upang maangkop ang iyong karanasan sa pagluluto."
        override val profilePicture = "Larawan sa profile"
        override val profilePictureSub = "Opsyonal · Puwedeng magdagdag mamaya"
        override val nicknameLabel = "Palayaw"
        override val nicknamePlaceholder = "Ilagay ang iyong palayaw"
        override val experienceLabel = "Karanasan sa pagluluto"
        override val expBeginner = "Baguhan"
        override val expBeginnerSub = "Tulungan akong matuto ng mga pangunahing hakbang"
        override val expIntermediate = "Katamtaman"
        override val expIntermediateSub = "Sanay na akong gumalaw sa kusina"
        override val expExperienced = "Sanay na"
        override val expExperiencedSub = "Madalas at kumpiyansa akong magluto"
        override val step2Header = "Mga Kagustuhan"
        override val step2Eyebrow = "SETUP  /  02 NG 03"
        override val step2Title = "Ano ang gusto mong kainin?"
        override val step2Sub = "Pumili ng lahat ng naaangkop. Puwede mo itong baguhin anumang oras."
        override val step3Header = "Mga bawal na pagkain"
        override val step3Eyebrow = "SETUP  /  03 NG 03"
        override val step3Title = "Allergy at bawal na pagkain"
        override val step3Sub = "Piliin ang mga sangkap na gusto mong iwasan para maangkop ng Recipic ang mungkahi."
        override val allergyCalloutTitle = "Suriin mismo ang mga allergen"
        override val allergyCalloutDesc = "Maaaring may makaligtaang allergen ang AI. Laging basahin ang label ng sangkap bago magluto."
        override val finishSetup = "Tapusin ang Setup"
        override val completeEyebrow = "TAPOS NA ANG SETUP"
        override val completeTitle = "Handa Ka Nang Magluto!"
        override val completeSub = "Tuklasin natin ang masarap na lulutuin ngayon."
        override val startExploring = "Simulan ang Paggalugad"
        override val saveErrorTitle = "Hindi na-save ang iyong mga kagustuhan"
        override val saveErrorDesc = "Pindutin muli ang Tapusin ang Setup upang i-save ang iyong profile."
        override val homeEyebrow = "ARAW-ARAW NA KUSINA"
        override val homeTitle = "Anong lulutuin ngayon?"
        override val greetingMorning = "Magandang umaga"
        override val greetingAfternoon = "Magandang hapon"
        override val greetingEvening = "Magandang gabi"
        override val homeSearchPlaceholder = "Maghanap ng resipi, ulam, o sangkap…"
        override val bannerEyebrow = "LARAWAN → RESIPI"
        override val bannerTitle = "May larawan ng pagkain?"
        override val bannerSub = "Alamin kung anong ulam ito at matutong lutuin ito."
        override val scanFood = "I-scan ang Pagkain"
        override val popularRecipes = "Mga sikat na resipi"
        override val seeAll = "Tingnan lahat"
        override val featuredRecipe = "Tampok na resipi"
        override val recentlyScanned = "Kamakailang na-scan"
        override val noResultsEyebrow = "WALANG RESULTA"
        override val noResultsTitle = "Walang nahanap na resipi"
        override val noResultsSub = "Subukan ang ibang pangalan ng ulam o sangkap."
        override val noScansYetTitle = "Wala pang na-scan na ulam"
        override val noScansYetSub = "Mag-scan ng larawan ng pagkain upang makita dito"
        override val scanEyebrow = "AI FOOD RECOGNITION"
        override val scanTitle = "I-scan ang pagkain"
        override val scanSub = "Kumuha o mag-upload ng larawan para matukoy ang ulam."
        override val scanUploadGallery = "Pumili sa Gallery"
        override val scanTipTitle = "Para sa mas malinaw na resulta"
        override val scanTipSub = "Isang ulam lang sa frame, maliwanag ang ilaw, at malinaw ang kuha."
        override val cameraHint = "Ilagay ang isang ulam sa loob ng frame"
        override val cameraPermissionTitle = "Kailangan ng pahintulot sa camera"
        override val cameraPermissionDesc = "Kailangan ng Recipic ang camera upang makakuha ka ng larawan ng iyong pagkain para sa AI recognition."
        override val cameraPermissionPermanentDesc = "Naka-off ang pahintulot sa camera para sa Recipic. Buksan ang App Settings upang pahintulutan ito, o pumili na lang ng larawan sa gallery."
        override val grantCameraPermission = "Pahintulutan ang Camera"
        override val openSettings = "Buksan ang Settings"
        override val notNow = "Hindi Muna"
        override val cameraErrorTitle = "Hindi magamit ang camera"
        override val cameraErrorDesc = "Hindi mabuksan ang camera sa device na ito. Subukan muli o pumili ng larawan mula sa gallery."
        override val galleryHeader = "Pumili ng larawan"
        override val galleryEyebrow = "PHOTO PICKER"
        override val galleryTitle = "Iyong gallery"
        override val gallerySub = "Pumili ng isang malinaw na larawan ng ulam."
        override val galleryBrowseButton = "Pumili ng Larawan sa Phone"
        override val galleryBrowseMoreButton = "Pumili ng Ibang Larawan"
        override val galleryEmptyEyebrow = "ANDROID PHOTO PICKER"
        override val galleryEmptyTitle = "Pumili ng larawan ng ulam sa iyong phone"
        override val galleryEmptyDesc = "Pindutin ang Pumili ng Larawan sa Phone sa itaas upang buksan ang Android Photo Picker."
        override val galleryConfirmSelection = "Kumpirmahin ang Napili"
        override val previewHeader = "Preview ng larawan"
        override val previewEyebrow = "SURIIN ANG LARAWAN"
        override val previewTitle = "Handa nang suriin?"
        override val previewSub = "Siguraduhing malinaw at nasa gitna ang ulam."
        override val retakePhoto = "Kumuha Muli"
        override val chooseAnotherPhoto = "Pumili ng Ibang Larawan"
        override val analyzeFood = "Suriin ang Pagkain"
        override val analyzingHeader = "Sinusuri"
        override val analyzingTitle = "Sinusuri ang iyong pagkain..."
        override val analyzingCheckingBackend = "Sinusuri ang koneksyon sa Recipic AI..."
        override val analyzingPreparingPhoto = "Inihahanda at inaayos ang iyong larawan..."
        override val analyzingWithGemini = "Naghahanap ng mga detalye at inihahambing ang mga ulam. Maaaring tumagal ito nang sandali."
        override val resultHeader = "Resulta ng scan"
        override val resultConfirmQuestion = "Tama ba ang ulam na ito?"
        override val resultYesCorrect = "Oo, Tama Ito"
        override val resultChooseAnother = "Pumili ng Ibang Ulam"
        override val resultNotSureTitle = "Hindi Sigurado"
        override val resultNotSureSub = "Tingnan ang ibang mungkahi o ilagay ang pangalan ng ulam"
        override val resultOtherPossibilities = "Iba pang posibleng ulam"
        override val resultAlsoKnownAs = "Kilala rin bilang"
        override val resultVisibleIngredients = "Mga nakikitang sangkap"
        override val resultConfirmMatchTitle = "Pakikumpirma ang tugma"
        override val resultConfirmedEyebrow = "KUMPIRMADO AT NAKA-SAVE SA SCAN HISTORY"
        override val resultConfirmedTitle = "Nakumpirma ang ulam"
        override val resultConfirmedDesc = "Naka-save na kasama ang larawan sa Scan History. Pindutin ang Gumawa ng Resipi sa ibaba para sa step-by-step na gabay."
        override val resultScanAnother = "Mag-scan ng Ibang Ulam"
        override val resultBackHome = "Bumalik sa Home"
        override val resultEmptyTitle = "Walang nahanap na resulta ng scan"
        override val resultEmptyDesc = "Kumuha o mag-upload ng larawan ng pagkain upang matukoy ang ulam."
        override val correctHeader = "Itama ang ulam"
        override val correctEyebrow = "MANUAL NA PAGPILI"
        override val correctTitle = "Piliin ang tamang ulam"
        override val correctSub = "Maghanap ng ulam o pumili mula sa mga mungkahi."
        override val correctPlaceholder = "Isulat ang pangalan ng ulam…"
        override val correctSuggestedTitle = "Mga iminungkahing ulam"
        override val correctConfirmDish = "Kumpirmahin ang Ulam"
        override val statusHeader = "Katayuan ng scan"
        override val statusNonFoodEyebrow = "WALANG NAKITANG ULAM"
        override val statusNonFoodTitle = "Hindi kami nakatukoy ng ulam sa larawang ito."
        override val statusNonFoodDesc = "Subukang mag-upload ng malinaw na larawan ng pagkain."
        override val statusUnclearEyebrow = "MALABONG LARAWAN"
        override val statusUnclearTitle = "Mahirap basahin ang larawang ito."
        override val statusUnclearDesc = "Lumipat sa mas maliwanag na lugar, hawakan nang maayos ang phone, at itutok sa isang ulam."
        override val statusNetworkEyebrow = "WALANG KONEKSYON"
        override val statusNetworkTitle = "Hindi maabot ang Recipic AI."
        override val statusNetworkDesc = "Naka-save ang iyong larawan upang masubukan muli kapag may Wi-Fi at gumagana ang backend server."
        override val statusTimeoutEyebrow = "NAUBOS ANG ORAS"
        override val statusTimeoutTitle = "Masyadong matagal ang pagsusuri."
        override val statusTimeoutDesc = "Handa pa rin ang iyong larawan. Suriin ang koneksyon at subukan muli."
        override val statusRateLimitEyebrow = "ABALA ANG SERBISYO"
        override val statusRateLimitTitle = "Pansamantalang abala ang AI recognition."
        override val statusRateLimitDesc = "Naka-save ang iyong larawan. Maghintay nang sandali at pindutin ang Subukan Muli."
        override val statusConfigEyebrow = "KAILANGAN NG AI SETUP"
        override val statusConfigTitle = "Hindi naka-configure ang AI recognition."
        override val statusConfigDesc = "Kailangan ng server-side AI credentials. Subukan muli kapag handa na o ilagay nang mano-mano ang ulam."
        override val statusInvalidEyebrow = "HINDI WASTONG LARAWAN"
        override val statusInvalidTitle = "Hindi masuri ang larawang ito."
        override val statusInvalidDesc = "Pumili ng wastong JPEG, PNG, o WebP na larawan na mas mababa sa 5 MB."
        override val statusErrorEyebrow = "MAY ERROR SA PAGSUSURI"
        override val statusErrorTitle = "May naganap na error habang sinusuri ang iyong larawan."
        override val statusErrorDesc = "Maaaring suriin muli ang iyong larawan. Suriin ang koneksyon bago subukan ulit."
        override val statusTipTitle = "Nagsisimula ang magandang scan sa malinaw na larawan"
        override val statusTipDesc = "Gumamit ng natural na ilaw at iwasan ang anino, labo, o magulong background."
        override val statusTryAgain = "Subukan Muli"
        override val statusUploadAnother = "Mag-upload ng Ibang Larawan"
        override val statusEnterManually = "Ilagay Nang Mano-mano"
        override val statusReturnHome = "Bumalik sa Home"
        override val statusReturnScan = "Bumalik sa Scan"
        override val troubleshootEyebrow = "TULONG SA SCAN"
        override val troubleshootTitle = "Hindi makumpirma ang tugma"
        override val troubleshootSub = "Piliin ang mensaheng pinakatumutugma sa nangyari."
        override val troubleshootNoFood = "Walang natukoy na pagkain"
        override val troubleshootNoFoodSub = "Hindi malinaw na nagpakita ng ulam ang larawan"
        override val troubleshootUnclear = "Malabong larawan"
        override val troubleshootUnclearSub = "Malabo, madilim, malayo, o natatakpan ang ulam"
        override val troubleshootNetwork = "Nabigo ang request"
        override val troubleshootNetworkSub = "Problema sa backend server o koneksyon sa Wi-Fi"
        override val troubleshootPermissions = "Settings ng pahintulot sa camera"
        override val troubleshootPermissionsSub = "Buksan ang Android app permissions settings"
        override val troubleshootStartAgain = "Magsimula Muli"
        override val recentScanSubtitle = "Tingnan ang resulta"
        override val generateRecipeCta = "Gumawa ng Resipi"
        override val generateHeader = "Gumawa ng resipi"
        override val generateEyebrow = "AI RECIPE GENERATOR"
        override val generateTitle = "Iangkop ang resipi mo"
        override val generateSub = "Suriin ang iyong mga kagustuhan bago gawin ang sunod-sunod na hakbang."
        override val generatingEyebrow = "INIHAHANDA ANG RESIPI"
        override val generatingTitle = "Ginagawa ang iyong resipi..."
        override val generatingSub = "Inihahanda ang mga sangkap, hakbang sa pagluluto, kapalit, at tantiya ng gastos."
        override val generateErrorEyebrow = "NABIGO ANG PAGGAWA"
        override val generateErrorTitle = "Hindi nagawa ang resipi"
        override val generateReviewPrefs = "Mga kagustuhan sa resipi"
        override val recipeHeader = "Resipi"
        override val prepLabel = "Handa"
        override val cookLabel = "Luto"
        override val totalLabel = "Kabuuan"
        override val adjustServingsLink = "Ayusin ang Serving"
        override val costBreakdownLink = "Detalye ng gastos"
        override val ingredientsTitle = "Mga sangkap"
        override val instructionsTitle = "Mga hakbang"
        override val tipsTitle = "Mga tip sa pagluluto"
        override val startCooking = "Simulan ang Pagluluto"
        override val saveRecipe = "I-save ang Resipi"
        override val savedRecipeLabel = "Naka-save"
        override val removeSaved = "Alisin"
        override val substitutionsLabel = "Mga kapalit"
        override val servingsHeader = "Ayusin ang serving"
        override val servingsTitle = "Magluto para sa hapag"
        override val servingsSub = "Kusang nagbabago ang sukat at tantiya ng gastos habang binabago ang serving."
        override val backToRecipe = "Bumalik sa Resipi"
        override val substitutionsHeader = "Mga kapalit"
        override val substitutionsEyebrow = "KAPALIT SA KUSINA"
        override val substitutionsTitle = "Lutuin gamit ang meron ka"
        override val substitutionsSubPrefix = "Subukan ang mga kapalit na ito para sa"
        override val substitutionsEmptyTitle = "Walang ligtas na kapalit"
        override val substitutionsEmptyDesc = "Walang nakitang ligtas na kapalit na sangkap para sa resiping ito."
        override val substitutionsApply = "Gamitin"
        override val substitutionsApplied = "Ginamit"
        override val substitutionsAllergyBlockedNote = "May mga kapalit na itinago upang maprotektahan ka sa iyong mga allergy."
        override val substitutionsCalloutTitle = "Suriin ang mga allergen"
        override val substitutionsCalloutDesc = "Maaaring may ibang allergen ang mga kapalit. Laging basahin ang label bago gamitin."
        override val costHeader = "Tantiya ng gastos"
        override val costTitle = "Detalye ng badyet"
        override val costSub = "Tantiyang presyo sa Philippine peso. Maaaring mag-iba sa iyong lokal na palengke."
        override val costTotalLabel = "Tantiyang kabuuan"
        override val costPerServingLabel = "Bawat serving"
        override val costUnavailable = "Walang presyo"
        override val costEstimateNoteTitle = "Tantiya lamang ito"
        override val costEstimateNoteDesc = "Ang halagang ito sa PHP ay tantiya lamang ng AI at hindi live na presyo sa tindahan."
        override val savedHeader = "Na-save sa koleksyon"
        override val savedEyebrow = "NA-UPDATE ANG KOLEKSYON"
        override val savedTitle = "Na-save ang resipi sa Mga Resipi."
        override val savedDescSuffix = "ay makikita na ngayon sa iyong mga naka-save na resipi."
        override val viewSavedRecipes = "Tingnan ang Mga Resipi"
        override val cookingHeader = "Cooking mode"
        override val cookingStepOf = "HAKBANG %d NG %d"
        override val cookingAboutMinutes = "Mga %d minuto"
        override val cookingStepTipFallback = "Basahin ang susunod na hakbang bago magpatuloy."
        override val cookingStepIngredients = "Mga sangkap sa hakbang na ito"
        override val openCookingTimer = "Buksan ang Timer"
        override val markStepDone = "Markahang tapos"
        override val stepMarkedDone = "Tapos na ang hakbang"
        override val nextStep = "Susunod"
        override val finishCooking = "Tapusin ang Pagluluto"
        override val timerHeader = "Timer sa pagluluto"
        override val timerTitle = "Timer sa pagluluto"
        override val timerSub = "Subaybayan ang oras habang nagluluto."
        override val timerReady = "Handa nang magsimula"
        override val timerRunning = "Tumatakbo"
        override val timerPaused = "Naka-pause"
        override val timerComplete = "Tapos na ang oras!"
        override val timerStart = "Simulan"
        override val timerPause = "I-pause"
        override val timerResume = "Ipagpatuloy"
        override val timerReset = "I-reset"
        override val returnToCooking = "Bumalik sa Pagluluto"
        override val completeHeader = "Tapos nang magluto"
        override val completeStepsBadge = "%d NG %d HAKBANG TAPOS"
        override val completeCookingTitle = "Magaling! Tapos ka nang magluto."
        override val completeCookingDescSuffix = "ay handa nang kainin."
        override val myRecipesSearchPlaceholder = "Maghanap sa mga naka-save na resipi…"
        override val savedRecipesTab = "Mga Naka-save"
        override val scanHistoryTab = "Kasaysayan ng Scan"
        override val savedRecipesSection = "Mga naka-save na resipi"
        override val manageLabel = "Pamahalaan"
        override val doneLabel = "Tapos"
        override val scanHistoryTitle = "Kasaysayan ng scan"
        override val scanHistorySub = "Balikan ang mga ulam na natukoy gamit ang Recipic."
        override val scanHistoryEmptyTitle = "Wala pang na-scan na ulam"
        override val scanHistoryEmptySub = "Mag-scan ng larawan ng pagkain upang makita dito."
        override val clearScanHistory = "Burahin ang Scan History"
        override val clearScanHistorySub = "Suriin bago burahin"
        override val clearScanConfirmTitle = "Burahin ang kasaysayan ng scan?"
        override val clearScanConfirmBody = "Aalisin nito ang mga nakaraang scan. Mananatili ang mga naka-save na resipi."
        override val clearAllLabel = "Burahin Lahat"
        override val recipeAllergyWarningTitle = "Babala sa allergy"
        override val recipeAllergyWarningPrefix = "Maaaring tumama ito sa iyong mga allergy:"
        override val chatHeader = "AI Cooking Assistant"
        override val chatTitle = "Ang iyong kasama sa kusina."
        override val chatWelcome = "Kumusta! Ako ang iyong Recipic cooking assistant. Matutulungan kita sa mga resipi, sangkap, at pagluluto."
        override val chatPlaceholder = "Magtanong kahit ano tungkol sa pagluluto…"
        override val recipesEyebrow = "IYONG KOLEKSYON"
        override val recipesTitle = "Mga Resipi Ko"
        override val recipesSub = "Mga paboritong ulam, handa anumang oras."
        override val recipesEmptyTitle = "Wala pang naka-save na resipi"
        override val recipesEmptySub = "I-save ang mga paboritong resipi upang madaling mahanap dito."
        override val profileHeader = "Profile"
        override val profileHello = "Kumusta"
        override val profileJourney = "Dito nagsisimula ang iyong pagluluto."
        override val profileAppearance = "Hitsura at Tema"
        override val profileLanguage = "Wika"
        override val profileDefaultServings = "Karaniwang Bilang ng Serving"
        override val profileDietary = "Mga Kagustuhan sa Diyeta"
        override val profileAllergies = "Allergy at Bawal na Pagkain"
        override val profileExperience = "Karanasan sa Pagluluto"
        override val watchOnYouTube = "Panoorin sa YouTube"
        override val chatEyebrow = "Recipic AI"
        override val chatAssistantName = "Recipic Assistant"
        override val chatTryAsking = "Subukang itanong"
        override val chatTypingTitle = "Nagta-type ang Recipic..."
        override val chatTypingSub = "Binabasa ang iyong tanong."
        override val chatErrorEyebrow = "NABIGO ANG HILING"
        override val chatErrorTitle = "Hindi nakakuha ng sagot."
        override val chatErrorRetry = "Subukan Ulit"
        override val chatNewConversation = "Bagong Usapan"
        override val chatConversationsTitle = "Mga Usapan"
        override val chatClearConversation = "Burahin ang Usapan"
        override val chatDeleteConversation = "Burahin"
        override val chatClearConfirmTitle = "Burahin ang usapang ito?"
        override val chatClearConfirmBody = "Tatanggalin nito ang mga mensahe sa kasalukuyang usapan. Mananatiling ligtas ang iyong mga naka-save na resipi."
        override val chatContextBannerPrefix = "Konteksto ng resipi"
        override val chatViewFullRecipe = "Tingnan ang Buong Resipi"
        override val chatFindCookingVideos = "Maghanap ng Video sa Pagluluto"
        override val chatAskAboutRecipe = "Magtanong sa AI tungkol sa resiping ito"
        override val chatWatchCookingVideos = "Manood ng Video sa Pagluluto"
        override val chatNoConversations = "Wala pang nakaraang usapan."
        override val chatSendContentDesc = "Ipadala ang mensahe"
        override val chatImageUnavailable = "Walang larawan ng ulam"
        override val videosHeader = "Mga Video sa Pagluluto"
        override val videosEyebrow = "MGA MUNGKAHI MULA SA YOUTUBE"
        override val videosTitleSuffix = "Mga Video"
        override val videosSubtitle = "Mga gabay na video sa pagluluto para sa ulam na ito."
        override val videosSearchPlaceholder = "Maghanap ng video sa pagluluto…"
        override val videosLoadingTitle = "Naghahanap ng mga video..."
        override val videosLoadingSub = "Kinukuha ang mga aktwal na tutorial mula sa YouTube."
        override val videosEmptyTitle = "Walang nahanap na video ngayon."
        override val videosEmptySub = "Maaari mo pa ring sundan ang mga hakbang ng resipi o maghanap sa YouTube."
        override val videosSearchYouTube = "Maghanap sa YouTube"
        override val videosErrorTitle = "Hindi ma-load ang mga video."
        override val videosErrorSub = "Suriin ang iyong koneksyon at subukang muli."
        override val videosViewRecipeInstructions = "Tingnan ang Mga Hakbang ng Resipi"
        override val videosGuideBadge = "YOUTUBE · GABAY NA VIDEO"
        override val playerHeader = "Video sa Pagluluto"
        override val playerLoading = "Nilo-load ang YouTube player..."
        override val playerPlaying = "Nagpe-play"
        override val playerPaused = "Naka-pause"
        override val playerReady = "Pindutin ang play upang manood"
        override val playerErrorInvalidId = "Mukhang hindi wasto ang link ng video na ito."
        override val playerErrorEmbedDisabled = "Naka-off ang pag-embed para sa video na ito. Maaari mo pa rin itong panoorin sa YouTube."
        override val playerErrorUnavailable = "Pribado, nabura, o hindi magamit ang video na ito ngayon."
        override val playerErrorAgeRestricted = "Kailangan mag-sign in sa YouTube upang mapanood ang video na ito."
        override val playerErrorNetwork = "Hindi ma-load ang YouTube player. Suriin ang koneksyon o buksan ito sa YouTube."
        override val playerOpenExternalError = "Hindi mabuksan ang YouTube sa device na ito."
        override val profileMyProfile = "Aking Profile"
        override val profileEditProfile = "I-edit ang Profile"
        override val profileEditProfileSub = "Palayaw at larawan sa profile"
        override val profilePersonalInfo = "Personal na Impormasyon"
        override val profileCookingPreferences = "Mga Kagustuhan sa Pagluluto"
        override val profileAppSettings = "Mga Setting ng App"
        override val profileNotifications = "Mga Abiso"
        override val profileSoundHaptics = "Tunog at Haptics"
        override val profileSupportInfo = "Tulong at Impormasyon"
        override val profileHelpSupport = "Tulong at Suporta"
        override val profileAbout = "Tungkol sa Recipic"
        override val profileHowItWorks = "Paano Gumagana ang Recipic"
        override val profilePrivacy = "Patakaran sa Privacy"
        override val profileAiDisclaimer = "Paalala tungkol sa AI"
        override val profileDataStorage = "Data at Imbakan"
        override val profileResetPrefs = "I-reset ang Mga Setting"
        override val profileResetConfirmTitle = "I-reset ang mga kagustuhan?"
        override val profileResetConfirmBody = "Ibabalik nito ang wika, tema, default na servings, diyeta, at allergy sa default."
        override val profileResetAction = "I-reset"
        override val profileClearHistoryDone = "Nabura na ang kasaysayan ng scan."
        override val profileResetDone = "Naibalik na sa default ang mga setting."
        override val profileLightMode = "Light Mode"
        override val profileDarkMode = "Dark Mode"
        override val profileSystemDefault = "Default ng System"
        override val profileSaveChanges = "I-save ang Pagbabago"
        override val profileSaveLanguage = "I-save ang Wika"
        override val profileSaveServings = "I-save ang Serving Size"
        override val profileSavePreferences = "I-save ang Mga Kagustuhan"
        override val profileSaveAllergies = "I-save ang Mga Allergy"
        override val profileSaveSettings = "I-save ang Mga Setting"
        override val profileBackToProfile = "Bumalik sa Profile"
        override val reportActionLabel = "I-report"
        override val reportRecipeActionTitle = "I-report ang resiping gawa ng AI"
        override val reportRecipeActionSub = "Mag-ulat ng hindi ligtas na gabay sa pagluluto, isyu sa allergy, o maling impormasyon"
        override val reportDialogTitle = "I-report ang nilalaman ng AI"
        override val reportDialogSub = "Tumulong na panatilihing ligtas ang Recipic. Hindi isinasama ang iyong palayaw o device ID."
        override val reportCatUnsafeCooking = "Hindi ligtas na hakbang sa pagluluto"
        override val reportCatAllergySafety = "Isyu sa allergy o kaligtasan sa diyeta"
        override val reportCatHarmful = "Mapanganib o hindi angkop na nilalaman"
        override val reportCatMisleading = "Maling impormasyon o nakakalito"
        override val reportCatOther = "Iba pang alalahanin"
        override val reportNotePlaceholder = "Opsyonal na detalye para sa pagsusuri…"
        override val reportSubmitLabel = "Ipadala ang Report"
        override val reportErrorTitle = "Hindi naipadala ang report"
        override val reportSuccessTitle = "Natanggap ang report"
        override val reportSuccessBody = "Salamat sa pagtulong na mapabuti ang kaligtasan ng AI sa Recipic."
        override val reportReferencePrefix = "Reference ID:"
        override val profileOpenPrivacyOnline = "Buksan ang Buong Patakaran sa Privacy Online"
        override val profilePrivacyOnlinePending = "Lalabas dito ang naka-host na HTTPS link ng Patakaran sa Privacy kapag na-publish na."
    }

    private val ceb: RecipicStrings = object : RecipicStrings {
        override val tabHome = "Home"
        override val tabScan = "I-scan"
        override val tabChat = "AI Chat"
        override val tabRecipes = "Mga Resipi"
        override val tabProfile = "Profile"
        override val back = "Balik"
        override val continueLabel = "Padayon"
        override val cancel = "Kanselahon"
        override val viewRecipe = "Tan-awa ang Resipi"
        override val resetFilters = "I-reset ang Filter"
        override val carouselLabel = "Carousel"
        override val estSuffix = "bana-bana"
        override val minSuffix = "min"
        override val servingsSuffix = "servings"
        override val splashTagline = "Diskobreha ang pagkaon. Kat-oni ang pagluto."
        override val slide1Eyebrow = "SUGDI  /  01"
        override val slide1Title = "Hibal-i ang Naa sa Imong Plato"
        override val slide1Sub = "Pagkuha og litrato sa bisan unsang sud-an ug tabangan ka sa Recipic nga mailhan ug maluto kini."
        override val slide1Cta = "Sugdi Karon"
        override val slide2Eyebrow = "SUGDI  /  02"
        override val slide2Title = "Kat-oni ang Resipi Lakang-lakang"
        override val slide2Sub = "Makakuha og klarong sagol, sayon nga pamaagi sa pagluto, ug mga tip alang sa bag-o pa."
        override val slide2Cta = "Padayon"
        override val slide3Eyebrow = "SUGDI  /  03"
        override val slide3Title = "Imong Higala sa Kusina"
        override val slide3Sub = "Pangutana bahin sa mga sagol, puli sa kusina, ug sugyot sa pagluto bisan kanus-a."
        override val slide3Cta = "I-set Up ang Akong Profile"
        override val skipIntro = "Laktawi ang Pasiuna"
        override val step1Header = "Pag-set up sa profile"
        override val step1Eyebrow = "SETUP  /  01 SA 03"
        override val step1Title = "Isulti kanamo ang bahin nimo"
        override val step1Sub = "Makatabang kini aron mohaom ang imong kasinatian sa pagluto."
        override val profilePicture = "Litrato sa profile"
        override val profilePictureSub = "Opsyonal · Mahimo rang magdugang unya"
        override val nicknameLabel = "Angga"
        override val nicknamePlaceholder = "Isulat ang imong angga"
        override val experienceLabel = "Kasinatian sa pagluto"
        override val expBeginner = "Bag-o pa"
        override val expBeginnerSub = "Tabangi ko nga makakat-on sa sinugdanan"
        override val expIntermediate = "Kasarangan"
        override val expIntermediateSub = "Anad na ko gamay sa kusina"
        override val expExperienced = "Anad na kaayo"
        override val expExperiencedSub = "Kanunay ug masaligon ko nga magluto"
        override val step2Header = "Mga Gusto"
        override val step2Eyebrow = "SETUP  /  02 SA 03"
        override val step2Title = "Unsay imong ganahan kaonon?"
        override val step2Sub = "Pilia tanan nga mohaom nimo. Mahimo nimo kining usbon bisan kanus-a."
        override val step3Header = "Mga gidili nga pagkaon"
        override val step3Eyebrow = "SETUP  /  03 SA 03"
        override val step3Title = "Allergy ug gidili nga pagkaon"
        override val step3Sub = "Pilia ang mga sagol nga gusto nimong likayan aron mahaom ang mga sugyot sa Recipic."
        override val allergyCalloutTitle = "Susiha mismo ang mga allergen"
        override val allergyCalloutDesc = "Mahimong masaypan o makaligtaan sa AI ang mga allergen. Basaha kanunay ang label una magluto."
        override val finishSetup = "Humanon ang Setup"
        override val completeEyebrow = "HUMAN NA ANG SETUP"
        override val completeTitle = "Andam Ka Nang Magluto!"
        override val completeSub = "Magdiskobre kita og lamian nga lutuon karon."
        override val startExploring = "Sugdi ang Pagsuhid"
        override val saveErrorTitle = "Wala ma-save ang imong mga gusto"
        override val saveErrorDesc = "Pindota pag-usab ang Humanon ang Setup aron ma-save ang imong profile."
        override val homeEyebrow = "IMONG ADLAW-ADLAW NGA KUSINA"
        override val homeTitle = "Unsay lutuon karon?"
        override val greetingMorning = "Maayong buntag"
        override val greetingAfternoon = "Maayong hapon"
        override val greetingEvening = "Maayong gabii"
        override val homeSearchPlaceholder = "Pangita og resipi, sud-an, o sagol…"
        override val bannerEyebrow = "LITRATO → RESIPI"
        override val bannerTitle = "Naa kay litrato sa pagkaon?"
        override val bannerSub = "Hibal-i unsang sud-ana ug kat-oni unsaon pagluto."
        override val scanFood = "I-scan ang Pagkaon"
        override val popularRecipes = "Mga sikat nga resipi"
        override val seeAll = "Tan-awa tanan"
        override val featuredRecipe = "Piniling resipi"
        override val recentlyScanned = "Bag-ohay lang gi-scan"
        override val noResultsEyebrow = "WALAY RESULTA"
        override val noResultsTitle = "Walay nakit-an nga resipi"
        override val noResultsSub = "Sulayi ang laing ngalan sa sud-an o sagol."
        override val noScansYetTitle = "Wala pay gi-scan nga sud-an"
        override val noScansYetSub = "Pag-scan og litrato sa pagkaon aron makita dinhi"
        override val scanEyebrow = "AI FOOD RECOGNITION"
        override val scanTitle = "I-scan ang pagkaon"
        override val scanSub = "Pagkuha o pag-upload og litrato aron mailhan ang sud-an."
        override val scanUploadGallery = "Pili sa Gallery"
        override val scanTipTitle = "Alang sa mas klaro nga resulta"
        override val scanTipSub = "Usa lang ka sud-an sa frame, hayag ang suga, ug klaro ang kuha."
        override val cameraHint = "Ibutang ang usa ka sud-an sulod sa frame"
        override val cameraPermissionTitle = "Gikinahanglan ang pagtugot sa camera"
        override val cameraPermissionDesc = "Nagkinahanglan ang Recipic og camera aron makakuha ka og litrato sa imong pagkaon alang sa AI recognition."
        override val cameraPermissionPermanentDesc = "Gi-disable ang pagtugot sa camera para sa Recipic. Ablihi ang App Settings aron tugotan kini, o pili lang og litrato sa gallery."
        override val grantCameraPermission = "Tugoti ang Camera"
        override val openSettings = "Ablihi ang Settings"
        override val notNow = "Dili Pa Karon"
        override val cameraErrorTitle = "Dili magamit ang camera"
        override val cameraErrorDesc = "Dili maablihan ang camera niining device. Sulayi pag-usab o pag-upload og litrato gikan sa gallery."
        override val galleryHeader = "Pagpili og litrato"
        override val galleryEyebrow = "PHOTO PICKER"
        override val galleryTitle = "Imong gallery"
        override val gallerySub = "Pagpili og usa ka klaro nga litrato sa sud-an."
        override val galleryBrowseButton = "Pagpili og Litrato sa Phone"
        override val galleryBrowseMoreButton = "Pagpili og Laing Litrato"
        override val galleryEmptyEyebrow = "ANDROID PHOTO PICKER"
        override val galleryEmptyTitle = "Pagpili og litrato sa sud-an gikan sa imong phone"
        override val galleryEmptyDesc = "Pindota ang Pagpili og Litrato sa Phone sa ibabaw aron maablihan ang Android Photo Picker."
        override val galleryConfirmSelection = "Kumpirmaha ang Napili"
        override val previewHeader = "Preview sa litrato"
        override val previewEyebrow = "SUSIHA ANG LITRATO"
        override val previewTitle = "Andam na ba nga susihon?"
        override val previewSub = "Siguroha nga klaro ug naa sa tunga ang sud-an."
        override val retakePhoto = "Kuha Pag-usab"
        override val chooseAnotherPhoto = "Pili og Laing Litrato"
        override val analyzeFood = "Susiha ang Pagkaon"
        override val analyzingHeader = "Ginasusi"
        override val analyzingTitle = "Ginasusi ang imong pagkaon..."
        override val analyzingCheckingBackend = "Ginasusi ang koneksyon sa Recipic AI..."
        override val analyzingPreparingPhoto = "Giandam ug gipalambo ang imong litrato..."
        override val analyzingWithGemini = "Nangita og mga timailhan ug nagtandi sa mga sud-an. Mahimong magdugay kini og kadiyot."
        override val resultHeader = "Resulta sa scan"
        override val resultConfirmQuestion = "Sakto ba kini nga sud-an?"
        override val resultYesCorrect = "Oo, Sakto Kini"
        override val resultChooseAnother = "Pili og Laing Sud-an"
        override val resultNotSureTitle = "Dili Sigurado"
        override val resultNotSureSub = "Tan-awa ang ubang sugyot o isulat ang ngalan sa sud-an"
        override val resultOtherPossibilities = "Uban pang posibleng sud-an"
        override val resultAlsoKnownAs = "Nailhan usab nga"
        override val resultVisibleIngredients = "Mga makita nga sagol"
        override val resultConfirmMatchTitle = "Palihog kumpirmaha ang tugma"
        override val resultConfirmedEyebrow = "KUMPIRMADO UG NA-SAVE SA SCAN HISTORY"
        override val resultConfirmedTitle = "Nakumpirma ang sud-an"
        override val resultConfirmedDesc = "Na-save na uban ang litrato sa Scan History. Pindota ang Paghimo og Resipi sa ubos alang sa lakang-lakang nga giya."
        override val resultScanAnother = "I-scan ang Laing Sud-an"
        override val resultBackHome = "Balik sa Home"
        override val resultEmptyTitle = "Walay nakit-ang resulta sa scan"
        override val resultEmptyDesc = "Pagkuha o pag-upload og litrato sa pagkaon aron mailhan ang sud-an."
        override val correctHeader = "Saktoha ang sud-an"
        override val correctEyebrow = "MANUAL NGA PAGPILI"
        override val correctTitle = "Pilia ang saktong sud-an"
        override val correctSub = "Pangita og sud-an o pili gikan sa mga sugyot."
        override val correctPlaceholder = "Isulat ang ngalan sa sud-an…"
        override val correctSuggestedTitle = "Mga gisugyot nga sud-an"
        override val correctConfirmDish = "Kumpirmaha ang Sud-an"
        override val statusHeader = "Kahimtang sa scan"
        override val statusNonFoodEyebrow = "WALAY NAKIT-ANG SUD-AN"
        override val statusNonFoodTitle = "Wala kami nakaila og sud-an niining litratoha."
        override val statusNonFoodDesc = "Sulayi ang pag-upload og klaro nga litrato sa pagkaon."
        override val statusUnclearEyebrow = "HANAP NGA LITRATO"
        override val statusUnclearTitle = "Lisod basahon kini nga litrato."
        override val statusUnclearDesc = "Balhin sa mas hayag nga lugar, guniti og tarong ang phone, ug itutok sa usa ka sud-an."
        override val statusNetworkEyebrow = "WALAY KONEKSYON"
        override val statusNetworkTitle = "Dili maabot ang Recipic AI."
        override val statusNetworkDesc = "Na-save ang imong litrato aron masulayan pag-usab kon naa nay Wi-Fi ug backend server."
        override val statusTimeoutEyebrow = "NAHUMAN ANG ORAS"
        override val statusTimeoutTitle = "Dugay kaayo ang pagsusi."
        override val statusTimeoutDesc = "Andam pa ang imong litrato. Susiha ang koneksyon ug sulayi pag-usab."
        override val statusRateLimitEyebrow = "BUSY ANG SERBISYO"
        override val statusRateLimitTitle = "Temporaryong busy ang AI recognition."
        override val statusRateLimitDesc = "Na-save ang imong litrato. Paghulat og kadiyot ug pindota ang Sulayi Pag-usab."
        override val statusConfigEyebrow = "GIKINAHANGLAN ANG AI SETUP"
        override val statusConfigTitle = "Wala pa ma-configure ang AI recognition."
        override val statusConfigDesc = "Nagkinahanglan og server-side AI credentials. Sulayi pag-usab unya o isulat nang mano-mano ang sud-an."
        override val statusInvalidEyebrow = "DILI BALIDO NGA LITRATO"
        override val statusInvalidTitle = "Dili masusi kini nga litrato."
        override val statusInvalidDesc = "Palihog pagpili og balido nga JPEG, PNG, o WebP nga litrato ubos sa 5 MB."
        override val statusErrorEyebrow = "ERROR SA PAGSUSI"
        override val statusErrorTitle = "Adunay nahitabong sayop samtang gisusi ang imong litrato."
        override val statusErrorDesc = "Mahimo pang susihon pag-usab ang imong litrato. Susiha ang koneksyon una mosulay pag-usab."
        override val statusTipTitle = "Nagsugod ang maayong scan sa klaro nga litrato"
        override val statusTipDesc = "Gamit og natural nga kahayag ug likayi ang anino, hanap, o samok nga background."
        override val statusTryAgain = "Sulayi Pag-usab"
        override val statusUploadAnother = "Pag-upload og Laing Litrato"
        override val statusEnterManually = "Isulat Nang Mano-mano"
        override val statusReturnHome = "Balik sa Home"
        override val statusReturnScan = "Balik sa Scan"
        override val troubleshootEyebrow = "TABANG SA SCAN"
        override val troubleshootTitle = "Wala makumpirma ang tugma"
        override val troubleshootSub = "Pilia ang mensahe nga labing mohaom sa nahitabo."
        override val troubleshootNoFood = "Walay nakit-ang pagkaon"
        override val troubleshootNoFoodSub = "Wala klarong nagpakita og sud-an ang litrato"
        override val troubleshootUnclear = "Hanap nga litrato"
        override val troubleshootUnclearSub = "Hanap, ngitngit, layo, o natabonan ang sud-an"
        override val troubleshootNetwork = "Napakyas ang request"
        override val troubleshootNetworkSub = "Problema sa backend server o Wi-Fi koneksyon"
        override val troubleshootPermissions = "Settings sa pagtugot sa camera"
        override val troubleshootPermissionsSub = "Ablihi ang Android app permissions settings"
        override val troubleshootStartAgain = "Sugdi Pag-usab"
        override val recentScanSubtitle = "Tan-awa ang resulta"
        override val generateRecipeCta = "Paghimo og Resipi"
        override val generateHeader = "Paghimo og resipi"
        override val generateEyebrow = "AI RECIPE GENERATOR"
        override val generateTitle = "Ihaom ang imong resipi"
        override val generateSub = "Susiha ang imong mga gusto sa dili pa buhaton ang lakang-lakang nga pamaagi."
        override val generatingEyebrow = "GIANDAM ANG RESIPI"
        override val generatingTitle = "Gihimo ang imong resipi..."
        override val generatingSub = "Giandam ang mga sagol, lakang sa pagluto, puli, ug bana-bana nga gasto."
        override val generateErrorEyebrow = "NAPAKYAS ANG PAGHIMO"
        override val generateErrorTitle = "Wala nahimo ang resipi"
        override val generateReviewPrefs = "Mga gusto sa resipi"
        override val recipeHeader = "Resipi"
        override val prepLabel = "Andam"
        override val cookLabel = "Luto"
        override val totalLabel = "Tibuok"
        override val adjustServingsLink = "Usba ang Serving"
        override val costBreakdownLink = "Detalye sa gasto"
        override val ingredientsTitle = "Mga sagol"
        override val instructionsTitle = "Mga lakang"
        override val tipsTitle = "Mga tip sa pagluto"
        override val startCooking = "Sugdi ang Pagluto"
        override val saveRecipe = "I-save ang Resipi"
        override val savedRecipeLabel = "Na-save"
        override val removeSaved = "Kuhaa"
        override val substitutionsLabel = "Mga puli"
        override val servingsHeader = "Usba ang serving"
        override val servingsTitle = "Pagluto alang sa lamesa"
        override val servingsSub = "Mausab ang gidaghanon ug bana-bana nga gasto kon usbon ang serving."
        override val backToRecipe = "Balik sa Resipi"
        override val substitutionsHeader = "Mga puli"
        override val substitutionsEyebrow = "PULI SA KUSINA"
        override val substitutionsTitle = "Lutoa gamit ang naa nimo"
        override val substitutionsSubPrefix = "Sulayi kini nga mga puli alang sa"
        override val substitutionsEmptyTitle = "Walay luwas nga puli"
        override val substitutionsEmptyDesc = "Walay nakit-ang luwas nga puli sa sagol alang niining resipiha."
        override val substitutionsApply = "Gamita"
        override val substitutionsApplied = "Gigamit"
        override val substitutionsAllergyBlockedNote = "Gitago ang ubang puli aron malikayan ang imong nakalistang allergy."
        override val substitutionsCalloutTitle = "Susiha ang mga allergen"
        override val substitutionsCalloutDesc = "Mahimong adunay laing allergen ang mga puli. Basaha kanunay ang label."
        override val costHeader = "Bana-bana nga gasto"
        override val costTitle = "Detalye sa badyet"
        override val costSub = "Bana-bana nga presyo sa Philippine peso. Mahimong lahi sa imong lokal nga merkado."
        override val costTotalLabel = "Bana-bana nga tibuok"
        override val costPerServingLabel = "Matag serving"
        override val costUnavailable = "Walay presyo"
        override val costEstimateNoteTitle = "Bana-bana lamang kini"
        override val costEstimateNoteDesc = "Kini nga kantidad sa PHP bana-bana lamang sa AI ug dili live nga presyo sa tindahan."
        override val savedHeader = "Na-save sa koleksyon"
        override val savedEyebrow = "NA-UPDATE ANG KOLEKSYON"
        override val savedTitle = "Na-save ang resipi sa Akong mga Resipi."
        override val savedDescSuffix = "makita na karon sa imong gi-save nga mga resipi."
        override val viewSavedRecipes = "Tan-awa ang Mga Resipi"
        override val cookingHeader = "Cooking mode"
        override val cookingStepOf = "LAKANG %d SA %d"
        override val cookingAboutMinutes = "Mga %d ka minuto"
        override val cookingStepTipFallback = "Basaha ang sunod nga lakang una mopadayon."
        override val cookingStepIngredients = "Mga sagol niining lakanga"
        override val openCookingTimer = "Ablihi ang Timer"
        override val markStepDone = "Markahang human"
        override val stepMarkedDone = "Nahuman ang lakang"
        override val nextStep = "Sunod"
        override val finishCooking = "Humanon ang Pagluto"
        override val timerHeader = "Timer sa pagluto"
        override val timerTitle = "Timer sa pagluto"
        override val timerSub = "Bantayi ang oras samtang nagluto."
        override val timerReady = "Andam na magsugod"
        override val timerRunning = "Nagdagan"
        override val timerPaused = "Gi-pause"
        override val timerComplete = "Nahuman na ang oras!"
        override val timerStart = "Sugdi"
        override val timerPause = "I-pause"
        override val timerResume = "Padayon"
        override val timerReset = "I-reset"
        override val returnToCooking = "Balik sa Pagluto"
        override val completeHeader = "Nahuman na og luto"
        override val completeStepsBadge = "%d SA %d KA LAKANG HUMAN"
        override val completeCookingTitle = "Maayo kaayo! Nahuman ka na og luto."
        override val completeCookingDescSuffix = "andam na kaonon."
        override val myRecipesSearchPlaceholder = "Pangita sa gi-save nga resipi…"
        override val savedRecipesTab = "Gi-save nga Resipi"
        override val scanHistoryTab = "Kasaysayan sa Scan"
        override val savedRecipesSection = "Gi-save nga mga resipi"
        override val manageLabel = "Dumalahon"
        override val doneLabel = "Human"
        override val scanHistoryTitle = "Kasaysayan sa scan"
        override val scanHistorySub = "Balika ang mga sud-an nga nailhan gamit ang Recipic."
        override val scanHistoryEmptyTitle = "Wala pay gi-scan nga sud-an"
        override val scanHistoryEmptySub = "Pag-scan og litrato sa pagkaon aron makita dinhi."
        override val clearScanHistory = "Papasa ang Scan History"
        override val clearScanHistorySub = "Susiha una papason"
        override val clearScanConfirmTitle = "Papason ang kasaysayan sa scan?"
        override val clearScanConfirmBody = "Kuhaon niini ang mga naunang scan. Magpabilin ang imong gi-save nga mga resipi."
        override val clearAllLabel = "Papasa Tanan"
        override val recipeAllergyWarningTitle = "Pasidaan sa allergy"
        override val recipeAllergyWarningPrefix = "Mahimong makasugat kini sa imong mga allergy:"
        override val chatHeader = "AI Cooking Assistant"
        override val chatTitle = "Imong higala sa kusina."
        override val chatWelcome = "Kumusta! Ako ang imong Recipic cooking assistant. Makatabang ko sa mga resipi, sagol, ug pagluto."
        override val chatPlaceholder = "Pangutana bisan unsa bahin sa pagluto…"
        override val recipesEyebrow = "IMONG KOLEKSYON"
        override val recipesTitle = "Akong mga Resipi"
        override val recipesSub = "Imong paboritong sud-an, andam bisan kanus-a."
        override val recipesEmptyTitle = "Wala pay gi-save nga resipi"
        override val recipesEmptySub = "I-save ang imong paboritong resipi aron makita dinhi."
        override val profileHeader = "Profile"
        override val profileHello = "Kumusta"
        override val profileJourney = "Dinhi magsugod ang imong pagluto."
        override val profileAppearance = "Hitsura ug Tema"
        override val profileLanguage = "Pinulongan"
        override val profileDefaultServings = "Kasagarang Kadaghanon sa Serving"
        override val profileDietary = "Mga Gusto sa Diyeta"
        override val profileAllergies = "Allergy ug Gidili nga Pagkaon"
        override val profileExperience = "Kasinatian sa Pagluto"
        override val watchOnYouTube = "Tan-awa sa YouTube"
        override val chatEyebrow = "Recipic AI"
        override val chatAssistantName = "Recipic Assistant"
        override val chatTryAsking = "Sulayi pagpangutana"
        override val chatTypingTitle = "Nag-type ang Recipic..."
        override val chatTypingSub = "Nagbasa sa imong pangutana."
        override val chatErrorEyebrow = "NAPAKYAS ANG HANGYO"
        override val chatErrorTitle = "Wala makakuha og tubag."
        override val chatErrorRetry = "Sulayi Pag-usab"
        override val chatNewConversation = "Bag-ong Panag-istorya"
        override val chatConversationsTitle = "Mga Panag-istorya"
        override val chatClearConversation = "Hawanon ang Panag-istorya"
        override val chatDeleteConversation = "Papason"
        override val chatClearConfirmTitle = "Hawanon kini nga panag-istorya?"
        override val chatClearConfirmBody = "Tangtangon niini ang tanang mensahe niining thread. Magpabilin ang imong gi-save nga mga resipi."
        override val chatContextBannerPrefix = "Konteksto sa resipi"
        override val chatViewFullRecipe = "Tan-awa ang Tibuok Resipi"
        override val chatFindCookingVideos = "Pangita og Video sa Pagluto"
        override val chatAskAboutRecipe = "Pangutana sa AI bahin niining resipi"
        override val chatWatchCookingVideos = "Tan-aw og Video sa Pagluto"
        override val chatNoConversations = "Wala pay nangaging panag-istorya."
        override val chatSendContentDesc = "Ipadala ang mensahe"
        override val chatImageUnavailable = "Walay litrato sa sud-an"
        override val videosHeader = "Mga Video sa Pagluto"
        override val videosEyebrow = "MGA REKOMENDASYON SA YOUTUBE"
        override val videosTitleSuffix = "Mga Video"
        override val videosSubtitle = "Sayon sundon nga mga giya sa pagluto alang niining sud-ana."
        override val videosSearchPlaceholder = "Pangita og video sa pagluto…"
        override val videosLoadingTitle = "Nangita og mga video..."
        override val videosLoadingSub = "Nagkuha og tinuod nga mga tutorial gikan sa YouTube."
        override val videosEmptyTitle = "Walay nakit-an nga video karon."
        override val videosEmptySub = "Makasunod gihapon ka sa mga lakang sa resipi o mangita sa YouTube."
        override val videosSearchYouTube = "Pangita sa YouTube"
        override val videosErrorTitle = "Dili ma-load ang mga video."
        override val videosErrorSub = "Susiha ang imong koneksyon ug sulayi pag-usab."
        override val videosViewRecipeInstructions = "Tan-awa ang Mga Lakang sa Resipi"
        override val videosGuideBadge = "YOUTUBE · GIYA NGA VIDEO"
        override val playerHeader = "Video sa Pagluto"
        override val playerLoading = "Nag-load sa YouTube player..."
        override val playerPlaying = "Nag-play"
        override val playerPaused = "Naka-pause"
        override val playerReady = "Pindota ang play aron motan-aw"
        override val playerErrorInvalidId = "Dili sakto ang link niining video."
        override val playerErrorEmbedDisabled = "Gipugngan sa tag-iya ang in-app playback. Makita gihapon nimo kini direkta sa YouTube."
        override val playerErrorUnavailable = "Pribado, gipapas, o dili magamit kining video karon."
        override val playerErrorAgeRestricted = "Kinahanglan mag-sign in sa YouTube aron makatan-aw niining video."
        override val playerErrorNetwork = "Dili ma-load ang YouTube player. Susiha ang koneksyon o ablihi sa YouTube."
        override val playerOpenExternalError = "Dili maablihan ang YouTube niining device."
        override val profileMyProfile = "Akong Profile"
        override val profileEditProfile = "Usba ang Profile"
        override val profileEditProfileSub = "Angga ug litrato sa profile"
        override val profilePersonalInfo = "Personal nga Impormasyon"
        override val profileCookingPreferences = "Mga Gusto sa Pagluto"
        override val profileAppSettings = "Mga Setting sa App"
        override val profileNotifications = "Mga Pahibalo"
        override val profileSoundHaptics = "Tingog ug Haptics"
        override val profileSupportInfo = "Tabang ug Impormasyon"
        override val profileHelpSupport = "Tabang ug Suporta"
        override val profileAbout = "Mahitungod sa Recipic"
        override val profileHowItWorks = "Unsaon Paggamit sa Recipic"
        override val profilePrivacy = "Palisiya sa Privacy"
        override val profileAiDisclaimer = "Pahimangno sa AI"
        override val profileDataStorage = "Data ug Tipiganan"
        override val profileResetPrefs = "I-reset ang Mga Setting"
        override val profileResetConfirmTitle = "I-reset ang mga setting?"
        override val profileResetConfirmBody = "Ibalik niini ang pinulongan, hitsura, default nga servings, diyeta, ug allergy sa default."
        override val profileResetAction = "I-reset"
        override val profileClearHistoryDone = "Napapas na ang kasaysayan sa scan."
        override val profileResetDone = "Nabalik na sa default ang mga setting."
        override val profileLightMode = "Light Mode"
        override val profileDarkMode = "Dark Mode"
        override val profileSystemDefault = "Default sa System"
        override val profileSaveChanges = "I-save ang Kausaban"
        override val profileSaveLanguage = "I-save ang Pinulongan"
        override val profileSaveServings = "I-save ang Serving Size"
        override val profileSavePreferences = "I-save ang Mga Gusto"
        override val profileSaveAllergies = "I-save ang Mga Allergy"
        override val profileSaveSettings = "I-save ang Mga Setting"
        override val profileBackToProfile = "Balik sa Profile"
        override val reportActionLabel = "I-report"
        override val reportRecipeActionTitle = "I-report ang resipi nga gihimo sa AI"
        override val reportRecipeActionSub = "I-report ang dili luwas nga giya sa pagluto, isyu sa allergy, o sayop nga impormasyon"
        override val reportDialogTitle = "I-report ang sulod sa AI"
        override val reportDialogSub = "Tabangi nga magpabiling luwas ang Recipic. Walay gilakip nga angga o device ID."
        override val reportCatUnsafeCooking = "Dili luwas nga lakang sa pagluto"
        override val reportCatAllergySafety = "Isyu sa allergy o luwas nga diyeta"
        override val reportCatHarmful = "Makadaot o dili angay nga sulod"
        override val reportCatMisleading = "Sayop o makapalibog nga impormasyon"
        override val reportCatOther = "Laing kabalaka"
        override val reportNotePlaceholder = "Opsyonal nga detalye alang sa pagsusi…"
        override val reportSubmitLabel = "Ipadala ang Report"
        override val reportErrorTitle = "Wala mapadala ang report"
        override val reportSuccessTitle = "Nadawat ang report"
        override val reportSuccessBody = "Salamat sa pagtabang aron mas luwas ang AI sa Recipic."
        override val reportReferencePrefix = "Reference ID:"
        override val profileOpenPrivacyOnline = "Ablihi ang Tibuok Palisiya sa Privacy Online"
        override val profilePrivacyOnlinePending = "Makita dinhi ang naka-host nga HTTPS link sa Palisiya sa Privacy kon ma-publish na."
    }

    fun forLanguage(language: LanguageCode): RecipicStrings = when (language) {
        LanguageCode.EN -> en
        LanguageCode.TL -> tl
        LanguageCode.CEB -> ceb
    }

    fun formatGreeting(strings: RecipicStrings, nickname: String): String {
        val hour = LocalTime.now().hour
        val salutation = when {
            hour < 12 -> strings.greetingMorning
            hour < 18 -> strings.greetingAfternoon
            else -> strings.greetingEvening
        }
        val cleanName = nickname.trim()
        return if (cleanName.isNotEmpty()) "$salutation, $cleanName!" else "$salutation!"
    }

    fun formatPhp(amount: Double?): String {
        if (amount == null || amount < 0.0) return "—"
        return "₱${amount.roundToInt()}"
    }
}
