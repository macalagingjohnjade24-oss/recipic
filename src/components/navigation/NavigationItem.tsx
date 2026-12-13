import React from 'react';
import { Pressable, StyleSheet, Text, View } from 'react-native';
import { useTheme } from '@/contexts/ThemeContext';
import { Typography } from '@/constants/typography';
import { ComponentMetrics, Radius, Spacing } from '@/constants/spacing';
import { Icon, IconName } from '@/components/common/Icons';

export interface NavigationItemProps {
  icon: IconName;
  label: string;
  selected: boolean;
  onPress?: () => void;
  accessibilityLabel?: string;
}

/**
 * Exact Figma Navigation item component (node 2:366):
 * minHeight 52, 19px icon inside rounded-20 active tint pill (padding 13/4),
 * 10px SemiBold label, active accent / inactive sub.
 */
export function NavigationItem({
  icon,
  label,
  selected,
  onPress,
  accessibilityLabel,
}: NavigationItemProps) {
  const { colors } = useTheme();
  const fgColor = selected ? colors.accent : colors.sub;

  return (
    <Pressable
      accessibilityRole="tab"
      accessibilityState={{ selected }}
      accessibilityLabel={accessibilityLabel ?? label}
      onPress={onPress}
      disabled={!onPress}
      style={({ pressed }) => [
        styles.item,
        pressed && onPress ? styles.pressed : null,
      ]}
    >
      <View
        style={[
          styles.iconPill,
          selected ? { backgroundColor: colors.tint } : null,
        ]}
      >
        <Icon name={icon} size={ComponentMetrics.navIconSize} color={fgColor} />
      </View>
      <Text style={[Typography.navLabel, { color: fgColor }]} numberOfLines={1}>
        {label}
      </Text>
    </Pressable>
  );
}

const styles = StyleSheet.create({
  item: {
    flex: 1,
    minHeight: ComponentMetrics.navItemMinHeight,
    paddingVertical: Spacing.xs,
    paddingHorizontal: 2,
    borderRadius: Radius.item,
    alignItems: 'center',
    justifyContent: 'center',
    gap: Spacing.navItemGap,
  },
  pressed: {
    opacity: 0.8,
  },
  iconPill: {
    paddingHorizontal: Spacing.navPillPaddingX,
    paddingVertical: Spacing.navPillPaddingY,
    borderRadius: Radius.navPill,
    alignItems: 'center',
    justifyContent: 'center',
  },
});
