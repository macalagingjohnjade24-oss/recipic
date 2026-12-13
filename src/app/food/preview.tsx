import React, { useState } from 'react';
import { Image, StyleSheet, View } from 'react-native';
import { useRouter } from 'expo-router';
import * as ImagePicker from 'expo-image-picker';
import * as Linking from 'expo-linking';
import { useApp } from '@/contexts/AppContext';
import { Radius, Spacing } from '@/constants/spacing';
import {
  AppButton,
  AppDialog,
  ScreenIntro,
  ScreenShell,
  StateCard,
  TopBar,
} from '@/components';

/**
 * Exact Figma Photo Preview screen (Section 04, nodes 2:30 Light / 2:31 Dark / 2:3456 Alternate)
 * + Discard Photo confirmation dialog (node 2:140).
 */
export default function PhotoPreviewScreen() {
  const { pendingScanUri, setPendingScanUri, setLastScanResult, clearTransientScan, triggerHaptic } =
    useApp();
  const router = useRouter();
  const [discardVisible, setDiscardVisible] = useState(false);
  const [imageLoadFailed, setImageLoadFailed] = useState(false);
  const [galleryDeniedVisible, setGalleryDeniedVisible] = useState(false);

  const handleChooseAnother = async () => {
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
        setImageLoadFailed(false);
        setLastScanResult(null);
        setPendingScanUri(res.assets[0].uri);
      }
    } catch {
      triggerHaptic('error');
      setImageLoadFailed(true);
    }
  };

  const handleAnalyze = () => {
    triggerHaptic('medium');
    if (!pendingScanUri || imageLoadFailed) {
      router.replace('/(tabs)/scan');
      return;
    }
    router.push('/food/analyzing');
  };

  const hasValidPhoto = Boolean(pendingScanUri) && !imageLoadFailed;

  return (
    <ScreenShell
      topBar={
        <TopBar
          variant="inner"
          title="Photo preview"
          onBack={() => {
            if (hasValidPhoto) {
              setDiscardVisible(true);
            } else {
              clearTransientScan();
              router.replace('/(tabs)/scan');
            }
          }}
        />
      }
      bottomControls={
        hasValidPhoto ? (
          <AppButton label="Analyze Food" onPress={handleAnalyze} />
        ) : (
          <AppButton label="Open Camera" onPress={() => router.replace('/food/camera')} />
        )
      }
    >
      <ScreenIntro
        eyebrow="REVIEW YOUR PHOTO"
        title={hasValidPhoto ? 'Ready to analyze?' : 'No photo selected'}
        subtitle={
          hasValidPhoto
            ? 'Make sure the dish is clear and centered.'
            : 'Take a photo or choose one from your gallery to identify a dish.'
        }
      />

      {hasValidPhoto && pendingScanUri ? (
        <Image
          source={{ uri: pendingScanUri }}
          style={styles.photo}
          resizeMode="cover"
          onError={() => setImageLoadFailed(true)}
        />
      ) : (
        <StateCard
          icon="image"
          eyebrow="INVALID IMAGE"
          title="Photo could not be loaded"
          description="The selected image is unavailable or unsupported. Retake a photo or pick another image from your gallery."
        />
      )}

      <View style={styles.altRow}>
        <AppButton
          label="Retake"
          variant="quiet"
          fullWidth={false}
          style={styles.halfBtn}
          onPress={() => router.replace('/food/camera')}
        />
        <AppButton
          label="Choose Another Photo"
          variant="quiet"
          fullWidth={false}
          style={styles.halfBtn}
          onPress={handleChooseAnother}
        />
      </View>

      <AppDialog
        visible={discardVisible}
        icon="close"
        title="Discard this photo?"
        description="You can take a new photo or choose another image from your gallery."
        primaryLabel="Discard Photo"
        onPrimary={() => {
          setDiscardVisible(false);
          clearTransientScan();
          router.replace('/(tabs)/scan');
        }}
        secondaryLabel="Keep Photo"
        onSecondary={() => setDiscardVisible(false)}
      />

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
  photo: {
    width: '100%',
    height: 350,
    borderRadius: Radius.card,
  },
  altRow: {
    flexDirection: 'row',
    gap: Spacing.sm,
    width: '100%',
  },
  halfBtn: {
    flex: 1,
    minWidth: 0,
  },
});
