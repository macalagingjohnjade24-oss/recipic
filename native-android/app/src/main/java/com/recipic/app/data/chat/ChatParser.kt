package com.recipic.app.data.chat

import com.recipic.app.data.model.ChatMessageModel
import com.recipic.app.data.model.ChatRecipeContext
import com.recipic.app.data.model.ChatRecommendedRecipeItem
import com.recipic.app.data.model.ChatVideoSuggestionRef
import com.recipic.app.data.model.LanguageCode
import com.recipic.app.data.remote.ApiErrorResponseDto
import com.recipic.app.data.remote.BackendNotConfiguredException
import com.recipic.app.data.remote.ChatActiveRecipeContextDto
import com.recipic.app.data.remote.ChatHistoryTurnDto
import com.recipic.app.data.remote.ChatRecommendedRecipeDto
import com.recipic.app.data.remote.ChatRequestDto
import com.recipic.app.data.remote.ChatResponseDto
import com.recipic.app.data.remote.ChatUserContextDto
import com.recipic.app.data.repository.PersistedUserState
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

enum class ChatFailureKind {
    NETWORK_UNAVAILABLE,
    TIMEOUT,
    RATE_LIMITED,
    AI_NOT_CONFIGURED,
    INVALID_RESPONSE,
    UPSTREAM_ERROR,
}

data class ClassifiedChatError(
    val kind: ChatFailureKind,
    val httpStatus: Int? = null,
    val safeMessage: String,
)

data class ParsedChatReply(
    val reply: String,
    val recommendedRecipes: List<ChatRecommendedRecipeItem>,
    val videoSuggestion: ChatVideoSuggestionRef?,
)

/**
 * Pure JVM-testable request builder, response parser, and error classifier for `POST /api/chat`.
 */
object ChatParser {

    fun validateUserMessage(raw: String): String? {
        val cleaned = raw.trim()
        if (cleaned.isEmpty()) return null
        return cleaned.take(2000)
    }

    fun buildChatRequest(
        message: String,
        priorMessages: List<ChatMessageModel>,
        userState: PersistedUserState,
        recipeContext: ChatRecipeContext?,
    ): ChatRequestDto {
        val cleanMsg = message.trim().take(2000)
        val trimmedHistory = priorMessages
            .filter { it.message.isNotBlank() && (it.sender == "user" || it.sender == "assistant") }
            .takeLast(12)
            .map { turn ->
                ChatHistoryTurnDto(
                    role = turn.sender,
                    content = turn.message.trim().take(4000),
                )
            }
            .toMutableList()

        // Avoid duplicate trailing user turn if caller already persisted optimistic user message
        if (trimmedHistory.isNotEmpty() &&
            trimmedHistory.last().role == "user" &&
            trimmedHistory.last().content == cleanMsg
        ) {
            trimmedHistory.removeAt(trimmedHistory.lastIndex)
        }

        val cleanDietary = userState.dietaryPreferences
            .map { it.trim() }
            .filter {
                it.isNotEmpty() &&
                    !it.equals("No specific preference", ignoreCase = true) &&
                    !it.equals("No restrictions", ignoreCase = true)
            }
        val cleanAllergies = userState.allergies
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.equals("None", ignoreCase = true) }

        val recipeDto = recipeContext?.let { ctx ->
            ChatActiveRecipeContextDto(
                dishName = ctx.dishName.trim().take(120),
                servings = ctx.servings.coerceIn(1, 20),
                category = ctx.category.trim().take(60).takeIf { it.isNotEmpty() },
                ingredients = ctx.ingredients.map { it.trim().take(100) }.filter { it.isNotEmpty() }.take(40),
            )
        }

        return ChatRequestDto(
            message = cleanMsg,
            history = trimmedHistory,
            context = ChatUserContextDto(
                nickname = userState.nickname.trim().take(60).takeIf { it.isNotEmpty() },
                cookingExperience = userState.cookingExperience.label,
                dietaryPreferences = cleanDietary,
                allergies = cleanAllergies,
                language = userState.language.code,
                defaultServings = userState.defaultServings.coerceIn(1, 20),
                currentRecipe = recipeDto,
            ),
        )
    }

    fun cleanPlainTextReply(raw: String): String =
        raw.trim().replace(Regex("\\*\\*([^*\\n]+?)\\*\\*"), "$1")

    fun parseChatResponse(dto: ChatResponseDto): ParsedChatReply? {
        val reply = cleanPlainTextReply(dto.reply)
        if (reply.isEmpty()) return null

        val recs = mutableListOf<ChatRecommendedRecipeItem>()
        val seenDishes = mutableSetOf<String>()

        fun addDto(item: ChatRecommendedRecipeDto?) {
            if (item == null) return
            val dish = item.dishName.trim()
            val desc = item.description.trim()
            if (dish.isEmpty() || desc.isEmpty()) return
            val key = dish.lowercase()
            if (!seenDishes.add(key) || recs.size >= 4) return
            recs.add(
                ChatRecommendedRecipeItem(
                    dishName = dish,
                    description = desc,
                    category = item.category?.trim()?.takeIf { it.isNotEmpty() } ?: "Filipino Ulam",
                    difficulty = item.difficulty?.trim()?.takeIf { it.isNotEmpty() } ?: "Beginner",
                    prepTime = item.prepTime?.takeIf { it in 1..600 },
                    cookTime = item.cookTime?.takeIf { it in 1..600 },
                    servings = item.servings?.takeIf { it in 1..20 },
                    estimatedCostPHP = item.estimatedCostPHP?.takeIf { it.isFinite() && it >= 0.0 },
                    ingredientPreview = item.ingredientPreview.orEmpty()
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                        .take(6),
                    allergens = item.allergens.orEmpty()
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                        .distinct(),
                )
            )
        }

        dto.recommendedRecipes.forEach { addDto(it) }
        addDto(dto.recommendedRecipe)

        val videoSuggestion = dto.videoSuggestion?.let { v ->
            val dish = v.dishName.trim()
            val query = v.query.trim().ifEmpty { if (dish.isNotEmpty()) "$dish cooking tutorial" else "" }
            if (dish.isNotEmpty() && query.isNotEmpty()) {
                ChatVideoSuggestionRef(dishName = dish, query = query)
            } else {
                null
            }
        }

        return ParsedChatReply(
            reply = reply,
            recommendedRecipes = recs,
            videoSuggestion = videoSuggestion,
        )
    }

    fun buildSuggestedQuestions(
        recipeContext: ChatRecipeContext?,
        language: LanguageCode,
    ): List<String> {
        if (recipeContext != null) {
            val dish = recipeContext.dishName
            return when (language) {
                LanguageCode.TL -> listOf(
                    "Paano ko mababawasan ang alat ng $dish?",
                    "Ano ang puwedeng pamalit sa sangkap ng $dish?",
                    "Gaano katagal dapat lutuin ang $dish?",
                    "Puwede ko bang bawasan o dagdagan ang servings nito?",
                )
                LanguageCode.CEB -> listOf(
                    "Unsaon pagpaminos sa parat sa $dish?",
                    "Unsay puwedeng ipuli sa sangkap sa $dish?",
                    "Unsa ka dugay lutuon ang $dish?",
                    "Puwede ba nako usbon ang kadaghanon sa servings?",
                )
                LanguageCode.EN -> listOf(
                    "How can I make $dish less salty?",
                    "What ingredients can I substitute in $dish?",
                    "How do I know when $dish is fully cooked?",
                    "Can I cook $dish with fewer ingredients?",
                )
            }
        }

        return when (language) {
            LanguageCode.TL -> listOf(
                "Ano ang puwedeng lutuin gamit ang manok?",
                "Paano magluto ng Chicken Adobo?",
                "Ano ang puwedeng pamalit sa gata ng niyog?",
                "Paano mas pasasarapin ang sabaw ko?",
                "Magmungkahi ng tipid na ulam na wala pang ₱100.",
            )
            LanguageCode.CEB -> listOf(
                "Unsay puwedeng lutuon gamit ang manok?",
                "Unsaon pagluto og Chicken Adobo?",
                "Unsay puwedeng ipuli sa tuno sa lubi?",
                "Unsaon pagpalami pa sa akong sabaw?",
                "Paghatag og barato nga sud-an ubos sa ₱100.",
            )
            LanguageCode.EN -> listOf(
                "What can I cook with chicken?",
                "How do I make Filipino adobo?",
                "What can I substitute for coconut milk?",
                "How do I make my soup more flavorful?",
                "Suggest an affordable meal under ₱100.",
            )
        }
    }

    fun buildConversationTitle(
        firstUserMessage: String,
        recipeContext: ChatRecipeContext?,
    ): String {
        if (recipeContext != null && recipeContext.dishName.isNotBlank()) {
            return recipeContext.dishName.trim().take(50)
        }
        val clean = firstUserMessage.replace(Regex("\\s+"), " ").trim()
        if (clean.isEmpty()) return "New conversation"
        return if (clean.length <= 44) clean else "${clean.take(43)}…"
    }

    fun classifyThrowable(throwable: Throwable, json: Json): ClassifiedChatError {
        if (throwable is BackendNotConfiguredException) {
            return ClassifiedChatError(
                kind = ChatFailureKind.AI_NOT_CONFIGURED,
                safeMessage = throwable.userMessage,
            )
        }
        if (throwable is HttpException) {
            val status = throwable.code()
            val bodyText = runCatching { throwable.response()?.errorBody()?.string() }.getOrNull()
            val parsed = bodyText?.let { raw ->
                runCatching { json.decodeFromString<ApiErrorResponseDto>(raw) }.getOrNull()
            }
            val code = parsed?.code?.trim()?.uppercase()
            val msg = sanitizeMessage(parsed?.error)
            return when {
                status == 429 || code == "RATE_LIMITED" -> ClassifiedChatError(
                    kind = ChatFailureKind.RATE_LIMITED,
                    httpStatus = status,
                    safeMessage = msg ?: "Recipic AI is busy right now. Wait a moment and tap Retry.",
                )
                status == 504 || code == "TIMEOUT" -> ClassifiedChatError(
                    kind = ChatFailureKind.TIMEOUT,
                    httpStatus = status,
                    safeMessage = msg ?: "The assistant took too long to reply. Tap Retry to send again.",
                )
                code == "AI_NOT_CONFIGURED" -> ClassifiedChatError(
                    kind = ChatFailureKind.AI_NOT_CONFIGURED,
                    httpStatus = status,
                    safeMessage = "AI Cooking Assistant is not configured on the backend right now.",
                )
                code == "INVALID_RESPONSE" -> ClassifiedChatError(
                    kind = ChatFailureKind.INVALID_RESPONSE,
                    httpStatus = status,
                    safeMessage = msg ?: "The assistant returned an unexpected reply. Tap Retry.",
                )
                else -> ClassifiedChatError(
                    kind = ChatFailureKind.UPSTREAM_ERROR,
                    httpStatus = status,
                    safeMessage = msg ?: "Couldn't get an answer right now. Your question is still here — tap Retry.",
                )
            }
        }

        return when (throwable) {
            is SocketTimeoutException -> ClassifiedChatError(
                kind = ChatFailureKind.TIMEOUT,
                safeMessage = "Connection timed out while contacting Recipic AI. Tap Retry.",
            )
            is UnknownHostException,
            is ConnectException,
            is NoRouteToHostException,
            is IOException,
            -> ClassifiedChatError(
                kind = ChatFailureKind.NETWORK_UNAVAILABLE,
                safeMessage = "Couldn't reach the Recipic backend. Check your connection and tap Retry.",
            )
            else -> ClassifiedChatError(
                kind = ChatFailureKind.UPSTREAM_ERROR,
                safeMessage = "Couldn't get an answer right now. Tap Retry.",
            )
        }
    }

    private fun sanitizeMessage(raw: String?): String? {
        val text = raw?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val low = text.lowercase()
        val sensitive = listOf("api_key", "apikey", ".env", "gemini_api_key", "stack", "exception", "bearer ")
        if (sensitive.any { low.contains(it) }) return null
        return text.take(220)
    }
}
