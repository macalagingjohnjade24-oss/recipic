package com.recipic.app.data.repository

import com.recipic.app.BuildConfig
import com.recipic.app.data.model.LanguageCode
import com.recipic.app.data.remote.ApiErrorResponseDto
import com.recipic.app.data.remote.BackendNotConfiguredException
import com.recipic.app.data.remote.RecipicApiService
import com.recipic.app.data.remote.ReportAiContentRequestDto
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

enum class AiReportContentType(val apiValue: String) {
    CHAT_MESSAGE("chat_message"),
    GENERATED_RECIPE("generated_recipe"),
}

enum class AiReportCategory(val apiValue: String) {
    UNSAFE_COOKING("unsafe_cooking"),
    HARMFUL_INAPPROPRIATE("harmful_inappropriate"),
    ALLERGY_DIETARY_SAFETY("allergy_dietary_safety"),
    MISLEADING_INFO("misleading_info"),
    OTHER("other"),
}

data class AiReportTarget(
    val contentType: AiReportContentType,
    val contentId: String?,
    val dishName: String?,
    val excerpt: String,
)

sealed interface AiReportSubmitResult {
    data class Success(
        val reportId: String,
        val message: String,
    ) : AiReportSubmitResult

    data class Failure(
        val safeMessage: String,
    ) : AiReportSubmitResult
}

/**
 * Pure JVM-testable sanitizer ensuring AI content safety reports never exceed backend limits,
 * contain no control characters, and remain strictly privacy-minimized (zero user PII).
 */
object AiReportSanitizer {
    const val MAX_EXCERPT_LEN = 500
    const val MAX_NOTE_LEN = 500
    const val MAX_ID_LEN = 120
    const val MAX_DISH_LEN = 120

    private val controlRegex = Regex("[\\u0000-\\u0008\\u000B\\u000C\\u000E-\\u001F\\u007F]")

    fun sanitizeText(raw: String?, maxLength: Int): String {
        if (raw.isNullOrBlank()) return ""
        val cleaned = raw.replace(controlRegex, " ").replace(Regex("\\s+"), " ").trim()
        return if (cleaned.length > maxLength) cleaned.take(maxLength).trimEnd() else cleaned
    }

    fun buildRequest(
        target: AiReportTarget,
        category: AiReportCategory,
        userNote: String?,
        language: LanguageCode,
        appVersion: String = BuildConfig.VERSION_NAME,
    ): ReportAiContentRequestDto {
        val safeExcerpt = sanitizeText(target.excerpt, MAX_EXCERPT_LEN)
            .ifBlank { sanitizeText(target.dishName, MAX_EXCERPT_LEN) }
            .ifBlank { "Reported AI output (${target.contentType.apiValue})" }

        val safeNote = sanitizeText(userNote, MAX_NOTE_LEN).ifBlank { null }
        val safeId = sanitizeText(target.contentId, MAX_ID_LEN).ifBlank { null }
        val safeDish = sanitizeText(target.dishName, MAX_DISH_LEN).ifBlank { null }
        val safeVersion = sanitizeText(appVersion, 32).ifBlank { null }

        return ReportAiContentRequestDto(
            contentType = target.contentType.apiValue,
            category = category.apiValue,
            contentId = safeId,
            dishName = safeDish,
            excerpt = safeExcerpt,
            userNote = safeNote,
            language = language.code,
            appVersion = safeVersion,
        )
    }
}

/**
 * Submits user-flagged AI content safety reports to Recipic's backend (`POST /api/reports/ai-content`).
 * Never fabricates success when offline, unconfigured, or rejected by the server.
 */
class AiContentReportRepository(
    private val apiService: RecipicApiService,
    private val json: Json,
) {
    suspend fun submitReport(
        target: AiReportTarget,
        category: AiReportCategory,
        userNote: String?,
        language: LanguageCode,
        appVersion: String = BuildConfig.VERSION_NAME,
    ): AiReportSubmitResult {
        val request = AiReportSanitizer.buildRequest(
            target = target,
            category = category,
            userNote = userNote,
            language = language,
            appVersion = appVersion,
        )
        return try {
            val response = apiService.submitAiContentReport(request)
            if (response.ok && response.reportId.isNotBlank()) {
                AiReportSubmitResult.Success(
                    reportId = response.reportId,
                    message = response.message.ifBlank {
                        "Your AI safety report has been recorded for review."
                    },
                )
            } else {
                AiReportSubmitResult.Failure(
                    "The server did not confirm your report. Please try again shortly."
                )
            }
        } catch (err: BackendNotConfiguredException) {
            AiReportSubmitResult.Failure(err.userMessage)
        } catch (_: SocketTimeoutException) {
            AiReportSubmitResult.Failure(
                "Reporting timed out. Check your internet connection and tap Submit again."
            )
        } catch (err: HttpException) {
            val body = runCatching { err.response()?.errorBody()?.string() }.getOrNull()
            val apiError = body?.let {
                runCatching { json.decodeFromString<ApiErrorResponseDto>(it) }.getOrNull()
            }
            val msg = when (err.code()) {
                429 -> apiError?.error ?: "Too many reports submitted in a short time. Please wait a moment."
                400 -> apiError?.error ?: "Report details could not be validated. Please check your note and retry."
                else -> apiError?.error ?: "Could not submit your report right now. Please try again."
            }
            AiReportSubmitResult.Failure(msg)
        } catch (_: IOException) {
            AiReportSubmitResult.Failure(
                "Could not reach the Recipic backend to submit your report. Please check your connection and retry."
            )
        } catch (_: Throwable) {
            AiReportSubmitResult.Failure(
                "Something went wrong while sending your report. Please try again."
            )
        }
    }
}
