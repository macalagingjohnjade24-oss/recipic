package com.recipic.app.data.scan

import com.recipic.app.data.remote.AlternativeDishDto
import com.recipic.app.data.remote.ApiClientFactory
import com.recipic.app.data.remote.RecognizeFoodResponseDto
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.net.ConnectException
import java.net.SocketTimeoutException

class RecognitionParserTest {

    private val json = ApiClientFactory.json

    @Test
    fun parsesIdentifiedFoodResponseWithoutInventingFields() {
        val dto = RecognizeFoodResponseDto(
            status = "identified",
            isFood = true,
            imageQuality = "clear",
            dishName = "Chicken Adobo",
            description = "Braised chicken in soy sauce, vinegar, and garlic.",
            category = "Filipino Ulam",
            visibleIngredients = listOf("Chicken", "Bay leaves", "chicken", "Garlic"),
            alternatives = listOf(
                AlternativeDishDto("Chicken Adobo", "Primary match"),
                AlternativeDishDto("Pork Adobo", "Similar soy-vinegar braise"),
                AlternativeDishDto("pork adobo", "Duplicate case"),
            ),
            alternativeNames = listOf("Adobong Manok", "Chicken Adobo"),
            confidenceLabel = "Likely match",
            needsConfirmation = true,
            uncertaintyNote = "",
        )

        val parsed = RecognitionParser.parseResponse(dto)
        assertTrue(parsed is ParsedRecognitionOutcome.Identified)
        val identified = parsed as ParsedRecognitionOutcome.Identified
        assertEquals("Chicken Adobo", identified.dishName)
        assertEquals("Likely match", identified.confidenceLabel)
        assertEquals(listOf("Chicken", "Bay leaves", "Garlic"), identified.visibleIngredients)
        assertEquals(1, identified.alternatives.size)
        assertEquals("Pork Adobo", identified.alternatives.first().dishName)
        assertEquals(listOf("Adobong Manok"), identified.alternativeNames)
    }

    @Test
    fun parsesNonFoodAndUnclearResponsesAccurately() {
        val nonFoodDto = RecognizeFoodResponseDto(
            status = "non_food",
            isFood = false,
            imageQuality = "clear",
            uncertaintyNote = "This image appears to show a laptop rather than food.",
        )
        val nonFood = RecognitionParser.parseResponse(nonFoodDto)
        assertTrue(nonFood is ParsedRecognitionOutcome.NonFood)
        assertEquals(
            "This image appears to show a laptop rather than food.",
            (nonFood as ParsedRecognitionOutcome.NonFood).note,
        )

        val unclearDto = RecognizeFoodResponseDto(
            status = "unclear",
            isFood = true,
            imageQuality = "blurry",
            dishName = "",
            uncertaintyNote = "Photo is too blurry to identify the dish reliably.",
        )
        val unclear = RecognitionParser.parseResponse(unclearDto)
        assertTrue(unclear is ParsedRecognitionOutcome.Unclear)
        assertEquals("blurry", (unclear as ParsedRecognitionOutcome.Unclear).imageQuality)
    }

    @Test
    fun rejectsIdentifiedStatusWithEmptyDishName() {
        val malformed = RecognizeFoodResponseDto(
            status = "identified",
            isFood = true,
            dishName = "   ",
        )
        val parsed = RecognitionParser.parseResponse(malformed)
        assertTrue(parsed is ParsedRecognitionOutcome.InvalidResponse)
    }

    @Test
    fun classifiesNetworkTimeoutRateLimitAndSanitizesSensitiveServerText() {
        val netErr = RecognitionParser.classifyThrowable(ConnectException("Failed to connect"), json)
        assertEquals(ScanFailureKind.NETWORK_UNAVAILABLE, netErr.kind)

        val timeoutErr = RecognitionParser.classifyThrowable(SocketTimeoutException("timeout"), json)
        assertEquals(ScanFailureKind.TIMEOUT, timeoutErr.kind)

        val rateBody = """{"code":"RATE_LIMITED","error":"Too many requests."}"""
            .toResponseBody("application/json".toMediaType())
        val rateEx = HttpException(Response.error<Any>(429, rateBody))
        val rateClassified = RecognitionParser.classifyThrowable(rateEx, json)
        assertEquals(ScanFailureKind.RATE_LIMITED, rateClassified.kind)
        assertEquals(429, rateClassified.httpStatus)

        val secretLeakBody = """{"code":"AI_NOT_CONFIGURED","error":"GEMINI_API_KEY missing in backend/.env"}"""
            .toResponseBody("application/json".toMediaType())
        val configEx = HttpException(Response.error<Any>(503, secretLeakBody))
        val configClassified = RecognitionParser.classifyThrowable(configEx, json)
        assertEquals(ScanFailureKind.AI_NOT_CONFIGURED, configClassified.kind)
        assertFalse(configClassified.safeMessage.contains("GEMINI_API_KEY"))
        assertFalse(configClassified.safeMessage.contains(".env"))
    }
}
