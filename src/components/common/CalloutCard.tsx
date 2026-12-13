import React from 'react';
import { StyleProp, StyleSheet, Text, View, ViewStyle } from 'react-native';
import { useTheme } from '@/contexts/ThemeContext';
import { Typography } from '@/constants/typography';
import { Radius } from '@/constants/spacing';
import { Icon, IconName } from '@/components/common/Icons';

interface CalloutCardProps {
  icon: IconName;
  title: string;
  description: string;
  tone?: 'tint' | 'surface';
  style?: StyleProp<ViewStyle>;
}

/**
 * Exact Figma warm tint callout banner (Scan tip, Allergens notice, Cooking step timing, Appearance preview).
 */
export function CalloutCard({
  icon,
  title,
  description,
  tone = 'tint',
  style,
}: CalloutCardProps) {
  const { colors } = useTheme();

  return (
    <View
      style={[
        styles.card,
        { backgroundColor: tone === 'tint' ? colors.tint : colors.surface },
        style,
      ]}
    >
      <Icon name={icon} size={21} color={colors.accent} />
      <View style={styles.copy}>
        <Text style={[Typography.calloutTitle, { color: colors.ink }]}>{title}</Text>
        <Text style={[Typography.hint, { color: colors.sub }]}>{description}</Text>
      </View>
    </View>
  );
}

const styles = StyleSheet.create({
  card: {
    width: '100%',
    padding: 14,
    borderRadius: Radius.callout,
    flexDirection: 'row',
    alignItems: 'center',
    gap: 12,
  },
  copy: {
    flex: 1,
    gap: 4,
  },
});
