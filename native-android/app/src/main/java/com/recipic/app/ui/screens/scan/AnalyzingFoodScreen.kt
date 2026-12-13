package com.recipic.app.ui.screens.scan

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.recipic.app.i18n.RecipicStrings
import com.recipic.app.ui.components.RecipicButton
import com.recipic.app.ui.components.RecipicButtonVariant
import com.recipic.app.ui.components.RecipicIcon
import com.recipic.app.ui.components.RecipicIconName
import com.recipic.app.ui.components.RecipicInnerTopBar
import com.recipic.app.ui.components.RecipicScreenShell
import com.recipic.app.ui.components.RecipicStateCard
import com.recipic.app.ui.theme.RecipicRadius
import com.recipic.app.ui.theme.RecipicTheme

/**
 * Exact Figma Analyzing Food screen (Section 04 — AI Food Scanning, nodes 2:32 Light / 2:33 Dark).
 * Shows real pipeline stage text (never fake percentages), indeterminate orange progress strip,
 * preserved photo preview, and cancellation safety.
 */
@Composable
fun AnalyzingFoodScreen(
    imageUri: String?,
    phase: ScanPhase,
    strings: RecipicStrings,
    onCancel: () -> Unit,
) {
    val colors = RecipicTheme.colors

    BackHandler(onBack = onCancel)

    val stageDescription = when (phase) {
        ScanPhase.CHECKING_BACKEND -> strings.analyzingCheckingBackend
        ScanPhase.PREPARING_IMAGE -> strings.analyzingPreparingPhoto
        else -> strings.analyzingWithGemini
    }

    RecipicScreenShell(
        topBar = {
            RecipicInnerTopBar(
                title = strings.analyzingHeader,
                onBack = onCancel,
            )
        },
        bottomControls = {
            RecipicButton(
                label = strings.cancel,
                variant = RecipicButtonVariant.Quiet,
                onClick = onCancel,
            )
        },
    ) {
        val frameShape = RoundedCornerShape(RecipicRadius.card)
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .height(236.dp)
                .clip(frameShape)
                .background(colors.surface)
                .border(1.dp, colors.line, frameShape),
        ) {
            if (!imageUri.isNullOrBlank()) {
                AsyncImage(
                    model = imageUri,
                    contentDescription = strings.analyzingHeader,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                RecipicIcon(
                    name = RecipicIconName.Scan,
                    size = 42.dp,
                    tint = colors.muted,
                )
            }
        }

        RecipicStateCard(
            icon = RecipicIconName.Scan,
            eyebrow = strings.scanEyebrow,
            title = strings.analyzingTitle,
            description = stageDescription,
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
}
