package com.recipic.app.ui.screens.recipe

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.recipic.app.data.local.SeedRecipes
import com.recipic.app.data.model.CookingExperience
import com.recipic.app.data.model.LanguageCode
import com.recipic.app.i18n.RecipicStrings
import com.recipic.app.ui.components.RecipicButton
import com.recipic.app.ui.components.RecipicButtonVariant
import com.recipic.app.ui.components.RecipicFilterChip
import com.recipic.app.ui.components.RecipicIcon
import com.recipic.app.ui.components.RecipicIconName
import com.recipic.app.ui.components.RecipicIconButton
import com.recipic.app.ui.components.RecipicInnerTopBar
import com.recipic.app.ui.components.RecipicScreenIntro
import com.recipic.app.ui.components.RecipicScreenShell
import com.recipic.app.ui.components.RecipicStateCard
import com.recipic.app.ui.theme.RecipicRadius
import com.recipic.app.ui.theme.RecipicSpacing
import com.recipic.app.ui.theme.RecipicTheme

/**
 * Recipe Generation screen bridging Milestone 2's ConfirmedScanHandoff into Milestone 3's
 * Gemini `POST /api/recipe/generate` workflow.
 *
 * Uses Room-persisted user preferences as defaults, preserves confirmed dish names & scan photos,
 * prevents duplicate requests, and handles loading/error/retry states cleanly.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RecipeGenerateScreen(
    draft: RecipeGenerationDraft,
    strings: RecipicStrings,
    onUpdateServings: (Int) -> Unit,
    onUpdateExperience: (CookingExperience) -> Unit,
    onToggleDietary: (String) -> Unit,
    onToggleAllergy: (String) -> Unit,
    onUpdateLanguage: (LanguageCode) -> Unit,
    onGenerate: () -> Unit,
    onCancelGeneration: () -> Unit,
    onBack: () -> Unit,
) {
    val colors = RecipicTheme.colors
    val handoff = draft.handoff

    BackHandler(enabled = draft.phase == GenerationPhase.GENERATING) {
        onCancelGeneration()
    }

    if (handoff == null) {
        RecipicScreenShell(
            topBar = { RecipicInnerTopBar(title = strings.generateHeader, onBack = onBack) },
            bottomControls = {
                RecipicButton(label = strings.back, onClick = onBack)
            },
        ) {
            RecipicStateCard(
                icon = RecipicIconName.Alert,
                eyebrow = strings.generateEyebrow,
                title = strings.resultEmptyTitle,
                description = strings.resultEmptyDesc,
            )
        }
        return
    }

    val photoShape = RoundedCornerShape(RecipicRadius.card)

    // Generating State (never shows a fake or incomplete recipe while running)
    if (draft.phase == GenerationPhase.GENERATING) {
        RecipicScreenShell(
            topBar = {
                RecipicInnerTopBar(
                    title = strings.generateHeader,
                    onBack = onCancelGeneration,
                )
            },
            bottomControls = {
                RecipicButton(
                    label = strings.cancel,
                    variant = RecipicButtonVariant.Quiet,
                    onClick = onCancelGeneration,
                )
            },
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(photoShape)
                    .background(colors.surface)
                    .border(1.dp, colors.line, photoShape),
            ) {
                if (!handoff.imageUri.isNullOrBlank()) {
                    AsyncImage(
                        model = handoff.imageUri,
                        contentDescription = handoff.confirmedDishName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    RecipicIcon(name = RecipicIconName.Spark, size = 36.dp, tint = colors.accent)
                }
            }

            RecipicStateCard(
                icon = RecipicIconName.Spark,
                eyebrow = strings.generatingEyebrow,
                title = "${strings.generatingTitle} (${handoff.confirmedDishName})",
                description = strings.generatingSub,
            )

            LinearProgressIndicator(
                color = colors.orange,
                trackColor = colors.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(RecipicRadius.chip)),
            )
        }
        return
    }

    // Error State (preserves confirmed scan & preferences for instant Retry)
    if (draft.phase == GenerationPhase.ERROR) {
        RecipicScreenShell(
            topBar = { RecipicInnerTopBar(title = strings.generateHeader, onBack = onBack) },
            bottomControls = {
                RecipicButton(
                    label = strings.statusTryAgain,
                    onClick = onGenerate,
                )
                RecipicButton(
                    label = strings.back,
                    variant = RecipicButtonVariant.Quiet,
                    onClick = onBack,
                )
            },
        ) {
            RecipicStateCard(
                icon = RecipicIconName.Alert,
                eyebrow = strings.generateErrorEyebrow,
                title = strings.generateErrorTitle,
                description = draft.error?.safeMessage ?: strings.statusErrorDesc,
            )
        }
        return
    }

    // Ready State — review confirmed dish + Room defaults and tap Generate Recipe
    RecipicScreenShell(
        topBar = { RecipicInnerTopBar(title = strings.generateHeader, onBack = onBack) },
        bottomControls = {
            RecipicButton(
                label = strings.generateRecipeCta,
                icon = RecipicIconName.Spark,
                onClick = onGenerate,
            )
        },
    ) {
        if (!handoff.imageUri.isNullOrBlank()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(photoShape)
                    .background(colors.surface)
                    .border(1.dp, colors.line, photoShape),
            ) {
                AsyncImage(
                    model = handoff.imageUri,
                    contentDescription = handoff.confirmedDishName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        RecipicScreenIntro(
            eyebrow = strings.generateEyebrow,
            title = handoff.confirmedDishName,
            subtitle = strings.generateSub,
        )

        // Servings Stepper Card
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(RecipicRadius.card))
                .background(colors.tint)
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            RecipicIconButton(
                icon = RecipicIconName.Minus,
                contentDescription = "Decrease servings",
                containerColor = colors.card,
                enabled = draft.servings > 1,
                onClick = { onUpdateServings(draft.servings - 1) },
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${draft.servings}",
                    style = RecipicTheme.typography.display,
                    color = colors.ink,
                )
                Text(
                    text = strings.servingsSuffix,
                    style = RecipicTheme.typography.meta,
                    color = colors.sub,
                )
            }
            RecipicIconButton(
                icon = RecipicIconName.Plus,
                contentDescription = "Increase servings",
                containerColor = colors.card,
                enabled = draft.servings < 20,
                onClick = { onUpdateServings(draft.servings + 1) },
            )
        }

        // Cooking Experience
        Column(verticalArrangement = Arrangement.spacedBy(RecipicSpacing.sm)) {
            Text(
                text = strings.profileExperience.uppercase(),
                style = RecipicTheme.typography.eyebrow,
                color = colors.accent,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(RecipicSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(RecipicSpacing.sm),
            ) {
                CookingExperience.entries.forEach { exp ->
                    RecipicFilterChip(
                        label = exp.label,
                        selected = draft.cookingExperience == exp,
                        onClick = { onUpdateExperience(exp) },
                    )
                }
            }
        }

        // Dietary Preferences
        Column(verticalArrangement = Arrangement.spacedBy(RecipicSpacing.sm)) {
            Text(
                text = strings.profileDietary.uppercase(),
                style = RecipicTheme.typography.eyebrow,
                color = colors.accent,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(RecipicSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(RecipicSpacing.sm),
            ) {
                SeedRecipes.dietaryOptions.forEach { option ->
                    val selected = draft.dietaryPreferences.any { it.equals(option, ignoreCase = true) }
                    RecipicFilterChip(
                        label = option,
                        selected = selected,
                        onClick = { onToggleDietary(option) },
                    )
                }
            }
        }

        // Allergies
        Column(verticalArrangement = Arrangement.spacedBy(RecipicSpacing.sm)) {
            Text(
                text = strings.profileAllergies.uppercase(),
                style = RecipicTheme.typography.eyebrow,
                color = colors.accent,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(RecipicSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(RecipicSpacing.sm),
            ) {
                SeedRecipes.allergyOptions.forEach { allergy ->
                    val selected = draft.allergies.any { it.equals(allergy, ignoreCase = true) }
                    RecipicFilterChip(
                        label = allergy,
                        selected = selected,
                        onClick = { onToggleAllergy(allergy) },
                    )
                }
            }
        }

        // Recipe Language
        Column(verticalArrangement = Arrangement.spacedBy(RecipicSpacing.sm)) {
            Text(
                text = strings.profileLanguage.uppercase(),
                style = RecipicTheme.typography.eyebrow,
                color = colors.accent,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(RecipicSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(RecipicSpacing.sm),
            ) {
                LanguageCode.entries.forEach { lang ->
                    RecipicFilterChip(
                        label = lang.displayLabel,
                        selected = draft.language == lang,
                        onClick = { onUpdateLanguage(lang) },
                    )
                }
            }
        }
    }
}
