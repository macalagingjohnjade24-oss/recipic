package com.recipic.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import com.recipic.app.data.model.AppearanceMode

val LocalRecipicColors = staticCompositionLocalOf { LightRecipicColors }
val LocalRecipicTypography = staticCompositionLocalOf { DefaultRecipicTypography }

object RecipicTheme {
    val colors: RecipicColorTokens
        @Composable
        @ReadOnlyComposable
        get() = LocalRecipicColors.current

    val typography: RecipicTypographyScale
        @Composable
        @ReadOnlyComposable
        get() = LocalRecipicTypography.current
}

@Composable
fun RecipicTheme(
    appearanceMode: AppearanceMode = AppearanceMode.SYSTEM,
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (appearanceMode) {
        AppearanceMode.LIGHT -> false
        AppearanceMode.DARK -> true
        AppearanceMode.SYSTEM -> systemDark
    }

    val tokens = if (useDark) DarkRecipicColors else LightRecipicColors
    val typeScale = DefaultRecipicTypography

    val materialScheme = if (useDark) {
        darkColorScheme(
            primary = tokens.orange,
            onPrimary = tokens.paper,
            primaryContainer = tokens.tint,
            onPrimaryContainer = tokens.accent,
            secondary = tokens.accent,
            onSecondary = tokens.on,
            background = tokens.bg,
            onBackground = tokens.ink,
            surface = tokens.surface,
            onSurface = tokens.ink,
            surfaceVariant = tokens.card,
            onSurfaceVariant = tokens.sub,
            outline = tokens.line,
            error = tokens.bad,
            onError = tokens.on,
        )
    } else {
        lightColorScheme(
            primary = tokens.orange,
            onPrimary = tokens.paper,
            primaryContainer = tokens.tint,
            onPrimaryContainer = tokens.accent,
            secondary = tokens.accent,
            onSecondary = tokens.on,
            background = tokens.bg,
            onBackground = tokens.ink,
            surface = tokens.surface,
            onSurface = tokens.ink,
            surfaceVariant = tokens.card,
            onSurfaceVariant = tokens.sub,
            outline = tokens.line,
            error = tokens.bad,
            onError = tokens.paper,
        )
    }

    val materialTypography = Typography(
        displayLarge = typeScale.display,
        headlineMedium = typeScale.dialogTitle,
        headlineSmall = typeScale.bannerTitle,
        titleLarge = typeScale.sectionTitle,
        titleMedium = typeScale.topBarTitle,
        titleSmall = typeScale.cardTitle,
        bodyLarge = typeScale.body,
        bodyMedium = typeScale.bodySmall,
        bodySmall = typeScale.hint,
        labelLarge = typeScale.button,
        labelMedium = typeScale.meta,
        labelSmall = typeScale.navLabel,
    )

    CompositionLocalProvider(
        LocalRecipicColors provides tokens,
        LocalRecipicTypography provides typeScale,
    ) {
        MaterialTheme(
            colorScheme = materialScheme,
            typography = materialTypography,
            content = content,
        )
    }
}
