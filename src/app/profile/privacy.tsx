import React from 'react';
import { StyleSheet, Text, View } from 'react-native';
import { useTheme } from '@/contexts/ThemeContext';
import { Radius } from '@/constants/spacing';
import { Typography } from '@/constants/typography';
import { ScreenShell } from '@/components/common/ScreenShell';
import { TopBar } from '@/components/common/TopBar';
import { ScreenIntro } from '@/components/common/ScreenIntro';

const SECTIONS = [
  {
    title: 'User preferences',
    body: 'Your nickname, profile photo, cooking experience, dietary preferences, allergies, language, and theme are stored locally on your device using SQLite.',
  },
  {
    title: 'Saved recipes and scan history',
    body: 'Your saved recipes, scan history, and chat messages stay on your device. You can clear scan history or reset preferences anytime in Profile.',
  },
  {
    title: 'Uploaded food images',
    body: 'A scan uses only the photograph you capture or select. Images are resized locally and sent to the configured Recipic backend solely to identify the dish.',
  },
  {
    title: 'AI processing',
    body: 'Food recognition, recipe generation, and AI chat requests are processed through your configured backend using the Google Gemini API. Private API keys are kept strictly on the backend server and never embedded in the mobile app.',
  },
];

/**
 * Exact Figma Privacy Policy screen (nodes 2:126 Light / 2:127 Dark).
 */
export default function PrivacyScreen() {
  const { colors } = useTheme();

  return (
    <ScreenShell topBar={<TopBar variant="inner" title="Privacy Policy" />}>
      <ScreenIntro
        eyebrow="RECIPIC · PRIVACY"
        title="Privacy information"
        subtitle="How Recipic handles your local preferences, saved recipes, and food photos."
      />

      <View style={styles.list}>
        {SECTIONS.map((sec) => (
          <View
            key={sec.title}
            style={[styles.card, { backgroundColor: colors.surface }]}
          >
            <Text style={[Typography.calloutTitle, { color: colors.ink }]}>
              {sec.title}
            </Text>
            <Text style={[Typography.bodySmall, { color: colors.sub }]}>{sec.body}</Text>
          </View>
        ))}
      </View>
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
