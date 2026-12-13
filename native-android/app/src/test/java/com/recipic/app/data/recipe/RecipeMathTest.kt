package com.recipic.app.data.recipe

import com.recipic.app.data.model.RecipeIngredient
import com.recipic.app.data.model.RecipeInstructionStep
import com.recipic.app.data.model.RecipeModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RecipeMathTest {

    private fun sampleAdobo(): RecipeModel = RecipeModel(
        id = "test-adobo",
        dishName = "Chicken Adobo",
        description = "Braised chicken in soy sauce and vinegar.",
        category = "Filipino Ulam",
        difficulty = "Easy",
        preparationTime = 15,
        cookingTime = 35,
        totalTime = 50,
        servings = 4,
        estimatedCostPHP = 228.0,
        ingredients = listOf(
            RecipeIngredient("1", "Chicken thighs", 500.0, "g", estimatedCostPHP = 150.0),
            RecipeIngredient("2", "Soy sauce", 0.5, "cup", estimatedCostPHP = 18.0),
            RecipeIngredient("3", "Cane vinegar", 0.25, "cup", estimatedCostPHP = 10.0),
            RecipeIngredient("4", "Salt and pepper", 0.0, "to taste", estimatedCostPHP = null),
            RecipeIngredient("5", "Green onions", 1.0, "for garnish", optional = true, estimatedCostPHP = null),
        ),
        instructions = listOf(
            RecipeInstructionStep(1, "Marinate", "Combine chicken thighs and soy sauce in a bowl.", 15),
        ),
    )

    @Test
    fun scalesFromOriginalServingsWithoutCumulativeDrift() {
        val ingredients = sampleAdobo().ingredients
        // Scale 4 -> 6, then 4 -> 2, then 4 -> 8, then back to 4: always exact!
        val scaled6 = RecipeMath.scaleIngredients(ingredients, originalServings = 4, targetServings = 6)
        assertEquals("750 g", scaled6[0].displayQuantity)
        assertEquals("¾ cup", scaled6[1].displayQuantity)
        assertEquals("0.4 cup", scaled6[2].displayQuantity)

        val scaled8 = RecipeMath.scaleIngredients(ingredients, originalServings = 4, targetServings = 8)
        assertEquals("1,000 g", scaled8[0].displayQuantity)
        assertEquals("1 cup", scaled8[1].displayQuantity)
        assertEquals("½ cup", scaled8[2].displayQuantity)

        val scaledBack4 = RecipeMath.scaleIngredients(ingredients, originalServings = 4, targetServings = 4)
        assertEquals("500 g", scaledBack4[0].displayQuantity)
        assertEquals("½ cup", scaledBack4[1].displayQuantity)
        assertEquals("¼ cup", scaledBack4[2].displayQuantity)
    }

    @Test
    fun nonQuantitativeIngredientsNeverProduceBrokenNumbers() {
        val ingredients = sampleAdobo().ingredients
        val scaled8 = RecipeMath.scaleIngredients(ingredients, originalServings = 4, targetServings = 8)

        val salt = scaled8[3]
        assertFalse(salt.isScalable)
        assertNull(salt.scaledNumericQuantity)
        assertEquals("to taste", salt.displayQuantity)
        assertEquals("Adjust to taste", salt.scalingNote)

        val garnish = scaled8[4]
        assertFalse(garnish.isScalable)
        assertNull(garnish.scaledNumericQuantity)
    }

    @Test
    fun formatsCommonCulinaryFractionsCleanly() {
        assertEquals("¼", RecipeMath.formatQuantity(0.25))
        assertEquals("⅓", RecipeMath.formatQuantity(1.0 / 3.0))
        assertEquals("½", RecipeMath.formatQuantity(0.5))
        assertEquals("⅔", RecipeMath.formatQuantity(2.0 / 3.0))
        assertEquals("¾", RecipeMath.formatQuantity(0.75))
        assertEquals("1 ½", RecipeMath.formatQuantity(1.5))
        assertEquals("2 ¼", RecipeMath.formatQuantity(2.25))
        assertEquals("1,250", RecipeMath.formatQuantity(1250.0))
        assertEquals("1,333", RecipeMath.formatQuantity(1333.3333))
        assertEquals("107", RecipeMath.formatQuantity(106.6667))
    }

    @Test
    fun costBreakdownScalesPricedItemsAndNeverFabricatesMissingCosts() {
        val recipe = sampleAdobo()
        val summary4 = RecipeMath.buildCostBreakdown(recipe, targetServings = 4)
        assertEquals(3, summary4.pricedItemCount)
        assertEquals(2, summary4.unpricedItemCount)
        assertEquals(178.0, summary4.totalEstimatedPHP ?: -1.0, 0.01)
        assertEquals(44.5, summary4.perServingEstimatedPHP ?: -1.0, 0.01)
        assertNull(summary4.items[3].estimatedCostPHP)
        assertNull(summary4.items[4].estimatedCostPHP)

        val summary8 = RecipeMath.buildCostBreakdown(recipe, targetServings = 8)
        assertEquals(356.0, summary8.totalEstimatedPHP ?: -1.0, 0.01)
        assertEquals(44.5, summary8.perServingEstimatedPHP ?: -1.0, 0.01)

        // Recipe with zero priced items and null total returns null (Unavailable), never 0 or fabricated amount
        val unpricedRecipe = recipe.copy(
            estimatedCostPHP = null,
            ingredients = recipe.ingredients.map { it.copy(estimatedCostPHP = null) },
        )
        val unpricedSummary = RecipeMath.buildCostBreakdown(unpricedRecipe, targetServings = 4)
        assertNull(unpricedSummary.totalEstimatedPHP)
        assertNull(unpricedSummary.perServingEstimatedPHP)
    }

    @Test
    fun parsesRawIngredientStringsAndMatchesStepIngredients() {
        val parsed = RecipeMath.parseIngredientString("1/2 cup soy sauce", "ing-test")
        assertEquals(0.5, parsed.quantity, 0.001)
        assertEquals("cup", parsed.unit)
        assertEquals("soy sauce", parsed.name)

        val scaled = RecipeMath.scaleIngredients(sampleAdobo().ingredients, 4, 4)
        val matched = RecipeMath.matchStepIngredients("Marinate chicken thighs in soy sauce.", scaled)
        assertEquals(2, matched.size)
        assertTrue(matched.any { it.original.name == "Chicken thighs" })
        assertTrue(matched.any { it.original.name == "Soy sauce" })
        assertNotNull(matched.firstOrNull())
    }
}
