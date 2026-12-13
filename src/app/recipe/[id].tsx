import React, { useMemo, useState } from 'react';
import { Image, Pressable, StyleSheet, Text, View } from 'react-native';
import { useLocalSearchParams, useRouter } from 'expo-router';
import { useTheme } from '@/contexts/ThemeContext';
import { useApp } from '@/contexts/AppContext';
import { useProfile } from '@/contexts/ProfileContext';
import { hasDisplayableRecipeImage, resolveRecipeDisplayImage } from '@/constants/assets';
import { Radius, Spacing } from '@/constants/spacing';
import { Typography } from '@/constants/typography';
import { SEED_RECIPES } from '@/data/seedRecipes';
import { formatIngredientLine, formatPHP, scaleCost } from '@/utils/formatting';
import { detectUserAllergyMatches, resolveDisplayedIngredient } from '@/utils/allergens';
import {
  AppButton,
  AppDialog,
  CalloutCard,
  ChoiceCheckItem,
  FilterChip,
  ImageAttributionNote,
  ListRow,
  RecipeImagePlaceholder,
  ScreenIntro,
  ScreenShell,
  TopBar,
} from '@/components';

/**
 * Exact Figma Recipe Details screen (Section 05, nodes 2:45 Light / 2:46 Dark)
 * + Recipe Saved Confirmation dialog (nodes 2:53, 2:154).
 */
export default function RecipeDetailsScreen() {
  const { colors } = useTheme();
  const { preferences } = useProfile();
  const {
    activeRecipe,
    activeServings,
    activeSubstitutions,
    findRecipeById,
    setActiveRecipe,
    saveRecipe,
    removeSavedRecipe,
    isRecipeSaved,
    savedRecipes,
    setCookingStepIndex,
    triggerHaptic,
    t,
  } = useApp();
  const router = useRouter();
  const { id } = useLocalSearchParams<{ id: string }>();

  const recipe = useMemo(() => {
    if (id) {
      const found = findRecipeById(id);
      if (found) return found;
    }
    return activeRecipe || SEED_RECIPES[0];
  }, [id, findRecipeById, activeRecipe]);

  const isActiveRecipe = activeRecipe?.id === recipe.id;
  const servings = isActiveRecipe ? activeServings : recipe.servings;
  const sessionSwaps = isActiveRecipe ? activeSubstitutions : {};
  const activeSwapCount = Object.keys(sessionSwaps).length;
  const ratio = recipe.servings > 0 ? servings / recipe.servings : 1;
  const totalTime = recipe.totalTime ?? recipe.preparationTime + recipe.cookingTime;
  const saved = isRecipeSaved(recipe.id) || isRecipeSaved(recipe.dishName);

  const scaledCost = useMemo(() => {
    if (recipe.costEstimateUnavailable) return null;
    return scaleCost(recipe.estimatedCostPHP, recipe.servings, servings);
  }, [recipe.costEstimateUnavailable, recipe.estimatedCostPHP, recipe.servings, servings]);

  const userAllergyWarnings = useMemo(
    () => detectUserAllergyMatches(recipe, preferences.allergies, sessionSwaps),
    [recipe, preferences.allergies, sessionSwaps]
  );

  const [checkedIngredients, setCheckedIngredients] = useState<Record<number, boolean>>({});
  const [heroError, setHeroError] = useState(false);
  const [savedDialogOpen, setSavedDialogOpen] = useState(false);
  const [removeDialogOpen, setRemoveDialogOpen] = useState(false);

  const ensureActive = () => {
    if (activeRecipe?.id !== recipe.id) {
      setActiveRecipe(recipe, servings);
    }
  };

  const toggleIngredient = (idx: number) => {
    triggerHaptic('light');
    setCheckedIngredients((prev) => ({ ...prev, [idx]: !prev[idx] }));
  };

  const handleSaveOrRemove = async () => {
    if (saved) {
      setRemoveDialogOpen(true);
      return;
    }
    await saveRecipe(recipe);
    triggerHaptic('success');
    setSavedDialogOpen(true);
  };

  const handleConfirmRemove = async () => {
    const match = savedRecipes.find(
      (r) => r.id === recipe.id || r.dishName.toLowerCase() === recipe.dishName.toLowerCase()
    );
    if (match) {
      await removeSavedRecipe(match.id);
      triggerHaptic('medium');
    }
    setRemoveDialogOpen(false);
  };

  const showHeroPhoto = hasDisplayableRecipeImage(recipe, heroError);
  const heroSource = resolveRecipeDisplayImage(recipe, heroError);

  return (
    <ScreenShell
      topBar={
        <TopBar
          variant="inner"
          title="Recipe"
          showLogoRight
          rightIcon="heart"
          rightIconFilled={saved}
          rightIconColor={saved ? colors.orange : colors.ink}
          rightAccessibilityLabel={saved ? 'Remove saved recipe' : 'Save recipe'}
          onRightPress={handleSaveOrRemove}
        />
      }
      bottomControls={
        <>
          <AppButton
            label={t.common.startCooking}
            onPress={() => {
              ensureActive();
              setCookingStepIndex(0);
              triggerHaptic('medium');
              router.push('/cooking');
            }}
          />
          <View style={styles.shortcutRow}>
            <AppButton
              label={t.common.watchVideo}
              variant="quiet"
              fullWidth={false}
              style={styles.halfBtn}
              onPress={() => {
                ensureActive();
                router.push({
                  pathname: '/videos',
                  params: { dish: recipe.dishName },
                });
              }}
            />
            <AppButton
              label={saved ? t.common.saved : t.common.saveRecipe}
              variant="quiet"
              fullWidth={false}
              style={styles.halfBtn}
              onPress={handleSaveOrRemove}
            />
          </View>
        </>
      }
    >
      {showHeroPhoto ? (
        <View style={styles.heroBlock}>
          <Image
            source={heroSource}
            style={styles.heroImage}
            resizeMode="cover"
            onError={() => setHeroError(true)}
          />
          {recipe.imageAttribution && !heroError ? (
            <ImageAttributionNote attribution={recipe.imageAttribution} />
          ) : null}
        </View>
      ) : (
        <RecipeImagePlaceholder height={224} borderRadius={Radius.card} />
      )}

      <ScreenIntro
        eyebrow={`${recipe.category.toUpperCase()}  /  ${recipe.difficulty.toUpperCase()}`}
        title={recipe.dishName}
        subtitle={recipe.description}
      />

      {/* Prep / Cook / Total + Source badge pills */}
      <View style={styles.metaRow}>
        <FilterChip label={`Prep ${recipe.preparationTime} min`} />
        <FilterChip label={`Cook ${recipe.cookingTime} min`} />
        <FilterChip label={`Total ${totalTime} min`} />
        <FilterChip label={recipe.isAIGenerated ? 'AI Recipe' : 'Offline Recipe'} />
      </View>

      {/* Personalized Allergy Warning Banner (checked against user's stored allergies) */}
      {userAllergyWarnings.length > 0 ? (
        <CalloutCard
          icon="alert"
          title={`Allergy alert: ${userAllergyWarnings.map((w) => w.allergy).join(', ')}`}
          description={`Matched in this recipe (${userAllergyWarnings
            .flatMap((w) => w.matchedIn)
            .slice(0, 4)
            .join(', ')}). Review Ingredient Substitutions and always verify food labels and cross-contact risks before cooking.`}
        />
      ) : null}

      {/* Servings & Estimated Cost Side-by-Side Cards */}
      <View style={styles.statRow}>
        <Pressable
          onPress={() => {
            ensureActive();
            router.push('/recipe/servings');
          }}
          accessibilityRole="button"
          accessibilityLabel="Adjust servings"
          style={({ pressed }) => [
            styles.statCard,
            { backgroundColor: colors.surface, opacity: pressed ? 0.85 : 1 },
          ]}
        >
          <Text style={[Typography.cardTitle, { color: colors.ink }]}>
            {servings} {servings === 1 ? 'serving' : t.common.servings}
          </Text>
          <Text style={[Typography.link, { color: colors.accent }]}>Adjust Servings</Text>
        </Pressable>

        <Pressable
          onPress={() => {
            ensureActive();
            router.push('/recipe/cost');
          }}
          accessibilityRole="button"
          accessibilityLabel="View recipe cost breakdown"
          style={({ pressed }) => [
            styles.statCard,
            { backgroundColor: colors.surface, opacity: pressed ? 0.85 : 1 },
          ]}
        >
          <Text style={[Typography.cardTitle, { color: colors.ink }]}>
            {scaledCost !== null ? `${formatPHP(scaledCost)} ${t.common.est}` : 'Estimate N/A'}
          </Text>
          <Text style={[Typography.link, { color: colors.accent }]}>Cost breakdown</Text>
        </Pressable>
      </View>

      {/* Ingredients interactive checklist (checklist state never mutates stored recipe) */}
      <View style={styles.section}>
        <Text style={[Typography.sectionTitle, { color: colors.ink }]}>Ingredients</Text>
        <View style={styles.stack}>
          {recipe.ingredients.map((rawIng, idx) => {
            const { ingredient, appliedSwap } = resolveDisplayedIngredient(rawIng, sessionSwaps);
            const baseLine = formatIngredientLine(ingredient, ratio);
            const optionalTag = ingredient.optional ? ' (optional)' : '';
            const swapTag = appliedSwap ? ` (replaces ${appliedSwap.original})` : '';
            return (
              <ChoiceCheckItem
                key={`${rawIng.id || rawIng.name}-${idx}`}
                label={`${baseLine}${optionalTag}${swapTag}`}
                selected={Boolean(checkedIngredients[idx])}
                onToggle={() => toggleIngredient(idx)}
              />
            );
          })}
        </View>
      </View>

      {/* Ingredient Substitutions link */}
      <ListRow
        leftIcon="rotate"
        title="Ingredient Substitutions"
        subtitle={
          activeSwapCount > 0
            ? `${activeSwapCount} pantry ${activeSwapCount === 1 ? 'swap' : 'swaps'} applied for this session`
            : 'Simple swaps for your pantry'
        }
        onPress={() => {
          ensureActive();
          router.push('/recipe/substitutions');
        }}
      />

      {/* Cooking instructions */}
      <View style={styles.section}>
        <Text style={[Typography.sectionTitle, { color: colors.ink }]}>
          Cooking instructions
        </Text>
        <View style={styles.stack}>
          {recipe.instructions.map((step) => (
            <View
              key={step.step}
              style={[styles.stepCard, { backgroundColor: colors.surface }]}
            >
              <Text style={[Typography.calloutTitle, { color: colors.ink }]}>
                {String(step.step).padStart(2, '0')}  {step.title}
              </Text>
              <Text style={[Typography.bodySmall, { color: colors.sub }]}>
                {step.description}
              </Text>
            </View>
          ))}
        </View>
      </View>

      {/* Cooking Tips */}
      {recipe.tips.length > 0 ? (
        <View style={styles.section}>
          <Text style={[Typography.sectionTitle, { color: colors.ink }]}>Cooking tips</Text>
          <View style={styles.stack}>
            {recipe.tips.map((tip, idx) => (
              <View key={idx} style={[styles.stepCard, { backgroundColor: colors.surface }]}>
                <Text style={[Typography.bodySmall, { color: colors.sub }]}>• {tip}</Text>
              </View>
            ))}
          </View>
        </View>
      ) : null}

      {/* Allergen & Food Safety Callout */}
      <CalloutCard
        icon="alert"
        title={
          recipe.allergens.length > 0
            ? `Allergens: ${recipe.allergens.join(', ')}`
            : 'Allergen & food safety reminder'
        }
        description={
          recipe.allergenNotice ||
          'AI allergen information may be incomplete. Always verify ingredient labels, avoid cross-contamination, and cook meat thoroughly.'
        }
      />

      {/* Quick bottom action row */}
      <ListRow
        leftIcon="play"
        title="Watch Cooking Video"
        subtitle={`Find tutorials for ${recipe.dishName}`}
        onPress={() => {
          ensureActive();
          router.push({ pathname: '/videos', params: { dish: recipe.dishName } });
        }}
      />

      {/* Recipe Saved Confirmation Dialog (Figma nodes 2:53, 2:154) */}
      <AppDialog
        visible={savedDialogOpen}
        icon="check"
        title="Recipe saved!"
        description={`${recipe.dishName} has been added to My Recipes for quick offline access.`}
        primaryLabel="View My Recipes"
        onPrimary={() => {
          setSavedDialogOpen(false);
          router.push('/(tabs)/recipes');
        }}
        secondaryLabel="Continue Reading"
        onSecondary={() => setSavedDialogOpen(false)}
      />

      {/* Remove Saved Recipe Confirmation Dialog */}
      <AppDialog
        visible={removeDialogOpen}
        icon="alert"
        title="Remove saved recipe?"
        description={`Remove "${recipe.dishName}" from My Recipes?`}
        primaryLabel="Remove Recipe"
        destructive
        onPrimary={handleConfirmRemove}
        secondaryLabel="Keep Saved"
        onSecondary={() => setRemoveDialogOpen(false)}
      />
    </ScreenShell>
  );
}

const styles = StyleSheet.create({
  heroBlock: {
    gap: Spacing.xs,
  },
  heroImage: {
    width: '100%',
    height: 224,
    borderRadius: Radius.card,
  },
  metaRow: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    gap: Spacing.sm,
  },
  statRow: {
    flexDirection: 'row',
    gap: Spacing.componentGap,
  },
  statCard: {
    flex: 1,
    padding: 14,
    borderRadius: Radius.bubble,
    gap: Spacing.xs,
  },
  section: {
    gap: Spacing.componentGap,
  },
  stack: {
    gap: Spacing.sm,
  },
  stepCard: {
    padding: 14,
    borderRadius: Radius.badge,
    gap: 6,
  },
  shortcutRow: {
    flexDirection: 'row',
    gap: Spacing.sm,
    width: '100%',
  },
  halfBtn: {
    flex: 1,
    minWidth: 0,
  },
});
