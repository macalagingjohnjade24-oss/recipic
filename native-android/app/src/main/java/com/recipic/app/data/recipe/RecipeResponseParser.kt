package com.recipic.app.data.recipe

import com.recipic.app.data.model.RecipeImageMetadata
import com.recipic.app.data.model.RecipeIngredient
import com.recipic.app.data.model.RecipeInstructionStep
import com.recipic.app.data.model.RecipeModel
import com.recipic.app.data.model.RecipeSubstitution
import com.recipic.app.data.remote.ApiErrorResponseDto
import com.recipic.app.data.remote.BackendNotConfiguredException
import com.recipic.app.data.remote.GeneratedRecipeDto
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

enum class RecipeFailureKind {
    NETWORK_UNAVAILABLE,
    TIMEOUT,
    RATE_LIMITED,
    AI_NOT_CONFIGURED,
    INVALID_RESPONSE,
    UPSTREAM_ERROR,
}

data class ClassifiedRecipeError(
    val kind: RecipeFailureKind,
    val httpStatus: Int? = null,
    val safeMessage: String,
)

sealed class ParsedRecipeResult {
    data class Valid(val recipe: RecipeModel) : ParsedRecipeResult()
    data class Invalid(val reason: String) : ParsedRecipeResult()
}

/**
 * Validates and converts `POST /api/recipe/generate` DTO responses into native [RecipeModel]s.
 * Respects manual dish corrections (never silently overwrites confirmedDishName) and preserves
 * scan image references without fabricating missing ingredients or instructions.
 */
object RecipeResponseParser {

    fun parseGeneratedRecipe(
        dto: GeneratedRecipeDto,
        recipeId: String,
        confirmedDishName: String,
        wasManuallyCorrected: Boolean,
        scanImageUri: String?,
        userAllergies: List<String>,
        imageAttribution: RecipeImageMetadata? = null,
    ): ParsedRecipeResult {
        val cleanConfirmed = confirmedDishName.trim()
        val returnedName = dto.dishName.trim()
        if (returnedName.isEmpty() && cleanConfirmed.isEmpty()) {
            return ParsedRecipeResult.Invalid("Generated recipe is missing a dish name.")
        }

        // If user manually corrected the dish name, ALWAYS honor confirmedDishName as primary identity
        val effectiveDishName = if (wasManuallyCorrected && cleanConfirmed.isNotEmpty()) {
            cleanConfirmed
        } else {
            returnedName.ifEmpty { cleanConfirmed }
        }

        val ingredients = dto.ingredients
            .mapIndexedNotNull { idx, item ->
                val name = item.name.trim()
                if (name.isEmpty()) return@mapIndexedNotNull null
                val qty = if (item.quantity.isFinite() && item.quantity >= 0.0) item.quantity else 0.0
                val cost = item.estimatedCostPHP?.takeIf { it.isFinite() && it >= 0.0 }
                RecipeIngredient(
                    id = item.id.trim().ifEmpty { "ingredient-${idx + 1}" },
                    name = name,
                    quantity = qty,
                    unit = item.unit.trim(),
                    optional = item.optional,
                    estimatedCostPHP = cost,
                    unitPriceNote = item.unitPriceNote?.trim()?.takeIf { it.isNotEmpty() },
                )
            }

        if (ingredients.isEmpty()) {
            return ParsedRecipeResult.Invalid("Generated recipe returned no ingredients.")
        }

        val instructions = dto.instructions
            .mapIndexedNotNull { idx, step ->
                val desc = step.description.trim()
                if (desc.isEmpty()) return@mapIndexedNotNull null
                RecipeInstructionStep(
                    step = idx + 1,
                    title = step.title.trim().ifEmpty { "Step ${idx + 1}" },
                    description = desc,
                    durationMinutes = step.durationMinutes?.takeIf { it in 1..360 },
                    tip = step.tip?.trim()?.takeIf { it.isNotEmpty() },
                )
            }

        if (instructions.isEmpty()) {
            return ParsedRecipeResult.Invalid("Generated recipe returned no cooking instructions.")
        }

        val rawSubs = dto.substitutions.mapNotNull { s ->
            val orig = s.original.trim()
            val sub = s.substitute.trim()
            val exp = s.explanation.trim()
            if (orig.isEmpty() || sub.isEmpty() || exp.isEmpty()) null
            else RecipeSubstitution(
                original = orig,
                substitute = sub,
                explanation = exp,
                flavorNote = s.flavorNote?.trim()?.takeIf { it.isNotEmpty() },
                quantityGuidance = s.quantityGuidance?.trim()?.takeIf { it.isNotEmpty() },
            )
        }

        val filteredSubs = AllergySafetyValidator.filterSafeSubstitutions(rawSubs, userAllergies)
        val prep = dto.preparationTime.coerceIn(1, 600)
        val cook = dto.cookingTime.coerceIn(1, 600)
        val total = dto.totalTime.coerceAtLeast(prep + cook).coerceAtMost(1200)
        val servings = dto.servings.coerceIn(1, 20)
        val totalCost = dto.estimatedCostPHP?.takeIf { it.isFinite() && it >= 0.0 }
        val allergens = dto.allergens.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        val allergenNotice = if (allergens.isNotEmpty()) {
            "Common allergens listed: ${allergens.joinToString(", ")}. Always check product labels and cross-contact risks."
        } else {
            null
        }

        return ParsedRecipeResult.Valid(
            RecipeModel(
                id = recipeId,
                dishName = effectiveDishName,
                description = dto.description.trim().ifEmpty {
                    "Step-by-step recipe for $effectiveDishName."
                },
                category = dto.category.trim().ifEmpty { "Filipino Ulam" },
                difficulty = dto.difficulty.trim().ifEmpty { "Beginner" },
                preparationTime = prep,
                cookingTime = cook,
                totalTime = total,
                servings = servings,
                estimatedCostPHP = totalCost,
                imageKey = null,
                imageUri = scanImageUri,
                imageAttribution = imageAttribution,
                ingredients = ingredients,
                instructions = instructions,
                substitutions = filteredSubs.safeSubstitutions,
                tips = dto.tips.map { it.trim() }.filter { it.isNotEmpty() },
                allergens = allergens,
                allergenNotice = allergenNotice,
                isAIGenerated = true,
            )
        )
    }

    fun classifyThrowable(throwable: Throwable, json: Json): ClassifiedRecipeError {
        if (throwable is BackendNotConfiguredException) {
            return ClassifiedRecipeError(
                kind = RecipeFailureKind.AI_NOT_CONFIGURED,
                safeMessage = throwable.userMessage,
            )
        }
        if (throwable is HttpException) {
            val status = throwable.code()
            val bodyText = runCatching { throwable.response()?.errorBody()?.string() }.getOrNull()
            val parsedError = bodyText?.let { raw ->
                runCatching { json.decodeFromString<ApiErrorResponseDto>(raw) }.getOrNull()
            }
            val code = parsedError?.code?.trim()?.uppercase()
            val msg = sanitizeMessage(parsedError?.error)

            return when {
                status == 429 || code == "RATE_LIMITED" -> ClassifiedRecipeError(
                    kind = RecipeFailureKind.RATE_LIMITED,
                    httpStatus = status,
                    safeMessage = msg ?: "Recipe generation is temporarily busy. Wait a moment and retry.",
                )
                status == 504 || code == "TIMEOUT" -> ClassifiedRecipeError(
                    kind = RecipeFailureKind.TIMEOUT,
                    httpStatus = status,
                    safeMessage = msg ?: "Recipe generation took too long. Your confirmed dish is preserved — try again.",
                )
                code == "AI_NOT_CONFIGURED" -> ClassifiedRecipeError(
                    kind = RecipeFailureKind.AI_NOT_CONFIGURED,
                    httpStatus = status,
                    safeMessage = "AI recipe generation is not configured on the backend server right now.",
                )
                code == "INVALID_RESPONSE" -> ClassifiedRecipeError(
                    kind = RecipeFailureKind.INVALID_RESPONSE,
                    httpStatus = status,
                    safeMessage = msg ?: "The AI returned an incomplete recipe. Please try again.",
                )
                else -> ClassifiedRecipeError(
                    kind = RecipeFailureKind.UPSTREAM_ERROR,
                    httpStatus = status,
                    safeMessage = msg ?: "Could not generate the recipe right now. Please try again.",
                )
            }
        }

        return when (throwable) {
            is SocketTimeoutException -> ClassifiedRecipeError(
                kind = RecipeFailureKind.TIMEOUT,
                safeMessage = "Recipe generation timed out. Check your Wi-Fi connection and tap Try Again.",
            )
            is UnknownHostException,
            is ConnectException,
            is NoRouteToHostException,
            is IOException,
            -> ClassifiedRecipeError(
                kind = RecipeFailureKind.NETWORK_UNAVAILABLE,
                safeMessage = "Could not reach the Recipic backend server. Check your Wi-Fi connection and retry.",
            )
            else -> ClassifiedRecipeError(
                kind = RecipeFailureKind.UPSTREAM_ERROR,
                safeMessage = "Something went wrong while generating your recipe. Please try again.",
            )
        }
    }

    private fun sanitizeMessage(raw: String?): String? {
        val text = raw?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val low = text.lowercase()
        val sensitive = listOf("api_key", "apikey", ".env", "exception", "stack", "gemini_api_key", "bearer ")
        if (sensitive.any { low.contains(it) }) return null
        return text.take(240)
    }
}
