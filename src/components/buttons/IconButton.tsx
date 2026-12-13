import React from 'react';
import { Pressable, StyleProp, StyleSheet, ViewStyle } from 'react-native';
import { useTheme } from '@/contexts/ThemeContext';
import { ComponentMetrics, Radius } from '@/constants/spacing';
import { Icon, IconName } from '@/components/common/Icons';

export interface IconButtonProps {
  icon: IconName;
  onPress?: () => void;
  accessibilityLabel: string;
  variant?: 'surface' | 'tint' | 'dark' | 'orange';
  size?: number;
  iconSize?: number;
  iconColor?: string;
  filled?: boolean;
  disabled?: boolean;
  rounded?: 'control' | 'pill';
  style?: StyleProp<ViewStyle>;
}

/**
 * Reusable Figma icon button used across TopBar (40x40 rounded-14), Camera toolbar (41x41 rounded-20),
 * and Camera controls (46x46 rounded-14).
 */
export function IconButton({
  icon,
  onPress,
  accessibilityLabel,
  variant = 'surface',
  size = ComponentMetrics.iconButtonSize,
  iconSize = 18,
  iconColor,
  filled = false,
  disabled = false,
  rounded = 'control',
  style,
}: IconButtonProps) {
  const { colors } = useTheme();

  const getBg = (pressed: boolean) => {
    if (variant === 'dark') return colors.bannerBase;
    if (variant === 'orange') return pressed ? colors.accent : colors.orange;
    if (variant === 'tint') return colors.tint;
    return pressed ? colors.line : colors.surface;
  };

  const resolvedIconColor =
    iconColor ??
    (variant === 'dark' || variant === 'orange'
      ? colors.paper
      : variant === 'tint'
      ? colors.accent
      : colors.ink);

  return (
    <Pressable
      onPress={onPress}
      disabled={disabled || !onPress}
      accessibilityRole="button"
      accessibilityLabel={accessibilityLabel}
      accessibilityState={{ disabled }}
      style={({ pressed }) => [
        styles.base,
        {
          width: size,
          height: size,
          borderRadius: rounded === 'pill' ? size / 2 : Radius.control,
          backgroundColor: getBg(pressed),
          opacity: disabled ? 0.45 : pressed ? 0.85 : 1,
        },
        style,
      ]}
    >
      <Icon name={icon} size={iconSize} color={resolvedIconColor} filled={filled} />
    </Pressable>
  );
}

const styles = StyleSheet.create({
  base: {
    alignItems: 'center',
    justifyContent: 'center',
  },
});
