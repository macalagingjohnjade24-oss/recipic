package com.recipic.app.data.recipe

import com.recipic.app.data.model.RecipeIngredient
import com.recipic.app.data.model.RecipeInstructionStep
import com.recipic.app.data.model.RecipeModel
import com.recipic.app.data.model.RecipeSubstitution
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AllergySafetyValidatorTest {

    @Test
    fun filtersOutSubstitutionsConflictingWithEnglishAndFilipinoAllergens() {
        val subs = listOf(
            RecipeSubstitution("Soy sauce", "Peanut sauce", "Rich nutty flavor"),
            RecipeSubstitution("Fish sauce", "Bagoong alamang", "Savory umami"),
            RecipeSubstitution("Soy sauce", "Coconut aminos", "Mildly sweet soy-free alternative"),
            RecipeSubstitution("Cane vinegar", "Calamansi juice", "Bright Filipino citrus tang"),
            RecipeSubstitution("Cooking oil", "Mani oil", "Nutty aroma"),
        )

        val result = AllergySafetyValidator.filterSafeSubstitutions(
            substitutions = subs,
            userAllergies = listOf("Peanuts", "Shellfish"),
        )

        assertEquals(2, result.safeSubstitutions.size)
        assertEquals(3, result.blockedCount)
        assertTrue(result.blockedAllergens.contains("Peanuts"))
        assertTrue(result.blockedAllergens.contains("Shellfish"))
        assertTrue(result.safeSubstitutions.any { it.substitute == "Coconut aminos" })
        assertTrue(result.safeSubstitutions.any { it.substitute == "Calamansi juice" })
    }

    @Test
    fun detectsRecipeAllergyWarningsForFilipinoDishes() {
        val sinigangHipon = RecipeModel(
            id = "sinigang-hipon",
            dishName = "Sinigang na Hipon",
            description = "Sour tamarind shrimp soup.",
            category = "Filipino Ulam",
            difficulty = "Easy",
            preparationTime = 15,
            cookingTime = 25,
            totalTime = 40,
            servings = 4,
            ingredients = listOf(
                RecipeIngredient("1", "Fresh shrimp (hipon)", 500.0, "g"),
                RecipeIngredient("2", "Tamarind", 1.0, "pack"),
            ),
            instructions = listOf(
                RecipeInstructionStep(1, "Simmer", "Simmer broth and add shrimp.", 15),
            ),
            allergens = listOf("Shellfish"),
        )

        val warnings = AllergySafetyValidator.findRecipeAllergyWarnings(
            recipe = sinigangHipon,
            userAllergies = listOf("Peanuts", "Shellfish"),
        )

        assertEquals(listOf("Shellfish"), warnings)
    }

    @Test
    fun appliesSubstitutionImmutablyWithoutMutatingOriginalList() {
        val original = listOf(
            RecipeIngredient("1", "Cane vinegar", 0.25, "cup"),
            RecipeIngredient("2", "Chicken thighs", 500.0, "g"),
        )
        val sub = RecipeSubstitution("Cane vinegar", "Calamansi juice", "Bright citrus tang")

        val swapped = AllergySafetyValidator.applySubstitutionToIngredients(original, sub)

        assertEquals("Cane vinegar", original[0].name) // Original untouched
        assertEquals("Calamansi juice (instead of Cane vinegar)", swapped[0].name)
        assertEquals("Chicken thighs", swapped[1].name)
    }
}
