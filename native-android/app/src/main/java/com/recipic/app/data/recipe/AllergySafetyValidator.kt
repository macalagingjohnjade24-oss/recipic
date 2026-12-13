package com.recipic.app.data.recipe

import com.recipic.app.data.model.RecipeIngredient
import com.recipic.app.data.model.RecipeModel
import com.recipic.app.data.model.RecipeSubstitution

data class FilteredSubstitutionsResult(
    val safeSubstitutions: List<RecipeSubstitution>,
    val blockedCount: Int,
    val blockedAllergens: List<String>,
)

/**
 * Pure JVM-testable allergy safety guard ensuring substitutions and warnings respect known user allergies.
 * Treats allergies strictly separate from dietary preferences and includes English + Filipino culinary terms.
 */
object AllergySafetyValidator {

    private val allergenKeywords: Map<String, List<String>> = mapOf(
        "peanuts" to listOf("peanut", "peanuts", "mani", "peanut butter", "kare-kare mix", "groundnut"),
        "shellfish" to listOf(
            "shellfish", "shrimp", "prawn", "hipon", "crab", "alimango", "alimasag",
            "lobster", "mussel", "tahong", "oyster", "talaba", "clam", "halaan",
            "squid", "pusit", "scallop", "bagoong alamang", "shrimp paste", "alamang",
        ),
        "dairy" to listOf(
            "dairy", "milk", "gatas", "butter", "mantikilya", "cheese", "keso",
            "cream", "yogurt", "ghee", "whey", "casein", "condensed milk", "evaporated milk",
        ),
        "eggs" to listOf("egg", "eggs", "itlog", "mayonnaise", "mayo", "meringue", "albumin"),
        "soy" to listOf("soy", "toyo", "soy sauce", "tofu", "tokwa", "tamari", "miso", "edamame", "taho", "tausi"),
        "gluten" to listOf(
            "gluten", "wheat", "flour", "harina", "bread", "tinapay", "breadcrumb",
            "pasta", "noodle", "pancit canton", "barley", "rye", "soy sauce", "seitan",
        ),
        "wheat" to listOf(
            "wheat", "gluten", "flour", "harina", "bread", "tinapay", "breadcrumb", "pasta", "seitan",
        ),
        "tree nuts" to listOf(
            "almond", "cashew", "kasoy", "walnut", "pecan", "pistachio",
            "hazelnut", "macadamia", "pine nut", "brazil nut", "chestnut",
        ),
        "fish" to listOf(
            "fish", "isda", "patis", "fish sauce", "bangus", "tilapia", "salmon",
            "tuna", "sardine", "anchovy", "dilis", "galunggong", "bagoong isda", "tuyo", "daing",
        ),
    )

    private fun keywordsForAllergy(allergy: String): List<String> {
        val norm = allergy.trim().lowercase()
        if (norm.isEmpty() || norm == "none") return emptyList()
        val matched = mutableSetOf<String>()
        allergenKeywords.forEach { (key, terms) ->
            if (norm.contains(key) || key.contains(norm)) {
                matched.addAll(terms)
            }
        }
        if (matched.isEmpty()) {
            norm.split('/', ',').map { it.trim() }.filter { it.length >= 3 }.forEach {
                matched.add(it)
            }
        }
        return matched.toList()
    }

    /**
     * Returns all user allergies that conflict with [text].
     */
    fun findConflictingAllergies(text: String, userAllergies: List<String>): List<String> {
        if (text.isBlank() || userAllergies.isEmpty()) return emptyList()
        val low = text.lowercase()
        return userAllergies.filter { allergy ->
            keywordsForAllergy(allergy).any { keyword ->
                containsWholeTerm(low, keyword)
            }
        }.distinct()
    }

    /**
     * Filters out any substitution whose substitute conflicts with any known user allergy.
     */
    fun filterSafeSubstitutions(
        substitutions: List<RecipeSubstitution>,
        userAllergies: List<String>,
    ): FilteredSubstitutionsResult {
        if (userAllergies.isEmpty()) {
            return FilteredSubstitutionsResult(
                safeSubstitutions = substitutions,
                blockedCount = 0,
                blockedAllergens = emptyList(),
            )
        }
        val safe = mutableListOf<RecipeSubstitution>()
        val blockedAllergens = linkedSetOf<String>()
        var blockedCount = 0

        substitutions.forEach { sub ->
            val conflicts = findConflictingAllergies(sub.substitute, userAllergies)
            if (conflicts.isEmpty()) {
                safe.add(sub)
            } else {
                blockedCount++
                blockedAllergens.addAll(conflicts)
            }
        }

        return FilteredSubstitutionsResult(
            safeSubstitutions = safe,
            blockedCount = blockedCount,
            blockedAllergens = blockedAllergens.toList(),
        )
    }

    /**
     * Checks a recipe's ingredients and declared allergens against the user's known allergies
     * so Recipe Details can warn the user clearly whenever an allergen overlap is detected.
     */
    fun findRecipeAllergyWarnings(
        recipe: RecipeModel,
        userAllergies: List<String>,
    ): List<String> {
        if (userAllergies.isEmpty()) return emptyList()
        val combinedText = buildString {
            append(recipe.dishName).append(' ')
            recipe.allergens.forEach { append(it).append(' ') }
            recipe.ingredients.forEach { append(it.name).append(' ') }
        }
        return findConflictingAllergies(combinedText, userAllergies)
    }

    /**
     * Applies an explicit user-approved substitution to an ingredient list, returning a new copy
     * without mutating the original list.
     */
    fun applySubstitutionToIngredients(
        ingredients: List<RecipeIngredient>,
        substitution: RecipeSubstitution,
    ): List<RecipeIngredient> {
        val origLow = substitution.original.trim().lowercase()
        var replaced = false
        return ingredients.map { ing ->
            if (!replaced && (
                    ing.name.lowercase().contains(origLow) ||
                        origLow.contains(ing.name.lowercase())
                    )
            ) {
                replaced = true
                ing.copy(name = "${substitution.substitute} (instead of ${ing.name})")
            } else {
                ing
            }
        }
    }

    private fun containsWholeTerm(haystack: String, term: String): Boolean {
        val escaped = Regex.escape(term)
        return Regex("""(?<![a-z0-9])$escaped(?![a-z0-9])""").containsMatchIn(haystack)
    }
}
