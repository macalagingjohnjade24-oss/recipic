import React, { useEffect } from 'react';
import { StyleSheet, Text, View } from 'react-native';
import { useLocalSearchParams, useRouter } from 'expo-router';
import { useTheme } from '@/contexts/ThemeContext';
import { useApp } from '@/contexts/AppContext';
import { SEED_RECIPES } from '@/data/seedRecipes';
import { Radius, Spacing } from '@/constants/spacing';
import { Typography } from '@/constants/typography';
import { formatTimerSeconds } from '@/utils/formatting';
import {
  AppButton,
  CalloutCard,
  FilterChip,
  Icon,
  ScreenIntro,
  ScreenShell,
  TopBar,
} from '@/components';

const PRESET_MINUTES = [5, 10, 15, 20];

/**
 * Exact Figma Cooking Timer screen (Section 06, nodes 2:58 Idle, 2:3470 Running,
 * 2:3472 Paused, 2:3474 Complete — Light & Dark).
 * Backed by wall-clock timer state in AppContext so navigating back to Cooking Mode,
 * re-rendering, or backgrounding/foregrounding never resets or drifts the timer.
 */
export default function CookingTimerScreen() {
  const { colors } = useTheme();
  const {
    activeRecipe,
    cookingStepIndex,
    cookingTimer,
    configureCookingTimer,
    startCookingTimer,
    pauseCookingTimer,
    resetCookingTimer,
    adjustCookingTimerMinutes,
    triggerHaptic,
  } = useApp();
  const router = useRouter();
  const { minutes } = useLocalSearchParams<{ minutes?: string }>();

  const recipe = activeRecipe || SEED_RECIPES[0];
  const requestedMins = Math.max(1, Math.min(180, Math.round(Number(minutes) || 10)));

  // Initialize idle timer for a new recipe/step without resetting an active running/paused timer
  useEffect(() => {
    const isSameSession =
      cookingTimer.recipeId === recipe.id && cookingTimer.stepIndex === cookingStepIndex;
    if (cookingTimer.status === 'idle' && !isSameSession) {
      configureCookingTimer(requestedMins, recipe.id, cookingStepIndex);
    }
  }, [
    cookingTimer.status,
    cookingTimer.recipeId,
    cookingTimer.stepIndex,
    recipe.id,
    cookingStepIndex,
    requestedMins,
    configureCookingTimer,
  ]);

  const { status, durationSeconds, remainingSeconds } = cookingTimer;

  const handleStart = () => {
    triggerHaptic('medium');
    startCookingTimer();
  };

  const handlePause = () => {
    triggerHaptic('light');
    pauseCookingTimer();
  };

  const handleReset = () => {
    triggerHaptic('light');
    resetCookingTimer();
  };

  const selectPreset = (mins: number) => {
    triggerHaptic('light');
    configureCookingTimer(mins, recipe.id, cookingStepIndex);
  };

  const adjustMinute = (delta: number) => {
    triggerHaptic('light');
    adjustCookingTimerMinutes(delta);
  };

  const statusText =
    status === 'running'
      ? 'Timer running'
      : status === 'paused'
      ? 'Timer paused'
      : status === 'complete'
      ? 'Time is up'
      : 'Ready to start';

  return (
    <ScreenShell
      topBar={<TopBar variant="inner" title="Cooking timer" />}
      bottomControls={
        <AppButton
          label="Return to Cooking"
          variant="quiet"
          onPress={() => router.back()}
        />
      }
    >
      <ScreenIntro
        eyebrow={recipe.dishName.toUpperCase()}
        title="Cooking timer"
        subtitle="Keep track of the time while you cook."
      />

      {/* Timer Readout Card (exact Figma warm tint rounded-24 card) */}
      <View style={[styles.readoutCard, { backgroundColor: colors.tint }]}>
        <View style={[styles.clockBadge, { backgroundColor: colors.card }]}>
          <Icon
            name={status === 'complete' ? 'check' : 'clock'}
            size={32}
            color={status === 'complete' ? colors.good : colors.accent}
          />
        </View>
        <Text style={[Typography.timerReadout, { color: colors.ink }]}>
          {formatTimerSeconds(remainingSeconds)}
        </Text>
        <Text
          style={[
            Typography.rowTitle,
            { color: status === 'complete' ? colors.good : colors.accent },
          ]}
        >
          {statusText}
        </Text>
      </View>

      {status === 'complete' ? (
        <CalloutCard
          icon="check"
          title="Time is up"
          description="Check your dish and continue to the next cooking step when ready."
        />
      ) : null}

      {/* Quick Presets */}
      <View style={styles.presetRow}>
        {PRESET_MINUTES.map((m) => (
          <FilterChip
            key={m}
            label={`${m} min`}
            selected={durationSeconds === m * 60 && status === 'idle'}
            onPress={() => selectPreset(m)}
          />
        ))}
        <FilterChip label="+1m" onPress={() => adjustMinute(1)} />
        <FilterChip label="-1m" onPress={() => adjustMinute(-1)} />
      </View>

      {/* Primary Timer Controls (exact Figma Idle / Running / Paused / Complete actions) */}
      <View style={styles.controls}>
        {status === 'running' ? (
          <AppButton label="Pause" onPress={handlePause} />
        ) : status === 'paused' ? (
          <AppButton label="Resume" onPress={handleStart} />
        ) : status === 'complete' ? (
          <AppButton label="Back to Cooking" onPress={() => router.back()} />
        ) : (
          <AppButton label="Start" onPress={handleStart} />
        )}

        {status !== 'idle' ? (
          <AppButton label="Reset" variant="quiet" onPress={handleReset} />
        ) : null}
      </View>
    </ScreenShell>
  );
}

const styles = StyleSheet.create({
  readoutCard: {
    width: '100%',
    paddingHorizontal: 20,
    paddingVertical: 36,
    borderRadius: Radius.feature,
    alignItems: 'center',
    gap: Spacing.sm,
  },
  clockBadge: {
    padding: 16,
    borderRadius: Radius.iconTile,
  },
  presetRow: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    gap: Spacing.sm,
  },
  controls: {
    gap: Spacing.componentGap,
  },
});
