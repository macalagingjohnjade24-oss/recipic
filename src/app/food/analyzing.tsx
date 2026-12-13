import React, { useEffect, useRef, useState } from 'react';
import { Animated, Image, StyleSheet, View } from 'react-native';
import { useRouter } from 'expo-router';
import { useTheme } from '@/contexts/ThemeContext';
import { useApp } from '@/contexts/AppContext';
import { Radius } from '@/constants/spacing';
import {
  analyzeFoodPhoto,
  createScanId,
  persistLocalImage,
} from '@/services/foodRecognitionService';
import { ApiError } from '@/services/api';
import { AppButton, ScreenShell, StateCard, TopBar } from '@/components';

/**
 * Exact Figma Analyzing Food screen (Section 04, nodes 2:32 Light / 2:33 Dark).
 * Performs image preprocessing, submits to backend Gemini vision endpoint,
 * routes non-food/unclear/error states without saving failed scans,
 * and hands off validated results with a stable scanId to Food Identification Result.
 */
export default function AnalyzingFoodScreen() {
  const { colors } = useTheme();
  const { pendingScanUri, preferences, setLastScanResult, triggerHaptic } = useApp();
  const router = useRouter();
  const cancelledRef = useRef(false);
  const progressAnim = useRef(new Animated.Value(0.18)).current;
  const [statusNote, setStatusNote] = useState(
    'Looking for visual clues and comparing dishes. This may take a moment.'
  );

  useEffect(() => {
    const loop = Animated.loop(
      Animated.sequence([
        Animated.timing(progressAnim, {
          toValue: 0.85,
          duration: 1400,
          useNativeDriver: false,
        }),
        Animated.timing(progressAnim, {
          toValue: 0.32,
          duration: 900,
          useNativeDriver: false,
        }),
      ])
    );
    loop.start();
    return () => loop.stop();
  }, [progressAnim]);

  useEffect(() => {
    cancelledRef.current = false;

    const run = async () => {
      if (!pendingScanUri) {
        router.replace('/(tabs)/scan');
        return;
      }

      try {
        setStatusNote('Optimizing your photo and asking Recipic AI to identify the dish…');
        const result = await analyzeFoodPhoto({
          imageUri: pendingScanUri,
          language: preferences.language,
        });

        if (cancelledRef.current) return;

        // Non-food classification -> never save to scan history, never generate a recipe
        if (result.status === 'non_food' || !result.isFood) {
          triggerHaptic('error');
          router.replace({
            pathname: '/food/error',
            params: {
              kind: 'non-food',
              message:
                result.uncertaintyNote ||
                'Try uploading a clear photograph of food.',
            },
          });
          return;
        }

        // Unclear classification -> preserve image for guidance & retake
        if (result.status === 'unclear' || !result.dishName) {
          triggerHaptic('error');
          router.replace({
            pathname: '/food/error',
            params: {
              kind: 'unclear',
              message:
                result.uncertaintyNote ||
                'Move to brighter light, hold your phone steady, and keep one dish centered in the frame.',
            },
          });
          return;
        }

        // Unsupported image status
        if (result.status === 'unsupported') {
          triggerHaptic('error');
          router.replace({
            pathname: '/food/error',
            params: {
              kind: 'unsupported',
              message: 'Please select a JPEG, PNG, or WebP photograph of food.',
            },
          });
          return;
        }

        // Persist original photo copy locally so Scan History thumbnails survive restarts
        const storedUri = await persistLocalImage(pendingScanUri, 'scan');
        const scanId = createScanId();
        setLastScanResult({
          ...result,
          scanId,
          imageUri: storedUri,
          source: 'ai',
          confirmed: false,
        });

        triggerHaptic('success');
        router.replace('/food/result');
      } catch (err) {
        if (cancelledRef.current) return;
        triggerHaptic('error');
        if (err instanceof ApiError) {
          const kind =
            err.code === 'TIMEOUT'
              ? 'timeout'
              : err.code === 'NETWORK_UNAVAILABLE'
              ? 'network'
              : err.code === 'AI_NOT_CONFIGURED'
              ? 'config'
              : err.code === 'RATE_LIMITED'
              ? 'rate-limit'
              : err.code === 'VALIDATION_ERROR'
              ? 'unsupported'
              : 'error';
          router.replace({
            pathname: '/food/error',
            params: { kind, message: err.message },
          });
        } else {
          router.replace({
            pathname: '/food/error',
            params: {
              kind: 'error',
              message: 'Your photo can be analyzed again. Check your connection before retrying.',
            },
          });
        }
      }
    };

    run();

    return () => {
      cancelledRef.current = true;
    };
  }, [pendingScanUri, preferences.language, router, setLastScanResult, triggerHaptic]);

  const barWidth = progressAnim.interpolate({
    inputRange: [0, 1],
    outputRange: ['0%', '100%'],
  });

  return (
    <ScreenShell
      topBar={
        <TopBar
          variant="inner"
          title="Analyzing"
          onBack={() => {
            cancelledRef.current = true;
            router.replace('/food/preview');
          }}
        />
      }
      bottomControls={
        <AppButton
          label="Cancel"
          variant="quiet"
          onPress={() => {
            cancelledRef.current = true;
            router.replace('/food/preview');
          }}
        />
      }
    >
      {pendingScanUri ? (
        <Image
          source={{ uri: pendingScanUri }}
          style={styles.photo}
          resizeMode="cover"
        />
      ) : null}

      <StateCard
        icon="scan"
        loading
        eyebrow="AI FOOD RECOGNITION"
        title="Analyzing your food..."
        description={statusNote}
      />

      <View style={[styles.progressTrack, { backgroundColor: colors.surface }]}>
        <Animated.View
          style={[
            styles.progressFill,
            { backgroundColor: colors.orange, width: barWidth },
          ]}
        />
      </View>
    </ScreenShell>
  );
}

const styles = StyleSheet.create({
  photo: {
    width: '100%',
    height: 292,
    borderRadius: Radius.card,
  },
  progressTrack: {
    width: '100%',
    height: 7,
    borderRadius: 9,
    overflow: 'hidden',
  },
  progressFill: {
    height: 7,
    borderRadius: 9,
  },
});
