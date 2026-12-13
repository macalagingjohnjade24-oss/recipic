package com.recipic.app.ui.screens.profile

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.recipic.app.R
import com.recipic.app.data.model.AppearanceMode
import com.recipic.app.data.repository.PersistedUserState
import com.recipic.app.i18n.RecipicStrings
import com.recipic.app.ui.components.RecipicDialog
import com.recipic.app.ui.components.RecipicIcon
import com.recipic.app.ui.components.RecipicIconName
import com.recipic.app.ui.components.RecipicTabTopBar
import com.recipic.app.ui.theme.InterFontFamily
import com.recipic.app.ui.theme.RecipicRadius
import com.recipic.app.ui.theme.RecipicTheme
import kotlinx.coroutines.delay

/**
 * Exact Figma Profile & Preferences screen (Section 10, nodes 2:108 Light / 2:109 Dark).
 *
 * Matches the authoritative 393x852 Figma frame measurements:
 * - Top app bar: 57dp height, 20dp horizontal padding, bold 17sp "Profile" on left, 32dp Recipic symbol on right.
 * - Warm-tint greeting card: colors.tint (#FFF0E8 / #392219), 20dp radius, 14dp padding, 13dp gap,
 *   57dp circular avatar, 23sp/32sp Bold greeting, 13sp/18sp Regular subtitle.
 * - 5 preference sections with 15dp section gap, 20sp Bold headings, and 5dp-spaced borderless
 *   colors.surface (#F5F5F5 / #1A1A1A) 15dp-rounded rows with bare 19dp accent icons and 16dp chevrons.
 * - Zero development/LAN backend diagnostic cards in the user-facing layout.
 */
@Composable
fun ProfileScreen(
    userState: PersistedUserState,
    strings: RecipicStrings,
    onOpenEditProfile: () -> Unit,
    onOpenDietary: () -> Unit,
    onOpenAllergies: () -> Unit,
    onOpenLanguage: () -> Unit,
    onOpenServings: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenAppearance: () -> Unit,
    onOpenSoundHaptics: () -> Unit,
    onOpenHelpSupport: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenHowItWorks: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenAiDisclaimer: () -> Unit,
    onClearScanHistory: () -> Unit,
    onResetPreferences: () -> Unit,
) {
    val colors = RecipicTheme.colors
    var clearHistoryOpen by remember { mutableStateOf(false) }
    var resetPrefsOpen by remember { mutableStateOf(false) }
    var feedbackMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(feedbackMessage) {
        if (feedbackMessage != null) {
            delay(3500L)
            feedbackMessage = null
        }
    }

    val appearanceLabel = when (userState.appearanceMode) {
        AppearanceMode.LIGHT -> strings.profileLightMode
        AppearanceMode.DARK -> strings.profileDarkMode
        AppearanceMode.SYSTEM -> strings.profileSystemDefault
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg),
    ) {
        RecipicTabTopBar(
            title = strings.profileHeader,
            showLogoRight = true,
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(15.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 24.dp),
        ) {
            // Warm Tint Profile Greeting Card (nodes 2:957 Light / 2:1744 Dark)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(13.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(RecipicRadius.card))
                    .background(colors.tint)
                    .clickable(role = Role.Button, onClick = onOpenEditProfile)
                    .padding(14.dp),
            ) {
                ProfileAvatarImage(
                    avatarUri = userState.profileImageUri,
                    contentDescription = userState.nickname,
                    sizeDp = 57,
                )
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = "${strings.profileHello}, ${userState.nickname}!",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 23.sp,
                        lineHeight = 32.sp,
                        color = colors.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = strings.profileJourney,
                        style = RecipicTheme.typography.hint,
                        color = colors.sub,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            if (!feedbackMessage.isNullOrBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(RecipicRadius.control))
                        .background(colors.surface)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                ) {
                    RecipicIcon(
                        name = RecipicIconName.Check,
                        size = 16.dp,
                        tint = colors.accent,
                    )
                    Text(
                        text = feedbackMessage.orEmpty(),
                        style = RecipicTheme.typography.meta,
                        color = colors.accent,
                    )
                }
            }

            // Section 1: My Profile (2:962 / 2:963)
            ProfileSectionHeading(title = strings.profileMyProfile)
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                ProfileOptionRow(
                    icon = RecipicIconName.User,
                    title = strings.profileEditProfile,
                    subtitle = strings.profileEditProfileSub,
                    onClick = onOpenEditProfile,
                )
                ProfileOptionRow(
                    icon = RecipicIconName.User,
                    title = strings.profilePersonalInfo,
                    onClick = onOpenEditProfile,
                )
                ProfileOptionRow(
                    icon = RecipicIconName.Book,
                    title = strings.profileExperience,
                    subtitle = userState.cookingExperience.label,
                    onClick = onOpenEditProfile,
                )
            }

            // Section 2: Cooking Preferences (2:987 / 2:988)
            ProfileSectionHeading(title = strings.profileCookingPreferences)
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                ProfileOptionRow(
                    icon = RecipicIconName.Settings,
                    title = strings.profileDietary,
                    onClick = onOpenDietary,
                )
                ProfileOptionRow(
                    icon = RecipicIconName.Alert,
                    title = strings.profileAllergies,
                    onClick = onOpenAllergies,
                )
                ProfileOptionRow(
                    icon = RecipicIconName.Chat,
                    title = strings.profileLanguage,
                    subtitle = userState.language.displayLabel,
                    onClick = onOpenLanguage,
                )
                ProfileOptionRow(
                    icon = RecipicIconName.Plus,
                    title = strings.profileDefaultServings,
                    subtitle = "${userState.defaultServings} ${strings.servingsSuffix}",
                    onClick = onOpenServings,
                )
            }

            // Section 3: App Settings (2:1019 / 2:1020)
            ProfileSectionHeading(title = strings.profileAppSettings)
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                ProfileOptionRow(
                    icon = RecipicIconName.Settings,
                    title = strings.profileNotifications,
                    onClick = onOpenNotifications,
                )
                ProfileOptionRow(
                    icon = RecipicIconName.Moon,
                    title = strings.profileAppearance,
                    subtitle = appearanceLabel,
                    onClick = onOpenAppearance,
                )
                ProfileOptionRow(
                    icon = RecipicIconName.Settings,
                    title = strings.profileSoundHaptics,
                    onClick = onOpenSoundHaptics,
                )
            }

            // Section 4: Support and Information (2:1043 / 2:1044)
            ProfileSectionHeading(title = strings.profileSupportInfo)
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                ProfileOptionRow(
                    icon = RecipicIconName.Chat,
                    title = strings.profileHelpSupport,
                    onClick = onOpenHelpSupport,
                )
                ProfileOptionRow(
                    icon = RecipicIconName.Spark,
                    title = strings.profileAbout,
                    onClick = onOpenAbout,
                )
                ProfileOptionRow(
                    icon = RecipicIconName.Scan,
                    title = strings.profileHowItWorks,
                    onClick = onOpenHowItWorks,
                )
                ProfileOptionRow(
                    icon = RecipicIconName.Book,
                    title = strings.profilePrivacy,
                    onClick = onOpenPrivacy,
                )
                ProfileOptionRow(
                    icon = RecipicIconName.Alert,
                    title = strings.profileAiDisclaimer,
                    onClick = onOpenAiDisclaimer,
                )
            }

            // Section 5: Data and Storage (2:1080 / 2:1081)
            ProfileSectionHeading(title = strings.profileDataStorage)
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                ProfileOptionRow(
                    icon = RecipicIconName.Rotate,
                    title = strings.clearScanHistory,
                    onClick = { clearHistoryOpen = true },
                )
                ProfileOptionRow(
                    icon = RecipicIconName.Settings,
                    title = strings.profileResetPrefs,
                    onClick = { resetPrefsOpen = true },
                )
            }
        }
    }

    if (clearHistoryOpen) {
        RecipicDialog(
            title = strings.clearScanConfirmTitle,
            body = strings.clearScanConfirmBody,
            confirmLabel = strings.clearScanHistory,
            dismissLabel = strings.cancel,
            destructive = true,
            onConfirm = {
                clearHistoryOpen = false
                onClearScanHistory()
                feedbackMessage = strings.profileClearHistoryDone
            },
            onDismiss = { clearHistoryOpen = false },
        )
    }

    if (resetPrefsOpen) {
        RecipicDialog(
            title = strings.profileResetConfirmTitle,
            body = strings.profileResetConfirmBody,
            confirmLabel = strings.profileResetAction,
            dismissLabel = strings.cancel,
            destructive = true,
            onConfirm = {
                resetPrefsOpen = false
                onResetPreferences()
                feedbackMessage = strings.profileResetDone
            },
            onDismiss = { resetPrefsOpen = false },
        )
    }
}

@Composable
internal fun ProfileAvatarImage(
    avatarUri: String?,
    contentDescription: String,
    sizeDp: Int = 57,
) {
    val avatarModifier = Modifier
        .size(sizeDp.dp)
        .clip(CircleShape)
    if (!avatarUri.isNullOrBlank()) {
        AsyncImage(
            model = avatarUri,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            error = painterResource(id = R.drawable.avatar),
            placeholder = painterResource(id = R.drawable.avatar),
            modifier = avatarModifier,
        )
    } else {
        Image(
            painter = painterResource(id = R.drawable.avatar),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = avatarModifier,
        )
    }
}

@Composable
private fun ProfileSectionHeading(title: String) {
    Text(
        text = title,
        style = RecipicTheme.typography.sectionTitle,
        color = RecipicTheme.colors.ink,
        modifier = Modifier.fillMaxWidth(),
    )
}

/**
 * Exact Figma Profile list item (nodes 2:964..2:1094 Light / 2:1751..2:1881 Dark):
 * - Background: colors.surface (#F5F5F5 Light / #1A1A1A Dark), borderless, rounded 15dp
 * - Height: min 48dp, padding 13dp horizontal / 10dp vertical, 12dp gap
 * - Bare 19dp leading icon tinted colors.accent, 14sp SemiBold title, optional 12sp Regular subtitle, 16dp muted chevron
 */
@Composable
internal fun ProfileOptionRow(
    icon: RecipicIconName,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
) {
    val colors = RecipicTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(RecipicRadius.row))
            .background(colors.surface)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 10.dp),
    ) {
        RecipicIcon(
            name = icon,
            size = 19.dp,
            tint = colors.accent,
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier.weight(1f),
        ) {
            Text(
                text = title,
                style = RecipicTheme.typography.rowTitle,
                color = colors.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = RecipicTheme.typography.metaRegular,
                    color = colors.sub,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        RecipicIcon(
            name = RecipicIconName.Chevron,
            size = 16.dp,
            tint = colors.muted,
        )
    }
}
