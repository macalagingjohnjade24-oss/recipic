import React, { useMemo, useState } from 'react';
import { Image, Pressable, StyleSheet, View } from 'react-native';
import { useRouter } from 'expo-router';
import * as ImagePicker from 'expo-image-picker';
import * as Linking from 'expo-linking';
import { useTheme } from '@/contexts/ThemeContext';
import { useApp } from '@/contexts/AppContext';
import { Radius, Spacing } from '@/constants/spacing';
import {
  AppButton,
  AppDialog,
  CalloutCard,
  Icon,
  ScreenIntro,
  ScreenShell,
  StateCard,
  TopBar,
} from '@/components';

interface GalleryItem {
  id: string;
  uri: string;
  label: string;
}

/**
 * Exact Figma Gallery Selection screen (Section 04, nodes 2:28 Light / 2:29 Dark / 2:3454 Alternate).
 * Uses Expo Go-compatible `expo-image-picker` to pick real device photos (Android Expo Go restricts
 * full background album enumeration without a custom dev build) and displays selected & recent local
 * dish photos in the approved 2-column 135px rounded grid with circular selection checkmarks.
 */
export default function GallerySelectionScreen() {
  const { colors } = useTheme();
  const { scanHistory, setPendingScanUri, setLastScanResult, triggerHaptic } = useApp();
  const router = useRouter();

  const [pickedItems, setPickedItems] = useState<GalleryItem[]>([]);
  const [selectedUri, setSelectedUri] = useState<string | null>(null);
  const [brokenUris, setBrokenUris] = useState<Record<string, boolean>>({});
  const [galleryDeniedVisible, setGalleryDeniedVisible] = useState(false);
  const [pickerErrorVisible, setPickerErrorVisible] = useState(false);

  const galleryItems = useMemo<GalleryItem[]>(() => {
    const seen = new Set<string>();
    const list: GalleryItem[] = [];

    for (const item of pickedItems) {
      if (!seen.has(item.uri) && !brokenUris[item.uri]) {
        seen.add(item.uri);
        list.push(item);
      }
    }

    for (const rec of scanHistory) {
      if (rec.imageUri && !seen.has(rec.imageUri) && !brokenUris[rec.imageUri]) {
        seen.add(rec.imageUri);
        list.push({
          id: `history-${rec.id}`,
          uri: rec.imageUri,
          label: rec.dishName,
        });
      }
    }

    return list;
  }, [pickedItems, scanHistory, brokenUris]);

  const handleBrowseDevicePhotos = async () => {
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

      const result = await ImagePicker.launchImageLibraryAsync({
        mediaTypes: ['images'],
        allowsEditing: false,
        quality: 0.9,
      });

      if (!result.canceled && result.assets[0]?.uri) {
        const uri = result.assets[0].uri;
        setPickedItems((prev) => [
          { id: `picked-${Date.now()}`, uri, label: 'Selected dish photo' },
          ...prev.filter((item) => item.uri !== uri),
        ]);
        setSelectedUri(uri);
        triggerHaptic('success');
      }
    } catch {
      triggerHaptic('error');
      setPickerErrorVisible(true);
    }
  };

  const handleConfirm = () => {
    if (!selectedUri) return;
    triggerHaptic('medium');
    setLastScanResult(null);
    setPendingScanUri(selectedUri);
    router.replace('/food/preview');
  };

  return (
    <ScreenShell
      topBar={<TopBar variant="inner" title="Select a photo" />}
      bottomControls={
        <>
          <AppButton
            label="Confirm Selection"
            disabled={!selectedUri}
            onPress={handleConfirm}
          />
          <AppButton label="Cancel" variant="quiet" onPress={() => router.back()} />
        </>
      }
    >
      <ScreenIntro
        eyebrow="PHOTO PICKER"
        title="Your gallery"
        subtitle="Choose one clear image of the dish."
      />

      <AppButton
        label={galleryItems.length > 0 ? 'Browse More Device Photos' : 'Browse Device Photos'}
        variant="quiet"
        icon="image"
        onPress={handleBrowseDevicePhotos}
      />

      {galleryItems.length === 0 ? (
        <StateCard
          icon="image"
          eyebrow="ANDROID PHOTO PICKER"
          title="Select a dish photo from your phone"
          description="Tap Browse Device Photos above to open your Android photo library, then confirm your selection."
        />
      ) : (
        <View style={styles.grid}>
          {galleryItems.map((item) => {
            const isSelected = selectedUri === item.uri;
            return (
              <Pressable
                key={item.id}
                onPress={() => {
                  triggerHaptic('light');
                  setSelectedUri(item.uri);
                }}
                accessibilityRole="button"
                accessibilityLabel={item.label}
                accessibilityState={{ selected: isSelected }}
                style={({ pressed }) => [
                  styles.tile,
                  {
                    backgroundColor: colors.surface,
                    borderColor: isSelected ? colors.orange : colors.line,
                    borderWidth: isSelected ? 2 : 1,
                    opacity: pressed ? 0.88 : 1,
                  },
                ]}
              >
                <Image
                  source={{ uri: item.uri }}
                  style={styles.thumb}
                  resizeMode="cover"
                  onError={() =>
                    setBrokenUris((prev) => ({
                      ...prev,
                      [item.uri]: true,
                    }))
                  }
                />
                {isSelected ? (
                  <View
                    style={[
                      styles.checkBadge,
                      { backgroundColor: colors.orange },
                    ]}
                  >
                    <Icon name="check" size={15} color={colors.paper} strokeWidth={2.5} />
                  </View>
                ) : null}
              </Pressable>
            );
          })}
        </View>
      )}

      <CalloutCard
        icon="camera"
        title="For the best match"
        description="Choose a bright, focused photo with one dish centered in the frame."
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

      <AppDialog
        visible={pickerErrorVisible}
        icon="alert"
        title="Could not open gallery"
        description="Something went wrong while opening your photo library. Try again or use the camera instead."
        primaryLabel="Open Camera"
        onPrimary={() => {
          setPickerErrorVisible(false);
          router.replace('/food/camera');
        }}
        secondaryLabel="Close"
        onSecondary={() => setPickerErrorVisible(false)}
      />
    </ScreenShell>
  );
}

const styles = StyleSheet.create({
  grid: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    gap: Spacing.componentGap,
    width: '100%',
  },
  tile: {
    width: '48%',
    flexGrow: 1,
    minWidth: 140,
    height: 135,
    borderRadius: Radius.badge,
    overflow: 'hidden',
    position: 'relative',
  },
  thumb: {
    width: '100%',
    height: '100%',
  },
  checkBadge: {
    position: 'absolute',
    top: 9,
    right: 9,
    width: 27,
    height: 27,
    borderRadius: 14,
    alignItems: 'center',
    justifyContent: 'center',
  },
});
