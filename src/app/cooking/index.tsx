import React, { useState } from 'react';
import { Image, StyleSheet, Text, View } from 'react-native';
import { useRouter } from 'expo-router';
import { useTheme } from '@/contexts/ThemeContext';
import { useApp } from '@/contexts/AppContext';
import {
  hasDisplayableRecipeImage,
  LocalImages,
  resolveRecipeDisplayImage,
} from '@/constants/assets';
import { SEED_RECIPES } from '@/data/seedRecipes';
import { ComponentMetrics, Radius, Spacing } from '@/constants/spacing';
import { Typography } from '@/constants/typography';
import { formatTimerSeconds } from '@/utils/formatting';
import {
  AppButton,
  AppDialog,
  CalloutCard,
  IconButton,
  ImageAttributionNote,
  ListRow,
  RecipeImagePlaceholder,
  ScreenShell,
  StateCard,
  TopBar,
} from '@/components';

/**
 * Exact Figma Cooking Mode screen (Section 06, nodes 2:56, 2:3464, 2:3466, 2:3468 Light & Dark)
 * + Exit Confirmation dialog (node 2:138).
 */
export default function CookingModeScreen() {
  const { colors } = useTheme();
  const {
    activeRecipe,
    activeServings,
    activeSubstitutions,
    cookingStepIndex,
    cookingTimer,
    setCookingStepIndex,
    triggerHaptic,
  } = useApp();
  const router = useRouter();
  const [exitOpen, setExitOpen] = useState(false);
  const [photoError, setPhotoError] = useState(false);

  const recipe = activeRecipe || SEED_RECIPES[0];
  const steps = recipe.instructions || [];

  if (steps.length === 0) {
    return (
      <ScreenShell
        topBar={<TopBar variant="inner" title="Cooking mode" />}
        bottomControls={<AppButton label="Back to Recipe" onPress={() => router.back()} />}
      >
        <StateCard
          icon="alert"
          eyebrow="NO STEPS AVAILABLE"
          title="Cooking instructions unavailable"
          description="This recipe does not include step-by-step cooking instructions."
        />
      </ScreenShell>
    );
  }

  const safeIdx = Math.min(Math.max(0, cookingStepIndex), steps.length - 1);
  const currentStep = steps[safeIdx];
  const isFirst = safeIdx === 0;
  const isLast = safeIdx >= steps.length - 1;
  const suggestedMinutes = currentStep?.durationMinutes || 10;

  const appliedSwapList = Object.values(activeSubstitutions);
  const activeTimerForRecipe =
    cookingTimer.recipeId === recipe.id && cookingTimer.status !== 'idle';

  const timerRowSubtitle = activeTimerForRecipe
    ? cookingTimer.status === 'running'
      ? `Timer running · ${formatTimerSeconds(cookingTimer.remainingSeconds)} left`
      : cookingTimer.status === 'paused'
      ? `Timer paused · ${formatTimerSeconds(cookingTimer.remainingSeconds)} left`
      : 'Time is up · tap to view timer'
    : `Preset to ${suggestedMinutes} min`;

  const handleNext = () => {
    triggerHaptic('light');
    if (isLast) {
      triggerHaptic('success');
      router.replace('/cooking/complete');
    } else {
      setCookingStepIndex(safeIdx + 1);
    }
  };

  const handlePrevious = () => {
    triggerHaptic('light');
    if (!isFirst) {
      setCookingStepIndex(safeIdx - 1);
    }
  };

  const showStepPhoto = isFirst || hasDisplayableRecipeImage(recipe, photoError);
  const stepPhotoSource = isFirst
    ? LocalImages.prep
    : resolveRecipeDisplayImage(recipe, photoError);

  return (
    <ScreenShell
      topBar={
        <TopBar
          variant="inner"
          title="Cooking mode"
          onBack={() => setExitOpen(true)}
          rightIcon="clock"
          rightAccessibilityLabel="Open cooking timer"
          onRightPress={() =>
            router.push({
              pathname: '/cooking/timer',
              params: { minutes: String(suggestedMinutes) },
            })
          }
        />
      }
      bottomControls={
        <View style={styles.btnRow}>
          {!isFirst ? (
            <IconButton
              icon="back"
              accessibilityLabel="Previous step"
              variant="surface"
              size={ComponentMetrics.buttonMinHeight}
              iconSize={20}
              iconColor={colors.ink}
              rounded="control"
              style={styles.prevBtn}
              onPress={handlePrevious}
            />
          ) : null}
          <AppButton
            label={isLast ? 'Finish Cooking' : 'Next Step'}
            fullWidth={false}
            style={styles.nextBtn}
            onPress={handleNext}
          />
        </View>
      }
    >
      {/* Eyebrow & Segmented Step Progress */}
      <View style={styles.progressSection}>
        <Text style={[Typography.eyebrow, { color: colors.accent }]}>
          {recipe.dishName.toUpperCase()}  /  STEP {safeIdx + 1} OF {steps.length}
          {activeServings !== recipe.servings ? `  /  ${activeServings} SERVINGS` : ''}
        </Text>
        <View style={styles.progressBar}>
          {steps.map((s, idx) => (
            <View
              key={`${s.step}-${idx}`}
              style={[
                styles.segment,
                {
                  backgroundColor: idx <= safeIdx ? colors.orange : colors.line,
                },
              ]}
            />
          ))}
        </View>
      </View>

      {/* Step Photo (prep.png on step 1 matching Figma 2:56, recipe photo on subsequent steps) */}
      {showStepPhoto ? (
        <View style={styles.photoBlock}>
          <Image
            source={stepPhotoSource}
            style={styles.photo}
            resizeMode="cover"
            onError={() => setPhotoError(true)}
          />
          {!isFirst && recipe.imageAttribution && !photoError ? (
            <ImageAttributionNote attribution={recipe.imageAttribution} />
          ) : null}
        </View>
      ) : (
        <RecipeImagePlaceholder height={236} borderRadius={Radius.card} />
      )}

      <View style={styles.copy}>
        <Text style={[Typography.display, { color: colors.ink }]}>
          {currentStep?.title || `Step ${safeIdx + 1}`}
        </Text>
        <Text style={[Typography.body, { color: colors.sub }]}>
          {currentStep?.description}
        </Text>
      </View>

      {appliedSwapList.length > 0 ? (
        <CalloutCard
          icon="rotate"
          title="Active pantry swaps"
          description={appliedSwapList
            .map((s) => `${s.original} → ${s.substitute}`)
            .join(' · ')}
        />
      ) : null}

      <CalloutCard
        icon="clock"
        title={`About ${suggestedMinutes} minutes`}
        description={currentStep?.tip || 'Read the next step before you continue.'}
      />

      <ListRow
        leftIcon="clock"
        title="Open Cooking Timer"
        subtitle={timerRowSubtitle}
        highlight={activeTimerForRecipe}
        onPress={() =>
          router.push({
            pathname: '/cooking/timer',
            params: { minutes: String(suggestedMinutes) },
          })
        }
      />

      {/* Exact Figma Exit Confirmation Dialog (node 2:138) */}
      <AppDialog
        visible={exitOpen}
        icon="close"
        title="Exit cooking mode?"
        description="You can return to this step or go back to the recipe."
        primaryLabel="Exit Cooking"
        onPrimary={() => {
          setExitOpen(false);
          router.back();
        }}
        secondaryLabel="Keep Cooking"
        onSecondary={() => setExitOpen(false)}
      />
    </ScreenShell>
  );
}

const styles = StyleSheet.create({
  progressSection: {
    gap: Spacing.componentGap,
  },
  progressBar: {
    flexDirection: 'row',
    gap: 6,
    width: '100%',
  },
  segment: {
    flex: 1,
    height: 6,
    borderRadius: 4,
  },
  photoBlock: {
    gap: Spacing.xs,
  },
  photo: {
    width: '100%',
    height: 236,
    borderRadius: Radius.card,
  },
  copy: {
    gap: Spacing.sm,
  },
  btnRow: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: Spacing.componentGap,
    width: '100%',
  },
  prevBtn: {
    flexShrink: 0,
  },
  nextBtn: {
    flex: 1,
    minWidth: 0,
    minHeight: ComponentMetrics.buttonMinHeight,
  },
});
