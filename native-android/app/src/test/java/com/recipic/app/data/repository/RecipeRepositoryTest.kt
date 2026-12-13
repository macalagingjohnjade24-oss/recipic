package com.recipic.app.data.repository

import com.recipic.app.data.local.CookingTimerEntity
import com.recipic.app.data.local.SavedRecipeEntity
import com.recipic.app.data.local.ScanHistoryEntity
import com.recipic.app.data.model.ConfirmedScanHandoff
import com.recipic.app.data.model.CookingExperience
import com.recipic.app.data.model.LanguageCode
import com.recipic.app.data.model.RecipeIngredient
import com.recipic.app.data.model.RecipeInstructionStep
import com.recipic.app.data.model.RecipeModel
import com.recipic.app.data.recipe.RecipeFailureKind
import com.recipic.app.data.remote.ApiClientFactory
import com.recipic.app.data.remote.ChatRequestDto
import com.recipic.app.data.remote.ChatResponseDto
import com.recipic.app.data.remote.GenerateRecipeEnvelopeDto
import com.recipic.app.data.remote.GenerateRecipeRequestDto
import com.recipic.app.data.remote.GeneratedIngredientDto
import com.recipic.app.data.remote.GeneratedInstructionDto
import com.recipic.app.data.remote.GeneratedRecipeDto
import com.recipic.app.data.remote.HealthResponseDto
import com.recipic.app.data.remote.RecipeImageSearchResponseDto
import com.recipic.app.data.remote.RecipicApiService
import com.recipic.app.data.remote.RecognizeFoodRequestDto
import com.recipic.app.data.remote.RecognizeFoodResponseDto
import com.recipic.app.data.remote.ReportAiContentRequestDto
import com.recipic.app.data.remote.ReportAiContentResponseDto
import com.recipic.app.data.remote.VideoSearchResponseDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.ConnectException

class RecipeRepositoryTest {

    private class InMemoryRecipeStore : RecipePersistenceStore {
        private val saved = linkedMapOf<String, SavedRecipeEntity>()
        private val savedFlow = MutableStateFlow<List<SavedRecipeEntity>>(emptyList())
        private val scans = linkedMapOf<String, ScanHistoryEntity>()
        private var timer: CookingTimerEntity? = null

        override fun observeSavedRecipes(): Flow<List<SavedRecipeEntity>> = savedFlow
        override suspend fun getSavedById(id: String): SavedRecipeEntity? = saved[id]
        override suspend fun getSavedByScanId(scanId: String): SavedRecipeEntity? =
            saved.values.firstOrNull { it.scanId == scanId }
        override suspend fun countSavedByImageUri(imageUri: String): Int =
            saved.values.count { it.imageUri == imageUri }
        override suspend fun upsertSaved(entity: SavedRecipeEntity) {
            saved[entity.id] = entity
            savedFlow.value = saved.values.sortedByDescending { it.createdAt }
        }
        override suspend fun deleteSavedById(id: String) {
            saved.remove(id)
            savedFlow.value = saved.values.sortedByDescending { it.createdAt }
        }

        override suspend fun getScanById(scanId: String): ScanHistoryEntity? = scans[scanId]
        override suspend fun getAllScans(): List<ScanHistoryEntity> = scans.values.toList()
        override suspend fun countScansByImageUri(imageUri: String): Int =
            scans.values.count { it.imageUri == imageUri }
        override suspend fun upsertScan(entity: ScanHistoryEntity) {
            scans[entity.id] = entity
        }
        override suspend fun deleteScanById(scanId: String) {
            scans.remove(scanId)
        }
        override suspend fun deleteAllScans() {
            scans.clear()
        }

        override suspend fun getTimer(): CookingTimerEntity? = timer
        override suspend fun upsertTimer(entity: CookingTimerEntity) {
            timer = entity
        }
        override suspend fun clearTimer() {
            timer = null
        }

        override suspend fun <T> runInTransaction(block: suspend () -> T): T = block()
    }

    private fun stubApi(
        healthOk: Boolean = true,
        throwOffline: Boolean = false,
    ): RecipicApiService = object : RecipicApiService {
        override suspend fun getHealth(): HealthResponseDto {
            if (throwOffline) throw ConnectException("Connection refused")
            return HealthResponseDto(ok = healthOk, service = "recipic-backend", geminiConfigured = true)
        }

        override suspend fun generateRecipe(request: GenerateRecipeRequestDto): GenerateRecipeEnvelopeDto {
            if (throwOffline) throw ConnectException("Connection refused")
            return GenerateRecipeEnvelopeDto(
                recipe = GeneratedRecipeDto(
                    dishName = request.dishName,
                    description = "Generated ${request.dishName}",
                    category = "Filipino Ulam",
                    difficulty = "Beginner",
                    preparationTime = 15,
                    cookingTime = 30,
                    totalTime = 45,
                    servings = request.servings,
                    estimatedCostPHP = 210.0,
                    ingredients = listOf(
                        GeneratedIngredientDto("1", "Chicken", 500.0, "g", estimatedCostPHP = 150.0),
                    ),
                    instructions = listOf(
                        GeneratedInstructionDto(1, "Simmer", "Cook until tender.", 25),
                    ),
                )
            )
        }

        override suspend fun recognizeFood(request: RecognizeFoodRequestDto): RecognizeFoodResponseDto =
            throw UnsupportedOperationException()

        override suspend fun sendChat(request: ChatRequestDto): ChatResponseDto =
            throw UnsupportedOperationException()

        override suspend fun searchVideos(
            query: String?,
            dish: String?,
            maxResults: Int,
            language: String,
        ): VideoSearchResponseDto = throw UnsupportedOperationException()

        override suspend fun searchRecipeImage(
            dish: String,
            ingredients: String?,
            category: String?,
            language: String,
        ): RecipeImageSearchResponseDto = throw UnsupportedOperationException()

        override suspend fun submitAiContentReport(
            request: ReportAiContentRequestDto,
        ): ReportAiContentResponseDto = throw UnsupportedOperationException()
    }

    @Test
    fun generatedRecipeLinksToScanWithoutAutoSavingToSavedRecipes() = runTest {
        val store = InMemoryRecipeStore()
        val scanId = "scan-adobo-1"
        store.upsertScan(
            ScanHistoryEntity(
                id = scanId,
                dishName = "Chicken Adobo",
                description = "Braised chicken",
                imageUri = "file:///app/adobo.jpg",
                scannedAt = "2026-12-10T10:00:00Z",
            )
        )

        val repo = RecipeRepository(stubApi(), store, null, ApiClientFactory.json)
        val handoff = ConfirmedScanHandoff(
            scanId = scanId,
            confirmedDishName = "Chicken Adobo",
            recognizedDishName = "Chicken Adobo",
            description = "Braised chicken",
            category = "Filipino Ulam",
            imageUri = "file:///app/adobo.jpg",
            visibleIngredients = listOf("Chicken"),
            confidenceLabel = "Likely match",
            source = "ai",
            preferredServings = 4,
            cookingExperience = "Beginner",
            dietaryPreferences = listOf("No restrictions"),
            allergies = emptyList(),
            language = "en",
            confirmedAt = "2026-12-10T10:00:00Z",
        )

        val gen = repo.generateRecipe(
            handoff = handoff,
            servings = 4,
            cookingExperience = CookingExperience.BEGINNER,
            dietaryPreferences = emptyList(),
            allergies = emptyList(),
            language = LanguageCode.EN,
        )

        assertNull(gen.error)
        assertNotNull(gen.recipe)
        assertEquals(0, repo.observeSavedRecords().first().size) // Never auto-saved!

        // Linked to scan_history cleanly
        val linked = repo.getGeneratedRecipeForScan(scanId)
        assertNotNull(linked)
        assertEquals("Chicken Adobo", linked?.dishName)
    }

    @Test
    fun intentionalSaveDeduplicatesByRecipeIdAndScanIdAndPreservesSelectedServings() = runTest {
        val store = InMemoryRecipeStore()
        val repo = RecipeRepository(stubApi(), store, null, ApiClientFactory.json)
        val recipe = RecipeModel(
            id = "recipe-scan-42",
            dishName = "Tinolang Manok",
            description = "Ginger chicken soup",
            category = "Filipino Ulam",
            difficulty = "Easy",
            preparationTime = 15,
            cookingTime = 30,
            totalTime = 45,
            servings = 4,
            imageUri = "file:///app/tinola.jpg",
            ingredients = listOf(RecipeIngredient("1", "Chicken", 500.0, "g")),
            instructions = listOf(RecipeInstructionStep(1, "Boil", "Boil broth.", 20)),
        )

        repo.saveRecipe(recipe, scanId = "scan-42", selectedServings = 4)
        // Re-saving same recipe or same scanId updates in place without creating duplicates
        repo.saveRecipe(recipe.copy(id = "different-temp-id"), scanId = "scan-42", selectedServings = 6)

        val all = repo.observeSavedRecords().first()
        assertEquals(1, all.size)
        assertEquals("recipe-scan-42", all.first().recipe.id)
        assertEquals(6, all.first().selectedServings)
    }

    @Test
    fun offlineGenerationFailsGracefullyWithoutSavingFakeRecipe() = runTest {
        val store = InMemoryRecipeStore()
        val repo = RecipeRepository(stubApi(throwOffline = true), store, null, ApiClientFactory.json)
        val handoff = ConfirmedScanHandoff(
            scanId = "scan-offline",
            confirmedDishName = "Chicken Adobo",
            recognizedDishName = "Chicken Adobo",
            description = "",
            category = "Filipino Ulam",
            imageUri = null,
            visibleIngredients = emptyList(),
            confidenceLabel = "Likely match",
            source = "ai",
            preferredServings = 4,
            cookingExperience = "Beginner",
            dietaryPreferences = emptyList(),
            allergies = emptyList(),
            language = "en",
            confirmedAt = "2026-12-10T10:00:00Z",
        )

        val res = repo.generateRecipe(
            handoff = handoff,
            servings = 4,
            cookingExperience = CookingExperience.BEGINNER,
            dietaryPreferences = emptyList(),
            allergies = emptyList(),
            language = LanguageCode.EN,
        )

        assertNull(res.recipe)
        assertNotNull(res.error)
        assertEquals(RecipeFailureKind.NETWORK_UNAVAILABLE, res.error?.kind)
        assertTrue(repo.observeSavedRecords().first().isEmpty())
    }
}
