package com.recipic.app.ui.screens.cooking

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
import com.recipic.app.ui.screens.recipe.ActiveRecipeUiState
import com.recipic.app.ui.theme.RecipicRadius
import com.recipic.app.ui.theme.RecipicTheme
import java.util.Locale

/**
 * Exact Figma Cooking Completed screen (Section 06, nodes 2:60 Light / 2:61 Dark).
 */
@Composable
fun CookingCompleteScreen(
    state: ActiveRecipeUiState,
    strings: RecipicStrings,
    onBackToRecipe: () -> Unit,
    onReturnHome: () -> Unit,
) {
    val colors = RecipicTheme.colors
    val recipe = state.effectiveRecipe
    val totalSteps = (recipe?.instructions?.size ?: 1).coerceAtLeast(1)
    val completedCount = state.completedSteps.size.coerceAtLeast(totalSteps)

    RecipicScreenShell(
        topBar = {
            RecipicInnerTopBar(
                title = strings.completeHeader,
                onBack = onBackToRecipe,
            )
        },
        bottomControls = {
            RecipicButton(
                label = strings.backToRecipe,
                onClick = onBackToRecipe,
            )
            RecipicButton(
                label = strings.statusReturnHome,
                variant = RecipicButtonVariant.Quiet,
                onClick = onReturnHome,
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

        val dishName = recipe?.dishName ?: "Your dish"
        RecipicScreenIntro(
            eyebrow = String.format(Locale.US, strings.completeStepsBadge, completedCount, totalSteps),
            title = strings.completeCookingTitle,
            subtitle = "$dishName ${strings.completeCookingDescSuffix}",
        )
    }
}
