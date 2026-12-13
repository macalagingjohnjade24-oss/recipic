package com.recipic.app.ui.navigation

import android.net.Uri
import com.recipic.app.i18n.RecipicStrings
import com.recipic.app.ui.components.RecipicIconName
import com.recipic.app.ui.components.RecipicTabItem

/**
 * Navigation routes covering Option A (core Recipic application):
 * Splash/Onboarding, 5 primary tabs, Food Scan flow, Recipe & Cooking Mode, and Videos.
 */
object RecipicRoutes {
    // Entry & Onboarding
    const val SPLASH = "splash"
    const val ONBOARDING_INTRO = "onboarding/intro"
    const val ONBOARDING_SETUP = "onboarding/setup"

    // 5 Primary Tabs
    const val TAB_HOME = "tabs/home"
    const val TAB_SCAN = "tabs/scan"
    const val TAB_CHAT = "tabs/chat"
    const val TAB_RECIPES = "tabs/recipes"
    const val TAB_PROFILE = "tabs/profile"

    // Food Scanning & Recognition
    const val FOOD_CAMERA = "food/camera"
    const val FOOD_GALLERY = "food/gallery"
    const val FOOD_PREVIEW = "food/preview"
    const val FOOD_ANALYZING = "food/analyzing"
    const val FOOD_RESULT = "food/result"
    const val FOOD_CORRECT = "food/correct"
    const val FOOD_STATUS = "food/status/{mode}"

    fun foodStatus(mode: String): String = "food/status/$mode"

    // Recipes & Cooking Experience
    const val RECIPE_GENERATE = "recipe/generate/{scanId}"
    const val RECIPE_DETAIL = "recipe/{recipeId}?scanId={scanId}"
    const val RECIPE_SUBSTITUTIONS = "recipe/{recipeId}/substitutions"
    const val RECIPE_SERVINGS = "recipe/{recipeId}/servings"
    const val RECIPE_COST = "recipe/{recipeId}/cost"
    const val RECIPE_SAVED = "recipe/saved"
    const val COOKING_MODE = "cooking/{recipeId}"
    const val COOKING_TIMER = "cooking/timer"
    const val COOKING_COMPLETE = "cooking/complete"

    fun recipeGenerate(scanId: String): String = "recipe/generate/$scanId"
    fun recipeDetail(recipeId: String, scanId: String? = null): String =
        if (!scanId.isNullOrBlank()) "recipe/$recipeId?scanId=$scanId" else "recipe/$recipeId?scanId="
    fun recipeSubstitutions(recipeId: String): String = "recipe/$recipeId/substitutions"
    fun recipeServings(recipeId: String): String = "recipe/$recipeId/servings"
    fun recipeCost(recipeId: String): String = "recipe/$recipeId/cost"
    fun cookingMode(recipeId: String): String = "cooking/$recipeId"

    // YouTube Videos & Embedded Player
    const val VIDEOS = "videos?dish={dish}"
    const val VIDEO_PLAYER = "videos/player/{videoId}"

    fun videos(dish: String): String = "videos?dish=${Uri.encode(dish)}"
    fun videoPlayer(videoId: String): String = "videos/player/$videoId"

    // Profile & Preferences Sub-screens (Figma Section 10, nodes 2:110 - 2:135)
    const val PROFILE_EDIT = "profile/edit"
    const val PROFILE_DIETARY = "profile/dietary"
    const val PROFILE_ALLERGIES = "profile/allergies"
    const val PROFILE_LANGUAGE = "profile/language"
    const val PROFILE_SERVINGS = "profile/servings"
    const val PROFILE_APPEARANCE = "profile/appearance"
    const val PROFILE_NOTIFICATIONS = "profile/notifications"
    const val PROFILE_SOUND_HAPTICS = "profile/sound-haptics"
    const val PROFILE_HELP = "profile/help"
    const val PROFILE_ABOUT = "profile/about"
    const val PROFILE_HOW_IT_WORKS = "profile/how-it-works"
    const val PROFILE_PRIVACY = "profile/privacy"
    const val PROFILE_AI_DISCLAIMER = "profile/ai-disclaimer"

    val primaryTabRoutes = setOf(TAB_HOME, TAB_SCAN, TAB_CHAT, TAB_RECIPES, TAB_PROFILE)

    fun primaryTabs(strings: RecipicStrings): List<RecipicTabItem> = listOf(
        RecipicTabItem(TAB_HOME, strings.tabHome, RecipicIconName.Home),
        RecipicTabItem(TAB_SCAN, strings.tabScan, RecipicIconName.Camera),
        RecipicTabItem(TAB_CHAT, strings.tabChat, RecipicIconName.Chat),
        RecipicTabItem(TAB_RECIPES, strings.tabRecipes, RecipicIconName.Book),
        RecipicTabItem(TAB_PROFILE, strings.tabProfile, RecipicIconName.User),
    )
}
