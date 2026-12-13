package com.recipic.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val nickname: String = "Alex",
    val profileImageUri: String? = null,
    val cookingExperience: String = "Beginner",
    val onboardingCompleted: Boolean = false,
    val createdAt: String,
    val updatedAt: String,
)

@Entity(tableName = "user_preferences")
data class UserPreferencesEntity(
    @PrimaryKey val id: Int = 1,
    val language: String = "en",
    val theme: String = "system",
    val defaultServings: Int = 4,
    val dietaryPreferencesJson: String = "[\"No specific preference\"]",
    val allergiesJson: String = "[]",
    val notificationsJson: String = "{\"cookingReminders\":true,\"recipeSuggestions\":false,\"appUpdates\":false}",
    val soundHapticsJson: String = "{\"timerSound\":true,\"hapticFeedback\":true,\"scanCaptureSound\":false}",
)

@Entity(tableName = "saved_recipes")
data class SavedRecipeEntity(
    @PrimaryKey val id: String,
    val scanId: String? = null,
    val dishName: String,
    val description: String,
    val category: String,
    val recipeDataJson: String,
    val imageUri: String? = null,
    val createdAt: String,
    val selectedServings: Int = 4,
    val updatedAt: String = "",
)

@Entity(tableName = "scan_history")
data class ScanHistoryEntity(
    @PrimaryKey val id: String,
    val dishName: String,
    val description: String,
    val category: String = "Filipino Ulam",
    val visibleIngredientsJson: String = "[]",
    val source: String = "ai",
    val confirmed: Boolean = true,
    val recipeId: String? = null,
    val imageUri: String? = null,
    val recipeDataJson: String? = null,
    val scannedAt: String,
    val recognizedDishName: String = "",
    val status: String = "identified",
    val confidenceLabel: String = "",
    val alternativesJson: String = "[]",
    val updatedAt: String = "",
)

@Entity(tableName = "chat_conversations")
data class ChatConversationEntity(
    @PrimaryKey val id: String,
    val title: String = "New conversation",
    val recipeContextJson: String? = null,
    val createdAt: String,
    val updatedAt: String,
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey val id: String,
    val conversationId: String,
    val sender: String, // "user" | "assistant"
    val message: String,
    val recommendedRecipeJson: String? = null,
    val recommendedRecipesJson: String? = null,
    val videoSuggestionJson: String? = null,
    val resolvedVideosJson: String? = null,
    val createdAt: String,
)

@Entity(tableName = "online_image_cache")
data class OnlineImageCacheEntity(
    @PrimaryKey val cacheKey: String,
    val dishName: String,
    val imageUrl: String,
    val provider: String,
    val photographer: String,
    val license: String? = null,
    val licenseUrl: String? = null,
    val sourceUrl: String,
    val attribution: String,
    val width: Int = 0,
    val height: Int = 0,
    val fetchedAtMs: Long,
)

@Entity(tableName = "cooking_timer_state")
data class CookingTimerEntity(
    @PrimaryKey val id: Int = 1,
    val recipeId: String,
    val recipeTitle: String,
    val stepIndex: Int,
    val stepTitle: String,
    val totalDurationSec: Int,
    val remainingSec: Int,
    val phase: String, // "IDLE" | "RUNNING" | "PAUSED" | "COMPLETED"
    val endTimestampMs: Long,
    val lastUpdatedMs: Long,
    val completionAlertShown: Boolean,
)
