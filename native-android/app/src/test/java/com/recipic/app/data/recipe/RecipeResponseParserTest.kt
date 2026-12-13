package com.recipic.app.data.recipe

import com.recipic.app.data.remote.ApiClientFactory
import com.recipic.app.data.remote.GeneratedIngredientDto
import com.recipic.app.data.remote.GeneratedInstructionDto
import com.recipic.app.data.remote.GeneratedRecipeDto
import com.recipic.app.data.remote.GeneratedSubstitutionDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.ConnectException
import java.net.SocketTimeoutException

class RecipeResponseParserTest {

    private fun validDto(dishName: String = "Chicken Adobo"): GeneratedRecipeDto = GeneratedRecipeDto(
        dishName = dishName,
        description = "Savory Filipino braised chicken.",
        category = "Filipino Ulam",
        difficulty = "Beginner",
        preparationTime = 15,
        cookingTime = 35,
        totalTime = 50,
        servings = 4,
        estimatedCostPHP = 220.0,
        ingredients = listOf(
            GeneratedIngredientDto("ing-1", "Chicken", 500.0, "g", estimatedCostPHP = 150.0),
            GeneratedIngredientDto("ing-2", "Soy sauce", 0.5, "cup", estimatedCostPHP = 20.0),
        ),
        instructions = listOf(
            GeneratedInstructionDto(1, "Marinate", "Combine chicken and soy sauce.", 15, "Cover bowl"),
            GeneratedInstructionDto(2, "Simmer", "Simmer until tender.", 25),
        ),
        substitutions = listOf(
            GeneratedSubstitutionDto("Soy sauce", "Peanut sauce", "Conflicting peanut swap"),
            GeneratedSubstitutionDto("Cane vinegar", "Calamansi juice", "Safe citrus swap"),
        ),
        tips = listOf("Serve with warm rice."),
        allergens = listOf("Soy"),
    )

    @Test
    fun manualCorrectionPreservesConfirmedDishNameAndScanPhotoAndFiltersAllergens() {
        val parsed = RecipeResponseParser.parseGeneratedRecipe(
            dto = validDto(dishName = "Chicken Ginger Soup"),
            recipeId = "recipe-scan-123",
            confirmedDishName = "Tinolang Manok",
            wasManuallyCorrected = true,
            scanImageUri = "file:///app/recipic_scans/tinola.jpg",
            userAllergies = listOf("Peanuts"),
        )

        assertTrue(parsed is ParsedRecipeResult.Valid)
        val recipe = (parsed as ParsedRecipeResult.Valid).recipe
        assertEquals("Tinolang Manok", recipe.dishName)
        assertEquals("file:///app/recipic_scans/tinola.jpg", recipe.imageUri)
        assertTrue(recipe.isAIGenerated)
        assertEquals(1, recipe.substitutions.size)
        assertEquals("Calamansi juice", recipe.substitutions.first().substitute)
    }

    @Test
    fun rejectsMalformedRecipesWithMissingIngredientsOrInstructions() {
        val noIngredients = validDto().copy(ingredients = emptyList())
        val res1 = RecipeResponseParser.parseGeneratedRecipe(
            dto = noIngredients,
            recipeId = "r1",
            confirmedDishName = "Chicken Adobo",
            wasManuallyCorrected = false,
            scanImageUri = null,
            userAllergies = emptyList(),
        )
        assertTrue(res1 is ParsedRecipeResult.Invalid)

        val noSteps = validDto().copy(instructions = emptyList())
        val res2 = RecipeResponseParser.parseGeneratedRecipe(
            dto = noSteps,
            recipeId = "r2",
            confirmedDishName = "Chicken Adobo",
            wasManuallyCorrected = false,
            scanImageUri = null,
            userAllergies = emptyList(),
        )
        assertTrue(res2 is ParsedRecipeResult.Invalid)
    }

    @Test
    fun classifiesNetworkAndTimeoutFailuresSafely() {
        val netErr = RecipeResponseParser.classifyThrowable(
            ConnectException("Connection refused"),
            ApiClientFactory.json,
        )
        assertEquals(RecipeFailureKind.NETWORK_UNAVAILABLE, netErr.kind)
        assertFalse(netErr.safeMessage.lowercase().contains("api_key"))

        val timeoutErr = RecipeResponseParser.classifyThrowable(
            SocketTimeoutException("Read timed out"),
            ApiClientFactory.json,
        )
        assertEquals(RecipeFailureKind.TIMEOUT, timeoutErr.kind)
    }
}
