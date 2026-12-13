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
import com.recipic.app.data.model.RecipeSubstitution
import com.recipic.app.data.recipe.AllergySafetyValidator
import com.recipic.app.i18n.RecipicStrings
import com.recipic.app.ui.components.RecipicButton
import com.recipic.app.ui.components.RecipicButtonVariant
import com.recipic.app.ui.components.RecipicCalloutCard
import com.recipic.app.ui.components.RecipicFilterChip
import com.recipic.app.ui.components.RecipicIconName
import com.recipic.app.ui.components.RecipicInnerTopBar
import com.recipic.app.ui.components.RecipicScreenIntro
import com.recipic.app.ui.components.RecipicScreenShell
import com.recipic.app.ui.components.RecipicStateCard
import com.recipic.app.ui.theme.RecipicRadius
import com.recipic.app.ui.theme.RecipicSpacing
import com.recipic.app.ui.theme.RecipicTheme

/**
 * Exact Figma Ingredient Substitutions screen (Section 05, nodes 2:47 Light / 2:48 Dark).
 * Enforces allergy safety via [AllergySafetyValidator.filterSafeSubstitutions] and requires
 * explicit opt-in taps before applying any swap to the active recipe view.
 */
@Composable
fun SubstitutionsScreen(
    state: ActiveRecipeUiState,
    userAllergies: List<String>,
    strings: RecipicStrings,
    onToggleSubstitution: (RecipeSubstitution) -> Unit,
    onBackToRecipe: () -> Unit,
) {
    val colors = RecipicTheme.colors
    val baseRecipe = state.originalRecipe

    if (baseRecipe == null) {
        RecipicScreenShell(
            topBar = { RecipicInnerTopBar(title = strings.substitutionsHeader, onBack = onBackToRecipe) },
            bottomControls = { RecipicButton(label = strings.backToRecipe, onClick = onBackToRecipe) },
        ) {
            RecipicStateCard(
                icon = RecipicIconName.Spark,
                eyebrow = strings.substitutionsEyebrow,
                title = strings.substitutionsEmptyTitle,
                description = strings.substitutionsEmptyDesc,
            )
        }
        return
    }

    val filtered = remember(baseRecipe.substitutions, userAllergies) {
        AllergySafetyValidator.filterSafeSubstitutions(baseRecipe.substitutions, userAllergies)
    }

    RecipicScreenShell(
        topBar = {
            RecipicInnerTopBar(
                title = strings.substitutionsHeader,
                onBack = onBackToRecipe,
            )
        },
        bottomControls = {
            RecipicButton(
                label = strings.backToRecipe,
                onClick = onBackToRecipe,
            )
        },
    ) {
        RecipicScreenIntro(
            eyebrow = strings.substitutionsEyebrow,
            title = strings.substitutionsTitle,
            subtitle = "${strings.substitutionsSubPrefix} ${baseRecipe.dishName}.",
        )

        if (filtered.blockedCount > 0) {
            RecipicCalloutCard(
                icon = RecipicIconName.Alert,
                title = strings.recipeAllergyWarningTitle,
                description = "${strings.substitutionsAllergyBlockedNote} (${filtered.blockedAllergens.joinToString(", ")})",
            )
        }

        if (filtered.safeSubstitutions.isEmpty()) {
            RecipicStateCard(
                icon = RecipicIconName.Spark,
                eyebrow = strings.substitutionsEyebrow,
                title = strings.substitutionsEmptyTitle,
                description = strings.substitutionsEmptyDesc,
            )
        } else {
            Column(
                verticalArrangement = Arrangement.spacedBy(RecipicSpacing.md),
                modifier = Modifier.fillMaxWidth(),
            ) {
                filtered.safeSubstitutions.forEach { sub ->
                    val subKey = "${sub.original.lowercase()}|${sub.substitute.lowercase()}"
                    val isApplied = state.appliedSubstitutions.containsKey(subKey)
                    val cardShape = RoundedCornerShape(RecipicRadius.card)

                    Column(
                        verticalArrangement = Arrangement.spacedBy(RecipicSpacing.sm),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(cardShape)
                            .background(if (isApplied) colors.tint else colors.surface)
                            .border(
                                width = 1.dp,
                                color = if (isApplied) colors.orange else colors.line,
                                shape = cardShape,
                            )
                            .padding(RecipicSpacing.base),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(RecipicSpacing.sm),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "${sub.original} → ${sub.substitute}",
                                style = RecipicTheme.typography.cardTitle,
                                color = colors.ink,
                                modifier = Modifier.weight(1f),
                            )
                            RecipicFilterChip(
                                label = if (isApplied) strings.substitutionsApplied else strings.substitutionsApply,
                                selected = isApplied,
                                onClick = { onToggleSubstitution(sub) },
                            )
                        }

                        if (sub.explanation.isNotBlank()) {
                            Text(
                                text = sub.explanation,
                                style = RecipicTheme.typography.body,
                                color = colors.sub,
                            )
                        }

                        val notes = listOfNotNull(
                            sub.quantityGuidance?.takeIf { it.isNotBlank() },
                            sub.flavorNote?.takeIf { it.isNotBlank() },
                        )
                        if (notes.isNotEmpty()) {
                            Text(
                                text = notes.joinToString(" · "),
                                style = RecipicTheme.typography.hint,
                                color = colors.muted,
                            )
                        }
                    }
                }
            }
        }

        RecipicCalloutCard(
            icon = RecipicIconName.Alert,
            title = strings.substitutionsCalloutTitle,
            description = strings.substitutionsCalloutDesc,
        )
    }
}
