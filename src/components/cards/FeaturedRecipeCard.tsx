import React from 'react';
import { Image, Pressable, StyleProp, StyleSheet, Text, ViewStyle } from 'react-native';
import { useTheme } from '@/contexts/ThemeContext';
import { Typography } from '@/constants/typography';
import { Radius, Spacing } from '@/constants/spacing';
import { resolveRecipeDisplayImage } from '@/constants/assets';
import { Recipe } from '@/types';

export interface FeaturedRecipeCardProps {
  recipe: Recipe;
  onPress: () => void;
  actionText?: string;
  style?: StyleProp<ViewStyle>;
}

/**
 * Exact Figma Featured Recipe card on Home Dashboard (node 2:496):
 * bg: card, 1px line border, rounded-20, padding 10, gap 9,
 * inset 178px photo (rounded-13), 16/22 bold title, 12/17 medium meta ("40 min · View Recipe"),
 * 13/18 regular description.
 */
export function FeaturedRecipeCard({
  recipe,
  onPress,
  actionText = 'View Recipe',
  style,
}: FeaturedRecipeCardProps) {
  const { colors } = useTheme();
  const totalMinutes = recipe.preparationTime + recipe.cookingTime;

  return (
    <Pressable
      onPress={onPress}
      accessibilityRole="button"
      accessibilityLabel={`Featured recipe: ${recipe.dishName}`}
      style={({ pressed }) => [
        styles.card,
        {
          backgroundColor: colors.card,
          borderColor: colors.line,
          opacity: pressed ? 0.9 : 1,
        },
        style,
      ]}
    >
      <Image
        source={resolveRecipeDisplayImage(recipe)}
        style={styles.image}
        resizeMode="cover"
      />
      <Text style={[Typography.cardTitle, { color: colors.ink }]} numberOfLines={2}>
        {recipe.dishName}
      </Text>
      <Text style={[Typography.meta, { color: colors.sub }]} numberOfLines={1}>
        {`${totalMinutes} min  ·  ${actionText}`}
      </Text>
      <Text style={[Typography.hint, { color: colors.sub }]} numberOfLines={2}>
        {recipe.description}
      </Text>
    </Pressable>
  );
}

const styles = StyleSheet.create({
  card: {
    width: '100%',
    borderWidth: 1,
    borderRadius: Radius.card,
    padding: Spacing.recipeCardPadding,
    gap: 9,
  },
  image: {
    width: '100%',
    height: 178,
    borderRadius: Radius.thumb,
  },
});
