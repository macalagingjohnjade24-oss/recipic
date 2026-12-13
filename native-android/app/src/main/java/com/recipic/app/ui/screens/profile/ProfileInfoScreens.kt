package com.recipic.app.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.recipic.app.BuildConfig
import com.recipic.app.i18n.RecipicStrings
import com.recipic.app.ui.components.RecipicButton
import com.recipic.app.ui.components.RecipicButtonVariant
import com.recipic.app.ui.components.RecipicIcon
import com.recipic.app.ui.components.RecipicIconName
import com.recipic.app.ui.components.RecipicInnerTopBar
import com.recipic.app.ui.components.RecipicLogo
import com.recipic.app.ui.components.RecipicScreenIntro
import com.recipic.app.ui.components.RecipicScreenShell
import com.recipic.app.ui.screens.video.openExternalHttpsUrl
import com.recipic.app.ui.theme.RecipicRadius
import com.recipic.app.ui.theme.RecipicTheme

/**
 * Exact Figma About Recipic screen (Section 10, nodes 2:124 Light / 2:125 Dark).
 */
@Composable
fun ProfileAboutScreen(
    strings: RecipicStrings,
    onOpenHowItWorks: () -> Unit,
    onOpenAiDisclaimer: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onBack: () -> Unit,
) {
    val colors = RecipicTheme.colors
    RecipicScreenShell(
        topBar = { RecipicInnerTopBar(title = strings.profileAbout, onBack = onBack) },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(RecipicRadius.card))
                .background(colors.tint)
                .padding(18.dp),
        ) {
            RecipicLogo(size = 54.dp)
            Column(
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = "VERSION ${BuildConfig.VERSION_NAME}",
                    style = RecipicTheme.typography.eyebrow,
                    color = colors.accent,
                )
                Text(
                    text = "Recipic",
                    style = RecipicTheme.typography.bannerTitle,
                    color = colors.ink,
                )
                Text(
                    text = strings.splashTagline,
                    style = RecipicTheme.typography.bodySmall,
                    color = colors.sub,
                )
            }
        }

        RecipicScreenIntro(
            eyebrow = "FILIPINO FIRST · BEGINNER FRIENDLY",
            title = "A kitchen companion",
            subtitle = "Identify a dish from a photo, explore Filipino and everyday recipes, estimate meal costs in Philippine pesos, and learn step by step.",
        )

        InfoCard(
            title = "Built natively for Android",
            body = "Implemented with Kotlin, Jetpack Compose, CameraX, and local Room SQLite storage for offline recipes and preferences, connected to a secure Express AI backend for Gemini recognition, recipe generation, chat, and YouTube tutorials.",
        )

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            ProfileOptionRow(
                icon = RecipicIconName.Scan,
                title = strings.profileHowItWorks,
                onClick = onOpenHowItWorks,
            )
            ProfileOptionRow(
                icon = RecipicIconName.Alert,
                title = strings.profileAiDisclaimer,
                onClick = onOpenAiDisclaimer,
            )
            ProfileOptionRow(
                icon = RecipicIconName.Book,
                title = strings.profilePrivacy,
                onClick = onOpenPrivacy,
            )
        }
    }
}

/**
 * Exact Figma How Recipic Works screen (Section 10, nodes 2:134 Light / 2:135 Dark).
 */
@Composable
fun ProfileHowItWorksScreen(
    strings: RecipicStrings,
    onTryScan: () -> Unit,
    onBack: () -> Unit,
) {
    val colors = RecipicTheme.colors
    val steps = listOf(
        Triple(
            "01 · SCAN",
            "Take or upload a food photo" to "Take a clear photo of a dish or select one from your gallery. Natural lighting helps Recipic spot visual clues accurately.",
            RecipicIconName.Camera,
        ),
        Triple(
            "02 · CONFIRM",
            "Review and generate your recipe" to "Check the suggested dish, correct it manually if needed, and generate a beginner-friendly recipe with PHP cost estimates and pantry swaps.",
            RecipicIconName.Check,
        ),
        Triple(
            "03 · COOK",
            "Cook step by step" to "Follow Cooking Mode with built-in timers, watch YouTube tutorials inside Recipic, or ask the AI Cooking Assistant for help along the way.",
            RecipicIconName.Spark,
        ),
    )

    RecipicScreenShell(
        topBar = { RecipicInnerTopBar(title = strings.profileHowItWorks, onBack = onBack) },
        bottomControls = {
            RecipicButton(
                label = "Try Scanning a Dish",
                onClick = onTryScan,
            )
        },
    ) {
        RecipicScreenIntro(
            eyebrow = "GET TO KNOW RECIPIC",
            title = "From photo to plate",
            subtitle = "Three steps to try your next home-cooked meal.",
        )
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            steps.forEach { (badge, copy, icon) ->
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(RecipicRadius.card))
                        .background(colors.surface)
                        .padding(16.dp),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.tint),
                    ) {
                        RecipicIcon(name = icon, size = 22.dp, tint = colors.accent)
                    }
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(text = badge, style = RecipicTheme.typography.eyebrow, color = colors.accent)
                        Text(text = copy.first, style = RecipicTheme.typography.cardTitle, color = colors.ink)
                        Text(text = copy.second, style = RecipicTheme.typography.bodySmall, color = colors.sub)
                    }
                }
            }
        }
    }
}

/**
 * Exact Figma Help and Support screen (Section 10, nodes 2:130 Light / 2:131 Dark).
 */
@Composable
fun ProfileHelpScreen(
    strings: RecipicStrings,
    onBack: () -> Unit,
) {
    val faqs = listOf(
        "How to Scan Food" to "Open the Scan tab, tap Take a Photo or Choose from Gallery, frame one dish in clear light, and tap Analyze Food.",
        "How to Save Recipes" to "Open any recipe and tap Save Recipe. Saved recipes stay stored locally in My Recipes for offline viewing.",
        "How to Use AI Chat" to "Open AI Chat and type a cooking question or tap a suggested prompt. Recipic AI considers your dietary preferences and allergies.",
        "How to Find Cooking Videos" to "Tap Watch Cooking Videos on any recipe or tap a YouTube card in AI Chat to watch tutorials inside Recipic or on YouTube.",
    )

    RecipicScreenShell(
        topBar = { RecipicInnerTopBar(title = strings.profileHelpSupport, onBack = onBack) },
    ) {
        RecipicScreenIntro(
            eyebrow = "RECIPIC SUPPORT",
            title = "How can we help?",
            subtitle = "Quick answers for your everyday cooking questions.",
        )
        Text(
            text = "Frequently asked questions",
            style = RecipicTheme.typography.sectionTitle,
            color = RecipicTheme.colors.ink,
        )
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            faqs.forEach { (title, body) ->
                InfoCard(title = title, body = body)
            }
        }
    }
}

/**
 * Exact Figma Privacy Policy screen (Section 10, nodes 2:126 Light / 2:127 Dark).
 */
@Composable
fun ProfilePrivacyScreen(
    strings: RecipicStrings,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val hostedPrivacyUrl = BuildConfig.PRIVACY_POLICY_URL.trim()
    val hasHostedUrl = hostedPrivacyUrl.startsWith("https://")

    val sections = listOf(
        "User preferences" to "Your nickname, profile photo, cooking experience, dietary preferences, allergies, language, and theme are stored locally on your device using Room SQLite. Your profile photo stays strictly on your device and is never uploaded.",
        "Saved recipes and scan history" to "Your saved recipes, scan history, and chat messages stay on your device. You can clear scan history, delete conversations, or reset preferences anytime inside Recipic, or uninstall the app to remove all local data.",
        "Uploaded food images" to "A scan uses only the photograph you capture or select. Images are resized locally and sent over HTTPS to the Recipic backend solely to identify the dish via Google Gemini. Uploaded food photos are not stored by the backend.",
        "AI processing & third-party services" to "Food recognition, recipe generation, and AI chat requests are processed through the Recipic backend using Google Gemini. Video tutorials use YouTube Data API v3 and the official YouTube Embedded Player; dish photos use Wikimedia Commons (and optionally Pixabay) with creator attribution. Private API keys stay strictly on the server.",
        "AI content safety reports" to "If you tap Report on an AI reply or AI-generated recipe, only the report category, brief AI excerpt, optional note, dish name, language, and app version are sent to Recipic's backend for safety review. Your nickname and device ID are excluded.",
    )

    RecipicScreenShell(
        topBar = { RecipicInnerTopBar(title = strings.profilePrivacy, onBack = onBack) },
        bottomControls = if (hasHostedUrl) {
            {
                RecipicButton(
                    label = strings.profileOpenPrivacyOnline,
                    variant = RecipicButtonVariant.Secondary,
                    onClick = { openExternalHttpsUrl(context, hostedPrivacyUrl) },
                )
            }
        } else {
            null
        },
    ) {
        RecipicScreenIntro(
            eyebrow = "RECIPIC · PRIVACY",
            title = "Privacy information",
            subtitle = "How Recipic handles your local preferences, saved recipes, food photos, and AI safety reports.",
        )
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            sections.forEach { (title, body) ->
                InfoCard(title = title, body = body)
            }
            if (!hasHostedUrl) {
                InfoCard(
                    title = "Hosted Privacy Policy",
                    body = strings.profilePrivacyOnlinePending,
                )
            }
        }
    }
}

/**
 * Exact Figma AI Disclaimer screen (Section 10, nodes 2:128 Light / 2:129 Dark).
 */
@Composable
fun ProfileAiDisclaimerScreen(
    strings: RecipicStrings,
    onBack: () -> Unit,
) {
    val items = listOf(
        "Food recognition can be wrong" to "Confirm the dish before generating or following a recipe, especially for dishes that look similar.",
        "Recipes are suggestions" to "Quantities are approximate and may need adjustment. Cooking times vary by stove, cookware, and ingredient cuts.",
        "Prices are estimates" to "Estimated ingredient costs in Philippine pesos are approximate guides and are not live market prices.",
        "Verify allergens independently" to "Always check packaged labels, sauces, preparation surfaces, and cross-contact risks before cooking for anyone with food allergies.",
        "Follow food safety practices" to "Wash your hands, avoid cross-contamination between raw meat and produce, and cook poultry and meat to safe internal temperatures.",
    )

    RecipicScreenShell(
        topBar = { RecipicInnerTopBar(title = strings.profileAiDisclaimer, onBack = onBack) },
    ) {
        RecipicScreenIntro(
            eyebrow = "IMPORTANT INFORMATION",
            title = "Cook with care",
            subtitle = "Recipic's AI is a guide, not a substitute for your own judgment.",
        )
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items.forEach { (title, body) ->
                InfoCard(title = title, body = body)
            }
        }
    }
}

@Composable
private fun InfoCard(title: String, body: String) {
    val colors = RecipicTheme.colors
    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(RecipicRadius.badge))
            .background(colors.surface)
            .padding(15.dp),
    ) {
        Text(text = title, style = RecipicTheme.typography.calloutTitle, color = colors.ink)
        Text(text = body, style = RecipicTheme.typography.bodySmall, color = colors.sub)
    }
}
