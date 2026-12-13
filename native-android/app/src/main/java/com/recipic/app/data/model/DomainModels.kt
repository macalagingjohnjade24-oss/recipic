package com.recipic.app.data.model

import kotlinx.serialization.Serializable

enum class AppearanceMode(val storageValue: String) {
    LIGHT("light"),
    DARK("dark"),
    SYSTEM("system");

    companion object {
        fun fromStorage(raw: String?): AppearanceMode =
            entries.firstOrNull { it.storageValue.equals(raw, ignoreCase = true) } ?: SYSTEM
    }
}

enum class LanguageCode(val code: String, val displayLabel: String) {
    EN("en", "English"),
    TL("tl", "Tagalog"),
    CEB("ceb", "Cebuano");

    companion object {
        fun fromCode(raw: String?): LanguageCode =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: EN
    }
}

enum class CookingExperience(val label: String) {
    BEGINNER("Beginner"),
    INTERMEDIATE("Intermediate"),
    EXPERIENCED("Experienced");

    companion object {
        fun fromLabel(raw: String?): CookingExperience =
            entries.firstOrNull { it.label.equals(raw, ignoreCase = true) } ?: BEGINNER
    }
}

@Serializable
data class RecipeIngredient(
    val id: String = "",
    val name: String,
    val quantity: Double,
    val unit: String = "",
    val optional: Boolean = false,
    val estimatedCostPHP: Double? = null,
    val unitPriceNote: String? = null,
)

@Serializable
data class RecipeInstructionStep(
    val step: Int,
    val title: String,
    val description: String,
    val durationMinutes: Int? = null,
    val tip: String? = null,
)

@Serializable
data class RecipeSubstitution(
    val original: String,
    val substitute: String,
    val explanation: String,
    val flavorNote: String? = null,
    val quantityGuidance: String? = null,
)

@Serializable
data class RecipeImageMetadata(
    val imageUrl: String,
    val dishName: String,
    val provider: String,
    val photographer: String,
    val license: String? = null,
    val licenseUrl: String? = null,
    val sourceUrl: String,
    val attribution: String,
    val width: Int? = null,
    val height: Int? = null,
)

@Serializable
data class RecipeModel(
    val id: String,
    val dishName: String,
    val description: String,
    val category: String,
    val tags: List<String> = emptyList(),
    val difficulty: String,
    val preparationTime: Int,
    val cookingTime: Int,
    val totalTime: Int = preparationTime + cookingTime,
    val servings: Int,
    val estimatedCostPHP: Double? = null,
    val imageKey: String? = null,
    val imageUri: String? = null,
    val imageAttribution: RecipeImageMetadata? = null,
    val ingredients: List<RecipeIngredient> = emptyList(),
    val instructions: List<RecipeInstructionStep> = emptyList(),
    val substitutions: List<RecipeSubstitution> = emptyList(),
    val tips: List<String> = emptyList(),
    val allergens: List<String> = emptyList(),
    val allergenNotice: String? = null,
    val isAIGenerated: Boolean = false,
)

@Serializable
data class NotificationSettings(
    val cookingReminders: Boolean = true,
    val recipeSuggestions: Boolean = false,
    val appUpdates: Boolean = false,
)

@Serializable
data class SoundHapticsSettings(
    val timerSound: Boolean = true,
    val hapticFeedback: Boolean = true,
    val scanCaptureSound: Boolean = false,
)

/**
 * Typed Milestone 3 handoff payload emitted when the user confirms a scanned or manually corrected dish.
 * Milestone 3 recipe generation consumes this directly without repeating image recognition.
 */
@Serializable
data class ConfirmedScanHandoff(
    val scanId: String,
    val confirmedDishName: String,
    val recognizedDishName: String,
    val description: String,
    val category: String,
    val imageUri: String?,
    val visibleIngredients: List<String> = emptyList(),
    val confidenceLabel: String = "",
    val source: String = "ai", // "ai" | "manual"
    val preferredServings: Int = 4,
    val cookingExperience: String = "Beginner",
    val dietaryPreferences: List<String> = emptyList(),
    val allergies: List<String> = emptyList(),
    val language: String = "en",
    val confirmedAt: String = "",
)

// --- Milestone 4: AI Cooking Assistant, YouTube Videos, and Dish-Specific Online Images ---

@Serializable
data class ChatRecipeContext(
    val recipeId: String? = null,
    val dishName: String,
    val servings: Int = 4,
    val category: String = "Filipino Ulam",
    val ingredients: List<String> = emptyList(),
)

@Serializable
data class ChatRecommendedRecipeItem(
    val dishName: String,
    val description: String,
    val category: String = "Filipino Ulam",
    val difficulty: String = "Beginner",
    val prepTime: Int? = null,
    val cookTime: Int? = null,
    val servings: Int? = null,
    val estimatedCostPHP: Double? = null,
    val ingredientPreview: List<String> = emptyList(),
    val allergens: List<String> = emptyList(),
    val imageMetadata: RecipeImageMetadata? = null,
    val imageLookupCompleted: Boolean = false,
)

@Serializable
data class ChatVideoSuggestionRef(
    val dishName: String,
    val query: String,
)

@Serializable
data class YouTubeVideoItem(
    val videoId: String,
    val title: String,
    val description: String = "",
    val channelName: String,
    val thumbnailUrl: String? = null,
    val duration: String? = null,
    val publishedAt: String? = null,
    val embeddable: Boolean = true,
    val ageRestricted: Boolean = false,
    val url: String,
)

@Serializable
data class ChatMessageModel(
    val id: String,
    val conversationId: String,
    val sender: String, // "user" | "assistant"
    val message: String,
    val recommendedRecipes: List<ChatRecommendedRecipeItem> = emptyList(),
    val videoSuggestion: ChatVideoSuggestionRef? = null,
    val resolvedVideos: List<YouTubeVideoItem> = emptyList(),
    val createdAt: String,
)

@Serializable
data class ChatConversationModel(
    val id: String,
    val title: String,
    val recipeContext: ChatRecipeContext? = null,
    val createdAt: String,
    val updatedAt: String,
)
