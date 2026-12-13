import React from 'react';
import { Pressable, StyleSheet, Text, View } from 'react-native';
import { useRouter } from 'expo-router';
import { useTheme } from '@/contexts/ThemeContext';
import { useApp } from '@/contexts/AppContext';
import { SEED_RECIPES } from '@/data/seedRecipes';
import { Radius, Spacing } from '@/constants/spacing';
import { Typography } from '@/constants/typography';
import { formatIngredientAmount, formatPHP, scaleCost } from '@/utils/formatting';
import { resolveDisplayedIngredient } from '@/utils/allergens';
import {
  AppButton,
  CalloutCard,
  Icon,
  ListRow,
  ScreenIntro,
  ScreenShell,
  TopBar,
} from '@/components';

/**
 * Exact Figma Adjust Servings screen (Section 05, nodes 2:49, 2:3460, 2:3462 Light & Dark).
 * Always scales directly from original baseline `recipe.ingredients` to prevent rounding drift.
 */
export default function AdjustServingsScreen() {
  const { colors } = useTheme();
  const {
    activeRecipe,
    activeServings,
    activeSubstitutions,
    setActiveServings,
    triggerHaptic,
  } = useApp();
  const router = useRouter();

  const recipe = activeRecipe || SEED_RECIPES[0];
  const baseServings = Math.max(1, recipe.servings || 4);
  const servings = Math.max(1, Math.min(20, Math.round(activeServings || baseServings)));
  const ratio = servings / baseServings;
  const scaledTotal = recipe.costEstimateUnavailable
    ? null
    : scaleCost(recipe.estimatedCostPHP, baseServings, servings);
  const recalculated = servings !== baseServings;

  const changeServings = (delta: number) => {
    const next = Math.max(1, Math.min(20, servings + delta));
    if (next !== servings) {
      triggerHaptic('light');
      setActiveServings(next);
    }
  };

  return (
    <ScreenShell
      topBar={<TopBar variant="inner" title="Adjust servings" />}
      bottomControls={
        <>
          <AppButton
            label="Start Cooking"
            onPress={() => {
              triggerHaptic('medium');
              router.push('/cooking');
            }}
          />
          <AppButton label="Back to Recipe" variant="quiet" onPress={() => router.back()} />
        </>
      }
    >
      <ScreenIntro
        eyebrow={recipe.dishName.toUpperCase()}
        title="Cook for your table"
        subtitle="Quantities and the estimated cost update as you change portions."
      />

      {/* Serving Stepper (exact Figma warm tint card with rounded card +/- controls) */}
      <View style={[styles.stepperCard, { backgroundColor: colors.tint }]}>
        <Pressable
          onPress={() => changeServings(-1)}
          disabled={servings <= 1}
          accessibilityRole="button"
          accessibilityLabel="Decrease servings"
          style={({ pressed }) => [
            styles.stepBtn,
            {
              backgroundColor: colors.card,
              opacity: servings <= 1 ? 0.45 : pressed ? 0.8 : 1,
            },
          ]}
        >
          <Icon name="minus" size={20} color={colors.ink} />
        </Pressable>

        <View style={styles.valueCol}>
          <Text style={[Typography.display, { color: colors.ink }]}>{servings}</Text>
          <Text style={[Typography.meta, { color: colors.sub }]}>
            {servings === 1 ? 'serving' : 'servings'}
          </Text>
        </View>

        <Pressable
          onPress={() => changeServings(1)}
          disabled={servings >= 20}
          accessibilityRole="button"
          accessibilityLabel="Increase servings"
          style={({ pressed }) => [
            styles.stepBtn,
            {
              backgroundColor: colors.card,
              opacity: servings >= 20 ? 0.45 : pressed ? 0.8 : 1,
            },
          ]}
        >
          <Icon name="plus" size={20} color={colors.ink} />
        </Pressable>
      </View>

      {recalculated ? (
        <AppButton
          label={`Reset to Original (${baseServings} servings)`}
          variant="quiet"
          onPress={() => {
            triggerHaptic('light');
            setActiveServings(baseServings);
          }}
        />
      ) : null}

      {/* Scaled Ingredients (computed from original recipe baseline) */}
      <View style={styles.list}>
        {recipe.ingredients.map((rawIng, idx) => {
          const { ingredient, appliedSwap } = resolveDisplayedIngredient(
            rawIng,
            activeSubstitutions
          );
          return (
            <ListRow
              key={`${rawIng.id || rawIng.name}-${idx}`}
              title={ingredient.name}
              subtitle={appliedSwap ? `Swapped from ${appliedSwap.original}` : undefined}
              rightText={formatIngredientAmount(ingredient, ratio) || 'To taste'}
              showChevron={false}
            />
          );
        })}
      </View>

      <CalloutCard
        icon="spark"
        title={
          scaledTotal !== null
            ? `${formatPHP(scaledTotal)} estimated total`
            : 'Cost estimate unavailable'
        }
        description={
          scaledTotal === null
            ? 'Estimated pricing was not supplied for this recipe. Ingredient quantities above are still scaled accurately.'
            : recalculated
            ? `Recalculated proportionally from ${baseServings} to ${servings} servings. Ingredient amounts and PHP prices are approximate estimates.`
            : 'Ingredient amounts and PHP prices are approximate estimates, not live market prices.'
        }
      />
    </ScreenShell>
  );
}

const styles = StyleSheet.create({
  stepperCard: {
    width: '100%',
    paddingHorizontal: 18,
    paddingVertical: 18,
    borderRadius: Radius.feature,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
  },
  stepBtn: {
    width: 48,
    height: 48,
    borderRadius: Radius.control,
    alignItems: 'center',
    justifyContent: 'center',
  },
  valueCol: {
    alignItems: 'center',
    gap: 2,
  },
  list: {
    gap: Spacing.sm,
  },
});
