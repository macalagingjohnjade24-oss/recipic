package com.recipic.app.ui.screens.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.recipic.app.i18n.RecipicStrings
import com.recipic.app.ui.components.RecipicLogo
import com.recipic.app.ui.theme.RecipicSpacing
import com.recipic.app.ui.theme.RecipicTheme
import kotlinx.coroutines.delay

/**
 * Exact Figma Splash Screen (Section 03, nodes 2:4 Light / 2:5 Dark):
 * 98dp Official Recipic P-lens symbol, 56sp Bold "Recipic", 16sp Medium tagline, 44x5 orange pill.
 * Waits for Room hydration before deciding between Onboarding and Home (zero Home flash).
 */
@Composable
fun SplashScreen(
    isHydrated: Boolean,
    onboardingCompleted: Boolean,
    strings: RecipicStrings,
    onNavigateToOnboarding: () -> Unit,
    onNavigateToHome: () -> Unit,
) {
    LaunchedEffect(isHydrated, onboardingCompleted) {
        if (!isHydrated) return@LaunchedEffect
        delay(850L)
        if (onboardingCompleted) {
            onNavigateToHome()
        } else {
            onNavigateToOnboarding()
        }
    }

    val colors = RecipicTheme.colors
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top,
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(
                start = RecipicSpacing.screenHorizontal,
                end = RecipicSpacing.screenHorizontal,
                top = 108.dp,
                bottom = RecipicSpacing.screenHorizontal,
            ),
    ) {
        Box(modifier = Modifier.padding(18.dp)) {
            RecipicLogo(size = 98.dp)
        }
        Spacer(modifier = Modifier.height(RecipicSpacing.base))
        Text(
            text = "Recipic",
            style = RecipicTheme.typography.splashBrand,
            color = colors.ink,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(RecipicSpacing.base))
        Text(
            text = strings.splashTagline,
            style = RecipicTheme.typography.subtitle,
            color = colors.sub,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(RecipicSpacing.base + RecipicSpacing.xs))
        Box(
            modifier = Modifier
                .width(44.dp)
                .height(5.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(colors.orange),
        )
    }
}
