import React from 'react';
import { Text, TextProps } from 'react-native';
import { useTheme } from '@/contexts/ThemeContext';
import { ThemeColors } from '@/constants/colors';
import { Typography, TypographyVariant } from '@/constants/typography';

export interface AppTextProps extends TextProps {
  variant?: TypographyVariant;
  color?: keyof ThemeColors;
}

/**
 * Typed text primitive bound to the official Recipic Inter typography scale and theme color tokens.
 */
export function AppText({
  variant = 'body',
  color = 'ink',
  style,
  ...rest
}: AppTextProps) {
  const { colors } = useTheme();
  return <Text style={[Typography[variant], { color: colors[color] }, style]} {...rest} />;
}
