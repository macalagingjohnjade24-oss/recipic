package com.recipic.app.data.repository

import com.recipic.app.data.local.ScanHistoryEntity
import com.recipic.app.data.model.CookingExperience
import com.recipic.app.data.model.LanguageCode
import com.recipic.app.data.remote.ApiClientFactory
import com.recipic.app.data.remote.ChatRequestDto
import com.recipic.app.data.remote.ChatResponseDto
import com.recipic.app.data.remote.GenerateRecipeEnvelopeDto
import com.recipic.app.data.remote.GenerateRecipeRequestDto
import com.recipic.app.data.remote.HealthResponseDto
import com.recipic.app.data.remote.RecipeImageSearchResponseDto
import com.recipic.app.data.remote.RecipicApiService
import com.recipic.app.data.remote.RecognizeFoodRequestDto
import com.recipic.app.data.remote.RecognizeFoodResponseDto
import com.recipic.app.data.remote.ReportAiContentRequestDto
import com.recipic.app.data.remote.ReportAiContentResponseDto
import com.recipic.app.data.remote.VideoSearchResponseDto
import com.recipic.app.data.scan.AlternativeDishItem
import com.recipic.app.data.scan.ParsedRecognitionOutcome
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ScanRepositoryTest {

    private class InMemoryScanHistoryStore : ScanHistoryStore {
        private val rows = linkedMapOf<String, ScanHistoryEntity>()
        private val flow = MutableStateFlow<List<ScanHistoryEntity>>(emptyList())
        val savedRecipeImageUris = mutableListOf<String>()

        override fun observeAll(): Flow<List<ScanHistoryEntity>> = flow

        override suspend fun getById(id: String): ScanHistoryEntity? = rows[id]

        override suspend fun countByImageUri(imageUri: String): Int =
            rows.values.count { it.imageUri == imageUri }

        override suspend fun countSavedByImageUri(imageUri: String): Int =
            savedRecipeImageUris.count { it == imageUri }

        override suspend fun upsert(entity: ScanHistoryEntity) {
            rows[entity.id] = entity
            flow.value = rows.values.sortedByDescending { it.scannedAt }
        }

        override suspend fun deleteById(id: String) {
            rows.remove(id)
            flow.value = rows.values.sortedByDescending { it.scannedAt }
        }

        override suspend fun <T> runInTransaction(block: suspend () -> T): T = block()
    }

    private class StubApiService : RecipicApiService {
        override suspend fun getHealth(): HealthResponseDto = HealthResponseDto(
            ok = true,
            service = "recipic-backend",
            geminiConfigured = true,
        )

        override suspend fun recognizeFood(request: RecognizeFoodRequestDto): RecognizeFoodResponseDto =
            throw UnsupportedOperationException("Not called in store unit test")

        override suspend fun generateRecipe(request: GenerateRecipeRequestDto): GenerateRecipeEnvelopeDto =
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

    private val json = ApiClientFactory.json

    @Test
    fun repeatedUpsertWithSameScanIdPreventsDuplicates() = runTest {
        val store = InMemoryScanHistoryStore()
        val repo = ScanRepository(StubApiService(), store, null, json)
        val scanId = repo.generateScanId()

        val outcome = ParsedRecognitionOutcome.Identified(
            dishName = "Chicken Adobo",
            description = "Braised chicken in soy sauce and vinegar.",
            category = "Filipino Ulam",
            confidenceLabel = "Likely match",
            imageQuality = "clear",
            visibleIngredients = listOf("Chicken", "Garlic", "Bay leaves"),
            alternatives = listOf(AlternativeDishItem("Pork Adobo", "Similar braise")),
            alternativeNames = emptyList(),
            needsConfirmation = true,
            uncertaintyNote = "",
        )

        val first = repo.upsertIdentifiedScan(scanId, "file:///app/adobo.jpg", outcome)
        val second = repo.upsertIdentifiedScan(scanId, "file:///app/adobo.jpg", outcome)

        val all = store.observeAll().first()
        assertEquals(1, all.size)
        assertEquals(scanId, all.first().id)
        assertEquals(first.scannedAt, second.scannedAt)
    }

    @Test
    fun manualCorrectionUpdatesSameScanIdWithoutTouchingOtherScans() = runTest {
        val store = InMemoryScanHistoryStore()
        val repo = ScanRepository(StubApiService(), store, null, json)
        val otherScanId = repo.generateScanId()
        val targetScanId = repo.generateScanId()

        repo.upsertIdentifiedScan(
            scanId = otherScanId,
            imageUri = "file:///app/tinola.jpg",
            identified = ParsedRecognitionOutcome.Identified(
                dishName = "Tinolang Manok",
                description = "Ginger chicken soup.",
                category = "Filipino Ulam",
                confidenceLabel = "Likely match",
                imageQuality = "clear",
                visibleIngredients = listOf("Chicken", "Ginger", "Papaya"),
                alternatives = emptyList(),
                alternativeNames = emptyList(),
                needsConfirmation = true,
                uncertaintyNote = "",
            ),
        )

        repo.upsertIdentifiedScan(
            scanId = targetScanId,
            imageUri = "file:///app/sinigang_isda.jpg",
            identified = ParsedRecognitionOutcome.Identified(
                dishName = "Sinigang na Hipon",
                description = "Sour tamarind soup.",
                category = "Filipino Ulam",
                confidenceLabel = "Possible match",
                imageQuality = "clear",
                visibleIngredients = listOf("Tomatoes", "Kangkong"),
                alternatives = listOf(AlternativeDishItem("Sinigang na Isda", "Fish variant")),
                alternativeNames = emptyList(),
                needsConfirmation = true,
                uncertaintyNote = "",
            ),
        )

        val userState = PersistedUserState(
            isHydrated = true,
            nickname = "Chef",
            cookingExperience = CookingExperience.INTERMEDIATE,
            dietaryPreferences = listOf("Low-carb"),
            allergies = listOf("Shellfish"),
            language = LanguageCode.EN,
            defaultServings = 6,
        )

        val handoff = repo.confirmOrCorrectScan(
            scanId = targetScanId,
            confirmedDishName = "Sinigang na Isda",
            source = "manual",
            description = "Sour tamarind fish soup.",
            category = "Filipino Ulam",
            imageUri = "file:///app/sinigang_isda.jpg",
            visibleIngredients = listOf("Fish", "Tomatoes", "Kangkong"),
            confidenceLabel = "Possible match",
            alternatives = listOf(AlternativeDishItem("Sinigang na Hipon", "Shrimp variant")),
            userState = userState,
        )

        val all = store.observeAll().first()
        assertEquals(2, all.size)

        val corrected = store.getById(targetScanId)
        assertNotNull(corrected)
        assertEquals("Sinigang na Isda", corrected?.dishName)
        assertEquals("Sinigang na Hipon", corrected?.recognizedDishName)
        assertEquals("manual", corrected?.source)
        assertEquals(true, corrected?.confirmed)
        assertEquals("file:///app/sinigang_isda.jpg", corrected?.imageUri)

        // Ensure unrelated historical scan was not overwritten
        val unaffected = store.getById(otherScanId)
        assertEquals("Tinolang Manok", unaffected?.dishName)

        // Verify Milestone 3 handoff preserves all context
        assertEquals(targetScanId, handoff.scanId)
        assertEquals("Sinigang na Isda", handoff.confirmedDishName)
        assertEquals("Sinigang na Hipon", handoff.recognizedDishName)
        assertEquals(6, handoff.preferredServings)
        assertEquals(listOf("Shellfish"), handoff.allergies)
        assertTrue(handoff.confirmedAt.isNotBlank())
    }

    @Test
    fun backendUnreachableReturnsNetworkErrorWithoutSavingFakeScan() = runTest {
        val store = InMemoryScanHistoryStore()
        val offlineApi = object : RecipicApiService {
            override suspend fun getHealth(): HealthResponseDto {
                throw java.net.ConnectException("Connection refused")
            }

            override suspend fun recognizeFood(request: RecognizeFoodRequestDto): RecognizeFoodResponseDto =
                throw UnsupportedOperationException()

            override suspend fun generateRecipe(request: GenerateRecipeRequestDto): GenerateRecipeEnvelopeDto =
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

        val repo = ScanRepository(offlineApi, store, null, json)
        val scanId = repo.generateScanId()
        val result = repo.recognizeFood(
            scanId = scanId,
            imageUri = "file:///app/preserved.jpg",
            language = LanguageCode.EN,
        )

        assertEquals(scanId, result.scanId)
        assertEquals("file:///app/preserved.jpg", result.imageUri)
        assertNotNull(result.error)
        assertEquals(com.recipic.app.data.scan.ScanFailureKind.NETWORK_UNAVAILABLE, result.error?.kind)
        assertEquals(0, store.observeAll().first().size)
    }

    @Test
    fun deleteScanSafelyTracksSharedImageReferenceCount() = runTest {
        val store = InMemoryScanHistoryStore()
        val repo = ScanRepository(StubApiService(), store, null, json)
        val sharedUri = "file:///app/shared.jpg"
        val scan1 = repo.generateScanId()
        val scan2 = repo.generateScanId()
        val identified = ParsedRecognitionOutcome.Identified(
            dishName = "Chicken Adobo",
            description = "Classic braised chicken.",
            category = "Filipino Ulam",
            confidenceLabel = "Likely match",
            imageQuality = "clear",
            visibleIngredients = emptyList(),
            alternatives = emptyList(),
            alternativeNames = emptyList(),
            needsConfirmation = true,
            uncertaintyNote = "",
        )
        repo.upsertIdentifiedScan(scan1, sharedUri, identified)
        repo.upsertIdentifiedScan(scan2, sharedUri, identified)

        assertEquals(2, store.countByImageUri(sharedUri))
        val deleted1 = repo.deleteScanSafely(scan1)
        assertEquals(null, deleted1)
        assertEquals(1, store.countByImageUri(sharedUri))

        // While a saved recipe still references the photo, deleting the last scan MUST NOT delete the file
        store.savedRecipeImageUris.add(sharedUri)
        val deleted2 = repo.deleteScanSafely(scan2)
        assertEquals(null, deleted2)
        assertEquals(0, store.countByImageUri(sharedUri))

        // Once unreferenced by both scan_history and saved_recipes, safe deletion marks file eligible
        store.savedRecipeImageUris.clear()
        val scan3 = repo.generateScanId()
        repo.upsertIdentifiedScan(scan3, sharedUri, identified)
        val deleted3 = repo.deleteScanSafely(scan3)
        assertEquals(sharedUri, deleted3)
    }
}
