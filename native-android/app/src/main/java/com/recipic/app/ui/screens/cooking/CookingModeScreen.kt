package com.recipic.app.ui.screens.cooking

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.recipic.app.R
import com.recipic.app.data.recipe.CookingTimerEngine
import com.recipic.app.data.recipe.CookingTimerSnapshot
import com.recipic.app.data.recipe.RecipeMath
import com.recipic.app.data.recipe.TimerPhase
import com.recipic.app.i18n.RecipicStrings
import com.recipic.app.ui.components.RecipicButton
import com.recipic.app.ui.components.RecipicCalloutCard
import com.recipic.app.ui.components.RecipicChoiceCheckItem
import com.recipic.app.ui.components.RecipicDishPhoto
import com.recipic.app.ui.components.RecipicIconButton
import com.recipic.app.ui.components.RecipicIconName
import com.recipic.app.ui.components.RecipicInnerTopBar
import com.recipic.app.ui.components.RecipicListRow
import com.recipic.app.ui.components.RecipicScreenShell
import com.recipic.app.ui.components.RecipicStateCard
import com.recipic.app.ui.screens.recipe.ActiveRecipeUiState
import com.recipic.app.ui.theme.RecipicMetrics
import com.recipic.app.ui.theme.RecipicRadius
import com.recipic.app.ui.theme.RecipicSpacing
import com.recipic.app.ui.theme.RecipicTheme
import java.util.Locale

/**
 * Exact Figma Cooking Mode screen (Section 06, nodes 2:56/2:57 and 2:3464-2:3468).
 * Enforces a strictly constrained horizontal bottom action row so the compact Previous icon button
 * and the weighted Next Step / Finish Cooking button never overflow the viewport width.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CookingModeScreen(
    state: ActiveRecipeUiState,
    timerState: CookingTimerSnapshot,
    strings: RecipicStrings,
    onPreviousStep: () -> Unit,
    onNextStep: () -> Unit,
    onToggleStepCompleted: (Int) -> Unit,
    onOpenTimer: () -> Unit,
    onBack: () -> Unit,
) {
    val colors = RecipicTheme.colors
    val effective = state.effectiveRecipe
    val base = state.originalRecipe
    val steps = effective?.instructions.orEmpty()

    if (effective == null || base == null || steps.isEmpty()) {
        RecipicScreenShell(
            topBar = { RecipicInnerTopBar(title = strings.cookingHeader, onBack = onBack) },
            bottomControls = { RecipicButton(label = strings.backToRecipe, onClick = onBack) },
        ) {
            RecipicStateCard(
                icon = RecipicIconName.Book,
                eyebrow = strings.cookingHeader,
                title = "No cooking steps loaded",
                description = "Open a recipe first to start guided step-by-step cooking.",
            )
        }
        return
    }

    val safeIndex = state.currentStepIndex.coerceIn(0, steps.lastIndex)
    val currentStep = steps[safeIndex]
    val isFirstStep = safeIndex == 0
    val isLastStep = safeIndex == steps.lastIndex
    val isStepDone = state.completedSteps.contains(safeIndex)

    val scaledIngredients = remember(effective.ingredients, base.servings, state.selectedServings) {
        RecipeMath.scaleIngredients(
            ingredients = effective.ingredients,
            originalServings = base.servings,
            targetServings = state.selectedServings,
        )
    }
    val stepIngredients = remember(currentStep.description, currentStep.title, scaledIngredients) {
        RecipeMath.matchStepIngredients(
            stepDescription = "${currentStep.title} ${currentStep.description}",
            scaledIngredients = scaledIngredients,
        )
    }

    val isTimerForCurrentStep = timerState.recipeId == effective.id &&
        timerState.stepIndex == safeIndex &&
        timerState.phase != TimerPhase.IDLE
    val timerBadge = if (isTimerForCurrentStep) {
        CookingTimerEngine.formatMmSs(timerState.remainingSec)
    } else if (currentStep.durationMinutes != null) {
        "${currentStep.durationMinutes} ${strings.minSuffix}"
    } else {
        null
    }

    RecipicScreenShell(
        topBar = {
            RecipicInnerTopBar(
                title = strings.cookingHeader,
                onBack = onBack,
                trailing = {
                    RecipicIconButton(
                        icon = RecipicIconName.Clock,
                        contentDescription = strings.openCookingTimer,
                        containerColor = if (timerState.phase == TimerPhase.RUNNING) colors.tint else colors.surface,
                        iconTint = if (timerState.phase == TimerPhase.RUNNING) colors.orange else colors.ink,
                        onClick = onOpenTimer,
                    )
                },
            )
        },
        bottomControls = {
            if (isFirstStep) {
                RecipicButton(
                    label = if (isLastStep) strings.finishCooking else strings.nextStep,
                    onClick = onNextStep,
                )
            } else {
                // Strictly constrained horizontal flex row (compact Back icon + weight(1f) Next Step)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(RecipicSpacing.componentGap),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    RecipicIconButton(
                        icon = RecipicIconName.Back,
                        contentDescription = strings.back,
                        size = RecipicMetrics.buttonMinHeight,
                        iconSize = 20.dp,
                        containerColor = colors.surface,
                        iconTint = colors.ink,
                        bordered = true,
                        onClick = onPreviousStep,
                    )
                    RecipicButton(
                        label = if (isLastStep) strings.finishCooking else strings.nextStep,
                        fullWidth = false,
                        onClick = onNextStep,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        },
    ) {
        // Eyebrow + Segmented step progress bar matching Figma 2:56
        Column(
            verticalArrangement = Arrangement.spacedBy(RecipicSpacing.sm),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = "${effective.dishName.uppercase()}  /  ${
                    String.format(Locale.US, strings.cookingStepOf, safeIndex + 1, steps.size)
                }",
                style = RecipicTheme.typography.eyebrow,
                color = colors.accent,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                steps.indices.forEach { idx ->
                    val isFilled = idx <= safeIndex || state.completedSteps.contains(idx)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp)
                            .clip(RoundedCornerShape(RecipicRadius.chip))
                            .background(if (isFilled) colors.orange else colors.line),
                    )
                }
            }
        }

        // Prep visual on cooking steps, final dish visual on last step (Figma 2:56 uses prep photo)
        if (isLastStep && steps.size > 1) {
            RecipicDishPhoto(
                recipe = effective,
                height = 206.dp,
                cornerRadius = RecipicRadius.feature,
            )
        } else {
            Image(
                painter = painterResource(id = R.drawable.prep),
                contentDescription = currentStep.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(206.dp)
                    .clip(RoundedCornerShape(RecipicRadius.feature)),
            )
        }

        // Large step title & legible cooking instruction
        Column(
            verticalArrangement = Arrangement.spacedBy(RecipicSpacing.sm),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = currentStep.title,
                style = RecipicTheme.typography.display,
                color = colors.ink,
            )
            Text(
                text = currentStep.description,
                style = RecipicTheme.typography.subtitle,
                color = colors.sub,
            )
        }

        // Contextual scaled ingredients referenced in this step
        if (stepIngredients.isNotEmpty()) {
            Column(
                verticalArrangement = Arrangement.spacedBy(RecipicSpacing.sm),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = strings.cookingStepIngredients.uppercase(),
                    style = RecipicTheme.typography.eyebrow,
                    color = colors.accent,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(RecipicSpacing.sm),
                    verticalArrangement = Arrangement.spacedBy(RecipicSpacing.sm),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    stepIngredients.forEach { scaled ->
                        val chipText = if (scaled.displayQuantity.isNotBlank()) {
                            "${scaled.displayQuantity} ${scaled.original.name}"
                        } else {
                            scaled.original.name
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(RecipicRadius.chip))
                                .background(colors.surface)
                                .border(1.dp, colors.line, RoundedCornerShape(RecipicRadius.chip))
                                .padding(horizontal = 12.dp, vertical = 7.dp),
                        ) {
                            Text(
                                text = chipText,
                                style = RecipicTheme.typography.meta,
                                color = colors.ink,
                            )
                        }
                    }
                }
            }
        }

        // Step timing & guidance callout matching Figma 2:56
        val durationTitle = currentStep.durationMinutes?.let {
            String.format(Locale.US, strings.cookingAboutMinutes, it)
        } ?: strings.tipsTitle
        val tipBody = currentStep.tip?.takeIf { it.isNotBlank() } ?: strings.cookingStepTipFallback

        RecipicCalloutCard(
            icon = RecipicIconName.Clock,
            title = durationTitle,
            description = tipBody,
        )

        // Open Cooking Timer row with live remaining badge when active
        RecipicListRow(
            title = strings.openCookingTimer,
            subtitle = if (isTimerForCurrentStep) {
                when (timerState.phase) {
                    TimerPhase.RUNNING -> strings.timerRunning
                    TimerPhase.PAUSED -> strings.timerPaused
                    TimerPhase.COMPLETED -> strings.timerComplete
                    TimerPhase.IDLE -> strings.timerReady
                }
            } else {
                null
            },
            leadingIcon = RecipicIconName.Clock,
            trailingText = timerBadge,
            onClick = onOpenTimer,
        )

        // Explicit step completion toggle
        RecipicChoiceCheckItem(
            label = if (isStepDone) strings.stepMarkedDone else strings.markStepDone,
            selected = isStepDone,
            onToggle = { onToggleStepCompleted(safeIndex) },
        )
    }
}
