package com.recipic.app.data.chat

import com.recipic.app.data.model.ChatMessageModel
import com.recipic.app.data.model.ChatRecipeContext
import com.recipic.app.data.model.CookingExperience
import com.recipic.app.data.model.LanguageCode
import com.recipic.app.data.remote.ApiClientFactory
import com.recipic.app.data.remote.ChatRecommendedRecipeDto
import com.recipic.app.data.remote.ChatResponseDto
import com.recipic.app.data.remote.ChatVideoSuggestionDto
import com.recipic.app.data.repository.PersistedUserState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.ConnectException
import java.net.SocketTimeoutException

class ChatParserTest {

    @Test
    fun validatesEmptyAndOversizedUserMessages() {
        assertNull(ChatParser.validateUserMessage("   \n\t "))
        assertEquals("How do I cook adobo?", ChatParser.validateUserMessage("  How do I cook adobo?  "))
        assertEquals(2000, ChatParser.validateUserMessage("a".repeat(2500))?.length)
    }

    @Test
    fun buildsMultiTurnRequestWithActiveRecipeAndProfileContextAndNoTrailingDuplicate() {
        val prior = listOf(
            ChatMessageModel("m1", "c1", "user", "How do I cook Chicken Adobo?", createdAt = "t1"),
            ChatMessageModel("m2", "c1", "assistant", "Simmer chicken in soy sauce and vinegar.", createdAt = "t2"),
            ChatMessageModel("m3", "c1", "user", "How can I make it less salty?", createdAt = "t3"),
        )
        val userState = PersistedUserState(
            isHydrated = true,
            nickname = "Chef",
            cookingExperience = CookingExperience.INTERMEDIATE,
            dietaryPreferences = listOf("Low-carb", "No specific preference"),
            allergies = listOf("Peanuts", "Shellfish"),
            language = LanguageCode.EN,
            defaultServings = 6,
        )
        val recipeCtx = ChatRecipeContext(
            recipeId = "r1",
            dishName = "Chicken Adobo",
            servings = 8,
            category = "Filipino Ulam",
            ingredients = listOf("Chicken thighs", "Soy sauce", "Cane vinegar"),
        )

        val req = ChatParser.buildChatRequest(
            message = "How can I make it less salty?",
            priorMessages = prior,
            userState = userState,
            recipeContext = recipeCtx,
        )

        assertEquals("How can I make it less salty?", req.message)
        // Trailing duplicate user turn is stripped cleanly
        assertEquals(2, req.history.size)
        assertEquals("user", req.history[0].role)
        assertEquals("assistant", req.history[1].role)
        assertEquals("Chicken Adobo", req.context.currentRecipe?.dishName)
        assertEquals(8, req.context.currentRecipe?.servings)
        assertEquals(listOf("Low-carb"), req.context.dietaryPreferences)
        assertEquals(listOf("Peanuts", "Shellfish"), req.context.allergies)
        assertEquals("en", req.context.language)
    }

    @Test
    fun parsesMultipleDistinctRecipeRecommendationsAndVideoSuggestion() {
        val dto = ChatResponseDto(
            reply = "Here are two classic Filipino dishes to try.",
            recommendedRecipe = ChatRecommendedRecipeDto(
                dishName = "Chicken Adobo",
                description = "Savory braised chicken.",
                prepTime = 15,
                cookTime = 30,
                servings = 4,
                estimatedCostPHP = 220.0,
            ),
            recommendedRecipes = listOf(
                ChatRecommendedRecipeDto(dishName = "Chicken Adobo", description = "Duplicate should dedupe."),
                ChatRecommendedRecipeDto(dishName = "Tinolang Manok", description = "Ginger chicken soup."),
            ),
            videoSuggestion = ChatVideoSuggestionDto(
                dishName = "Chicken Adobo",
                query = "Chicken Adobo cooking tutorial",
            ),
        )

        val parsed = ChatParser.parseChatResponse(dto)
        assertNotNull(parsed)
        assertEquals(2, parsed?.recommendedRecipes?.size)
        assertEquals("Chicken Adobo", parsed?.recommendedRecipes?.get(0)?.dishName)
        assertEquals("Tinolang Manok", parsed?.recommendedRecipes?.get(1)?.dishName)
        assertEquals("Chicken Adobo", parsed?.videoSuggestion?.dishName)

        // Blank reply rejected
        assertNull(ChatParser.parseChatResponse(ChatResponseDto(reply = "   ")))
    }

    @Test
    fun buildsContextAwareSuggestionsAndClassifiesErrorsSafely() {
        val adoboSugs = ChatParser.buildSuggestedQuestions(
            ChatRecipeContext(dishName = "Chicken Adobo", servings = 4),
            LanguageCode.EN,
        )
        assertTrue(adoboSugs.all { it.contains("Chicken Adobo") })

        val tlSugs = ChatParser.buildSuggestedQuestions(null, LanguageCode.TL)
        assertTrue(tlSugs.isNotEmpty())

        val netErr = ChatParser.classifyThrowable(ConnectException("Refused"), ApiClientFactory.json)
        assertEquals(ChatFailureKind.NETWORK_UNAVAILABLE, netErr.kind)
        assertFalse(netErr.safeMessage.lowercase().contains("api_key"))

        val timeoutErr = ChatParser.classifyThrowable(SocketTimeoutException("Timed out"), ApiClientFactory.json)
        assertEquals(ChatFailureKind.TIMEOUT, timeoutErr.kind)
    }

    @Test
    fun stripsMarkdownBoldMarkersForCleanPlainTextChatBubbles() {
        val dto = ChatResponseDto(
            reply = "Avoid **peanut sauce** and use **chicken breast** for 10-15 minutes.",
        )
        val parsed = ChatParser.parseChatResponse(dto)
        assertEquals("Avoid peanut sauce and use chicken breast for 10-15 minutes.", parsed?.reply)
    }
}
