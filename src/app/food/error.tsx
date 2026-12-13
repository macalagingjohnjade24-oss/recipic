import React, { useState } from 'react';
import { StyleSheet, View } from 'react-native';
import { useLocalSearchParams, useRouter } from 'expo-router';
import * as ImagePicker from 'expo-image-picker';
import * as Linking from 'expo-linking';
import { useApp } from '@/contexts/AppContext';
import { Spacing } from '@/constants/spacing';
import {
  AppButton,
  AppDialog,
  CalloutCard,
  ListRow,
  ScreenShell,
  StateCard,
  TopBar,
} from '@/components';

interface ErrorCopySpec {
  eyebrow: string;
  title: string;
  fallbackDesc: string;
  tipTitle: string;
  tipDesc: string;
  canRetrySamePhoto: boolean;
  allowManualEntry: boolean;
}

const COPY_BY_KIND: Record<string, ErrorCopySpec> = {
  'non-food': {
    eyebrow: 'NO DISH FOUND',
    title: "We couldn't identify a dish in this image.",
    fallbackDesc: 'Try uploading a clear photograph of food.',
    tipTitle: 'A good scan starts with a clear photo',
    tipDesc: 'Use natural light and avoid shadows, blur, or a busy background.',
    canRetrySamePhoto: false,
    allowManualEntry: false,
  },
  unclear: {
    eyebrow: 'UNCLEAR PHOTO',
    title: 'This photo is difficult to read.',
    fallbackDesc:
      'Move to brighter light, hold your phone steady, and keep one dish centered in the frame.',
    tipTitle: 'How to get a clearer shot',
    tipDesc:
      'Improve lighting, move closer so the full dish fills the frame, avoid blur, and try a top-down angle.',
    canRetrySamePhoto: false,
    allowManualEntry: true,
  },
  unsupported: {
    eyebrow: 'INVALID IMAGE',
    title: 'This image cannot be analyzed.',
    fallbackDesc: 'Please choose a standard JPEG, PNG, or WebP photograph under 5 MB.',
    tipTitle: 'Supported photo formats',
    tipDesc: 'Take a fresh photo with the camera or select a JPEG/PNG image from your gallery.',
    canRetrySamePhoto: false,
    allowManualEntry: true,
  },
  timeout: {
    eyebrow: 'REQUEST TIMED OUT',
    title: 'Analysis took too long.',
    fallbackDesc: 'Your photo is still ready. Check your Wi-Fi connection and try again.',
    tipTitle: 'Connection check',
    tipDesc: 'Ensure your phone and backend server are on a stable network before retrying.',
    canRetrySamePhoto: true,
    allowManualEntry: true,
  },
  network: {
    eyebrow: 'NETWORK UNAVAILABLE',
    title: 'Could not reach Recipic AI.',
    fallbackDesc:
      'Your photo is preserved so you can retry once the backend server is reachable on your Wi-Fi network.',
    tipTitle: 'Expo Go network reminder',
    tipDesc:
      'Confirm the backend server is running and EXPO_PUBLIC_API_BASE_URL uses your PC LAN IP instead of localhost.',
    canRetrySamePhoto: true,
    allowManualEntry: true,
  },
  'rate-limit': {
    eyebrow: 'SERVICE BUSY',
    title: 'AI recognition is temporarily busy.',
    fallbackDesc:
      'Your photo is preserved. Wait a few seconds and tap Try Again.',
    tipTitle: 'Quota or rate limit reached',
    tipDesc: 'You can retry shortly or enter the dish name manually.',
    canRetrySamePhoto: true,
    allowManualEntry: true,
  },
  config: {
    eyebrow: 'AI SETUP REQUIRED',
    title: 'AI recognition is not configured.',
    fallbackDesc:
      'Food recognition requires the backend AI service credentials to be configured. Retry once enabled or enter the dish name manually.',
    tipTitle: 'Server setup required',
    tipDesc:
      'AI credentials are configured securely on the backend server rather than inside the mobile app.',
    canRetrySamePhoto: true,
    allowManualEntry: true,
  },
  troubleshooting: {
    eyebrow: 'SCAN RECOVERY',
    title: "Couldn't confirm a match",
    fallbackDesc: 'Choose the message that best describes the issue.',
    tipTitle: 'A good scan starts with a clear photo',
    tipDesc: 'Use natural light, frame one dish clearly, and check your internet connection.',
    canRetrySamePhoto: false,
    allowManualEntry: true,
  },
  error: {
    eyebrow: 'ANALYSIS ERROR',
    title: 'Something went wrong while analyzing your photo.',
    fallbackDesc: 'Your photo can be analyzed again. Check your connection before retrying.',
    tipTitle: 'A good scan starts with a clear photo',
    tipDesc: 'Use natural light and avoid shadows, blur, or a busy background.',
    canRetrySamePhoto: true,
    allowManualEntry: true,
  },
};

/**
 * Exact Figma Non-Food Image (2:38), Unclear Image (2:40), Analysis Error (2:42),
 * Network Unavailable (2:158), AI Timeout (2:186), and Scan Troubleshooting (2:3458).
 */
export default function ScanErrorScreen() {
  const { pendingScanUri, setPendingScanUri, setLastScanResult, clearTransientScan, triggerHaptic } =
    useApp();
  const router = useRouter();
  const { kind = 'error', message } = useLocalSearchParams<{
    kind?: string;
    message?: string;
  }>();
  const [galleryDeniedVisible, setGalleryDeniedVisible] = useState(false);

  const meta = COPY_BY_KIND[kind] || COPY_BY_KIND.error;
  const isTroubleshooting = kind === 'troubleshooting';

  const chooseAnother = async () => {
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
        quality: 0.9,
      });
      if (!res.canceled && res.assets[0]?.uri) {
        setLastScanResult(null);
        setPendingScanUri(res.assets[0].uri);
        router.replace('/food/preview');
      }
    } catch {
      triggerHaptic('error');
    }
  };

  const handleReturnToScan = () => {
    clearTransientScan();
    router.replace('/(tabs)/scan');
  };

  const primaryLabel = isTroubleshooting
    ? 'Start Again'
    : kind === 'non-food'
    ? 'Upload Another Photo'
    : meta.canRetrySamePhoto && pendingScanUri
    ? 'Try Again'
    : kind === 'unclear'
    ? 'Retake Photo'
    : 'Try Again';

  const handlePrimary = () => {
    triggerHaptic('light');
    if (isTroubleshooting) {
      handleReturnToScan();
      return;
    }
    if (meta.canRetrySamePhoto && pendingScanUri) {
      router.replace('/food/analyzing');
      return;
    }
    router.replace('/food/camera');
  };

  return (
    <ScreenShell
      topBar={<TopBar variant="inner" title="Scan status" />}
      bottomControls={
        <>
          <AppButton label={primaryLabel} onPress={handlePrimary} />
          {!isTroubleshooting ? (
            <AppButton
              label="Choose Another Photo"
              variant="quiet"
              onPress={chooseAnother}
            />
          ) : null}
          {meta.allowManualEntry ? (
            <AppButton
              label="Enter Dish Manually"
              variant="quiet"
              onPress={() => router.replace('/food/correct')}
            />
          ) : null}
          <AppButton
            label="Return to Scan"
            variant="quiet"
            onPress={handleReturnToScan}
          />
        </>
      }
    >
      <StateCard
        icon="alert"
        eyebrow={meta.eyebrow}
        title={meta.title}
        description={message || meta.fallbackDesc}
      />

      {isTroubleshooting ? (
        <View style={styles.troubleshootList}>
          <ListRow
            leftIcon="alert"
            title="No food detected"
            subtitle="Photo didn't clearly show a prepared dish"
            onPress={() =>
              router.replace({ pathname: '/food/error', params: { kind: 'non-food' } })
            }
          />
          <ListRow
            leftIcon="camera"
            title="Unclear photo or poor lighting"
            subtitle="Blurry, dark, distant, or obstructed dish"
            onPress={() =>
              router.replace({ pathname: '/food/error', params: { kind: 'unclear' } })
            }
          />
          <ListRow
            leftIcon="rotate"
            title="Request failed or offline"
            subtitle="Backend or internet connection issue"
            onPress={() =>
              router.replace({ pathname: '/food/error', params: { kind: 'network' } })
            }
          />
          <ListRow
            leftIcon="settings"
            title="Camera or gallery permission denied"
            subtitle="Open Android app permissions settings"
            onPress={() => Linking.openSettings().catch(() => {})}
          />
        </View>
      ) : null}

      <CalloutCard icon="camera" title={meta.tipTitle} description={meta.tipDesc} />

      <AppDialog
        visible={galleryDeniedVisible}
        icon="image"
        title="Gallery access needed"
        description="Recipic needs permission to view your photos so you can choose a dish photo to analyze."
        primaryLabel="Open Settings"
        onPrimary={() => {
          setGalleryDeniedVisible(false);
          Linking.openSettings().catch(() => {});
        }}
        secondaryLabel="Not Now"
        onSecondary={() => setGalleryDeniedVisible(false)}
      />
    </ScreenShell>
  );
}

const styles = StyleSheet.create({
  troubleshootList: {
    gap: Spacing.sm,
  },
});
