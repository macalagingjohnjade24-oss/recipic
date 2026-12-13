import React, { useEffect, useState } from 'react';
import { BackHandler, Image, StyleSheet, View } from 'react-native';
import { useRouter } from 'expo-router';
import { useTheme } from '@/contexts/ThemeContext';
import { useApp } from '@/contexts/AppContext';
import { LocalImages } from '@/constants/assets';
import { Radius } from '@/constants/spacing';
import { AppButton, ScreenIntro, ScreenShell, TopBar } from '@/components';

/**
 * Exact Figma Onboarding introduction slides (Section 03, nodes 2:6 Discover Food,
 * 2:8 Learn to Cook, 2:10 Meet Your AI Assistant — Light & Dark).
 */
export default function OnboardingScreen() {
  const { colors } = useTheme();
  const { t, triggerHaptic } = useApp();
  const router = useRouter();
  const [step, setStep] = useState(0);

  const slides = [
    {
      eyebrow: t.onboarding.slide1Eyebrow,
      title: t.onboarding.slide1Title,
      subtitle: t.onboarding.slide1Sub,
      cta: t.onboarding.slide1Cta,
      image: LocalImages.sinigang,
    },
    {
      eyebrow: t.onboarding.slide2Eyebrow,
      title: t.onboarding.slide2Title,
      subtitle: t.onboarding.slide2Sub,
      cta: t.onboarding.slide2Cta,
      image: LocalImages.prep,
    },
    {
      eyebrow: t.onboarding.slide3Eyebrow,
      title: t.onboarding.slide3Title,
      subtitle: t.onboarding.slide3Sub,
      cta: t.onboarding.slide3Cta,
      image: LocalImages.inasal,
    },
  ] as const;

  const slide = slides[step];

  // Android back gesture steps backwards through intro slides cleanly
  useEffect(() => {
    const sub = BackHandler.addEventListener('hardwareBackPress', () => {
      if (step > 0) {
        setStep((s) => s - 1);
        return true;
      }
      return false;
    });
    return () => sub.remove();
  }, [step]);

  const handleNext = () => {
    triggerHaptic('light');
    if (step < slides.length - 1) {
      setStep((s) => s + 1);
    } else {
      router.push('/onboarding/setup');
    }
  };

  // Matches Figma prototype (2:2033, 2:2072, 2:2111 -> 2:12 Personal Setup):
  // skips the intro slides into setup without falsely marking onboarding completed.
  const handleSkip = () => {
    triggerHaptic('light');
    router.push('/onboarding/setup');
  };

  return (
    <ScreenShell
      topBar={<TopBar variant="brand" />}
      gap={17}
      bottomControls={
        <>
          <AppButton label={slide.cta} onPress={handleNext} />
          <AppButton
            label={t.onboarding.skipIntro}
            onPress={handleSkip}
            variant="quiet"
          />
        </>
      }
    >
      <Image
        source={slide.image}
        style={styles.heroImage}
        resizeMode="cover"
        accessibilityLabel={slide.title}
      />

      <View
        style={styles.progressRow}
        accessibilityRole="progressbar"
        accessibilityLabel={`Step ${step + 1} of ${slides.length}`}
        accessibilityValue={{ min: 1, max: slides.length, now: step + 1 }}
      >
        {slides.map((_, idx) => (
          <View
            key={idx}
            style={[
              styles.dot,
              idx === step
                ? { width: 28, backgroundColor: colors.orange }
                : { width: 8, backgroundColor: colors.line },
            ]}
          />
        ))}
      </View>

      <ScreenIntro eyebrow={slide.eyebrow} title={slide.title} subtitle={slide.subtitle} />
    </ScreenShell>
  );
}

const styles = StyleSheet.create({
  heroImage: {
    width: '100%',
    height: 313,
    borderRadius: Radius.card,
  },
  progressRow: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 6,
  },
  dot: {
    height: 6,
    borderRadius: 5,
  },
});
