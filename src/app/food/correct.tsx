import React, { useMemo, useState } from 'react';
import { StyleSheet, Text, View } from 'react-native';
import { useLocalSearchParams, useRouter } from 'expo-router';
import { useTheme } from '@/contexts/ThemeContext';
import { useApp } from '@/contexts/AppContext';
import { useProfile } from '@/contexts/ProfileContext';
import { Spacing } from '@/constants/spacing';
import { Typography } from '@/constants/typography';
import { SEED_RECIPES, findSeedRecipeByName } from '@/data/seedRecipes';
import { generateRecipeFromDish } from '@/services/recipeService';
import { createScanId, persistLocalImage } from '@/services/foodRecognitionService';
import { ApiError } from '@/services/api';
import {
  AppButton,
  AppInput,
  CalloutCard,
  ListRow,
  ScreenIntro,
  ScreenShell,
  StateCard,
  TopBar,
} from '@/components';

const DEFAULT_SUGGESTIONS = [
  'Chicken Adobo',
  'Pork Adobo',
  'Chicken Inasal Rice',
  'Tinolang Manok',
  'Sinigang na Hipon',
  'Pancit Canton',
  'Ginisang Monggo',
  'Filipino Chicken Curry',
  'Bicol Express',
  'Kare-Kare',
];

/**
 * Exact Figma Manual Dish Correction screen (Section 04, nodes 2:36 Light / 2:37 Dark).
 * Updates the active scan record with source='manual' using its stable scanId (no duplicate rows).
 */
export default function ManualDishCorrectionScreen() {
  const { colors } = useTheme();
  const { profile, preferences } = useProfile();
  const {
    lastScanResult,
    setLastScanResult,
    scanHistory,
    pendingScanUri,
    setActiveRecipe,
    recordScan,
    attachRecipeToLatestScan,
    triggerHaptic,
  } = useApp();
  const router = useRouter();
  const params = useLocalSearchParams<{
    scanId?: string;
    dishName?: string;
    imageUri?: string;
  }>();

  const matchingLastScan = params.scanId
    ? lastScanResult?.scanId === params.scanId
      ? lastScanResult
      : null
    : lastScanResult;
  const historicalRecord = params.scanId
    ? scanHistory.find((h) => h.id === params.scanId) || null
    : null;
  const initialDishName =
    params.dishName || matchingLastScan?.dishName || historicalRecord?.dishName || '';

  const [query, setQuery] = useState(initialDishName);
  const [selectedDish, setSelectedDish] = useState(initialDishName);
  const [loading, setLoading] = useState(false);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);

  const suggestions = useMemo(() => {
    const combined = new Set<string>();
    if (initialDishName) combined.add(initialDishName);
    for (const alt of matchingLastScan?.alternatives || []) combined.add(alt.dishName);
    for (const name of matchingLastScan?.alternativeNames || []) combined.add(name);
    for (const r of SEED_RECIPES) combined.add(r.dishName);
    for (const d of DEFAULT_SUGGESTIONS) combined.add(d);

    const list = Array.from(combined);
    const q = query.trim().toLowerCase();
    if (!q) return list.slice(0, 8);
    return list.filter((item) => item.toLowerCase().includes(q));
  }, [initialDishName, matchingLastScan, query]);

  const effectiveDish = (selectedDish || query).trim();

  const handleConfirm = async () => {
    if (!effectiveDish || loading) return;
    setLoading(true);
    setErrorMsg(null);
    triggerHaptic('light');

    const stableScanId = params.scanId || matchingLastScan?.scanId || createScanId();
    const existingScan = scanHistory.find(
      (h) =>
        h.id === stableScanId &&
        h.recipeData &&
        h.recipeData.dishName.toLowerCase() === effectiveDish.toLowerCase()
    );
    if (existingScan?.recipeData) {
      setActiveRecipe(existingScan.recipeData);
      setLoading(false);
      router.replace({ pathname: '/recipe/[id]', params: { id: existingScan.recipeData.id } });
      return;
    }

    const rawScanUri =
      params.imageUri ||
      matchingLastScan?.imageUri ||
      historicalRecord?.imageUri ||
      pendingScanUri ||
      null;
    const scanImageUri = rawScanUri ? await persistLocalImage(rawScanUri, 'scan') : null;
    const category = matchingLastScan?.category || historicalRecord?.category || 'Filipino Ulam';
    const visibleIngredients =
      matchingLastScan?.visibleIngredients || historicalRecord?.visibleIngredients || [];

    // Record manual correction under the exact same stable scanId (prevents duplicate records)
    await recordScan({
      id: stableScanId,
      dishName: effectiveDish,
      description: `Manually confirmed dish: ${effectiveDish}`,
      category,
      visibleIngredients,
      source: 'manual',
      confirmed: true,
      imageUri: scanImageUri,
    });

    setLastScanResult({
      scanId: stableScanId,
      status: 'identified',
      isFood: true,
      imageQuality: matchingLastScan?.imageQuality || 'clear',
      dishName: effectiveDish,
      description: `Manually confirmed dish: ${effectiveDish}`,
      category,
      visibleIngredients,
      alternatives: matchingLastScan?.alternatives || [],
      alternativeNames: matchingLastScan?.alternativeNames || [],
      confidenceLabel: 'Confirmed by you',
      needsConfirmation: false,
      source: 'manual',
      confirmed: true,
      imageUri: scanImageUri || '',
    });

    try {
      const recipe = await generateRecipeFromDish({
        dishName: effectiveDish,
        recognitionDescription: matchingLastScan?.description || historicalRecord?.description,
        scanId: stableScanId,
        servings: preferences.defaultServings || 4,
        cookingExperience: profile.cookingExperience,
        dietaryPreferences: preferences.dietaryPreferences,
        allergies: preferences.allergies,
        language: preferences.language,
        visibleIngredients,
        imageUri: scanImageUri || undefined,
      });
      await attachRecipeToLatestScan(recipe.dishName, recipe, stableScanId);
      setActiveRecipe(recipe);
      triggerHaptic('success');
      router.replace({ pathname: '/recipe/[id]', params: { id: recipe.id } });
    } catch (err) {
      const msg =
        err instanceof ApiError
          ? err.message
          : 'Could not generate a recipe for that dish right now. Your corrected dish is saved in Scan History.';
      setErrorMsg(msg);
      triggerHaptic('error');
    } finally {
      setLoading(false);
    }
  };

  const offlineSeed = effectiveDish ? findSeedRecipeByName(effectiveDish) : undefined;

  return (
    <ScreenShell
      keyboardAware
      topBar={<TopBar variant="inner" title="Correct dish" />}
      bottomControls={
        <AppButton
          label={loading ? 'Generating Recipe…' : 'Confirm Dish'}
          loading={loading}
          disabled={!effectiveDish}
          onPress={handleConfirm}
        />
      }
    >
      <ScreenIntro
        eyebrow="MANUAL MATCH"
        title="Choose the right dish"
        subtitle="Search for a dish or select one of the suggestions."
      />

      <AppInput
        variant="search"
        value={query}
        onChangeText={(txt) => {
          setQuery(txt);
          setSelectedDish(txt);
        }}
        onClear={() => {
          setQuery('');
          setSelectedDish('');
        }}
        placeholder="Type dish name (e.g. Chicken Adobo)"
        returnKeyType="done"
      />

      {errorMsg ? (
        <View style={styles.errStack}>
          <CalloutCard icon="alert" title="Could not generate recipe" description={errorMsg} />
          {offlineSeed ? (
            <AppButton
              label={`Open Offline ${offlineSeed.dishName} Recipe`}
              variant="quiet"
              onPress={() => {
                setActiveRecipe(offlineSeed);
                router.replace({ pathname: '/recipe/[id]', params: { id: offlineSeed.id } });
              }}
            />
          ) : null}
        </View>
      ) : null}

      <Text style={[Typography.sectionTitle, { color: colors.ink }]}>Suggested dishes</Text>

      {suggestions.length === 0 ? (
        <View style={styles.list}>
          <ListRow
            title={`Use "${effectiveDish}"`}
            subtitle="Tap Confirm Dish below to generate a recipe for this custom dish name"
            leftIcon="check"
            highlight
            showChevron={false}
            onPress={() => setSelectedDish(effectiveDish)}
          />
          <StateCard
            icon="search"
            eyebrow="NO LOCAL SUGGESTIONS"
            title="Custom dish entry"
            description="No local suggestions matched your search, but you can still confirm this exact dish name above."
          />
        </View>
      ) : (
        <View style={styles.list}>
          {suggestions.map((dish) => {
            const isSelected = dish.toLowerCase() === effectiveDish.toLowerCase();
            return (
              <ListRow
                key={dish}
                title={dish}
                highlight={isSelected}
                leftIcon={isSelected ? 'check' : 'search'}
                showChevron={false}
                onPress={() => {
                  triggerHaptic('light');
                  setSelectedDish(dish);
                  setQuery(dish);
                }}
              />
            );
          })}
        </View>
      )}
    </ScreenShell>
  );
}

const styles = StyleSheet.create({
  list: {
    gap: Spacing.sm,
  },
  errStack: {
    gap: Spacing.componentGap,
  },
});
