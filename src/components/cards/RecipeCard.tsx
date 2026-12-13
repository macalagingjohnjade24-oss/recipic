import React, { useEffect, useState } from 'react';
import { Image, Pressable, StyleProp, StyleSheet, Text, View, ViewStyle } from 'react-native';
import { useTheme } from '@/contexts/ThemeContext';
import { Typography } from '@/constants/typography';
import { Radius } from '@/constants/spacing';
import { hasDisplayableRecipeImage, resolveRecipeDisplayImage } from '@/constants/assets';
import { Recipe } from '@/types';
import { formatPHP } from '@/utils/formatting';
import { Icon } from '@/components/common/Icons';

interface RecipeCardProps {
  recipe: Recipe;
  onPress: () => void;
  onRemove?: () => void;
  style?: StyleProp<ViewStyle>;
  imageHeight?: number;
}

/**
 * Exact Figma Recipe card (Home carousel & My Recipes grid):
 * bg: card, 1px line border, rounded-20, p-10, gap-9, rounded-13 photo, 16px bold title, 12px medium metadata.
 */
export function RecipeCard({
  recipe,
  onPress,
  onRemove,
  style,
  imageHeight = 96,
}: RecipeCardProps) {
  const { colors } = useTheme();
  const [imgFailed, setImgFailed] = useState(false);

  useEffect(() => {
    setImgFailed(false);
  }, [recipe.imageUri, recipe.id]);

  const showPhoto = hasDisplayableRecipeImage(recipe, imgFailed);
  const totalMinutes = recipe.preparationTime + recipe.cookingTime;
  const meta = `${totalMinutes} min  ·  ${recipe.difficulty}  ·  ${formatPHP(recipe.estimatedCostPHP)} est.`;

  return (
    <Pressable
      onPress={onPress}
      accessibilityRole="button"
      accessibilityLabel={recipe.dishName}
      style={({ pressed }) => [
        styles.card,
        {
          backgroundColor: colors.card,
          borderColor: colors.line,
          opacity: pressed ? 0.88 : 1,
        },
        style,
      ]}
    >
      <View style={[styles.imageWrap, { height: imageHeight, backgroundColor: colors.surface }]}>
        {showPhoto ? (
          <Image
            source={resolveRecipeDisplayImage(recipe, imgFailed)}
            style={styles.image}
            resizeMode="cover"
            onError={() => setImgFailed(true)}
          />
        ) : (
          <View style={styles.placeholder}>
            <Icon name="image" size={20} color={colors.sub} />
          </View>
        )}
        {onRemove ? (
          <Pressable
            onPress={(e) => {
              e.stopPropagation();
              onRemove();
            }}
            accessibilityRole="button"
            accessibilityLabel={`Remove ${recipe.dishName}`}
            style={[styles.removeBtn, { backgroundColor: colors.card }]}
          >
            <Icon name="close" size={14} color={colors.bad} />
          </Pressable>
        ) : null}
      </View>
      <Text style={[Typography.cardTitle, { color: colors.ink }]} numberOfLines={2}>
        {recipe.dishName}
      </Text>
      <Text style={[Typography.meta, { color: colors.sub }]} numberOfLines={2}>
        {meta}
      </Text>
    </Pressable>
  );
}

const styles = StyleSheet.create({
  card: {
    borderWidth: 1,
    borderRadius: Radius.card,
    padding: 10,
    gap: 8,
  },
  imageWrap: {
    width: '100%',
    borderRadius: Radius.thumb,
    overflow: 'hidden',
    position: 'relative',
  },
  image: {
    width: '100%',
    height: '100%',
  },
  placeholder: {
    width: '100%',
    height: '100%',
    alignItems: 'center',
    justifyContent: 'center',
  },
  removeBtn: {
    position: 'absolute',
    top: 6,
    right: 6,
    width: 26,
    height: 26,
    borderRadius: 13,
    alignItems: 'center',
    justifyContent: 'center',
  },
});
