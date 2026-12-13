import React, { useRef, useState } from 'react';
import { ActivityIndicator, Pressable, StyleSheet, Text, View } from 'react-native';
import { useRouter } from 'expo-router';
import { CameraView, CameraType, FlashMode, useCameraPermissions } from 'expo-camera';
import * as Linking from 'expo-linking';
import { useSafeAreaInsets } from 'react-native-safe-area-context';
import { useTheme } from '@/contexts/ThemeContext';
import { useApp } from '@/contexts/AppContext';
import { Typography } from '@/constants/typography';
import { Spacing } from '@/constants/spacing';
import {
  AppButton,
  CameraFlashControl,
  Icon,
  IconButton,
  PhotoLibraryControl,
  ScreenShell,
  StateCard,
  TopBar,
} from '@/components';

/**
 * Exact Figma Camera viewfinder (Section 04, nodes 2:26 Light / 2:27 Dark / 2:3452 Alternate)
 * + Camera Permission (2:150) & Permission Denied (2:180) + camera mount error fallback.
 */
export default function CameraScreen() {
  const { colors } = useTheme();
  const { setPendingScanUri, setLastScanResult, triggerHaptic } = useApp();
  const router = useRouter();
  const insets = useSafeAreaInsets();

  const [permission, requestPermission] = useCameraPermissions();
  const cameraRef = useRef<CameraView>(null);
  const [facing, setFacing] = useState<CameraType>('back');
  const [flash, setFlash] = useState<FlashMode>('off');
  const [capturing, setCapturing] = useState(false);
  const [cameraError, setCameraError] = useState<string | null>(null);

  const openGallery = () => {
    triggerHaptic('light');
    router.replace('/food/gallery');
  };

  const handleCapture = async () => {
    if (!cameraRef.current || capturing) return;
    setCapturing(true);
    setCameraError(null);
    triggerHaptic('medium');
    try {
      const photo = await cameraRef.current.takePictureAsync({
        quality: 0.85,
      });
      if (photo?.uri) {
        setLastScanResult(null);
        setPendingScanUri(photo.uri);
        router.replace('/food/preview');
      } else {
        setCameraError('Could not capture a photo. Please try again or upload from your gallery.');
        triggerHaptic('error');
      }
    } catch {
      setCameraError('Camera capture failed. Please try again or choose a photo from your gallery.');
      triggerHaptic('error');
    } finally {
      setCapturing(false);
    }
  };

  if (!permission) {
    return (
      <View style={[styles.centered, { backgroundColor: colors.bg }]}>
        <ActivityIndicator size="large" color={colors.orange} />
      </View>
    );
  }

  // Permission not yet granted / denied / permanently unavailable (Figma 2:150, 2:180)
  if (!permission.granted) {
    const permanentlyDenied = permission.status === 'denied' && !permission.canAskAgain;
    return (
      <ScreenShell
        topBar={<TopBar variant="inner" title="Camera permission" />}
        bottomControls={
          <>
            {permanentlyDenied ? (
              <AppButton
                label="Open Device Settings"
                onPress={() => Linking.openSettings().catch(() => {})}
              />
            ) : (
              <AppButton
                label="Allow Camera Access"
                onPress={() => {
                  triggerHaptic('light');
                  requestPermission();
                }}
              />
            )}
            <AppButton label="Upload from Gallery" variant="quiet" onPress={openGallery} />
            <AppButton label="Back to Scan" variant="quiet" onPress={() => router.back()} />
          </>
        }
      >
        <StateCard
          icon="camera"
          eyebrow={permanentlyDenied ? 'PERMISSION DENIED' : 'CAMERA ACCESS'}
          title={permanentlyDenied ? 'Camera access is turned off' : 'Allow camera to scan food'}
          description={
            permanentlyDenied
              ? 'Recipic needs camera permission to photograph dishes. Enable Camera access in Android settings or choose a photo from your gallery.'
              : 'Recipic uses your camera to take a clear photo of your dish and identify recipes. Your photos are only analyzed when you tap Analyze Food.'
          }
        />
      </ScreenShell>
    );
  }

  // Camera hardware unavailable or initialization error
  if (cameraError) {
    return (
      <ScreenShell
        topBar={<TopBar variant="inner" title="Camera" />}
        bottomControls={
          <>
            <AppButton label="Retry Camera" onPress={() => setCameraError(null)} />
            <AppButton label="Upload from Gallery" variant="quiet" onPress={openGallery} />
          </>
        }
      >
        <StateCard
          icon="alert"
          eyebrow="CAMERA UNAVAILABLE"
          title="Camera could not start"
          description={cameraError}
        />
      </ScreenShell>
    );
  }

  return (
    <View style={[styles.root, { backgroundColor: colors.bg }]}>
      {/* Live Camera Viewfinder */}
      <View
        style={[
          styles.viewfinder,
          { backgroundColor: colors.bannerBase, paddingTop: insets.top },
        ]}
      >
        <CameraView
          ref={cameraRef}
          style={StyleSheet.absoluteFill}
          facing={facing}
          flash={flash}
          onMountError={(e) => {
            setCameraError(
              e?.message ||
                'Unable to initialize the camera on this device. You can still upload a photo from your gallery.'
            );
          }}
        />

        {/* Top scrim & toolbar */}
        <View style={[styles.topScrim, { paddingTop: insets.top + Spacing.sm }]}>
          <IconButton
            icon="close"
            variant="dark"
            size={41}
            iconSize={21}
            rounded="pill"
            accessibilityLabel="Close camera"
            onPress={() => router.back()}
          />

          <CameraFlashControl
            enabled={flash === 'on'}
            onToggle={() => {
              triggerHaptic('light');
              setFlash((f) => (f === 'off' ? 'on' : 'off'));
            }}
          />
        </View>

        {/* Centered Framing Reticle & Hint Pill */}
        <View style={styles.reticleArea} pointerEvents="none">
          <Icon name="scan" size={215} color={colors.paper} strokeWidth={1.6} />
          <View style={styles.hintPill}>
            <Text style={[Typography.hintSemiBold, { color: colors.paper }]}>
              {facing === 'front'
                ? 'Front camera · switch to rear for dishes'
                : 'Place one dish inside the frame'}
            </Text>
          </View>
        </View>
      </View>

      {/* Bottom Camera Controls Bar (exact Figma layout: Gallery, Shutter, Switch Camera) */}
      <View
        style={[
          styles.controlsBar,
          {
            backgroundColor: colors.bg,
            paddingBottom: Math.max(insets.bottom, 18),
          },
        ]}
      >
        <PhotoLibraryControl
          onPress={openGallery}
          disabled={capturing}
          accessibilityLabel="Open gallery"
        />

        <Pressable
          onPress={handleCapture}
          disabled={capturing}
          accessibilityRole="button"
          accessibilityLabel="Capture food photo"
          accessibilityState={{ disabled: capturing, busy: capturing }}
          style={({ pressed }) => [
            styles.shutterOuter,
            {
              backgroundColor: colors.surface,
              borderColor: colors.accent,
              opacity: capturing ? 0.65 : pressed ? 0.85 : 1,
            },
          ]}
        >
          <View style={[styles.shutterInner, { backgroundColor: colors.orange }]}>
            {capturing ? <ActivityIndicator size="small" color={colors.paper} /> : null}
          </View>
        </Pressable>

        <IconButton
          icon="rotate"
          variant="surface"
          size={46}
          iconSize={22}
          disabled={capturing}
          accessibilityLabel="Switch camera"
          onPress={() => {
            triggerHaptic('light');
            setFacing((prev) => (prev === 'back' ? 'front' : 'back'));
          }}
        />
      </View>
    </View>
  );
}

const styles = StyleSheet.create({
  centered: {
    flex: 1,
    alignItems: 'center',
    justifyContent: 'center',
  },
  root: {
    flex: 1,
  },
  viewfinder: {
    flex: 1,
    position: 'relative',
    justifyContent: 'center',
  },
  topScrim: {
    position: 'absolute',
    top: 0,
    left: 0,
    right: 0,
    backgroundColor: 'rgba(17, 17, 17, 0.56)',
    paddingHorizontal: Spacing.base,
    paddingBottom: Spacing.md,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    zIndex: 10,
  },
  reticleArea: {
    alignItems: 'center',
    justifyContent: 'center',
    gap: 28,
  },
  hintPill: {
    backgroundColor: 'rgba(17, 17, 17, 0.85)',
    paddingHorizontal: 22,
    paddingVertical: 10,
    borderRadius: 20,
  },
  controlsBar: {
    paddingHorizontal: Spacing.screenHorizontal,
    paddingTop: 14,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
  },
  shutterOuter: {
    width: 63,
    height: 63,
    borderRadius: 32,
    borderWidth: 1.5,
    padding: 6,
    alignItems: 'center',
    justifyContent: 'center',
  },
  shutterInner: {
    width: 49,
    height: 49,
    borderRadius: 25,
    alignItems: 'center',
    justifyContent: 'center',
  },
});
