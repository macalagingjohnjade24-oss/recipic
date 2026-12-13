import React from 'react';
import { StyleSheet, View } from 'react-native';
import { useRouter } from 'expo-router';
import { useApp } from '@/contexts/AppContext';
import { LocalImages } from '@/constants/assets';
import { Spacing } from '@/constants/spacing';
import {
  AppButton,
  CalloutCard,
  FoodImageCard,
  ScreenIntro,
  ScreenShell,
  TopBar,
} from '@/components';

/**
 * Exact Figma Scan Landing screen (Section 04, nodes 2:24 Light / 2:25 Dark).
 */
export default function ScanLandingScreen() {
  const { t, clearTransientScan, triggerHaptic } = useApp();
  const router = useRouter();

  const handleOpenCamera = () => {
    triggerHaptic('light');
    clearTransientScan();
    router.push('/food/camera');
  };

  const handleUploadGallery = () => {
    triggerHaptic('light');
    clearTransientScan();
    router.push('/food/gallery');
  };

  return (
    <ScreenShell
      isTabScreen
      topBar={<TopBar variant="brand" showAvatar />}
    >
      <ScreenIntro
        eyebrow={t.scan.eyebrow}
        title={t.scan.title}
        subtitle={t.scan.subtitle}
      />

      <FoodImageCard source={LocalImages.adobo} height={224} showScanReticle />

      <View style={styles.actions}>
        <AppButton label={t.scan.scanFood} onPress={handleOpenCamera} />
        <AppButton label={t.scan.uploadGallery} variant="quiet" onPress={handleUploadGallery} />
      </View>

      <CalloutCard
        icon="camera"
        title={t.scan.tipTitle}
        description={t.scan.tipSub}
      />
    </ScreenShell>
  );
}

const styles = StyleSheet.create({
  actions: {
    width: '100%',
    gap: Spacing.componentGap,
  },
});
