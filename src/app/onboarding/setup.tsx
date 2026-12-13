import React, { useEffect, useState } from 'react';
import { BackHandler, Image, Pressable, StyleSheet, Text, View } from 'react-native';
import { useRouter } from 'expo-router';
import * as ImagePicker from 'expo-image-picker';
import * as Linking from 'expo-linking';
import { useTheme } from '@/contexts/ThemeContext';
import { useApp } from '@/contexts/AppContext';
import { useProfile } from '@/contexts/ProfileContext';
import { LocalImages } from '@/constants/assets';
import { ALLERGY_OPTIONS, DIETARY_OPTIONS } from '@/constants/config';
import { Radius, Spacing } from '@/constants/spacing';
import { Typography } from '@/constants/typography';
import { CookingExperience } from '@/types';
import { persistLocalImage } from '@/services/foodRecognitionService';
import {
  AppButton,
  AppDialog,
  AppInput,
  CalloutCard,
  ChoiceCheckItem,
  RadioOptionItem,
  ScreenIntro,
  ScreenShell,
  StateCard,
  TopBar,
} from '@/components';

/**
 * Exact Figma Setup Flow (Section 03, nodes 2:12 Personal Setup, 2:14 Dietary Preferences,
 * 2:16 Allergies & Food Restrictions, 2:18 Setup Complete — Light & Dark).
 * Persists selections via the single SQLite-backed ProfileContext/AppContext only upon completion
 * so interrupted onboarding is never falsely marked completed.
 */
export default function SetupScreen() {
  const { colors } = useTheme();
  const { t, triggerHaptic } = useApp();
  const { profile, preferences, updateProfile, updatePreferences } = useProfile();
  const router = useRouter();

  const [step, setStep] = useState<1 | 2 | 3 | 4>(1);
  const [nickname, setNickname] = useState(profile.nickname || 'Alex');
  const [avatarUri, setAvatarUri] = useState<string | null>(profile.profileImage);
  const [avatarError, setAvatarError] = useState(false);
  const [experience, setExperience] = useState<CookingExperience>(
    profile.cookingExperience || 'Beginner'
  );
  const [dietary, setDietary] = useState<string[]>(
    preferences.dietaryPreferences.length
      ? preferences.dietaryPreferences
      : ['No specific preference']
  );
  const [allergies, setAllergies] = useState<string[]>(preferences.allergies);
  const [saving, setSaving] = useState(false);
  const [saveError, setSaveError] = useState(false);
  const [galleryDeniedVisible, setGalleryDeniedVisible] = useState(false);

  const experienceOptions: { value: CookingExperience; label: string; subtitle: string }[] = [
    {
      value: 'Beginner',
      label: t.onboarding.expBeginner,
      subtitle: t.onboarding.expBeginnerSub,
    },
    {
      value: 'Intermediate',
      label: t.onboarding.expIntermediate,
      subtitle: t.onboarding.expIntermediateSub,
    },
    {
      value: 'Experienced',
      label: t.onboarding.expExperienced,
      subtitle: t.onboarding.expExperiencedSub,
    },
  ];

  // Predictable Android hardware back behavior across setup steps
  useEffect(() => {
    const sub = BackHandler.addEventListener('hardwareBackPress', () => {
      if (step === 4) {
        router.replace('/(tabs)/home');
        return true;
      }
      if (step > 1) {
        setStep((s) => (s - 1) as 1 | 2 | 3);
        return true;
      }
      return false;
    });
    return () => sub.remove();
  }, [step, router]);

  const pickAvatar = async () => {
    triggerHaptic('light');
    try {
      const current = await ImagePicker.getMediaLibraryPermissionsAsync();
      let granted = current.granted;
      if (!granted) {
        if (!current.canAskAgain) {
          setGalleryDeniedVisible(true);
          return;
        }
        granted = (await ImagePicker.requestMediaLibraryPermissionsAsync()).granted;
      }

      if (!granted) {
        setGalleryDeniedVisible(true);
        return;
      }

      const res = await ImagePicker.launchImageLibraryAsync({
        mediaTypes: ['images'],
        allowsEditing: true,
        aspect: [1, 1],
        quality: 0.8,
      });
      if (!res.canceled && res.assets[0]?.uri) {
        const stored = await persistLocalImage(res.assets[0].uri, 'avatar');
        setAvatarError(false);
        setAvatarUri(stored);
      }
    } catch {
      triggerHaptic('error');
    }
  };

  const toggleDietary = (item: string) => {
    triggerHaptic('light');
    if (item === 'No specific preference') {
      setDietary(['No specific preference']);
      return;
    }
    setDietary((prev) => {
      const cleaned = prev.filter((x) => x !== 'No specific preference');
      if (cleaned.includes(item)) {
        const next = cleaned.filter((x) => x !== item);
        return next.length ? next : ['No specific preference'];
      }
      return [...cleaned, item];
    });
  };

  const toggleAllergy = (item: string) => {
    triggerHaptic('light');
    setAllergies((prev) =>
      prev.includes(item) ? prev.filter((x) => x !== item) : [...prev, item]
    );
  };

  const handleFinishSetup = async () => {
    if (saving) return;
    setSaving(true);
    setSaveError(false);
    try {
      await updatePreferences({
        dietaryPreferences: dietary.length ? dietary : ['No specific preference'],
        allergies,
      });
      await updateProfile({
        nickname: nickname.trim() || 'Alex',
        profileImage: avatarUri,
        cookingExperience: experience,
        onboardingCompleted: true,
      });
      triggerHaptic('success');
      setStep(4);
    } catch {
      setSaveError(true);
      triggerHaptic('error');
    } finally {
      setSaving(false);
    }
  };

  // Step 4: Setup Complete (Figma nodes 2:18 Light / 2:19 Dark)
  if (step === 4) {
    return (
      <ScreenShell
        topBar={<TopBar variant="brand" />}
        gap={18}
        bottomControls={
          <AppButton
            label={t.onboarding.startExploring}
            onPress={() => {
              triggerHaptic('light');
              router.replace('/(tabs)/home');
            }}
          />
        }
      >
        <Image
          source={LocalImages.inasal}
          style={styles.completePhoto}
          resizeMode="cover"
          accessibilityLabel={t.onboarding.completeTitle}
        />
        <StateCard
          icon="check"
          eyebrow={t.onboarding.completeEyebrow}
          title={t.onboarding.completeTitle}
          description={t.onboarding.completeSub}
        />
      </ScreenShell>
    );
  }

  const headerTitle =
    step === 1
      ? t.onboarding.step1Header
      : step === 2
      ? t.onboarding.step2Header
      : t.onboarding.step3Header;

  return (
    <ScreenShell
      keyboardAware
      topBar={
        <TopBar
          variant="inner"
          title={headerTitle}
          showLogoRight
          onBack={() => {
            if (step > 1) {
              setStep((s) => (s - 1) as 1 | 2 | 3);
            } else {
              router.back();
            }
          }}
        />
      }
      bottomControls={
        step < 3 ? (
          <AppButton
            label={t.common.continue}
            onPress={() => {
              triggerHaptic('light');
              setStep((s) => (s + 1) as 2 | 3);
            }}
          />
        ) : (
          <AppButton
            label={t.onboarding.finishSetup}
            loading={saving}
            onPress={handleFinishSetup}
          />
        )
      }
    >
      {step === 1 ? (
        <>
          <ScreenIntro
            eyebrow={t.onboarding.step1Eyebrow}
            title={t.onboarding.step1Title}
            subtitle={t.onboarding.step1Sub}
          />

          {/* Exact Figma warm-tint Profile Picture card (node 2:12) */}
          <Pressable
            onPress={pickAvatar}
            accessibilityRole="button"
            accessibilityLabel={`${t.onboarding.profilePicture}. ${t.onboarding.profilePictureSub}`}
            style={({ pressed }) => [
              styles.photoCard,
              {
                backgroundColor: colors.tint,
                opacity: pressed ? 0.88 : 1,
              },
            ]}
          >
            <Image
              source={avatarUri && !avatarError ? { uri: avatarUri } : LocalImages.avatar}
              style={styles.avatar}
              onError={() => setAvatarError(true)}
            />
            <View style={styles.photoCopy}>
              <Text style={[Typography.calloutTitle, { color: colors.ink }]}>
                {t.onboarding.profilePicture}
              </Text>
              <Text style={[Typography.metaRegular, { color: colors.sub }]}>
                {t.onboarding.profilePictureSub}
              </Text>
            </View>
          </Pressable>

          <View style={styles.fieldGroup}>
            <Text style={[Typography.sectionTitle, { color: colors.ink }]}>
              {t.onboarding.nicknameLabel}
            </Text>
            <AppInput
              variant="standard"
              leadingIcon={null}
              value={nickname}
              onChangeText={setNickname}
              onClear={() => setNickname('')}
              placeholder={t.onboarding.nicknamePlaceholder}
              returnKeyType="done"
              maxLength={32}
            />
          </View>

          <View style={styles.fieldGroup}>
            <Text style={[Typography.sectionTitle, { color: colors.ink }]}>
              {t.onboarding.experienceLabel}
            </Text>
            <View style={styles.optionStack}>
              {experienceOptions.map((opt) => (
                <RadioOptionItem
                  key={opt.value}
                  title={opt.label}
                  subtitle={opt.subtitle}
                  selected={experience === opt.value}
                  onSelect={() => {
                    triggerHaptic('light');
                    setExperience(opt.value);
                  }}
                />
              ))}
            </View>
          </View>
        </>
      ) : null}

      {step === 2 ? (
        <>
          <ScreenIntro
            eyebrow={t.onboarding.step2Eyebrow}
            title={t.onboarding.step2Title}
            subtitle={t.onboarding.step2Sub}
          />
          <View style={styles.optionStack}>
            {DIETARY_OPTIONS.map((opt) => (
              <ChoiceCheckItem
                key={opt}
                label={opt}
                selected={dietary.includes(opt)}
                onToggle={() => toggleDietary(opt)}
              />
            ))}
          </View>
        </>
      ) : null}

      {step === 3 ? (
        <>
          <ScreenIntro
            eyebrow={t.onboarding.step3Eyebrow}
            title={t.onboarding.step3Title}
            subtitle={t.onboarding.step3Sub}
          />
          <CalloutCard
            icon="alert"
            title={t.onboarding.allergyCalloutTitle}
            description={t.onboarding.allergyCalloutDesc}
          />
          {saveError ? (
            <CalloutCard
              icon="alert"
              title={t.onboarding.saveErrorTitle}
              description={t.onboarding.saveErrorDesc}
            />
          ) : null}
          <View style={styles.optionStack}>
            {ALLERGY_OPTIONS.map((opt) => (
              <ChoiceCheckItem
                key={opt}
                label={opt}
                selected={allergies.includes(opt)}
                onToggle={() => toggleAllergy(opt)}
              />
            ))}
          </View>
        </>
      ) : null}

      <AppDialog
        visible={galleryDeniedVisible}
        icon="image"
        title={t.onboarding.galleryDeniedTitle}
        description={t.onboarding.galleryDeniedDesc}
        primaryLabel={t.onboarding.openSettings}
        onPrimary={() => {
          setGalleryDeniedVisible(false);
          Linking.openSettings().catch(() => {});
        }}
        secondaryLabel={t.onboarding.notNow}
        onSecondary={() => setGalleryDeniedVisible(false)}
      />
    </ScreenShell>
  );
}

const styles = StyleSheet.create({
  photoCard: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 14,
    padding: 14,
    borderRadius: Radius.card,
  },
  avatar: {
    width: 56,
    height: 56,
    borderRadius: 28,
  },
  photoCopy: {
    flex: 1,
    gap: 3,
  },
  fieldGroup: {
    gap: Spacing.componentGap,
    width: '100%',
  },
  optionStack: {
    gap: Spacing.sm,
    width: '100%',
  },
  completePhoto: {
    width: '100%',
    height: 295,
    borderRadius: Radius.card,
  },
});
