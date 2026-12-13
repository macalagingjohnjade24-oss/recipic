import React, { useState } from 'react';
import { StyleSheet, Text, View } from 'react-native';
import { useLocalSearchParams, useRouter } from 'expo-router';
import { useTheme } from '@/contexts/ThemeContext';
import { useApp } from '@/contexts/AppContext';
import { useProfile } from '@/contexts/ProfileContext';
import { matchLocalImageKey, resolveRecipeImage } from '@/constants/assets';
import { Spacing } from '@/constants/spacing';
import { Typography } from '@/constants/typography';
import { generateRecipeFromDish } from '@/services/recipeService';
import { createScanId } from '@/services/foodRecognitionService';
import { ApiError } from '@/services/api';
import { findSeedRecipeByName } from '@/data/seedRecipes';
import {
  AppButton,
  CalloutCard,
  FilterChip,
  FoodImageCard,
  ListRow,
  ScreenIntro,
  ScreenShell,
  StateCard,
  TopBar,
} from '@/components';

/**
 * Exact Figma Food Identification Result screen (Section 04, nodes 2:34 Light / 2:35 Dark).
 * Displays recognized dish, qualitative match label (no invented percentage), visible ingredients,
 * alternatives, exact Figma confirmation actions, and hands off confirmed scans with stable scanId.
 */
export default function FoodResultScreen() {
  const { colors } = useTheme();
  const { profile, preferences } = useProfile();
  const {
    lastScanResult,
    setLastScanResult,
    scanHistory,
    setActiveRecipe,
    recordScan,
    attachRecipeToLatestScan,
    triggerHaptic,
  } = useApp();
  const router = useRouter();
  const params = useLocalSearchParams<{
    scanId?: string;
    dishName?: string;
    description?: string;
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

  const dishName = (
    params.dishName ||
    matchingLastScan?.dishName ||
    historicalRecord?.dishName ||
    ''
  ).trim();
  const description =
    params.description ||
    matchingLastScan?.description ||
    historicalRecord?.description ||
    'A possible match based on your food photo. Confirm the dish to generate a full step-by-step recipe.';
  const imageUri =
    params.imageUri || matchingLastScan?.imageUri || historicalRecord?.imageUri || null;
  const category =
    matchingLastScan?.category || historicalRecord?.category || 'Filipino Ulam';
  const confidenceLabel =
    matchingLastScan?.confidenceLabel ||
    (historicalRecord?.source === 'manual' ? 'Confirmed by you' : 'Possible match');
  const visibleIngredients =
    matchingLastScan?.visibleIngredients || historicalRecord?.visibleIngredients || [];
  const alternatives = matchingLastScan?.alternatives || [];
  const alternativeNames = matchingLastScan?.alternativeNames || [];
  const uncertaintyNote = matchingLastScan?.uncertaintyNote || '';
  const initialScanId = params.scanId || matchingLastScan?.scanId || null;

  const [generating, setGenerating] = useState(false);
  const [genError, setGenError] = useState<string | null>(null);

  if (!dishName) {
    return (
      <ScreenShell
        topBar={<TopBar variant="inner" title="Scan result" />}
        bottomControls={
          <AppButton label="Scan Food" onPress={() => router.replace('/(tabs)/scan')} />
        }
      >
        <StateCard
          icon="scan"
          eyebrow="NO ACTIVE SCAN"
          title="No scan result found"
          description="Take or upload a food photo to identify a dish."
        />
      </ScreenShell>
    );
  }

  const handleConfirmDish = async (chosenName: string, source: 'ai' | 'manual' = 'ai') => {
    if (generating) return;
    setGenerating(true);
    setGenError(null);
    triggerHaptic('light');

    const stableScanId = initialScanId || createScanId();

    // Reuse an already-generated recipe for this scanId + dishName if retrying
    const existingScan = scanHistory.find(
      (h) =>
        h.id === stableScanId &&
        h.recipeData &&
        h.recipeData.dishName.toLowerCase() === chosenName.toLowerCase()
    );
    if (existingScan?.recipeData) {
      setActiveRecipe(existingScan.recipeData);
      setGenerating(false);
      router.push({ pathname: '/recipe/[id]', params: { id: existingScan.recipeData.id } });
      return;
    }

    // Persist confirmed scan record to SQLite using stable scanId (no duplicates on retry)
    await recordScan({
      id: stableScanId,
      dishName: chosenName,
      description,
      category,
      visibleIngredients,
      source,
      confirmed: true,
      imageUri,
    });

    if (matchingLastScan) {
      setLastScanResult({
        ...matchingLastScan,
        scanId: stableScanId,
        dishName: chosenName,
        source,
        confirmed: true,
      });
    }

    try {
      const recipe = await generateRecipeFromDish({
        dishName: chosenName,
        recognitionDescription: description,
        scanId: stableScanId,
        servings: preferences.defaultServings || 4,
        cookingExperience: profile.cookingExperience,
        dietaryPreferences: preferences.dietaryPreferences,
        allergies: preferences.allergies,
        language: preferences.language,
        visibleIngredients,
        imageUri: imageUri || undefined,
      });

      await attachRecipeToLatestScan(chosenName, recipe, stableScanId);
      setActiveRecipe(recipe);
      triggerHaptic('success');
      router.push({ pathname: '/recipe/[id]', params: { id: recipe.id } });
    } catch (err) {
      const msg =
        err instanceof ApiError
          ? err.message
          : 'Could not generate a recipe right now. Your confirmed scan is saved in Scan History.';
      setGenError(msg);
      triggerHaptic('error');
    } finally {
      setGenerating(false);
    }
  };

  const localSeedMatch = findSeedRecipeByName(dishName);

  return (
    <ScreenShell
      topBar={
        <TopBar
          variant="inner"
          title="Scan result"
          rightIcon="more"
          rightAccessibilityLabel="Scan troubleshooting"
          onRightPress={() =>
            router.push({
              pathname: '/food/error',
              params: { kind: 'troubleshooting' },
            })
          }
        />
      }
    >
      <FoodImageCard
        source={resolveRecipeImage(imageUri, matchLocalImageKey(dishName))}
        height={236}
      />

      <ScreenIntro
        eyebrow={`${confidenceLabel.toUpperCase()}  /  ${category.toUpperCase()}`}
        title={dishName}
        subtitle={description}
      />

      {alternativeNames.length > 0 ? (
        <Text style={[Typography.meta, { color: colors.sub }]}>
          Also known as: {alternativeNames.join(', ')}
        </Text>
      ) : null}

      {uncertaintyNote ? (
        <CalloutCard
          icon="alert"
          title="Please confirm the match"
          description={uncertaintyNote}
        />
      ) : null}

      {visibleIngredients.length > 0 ? (
        <View style={styles.chipWrap}>
          {visibleIngredients.map((ing) => (
            <FilterChip key={ing} label={ing} />
          ))}
        </View>
      ) : null}

      <Text style={[Typography.sectionTitle, { color: colors.ink }]}>
        Is this the correct dish?
      </Text>

      <View style={styles.actions}>
        <AppButton
          label={generating ? 'Generating Recipe…' : "Yes, That's Correct"}
          loading={generating}
          onPress={() =>
            handleConfirmDish(
              dishName,
              matchingLastScan?.source || historicalRecord?.source || 'ai'
            )
          }
        />
        <AppButton
          label="Choose Another Dish"
          variant="quiet"
          disabled={generating}
          onPress={() =>
            router.push({
              pathname: '/food/correct',
              params: {
                scanId: initialScanId || '',
                dishName,
                imageUri: imageUri || '',
              },
            })
          }
        />
      </View>

      {generating ? (
        <CalloutCard
          icon="spark"
          title="Preparing your recipe..."
          description={`Creating beginner-friendly steps, ingredients, and tips for ${dishName}.`}
        />
      ) : null}

      {genError ? (
        <View style={styles.errorStack}>
          <CalloutCard icon="alert" title="Recipe generation failed" description={genError} />
          {localSeedMatch ? (
            <AppButton
              label={`Open Offline ${localSeedMatch.dishName} Recipe`}
              variant="quiet"
              onPress={() => {
                setActiveRecipe(localSeedMatch);
                router.push({ pathname: '/recipe/[id]', params: { id: localSeedMatch.id } });
              }}
            />
          ) : null}
        </View>
      ) : null}

      <ListRow
        leftIcon="spark"
        title="Not Sure"
        subtitle="See other possibilities or enter the dish name"
        onPress={() =>
          router.push({
            pathname: '/food/correct',
            params: {
              scanId: initialScanId || '',
              dishName,
              imageUri: imageUri || '',
            },
          })
        }
      />

      {alternatives.length > 0 ? (
        <View style={styles.altSection}>
          <Text style={[Typography.sectionTitle, { color: colors.ink }]}>
            Other possibilities
          </Text>
          {alternatives.map((alt) => (
            <ListRow
              key={alt.dishName}
              leftIcon="book"
              title={alt.dishName}
              subtitle={alt.reason || 'Tap to confirm this dish instead'}
              onPress={() => handleConfirmDish(alt.dishName, 'manual')}
            />
          ))}
        </View>
      ) : null}

      <ListRow
        leftIcon="play"
        title="Find Cooking Videos"
        subtitle={`Search YouTube tutorials for ${dishName}`}
        onPress={() =>
          router.push({
            pathname: '/videos',
            params: { dish: dishName },
          })
        }
      />
    </ScreenShell>
  );
}

const styles = StyleSheet.create({
  chipWrap: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    gap: Spacing.sm,
  },
  actions: {
    gap: Spacing.componentGap,
  },
  errorStack: {
    gap: Spacing.componentGap,
  },
  altSection: {
    gap: Spacing.componentGap,
  },
});
