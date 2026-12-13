package com.recipic.app.data.repository

import com.recipic.app.data.local.RecipicDatabase
import com.recipic.app.data.local.ScanHistoryEntity
import com.recipic.app.data.local.UserPreferencesEntity
import com.recipic.app.data.local.UserProfileEntity
import com.recipic.app.data.model.AppearanceMode
import com.recipic.app.data.model.CookingExperience
import com.recipic.app.data.model.LanguageCode
import com.recipic.app.data.model.NotificationSettings
import com.recipic.app.data.model.RecipeModel
import com.recipic.app.data.model.SoundHapticsSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.Instant

data class PersistedUserState(
    val isHydrated: Boolean = false,
    val nickname: String = "Alex",
    val profileImageUri: String? = null,
    val cookingExperience: CookingExperience = CookingExperience.BEGINNER,
    val onboardingCompleted: Boolean = false,
    val language: LanguageCode = LanguageCode.EN,
    val appearanceMode: AppearanceMode = AppearanceMode.SYSTEM,
    val defaultServings: Int = 4,
    val dietaryPreferences: List<String> = listOf("No specific preference"),
    val allergies: List<String> = emptyList(),
    val notifications: NotificationSettings = NotificationSettings(),
    val soundHaptics: SoundHapticsSettings = SoundHapticsSettings(),
)

/**
 * Single source of truth for persisted Room profile, onboarding completion, preferences,
 * saved recipes, and scan history. Preserves existing rows safely across restarts.
 */
class UserPreferencesRepository(
    private val database: RecipicDatabase,
    private val json: Json,
) {
    private val profileDao = database.userProfileDao()
    private val preferencesDao = database.userPreferencesDao()
    private val savedRecipeDao = database.savedRecipeDao()
    private val scanHistoryDao = database.scanHistoryDao()

    suspend fun ensureDefaultsInitialized() {
        val now = Instant.now().toString()
        if (profileDao.getProfile() == null) {
            profileDao.upsert(
                UserProfileEntity(
                    id = 1,
                    nickname = "Alex",
                    profileImageUri = null,
                    cookingExperience = CookingExperience.BEGINNER.label,
                    onboardingCompleted = false,
                    createdAt = now,
                    updatedAt = now,
                )
            )
        }
        if (preferencesDao.getPreferences() == null) {
            preferencesDao.upsert(UserPreferencesEntity(id = 1))
        }
    }

    fun observeUserState(): Flow<PersistedUserState> = combine(
        profileDao.observeProfile(),
        preferencesDao.observePreferences(),
    ) { profile, prefs ->
        if (profile == null || prefs == null) {
            PersistedUserState(isHydrated = false)
        } else {
            val dietary = decodeStringList(prefs.dietaryPreferencesJson)
                .ifEmpty { listOf("No specific preference") }
            val allergies = decodeStringList(prefs.allergiesJson)
            val notifications = runCatching {
                json.decodeFromString<NotificationSettings>(prefs.notificationsJson)
            }.getOrDefault(NotificationSettings())
            val soundHaptics = runCatching {
                json.decodeFromString<SoundHapticsSettings>(prefs.soundHapticsJson)
            }.getOrDefault(SoundHapticsSettings())
            PersistedUserState(
                isHydrated = true,
                nickname = profile.nickname.ifBlank { "Alex" },
                profileImageUri = profile.profileImageUri,
                cookingExperience = CookingExperience.fromLabel(profile.cookingExperience),
                onboardingCompleted = profile.onboardingCompleted,
                language = LanguageCode.fromCode(prefs.language),
                appearanceMode = AppearanceMode.fromStorage(prefs.theme),
                defaultServings = prefs.defaultServings.coerceIn(1, 20),
                dietaryPreferences = dietary,
                allergies = allergies,
                notifications = notifications,
                soundHaptics = soundHaptics,
            )
        }
    }

    fun observeSavedRecipes(): Flow<List<RecipeModel>> =
        savedRecipeDao.observeSavedRecipes().map { entities ->
            entities.mapNotNull { entity ->
                runCatching { json.decodeFromString<RecipeModel>(entity.recipeDataJson) }.getOrNull()
            }
        }

    fun observeScanHistory(): Flow<List<ScanHistoryEntity>> =
        scanHistoryDao.observeScanHistory()

    suspend fun completeOnboarding(
        nickname: String,
        profileImageUri: String?,
        cookingExperience: CookingExperience,
        dietaryPreferences: List<String>,
        allergies: List<String>,
    ) {
        ensureDefaultsInitialized()
        val now = Instant.now().toString()
        val existingProfile = profileDao.getProfile()
        val existingPrefs = preferencesDao.getPreferences() ?: UserPreferencesEntity(id = 1)

        val cleanedDietary = dietaryPreferences.ifEmpty { listOf("No specific preference") }
        preferencesDao.upsert(
            existingPrefs.copy(
                dietaryPreferencesJson = json.encodeToString(cleanedDietary),
                allergiesJson = json.encodeToString(allergies),
            )
        )
        profileDao.upsert(
            UserProfileEntity(
                id = 1,
                nickname = nickname.trim().ifEmpty { "Alex" },
                profileImageUri = profileImageUri,
                cookingExperience = cookingExperience.label,
                onboardingCompleted = true,
                createdAt = existingProfile?.createdAt ?: now,
                updatedAt = now,
            )
        )
    }

    suspend fun updateAppearance(mode: AppearanceMode) {
        ensureDefaultsInitialized()
        val current = preferencesDao.getPreferences() ?: UserPreferencesEntity(id = 1)
        preferencesDao.upsert(current.copy(theme = mode.storageValue))
    }

    suspend fun updateLanguage(language: LanguageCode) {
        ensureDefaultsInitialized()
        val current = preferencesDao.getPreferences() ?: UserPreferencesEntity(id = 1)
        preferencesDao.upsert(current.copy(language = language.code))
    }

    suspend fun updateDefaultServings(servings: Int) {
        ensureDefaultsInitialized()
        val current = preferencesDao.getPreferences() ?: UserPreferencesEntity(id = 1)
        preferencesDao.upsert(current.copy(defaultServings = servings.coerceIn(1, 20)))
    }

    suspend fun updateCookingExperience(experience: CookingExperience) {
        ensureDefaultsInitialized()
        val now = Instant.now().toString()
        val current = profileDao.getProfile() ?: UserProfileEntity(id = 1, createdAt = now, updatedAt = now)
        profileDao.upsert(current.copy(cookingExperience = experience.label, updatedAt = now))
    }

    suspend fun updateDietaryPreferences(dietary: List<String>) {
        ensureDefaultsInitialized()
        val current = preferencesDao.getPreferences() ?: UserPreferencesEntity(id = 1)
        val cleaned = dietary.ifEmpty { listOf("No specific preference") }
        preferencesDao.upsert(current.copy(dietaryPreferencesJson = json.encodeToString(cleaned)))
    }

    suspend fun updateAllergies(allergies: List<String>) {
        ensureDefaultsInitialized()
        val current = preferencesDao.getPreferences() ?: UserPreferencesEntity(id = 1)
        preferencesDao.upsert(current.copy(allergiesJson = json.encodeToString(allergies)))
    }

    suspend fun updateProfile(
        nickname: String,
        profileImageUri: String?,
        cookingExperience: CookingExperience,
    ) {
        ensureDefaultsInitialized()
        val now = Instant.now().toString()
        val current = profileDao.getProfile() ?: UserProfileEntity(id = 1, createdAt = now, updatedAt = now)
        profileDao.upsert(
            current.copy(
                nickname = nickname.trim().ifEmpty { "Alex" },
                profileImageUri = profileImageUri,
                cookingExperience = cookingExperience.label,
                updatedAt = now,
            )
        )
    }

    suspend fun updateNotifications(settings: NotificationSettings) {
        ensureDefaultsInitialized()
        val current = preferencesDao.getPreferences() ?: UserPreferencesEntity(id = 1)
        preferencesDao.upsert(current.copy(notificationsJson = json.encodeToString(settings)))
    }

    suspend fun updateSoundHaptics(settings: SoundHapticsSettings) {
        ensureDefaultsInitialized()
        val current = preferencesDao.getPreferences() ?: UserPreferencesEntity(id = 1)
        preferencesDao.upsert(current.copy(soundHapticsJson = json.encodeToString(settings)))
    }

    suspend fun resetPreferences() {
        ensureDefaultsInitialized()
        preferencesDao.upsert(UserPreferencesEntity(id = 1))
    }

    private fun decodeStringList(raw: String): List<String> =
        runCatching { json.decodeFromString<List<String>>(raw) }.getOrDefault(emptyList())
}
