import React from 'react';
import {
  ActivityIndicator,
  Pressable,
  StyleProp,
  StyleSheet,
  Text,
  ViewStyle,
} from 'react-native';
import { useTheme } from '@/contexts/ThemeContext';
import { Typography } from '@/constants/typography';
import { ComponentMetrics, Radius, Spacing } from '@/constants/spacing';
import { Icon, IconName } from '@/components/common/Icons';

export type ButtonVariant =
  | 'primary'
  | 'secondary'
  | 'quiet'
  | 'outline'
  | 'text'
  | 'danger';

export interface AppButtonProps {
  label: string;
  onPress?: () => void;
  variant?: ButtonVariant;
  disabled?: boolean;
  loading?: boolean;
  icon?: IconName;
  iconPosition?: 'left' | 'right';
  style?: StyleProp<ViewStyle>;
  fullWidth?: boolean;
  forceWhiteText?: boolean;
}

/**
 * Exact Figma Button component (node 2:296) with Primary, Pressed, Secondary/Quiet,
 * Outline, Text, Disabled, Loading, and Danger states.
 */
export function AppButton({
  label,
  onPress,
  variant = 'primary',
  disabled = false,
  loading = false,
  icon,
  iconPosition = 'left',
  style,
  fullWidth = true,
  forceWhiteText = false,
}: AppButtonProps) {
  const { colors } = useTheme();
  const isDisabled = disabled || loading;

  const getBackground = (pressed: boolean) => {
    if (loading) return colors.tint;
    if (variant === 'text') return pressed ? colors.tint : 'transparent';
    if (disabled) return colors.input;
    if (variant === 'quiet' || variant === 'secondary') {
      return pressed ? colors.line : colors.surface;
    }
    if (variant === 'outline') return pressed ? colors.surface : colors.card;
    if (variant === 'danger') return pressed ? colors.accent : colors.bad;
    // Primary -> Pressed uses accent token in Figma (node 2:286)
    return pressed ? colors.accent : colors.orange;
  };

  const getTextColor = (pressed: boolean) => {
    if (loading) return colors.accent;
    if (disabled) return colors.sub;
    if (variant === 'text') return colors.accent;
    if (variant === 'quiet' || variant === 'secondary' || variant === 'outline') {
      return colors.ink;
    }
    if (variant === 'danger') return colors.paper;
    if (forceWhiteText) return colors.paper;
    return pressed ? colors.paper : colors.on;
  };

  return (
    <Pressable
      onPress={onPress}
      disabled={isDisabled}
      accessibilityRole="button"
      accessibilityLabel={label}
      accessibilityState={{ disabled: isDisabled, busy: loading }}
      style={({ pressed }) => [
        styles.base,
        variant === 'text' && styles.textVariant,
        variant === 'outline' && { borderWidth: 1, borderColor: colors.line },
        fullWidth && variant !== 'text' ? styles.fullWidth : styles.autoWidth,
        { backgroundColor: getBackground(pressed) },
        style,
      ]}
    >
      {({ pressed }) => {
        const textColor = getTextColor(pressed);
        const iconEl = loading ? (
          <ActivityIndicator size="small" color={colors.accent} />
        ) : icon ? (
          <Icon name={icon} size={17} color={textColor} />
        ) : null;

        return (
          <>
            {iconPosition === 'left' ? iconEl : null}
            <Text
              style={[Typography.button, styles.label, { color: textColor }]}
              numberOfLines={1}
              ellipsizeMode="tail"
            >
              {label}
            </Text>
            {iconPosition === 'right' && !loading ? iconEl : null}
          </>
        );
      }}
    </Pressable>
  );
}

const styles = StyleSheet.create({
  base: {
    minHeight: ComponentMetrics.buttonMinHeight,
    minWidth: 120,
    paddingHorizontal: Spacing.buttonPaddingX,
    paddingVertical: Spacing.buttonPaddingY,
    borderRadius: Radius.control,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'center',
    gap: Spacing.iconGap,
  },
  textVariant: {
    minHeight: 36,
    minWidth: 0,
    paddingHorizontal: Spacing.md,
    paddingVertical: Spacing.sm,
  },
  label: {
    flexShrink: 1,
  },
  autoWidth: {
    width: 'auto',
    minWidth: 0,
  },
  fullWidth: {
    width: '100%',
  },
});
