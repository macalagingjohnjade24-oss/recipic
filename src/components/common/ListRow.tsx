import React from 'react';
import { Pressable, StyleProp, StyleSheet, Text, View, ViewStyle } from 'react-native';
import { useTheme } from '@/contexts/ThemeContext';
import { Typography } from '@/constants/typography';
import { Radius } from '@/constants/spacing';
import { Icon, IconName } from '@/components/common/Icons';

interface ListRowProps {
  title: string;
  subtitle?: string;
  leftIcon?: IconName;
  leftIconColor?: string;
  rightText?: string;
  rightTextAccent?: boolean;
  showChevron?: boolean;
  highlight?: boolean;
  disabled?: boolean;
  onPress?: () => void;
  style?: StyleProp<ViewStyle>;
}

/**
 * Exact Figma surface list row (Home recent scan, Profile items, AI suggested questions, Recipe substitutions/servings/cost rows).
 */
export function ListRow({
  title,
  subtitle,
  leftIcon,
  leftIconColor,
  rightText,
  rightTextAccent = true,
  showChevron = true,
  highlight = false,
  disabled = false,
  onPress,
  style,
}: ListRowProps) {
  const { colors } = useTheme();
  const isDisabled = disabled || !onPress;

  return (
    <Pressable
      onPress={onPress}
      disabled={isDisabled}
      accessibilityRole={onPress ? 'button' : 'none'}
      accessibilityState={onPress ? { disabled: isDisabled } : undefined}
      style={({ pressed }) => [
        styles.row,
        {
          backgroundColor: highlight ? colors.tint : colors.surface,
          opacity: disabled ? 0.55 : pressed && onPress ? 0.85 : 1,
        },
        style,
      ]}
    >
      {leftIcon ? (
        <Icon name={leftIcon} size={19} color={leftIconColor ?? colors.accent} />
      ) : null}
      <View style={styles.labelCol}>
        <Text style={[Typography.rowTitle, { color: colors.ink }]}>{title}</Text>
        {subtitle ? (
          <Text style={[Typography.metaRegular, { color: colors.sub }]}>{subtitle}</Text>
        ) : null}
      </View>
      {rightText ? (
        <Text
          style={[
            Typography.rowTitle,
            { color: rightTextAccent ? colors.accent : colors.sub },
          ]}
        >
          {rightText}
        </Text>
      ) : null}
      {showChevron && onPress ? <Icon name="chev" size={16} color={colors.sub} /> : null}
    </Pressable>
  );
}

const styles = StyleSheet.create({
  row: {
    minHeight: 48,
    paddingHorizontal: 14,
    paddingVertical: 11,
    borderRadius: Radius.row,
    flexDirection: 'row',
    alignItems: 'center',
    gap: 12,
    width: '100%',
  },
  labelCol: {
    flex: 1,
    gap: 2,
  },
});
