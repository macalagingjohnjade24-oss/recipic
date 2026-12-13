import React from 'react';
import { StyleProp, StyleSheet, Text, View, ViewStyle } from 'react-native';
import { useTheme } from '@/contexts/ThemeContext';
import { Typography } from '@/constants/typography';

interface ScreenIntroProps {
  eyebrow?: string;
  title: string;
  subtitle?: string;
  style?: StyleProp<ViewStyle>;
}

/**
 * Exact Figma Screen introduction block (gap 7: Eyebrow 11px Bold accent, Title 32px Bold ink, Subtitle 15px sub).
 */
export function ScreenIntro({ eyebrow, title, subtitle, style }: ScreenIntroProps) {
  const { colors } = useTheme();

  return (
    <View style={[styles.container, style]}>
      {eyebrow ? (
        <Text style={[Typography.eyebrow, { color: colors.accent }]}>{eyebrow}</Text>
      ) : null}
      <Text style={[Typography.display, { color: colors.ink }]}>{title}</Text>
      {subtitle ? (
        <Text style={[Typography.body, { color: colors.sub }]}>{subtitle}</Text>
      ) : null}
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    width: '100%',
    gap: 7,
  },
});
