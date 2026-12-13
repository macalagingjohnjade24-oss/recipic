import React from 'react';
import { ActivityIndicator, StyleProp, StyleSheet, Text, View, ViewStyle } from 'react-native';
import { useTheme } from '@/contexts/ThemeContext';
import { Typography } from '@/constants/typography';
import { Radius } from '@/constants/spacing';
import { Icon, IconName } from '@/components/common/Icons';

interface StateCardProps {
  icon?: IconName;
  loading?: boolean;
  eyebrow: string;
  title: string;
  description: string;
  style?: StyleProp<ViewStyle>;
  children?: React.ReactNode;
}

/**
 * Exact Figma surface feedback card (Analyzing Food, Setup Complete, Non-Food, Empty States, Error States):
 * bg: surface, rounded-24, p-23, gap-13, tint rounded-20 badge with 34px icon.
 */
export function StateCard({
  icon = 'spark',
  loading = false,
  eyebrow,
  title,
  description,
  style,
  children,
}: StateCardProps) {
  const { colors } = useTheme();

  return (
    <View style={[styles.card, { backgroundColor: colors.surface }, style]}>
      <View style={[styles.badge, { backgroundColor: colors.tint }]}>
        {loading ? (
          <ActivityIndicator size="large" color={colors.orange} />
        ) : (
          <Icon name={icon} size={32} color={colors.accent} />
        )}
      </View>
      <View style={styles.copy}>
        <Text style={[Typography.eyebrow, { color: colors.accent }]}>{eyebrow}</Text>
        <Text style={[Typography.display, { color: colors.ink }]}>{title}</Text>
        <Text style={[Typography.body, { color: colors.sub }]}>{description}</Text>
      </View>
      {children}
    </View>
  );
}

const styles = StyleSheet.create({
  card: {
    width: '100%',
    padding: 23,
    borderRadius: Radius.feature,
    gap: 13,
  },
  badge: {
    alignSelf: 'flex-start',
    padding: 15,
    borderRadius: Radius.card,
  },
  copy: {
    width: '100%',
    gap: 7,
  },
});
