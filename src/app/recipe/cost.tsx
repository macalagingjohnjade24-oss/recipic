import React from 'react';
import { StyleSheet, View } from 'react-native';
import { useRouter } from 'expo-router';
import { useApp } from '@/contexts/AppContext';
import { SEED_RECIPES } from '@/data/seedRecipes';
import { Spacing } from '@/constants/spacing';
import { formatIngredientAmount, formatPHP, scaleCost } from '@/utils/formatting';
import { resolveDisplayedIngredient } from '@/utils/allergens';
import {
  AppButton,
  CalloutCard,
  ListRow,
  ScreenIntro,
  ScreenShell,
  TopBar,
} from '@/components';

/**
 * Exact Figma Recipe Cost Breakdown screen (Section 05, nodes 2:51 Light / 2:52 Dark).
 * Never invents per-item prices when cost data is unavailable; transparently marks
 * missing estimates and flags incomplete totals.
 */
export default function CostBreakdownScreen() {
  const { activeRecipe, activeServings, activeSubstitutions } = useApp();
  const router = useRouter();

  const recipe = activeRecipe || SEED_RECIPES[0];
  const baseServings = Math.max(1, recipe.servings || 4);
  const servings = Math.max(1, Math.min(20, Math.round(activeServings || baseServings)));
  const ratio = servings / baseServings;

  let pricedItemSum = 0;
  let pricedItemCount = 0;
  let unavailableCount = 0;

  const rows = recipe.ingredients.map((rawIng, idx) => {
    const { ingredient, appliedSwap } = resolveDisplayedIngredient(rawIng, activeSubstitutions);
    const hasNumericCost =
      typeof rawIng.estimatedCostPHP === 'number' && Number.isFinite(rawIng.estimatedCostPHP);

    let rightText = 'Estimate unavailable';
    if (hasNumericCost) {
      const scaledItem = Math.round((rawIng.estimatedCostPHP as number) * ratio);
      pricedItemSum += scaledItem;
      pricedItemCount += 1;
      rightText = scaledItem === 0 ? 'Pantry / ₱0' : formatPHP(scaledItem);
    } else {
      unavailableCount += 1;
    }

    const amountLine = formatIngredientAmount(ingredient, ratio);
    const subtitleParts = [amountLine];
    if (rawIng.unitPriceNote) subtitleParts.push(rawIng.unitPriceNote);
    if (appliedSwap) subtitleParts.push(`Swapped from ${appliedSwap.original} (original est.)`);

    return {
      key: `${rawIng.id || rawIng.name}-${idx}`,
      title: ingredient.name,
      subtitle: subtitleParts.filter(Boolean).join(' · '),
      rightText,
    };
  });

  const hasReliableTotal = !recipe.costEstimateUnavailable && (pricedItemCount > 0 || recipe.estimatedCostPHP > 0);
  const displayTotal = hasReliableTotal
    ? pricedItemCount > 0 && unavailableCount === 0
      ? pricedItemSum
      : scaleCost(recipe.estimatedCostPHP, baseServings, servings)
    : null;
  const perServing = displayTotal !== null ? Math.max(1, Math.round(displayTotal / servings)) : null;

  return (
    <ScreenShell
      topBar={<TopBar variant="inner" title="Estimated cost" />}
      bottomControls={
        <AppButton
          label="Adjust Servings"
          onPress={() => router.replace('/recipe/servings')}
        />
      }
    >
      <ScreenIntro
        eyebrow={`${recipe.dishName.toUpperCase()}  /  ${servings} ${
          servings === 1 ? 'SERVING' : 'SERVINGS'
        }`}
        title="Budget breakdown"
        subtitle="Approximate estimates in Philippine pesos. Your local market price may vary."
      />

      <View style={styles.list}>
        {rows.map((row) => (
          <ListRow
            key={row.key}
            title={row.title}
            subtitle={row.subtitle}
            rightText={row.rightText}
            showChevron={false}
          />
        ))}
      </View>

      <CalloutCard
        icon="spark"
        title={
          displayTotal !== null
            ? `${formatPHP(displayTotal)} estimated total`
            : 'Total estimate unavailable'
        }
        description={
          displayTotal === null
            ? 'Cost estimates were not provided for these ingredients. Prices vary by local market.'
            : unavailableCount > 0
            ? `About ${formatPHP(perServing ?? 0)} per serving (partial estimate — ${unavailableCount} ${
                unavailableCount === 1 ? 'ingredient has' : 'ingredients have'
              } no price data). Prices are approximate estimates, not live grocery prices.`
            : `About ${formatPHP(perServing ?? 0)} per serving. All values are approximate estimates, not live grocery prices.`
        }
      />
    </ScreenShell>
  );
}

const styles = StyleSheet.create({
  list: {
    gap: Spacing.sm,
  },
});
