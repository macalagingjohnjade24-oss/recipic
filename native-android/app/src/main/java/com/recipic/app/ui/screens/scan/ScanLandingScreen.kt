package com.recipic.app.ui.screens.scan

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.recipic.app.R
import com.recipic.app.data.repository.PersistedUserState
import com.recipic.app.i18n.RecipicStrings
import com.recipic.app.ui.components.RecipicBrandTopBar
import com.recipic.app.ui.components.RecipicButton
import com.recipic.app.ui.components.RecipicButtonVariant
import com.recipic.app.ui.components.RecipicCalloutCard
import com.recipic.app.ui.components.RecipicIcon
import com.recipic.app.ui.components.RecipicIconName
import com.recipic.app.ui.components.RecipicScreenIntro
import com.recipic.app.ui.theme.RecipicRadius
import com.recipic.app.ui.theme.RecipicSpacing
import com.recipic.app.ui.theme.RecipicTheme

/**
 * Exact Figma Scan Landing screen (Section 04 — AI Food Scanning, nodes 2:24 Light / 2:25 Dark).
 * Replaces the Milestone 1 placeholder with real CameraX and Android Photo Picker actions.
 */
@Composable
fun ScanLandingScreen(
    userState: PersistedUserState,
    strings: RecipicStrings,
    onOpenProfileTab: () -> Unit,
    onOpenCamera: () -> Unit,
    onOpenGallery: () -> Unit,
) {
    val colors = RecipicTheme.colors

    Column(modifier = Modifier.fillMaxSize()) {
        RecipicBrandTopBar(
            showAvatar = true,
            avatarUri = userState.profileImageUri,
            onAvatarClick = onOpenProfileTab,
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(RecipicSpacing.sectionGap),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = RecipicSpacing.screenHorizontal,
                    vertical = RecipicSpacing.md,
                ),
        ) {
            RecipicScreenIntro(
                eyebrow = strings.scanEyebrow,
                title = strings.scanTitle,
                subtitle = strings.scanSub,
            )

            // Figma Food framing example (220dp height, rounded 16dp, adobo photo + centered white scan reticle)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(RecipicRadius.card))
                    .background(colors.surface),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.adobo),
                    contentDescription = strings.scanTitle,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0x2E000000)),
                )
                RecipicIcon(
                    name = RecipicIconName.Scan,
                    size = 86.dp,
                    tint = Color.White,
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(RecipicSpacing.componentGap),
                modifier = Modifier.fillMaxWidth(),
            ) {
                RecipicButton(
                    label = strings.scanFood,
                    onClick = onOpenCamera,
                )
                RecipicButton(
                    label = strings.scanUploadGallery,
                    variant = RecipicButtonVariant.Quiet,
                    onClick = onOpenGallery,
                )
            }

            RecipicCalloutCard(
                icon = RecipicIconName.Camera,
                title = strings.scanTipTitle,
                description = strings.scanTipSub,
            )
        }
    }
}
