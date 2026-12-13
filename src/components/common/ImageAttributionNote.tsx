import React from 'react';
import { ActivityIndicator, Pressable, StyleProp, StyleSheet, Text, View, ViewStyle } from 'react-native';
import { useTheme } from '@/contexts/ThemeContext';
import { Radius, Spacing } from '@/constants/spacing';
import { Typography } from '@/constants/typography';
import { RecipeImageMetadata } from '@/types';
import { openImageSourceUrl } from '@/services/imageSearchService';
import { Icon } from '@/components/common/Icons';

/**
 * Unobtrusive Figma-aligned source/photographer/license attribution credit.
 * Tapping opens the verified Pixabay or Wikimedia Commons source page externally.
 */
export function ImageAttributionNote({
  attribution,
  style,
}: {
  attribution?: RecipeImageMetadata | null;
  style?: StyleProp<ViewStyle>;
}) {
  const { colors } = useTheme();
  if (!attribution) return null;

  return (
    <View style={[styles.creditRow, style]}>
      <Pressable
        onPress={() => {
          openImageSourceUrl(attribution.sourceUrl).catch(() => {});
        }}
        accessibilityRole="link"
        accessibilityLabel={`${attribution.attribution}. Open source page`}
        hitSlop={6}
        style={({ pressed }) => ({ opacity: pressed ? 0.65 : 1, flexShrink: 1 })}
      >
        <Text style={[Typography.metaRegular, { color: colors.sub }]} numberOfLines={2}>
          {attribution.attribution}
          {' · '}
          <Text style={[Typography.meta, { color: colors.accent }]}>Source</Text>
        </Text>
      </Pressable>
      {attribution.licenseUrl ? (
        <Pressable
          onPress={() => {
            openImageSourceUrl(attribution.licenseUrl!).catch(() => {});
          }}
          accessibilityRole="link"
          accessibilityLabel={`View ${attribution.license || 'image'} license`}
          hitSlop={6}
          style={({ pressed }) => ({ opacity: pressed ? 0.65 : 1 })}
        >
          <Text style={[Typography.meta, { color: colors.accent }]}>License</Text>
        </Pressable>
      ) : null}
    </View>
  );
}

/**
 * Neutral Figma-aligned placeholder used when an AI-recommended dish photo is
 * loading asynchronously or when no verified online dish photograph is available.
 * Never displays an unrelated local food dish photo.
 */
export function RecipeImagePlaceholder({
  loading = false,
  height = 132,
  borderRadius = 0,
  label,
}: {
  loading?: boolean;
  height?: number;
  borderRadius?: number;
  label?: string;
}) {
  const { colors } = useTheme();

  return (
    <View
      accessible
      accessibilityLabel={
        loading ? 'Searching for dish photo' : label || 'No verified dish photo available'
      }
      style={[
        styles.placeholder,
        {
          height,
          borderRadius,
          backgroundColor: colors.surface,
        },
      ]}
    >
      {loading ? (
        <ActivityIndicator size="small" color={colors.orange} />
      ) : (
        <View style={[styles.iconWrap, { backgroundColor: colors.tint }]}>
          <Icon name="image" size={22} color={colors.accent} />
        </View>
      )}
      <Text style={[Typography.metaRegular, { color: colors.sub }]} numberOfLines={1}>
        {loading ? 'Finding dish photo…' : label || 'No verified dish photo available'}
      </Text>
    </View>
  );
}

const styles = StyleSheet.create({
  creditRow: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    flexWrap: 'wrap',
    gap: Spacing.sm,
  },
  placeholder: {
    width: '100%',
    alignItems: 'center',
    justifyContent: 'center',
    gap: Spacing.sm,
    paddingHorizontal: Spacing.base,
  },
  iconWrap: {
    width: 40,
    height: 40,
    borderRadius: Radius.item,
    alignItems: 'center',
    justifyContent: 'center',
  },
});
