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
import androidx.compose.ui.unit.sp
import com.recipic.app.data.recipe.RecipeMath
import com.recipic.app.i18n.RecipicLocalization
import com.recipic.app.i18n.RecipicStrings
import com.recipic.app.ui.components.RecipicButton
import com.recipic.app.ui.components.RecipicButtonVariant
import com.recipic.app.ui.components.RecipicIconButton
import com.recipic.app.ui.components.RecipicIconName
import com.recipic.app.ui.components.RecipicInnerTopBar
import com.recipic.app.ui.components.RecipicScreenIntro
import com.recipic.app.ui.components.RecipicScreenShell
import com.recipic.app.ui.theme.RecipicRadius
import com.recipic.app.ui.theme.RecipicSpacing
import com.recipic.app.ui.theme.RecipicTheme

/**
 * Exact Figma Adjust Servings screen (Section 05, nodes 2:49/2:50, 2:3460, 2:3462).
 * Scales all quantities cleanly from the original unmodified recipe servings.
 */
@Composable
fun AdjustServingsScreen(
    state: ActiveRecipeUiState,
    strings: RecipicStrings,
    onChangeServings: (Int) -> Unit,
    onStartCooking: () -> Unit,
    onBack: () -> Unit,
) {
    val colors = RecipicTheme.colors
    val recipe = state.effectiveRecipe
    val base = state.originalRecipe

    if (recipe == null || base == null) {
        RecipicScreenShell(
            topBar = { RecipicInnerTopBar(title = strings.servingsHeader, onBack = onBack) },
            bottomControls = { RecipicButton(label = strings.back, onClick = onBack) },
        ) {}
        return
    }

    val scaled = remember(recipe.ingredients, base.servings, state.selectedServings) {
        RecipeMath.scaleIngredients(recipe.ingredients, base.servings, state.selectedServings)
    }
    val cost = remember(recipe, base.servings, state.selectedServings) {
        RecipeMath.buildCostBreakdown(recipe.copy(servings = base.servings), state.selectedServings)
    }

    RecipicScreenShell(
        topBar = {
            RecipicInnerTopBar(
                title = strings.servingsHeader,
                onBack = onBack,
            )
        },
        bottomControls = {
            RecipicButton(
                label = strings.startCooking,
                onClick = onStartCooking,
            )
            RecipicButton(
                label = strings.backToRecipe,
                variant = RecipicButtonVariant.Quiet,
                onClick = onBack,
            )
        },
    ) {
        RecipicScreenIntro(
            eyebrow = recipe.dishName,
            title = strings.servingsTitle,
            subtitle = strings.servingsSub,
        )

        // Warm-tint Figma serving stepper card (- | 4 servings | +)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(RecipicRadius.card))
                .background(colors.tint)
                .padding(horizontal = 20.dp, vertical = 18.dp),
        ) {
            RecipicIconButton(
                icon = RecipicIconName.Minus,
                contentDescription = "Decrease servings",
                containerColor = colors.card,
                size = 46.dp,
                enabled = state.selectedServings > 1,
                onClick = { onChangeServings(state.selectedServings - 1) },
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${state.selectedServings}",
                    style = RecipicTheme.typography.display.copy(fontSize = 36.sp, lineHeight = 40.sp),
                    color = colors.ink,
                )
                Text(
                    text = strings.servingsSuffix,
                    style = RecipicTheme.typography.meta,
                    color = colors.sub,
                )
                if (cost.totalEstimatedPHP != null) {
                    Text(
                        text = "${RecipicLocalization.formatPhp(cost.totalEstimatedPHP)} ${strings.estSuffix}",
                        style = RecipicTheme.typography.meta,
                        color = colors.accent,
                    )
                }
            }
            RecipicIconButton(
                icon = RecipicIconName.Plus,
                contentDescription = "Increase servings",
                containerColor = colors.card,
                size = 46.dp,
                enabled = state.selectedServings < 20,
                onClick = { onChangeServings(state.selectedServings + 1) },
            )
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(RecipicSpacing.sm),
            modifier = Modifier.fillMaxWidth(),
        ) {
            scaled.forEach { item ->
                val rowShape = RoundedCornerShape(RecipicRadius.row)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(rowShape)
                        .background(colors.surface)
                        .border(1.dp, colors.line, rowShape)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = item.original.name,
                            style = RecipicTheme.typography.rowTitle,
                            color = colors.ink,
                        )
                        if (item.scalingNote != null) {
                            Text(
                                text = item.scalingNote,
                                style = RecipicTheme.typography.metaRegular,
                                color = colors.muted,
                            )
                        }
                    }
                    Text(
                        text = item.displayQuantity,
                        style = RecipicTheme.typography.rowTitle,
                        color = colors.accent,
                    )
                }
            }
        }
    }
}
