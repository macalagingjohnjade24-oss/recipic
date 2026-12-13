package com.recipic.app.ui.screens.profile

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.recipic.app.data.local.SeedRecipes
import com.recipic.app.data.model.AppearanceMode
import com.recipic.app.data.model.CookingExperience
import com.recipic.app.data.model.LanguageCode
import com.recipic.app.data.model.NotificationSettings
import com.recipic.app.data.model.SoundHapticsSettings
import com.recipic.app.data.repository.PersistedUserState
import com.recipic.app.i18n.RecipicStrings
import com.recipic.app.ui.components.RecipicButton
import com.recipic.app.ui.components.RecipicCalloutCard
import com.recipic.app.ui.components.RecipicChoiceCheckItem
import com.recipic.app.ui.components.RecipicIcon
import com.recipic.app.ui.components.RecipicIconName
import com.recipic.app.ui.components.RecipicInnerTopBar
import com.recipic.app.ui.components.RecipicRadioOptionItem
import com.recipic.app.ui.components.RecipicScreenIntro
import com.recipic.app.ui.components.RecipicScreenShell
import com.recipic.app.ui.components.RecipicTextField
import com.recipic.app.ui.theme.RecipicRadius
import com.recipic.app.ui.theme.RecipicSpacing
import com.recipic.app.ui.theme.RecipicTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Exact Figma Edit Profile screen (Section 10, nodes 2:110 Light / 2:111 Dark).
 */
@Composable
fun EditProfileScreen(
    userState: PersistedUserState,
    strings: RecipicStrings,
    onSave: suspend (nickname: String, avatarUri: String?, experience: CookingExperience) -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val colors = RecipicTheme.colors

    var nickname by rememberSaveable(userState.nickname) { mutableStateOf(userState.nickname) }
    var avatarUri by rememberSaveable(userState.profileImageUri) { mutableStateOf(userState.profileImageUri) }
    var experienceName by rememberSaveable(userState.cookingExperience) { mutableStateOf(userState.cookingExperience.name) }
    var saving by remember { mutableStateOf(false) }

    val selectedExperience = CookingExperience.entries.firstOrNull { it.name == experienceName }
        ?: CookingExperience.BEGINNER

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { pickedUri: Uri? ->
        if (pickedUri != null) {
            scope.launch {
                val persisted = copyProfileAvatarToAppStorage(context, pickedUri)
                if (persisted != null) avatarUri = persisted
            }
        }
    }

    RecipicScreenShell(
        keyboardAware = true,
        topBar = {
            RecipicInnerTopBar(
                title = strings.profileEditProfile,
                onBack = onBack,
            )
        },
        bottomControls = {
            RecipicButton(
                label = strings.profileSaveChanges,
                loading = saving,
                onClick = {
                    if (saving) return@RecipicButton
                    scope.launch {
                        saving = true
                        try {
                            onSave(
                                nickname.trim().ifEmpty { "Alex" },
                                avatarUri,
                                selectedExperience,
                            )
                            onBack()
                        } finally {
                            saving = false
                        }
                    }
                },
            )
        },
    ) {
        RecipicScreenIntro(
            eyebrow = strings.profileMyProfile,
            title = "Make it personal",
            subtitle = "Update your photo, nickname, and experience level.",
        )

        // Warm tint Profile Photo picker card (node 2:110)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(RecipicRadius.card))
                .background(colors.tint)
                .clickable(role = Role.Button) {
                    photoPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
                .padding(14.dp),
        ) {
            ProfileAvatarImage(
                avatarUri = avatarUri,
                contentDescription = strings.profilePicture,
                sizeDp = 57,
            )
            Column(
                verticalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = "Profile photo",
                    style = RecipicTheme.typography.calloutTitle,
                    color = colors.ink,
                )
                Text(
                    text = "Optional · Android photo picker",
                    style = RecipicTheme.typography.metaRegular,
                    color = colors.sub,
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(RecipicSpacing.componentGap)) {
            Text(
                text = strings.nicknameLabel,
                style = RecipicTheme.typography.sectionTitle,
                color = colors.ink,
            )
            RecipicTextField(
                value = nickname,
                onValueChange = { nickname = it },
                placeholder = strings.nicknamePlaceholder,
                maxLength = 32,
                onClear = { nickname = "" },
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(RecipicSpacing.componentGap)) {
            Text(
                text = strings.experienceLabel,
                style = RecipicTheme.typography.sectionTitle,
                color = colors.ink,
            )
            Column(verticalArrangement = Arrangement.spacedBy(RecipicSpacing.sm)) {
                val items = listOf(
                    Triple(CookingExperience.BEGINNER, strings.expBeginner, strings.expBeginnerSub),
                    Triple(CookingExperience.INTERMEDIATE, strings.expIntermediate, strings.expIntermediateSub),
                    Triple(CookingExperience.EXPERIENCED, strings.expExperienced, strings.expExperiencedSub),
                )
                items.forEach { (exp, title, sub) ->
                    RecipicRadioOptionItem(
                        title = title,
                        subtitle = sub,
                        selected = selectedExperience == exp,
                        onSelect = { experienceName = exp.name },
                    )
                }
            }
        }
    }
}

/**
 * Exact Figma Update Dietary Preferences screen (Section 10, nodes 2:114 Light / 2:115 Dark).
 */
@Composable
fun ProfileDietaryScreen(
    userState: PersistedUserState,
    strings: RecipicStrings,
    onSave: suspend (List<String>) -> Unit,
    onBack: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var selected by rememberSaveable(userState.dietaryPreferences) {
        mutableStateOf(userState.dietaryPreferences.ifEmpty { listOf("No specific preference") })
    }
    var saving by remember { mutableStateOf(false) }

    RecipicScreenShell(
        topBar = { RecipicInnerTopBar(title = strings.profileDietary, onBack = onBack) },
        bottomControls = {
            RecipicButton(
                label = strings.profileSavePreferences,
                loading = saving,
                onClick = {
                    if (saving) return@RecipicButton
                    scope.launch {
                        saving = true
                        try {
                            onSave(selected.ifEmpty { listOf("No specific preference") })
                            onBack()
                        } finally {
                            saving = false
                        }
                    }
                },
            )
        },
    ) {
        RecipicScreenIntro(
            eyebrow = strings.profileCookingPreferences,
            title = strings.step2Title,
            subtitle = strings.step2Sub,
        )
        Column(verticalArrangement = Arrangement.spacedBy(RecipicSpacing.sm)) {
            SeedRecipes.dietaryOptions.forEach { option ->
                RecipicChoiceCheckItem(
                    label = option,
                    selected = selected.contains(option),
                    onToggle = {
                        selected = if (option == "No specific preference") {
                            listOf("No specific preference")
                        } else {
                            val cleaned = selected.filterNot { it == "No specific preference" }
                            if (cleaned.contains(option)) {
                                cleaned.filterNot { it == option }.ifEmpty { listOf("No specific preference") }
                            } else {
                                cleaned + option
                            }
                        }
                    },
                )
            }
        }
    }
}

/**
 * Exact Figma Update Allergies screen (Section 10, nodes 2:116 Light / 2:117 Dark).
 */
@Composable
fun ProfileAllergiesScreen(
    userState: PersistedUserState,
    strings: RecipicStrings,
    onSave: suspend (List<String>) -> Unit,
    onBack: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var selected by rememberSaveable(userState.allergies) { mutableStateOf(userState.allergies) }
    var saving by remember { mutableStateOf(false) }

    RecipicScreenShell(
        topBar = { RecipicInnerTopBar(title = strings.profileAllergies, onBack = onBack) },
        bottomControls = {
            RecipicButton(
                label = strings.profileSaveAllergies,
                loading = saving,
                onClick = {
                    if (saving) return@RecipicButton
                    scope.launch {
                        saving = true
                        try {
                            onSave(selected)
                            onBack()
                        } finally {
                            saving = false
                        }
                    }
                },
            )
        },
    ) {
        RecipicScreenIntro(
            eyebrow = strings.profileCookingPreferences,
            title = strings.step3Title,
            subtitle = strings.step3Sub,
        )
        RecipicCalloutCard(
            icon = RecipicIconName.Alert,
            title = strings.allergyCalloutTitle,
            description = strings.allergyCalloutDesc,
        )
        Column(verticalArrangement = Arrangement.spacedBy(RecipicSpacing.sm)) {
            SeedRecipes.allergyOptions.forEach { option ->
                RecipicChoiceCheckItem(
                    label = option,
                    selected = selected.contains(option),
                    onToggle = {
                        selected = if (selected.contains(option)) {
                            selected.filterNot { it == option }
                        } else {
                            selected + option
                        }
                    },
                )
            }
        }
    }
}

/**
 * Exact Figma Language Preferences screen (Section 10, nodes 2:112 Light / 2:113 Dark).
 */
@Composable
fun ProfileLanguageScreen(
    userState: PersistedUserState,
    strings: RecipicStrings,
    onSelectLanguage: (LanguageCode) -> Unit,
    onBack: () -> Unit,
) {
    var pendingCode by rememberSaveable(userState.language) { mutableStateOf(userState.language.code) }
    val pendingLang = LanguageCode.fromCode(pendingCode)

    val options = listOf(
        LanguageCode.EN to "English",
        LanguageCode.TL to "Filipino / Tagalog",
        LanguageCode.CEB to "Cebuano / Bisaya",
    )

    RecipicScreenShell(
        topBar = { RecipicInnerTopBar(title = strings.profileLanguage, onBack = onBack) },
        bottomControls = {
            RecipicButton(
                label = strings.profileSaveLanguage,
                onClick = {
                    onSelectLanguage(pendingLang)
                    onBack()
                },
            )
        },
    ) {
        RecipicScreenIntro(
            eyebrow = strings.profileCookingPreferences,
            title = "Choose your language",
            subtitle = "Pick the language you prefer for recipe guidance and assistant responses.",
        )
        Column(verticalArrangement = Arrangement.spacedBy(RecipicSpacing.sm)) {
            options.forEach { (lang, label) ->
                RecipicRadioOptionItem(
                    title = label,
                    selected = pendingLang == lang,
                    onSelect = {
                        pendingCode = lang.code
                        onSelectLanguage(lang)
                    },
                )
            }
        }
    }
}

/**
 * Exact Figma Default Servings screen (Section 10, nodes 2:118 Light / 2:119 Dark).
 * Full-width vertical radio list completely eliminates horizontal chip clipping across all screen sizes.
 */
@Composable
fun ProfileServingsScreen(
    userState: PersistedUserState,
    strings: RecipicStrings,
    onSaveServings: (Int) -> Unit,
    onBack: () -> Unit,
) {
    var selectedServings by rememberSaveable(userState.defaultServings) {
        mutableIntStateOf(userState.defaultServings)
    }

    val options = listOf(
        2 to "Small batch",
        4 to "Family size",
        6 to "A larger table",
        8 to "Group meal",
    )

    RecipicScreenShell(
        topBar = { RecipicInnerTopBar(title = strings.profileDefaultServings, onBack = onBack) },
        bottomControls = {
            RecipicButton(
                label = strings.profileSaveServings,
                onClick = {
                    onSaveServings(selectedServings)
                    onBack()
                },
            )
        },
    ) {
        RecipicScreenIntro(
            eyebrow = strings.profileCookingPreferences,
            title = "Your usual serving size",
            subtitle = "Recipes can start with your preferred portion count.",
        )
        Column(verticalArrangement = Arrangement.spacedBy(RecipicSpacing.sm)) {
            options.forEach { (count, subtitle) ->
                RecipicRadioOptionItem(
                    title = "$count ${strings.servingsSuffix}",
                    subtitle = subtitle,
                    selected = selectedServings == count,
                    onSelect = { selectedServings = count },
                )
            }
        }
    }
}

/**
 * Exact Figma Appearance screen (Section 10, nodes 2:122 Light / 2:123 Dark).
 * Visual mini-preview cards for Light Mode, Dark Mode, and System Default with immediate live switching.
 */
@Composable
fun ProfileAppearanceScreen(
    userState: PersistedUserState,
    strings: RecipicStrings,
    onSelectAppearance: (AppearanceMode) -> Unit,
    onBack: () -> Unit,
) {
    val colors = RecipicTheme.colors
    val cards = listOf(
        Triple(AppearanceMode.LIGHT, strings.profileLightMode, "Bright surfaces and orange accents"),
        Triple(AppearanceMode.DARK, strings.profileDarkMode, "Dim surfaces and warm highlights"),
        Triple(AppearanceMode.SYSTEM, strings.profileSystemDefault, "Follow your Android device setting"),
    )

    RecipicScreenShell(
        topBar = { RecipicInnerTopBar(title = strings.profileAppearance, onBack = onBack) },
        bottomControls = {
            RecipicButton(
                label = strings.profileBackToProfile,
                onClick = onBack,
            )
        },
    ) {
        RecipicScreenIntro(
            eyebrow = strings.profileAppSettings,
            title = "Make it yours",
            subtitle = "Choose the appearance that works best in your kitchen.",
        )

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            cards.forEach { (mode, title, subtitle) ->
                val isSelected = userState.appearanceMode == mode
                val trailingIcon = when {
                    isSelected -> RecipicIconName.Check
                    mode == AppearanceMode.DARK -> RecipicIconName.Moon
                    else -> RecipicIconName.Settings
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(RecipicRadius.card))
                        .background(if (isSelected) colors.tint else colors.surface)
                        .clickable(role = Role.RadioButton) { onSelectAppearance(mode) }
                        .padding(14.dp),
                ) {
                    AppearanceMiniPreview(isDarkPreview = mode == AppearanceMode.DARK)
                    Column(
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = title,
                            style = RecipicTheme.typography.cardTitle,
                            color = colors.ink,
                        )
                        Text(
                            text = subtitle,
                            style = RecipicTheme.typography.metaRegular,
                            color = colors.sub,
                        )
                    }
                    RecipicIcon(
                        name = trailingIcon,
                        size = 19.dp,
                        tint = colors.accent,
                    )
                }
            }
        }

        RecipicCalloutCard(
            icon = RecipicIconName.Spark,
            title = "Preview your selection",
            description = "Your chosen appearance carries across the app.",
        )
    }
}

@Composable
private fun AppearanceMiniPreview(isDarkPreview: Boolean) {
    val bg = if (isDarkPreview) Color(0xFF1A1A1A) else Color(0xFFFFFFFF)
    val bar = if (isDarkPreview) Color(0xFF333333) else Color(0xFFE5E5E5)
    val accent = Color(0xFFF24E0F)
    Column(
        verticalArrangement = Arrangement.spacedBy(5.dp),
        modifier = Modifier
            .size(width = 66.dp, height = 50.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .padding(8.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(bar),
        )
        Box(
            modifier = Modifier
                .width(34.dp)
                .height(10.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(accent),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth(0.75f)
                .height(5.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(bar),
        )
    }
}

/**
 * Exact Figma Notifications screen (Section 10, nodes 2:120 Light / 2:121 Dark).
 */
@Composable
fun ProfileNotificationsScreen(
    userState: PersistedUserState,
    strings: RecipicStrings,
    onSave: suspend (NotificationSettings) -> Unit,
    onBack: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var cookingReminders by rememberSaveable(userState.notifications) {
        mutableStateOf(userState.notifications.cookingReminders)
    }
    var recipeSuggestions by rememberSaveable(userState.notifications) {
        mutableStateOf(userState.notifications.recipeSuggestions)
    }
    var appUpdates by rememberSaveable(userState.notifications) {
        mutableStateOf(userState.notifications.appUpdates)
    }
    var saving by remember { mutableStateOf(false) }

    RecipicScreenShell(
        topBar = { RecipicInnerTopBar(title = strings.profileNotifications, onBack = onBack) },
        bottomControls = {
            RecipicButton(
                label = strings.profileSaveSettings,
                loading = saving,
                onClick = {
                    if (saving) return@RecipicButton
                    scope.launch {
                        saving = true
                        try {
                            onSave(
                                NotificationSettings(
                                    cookingReminders = cookingReminders,
                                    recipeSuggestions = recipeSuggestions,
                                    appUpdates = appUpdates,
                                )
                            )
                            onBack()
                        } finally {
                            saving = false
                        }
                    }
                },
            )
        },
    ) {
        RecipicScreenIntro(
            eyebrow = strings.profileAppSettings,
            title = "Your notifications",
            subtitle = "Choose which updates you receive.",
        )
        Column(verticalArrangement = Arrangement.spacedBy(RecipicSpacing.sm)) {
            RecipicChoiceCheckItem(
                label = "Cooking reminders",
                selected = cookingReminders,
                onToggle = { cookingReminders = !cookingReminders },
            )
            RecipicChoiceCheckItem(
                label = "Recipe suggestions",
                selected = recipeSuggestions,
                onToggle = { recipeSuggestions = !recipeSuggestions },
            )
            RecipicChoiceCheckItem(
                label = "Application updates",
                selected = appUpdates,
                onToggle = { appUpdates = !appUpdates },
            )
        }
    }
}

/**
 * Exact Figma Sound and Haptics screen (Section 10, nodes 2:132 Light / 2:133 Dark).
 */
@Composable
fun ProfileSoundHapticsScreen(
    userState: PersistedUserState,
    strings: RecipicStrings,
    onSave: suspend (SoundHapticsSettings) -> Unit,
    onBack: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var timerSound by rememberSaveable(userState.soundHaptics) {
        mutableStateOf(userState.soundHaptics.timerSound)
    }
    var hapticFeedback by rememberSaveable(userState.soundHaptics) {
        mutableStateOf(userState.soundHaptics.hapticFeedback)
    }
    var scanCaptureSound by rememberSaveable(userState.soundHaptics) {
        mutableStateOf(userState.soundHaptics.scanCaptureSound)
    }
    var saving by remember { mutableStateOf(false) }

    RecipicScreenShell(
        topBar = { RecipicInnerTopBar(title = strings.profileSoundHaptics, onBack = onBack) },
        bottomControls = {
            RecipicButton(
                label = strings.profileSaveSettings,
                loading = saving,
                onClick = {
                    if (saving) return@RecipicButton
                    scope.launch {
                        saving = true
                        try {
                            onSave(
                                SoundHapticsSettings(
                                    timerSound = timerSound,
                                    hapticFeedback = hapticFeedback,
                                    scanCaptureSound = scanCaptureSound,
                                )
                            )
                            onBack()
                        } finally {
                            saving = false
                        }
                    }
                },
            )
        },
    ) {
        RecipicScreenIntro(
            eyebrow = strings.profileAppSettings,
            title = "Sound and haptics",
            subtitle = "Customize feedback while you cook.",
        )
        Column(verticalArrangement = Arrangement.spacedBy(RecipicSpacing.sm)) {
            RecipicChoiceCheckItem(
                label = "Timer sound",
                selected = timerSound,
                onToggle = { timerSound = !timerSound },
            )
            RecipicChoiceCheckItem(
                label = "Haptic feedback",
                selected = hapticFeedback,
                onToggle = { hapticFeedback = !hapticFeedback },
            )
            RecipicChoiceCheckItem(
                label = "Scan capture sound",
                selected = scanCaptureSound,
                onToggle = { scanCaptureSound = !scanCaptureSound },
            )
        }
    }
}

private suspend fun copyProfileAvatarToAppStorage(context: Context, uri: Uri): String? =
    withContext(Dispatchers.IO) {
        runCatching {
            val dest = File(context.filesDir, "profile_avatar_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                dest.outputStream().use { output -> input.copyTo(output) }
            }
            Uri.fromFile(dest).toString()
        }.getOrNull()
    }
