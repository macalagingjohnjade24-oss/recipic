package com.recipic.app.data.recipe

import com.recipic.app.data.model.RecipeIngredient
import com.recipic.app.data.model.RecipeModel
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToInt

data class ScaledIngredient(
    val original: RecipeIngredient,
    val displayQuantity: String,
    val scaledNumericQuantity: Double?,
    val isScalable: Boolean,
    val scalingNote: String? = null,
    val scaledCostPHP: Double?,
)

data class CostBreakdownItem(
    val ingredientId: String,
    val ingredientName: String,
    val quantityText: String,
    val estimatedCostPHP: Double?,
    val unitPriceNote: String?,
)

data class RecipeCostSummary(
    val servings: Int,
    val items: List<CostBreakdownItem>,
    val pricedItemCount: Int,
    val unpricedItemCount: Int,
    val totalEstimatedPHP: Double?,
    val perServingEstimatedPHP: Double?,
    val currencySymbol: String = "₱",
    val currencyCode: String = "PHP",
)

/**
 * Pure JVM-testable serving scaling, culinary quantity formatting, and transparent cost calculations.
 * Always computes from the original unmodified recipe servings to avoid cumulative rounding drift.
 */
object RecipeMath {

    private val nonQuantitativeTerms = listOf(
        "to taste",
        "as needed",
        "optional",
        "for garnish",
        "for serving",
        "for frying",
        "a pinch",
        "pinch",
        "dash",
        "splash",
        "some",
        "few",
        "handful",
        "pampalasa",
    )

    fun isNonQuantitative(ingredient: RecipeIngredient): Boolean {
        val unitLow = ingredient.unit.trim().lowercase()
        val nameLow = ingredient.name.trim().lowercase()
        if (ingredient.quantity <= 0.0) return true
        return nonQuantitativeTerms.any { term ->
            unitLow.contains(term) || (unitLow.isEmpty() && nameLow.contains(term))
        }
    }

    /**
     * Scales every ingredient from [originalServings] to [targetServings] without mutating [ingredients].
     */
    fun scaleIngredients(
        ingredients: List<RecipeIngredient>,
        originalServings: Int,
        targetServings: Int,
    ): List<ScaledIngredient> {
        val safeBase = originalServings.coerceAtLeast(1)
        val safeTarget = targetServings.coerceIn(1, 20)
        val ratio = safeTarget.toDouble() / safeBase.toDouble()

        return ingredients.map { item ->
            val nonQuant = isNonQuantitative(item)
            val scaledCost = item.estimatedCostPHP?.let { baseCost ->
                if (baseCost >= 0.0) ((baseCost * ratio) * 100.0).roundToInt() / 100.0 else null
            }

            if (nonQuant) {
                val qtyText = buildString {
                    if (item.quantity > 0.0) {
                        append(formatQuantity(item.quantity))
                        if (item.unit.isNotBlank()) append(' ')
                    }
                    if (item.unit.isNotBlank()) append(item.unit.trim())
                }.ifBlank { if (item.optional) "Optional" else "To taste" }

                ScaledIngredient(
                    original = item,
                    displayQuantity = qtyText,
                    scaledNumericQuantity = null,
                    isScalable = false,
                    scalingNote = if (safeTarget != safeBase) "Adjust to taste" else null,
                    scaledCostPHP = scaledCost,
                )
            } else {
                val scaled = item.quantity * ratio
                val formatted = formatQuantity(scaled)
                val display = if (item.unit.isNotBlank()) {
                    "$formatted ${item.unit.trim()}"
                } else {
                    formatted
                }
                ScaledIngredient(
                    original = item,
                    displayQuantity = display,
                    scaledNumericQuantity = scaled,
                    isScalable = true,
                    scalingNote = null,
                    scaledCostPHP = scaledCost,
                )
            }
        }
    }

    /**
     * Formats culinary quantities cleanly with common fractions (¼, ⅓, ½, ⅔, ¾)
     * or readable numbers (e.g., 1,000 for large gram counts, 1.5 for decimals).
     */
    fun formatQuantity(value: Double): String {
        if (!value.isFinite() || value <= 0.0) return "0"

        // Large culinary measurements (e.g., 1,333 g or 107 ml) read cleaner rounded to whole numbers
        if (value >= 25.0) {
            return formatWholeNumber(value.roundToInt().toLong())
        }

        val whole = floor(value).toLong()
        val frac = value - whole

        if (frac < 0.04) {
            return formatWholeNumber(whole)
        }
        if (frac > 0.96) {
            return formatWholeNumber(whole + 1)
        }

        val fractionSymbol = when {
            abs(frac - 0.25) <= 0.04 -> "¼"
            abs(frac - (1.0 / 3.0)) <= 0.04 -> "⅓"
            abs(frac - 0.5) <= 0.04 -> "½"
            abs(frac - (2.0 / 3.0)) <= 0.04 -> "⅔"
            abs(frac - 0.75) <= 0.04 -> "¾"
            else -> null
        }

        if (fractionSymbol != null) {
            return if (whole == 0L) fractionSymbol else "$whole $fractionSymbol"
        }

        val rounded1 = (value * 10.0).roundToInt() / 10.0
        return if (abs(rounded1 - rounded1.roundToInt()) < 0.001) {
            formatWholeNumber(rounded1.roundToInt().toLong())
        } else {
            String.format(Locale.US, "%.1f", rounded1)
        }
    }

    private fun formatWholeNumber(num: Long): String {
        return if (num >= 1000L) {
            NumberFormat.getIntegerInstance(Locale.US).format(num)
        } else {
            num.toString()
        }
    }

    /**
     * Builds a transparent cost breakdown strictly from available ingredient estimates.
     * Never fabricates prices for unpriced items (`estimatedCostPHP == null`).
     */
    fun buildCostBreakdown(
        recipe: RecipeModel,
        targetServings: Int,
    ): RecipeCostSummary {
        val safeBase = recipe.servings.coerceAtLeast(1)
        val safeTarget = targetServings.coerceIn(1, 20)
        val ratio = safeTarget.toDouble() / safeBase.toDouble()
        val scaledList = scaleIngredients(recipe.ingredients, safeBase, safeTarget)

        val items = scaledList.map { scaled ->
            CostBreakdownItem(
                ingredientId = scaled.original.id.ifBlank { scaled.original.name },
                ingredientName = scaled.original.name,
                quantityText = scaled.displayQuantity,
                estimatedCostPHP = scaled.scaledCostPHP,
                unitPriceNote = scaled.original.unitPriceNote,
            )
        }

        val priced = items.mapNotNull { it.estimatedCostPHP }
        val unpricedCount = items.size - priced.size

        val total: Double? = when {
            priced.isNotEmpty() -> {
                val sum = priced.sum()
                (sum * 100.0).roundToInt() / 100.0
            }
            recipe.estimatedCostPHP != null && recipe.estimatedCostPHP >= 0.0 -> {
                ((recipe.estimatedCostPHP * ratio) * 100.0).roundToInt() / 100.0
            }
            else -> null
        }

        val perServing = total?.let { ((it / safeTarget.toDouble()) * 100.0).roundToInt() / 100.0 }

        return RecipeCostSummary(
            servings = safeTarget,
            items = items,
            pricedItemCount = priced.size,
            unpricedItemCount = unpricedCount,
            totalEstimatedPHP = total,
            perServingEstimatedPHP = perServing,
        )
    }

    /**
     * Parses a raw ingredient string (fallback utility when structured fields are absent).
     */
    fun parseIngredientString(raw: String, fallbackId: String = "ing-1"): RecipeIngredient {
        val trimmed = raw.trim()
        val regex = Regex("""^(\d+(?:\.\d+)?|\d+/\d+)\s*([a-zA-Z]+)?\s+(.+)$""")
        val match = regex.matchEntire(trimmed)
        if (match != null) {
            val rawQty = match.groupValues[1]
            val qty = if (rawQty.contains('/')) {
                val parts = rawQty.split('/')
                val n = parts.getOrNull(0)?.toDoubleOrNull() ?: 1.0
                val d = parts.getOrNull(1)?.toDoubleOrNull()?.takeIf { it > 0.0 } ?: 1.0
                n / d
            } else {
                rawQty.toDoubleOrNull() ?: 1.0
            }
            val unit = match.groupValues[2].trim()
            val name = match.groupValues[3].trim()
            return RecipeIngredient(
                id = fallbackId,
                name = name.ifEmpty { trimmed },
                quantity = qty,
                unit = unit,
            )
        }
        return RecipeIngredient(
            id = fallbackId,
            name = trimmed,
            quantity = 0.0,
            unit = "to taste",
        )
    }

    /**
     * Finds ingredients referenced inside a specific cooking step instruction for contextual Cooking Mode chips.
     */
    fun matchStepIngredients(
        stepDescription: String,
        scaledIngredients: List<ScaledIngredient>,
    ): List<ScaledIngredient> {
        val stepLow = stepDescription.lowercase()
        return scaledIngredients.filter { item ->
            val words = item.original.name
                .lowercase()
                .split(Regex("[^a-z0-9]+"))
                .filter { it.length >= 3 }
            words.any { w -> stepLow.contains(w) }
        }
    }
}
