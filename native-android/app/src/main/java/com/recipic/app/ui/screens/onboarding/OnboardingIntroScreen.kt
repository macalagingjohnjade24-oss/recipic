package com.recipic.app.ui.screens.onboarding

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.recipic.app.R
import com.recipic.app.i18n.RecipicStrings
import com.recipic.app.ui.components.RecipicBrandTopBar
import com.recipic.app.ui.components.RecipicButton
import com.recipic.app.ui.components.RecipicButtonVariant
import com.recipic.app.ui.components.RecipicScreenIntro
import com.recipic.app.ui.components.RecipicScreenShell
import com.recipic.app.ui.theme.RecipicRadius
import com.recipic.app.ui.theme.RecipicTheme

private data class OnboardingSlide(
    val eyebrow: String,
    val title: String,
    val subtitle: String,
    val cta: String,
    @DrawableRes val imageRes: Int,
)

/**
 * Exact Figma Onboarding introduction slides (Section 03):
 * - Slide 0: Discover Food (2:6 / 2:7)
 * - Slide 1: Learn to Cook (2:8 / 2:9)
 * - Slide 2: Meet Your AI Assistant (2:10 / 2:11)
 *
 * "Skip Introduction" follows the exact Figma prototype: navigates directly into Personal Setup
 * without falsely marking onboarding completed.
 */
@Composable
fun OnboardingIntroScreen(
    strings: RecipicStrings,
    onContinueToSetup: () -> Unit,
) {
    var step by rememberSaveable { mutableIntStateOf(0) }
    val colors = RecipicTheme.colors

    val slides = listOf(
        OnboardingSlide(
            eyebrow = strings.slide1Eyebrow,
            title = strings.slide1Title,
            subtitle = strings.slide1Sub,
            cta = strings.slide1Cta,
            imageRes = R.drawable.sinigang,
        ),
        OnboardingSlide(
            eyebrow = strings.slide2Eyebrow,
            title = strings.slide2Title,
            subtitle = strings.slide2Sub,
            cta = strings.slide2Cta,
            imageRes = R.drawable.prep,
        ),
        OnboardingSlide(
            eyebrow = strings.slide3Eyebrow,
            title = strings.slide3Title,
            subtitle = strings.slide3Sub,
            cta = strings.slide3Cta,
            imageRes = R.drawable.inasal,
        ),
    )

    val slide = slides[step]

    BackHandler(enabled = step > 0) {
        step -= 1
    }

    RecipicScreenShell(
        topBar = { RecipicBrandTopBar() },
        contentGap = 17.dp,
        bottomControls = {
            RecipicButton(
                label = slide.cta,
                onClick = {
                    if (step < slides.lastIndex) {
                        step += 1
                    } else {
                        onContinueToSetup()
                    }
                },
            )
            RecipicButton(
                label = strings.skipIntro,
                variant = RecipicButtonVariant.Quiet,
                onClick = onContinueToSetup,
            )
        },
    ) {
        Image(
            painter = painterResource(id = slide.imageRes),
            contentDescription = slide.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(313.dp)
                .clip(RoundedCornerShape(RecipicRadius.card)),
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            slides.indices.forEach { idx ->
                val active = idx == step
                Box(
                    modifier = Modifier
                        .width(if (active) 28.dp else 8.dp)
                        .height(6.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(if (active) colors.orange else colors.line),
                )
            }
        }

        RecipicScreenIntro(
            eyebrow = slide.eyebrow,
            title = slide.title,
            subtitle = slide.subtitle,
        )
    }
}
