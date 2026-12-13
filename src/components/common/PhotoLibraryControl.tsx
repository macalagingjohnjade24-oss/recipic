import React from 'react';
import { Pressable, StyleProp, StyleSheet, ViewStyle } from 'react-native';
import { useTheme } from '@/contexts/ThemeContext';
import { ComponentMetrics, Radius } from '@/constants/spacing';
import { Icon } from '@/components/common/Icons';

export interface PhotoLibraryControlProps {
  onPress: () => void;
  disabled?: boolean;
  accessibilityLabel?: string;
  style?: StyleProp<ViewStyle>;
}

/**
 * Exact Figma Camera Gallery control (node 2:2350):
 * 46x46 surface rounded-14 button with 22px image icon.
 */
export function PhotoLibraryControl({
  onPress,
  disabled = false,
  accessibilityLabel = 'Choose photo from gallery',
  style,
}: PhotoLibraryControlProps) {
  const { colors } = useTheme();

  return (
    <Pressable
      onPress={onPress}
      disabled={disabled}
      accessibilityRole="button"
      accessibilityLabel={accessibilityLabel}
      accessibilityState={{ disabled }}
      style={({ pressed }) => [
        styles.button,
        {
          backgroundColor: pressed ? colors.line : colors.surface,
          opacity: disabled ? 0.45 : 1,
        },
        style,
      ]}
    >
      <Icon name="image" size={22} color={colors.ink} />
    </Pressable>
  );
}

const styles = StyleSheet.create({
  button: {
    width: ComponentMetrics.cameraControlSize,
    height: ComponentMetrics.cameraControlSize,
    borderRadius: Radius.control,
    padding: 12,
    alignItems: 'center',
    justifyContent: 'center',
  },
});
