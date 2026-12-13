import React, { useState } from 'react';
import { Pressable, StyleSheet, Text, View } from 'react-native';
import { useRouter } from 'expo-router';
import { useTheme } from '@/contexts/ThemeContext';
import { useApp } from '@/contexts/AppContext';
import { SEED_RECIPES } from '@/data/seedRecipes';
import { Radius, Spacing } from '@/constants/spacing';
import { Typography } from '@/constants/typography';
import { IngredientSubstitution } from '@/types';
import {
  AppButton,
  AppDialog,
  CalloutCard,
  Icon,
  ScreenIntro,
  ScreenShell,
  StateCard,
  TopBar,
} from '@/components';

/**
 * Exact Figma Ingredient Substitutions screen (Section 05, nodes 2:47 Light / 2:48 Dark).
 * Users explicitly choose whether to apply or revert a swap for the current cooking session
 * without silently mutating the original saved recipe.
 */
export default function SubstitutionsScreen() {
  const { colors } = useTheme();
  const {
    activeRecipe,
    activeSubstitutions,
    toggleSubstitution,
    clearSubstitutions,
    triggerHaptic,
  } = useApp();
  const router = useRouter();
  const recipe = activeRecipe || SEED_RECIPES[0];

  const [pendingSwap, setPendingSwap] = useState<IngredientSubstitution | null>(null);
  const appliedCount = Object.keys(activeSubstitutions).length;

  const isSwapApplied = (sub: IngredientSubstitution): boolean => {
    const existing = activeSubstitutions[sub.original.trim().toLowerCase()];
    return Boolean(
      existing && existing.substitute.toLowerCase() === sub.substitute.toLowerCase()
    );
  };

  const handleCardPress = (sub: IngredientSubstitution) => {
    triggerHaptic('light');
    if (isSwapApplied(sub)) {
      toggleSubstitution(sub);
      return;
    }
    setPendingSwap(sub);
  };

  const handleConfirmSwap = () => {
    if (!pendingSwap) return;
    toggleSubstitution(pendingSwap);
    triggerHaptic('success');
    setPendingSwap(null);
  };

  return (
    <ScreenShell
      topBar={<TopBar variant="inner" title="Substitutions" />}
      bottomControls={<AppButton label="Back to Recipe" onPress={() => router.back()} />}
    >
      <ScreenIntro
        eyebrow="PANTRY SWAPS"
        title="Make it with what you have"
        subtitle={`Try these substitutions for ${recipe.dishName}. Ingredients are only updated when you choose to apply a swap.`}
      />

      {recipe.substitutions.length === 0 ? (
        <StateCard
          icon="rotate"
          eyebrow="NO SWAPS LISTED"
          title="Ask Recipic AI for swaps"
          description="No verified pantry swaps were provided for this recipe. Ask the AI Cooking Assistant for tailored ideas."
        >
          <AppButton
            label="Ask AI Assistant"
            variant="quiet"
            onPress={() => router.push('/(tabs)/chat')}
          />
        </StateCard>
      ) : (
        <View style={styles.list}>
          {recipe.substitutions.map((sub, idx) => {
            const applied = isSwapApplied(sub);
            return (
              <Pressable
                key={`${sub.original}-${sub.substitute}-${idx}`}
                onPress={() => handleCardPress(sub)}
                accessibilityRole="button"
                accessibilityState={{ selected: applied }}
                accessibilityLabel={`${sub.original} to ${sub.substitute}, ${
                  applied ? 'applied, tap to undo' : 'tap to apply swap'
                }`}
                style={({ pressed }) => [
                  styles.card,
                  {
                    backgroundColor: applied ? colors.tint : colors.surface,
                    borderColor: applied ? colors.accent : 'transparent',
                    borderWidth: applied ? 1 : 0,
                    opacity: pressed ? 0.88 : 1,
                  },
                ]}
              >
                <View style={styles.cardHeader}>
                  <Text style={[Typography.calloutTitle, styles.cardTitle, { color: colors.ink }]}>
                    {sub.original} → {sub.substitute}
                  </Text>
                  <View
                    style={[
                      styles.statusPill,
                      {
                        backgroundColor: applied ? colors.orange : colors.card,
                      },
                    ]}
                  >
                    {applied ? (
                      <Icon name="check" size={12} color={colors.paper} strokeWidth={2.5} />
                    ) : null}
                    <Text
                      style={[
                        Typography.navLabel,
                        { color: applied ? colors.paper : colors.accent },
                      ]}
                    >
                      {applied ? 'Applied' : 'Apply'}
                    </Text>
                  </View>
                </View>

                <Text style={[Typography.bodySmall, { color: colors.sub }]}>
                  {sub.explanation}
                </Text>

                {sub.flavorNote ? (
                  <Text style={[Typography.meta, { color: colors.sub }]}>
                    Flavor/texture: {sub.flavorNote}
                  </Text>
                ) : null}

                {sub.quantityGuidance ? (
                  <Text style={[Typography.meta, { color: colors.accent }]}>
                    Quantity guide: {sub.quantityGuidance}
                  </Text>
                ) : null}
              </Pressable>
            );
          })}

          {appliedCount > 0 ? (
            <AppButton
              label={`Reset Applied Swaps (${appliedCount})`}
              variant="quiet"
              onPress={() => {
                triggerHaptic('light');
                clearSubstitutions();
              }}
            />
          ) : null}
        </View>
      )}

      <CalloutCard
        icon="alert"
        title="Check for allergens"
        description="Substitutes may contain different allergens or cross-contact risks. Always read product labels."
      />

      <AppDialog
        visible={Boolean(pendingSwap)}
        icon="rotate"
        title="Apply pantry swap?"
        description={
          pendingSwap
            ? `Use ${pendingSwap.substitute} instead of ${pendingSwap.original} for this session? ${pendingSwap.explanation} Your saved original recipe will not be overwritten.`
            : ''
        }
        primaryLabel="Apply Swap"
        onPrimary={handleConfirmSwap}
        secondaryLabel="Cancel"
        onSecondary={() => setPendingSwap(null)}
      />
    </ScreenShell>
  );
}

const styles = StyleSheet.create({
  list: {
    gap: Spacing.componentGap,
  },
  card: {
    padding: 15,
    borderRadius: Radius.badge,
    gap: 6,
  },
  cardHeader: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    gap: Spacing.sm,
  },
  cardTitle: {
    flex: 1,
    minWidth: 0,
  },
  statusPill: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 4,
    paddingHorizontal: 10,
    paddingVertical: 5,
    borderRadius: Radius.chip,
  },
});
