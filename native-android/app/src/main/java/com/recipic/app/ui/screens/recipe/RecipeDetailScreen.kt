package com.recipic.app.ui.screens.recipe

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.recipic.app.data.model.RecipeModel
import com.recipic.app.data.recipe.AllergySafetyValidator
import com.recipic.app.data.recipe.RecipeMath
import com.recipic.app.i18n.RecipicLocalization
import com.recipic.app.i18n.RecipicStrings
import com.recipic.app.ui.components.RecipicButton
import com.recipic.app.ui.components.RecipicButtonVariant
import com.recipic.app.ui.components.RecipicCalloutCard
import com.recipic.app.ui.components.RecipicDishPhoto
import com.recipic.app.ui.components.RecipicIcon
import com.recipic.app.ui.components.RecipicIconButton
import com.recipic.app.ui.components.RecipicIconName
import com.recipic.app.ui.components.RecipicInnerTopBar
import com.recipic.app.ui.components.RecipicListRow
import com.recipic.app.ui.components.RecipicScreenIntro
import com.recipic.app.ui.components.RecipicScreenShell
import com.recipic.app.ui.components.RecipicStateCard
import com.recipic.app.ui.theme.RecipicRadius
import com.recipic.app.ui.theme.RecipicSpacing
import com.recipic.app.ui.theme.RecipicTheme

/**
 * Exact Figma Recipe Details screen (Section 05, nodes 2:45 Light / 2:46 Dark).
 * Supports scaled servings from the immutable original recipe, allergy warnings, interactive
 * ingredient checklist, substitutions, cost breakdown, intentional Save Recipe, and Cooking Mode.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RecipeDetailScreen(
    state: ActiveRecipeUiState,
    userAllergies: List<String>,
    strings: RecipicStrings,
    onOpenAdjustServings: () -> Unit,
    onOpenCostBreakdown: () -> Unit,
    onOpenSubstitutions: () -> Unit,
    onToggleIngredient: (String) -> Unit,
    onToggleSave: () -> Unit,
    onStartCooking: () -> Unit,
    onAskAiAboutRecipe: () -> Unit,
    onWatchCookingVideos: () -> Unit,
    onReportAiRecipe: (RecipeModel) -> Unit,
    onBack: () -> Unit,
) {
    val colors = RecipicTheme.colors
    val recipe = state.effectiveRecipe
    val baseRecipe = state.originalRecipe

    if (recipe == null || baseRecipe == null) {
        RecipicScreenShell(
            topBar = { RecipicInnerTopBar(title = strings.recipeHeader, onBack = onBack) },
            bottomControls = { RecipicButton(label = strings.back, onClick = onBack) },
        ) {
            RecipicStateCard(
                icon = RecipicIconName.Book,
                eyebrow = strings.recipeHeader,
                title = "Recipe not found",
                description = "Return to Home or My Recipes to choose another dish.",
            )
        }
        return
    }

    val scaledIngredients = remember(recipe.ingredients, baseRecipe.servings, state.selectedServings) {
        RecipeMath.scaleIngredients(
            ingredients = recipe.ingredients,
            originalServings = baseRecipe.servings,
            targetServings = state.selectedServings,
        )
    }
    val costSummary = remember(recipe, baseRecipe.servings, state.selectedServings) {
        RecipeMath.buildCostBreakdown(recipe.copy(servings = baseRecipe.servings), state.selectedServings)
    }
    val allergyWarnings = remember(recipe, userAllergies) {
        AllergySafetyValidator.findRecipeAllergyWarnings(recipe, userAllergies)
    }

    RecipicScreenShell(
        topBar = {
            RecipicInnerTopBar(
                title = strings.recipeHeader,
                onBack = onBack,
                showLogoRight = true,
                trailing = {
                    RecipicIconButton(
                        icon = RecipicIconName.Heart,
                        contentDescription = if (state.isSaved) strings.savedRecipeLabel else strings.saveRecipe,
                        containerColor = if (state.isSaved) colors.tint else colors.surface,
                        iconTint = if (state.isSaved) colors.orange else colors.ink,
                        onClick = onToggleSave,
                    )
                },
            )
        },
        bottomControls = {
            RecipicButton(
                label = strings.startCooking,
                onClick = onStartCooking,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(RecipicSpacing.componentGap),
                modifier = Modifier.fillMaxWidth(),
            ) {
                RecipicButton(
                    label = strings.substitutionsLabel,
                    variant = RecipicButtonVariant.Quiet,
                    onClick = onOpenSubstitutions,
                    modifier = Modifier.weight(1f),
                )
                RecipicButton(
                    label = if (state.isSaved) strings.savedRecipeLabel else strings.saveRecipe,
                    variant = if (state.isSaved) RecipicButtonVariant.Secondary else RecipicButtonVariant.Quiet,
                    loading = state.isSaving,
                    onClick = onToggleSave,
                    modifier = Modifier.weight(1f),
                )
            }
        },
    ) {
        RecipicDishPhoto(
            recipe = recipe,
            height = 220.dp,
            cornerRadius = RecipicRadius.card,
        )

        if (recipe.imageAttribution != null) {
            Text(
                text = recipe.imageAttribution.attribution,
                style = RecipicTheme.typography.metaRegular,
                color = colors.muted,
            )
        }

        RecipicScreenIntro(
            eyebrow = "${recipe.category}  /  ${recipe.difficulty}",
            title = recipe.dishName,
            subtitle = recipe.description,
        )

        // Figma 3 timing pills: Prep X min · Cook Y min · Total Z min
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(RecipicSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(RecipicSpacing.sm),
        ) {
            TimePill("${strings.prepLabel} ${recipe.preparationTime} ${strings.minSuffix}")
            TimePill("${strings.cookLabel} ${recipe.cookingTime} ${strings.minSuffix}")
            TimePill("${strings.totalLabel} ${recipe.totalTime} ${strings.minSuffix}")
        }

        // Figma 2 tappable summary cards: Servings | Est. Cost
        Row(
            horizontalArrangement = Arrangement.spacedBy(RecipicSpacing.componentGap),
            modifier = Modifier.fillMaxWidth(),
        ) {
            SummaryLinkCard(
                value = "${state.selectedServings} ${strings.servingsSuffix}",
                actionLabel = strings.adjustServingsLink,
                onClick = onOpenAdjustServings,
                modifier = Modifier.weight(1f),
            )
            val costDisplay = if (costSummary.totalEstimatedPHP != null) {
                "${RecipicLocalization.formatPhp(costSummary.totalEstimatedPHP)} ${strings.estSuffix}"
            } else {
                strings.costUnavailable
            }
            SummaryLinkCard(
                value = costDisplay,
                actionLabel = strings.costBreakdownLink,
                onClick = onOpenCostBreakdown,
                modifier = Modifier.weight(1f),
            )
        }

        if (allergyWarnings.isNotEmpty()) {
            RecipicCalloutCard(
                icon = RecipicIconName.Alert,
                title = strings.recipeAllergyWarningTitle,
                description = "${strings.recipeAllergyWarningPrefix} ${allergyWarnings.joinToString(", ")}. ${strings.allergyCalloutDesc}",
            )
        } else if (!recipe.allergenNotice.isNullOrBlank()) {
            RecipicCalloutCard(
                icon = RecipicIconName.Alert,
                title = strings.allergyCalloutTitle,
                description = recipe.allergenNotice,
            )
        }

        // Milestone 4 integrations: Context-aware AI Chat & real YouTube Cooking Videos
        Column(
            verticalArrangement = Arrangement.spacedBy(RecipicSpacing.sm),
            modifier = Modifier.fillMaxWidth(),
        ) {
            RecipicListRow(
                title = strings.chatAskAboutRecipe,
                subtitle = recipe.dishName,
                leadingIcon = RecipicIconName.Chat,
                onClick = onAskAiAboutRecipe,
            )
            RecipicListRow(
                title = strings.chatWatchCookingVideos,
                subtitle = strings.videosSubtitle,
                leadingIcon = RecipicIconName.Play,
                onClick = onWatchCookingVideos,
            )
        }

        // Ingredients Checklist
        Text(
            text = "${strings.ingredientsTitle} (${scaledIngredients.size})",
            style = RecipicTheme.typography.sectionTitle,
            color = colors.ink,
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(RecipicSpacing.sm),
            modifier = Modifier.fillMaxWidth(),
        ) {
            scaledIngredients.forEachIndexed { idx, scaled ->
                val key = scaled.original.id.ifBlank { "ing-$idx-${scaled.original.name}" }
                val checked = state.checkedIngredientIds.contains(key)
                val rowShape = RoundedCornerShape(RecipicRadius.row)

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(RecipicSpacing.md),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(rowShape)
                        .background(if (checked) colors.tint else colors.surface)
                        .border(1.dp, if (checked) colors.orange else colors.line, rowShape)
                        .clickable(role = Role.Checkbox) { onToggleIngredient(key) }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(26.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (checked) colors.orange else colors.card)
                            .border(
                                1.dp,
                                if (checked) colors.orange else colors.line,
                                RoundedCornerShape(8.dp),
                            ),
                    ) {
                        RecipicIcon(
                            name = if (checked) RecipicIconName.Check else RecipicIconName.Plus,
                            size = 13.dp,
                            tint = if (checked) colors.paper else colors.ink,
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        val qtyPrefix = scaled.displayQuantity.takeIf { it.isNotBlank() }?.let { "$it " } ?: ""
                        Text(
                            text = "$qtyPrefix${scaled.original.name}",
                            style = RecipicTheme.typography.rowTitle.copy(
                                textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None,
                            ),
                            color = if (checked) colors.muted else colors.ink,
                        )
                        if (scaled.scalingNote != null || scaled.original.optional) {
                            val note = listOfNotNull(
                                if (scaled.original.optional) "Optional" else null,
                                scaled.scalingNote,
                            ).joinToString(" · ")
                            Text(
                                text = note,
                                style = RecipicTheme.typography.metaRegular,
                                color = colors.muted,
                            )
                        }
                    }
                }
            }
        }

        // Numbered Cooking Instructions
        Text(
            text = "${strings.instructionsTitle} (${recipe.instructions.size})",
            style = RecipicTheme.typography.sectionTitle,
            color = colors.ink,
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(RecipicSpacing.componentGap),
            modifier = Modifier.fillMaxWidth(),
        ) {
            recipe.instructions.forEach { step ->
                val stepShape = RoundedCornerShape(RecipicRadius.card)
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(stepShape)
                        .background(colors.card)
                        .border(1.dp, colors.line, stepShape)
                        .padding(RecipicSpacing.cardPadding),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "${step.step}. ${step.title}",
                            style = RecipicTheme.typography.cardTitle,
                            color = colors.ink,
                            modifier = Modifier.weight(1f),
                        )
                        if (step.durationMinutes != null) {
                            TimePill("${step.durationMinutes} ${strings.minSuffix}")
                        }
                    }
                    Text(
                        text = step.description,
                        style = RecipicTheme.typography.body,
                        color = colors.sub,
                    )
                    if (!step.tip.isNullOrBlank()) {
                        Text(
                            text = "Tip: ${step.tip}",
                            style = RecipicTheme.typography.hint,
                            color = colors.accent,
                        )
                    }
                }
            }
        }

        if (recipe.tips.isNotEmpty()) {
            RecipicCalloutCard(
                icon = RecipicIconName.Spark,
                title = strings.tipsTitle,
                description = recipe.tips.joinToString("\n• ", prefix = "• "),
            )
        }

        if (recipe.isAIGenerated) {
            RecipicListRow(
                title = strings.reportRecipeActionTitle,
                subtitle = strings.reportRecipeActionSub,
                leadingIcon = RecipicIconName.Alert,
                onClick = { onReportAiRecipe(recipe) },
            )
        }
    }
}

@Composable
private fun TimePill(label: String) {
    val colors = RecipicTheme.colors
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(RecipicRadius.chip))
            .background(colors.surface)
            .border(1.dp, colors.line, RoundedCornerShape(RecipicRadius.chip))
            .padding(horizontal = 12.dp, vertical = 7.dp),
    ) {
        Text(
            text = label,
            style = RecipicTheme.typography.meta,
            color = colors.sub,
            maxLines = 1,
        )
    }
}

@Composable
private fun SummaryLinkCard(
    value: String,
    actionLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = RecipicTheme.colors
    val shape = RoundedCornerShape(RecipicRadius.card)
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier
            .clip(shape)
            .background(colors.surface)
            .border(1.dp, colors.line, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(RecipicSpacing.cardPadding),
    ) {
        Text(
            text = value,
            style = RecipicTheme.typography.cardTitle,
            color = colors.ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = actionLabel,
            style = RecipicTheme.typography.link,
            color = colors.accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
