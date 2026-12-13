package com.recipic.app.data.scan

import com.recipic.app.data.remote.ApiErrorResponseDto
import com.recipic.app.data.remote.BackendNotConfiguredException
import com.recipic.app.data.remote.RecognizeFoodResponseDto
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

enum class ScanFailureKind {
    NON_FOOD,
    UNCLEAR,
    INVALID_IMAGE,
    NETWORK_UNAVAILABLE,
    TIMEOUT,
    RATE_LIMITED,
    AI_NOT_CONFIGURED,
    UPSTREAM_ERROR,
}

data class AlternativeDishItem(
    val dishName: String,
    val reason: String = "",
)

sealed class ParsedRecognitionOutcome {
    data class Identified(
        val dishName: String,
        val description: String,
        val category: String,
        val confidenceLabel: String,
        val imageQuality: String,
        val visibleIngredients: List<String>,
        val alternatives: List<AlternativeDishItem>,
        val alternativeNames: List<String>,
        val needsConfirmation: Boolean,
        val uncertaintyNote: String,
    ) : ParsedRecognitionOutcome()

    data class NonFood(
        val imageQuality: String,
        val note: String,
    ) : ParsedRecognitionOutcome()

    data class Unclear(
        val imageQuality: String,
        val note: String,
        val suggestedDishName: String,
        val alternatives: List<AlternativeDishItem>,
    ) : ParsedRecognitionOutcome()

    data class InvalidResponse(
        val reason: String,
    ) : ParsedRecognitionOutcome()
}

data class ClassifiedScanError(
    val kind: ScanFailureKind,
    val httpStatus: Int? = null,
    val backendCode: String? = null,
    val safeMessage: String,
)

/**
 * Pure JVM-testable parser and error classifier for `POST /api/food/recognize`.
 * Never invents confidence scores, ingredients, or dish names.
 */
object RecognitionParser {

    fun parseResponse(dto: RecognizeFoodResponseDto): ParsedRecognitionOutcome {
        val status = dto.status.trim().lowercase()
        val quality = dto.imageQuality.trim().lowercase().ifEmpty { "clear" }
        val alternatives = dto.alternatives
            .mapNotNull { alt ->
                val clean = alt.dishName.trim()
                if (clean.isEmpty()) null else AlternativeDishItem(clean, alt.reason.trim())
            }
            .distinctBy { it.dishName.lowercase() }

        return when {
            status == "non_food" || !dto.isFood -> ParsedRecognitionOutcome.NonFood(
                imageQuality = quality,
                note = dto.uncertaintyNote.trim().ifEmpty { dto.description.trim() },
            )

            status == "unclear" -> ParsedRecognitionOutcome.Unclear(
                imageQuality = quality,
                note = dto.uncertaintyNote.trim().ifEmpty { dto.description.trim() },
                suggestedDishName = dto.dishName.trim(),
                alternatives = alternatives,
            )

            status == "identified" -> {
                val dishName = dto.dishName.trim()
                if (dishName.isEmpty()) {
                    return ParsedRecognitionOutcome.InvalidResponse(
                        "Recognition response marked the image as identified without a dish name."
                    )
                }
                val visibleIngredients = dto.visibleIngredients
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .distinctBy { it.lowercase() }
                val altNames = dto.alternativeNames
                    .map { it.trim() }
                    .filter { it.isNotEmpty() && !it.equals(dishName, ignoreCase = true) }
                    .distinctBy { it.lowercase() }

                ParsedRecognitionOutcome.Identified(
                    dishName = dishName,
                    description = dto.description.trim(),
                    category = dto.category.trim().ifEmpty { "Filipino Ulam" },
                    confidenceLabel = dto.confidenceLabel.trim().ifEmpty { "Possible match" },
                    imageQuality = quality,
                    visibleIngredients = visibleIngredients,
                    alternatives = alternatives.filterNot {
                        it.dishName.equals(dishName, ignoreCase = true)
                    },
                    alternativeNames = altNames,
                    needsConfirmation = dto.needsConfirmation,
                    uncertaintyNote = dto.uncertaintyNote.trim(),
                )
            }

            else -> ParsedRecognitionOutcome.InvalidResponse(
                "Unexpected recognition status returned by the server."
            )
        }
    }

    fun classifyThrowable(
        throwable: Throwable,
        json: Json,
    ): ClassifiedScanError {
        if (throwable is BackendNotConfiguredException) {
            return ClassifiedScanError(
                kind = ScanFailureKind.AI_NOT_CONFIGURED,
                safeMessage = throwable.userMessage,
            )
        }

        if (throwable is ScanImageException) {
            return ClassifiedScanError(
                kind = ScanFailureKind.INVALID_IMAGE,
                safeMessage = throwable.safeMessage,
            )
        }

        if (throwable is HttpException) {
            val status = throwable.code()
            val bodyText = runCatching { throwable.response()?.errorBody()?.string() }.getOrNull()
            val parsedError = bodyText?.let { raw ->
                runCatching { json.decodeFromString<ApiErrorResponseDto>(raw) }.getOrNull()
            }
            val code = parsedError?.code?.trim()?.uppercase()
            val serverMessage = sanitizeServerMessage(parsedError?.error)

            return when {
                status == 400 || code == "VALIDATION_ERROR" -> ClassifiedScanError(
                    kind = ScanFailureKind.INVALID_IMAGE,
                    httpStatus = status,
                    backendCode = code,
                    safeMessage = serverMessage
                        ?: "This image cannot be analyzed. Please choose a valid JPEG, PNG, or WebP photo under 5 MB.",
                )

                status == 429 || code == "RATE_LIMITED" -> ClassifiedScanError(
                    kind = ScanFailureKind.RATE_LIMITED,
                    httpStatus = status,
                    backendCode = code,
                    safeMessage = serverMessage
                        ?: "AI recognition is temporarily busy. Wait a moment and try again.",
                )

                status == 504 || code == "TIMEOUT" -> ClassifiedScanError(
                    kind = ScanFailureKind.TIMEOUT,
                    httpStatus = status,
                    backendCode = code,
                    safeMessage = serverMessage
                        ?: "Analysis took too long. Your photo is still ready — check your connection and try again.",
                )

                code == "AI_NOT_CONFIGURED" -> ClassifiedScanError(
                    kind = ScanFailureKind.AI_NOT_CONFIGURED,
                    httpStatus = status,
                    backendCode = code,
                    safeMessage = "AI recognition is not configured on the backend server right now.",
                )

                else -> ClassifiedScanError(
                    kind = ScanFailureKind.UPSTREAM_ERROR,
                    httpStatus = status,
                    backendCode = code,
                    safeMessage = serverMessage
                        ?: "Something went wrong while analyzing your photo. Please try again.",
                )
            }
        }

        return when (throwable) {
            is SocketTimeoutException -> ClassifiedScanError(
                kind = ScanFailureKind.TIMEOUT,
                safeMessage = "Analysis took too long. Your photo is preserved — check your Wi-Fi connection and retry.",
            )

            is UnknownHostException,
            is ConnectException,
            is NoRouteToHostException,
            is IOException,
            -> ClassifiedScanError(
                kind = ScanFailureKind.NETWORK_UNAVAILABLE,
                safeMessage = "Could not reach the Recipic backend server. Check your Wi-Fi connection and retry.",
            )

            else -> ClassifiedScanError(
                kind = ScanFailureKind.UPSTREAM_ERROR,
                safeMessage = "Something went wrong while analyzing your photo. Please try again.",
            )
        }
    }

    /**
     * Prevents stack traces, environment file paths, or credential details from reaching UI text.
     */
    private fun sanitizeServerMessage(raw: String?): String? {
        val text = raw?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val lower = text.lowercase()
        val sensitive = listOf("api_key", "apikey", ".env", "exception", "stack", "gemini_api_key", "bearer ")
        if (sensitive.any { lower.contains(it) }) {
            return null
        }
        return text.take(240)
    }
}

class ScanImageException(
    val safeMessage: String,
    cause: Throwable? = null,
) : Exception(safeMessage, cause)
