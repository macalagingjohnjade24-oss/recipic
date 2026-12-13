import React, { useEffect, useRef } from 'react';
import { StyleSheet, Text, View } from 'react-native';
import { useRouter } from 'expo-router';
import { useSafeAreaInsets } from 'react-native-safe-area-context';
import { useTheme } from '@/contexts/ThemeContext';
import { useApp } from '@/contexts/AppContext';
import { Spacing } from '@/constants/spacing';
import { Typography } from '@/constants/typography';
import { RecipicLogo } from '@/components';

/**
 * Exact Figma Splash screen (Section 03, nodes 2:4 Light / 2:5 Dark):
 * 98px Official Recipic symbol, 56px Bold "Recipic", 16px Medium tagline, 44x5 orange accent bar.
 * Waits for SQLite hydration (`ready`) before deciding between Onboarding and Home (no Home flash).
 */
export default function SplashRoute() {
  const { colors } = useTheme();
  const { profile, ready, t } = useApp();
  const router = useRouter();
  const insets = useSafeAreaInsets();
  const navigatedRef = useRef(false);

  useEffect(() => {
    if (!ready || navigatedRef.current) return;
    const timer = setTimeout(() => {
      if (navigatedRef.current) return;
      navigatedRef.current = true;
      if (profile.onboardingCompleted) {
        router.replace('/(tabs)/home');
      } else {
        router.replace('/onboarding');
      }
    }, 900);
    return () => clearTimeout(timer);
  }, [ready, profile.onboardingCompleted, router]);

  return (
    <View
      accessible
      accessibilityLabel={`Recipic. ${t.onboarding.splashTagline}`}
      style={[
        styles.container,
        {
          backgroundColor: colors.bg,
          paddingTop: insets.top + 108,
          paddingBottom: insets.bottom + Spacing.screenHorizontal,
        },
      ]}
    >
      <View style={styles.logoWrap}>
        <RecipicLogo size={98} />
      </View>
      <Text style={[Typography.splashBrand, styles.center, { color: colors.ink }]}>
        Recipic
      </Text>
      <Text style={[Typography.subtitle, styles.center, { color: colors.sub }]}>
        {t.onboarding.splashTagline}
      </Text>
      <View style={[styles.accentPill, { backgroundColor: colors.orange }]} />
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    alignItems: 'center',
    paddingHorizontal: Spacing.screenHorizontal,
    gap: Spacing.base,
  },
  logoWrap: {
    padding: 18,
  },
  center: {
    textAlign: 'center',
  },
  accentPill: {
    width: 44,
    height: 5,
    borderRadius: 4,
    marginTop: Spacing.xs,
  },
});
