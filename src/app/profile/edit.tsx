import React, { useState } from 'react';
import { Image, Pressable, StyleSheet, Text, View } from 'react-native';
import { useRouter } from 'expo-router';
import * as ImagePicker from 'expo-image-picker';
import * as Linking from 'expo-linking';
import { useTheme } from '@/contexts/ThemeContext';
import { useApp } from '@/contexts/AppContext';
import { LocalImages } from '@/constants/assets';
import { Radius } from '@/constants/spacing';
import { Typography } from '@/constants/typography';
import { CookingExperience } from '@/types';
import { persistLocalImage } from '@/services/foodRecognitionService';
import { ScreenShell } from '@/components/common/ScreenShell';
import { TopBar } from '@/components/common/TopBar';
import { ScreenIntro } from '@/components/common/ScreenIntro';
import { AppInput } from '@/components/common/AppInput';
import { RadioOptionItem } from '@/components/common/RadioOptionItem';
import { AppButton } from '@/components/buttons/AppButton';
import { AppDialog } from '@/components/common/AppDialog';
import { CalloutCard } from '@/components/common/CalloutCard';

const EXPERIENCE_OPTIONS: { value: CookingExperience; subtitle: string }[] = [
  { value: 'Beginner', subtitle: 'Help me learn the basics' },
  { value: 'Intermediate', subtitle: 'I know my way around a kitchen' },
  { value: 'Experienced', subtitle: 'I cook often and confidently' },
];

/**
 * Exact Figma Edit Profile screen (node 2:110) + Unsaved Profile Changes dialog (node 2:148).
 */
export default function EditProfileScreen() {
  const { colors } = useTheme();
  const { profile, t, updateProfile, triggerHaptic } = useApp();
  const router = useRouter();

  const [nickname, setNickname] = useState(profile.nickname);
  const [avatarUri, setAvatarUri] = useState<string | null>(profile.profileImage);
  const [avatarError, setAvatarError] = useState(false);
  const [experience, setExperience] = useState<CookingExperience>(profile.cookingExperience);
  const [saving, setSaving] = useState(false);
  const [saveError, setSaveError] = useState(false);
  const [unsavedDialog, setUnsavedDialog] = useState(false);
  const [galleryDeniedVisible, setGalleryDeniedVisible] = useState(false);

  const isDirty =
    nickname.trim() !== profile.nickname ||
    avatarUri !== profile.profileImage ||
    experience !== profile.cookingExperience;

  const pickPhoto = async () => {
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
        quality: 0.85,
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

  const handleSave = async () => {
    if (saving) return;
    setSaving(true);
    setSaveError(false);
    try {
      await updateProfile({
        nickname: nickname.trim() || 'Alex',
        profileImage: avatarUri,
        cookingExperience: experience,
      });
      triggerHaptic('success');
      router.back();
    } catch {
      setSaveError(true);
      triggerHaptic('error');
    } finally {
      setSaving(false);
    }
  };

  const handleBack = () => {
    if (isDirty) {
      setUnsavedDialog(true);
    } else {
      router.back();
    }
  };

  return (
    <ScreenShell
      keyboardAware
      topBar={<TopBar variant="inner" title="Edit Profile" onBack={handleBack} />}
      bottomControls={
        <AppButton label="Save Changes" loading={saving} onPress={handleSave} />
      }
    >
      <ScreenIntro
        eyebrow="MY PROFILE"
        title="Make it personal"
        subtitle="Update your photo, nickname, and experience level."
      />

      <Pressable
        onPress={pickPhoto}
        accessibilityRole="button"
        accessibilityLabel="Change profile photo"
        style={[styles.photoCard, { backgroundColor: colors.surface }]}
      >
        <Image
          source={avatarUri && !avatarError ? { uri: avatarUri } : LocalImages.avatar}
          style={styles.avatar}
          onError={() => setAvatarError(true)}
        />
        <View style={styles.photoCopy}>
          <Text style={[Typography.calloutTitle, { color: colors.ink }]}>Profile photo</Text>
          <Text style={[Typography.metaRegular, { color: colors.sub }]}>
            Optional · Android photo picker
          </Text>
        </View>
      </Pressable>

      {saveError ? (
        <CalloutCard
          icon="alert"
          title={t.onboarding.saveErrorTitle}
          description={t.onboarding.saveErrorDesc}
        />
      ) : null}

      <View style={styles.section}>
        <Text style={[Typography.sectionTitle, { color: colors.ink }]}>Nickname</Text>
        <AppInput
          leadingIcon={null}
          value={nickname}
          onChangeText={setNickname}
          onClear={() => setNickname('')}
          placeholder="Your nickname"
          maxLength={32}
        />
      </View>

      <View style={styles.section}>
        <Text style={[Typography.sectionTitle, { color: colors.ink }]}>
          Cooking experience
        </Text>
        <View style={styles.stack}>
          {EXPERIENCE_OPTIONS.map((opt) => (
            <RadioOptionItem
              key={opt.value}
              title={opt.value}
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

      <AppDialog
        visible={unsavedDialog}
        icon="alert"
        title="Discard profile changes?"
        description="You have unsaved profile changes. Save them before leaving or discard them."
        primaryLabel="Discard Changes"
        onPrimary={() => {
          setUnsavedDialog(false);
          router.back();
        }}
        secondaryLabel="Keep Editing"
        onSecondary={() => setUnsavedDialog(false)}
      />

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
    width: 60,
    height: 60,
    borderRadius: 30,
  },
  photoCopy: {
    flex: 1,
    gap: 3,
  },
  section: {
    gap: 10,
  },
  stack: {
    gap: 8,
  },
});
