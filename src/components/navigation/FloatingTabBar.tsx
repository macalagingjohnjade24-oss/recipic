import React from 'react';
import { StyleSheet, View } from 'react-native';
import type { BottomTabBarProps } from 'expo-router/js-tabs';
import { useTheme } from '@/contexts/ThemeContext';
import { useApp } from '@/contexts/AppContext';
import { Radius, Spacing } from '@/constants/spacing';
import { IconName } from '@/components/common/Icons';
import { NavigationItem } from '@/components/navigation/NavigationItem';

export const PRIMARY_NAV_ITEMS: {
  routeName: 'home' | 'scan' | 'chat' | 'recipes' | 'profile';
  icon: IconName;
  labelKey: 'home' | 'scan' | 'chat' | 'recipes' | 'profile';
}[] = [
  { routeName: 'home', icon: 'home', labelKey: 'home' },
  { routeName: 'scan', icon: 'camera', labelKey: 'scan' },
  { routeName: 'chat', icon: 'chat', labelKey: 'chat' },
  { routeName: 'recipes', icon: 'book', labelKey: 'recipes' },
  { routeName: 'profile', icon: 'user', labelKey: 'profile' },
];

const TAB_CONFIG: Record<
  string,
  { icon: IconName; labelKey: 'home' | 'scan' | 'chat' | 'recipes' | 'profile' }
> = Object.fromEntries(
  PRIMARY_NAV_ITEMS.map((item) => [
    item.routeName,
    { icon: item.icon, labelKey: item.labelKey },
  ])
);

/**
 * Exact Figma floating pill bottom navigation bar (node 2:510):
 * Card container rounded-21, 1px line border, padding 5, 5 equal items;
 * selected item has tint rounded-20 icon pill & accent label.
 */
export function FloatingTabBar({
  state,
  descriptors,
  emitter,
  navigateToTab,
  insets,
}: BottomTabBarProps) {
  const { colors } = useTheme();
  const { t, triggerHaptic } = useApp();

  return (
    <View
      style={[
        styles.outer,
        {
          backgroundColor: colors.bg,
          paddingBottom: Math.max(insets.bottom, Spacing.md),
        },
      ]}
    >
      <View
        style={[
          styles.bar,
          {
            backgroundColor: colors.card,
            borderColor: colors.line,
          },
        ]}
      >
        {state.routes.map((route, index) => {
          const cfg = TAB_CONFIG[route.name];
          if (!cfg) return null;
          const isFocused = state.index === index;
          const label = t.nav[cfg.labelKey];
          const options = descriptors[route.key]?.options;

          const onPress = () => {
            triggerHaptic('light');
            const event = emitter.emit({
              type: 'tabPress',
              target: route.key,
              canPreventDefault: true,
            });
            if (!isFocused && !event.defaultPrevented) {
              navigateToTab(route.key);
            }
          };

          return (
            <NavigationItem
              key={route.key}
              icon={cfg.icon}
              label={label}
              selected={isFocused}
              accessibilityLabel={options?.tabBarAccessibilityLabel ?? label}
              onPress={onPress}
            />
          );
        })}
      </View>
    </View>
  );
}

const styles = StyleSheet.create({
  outer: {
    paddingHorizontal: Spacing.screenHorizontal,
    paddingTop: Spacing.sm,
  },
  bar: {
    flexDirection: 'row',
    alignItems: 'center',
    borderWidth: 1,
    borderRadius: Radius.navBar,
    padding: Spacing.navPadding,
    gap: Spacing.navItemGap,
  },
});
