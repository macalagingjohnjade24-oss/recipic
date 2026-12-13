import React from 'react';
import { StyleProp, StyleSheet, Text, View, ViewStyle } from 'react-native';
import { useTheme } from '@/contexts/ThemeContext';
import { Typography } from '@/constants/typography';
import { Spacing } from '@/constants/spacing';

export interface PreferenceGroupProps {
  title: string;
  description?: string;
  children: React.ReactNode;
  style?: StyleProp<ViewStyle>;
}

/**
 * Reusable grouped preference section container used in Profile and Setup screens
 * (Figma Section 01 preference groups & Section 10 Profile).
 */
export function PreferenceGroup({
  title,
  description,
  children,
  style,
}: PreferenceGroupProps) {
  const { colors } = useTheme();

  return (
    <View style={[styles.group, style]}>
      <View style={styles.header}>
        <Text style={[Typography.sectionTitle, { color: colors.ink }]}>{title}</Text>
        {description ? (
          <Text style={[Typography.hint, { color: colors.sub }]}>{description}</Text>
        ) : null}
      </View>
      <View style={styles.items}>{children}</View>
    </View>
  );
}

const styles = StyleSheet.create({
  group: {
    width: '100%',
    gap: Spacing.componentGap,
  },
  header: {
    gap: Spacing.xs,
  },
  items: {
    width: '100%',
    gap: Spacing.sm,
  },
});
