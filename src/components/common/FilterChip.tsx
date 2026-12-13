import React from 'react';
import { Pressable, StyleProp, StyleSheet, Text, ViewStyle } from 'react-native';
import { useTheme } from '@/contexts/ThemeContext';
import { Typography } from '@/constants/typography';
import { ComponentMetrics, Radius, Spacing } from '@/constants/spacing';

export interface FilterChipProps {
  label: string;
  selected?: boolean;
  disabled?: boolean;
  onPress?: () => void;
  style?: StyleProp<ViewStyle>;
}

/**
 * Exact Figma Filter chip component (node 2:310):
 * minHeight 36, radius 50, padding 12/8, Inter 12/17 SemiBold,
 * tint/accent selected, surface/sub default, plus disabled state.
 */
export function FilterChip({
  label,
  selected = false,
  disabled = false,
  onPress,
  style,
}: FilterChipProps) {
  const { colors } = useTheme();
  const interactive = Boolean(onPress) && !disabled;

  return (
    <Pressable
      onPress={onPress}
      disabled={!interactive}
      accessibilityRole="button"
      accessibilityState={{ selected, disabled }}
      style={({ pressed }) => [
        styles.chip,
        {
          backgroundColor: disabled
            ? colors.input
            : selected
            ? colors.tint
            : colors.surface,
          opacity: disabled ? 0.55 : pressed && interactive ? 0.85 : 1,
        },
        style,
      ]}
    >
      <Text
        style={[
          Typography.chip,
          { color: disabled ? colors.muted : selected ? colors.accent : colors.sub },
        ]}
        numberOfLines={1}
      >
        {label}
      </Text>
    </Pressable>
  );
}

const styles = StyleSheet.create({
  chip: {
    minHeight: ComponentMetrics.chipMinHeight,
    paddingHorizontal: Spacing.chipPaddingX,
    paddingVertical: Spacing.chipPaddingY,
    borderRadius: Radius.chip,
    alignItems: 'center',
    justifyContent: 'center',
  },
});
