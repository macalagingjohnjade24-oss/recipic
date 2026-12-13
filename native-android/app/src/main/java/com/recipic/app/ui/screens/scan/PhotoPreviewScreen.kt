package com.recipic.app.ui.screens.scan

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.recipic.app.ui.components.RecipicScreenIntro
import com.recipic.app.ui.components.RecipicScreenShell
import com.recipic.app.ui.components.RecipicStateCard
import com.recipic.app.ui.theme.RecipicRadius
import com.recipic.app.ui.theme.RecipicSpacing
import com.recipic.app.ui.theme.RecipicTheme

/**
 * Exact Figma Photo Preview screen (Section 04 — AI Food Scanning, nodes 2:30 Light / 2:31 Dark).
 * Preserves aspect ratio without stretching or cropping food details, guards against double-taps,
 * and offers Retake, Choose Another Photo, and Analyze Food.
 */
@Composable
fun PhotoPreviewScreen(
    imageUri: String?,
    isBusy: Boolean,
    strings: RecipicStrings,
    onRetake: () -> Unit,
    onChooseAnotherUri: (Uri) -> Unit,
    onAnalyze: () -> Unit,
    onBack: () -> Unit,
) {
    val colors = RecipicTheme.colors
    var imageLoading by remember(imageUri) { mutableStateOf(true) }
    var imageFailed by remember(imageUri) { mutableStateOf(false) }

    val pickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            onChooseAnotherUri(uri)
        }
    }

    RecipicScreenShell(
        topBar = {
            RecipicInnerTopBar(
                title = strings.previewHeader,
                onBack = onBack,
            )
        },
        bottomControls = {
            RecipicButton(
                label = strings.analyzeFood,
                enabled = !imageUri.isNullOrBlank() && !imageFailed && !isBusy,
                loading = isBusy,
                onClick = onAnalyze,
            )
        },
    ) {
        RecipicScreenIntro(
            eyebrow = strings.previewEyebrow,
            title = strings.previewTitle,
            subtitle = strings.previewSub,
        )

        if (imageUri.isNullOrBlank()) {
            RecipicStateCard(
                icon = RecipicIconName.Image,
                eyebrow = strings.statusInvalidEyebrow,
                title = strings.statusInvalidTitle,
                description = strings.statusInvalidDesc,
            )
        } else {
            val frameShape = RoundedCornerShape(RecipicRadius.card)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp)
                    .clip(frameShape)
                    .background(colors.surface)
                    .border(1.dp, colors.line, frameShape),
            ) {
                AsyncImage(
                    model = imageUri,
                    contentDescription = strings.previewHeader,
                    contentScale = ContentScale.Fit,
                    onLoading = {
                        imageLoading = true
                        imageFailed = false
                    },
                    onSuccess = {
                        imageLoading = false
                        imageFailed = false
                    },
                    onError = {
                        imageLoading = false
                        imageFailed = true
                    },
                    modifier = Modifier.fillMaxSize(),
                )
                if (imageLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(26.dp),
                        strokeWidth = 2.5.dp,
                        color = colors.orange,
                    )
                }
                if (imageFailed) {
                    RecipicIcon(
                        name = RecipicIconName.Alert,
                        size = 32.dp,
                        tint = colors.accent,
                    )
                }
            }
        }

        // Figma two-column quiet buttons: Retake | Choose Another Photo
        Row(
            horizontalArrangement = Arrangement.spacedBy(RecipicSpacing.componentGap),
            modifier = Modifier.fillMaxWidth(),
        ) {
            RecipicButton(
                label = strings.retakePhoto,
                variant = RecipicButtonVariant.Quiet,
                enabled = !isBusy,
                onClick = onRetake,
                modifier = Modifier.weight(1f),
            )
            RecipicButton(
                label = strings.chooseAnotherPhoto,
                variant = RecipicButtonVariant.Quiet,
                enabled = !isBusy,
                onClick = {
                    pickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                modifier = Modifier.weight(1.35f),
            )
        }
    }
}
