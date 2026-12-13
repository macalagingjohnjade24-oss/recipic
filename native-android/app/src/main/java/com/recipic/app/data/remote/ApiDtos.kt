package com.recipic.app.data.remote

import kotlinx.serialization.Serializable

/**
 * Exact DTO definitions mirroring the existing Express backend in:
 * - backend/src/controllers/apiController.ts
 * - backend/src/services/geminiService.ts
 * - backend/src/services/youtubeService.ts
 * - backend/src/services/imageSearchService.ts
 */

@Serializable
data class ApiErrorResponseDto(
    val code: String? = null,
    val error: String? = null,
)

@Serializable
data class HealthResponseDto(
    val ok: Boolean,
    val service: String,
    val geminiConfigured: Boolean = false,
    val youtubeConfigured: Boolean = false,
    val pixabayConfigured: Boolean = false,
    val wikimediaFallbackAvailable: Boolean = false,
    val timestamp: String = "",
)

// --- POST /api/food/recognize ---

@Serializable
data class RecognizeFoodRequestDto(
    val imageBase64: String,
    val mimeType: String,
    val language: String = "en",
)

@Serializable
data class AlternativeDishDto(
    val dishName: String,
    val reason: String = "",
)

@Serializable
data class RecognizeFoodResponseDto(
    val status: String, // "identified" | "non_food" | "unclear"
    val isFood: Boolean,
    val imageQuality: String = "clear", // "clear" | "unclear" | "dark" | "blurry"
    val dishName: String = "",
    val description: String = "",
    val category: String = "Filipino Ulam",
    val visibleIngredients: List<String> = emptyList(),
    val alternatives: List<AlternativeDishDto> = emptyList(),
    val alternativeNames: List<String> = emptyList(),
    val confidenceLabel: String = "Possible match",
    val needsConfirmation: Boolean = true,
    val uncertaintyNote: String = "",
)

// --- POST /api/recipe/generate ---

@Serializable
data class GenerateRecipeRequestDto(
    val dishName: String,
    val recognitionDescription: String? = null,
    val servings: Int = 4,
    val cookingExperience: String = "Beginner",
    val dietaryPreferences: List<String> = emptyList(),
    val allergies: List<String> = emptyList(),
    val language: String = "en",
    val visibleIngredients: List<String> = emptyList(),
)

@Serializable
data class GeneratedIngredientDto(
    val id: String,
    val name: String,
    val quantity: Double,
    val unit: String = "",
    val optional: Boolean = false,
    val estimatedCostPHP: Double? = null,
    val unitPriceNote: String? = null,
)

@Serializable
data class GeneratedInstructionDto(
    val step: Int,
    val title: String,
    val description: String,
    val durationMinutes: Int? = null,
    val tip: String? = null,
)

@Serializable
data class GeneratedSubstitutionDto(
    val original: String,
    val substitute: String,
    val explanation: String,
    val flavorNote: String? = null,
    val quantityGuidance: String? = null,
)

@Serializable
data class GeneratedRecipeDto(
    val dishName: String,
    val description: String,
    val category: String,
    val difficulty: String,
    val preparationTime: Int,
    val cookingTime: Int,
    val totalTime: Int,
    val servings: Int,
    val estimatedCostPHP: Double? = null,
    val ingredients: List<GeneratedIngredientDto>,
    val instructions: List<GeneratedInstructionDto>,
    val substitutions: List<GeneratedSubstitutionDto> = emptyList(),
    val tips: List<String> = emptyList(),
    val allergens: List<String> = emptyList(),
)

@Serializable
data class GenerateRecipeEnvelopeDto(
    val recipe: GeneratedRecipeDto,
)

// --- POST /api/chat ---

@Serializable
data class ChatHistoryTurnDto(
    val role: String, // "user" | "assistant"
    val content: String,
)

@Serializable
data class ChatActiveRecipeContextDto(
    val dishName: String,
    val servings: Int,
    val category: String? = null,
    val ingredients: List<String> = emptyList(),
)

@Serializable
data class ChatUserContextDto(
    val nickname: String? = null,
    val cookingExperience: String? = null,
    val dietaryPreferences: List<String>? = null,
    val allergies: List<String>? = null,
    val language: String? = null,
    val defaultServings: Int? = null,
    val currentRecipe: ChatActiveRecipeContextDto? = null,
)

@Serializable
data class ChatRequestDto(
    val message: String,
    val history: List<ChatHistoryTurnDto> = emptyList(),
    val context: ChatUserContextDto = ChatUserContextDto(),
)

@Serializable
data class ChatRecommendedRecipeDto(
    val dishName: String,
    val description: String,
    val category: String? = null,
    val difficulty: String? = null,
    val prepTime: Int? = null,
    val cookTime: Int? = null,
    val servings: Int? = null,
    val estimatedCostPHP: Double? = null,
    val ingredientPreview: List<String>? = null,
    val allergens: List<String>? = null,
)

@Serializable
data class ChatVideoSuggestionDto(
    val dishName: String,
    val query: String,
)

@Serializable
data class ChatResponseDto(
    val reply: String,
    val recommendedRecipe: ChatRecommendedRecipeDto? = null,
    val recommendedRecipes: List<ChatRecommendedRecipeDto> = emptyList(),
    val videoSuggestion: ChatVideoSuggestionDto? = null,
)

// --- GET /api/videos/search ---

@Serializable
data class YouTubeVideoDto(
    val videoId: String,
    val title: String,
    val description: String? = null,
    val channelName: String,
    val thumbnailUrl: String? = null,
    val duration: String? = null,
    val publishedAt: String? = null,
    val embeddable: Boolean? = null,
    val ageRestricted: Boolean? = null,
    val url: String,
)

@Serializable
data class VideoSearchResponseDto(
    val query: String,
    val dish: String? = null,
    val searchUrl: String,
    val apiConfigured: Boolean,
    val cached: Boolean = false,
    val videos: List<YouTubeVideoDto> = emptyList(),
)

// --- GET /api/images/recipe ---

@Serializable
data class ImageProviderStatusDto(
    val pixabay: Boolean = false,
    val wikimedia: Boolean = true,
)

@Serializable
data class RecipeImageResultDto(
    val imageUrl: String,
    val dishName: String,
    val provider: String,
    val photographer: String,
    val license: String? = null,
    val licenseUrl: String? = null,
    val sourceUrl: String,
    val attribution: String,
    val width: Int = 0,
    val height: Int = 0,
)

@Serializable
data class RecipeImageSearchResponseDto(
    val success: Boolean = true,
    val cached: Boolean = false,
    val providerConfigured: ImageProviderStatusDto = ImageProviderStatusDto(),
    val image: RecipeImageResultDto? = null,
)

// --- POST /api/reports/ai-content ---

@Serializable
data class ReportAiContentRequestDto(
    val contentType: String, // "chat_message" | "generated_recipe"
    val category: String, // "unsafe_cooking" | "harmful_inappropriate" | "allergy_dietary_safety" | "misleading_info" | "other"
    val contentId: String? = null,
    val dishName: String? = null,
    val excerpt: String,
    val userNote: String? = null,
    val language: String = "en",
    val appVersion: String? = null,
)

@Serializable
data class ReportAiContentResponseDto(
    val ok: Boolean = false,
    val reportId: String = "",
    val receivedAt: String = "",
    val message: String = "",
)
