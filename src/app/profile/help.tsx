import React from 'react';
import { StyleSheet, Text, View } from 'react-native';
import { useTheme } from '@/contexts/ThemeContext';
import { Radius } from '@/constants/spacing';
import { Typography } from '@/constants/typography';
import { ScreenShell } from '@/components/common/ScreenShell';
import { TopBar } from '@/components/common/TopBar';
import { ScreenIntro } from '@/components/common/ScreenIntro';
import { CalloutCard } from '@/components/common/CalloutCard';

const FAQS = [
  {
    title: 'How to Scan Food',
    body: 'Open the Scan tab, tap Scan Food or Upload from Gallery, frame one dish in clear light, and tap Analyze Food.',
  },
  {
    title: 'How to Save Recipes',
    body: 'Open any recipe and tap Save Recipe or the heart icon in the top bar. Saved recipes stay stored locally in My Recipes.',
  },
  {
    title: 'How to Use AI Chat',
    body: 'Open AI Chat and type a cooking question or tap any suggested prompt. Recipic AI considers your dietary preferences and allergies.',
  },
  {
    title: 'How to Find Cooking Videos',
    body: 'Tap Watch Video on any recipe or Find Cooking Videos after scanning a dish to open relevant YouTube tutorials.',
  },
];

/**
 * Exact Figma Help and Support screen (nodes 2:130 Light / 2:131 Dark).
 */
export default function HelpSupportScreen() {
  const { colors } = useTheme();

  return (
    <ScreenShell topBar={<TopBar variant="inner" title="Help and Support" />}>
      <ScreenIntro
        eyebrow="RECIPIC SUPPORT"
        title="How can we help?"
        subtitle="Quick answers for your everyday cooking questions."
      />

      <Text style={[Typography.sectionTitle, { color: colors.ink }]}>
        Frequently asked questions
      </Text>

      <View style={styles.list}>
        {FAQS.map((faq) => (
          <View
            key={faq.title}
            style={[styles.card, { backgroundColor: colors.surface }]}
          >
            <Text style={[Typography.calloutTitle, { color: colors.ink }]}>
              {faq.title}
            </Text>
            <Text style={[Typography.bodySmall, { color: colors.sub }]}>{faq.body}</Text>
          </View>
        ))}
      </View>

      <CalloutCard
        icon="spark"
        title="Backend & Expo Go connection tip"
        description="When running on a physical Android phone with Expo Go, make sure the backend server is running and EXPO_PUBLIC_API_BASE_URL uses your computer's local Wi-Fi IP address instead of localhost."
      />
    </ScreenShell>
  );
}

const styles = StyleSheet.create({
  list: {
    gap: 10,
  },
  card: {
    padding: 15,
    borderRadius: Radius.badge,
    gap: 6,
  },
});
