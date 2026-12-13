import React from 'react';
import { StyleSheet, Text, View } from 'react-native';
import { useTheme } from '@/contexts/ThemeContext';
import { Radius } from '@/constants/spacing';
import { Typography } from '@/constants/typography';
import { ScreenShell } from '@/components/common/ScreenShell';
import { TopBar } from '@/components/common/TopBar';
import { ScreenIntro } from '@/components/common/ScreenIntro';

const DISCLAIMERS = [
  {
    title: 'Food recognition can be wrong',
    body: 'Confirm the dish before generating or following a recipe, especially for dishes that look similar.',
  },
  {
    title: 'Recipes are suggestions',
    body: 'Quantities are approximate and may need adjustment. Cooking times vary by stove, cookware, and ingredient cuts.',
  },
  {
    title: 'Prices are estimates',
    body: 'Estimated ingredient costs in Philippine pesos are approximate guides and are not live market prices.',
  },
  {
    title: 'Verify allergens independently',
    body: 'Always check packaged labels, sauces, preparation surfaces, and cross-contact risks before cooking for anyone with food allergies.',
  },
  {
    title: 'Follow food safety practices',
    body: 'Wash your hands, avoid cross-contamination between raw meat and produce, and cook poultry and meat to safe internal temperatures.',
  },
];

/**
 * Exact Figma AI Disclaimer screen (nodes 2:128 Light / 2:129 Dark).
 */
export default function AIDisclaimerScreen() {
  const { colors } = useTheme();

  return (
    <ScreenShell topBar={<TopBar variant="inner" title="AI Disclaimer" />}>
      <ScreenIntro
        eyebrow="IMPORTANT INFORMATION"
        title="Cook with care"
        subtitle="Recipic's AI is a guide, not a substitute for your own judgment."
      />

      <View style={styles.list}>
        {DISCLAIMERS.map((item) => (
          <View
            key={item.title}
            style={[styles.card, { backgroundColor: colors.surface }]}
          >
            <Text style={[Typography.calloutTitle, { color: colors.ink }]}>
              {item.title}
            </Text>
            <Text style={[Typography.bodySmall, { color: colors.sub }]}>{item.body}</Text>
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
