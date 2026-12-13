package com.recipic.app.ui.screens.onboarding

import android.content.Context
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.recipic.app.R
import com.recipic.app.data.local.SeedRecipes
import com.recipic.app.data.model.CookingExperience
import com.recipic.app.i18n.RecipicStrings
import com.recipic.app.ui.components.RecipicBrandTopBar
import com.recipic.app.ui.components.RecipicButton
import com.recipic.app.ui.components.RecipicCalloutCard
import com.recipic.app.ui.components.RecipicChoiceCheckItem
import com.recipic.app.ui.components.RecipicIconName
import com.recipic.app.ui.components.RecipicInnerTopBar
import com.recipic.app.ui.components.RecipicRadioOptionItem
import com.recipic.app.ui.components.RecipicScreenIntro
import com.recipic.app.ui.components.RecipicScreenShell
import com.recipic.app.ui.components.RecipicStateCard
import com.recipic.app.ui.components.RecipicTextField
import com.recipic.app.ui.theme.RecipicRadius
import com.recipic.app.ui.theme.RecipicSpacing
import com.recipic.app.ui.theme.RecipicTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Exact Figma Setup Flow (Section 03):
 * - Step 1: Personal Setup (2:12 / 2:13)
 * - Step 2: Dietary Preferences (2:14 / 2:15)
 * - Step 3: Allergies & Food Restrictions (2:16 / 2:17)
 * - Step 4: Setup Complete (2:18 / 2:19)
 *
 * Persists selections via Room only when "Finish Setup" succeeds, so interrupted onboarding
 * never falsely marks onboarding completed.
 */
@Composable
fun OnboardingSetupScreen(
    strings: RecipicStrings,
    initialNickname: String,
    initialAvatarUri: String?,
    initialExperience: CookingExperience,
    initialDietary: List<String>,
    initialAllergies: List<String>,
    onPersistSetup: suspend (
        nickname: String,
        avatarUri: String?,
        experience: CookingExperience,
        dietary: List<String>,
        allergies: List<String>,
    ) -> Unit,
    onBackToIntro: () -> Unit,
    onStartExploring: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val colors = RecipicTheme.colors

    var step by rememberSaveable { mutableIntStateOf(1) }
    var nickname by rememberSaveable { mutableStateOf(initialNickname.ifBlank { "Alex" }) }
    var avatarUri by rememberSaveable { mutableStateOf(initialAvatarUri) }
    var experienceName by rememberSaveable { mutableStateOf(initialExperience.name) }
    var dietary by rememberSaveable {
        mutableStateOf(initialDietary.ifEmpty { listOf("No specific preference") })
    }
    var allergies by rememberSaveable { mutableStateOf(initialAllergies) }
    var saving by rememberSaveable { mutableStateOf(false) }
    var saveError by rememberSaveable { mutableStateOf(false) }

    val selectedExperience = CookingExperience.entries.firstOrNull { it.name == experienceName }
        ?: CookingExperience.BEGINNER

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { pickedUri: Uri? ->
        if (pickedUri != null) {
            scope.launch {
                val persistedPath = copyUriToInternalAvatar(context, pickedUri)
                if (persistedPath != null) {
                    avatarUri = persistedPath
                }
            }
        }
    }

    BackHandler {
        when {
            step == 4 -> onStartExploring()
            step > 1 -> step -= 1
            else -> onBackToIntro()
        }
    }

    // Screen 8 of 8: Setup Complete (Figma nodes 2:18 Light / 2:19 Dark)
    if (step == 4) {
        RecipicScreenShell(
            topBar = { RecipicBrandTopBar() },
            contentGap = 18.dp,
            bottomControls = {
                RecipicButton(
                    label = strings.startExploring,
                    onClick = onStartExploring,
                )
            },
        ) {
            Image(
                painter = painterResource(id = R.drawable.inasal),
                contentDescription = strings.completeTitle,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(295.dp)
                    .clip(RoundedCornerShape(RecipicRadius.card)),
            )
            RecipicStateCard(
                icon = RecipicIconName.Check,
                eyebrow = strings.completeEyebrow,
                title = strings.completeTitle,
                description = strings.completeSub,
            )
        }
        return
    }

    val headerTitle = when (step) {
        1 -> strings.step1Header
        2 -> strings.step2Header
        else -> strings.step3Header
    }

    RecipicScreenShell(
        keyboardAware = true,
        topBar = {
            RecipicInnerTopBar(
                title = headerTitle,
                showLogoRight = true,
                onBack = {
                    if (step > 1) step -= 1 else onBackToIntro()
                },
            )
        },
        bottomControls = {
            if (step < 3) {
                RecipicButton(
                    label = strings.continueLabel,
                    onClick = { step += 1 },
                )
            } else {
                RecipicButton(
                    label = strings.finishSetup,
                    loading = saving,
                    onClick = {
                        if (saving) return@RecipicButton
                        scope.launch {
                            saving = true
                            saveError = false
                            try {
                                onPersistSetup(
                                    nickname.trim().ifEmpty { "Alex" },
                                    avatarUri,
                                    selectedExperience,
                                    dietary.ifEmpty { listOf("No specific preference") },
                                    allergies,
                                )
                                step = 4
                            } catch (_: Exception) {
                                saveError = true
                            } finally {
                                saving = false
                            }
                        }
                    },
                )
            }
        },
    ) {
        when (step) {
            // Screen 5 of 8: Personal Setup (Figma 2:12 / 2:13)
            1 -> {
                RecipicScreenIntro(
                    eyebrow = strings.step1Eyebrow,
                    title = strings.step1Title,
                    subtitle = strings.step1Sub,
                )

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
                    if (!avatarUri.isNullOrBlank()) {
                        AsyncImage(
                            model = avatarUri,
                            contentDescription = strings.profilePicture,
                            contentScale = ContentScale.Crop,
                            error = painterResource(id = R.drawable.avatar),
                            placeholder = painterResource(id = R.drawable.avatar),
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape),
                        )
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.avatar),
                            contentDescription = strings.profilePicture,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape),
                        )
                    }
                    Column(
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = strings.profilePicture,
                            style = RecipicTheme.typography.calloutTitle,
                            color = colors.ink,
                        )
                        Text(
                            text = strings.profilePictureSub,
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
                        val expItems = listOf(
                            Triple(CookingExperience.BEGINNER, strings.expBeginner, strings.expBeginnerSub),
                            Triple(CookingExperience.INTERMEDIATE, strings.expIntermediate, strings.expIntermediateSub),
                            Triple(CookingExperience.EXPERIENCED, strings.expExperienced, strings.expExperiencedSub),
                        )
                        expItems.forEach { (exp, title, sub) ->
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

            // Screen 6 of 8: Dietary Preferences (Figma 2:14 / 2:15)
            2 -> {
                RecipicScreenIntro(
                    eyebrow = strings.step2Eyebrow,
                    title = strings.step2Title,
                    subtitle = strings.step2Sub,
                )
                Column(verticalArrangement = Arrangement.spacedBy(RecipicSpacing.sm)) {
                    SeedRecipes.dietaryOptions.forEach { option ->
                        RecipicChoiceCheckItem(
                            label = option,
                            selected = dietary.contains(option),
                            onToggle = {
                                dietary = if (option == "No specific preference") {
                                    listOf("No specific preference")
                                } else {
                                    val cleaned = dietary.filterNot { it == "No specific preference" }
                                    if (cleaned.contains(option)) {
                                        val next = cleaned.filterNot { it == option }
                                        next.ifEmpty { listOf("No specific preference") }
                                    } else {
                                        cleaned + option
                                    }
                                }
                            },
                        )
                    }
                }
            }

            // Screen 7 of 8: Allergies & Food Restrictions (Figma 2:16 / 2:17)
            3 -> {
                RecipicScreenIntro(
                    eyebrow = strings.step3Eyebrow,
                    title = strings.step3Title,
                    subtitle = strings.step3Sub,
                )
                RecipicCalloutCard(
                    icon = RecipicIconName.Alert,
                    title = strings.allergyCalloutTitle,
                    description = strings.allergyCalloutDesc,
                )
                if (saveError) {
                    RecipicCalloutCard(
                        icon = RecipicIconName.Alert,
                        title = strings.saveErrorTitle,
                        description = strings.saveErrorDesc,
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(RecipicSpacing.sm)) {
                    SeedRecipes.allergyOptions.forEach { option ->
                        RecipicChoiceCheckItem(
                            label = option,
                            selected = allergies.contains(option),
                            onToggle = {
                                allergies = if (allergies.contains(option)) {
                                    allergies.filterNot { it == option }
                                } else {
                                    allergies + option
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}

private suspend fun copyUriToInternalAvatar(context: Context, uri: Uri): String? =
    withContext(Dispatchers.IO) {
        runCatching {
            val dest = File(context.filesDir, "profile_avatar_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                dest.outputStream().use { output -> input.copyTo(output) }
            }
            Uri.fromFile(dest).toString()
        }.getOrNull()
    }
