import React from 'react';
import {
  Image,
  ImageSourcePropType,
  StyleProp,
  StyleSheet,
  View,
  ViewStyle,
} from 'react-native';
import { useTheme } from '@/contexts/ThemeContext';
import { Radius } from '@/constants/spacing';
import { Icon } from '@/components/common/Icons';

export interface FoodImageCardProps {
  source: ImageSourcePropType;
  height?: number;
  showScanReticle?: boolean;
  style?: StyleProp<ViewStyle>;
}

/**
 * Reusable rounded-20 food photography card (Onboarding, Scan Landing, Preview, Recipe Details, Cooking Mode).
 */
export function FoodImageCard({
  source,
  height = 224,
  showScanReticle = false,
  style,
}: FoodImageCardProps) {
  const { colors } = useTheme();

  return (
    <View style={[styles.wrap, { height }, style]}>
      <Image source={source} style={styles.image} resizeMode="cover" />
      {showScanReticle ? (
        <View style={styles.reticleOverlay}>
          <Icon name="scan" size={76} color={colors.paper} strokeWidth={2.0} />
        </View>
      ) : null}
    </View>
  );
}

const styles = StyleSheet.create({
  wrap: {
    width: '100%',
    borderRadius: Radius.card,
    overflow: 'hidden',
    position: 'relative',
  },
  image: {
    width: '100%',
    height: '100%',
  },
  reticleOverlay: {
    position: 'absolute',
    top: 0,
    right: 0,
    bottom: 0,
    left: 0,
    backgroundColor: 'rgba(17, 17, 17, 0.18)',
    alignItems: 'center',
    justifyContent: 'center',
  },
});
