package com.recipic.app.ui.screens.scan

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.recipic.app.data.model.ConfirmedScanHandoff
import com.recipic.app.i18n.RecipicStrings
import com.recipic.app.ui.components.RecipicButton
import com.recipic.app.ui.components.RecipicButtonVariant
import com.recipic.app.ui.components.RecipicCalloutCard
import com.recipic.app.ui.components.RecipicFilterChip
import com.recipic.app.ui.components.RecipicIcon
import com.recipic.app.ui.components.RecipicIconName
import com.recipic.app.ui.components.RecipicIconButton
import com.recipic.app.ui.components.RecipicInnerTopBar
import com.recipic.app.ui.components.RecipicListRow
import com.recipic.app.ui.components.RecipicScreenIntro
import com.recipic.app.ui.components.RecipicScreenShell
import com.recipic.app.ui.components.RecipicStateCard
import com.recipic.app.ui.theme.RecipicRadius
import com.recipic.app.ui.theme.RecipicSpacing
import com.recipic.app.ui.theme.RecipicTheme

/**
 * Exact Figma Food Identification Result screen (Section 04 — AI Food Scanning, nodes 2:34 Light / 2:35 Dark).
 * Displays actual Gemini recognition output without fabricating confidence percentages, ingredients,
 * or fake recipes. Confirms the dish into Room using stable scanId and prepares ConfirmedScanHandoff for Milestone 3.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FoodResultScreen(
    result: ActiveScanResult?,
    confirmedHandoff: ConfirmedScanHandoff?,
    isSaving: Boolean,
    strings: RecipicStrings,
    onConfirmCurrentDish: () -> Unit,
    onSelectAlternativeDish: (String) -> Unit,
    onOpenManualCorrection: () -> Unit,
    onGenerateRecipe: () -> Unit,
    onOpenTroubleshooting: () -> Unit,
    onScanAnother: () -> Unit,
    onBackToHome: () -> Unit,
    onBack: () -> Unit,
) {
    val colors = RecipicTheme.colors

    if (result == null || result.dishName.isBlank()) {
        RecipicScreenShell(
            topBar = {
                RecipicInnerTopBar(
                    title = strings.resultHeader,
                    onBack = onBack,
                )
            },
            bottomControls = {
                RecipicButton(
                    label = strings.scanFood,
                    onClick = onScanAnother,
                )
            },
        ) {
            RecipicStateCard(
                icon = RecipicIconName.Scan,
                eyebrow = strings.scanEyebrow,
                title = strings.resultEmptyTitle,
                description = strings.resultEmptyDesc,
            )
        }
        return
    }

    RecipicScreenShell(
        topBar = {
            RecipicInnerTopBar(
                title = strings.resultHeader,
                onBack = onBack,
                trailing = {
                    RecipicIconButton(
                        icon = RecipicIconName.More,
                        contentDescription = strings.troubleshootEyebrow,
                        onClick = onOpenTroubleshooting,
                    )
                },
            )
        },
    ) {
        // User's exact captured or selected photograph (never replaced by unrelated seed stock photo)
        val photoShape = RoundedCornerShape(RecipicRadius.card)
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .height(236.dp)
                .clip(photoShape)
                .background(colors.surface)
                .border(1.dp, colors.line, photoShape),
        ) {
            if (!result.imageUri.isNullOrBlank()) {
                AsyncImage(
                    model = result.imageUri,
                    contentDescription = result.dishName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                RecipicIcon(
                    name = RecipicIconName.Image,
                    size = 36.dp,
                    tint = colors.muted,
                )
            }
        }

        val eyebrowParts = buildList {
            if (result.confidenceLabel.isNotBlank()) add(result.confidenceLabel.uppercase())
            if (result.category.isNotBlank()) add(result.category.uppercase())
        }
        val eyebrow = eyebrowParts.joinToString("  ·  ").ifEmpty { strings.scanEyebrow }

        RecipicScreenIntro(
            eyebrow = eyebrow,
            title = result.dishName,
            subtitle = result.description.ifBlank { null },
        )

        if (result.alternativeNames.isNotEmpty()) {
            Text(
                text = "${strings.resultAlsoKnownAs}: ${result.alternativeNames.joinToString(", ")}",
                style = RecipicTheme.typography.meta,
                color = colors.sub,
            )
        }

        if (result.uncertaintyNote.isNotBlank()) {
            RecipicCalloutCard(
                icon = RecipicIconName.Alert,
                title = strings.resultConfirmMatchTitle,
                description = result.uncertaintyNote,
            )
        }

        if (result.visibleIngredients.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(RecipicSpacing.sm)) {
                Text(
                    text = strings.resultVisibleIngredients.uppercase(),
                    style = RecipicTheme.typography.eyebrow,
                    color = colors.accent,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(RecipicSpacing.sm),
                    verticalArrangement = Arrangement.spacedBy(RecipicSpacing.sm),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    result.visibleIngredients.forEach { ingredient ->
                        RecipicFilterChip(
                            label = ingredient,
                            selected = false,
                            onClick = {},
                        )
                    }
                }
            }
        }

        if (result.isConfirmed && confirmedHandoff != null) {
            // Confirmed dish handoff into Milestone 3 real Gemini recipe generation
            RecipicStateCard(
                icon = RecipicIconName.Check,
                eyebrow = strings.resultConfirmedEyebrow,
                title = "${strings.resultConfirmedTitle}: ${confirmedHandoff.confirmedDishName}",
                description = strings.resultConfirmedDesc,
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(RecipicSpacing.componentGap),
                modifier = Modifier.fillMaxWidth(),
            ) {
                RecipicButton(
                    label = strings.generateRecipeCta,
                    icon = RecipicIconName.Spark,
                    enabled = !isSaving,
                    onClick = onGenerateRecipe,
                )
                RecipicButton(
                    label = strings.resultChooseAnother,
                    variant = RecipicButtonVariant.Quiet,
                    enabled = !isSaving,
                    onClick = onOpenManualCorrection,
                )
                RecipicButton(
                    label = strings.resultScanAnother,
                    variant = RecipicButtonVariant.Quiet,
                    onClick = onScanAnother,
                )
                RecipicButton(
                    label = strings.resultBackHome,
                    variant = RecipicButtonVariant.Quiet,
                    onClick = onBackToHome,
                )
            }
        } else {
            Text(
                text = strings.resultConfirmQuestion,
                style = RecipicTheme.typography.sectionTitle,
                color = colors.ink,
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(RecipicSpacing.componentGap),
                modifier = Modifier.fillMaxWidth(),
            ) {
                RecipicButton(
                    label = strings.resultYesCorrect,
                    loading = isSaving,
                    onClick = onConfirmCurrentDish,
                )
                RecipicButton(
                    label = strings.resultChooseAnother,
                    variant = RecipicButtonVariant.Quiet,
                    enabled = !isSaving,
                    onClick = onOpenManualCorrection,
                )
            }

            RecipicListRow(
                title = strings.resultNotSureTitle,
                subtitle = strings.resultNotSureSub,
                leadingIcon = RecipicIconName.Spark,
                onClick = onOpenManualCorrection,
            )
        }

        if (result.alternatives.isNotEmpty()) {
            Column(
                verticalArrangement = Arrangement.spacedBy(RecipicSpacing.componentGap),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = strings.resultOtherPossibilities,
                    style = RecipicTheme.typography.sectionTitle,
                    color = colors.ink,
                )
                result.alternatives.forEach { alt ->
                    RecipicListRow(
                        title = alt.dishName,
                        subtitle = alt.reason.ifBlank { null },
                        leadingIcon = RecipicIconName.Book,
                        onClick = { onSelectAlternativeDish(alt.dishName) },
                    )
                }
            }
        }
    }
}
