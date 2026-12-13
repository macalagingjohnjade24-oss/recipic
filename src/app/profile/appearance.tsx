import React from 'react';
import { Pressable, StyleSheet, Text, View } from 'react-native';
import { useRouter } from 'expo-router';
import { useTheme } from '@/contexts/ThemeContext';
import { useApp } from '@/contexts/AppContext';
import { AppearanceMode } from '@/types';
import { darkColors, lightColors } from '@/constants/colors';
import { Radius } from '@/constants/spacing';
import { Typography } from '@/constants/typography';
import { ScreenShell } from '@/components/common/ScreenShell';
import { TopBar } from '@/components/common/TopBar';
import { ScreenIntro } from '@/components/common/ScreenIntro';
import { CalloutCard } from '@/components/common/CalloutCard';
import { AppButton } from '@/components/buttons/AppButton';
import { Icon, IconName } from '@/components/common/Icons';

const MODES: {
  mode: AppearanceMode;
  title: string;
  subtitle: string;
  icon: IconName;
  preview: 'light' | 'dark' | 'system';
}[] = [
  {
    mode: 'light',
    title: 'Light Mode',
    subtitle: 'Bright surfaces and orange accents',
    icon: 'check',
    preview: 'light',
  },
  {
    mode: 'dark',
    title: 'Dark Mode',
    subtitle: 'Dim surfaces and warm highlights',
    icon: 'moon',
    preview: 'dark',
  },
  {
    mode: 'system',
    title: 'System Default',
    subtitle: 'Follow your Android device setting',
    icon: 'settings',
    preview: 'system',
  },
];

/**
 * Exact Figma Appearance screen (nodes 2:122 Light / 2:123 Dark) with mini UI preview tiles.
 */
export default function AppearanceScreen() {
  const { colors, isDark, mode } = useTheme();
  const { updatePreferences, triggerHaptic } = useApp();
  const router = useRouter();

  const handleSelect = async (next: AppearanceMode) => {
    triggerHaptic('light');
    await updatePreferences({ theme: next });
  };

  return (
    <ScreenShell
      topBar={<TopBar variant="inner" title="Appearance" />}
      bottomControls={<AppButton label="Back to Profile" onPress={() => router.back()} />}
    >
      <ScreenIntro
        eyebrow="APP SETTINGS"
        title="Make it yours"
        subtitle="Choose the appearance that works best in your kitchen."
      />

      <View style={styles.list}>
        {MODES.map((item) => {
          const isSelected = mode === item.mode;
          const swatchPalette =
            item.preview === 'dark' || (item.preview === 'system' && isDark)
              ? darkColors
              : lightColors;
          const tileBg = swatchPalette.surface === darkColors.surface ? darkColors.surface : lightColors.bg;
          const barColor = swatchPalette.line;
          const lineColor = swatchPalette.muted;

          return (
            <Pressable
              key={item.mode}
              onPress={() => handleSelect(item.mode)}
              accessibilityRole="radio"
              accessibilityState={{ selected: isSelected }}
              style={[
                styles.optionCard,
                { backgroundColor: isSelected ? colors.tint : colors.surface },
              ]}
            >
              {/* Exact Figma mini UI preview swatch */}
              <View style={[styles.previewTile, { backgroundColor: tileBg }]}>
                <View style={[styles.previewNav, { backgroundColor: barColor }]} />
                <View
                  style={[styles.previewOrange, { backgroundColor: swatchPalette.orange }]}
                />
                <View style={[styles.previewLine, { backgroundColor: lineColor }]} />
              </View>

              <View style={styles.optionCopy}>
                <Text style={[Typography.cardTitle, { color: colors.ink }]}>
                  {item.title}
                </Text>
                <Text style={[Typography.metaRegular, { color: colors.sub }]}>
                  {item.subtitle}
                </Text>
              </View>

              <Icon
                name={isSelected ? 'check' : item.icon}
                size={19}
                color={colors.accent}
              />
            </Pressable>
          );
        })}
      </View>

      <CalloutCard
        icon="spark"
        title="Preview your selection"
        description="Your chosen appearance carries across the entire app and is remembered next time you open Recipic."
      />
    </ScreenShell>
  );
}

const styles = StyleSheet.create({
  list: {
    gap: 12,
  },
  optionCard: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 14,
    padding: 14,
    borderRadius: Radius.card,
  },
  previewTile: {
    width: 66,
    height: 48,
    borderRadius: 11,
    padding: 7,
    justifyContent: 'space-between',
  },
  previewNav: {
    height: 6,
    width: '92%',
    borderRadius: 3,
  },
  previewOrange: {
    height: 11,
    width: '58%',
    borderRadius: 4,
  },
  previewLine: {
    height: 5,
    width: '78%',
    borderRadius: 3,
  },
  optionCopy: {
    flex: 1,
    gap: 3,
  },
});
