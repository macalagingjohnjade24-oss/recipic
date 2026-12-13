import React from 'react';
import { StyleProp, StyleSheet, Text, View, ViewStyle } from 'react-native';
import { useTheme } from '@/contexts/ThemeContext';
import { Typography } from '@/constants/typography';
import { Spacing } from '@/constants/spacing';
import { RecipicLogo } from '@/components/common/RecipicLogo';

interface RecipicWordmarkProps {
  size?: 'toolbar' | 'splash';
  forceColor?: string;
}

/**
 * Official Figma "Recipic" wordmark (node 2:276 / TopBar / Splash).
 */
export function RecipicWordmark({ size = 'toolbar', forceColor }: RecipicWordmarkProps) {
  const { colors } = useTheme();
  const variant = size === 'splash' ? Typography.splashBrand : Typography.wordmark;

  return (
    <Text style={[variant, { color: forceColor ?? colors.ink }]}>
      Recipic
    </Text>
  );
}

interface BrandIdentityProps {
  logoSize?: number;
  showTagline?: boolean;
  tagline?: string;
  style?: StyleProp<ViewStyle>;
}

/**
 * Official Figma Brand Lockup (node 2:269): RecipicLogo + Recipic wordmark + optional tagline.
 */
export function BrandIdentity({
  logoSize = 32,
  showTagline = false,
  tagline = 'Discover food. Learn to cook.',
  style,
}: BrandIdentityProps) {
  const { colors } = useTheme();

  return (
    <View style={[styles.container, style]}>
      <View style={styles.lockup}>
        <RecipicLogo size={logoSize} />
        <RecipicWordmark />
      </View>
      {showTagline ? (
        <Text style={[Typography.meta, { color: colors.sub }]}>{tagline}</Text>
      ) : null}
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    gap: Spacing.xs,
  },
  lockup: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: Spacing.iconGap,
  },
});
