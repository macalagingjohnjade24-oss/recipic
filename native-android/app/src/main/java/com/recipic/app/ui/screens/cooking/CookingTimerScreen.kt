package com.recipic.app.ui.screens.cooking

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.recipic.app.data.recipe.CookingTimerEngine
import com.recipic.app.data.recipe.CookingTimerSnapshot
import com.recipic.app.data.recipe.TimerPhase
import com.recipic.app.i18n.RecipicStrings
import com.recipic.app.ui.components.RecipicButton
import com.recipic.app.ui.components.RecipicButtonVariant
import com.recipic.app.ui.components.RecipicFilterChip
import com.recipic.app.ui.components.RecipicIcon
import com.recipic.app.ui.components.RecipicIconName
import com.recipic.app.ui.components.RecipicInnerTopBar
import com.recipic.app.ui.components.RecipicScreenIntro
import com.recipic.app.ui.components.RecipicScreenShell
import com.recipic.app.ui.theme.RecipicRadius
import com.recipic.app.ui.theme.RecipicSpacing
import com.recipic.app.ui.theme.RecipicTheme

/**
 * Exact Figma Cooking Timer screen (Section 06, nodes 2:58/2:59, 2:3470-2:3475).
 * Backed by wall-clock timestamps in Room so countdown accuracy survives navigation,
 * backgrounding, configuration changes, and app restarts.
 */
@Composable
fun CookingTimerScreen(
    timerState: CookingTimerSnapshot,
    strings: RecipicStrings,
    onStartOrResume: () -> Unit,
    onPause: () -> Unit,
    onReset: () -> Unit,
    onAdjustSeconds: (Int) -> Unit,
    onSyncClock: () -> Unit,
    onReturnToCooking: () -> Unit,
) {
    val colors = RecipicTheme.colors
    val lifecycleOwner = LocalLifecycleOwner.current

    // Sync immediately whenever the app resumes from background or screen unlock
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                onSyncClock()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val statusText = when (timerState.phase) {
        TimerPhase.IDLE -> strings.timerReady
        TimerPhase.RUNNING -> strings.timerRunning
        TimerPhase.PAUSED -> strings.timerPaused
        TimerPhase.COMPLETED -> strings.timerComplete
    }

    RecipicScreenShell(
        topBar = {
            RecipicInnerTopBar(
                title = strings.timerHeader,
                onBack = onReturnToCooking,
            )
        },
        bottomControls = {
            RecipicButton(
                label = strings.returnToCooking,
                variant = RecipicButtonVariant.Quiet,
                onClick = onReturnToCooking,
            )
        },
    ) {
        RecipicScreenIntro(
            eyebrow = timerState.recipeTitle.ifBlank { strings.cookingHeader }.uppercase(),
            title = strings.timerTitle,
            subtitle = if (timerState.stepTitle.isNotBlank()) {
                "${timerState.stepTitle} · ${strings.timerSub}"
            } else {
                strings.timerSub
            },
        )

        // Warm-tint central countdown readout card matching Figma 2:58
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(RecipicSpacing.md),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(RecipicRadius.feature))
                .background(colors.tint)
                .padding(horizontal = 24.dp, vertical = 34.dp),
        ) {
            RecipicIcon(
                name = if (timerState.phase == TimerPhase.COMPLETED) RecipicIconName.Check else RecipicIconName.Clock,
                size = 34.dp,
                tint = colors.accent,
            )
            Text(
                text = CookingTimerEngine.formatMmSs(timerState.remainingSec),
                style = RecipicTheme.typography.timerReadout,
                color = colors.ink,
            )
            Text(
                text = statusText,
                style = RecipicTheme.typography.calloutTitle,
                color = colors.accent,
            )
        }

        // Manual duration adjustment when not actively ticking
        if (timerState.phase != TimerPhase.RUNNING) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(RecipicSpacing.sm, Alignment.CenterHorizontally),
                modifier = Modifier.fillMaxWidth(),
            ) {
                RecipicFilterChip(
                    label = "-1 min",
                    selected = false,
                    onClick = { onAdjustSeconds(-60) },
                )
                RecipicFilterChip(
                    label = "-30 sec",
                    selected = false,
                    onClick = { onAdjustSeconds(-30) },
                )
                RecipicFilterChip(
                    label = "+1 min",
                    selected = false,
                    onClick = { onAdjustSeconds(60) },
                )
                RecipicFilterChip(
                    label = "+5 min",
                    selected = false,
                    onClick = { onAdjustSeconds(300) },
                )
            }
        }

        // State-specific primary controls matching Figma Ready / Running / Paused / Complete frames
        when (timerState.phase) {
            TimerPhase.IDLE -> {
                RecipicButton(
                    label = strings.timerStart,
                    onClick = onStartOrResume,
                )
            }
            TimerPhase.RUNNING -> {
                RecipicButton(
                    label = strings.timerPause,
                    onClick = onPause,
                )
                RecipicButton(
                    label = strings.timerReset,
                    variant = RecipicButtonVariant.Quiet,
                    onClick = onReset,
                )
            }
            TimerPhase.PAUSED -> {
                RecipicButton(
                    label = strings.timerResume,
                    onClick = onStartOrResume,
                )
                RecipicButton(
                    label = strings.timerReset,
                    variant = RecipicButtonVariant.Quiet,
                    onClick = onReset,
                )
            }
            TimerPhase.COMPLETED -> {
                RecipicButton(
                    label = strings.timerReset,
                    onClick = onReset,
                )
                RecipicButton(
                    label = strings.timerStart,
                    variant = RecipicButtonVariant.Secondary,
                    onClick = onStartOrResume,
                )
            }
        }
    }
}
