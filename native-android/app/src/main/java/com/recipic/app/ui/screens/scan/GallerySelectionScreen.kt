package com.recipic.app.ui.screens.scan

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.recipic.app.data.local.ScanHistoryEntity
import com.recipic.app.i18n.RecipicStrings
import com.recipic.app.ui.components.RecipicButton
import com.recipic.app.ui.components.RecipicButtonVariant
import com.recipic.app.ui.components.RecipicCalloutCard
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
 * Exact Figma Gallery Selection screen (Section 04 — AI Food Scanning, nodes 2:28 Light / 2:29 Dark).
 * Uses the native Android Photo Picker (`PickVisualMedia`) requiring zero broad storage permissions
 * and displays ONLY genuine user-picked or previously persisted scan photos (never fake stock images).
 */
@Composable
fun GallerySelectionScreen(
    strings: RecipicStrings,
    pickedUris: List<String>,
    scanHistory: List<ScanHistoryEntity>,
    isPersistingPhoto: Boolean,
    onPickerPhotoSelected: (Uri, onPersisted: (String) -> Unit) -> Unit,
    onConfirmSelection: (String) -> Unit,
    onCancel: () -> Unit,
) {
    val colors = RecipicTheme.colors
    var selectedUri by rememberSaveable { mutableStateOf<String?>(pickedUris.firstOrNull()) }

    val galleryPhotos = remember(pickedUris, scanHistory) {
        val seen = linkedSetOf<String>()
        pickedUris.forEach { if (it.isNotBlank()) seen.add(it) }
        scanHistory.forEach { entry ->
            val uri = entry.imageUri
            if (!uri.isNullOrBlank()) seen.add(uri)
        }
        seen.toList()
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            onPickerPhotoSelected(uri) { persistedUri ->
                selectedUri = persistedUri
            }
        }
    }

    fun launchSystemPhotoPicker() {
        photoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    RecipicScreenShell(
        topBar = {
            RecipicInnerTopBar(
                title = strings.galleryHeader,
                onBack = onCancel,
            )
        },
        bottomControls = {
            RecipicButton(
                label = strings.galleryConfirmSelection,
                enabled = !selectedUri.isNullOrBlank() && !isPersistingPhoto,
                loading = isPersistingPhoto,
                onClick = {
                    val uri = selectedUri ?: return@RecipicButton
                    onConfirmSelection(uri)
                },
            )
            RecipicButton(
                label = strings.cancel,
                variant = RecipicButtonVariant.Quiet,
                onClick = onCancel,
            )
        },
    ) {
        RecipicScreenIntro(
            eyebrow = strings.galleryEyebrow,
            title = strings.galleryTitle,
            subtitle = strings.gallerySub,
        )

        RecipicButton(
            label = if (galleryPhotos.isEmpty()) {
                strings.galleryBrowseButton
            } else {
                strings.galleryBrowseMoreButton
            },
            variant = RecipicButtonVariant.Quiet,
            icon = RecipicIconName.Image,
            loading = isPersistingPhoto,
            onClick = ::launchSystemPhotoPicker,
        )

        if (galleryPhotos.isEmpty()) {
            RecipicStateCard(
                icon = RecipicIconName.Image,
                eyebrow = strings.galleryEmptyEyebrow,
                title = strings.galleryEmptyTitle,
                description = strings.galleryEmptyDesc,
            )
        } else {
            // 2-column Figma photo grid with 135dp rounded tiles & orange circular checkmarks
            Column(
                verticalArrangement = Arrangement.spacedBy(RecipicSpacing.componentGap),
                modifier = Modifier.fillMaxWidth(),
            ) {
                galleryPhotos.chunked(2).forEach { pair ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(RecipicSpacing.componentGap),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        pair.forEach { uriString ->
                            val isSelected = selectedUri == uriString
                            val tileShape = RoundedCornerShape(RecipicRadius.badge)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(135.dp)
                                    .clip(tileShape)
                                    .background(colors.surface)
                                    .border(
                                        width = if (isSelected) 2.5.dp else 1.dp,
                                        color = if (isSelected) colors.orange else colors.line,
                                        shape = tileShape,
                                    )
                                    .clickable(role = Role.Button) {
                                        selectedUri = uriString
                                    },
                            ) {
                                AsyncImage(
                                    model = uriString,
                                    contentDescription = strings.galleryTitle,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                                if (isSelected) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(8.dp)
                                            .size(26.dp)
                                            .clip(CircleShape)
                                            .background(colors.orange),
                                    ) {
                                        RecipicIcon(
                                            name = RecipicIconName.Check,
                                            size = 14.dp,
                                            tint = Color.White,
                                        )
                                    }
                                }
                            }
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        RecipicCalloutCard(
            icon = RecipicIconName.Camera,
            title = strings.scanTipTitle,
            description = strings.scanTipSub,
        )
    }
}
