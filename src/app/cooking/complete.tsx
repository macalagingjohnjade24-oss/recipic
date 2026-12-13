import React, { useState } from 'react';
import { Image, StyleSheet, View } from 'react-native';
import { useRouter } from 'expo-router';
import { useTheme } from '@/contexts/ThemeContext';
import { useApp } from '@/contexts/AppContext';
import {
  hasDisplayableRecipeImage,
  resolveRecipeDisplayImage,
} from '@/constants/assets';
import { SEED_RECIPES } from '@/data/seedRecipes';
import { Radius, Spacing } from '@/constants/spacing';
import {
  AppButton,
  Icon,
  ImageAttributionNote,
  RecipeImagePlaceholder,
  ScreenIntro,
  ScreenShell,
  TopBar,
} from '@/components';

/**
 * Exact Figma Cooking Completed screen (Section 06, nodes 2:60 Light / 2:61 Dark).
 */
export default function CookingCompletedScreen() {
  const { colors } = useTheme();
  const { activeRecipe, setCookingStepIndex, resetCookingTimer, triggerHaptic } = useApp();
  const router = useRouter();
  const [photoError, setPhotoError] = useState(false);

  const recipe = activeRecipe || SEED_RECIPES[0];
  const totalSteps = Math.max(1, recipe.instructions.length);

  const showPhoto = hasDisplayableRecipeImage(recipe, photoError);
  const photoSource = resolveRecipeDisplayImage(recipe, photoError);

  return (
    <ScreenShell
      topBar={<TopBar variant="inner" title="Cooking complete" />}
      bottomControls={
        <>
          <AppButton
            label="Back to Recipe"
            onPress={() => {
              triggerHaptic('light');
              setCookingStepIndex(0);
              resetCookingTimer();
              router.replace({ pathname: '/recipe/[id]', params: { id: recipe.id } });
            }}
          />
          <AppButton
            label="Return Home"
            variant="quiet"
            onPress={() => {
              triggerHaptic('light');
              setCookingStepIndex(0);
              resetCookingTimer();
              router.replace('/(tabs)/home');
            }}
          />
        </>
      }
    >
      {showPhoto ? (
        <View style={styles.photoBlock}>
          <Image
            source={photoSource}
            style={styles.photo}
            resizeMode="cover"
            onError={() => setPhotoError(true)}
          />
          {recipe.imageAttribution && !photoError ? (
            <ImageAttributionNote attribution={recipe.imageAttribution} />
          ) : null}
        </View>
      ) : (
        <RecipeImagePlaceholder height={286} borderRadius={Radius.card} />
      )}

      <View style={[styles.checkBadge, { backgroundColor: colors.tint }]}>
        <Icon name="check" size={32} color={colors.accent} />
      </View>

      <ScreenIntro
        eyebrow={`${totalSteps} OF ${totalSteps} STEPS COMPLETE`}
        title="Great job! You've finished cooking."
        subtitle={`${recipe.dishName} is ready to enjoy.`}
      />
    </ScreenShell>
  );
}

const styles = StyleSheet.create({
  photoBlock: {
    gap: Spacing.xs,
  },
  photo: {
    width: '100%',
    height: 286,
    borderRadius: Radius.card,
  },
  checkBadge: {
    alignSelf: 'flex-start',
    padding: 16,
    borderRadius: Radius.iconTile,
  },
});
