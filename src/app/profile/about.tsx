import React from 'react';
import { StyleSheet, Text, View } from 'react-native';
import { useRouter } from 'expo-router';
import { useTheme } from '@/contexts/ThemeContext';
import { AppConfig } from '@/constants/config';
import { Radius } from '@/constants/spacing';
import { Typography } from '@/constants/typography';
import { ScreenShell } from '@/components/common/ScreenShell';
import { TopBar } from '@/components/common/TopBar';
import { ScreenIntro } from '@/components/common/ScreenIntro';
import { RecipicLogo } from '@/components/common/RecipicLogo';
import { ListRow } from '@/components/common/ListRow';

/**
 * Exact Figma About Recipic screen (nodes 2:124 Light / 2:125 Dark).
 */
export default function AboutScreen() {
  const { colors } = useTheme();
  const router = useRouter();

  return (
    <ScreenShell topBar={<TopBar variant="inner" title="About Recipic" />}>
      <View style={[styles.brandCard, { backgroundColor: colors.tint }]}>
        <RecipicLogo size={54} />
        <View style={styles.brandCopy}>
          <Text style={[Typography.eyebrow, { color: colors.accent }]}>
            VERSION {AppConfig.appVersion}
          </Text>
          <Text style={[Typography.bannerTitle, { color: colors.ink }]}>Recipic</Text>
          <Text style={[Typography.bodySmall, { color: colors.sub }]}>
            Discover food. Learn to cook.
          </Text>
        </View>
      </View>

      <ScreenIntro
        eyebrow="FILIPINO FIRST · BEGINNER FRIENDLY"
        title="A kitchen companion"
        subtitle="Identify a dish from a photo, explore Filipino and everyday recipes, estimate meal costs in Philippine pesos, and learn step by step."
      />

      <View style={[styles.infoCard, { backgroundColor: colors.surface }]}>
        <Text style={[Typography.calloutTitle, { color: colors.ink }]}>
          Built with React Native & Expo
        </Text>
        <Text style={[Typography.bodySmall, { color: colors.sub }]}>
          Powered by Expo Router, local SQLite storage for offline recipes and preferences, and a
          secure Gemini AI backend for food recognition, recipe generation, and cooking chat.
        </Text>
      </View>

      <View style={styles.links}>
        <ListRow
          leftIcon="scan"
          title="How Recipic Works"
          onPress={() => router.push('/profile/how-it-works')}
        />
        <ListRow
          leftIcon="alert"
          title="AI Disclaimer"
          onPress={() => router.push('/profile/ai-disclaimer')}
        />
        <ListRow
          leftIcon="book"
          title="Privacy Policy"
          onPress={() => router.push('/profile/privacy')}
        />
      </View>
    </ScreenShell>
  );
}

const styles = StyleSheet.create({
  brandCard: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 16,
    padding: 18,
    borderRadius: Radius.card,
  },
  brandCopy: {
    flex: 1,
    gap: 2,
  },
  infoCard: {
    padding: 16,
    borderRadius: Radius.badge,
    gap: 6,
  },
  links: {
    gap: 8,
  },
});
