import React from 'react';
import { StyleSheet, Text, View } from 'react-native';
import { useRouter } from 'expo-router';
import { useTheme } from '@/contexts/ThemeContext';
import { Radius } from '@/constants/spacing';
import { Typography } from '@/constants/typography';
import { ScreenShell } from '@/components/common/ScreenShell';
import { TopBar } from '@/components/common/TopBar';
import { ScreenIntro } from '@/components/common/ScreenIntro';
import { AppButton } from '@/components/buttons/AppButton';
import { Icon, IconName } from '@/components/common/Icons';

const STEPS: { badge: string; title: string; body: string; icon: IconName }[] = [
  {
    badge: '01 · SCAN',
    title: 'Take or upload a food photo',
    body: 'Take a clear photo of a dish or select one from your gallery. Natural lighting helps Recipic spot visual clues accurately.',
    icon: 'camera',
  },
  {
    badge: '02 · CONFIRM',
    title: 'Review and generate your recipe',
    body: 'Check the suggested dish, correct it manually if needed, and generate a beginner-friendly recipe with PHP cost estimates and pantry swaps.',
    icon: 'check',
  },
  {
    badge: '03 · COOK',
    title: 'Cook step by step',
    body: 'Follow Cooking Mode with built-in timers, watch YouTube tutorials, or ask the AI Cooking Assistant for help along the way.',
    icon: 'spark',
  },
];

/**
 * Exact Figma How Recipic Works screen (nodes 2:134 Light / 2:135 Dark).
 */
export default function HowItWorksScreen() {
  const { colors } = useTheme();
  const router = useRouter();

  return (
    <ScreenShell
      topBar={<TopBar variant="inner" title="How Recipic Works" />}
      bottomControls={
        <AppButton
          label="Try Scanning a Dish"
          onPress={() => router.replace('/(tabs)/scan')}
        />
      }
    >
      <ScreenIntro
        eyebrow="GET TO KNOW RECIPIC"
        title="From photo to plate"
        subtitle="Three steps to try your next home-cooked meal."
      />

      <View style={styles.list}>
        {STEPS.map((s) => (
          <View
            key={s.badge}
            style={[styles.card, { backgroundColor: colors.surface }]}
          >
            <View style={[styles.iconTile, { backgroundColor: colors.tint }]}>
              <Icon name={s.icon} size={22} color={colors.accent} />
            </View>
            <View style={styles.copy}>
              <Text style={[Typography.eyebrow, { color: colors.accent }]}>{s.badge}</Text>
              <Text style={[Typography.cardTitle, { color: colors.ink }]}>{s.title}</Text>
              <Text style={[Typography.bodySmall, { color: colors.sub }]}>{s.body}</Text>
            </View>
          </View>
        ))}
      </View>
    </ScreenShell>
  );
}

const styles = StyleSheet.create({
  list: {
    gap: 12,
  },
  card: {
    flexDirection: 'row',
    alignItems: 'flex-start',
    gap: 14,
    padding: 16,
    borderRadius: Radius.card,
  },
  iconTile: {
    width: 44,
    height: 44,
    borderRadius: 14,
    alignItems: 'center',
    justifyContent: 'center',
  },
  copy: {
    flex: 1,
    gap: 4,
  },
});
