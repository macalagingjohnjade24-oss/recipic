package com.recipic.app.ui.screens.recipe

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.recipic.app.data.recipe.RecipeMath
import com.recipic.app.i18n.RecipicLocalization
import com.recipic.app.i18n.RecipicStrings
import com.recipic.app.ui.components.RecipicButton
import com.recipic.app.ui.components.RecipicButtonVariant
import com.recipic.app.ui.components.RecipicCalloutCard
import com.recipic.app.ui.components.RecipicIconName
import com.recipic.app.ui.components.RecipicInnerTopBar
import com.recipic.app.ui.components.RecipicScreenIntro
import com.recipic.app.ui.components.RecipicScreenShell
import com.recipic.app.ui.components.RecipicStateCard
import com.recipic.app.ui.theme.RecipicRadius
import com.recipic.app.ui.theme.RecipicSpacing
import com.recipic.app.ui.theme.RecipicTheme

/**
 * Exact Figma Recipe Cost Breakdown screen (Section 05, nodes 2:51 Light / 2:52 Dark).
 * Shows transparent Philippine Peso (PHP) estimates scaled strictly from the original recipe.
 * Unpriced ingredients display "Unavailable" and are never fabricated.
 */
@Composable
fun CostBreakdownScreen(
    state: ActiveRecipeUiState,
    strings: RecipicStrings,
    onOpenAdjustServings: () -> Unit,
    onBackToRecipe: () -> Unit,
) {
    val colors = RecipicTheme.colors
    val effective = state.effectiveRecipe
    val base = state.originalRecipe

    if (effective == null || base == null) {
        RecipicScreenShell(
            topBar = { RecipicInnerTopBar(title = strings.costHeader, onBack = onBackToRecipe) },
            bottomControls = { RecipicButton(label = strings.backToRecipe, onClick = onBackToRecipe) },
        ) {
            RecipicStateCard(
                icon = RecipicIconName.Book,
                eyebrow = strings.costHeader,
                title = strings.costUnavailable,
                description = strings.costEstimateNoteDesc,
            )
        }
        return
    }

    val summary = remember(effective, base.servings, state.selectedServings) {
        RecipeMath.buildCostBreakdown(
            recipe = effective.copy(servings = base.servings),
            targetServings = state.selectedServings,
        )
    }

    RecipicScreenShell(
        topBar = {
            RecipicInnerTopBar(
                title = strings.costHeader,
                onBack = onBackToRecipe,
            )
        },
        bottomControls = {
            RecipicButton(
                label = strings.adjustServingsLink,
                onClick = onOpenAdjustServings,
            )
            RecipicButton(
                label = strings.backToRecipe,
                variant = RecipicButtonVariant.Quiet,
                onClick = onBackToRecipe,
            )
        },
    ) {
        RecipicScreenIntro(
            eyebrow = "${effective.dishName.uppercase()}  /  ${state.selectedServings} ${strings.servingsSuffix.uppercase()}",
            title = strings.costTitle,
            subtitle = strings.costSub,
        )

        // Ingredient cost rows matching Figma 2:51 / 2:52
        Column(
            verticalArrangement = Arrangement.spacedBy(RecipicSpacing.componentGap),
            modifier = Modifier.fillMaxWidth(),
        ) {
            summary.items.forEach { item ->
                val rowShape = RoundedCornerShape(RecipicRadius.row)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(RecipicSpacing.md),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(rowShape)
                        .background(colors.surface)
                        .border(1.dp, colors.line, rowShape)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = item.ingredientName,
                            style = RecipicTheme.typography.cardTitle,
                            color = colors.ink,
                        )
                        val detail = listOfNotNull(
                            item.quantityText.takeIf { it.isNotBlank() },
                            item.unitPriceNote?.takeIf { it.isNotBlank() },
                        ).joinToString(" · ")
                        if (detail.isNotBlank()) {
                            Text(
                                text = detail,
                                style = RecipicTheme.typography.hint,
                                color = colors.sub,
                            )
                        }
                    }

                    Text(
                        text = item.estimatedCostPHP?.let { RecipicLocalization.formatPhp(it) }
                            ?: strings.costUnavailable,
                        style = RecipicTheme.typography.cardTitle,
                        color = if (item.estimatedCostPHP != null) colors.accent else colors.muted,
                    )
                }
            }
        }

        // Warm-tint Total & Per-Serving Summary Card
        val summaryShape = RoundedCornerShape(RecipicRadius.card)
        Column(
            verticalArrangement = Arrangement.spacedBy(RecipicSpacing.sm),
            modifier = Modifier
                .fillMaxWidth()
                .clip(summaryShape)
                .background(colors.tint)
                .padding(RecipicSpacing.base),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "${strings.costTotalLabel} (${summary.servings} ${strings.servingsSuffix})",
                    style = RecipicTheme.typography.calloutTitle,
                    color = colors.ink,
                )
                Text(
                    text = summary.totalEstimatedPHP?.let {
                        "${RecipicLocalization.formatPhp(it)} ${strings.estSuffix}"
                    } ?: strings.costUnavailable,
                    style = RecipicTheme.typography.sectionTitle,
                    color = colors.accent,
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = strings.costPerServingLabel,
                    style = RecipicTheme.typography.hint,
                    color = colors.sub,
                )
                Text(
                    text = summary.perServingEstimatedPHP?.let {
                        "${RecipicLocalization.formatPhp(it)} / serving"
                    } ?: strings.costUnavailable,
                    style = RecipicTheme.typography.hintSemiBold,
                    color = colors.ink,
                )
            }
        }

        RecipicCalloutCard(
            icon = RecipicIconName.Alert,
            title = strings.costEstimateNoteTitle,
            description = strings.costEstimateNoteDesc,
        )
    }
}
