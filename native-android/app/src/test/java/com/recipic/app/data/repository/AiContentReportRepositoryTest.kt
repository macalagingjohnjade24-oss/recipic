package com.recipic.app.data.repository

import com.recipic.app.data.model.LanguageCode
import com.recipic.app.data.remote.ApiClientFactory
import com.recipic.app.data.remote.BackendNotConfiguredException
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
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.ConnectException

class AiContentReportRepositoryTest {

    private fun stubApi(
        onReport: (ReportAiContentRequestDto) -> ReportAiContentResponseDto,
    ): RecipicApiService = object : RecipicApiService {
        override suspend fun getHealth(): HealthResponseDto = throw UnsupportedOperationException()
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
        ): ReportAiContentResponseDto = onReport(request)
    }

    @Test
    fun sanitizerTruncatesLongExcerptAndStripsControlCharacters() {
        val longText = "Cook\u0000 chicken\u0007 " + "a".repeat(700)
        val req = AiReportSanitizer.buildRequest(
            target = AiReportTarget(
                contentType = AiReportContentType.CHAT_MESSAGE,
                contentId = "msg-123",
                dishName = "Chicken Adobo",
                excerpt = longText,
            ),
            category = AiReportCategory.UNSAFE_COOKING,
            userNote = "  \u0001   ",
            language = LanguageCode.TL,
            appVersion = "1.0.0",
        )

        assertEquals("chat_message", req.contentType)
        assertEquals("unsafe_cooking", req.category)
        assertEquals("tl", req.language)
        assertTrue(req.excerpt.length <= AiReportSanitizer.MAX_EXCERPT_LEN)
        assertTrue(!req.excerpt.contains('\u0000'))
        assertNull(req.userNote)
    }

    @Test
    fun submitReportReturnsRealServerReceiptOnSuccess() = runTest {
        var captured: ReportAiContentRequestDto? = null
        val repo = AiContentReportRepository(
            apiService = stubApi { req ->
                captured = req
                ReportAiContentResponseDto(
                    ok = true,
                    reportId = "rpt_test_01",
                    receivedAt = "2026-12-13T10:00:00Z",
                    message = "Recorded",
                )
            },
            json = ApiClientFactory.json,
        )

        val res = repo.submitReport(
            target = AiReportTarget(
                contentType = AiReportContentType.GENERATED_RECIPE,
                contentId = "recipe-1",
                dishName = "Sinigang na Hipon",
                excerpt = "AI recipe missing shellfish allergy warning.",
            ),
            category = AiReportCategory.ALLERGY_DIETARY_SAFETY,
            userNote = "Contains shrimp",
            language = LanguageCode.EN,
            appVersion = "1.0.0",
        )

        assertTrue(res is AiReportSubmitResult.Success)
        val ok = res as AiReportSubmitResult.Success
        assertEquals("rpt_test_01", ok.reportId)
        assertEquals("generated_recipe", captured?.contentType)
        assertEquals("allergy_dietary_safety", captured?.category)
        assertEquals("Contains shrimp", captured?.userNote)
    }

    @Test
    fun submitReportFailsHonestlyWhenOfflineOrUnconfigured() = runTest {
        val offlineRepo = AiContentReportRepository(
            apiService = stubApi { throw ConnectException("No route to host") },
            json = ApiClientFactory.json,
        )
        val offlineRes = offlineRepo.submitReport(
            target = AiReportTarget(AiReportContentType.CHAT_MESSAGE, "m1", null, "Some AI reply"),
            category = AiReportCategory.MISLEADING_INFO,
            userNote = null,
            language = LanguageCode.EN,
            appVersion = "1.0.0",
        )
        assertTrue(offlineRes is AiReportSubmitResult.Failure)

        val unconfiguredRepo = AiContentReportRepository(
            apiService = stubApi { throw BackendNotConfiguredException() },
            json = ApiClientFactory.json,
        )
        val unconfiguredRes = unconfiguredRepo.submitReport(
            target = AiReportTarget(AiReportContentType.CHAT_MESSAGE, "m2", null, "Some AI reply"),
            category = AiReportCategory.OTHER,
            userNote = null,
            language = LanguageCode.CEB,
            appVersion = "1.0.0",
        )
        assertTrue(unconfiguredRes is AiReportSubmitResult.Failure)
        assertTrue((unconfiguredRes as AiReportSubmitResult.Failure).safeMessage.contains("HTTPS"))
    }
}
