import React, { useEffect, useState } from 'react';
import { Image, Pressable, StyleSheet, Text, View } from 'react-native';
import { useRouter } from 'expo-router';
import { useTheme } from '@/contexts/ThemeContext';
import { useApp } from '@/contexts/AppContext';
import { useProfile } from '@/contexts/ProfileContext';
import { LocalImages } from '@/constants/assets';
import { LANGUAGE_LABELS } from '@/i18n/translations';
import { ComponentMetrics, Radius, Spacing } from '@/constants/spacing';
import { Typography } from '@/constants/typography';
import {
  AppDialog,
  ListRow,
  PreferenceGroup,
  ScreenShell,
  TopBar,
} from '@/components';

/**
 * Exact Figma Profile & Preferences screen (Section 10, nodes 2:108 Light / 2:109 Dark).
 */
export default function ProfileScreen() {
  const { colors, mode } = useTheme();
  const { profile, preferences, resetPreferences } = useProfile();
  const { t, clearScanHistory, triggerHaptic } = useApp();
  const router = useRouter();

  const [clearHistoryOpen, setClearHistoryOpen] = useState(false);
  const [resetPrefsOpen, setResetPrefsOpen] = useState(false);
  const [feedbackToast, setFeedbackToast] = useState<string | null>(null);
  const [avatarError, setAvatarError] = useState(false);

  useEffect(() => {
    setAvatarError(false);
  }, [profile.profileImage]);

  useEffect(() => {
    if (!feedbackToast) return;
    const timer = setTimeout(() => setFeedbackToast(null), 4000);
    return () => clearTimeout(timer);
  }, [feedbackToast]);

  const appearanceLabel =
    mode === 'light' ? 'Light Mode' : mode === 'dark' ? 'Dark Mode' : 'System Default';

  const avatarSource =
    !avatarError &&
    profile.profileImage &&
    (profile.profileImage.startsWith('file://') ||
      profile.profileImage.startsWith('content://') ||
      profile.profileImage.startsWith('http'))
      ? { uri: profile.profileImage }
      : LocalImages.avatar;

  const dietarySummary =
    preferences.dietaryPreferences.length > 0
      ? preferences.dietaryPreferences.slice(0, 2).join(', ')
      : 'No specific preference';

  const allergySummary =
    preferences.allergies.length > 0
      ? preferences.allergies.slice(0, 3).join(', ')
      : 'None listed';

  return (
    <ScreenShell
      isTabScreen
      gap={Spacing.sectionGap}
      topBar={<TopBar variant="tab" title={t.profile.title} showLogoRight />}
    >
      {/* Warm Tint Profile Greeting Card (nodes 2:108 / 2:109) */}
      <Pressable
        onPress={() => router.push('/profile/edit')}
        accessibilityRole="button"
        accessibilityLabel="Edit profile"
        style={({ pressed }) => [
          styles.heroCard,
          { backgroundColor: colors.tint, opacity: pressed ? 0.9 : 1 },
        ]}
      >
        <Image
          source={avatarSource}
          style={styles.avatar}
          onError={() => setAvatarError(true)}
        />
        <View style={styles.heroCopy}>
          <Text style={[Typography.bannerTitle, { color: colors.ink }]} numberOfLines={1}>
            {t.profile.hello}, {profile.nickname || 'Alex'}!
          </Text>
          <Text style={[Typography.bodySmall, { color: colors.sub }]}>
            {t.profile.journey}
          </Text>
        </View>
      </Pressable>

      {feedbackToast ? (
        <View style={[styles.toast, { backgroundColor: colors.surface }]}>
          <Text style={[Typography.meta, { color: colors.accent }]}>{feedbackToast}</Text>
        </View>
      ) : null}

      {/* My Profile */}
      <PreferenceGroup title={t.profile.myProfile}>
        <ListRow
          leftIcon="user"
          title={t.profile.editProfile}
          subtitle={t.profile.editProfileSub}
          onPress={() => router.push('/profile/edit')}
        />
        <ListRow
          leftIcon="user"
          title={t.profile.personalInfo}
          subtitle={profile.nickname || 'Alex'}
          onPress={() => router.push('/profile/edit')}
        />
        <ListRow
          leftIcon="book"
          title={t.profile.cookingExperience}
          subtitle={profile.cookingExperience}
          onPress={() => router.push('/profile/edit')}
        />
      </PreferenceGroup>

      {/* Cooking Preferences */}
      <PreferenceGroup title={t.profile.cookingPreferences}>
        <ListRow
          leftIcon="settings"
          title={t.profile.dietary}
          subtitle={dietarySummary}
          onPress={() => router.push('/profile/preferences')}
        />
        <ListRow
          leftIcon="alert"
          title={t.profile.allergies}
          subtitle={allergySummary}
          onPress={() => router.push('/profile/allergies')}
        />
        <ListRow
          leftIcon="chat"
          title={t.profile.language}
          subtitle={LANGUAGE_LABELS[preferences.language]}
          onPress={() => router.push('/profile/language')}
        />
        <ListRow
          leftIcon="plus"
          title={t.profile.defaultServings}
          subtitle={`${preferences.defaultServings} ${t.common.servings}`}
          onPress={() => router.push('/profile/servings')}
        />
      </PreferenceGroup>

      {/* App Settings */}
      <PreferenceGroup title={t.profile.appSettings}>
        <ListRow
          leftIcon="spark"
          title={t.profile.notifications}
          onPress={() => router.push('/profile/notifications')}
        />
        <ListRow
          leftIcon="moon"
          title={t.profile.appearance}
          subtitle={appearanceLabel}
          onPress={() => router.push('/profile/appearance')}
        />
        <ListRow
          leftIcon="settings"
          title={t.profile.soundHaptics}
          onPress={() => router.push('/profile/sound-haptics')}
        />
      </PreferenceGroup>

      {/* Support and Information */}
      <PreferenceGroup title={t.profile.supportInfo}>
        <ListRow
          leftIcon="chat"
          title={t.profile.helpSupport}
          onPress={() => router.push('/profile/help')}
        />
        <ListRow
          leftIcon="spark"
          title={t.profile.about}
          onPress={() => router.push('/profile/about')}
        />
        <ListRow
          leftIcon="scan"
          title={t.profile.howItWorks}
          onPress={() => router.push('/profile/how-it-works')}
        />
        <ListRow
          leftIcon="book"
          title={t.profile.privacy}
          onPress={() => router.push('/profile/privacy')}
        />
        <ListRow
          leftIcon="alert"
          title={t.profile.aiDisclaimer}
          onPress={() => router.push('/profile/ai-disclaimer')}
        />
      </PreferenceGroup>

      {/* Data and Storage */}
      <PreferenceGroup title={t.profile.dataStorage}>
        <ListRow
          leftIcon="rotate"
          title={t.profile.clearHistory}
          onPress={() => setClearHistoryOpen(true)}
        />
        <ListRow
          leftIcon="settings"
          title={t.profile.resetPrefs}
          onPress={() => setResetPrefsOpen(true)}
        />
      </PreferenceGroup>

      <AppDialog
        visible={clearHistoryOpen}
        icon="rotate"
        title="Clear scan history?"
        description="This removes all scanned dishes from your local history. Saved recipes will not be affected."
        primaryLabel="Clear Scan History"
        destructive
        onPrimary={async () => {
          try {
            await clearScanHistory();
            triggerHaptic('medium');
            setFeedbackToast('Scan history cleared.');
          } catch {
            triggerHaptic('error');
            setFeedbackToast('Could not clear scan history right now.');
          } finally {
            setClearHistoryOpen(false);
          }
        }}
        secondaryLabel={t.common.cancel}
        onSecondary={() => setClearHistoryOpen(false)}
      />

      <AppDialog
        visible={resetPrefsOpen}
        icon="settings"
        title="Reset app preferences?"
        description="This restores language, theme, default servings, dietary preferences, and allergies to their defaults."
        primaryLabel="Reset Preferences"
        destructive
        onPrimary={async () => {
          try {
            await resetPreferences();
            triggerHaptic('medium');
            setFeedbackToast('Preferences restored to defaults.');
          } catch {
            triggerHaptic('error');
            setFeedbackToast('Could not reset preferences right now.');
          } finally {
            setResetPrefsOpen(false);
          }
        }}
        secondaryLabel={t.common.cancel}
        onSecondary={() => setResetPrefsOpen(false)}
      />
    </ScreenShell>
  );
}

const styles = StyleSheet.create({
  heroCard: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 14,
    padding: Spacing.base,
    borderRadius: Radius.card,
  },
  avatar: {
    width: ComponentMetrics.avatarLarge,
    height: ComponentMetrics.avatarLarge,
    borderRadius: ComponentMetrics.avatarLarge / 2,
  },
  heroCopy: {
    flex: 1,
    gap: Spacing.xs,
  },
  toast: {
    paddingHorizontal: Spacing.cardPadding,
    paddingVertical: Spacing.componentGap,
    borderRadius: Radius.control,
  },
});
