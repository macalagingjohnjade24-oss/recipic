package com.recipic.app.ui.screens.recipe

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.recipic.app.i18n.RecipicStrings
import com.recipic.app.ui.components.RecipicButton
import com.recipic.app.ui.components.RecipicButtonVariant
import com.recipic.app.ui.components.RecipicDishPhoto
import com.recipic.app.ui.components.RecipicIcon
import com.recipic.app.ui.components.RecipicIconName
import com.recipic.app.ui.components.RecipicInnerTopBar
import com.recipic.app.ui.components.RecipicScreenIntro
import com.recipic.app.ui.components.RecipicScreenShell
import com.recipic.app.ui.theme.RecipicRadius
import com.recipic.app.ui.theme.RecipicTheme

/**
 * Exact Figma Recipe Saved Confirmation screen (Section 05, nodes 2:53 Light / 2:54 Dark).
 * Displayed only after the user explicitly saves a recipe to Room (`saved_recipes`).
 */
@Composable
fun RecipeSavedScreen(
    state: ActiveRecipeUiState,
    strings: RecipicStrings,
    onViewSavedRecipes: () -> Unit,
    onBackToRecipe: () -> Unit,
) {
    val colors = RecipicTheme.colors
    val recipe = state.effectiveRecipe

    RecipicScreenShell(
        topBar = {
            RecipicInnerTopBar(
                title = strings.savedHeader,
                onBack = onBackToRecipe,
            )
        },
        bottomControls = {
            RecipicButton(
                label = strings.viewSavedRecipes,
                onClick = onViewSavedRecipes,
            )
            RecipicButton(
                label = strings.backToRecipe,
                variant = RecipicButtonVariant.Quiet,
                onClick = onBackToRecipe,
            )
        },
    ) {
        if (recipe != null) {
            RecipicDishPhoto(
                recipe = recipe,
                height = 230.dp,
                cornerRadius = RecipicRadius.feature,
            )
        }

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(58.dp)
                .clip(RoundedCornerShape(RecipicRadius.badge))
                .background(colors.tint),
        ) {
            RecipicIcon(
                name = RecipicIconName.Check,
                size = 24.dp,
                tint = colors.accent,
            )
        }

        val dishName = recipe?.dishName ?: "Your recipe"
        RecipicScreenIntro(
            eyebrow = strings.savedEyebrow,
            title = strings.savedTitle,
            subtitle = "$dishName ${strings.savedDescSuffix}",
        )
    }
}
