import React, { useEffect, useState } from 'react';
import {
  Image,
  ImageSourcePropType,
  Pressable,
  StyleProp,
  StyleSheet,
  Text,
  View,
  ViewStyle,
} from 'react-native';
import { useTheme } from '@/contexts/ThemeContext';
import { Typography } from '@/constants/typography';
import { Radius, Spacing } from '@/constants/spacing';
import { AppButton } from '@/components/buttons/AppButton';
import { Icon } from '@/components/common/Icons';

export interface VideoRecommendationCardProps {
  eyebrow: string;
  title: string;
  subtitle?: string;
  metaText?: string;
  thumbnail?: ImageSourcePropType;
  duration?: string;
  actionLabel?: string;
  onPress: () => void;
  onActionPress?: () => void;
  style?: StyleProp<ViewStyle>;
}

/**
 * Exact Figma Cooking Video Recommendation card (Section 08, nodes 2:84, 2:86, 2:10273).
 * Preserves 16:9 thumbnail framing, never fabricates duration or channel metadata,
 * supports tapping the thumbnail/card for in-app playback while keeping a single
 * Watch on YouTube button for external playback.
 */
export function VideoRecommendationCard({
  eyebrow,
  title,
  subtitle,
  metaText,
  thumbnail,
  duration,
  actionLabel = 'Watch on YouTube',
  onPress,
  onActionPress,
  style,
}: VideoRecommendationCardProps) {
  const { colors } = useTheme();
  const [thumbFailed, setThumbFailed] = useState(false);

  useEffect(() => {
    setThumbFailed(false);
  }, [thumbnail]);

  const handleActionPress = onActionPress ?? onPress;

  return (
    <View
      style={[
        styles.card,
        { backgroundColor: colors.card, borderColor: colors.line },
        style,
      ]}
    >
      <Pressable
        onPress={onPress}
        accessibilityRole="button"
        accessibilityLabel={`Open video player: ${title}`}
        style={({ pressed }) => [
          styles.thumbWrap,
          { backgroundColor: colors.surface, opacity: pressed ? 0.92 : 1 },
        ]}
      >
        {thumbnail && !thumbFailed ? (
          <Image
            source={thumbnail}
            style={styles.thumb}
            resizeMode="cover"
            onError={() => setThumbFailed(true)}
          />
        ) : (
          <View style={[styles.thumbPlaceholder, { backgroundColor: colors.tint }]} />
        )}
        <View style={styles.playOverlay}>
          <View style={[styles.playCircle, { backgroundColor: colors.orange }]}>
            <Icon name="play" size={22} color={colors.paper} filled />
          </View>
        </View>
        {duration ? (
          <View style={styles.durationBadge}>
            <Text style={[Typography.navLabel, { color: colors.paper }]}>{duration}</Text>
          </View>
        ) : null}
      </Pressable>

      <View style={styles.body}>
        <Pressable
          onPress={onPress}
          accessibilityRole="button"
          accessibilityLabel={`Open video player: ${title}`}
          style={({ pressed }) => [styles.detailsPressable, { opacity: pressed ? 0.8 : 1 }]}
        >
          <Text
            style={[Typography.eyebrow, { color: colors.accent }]}
            numberOfLines={1}
            ellipsizeMode="tail"
          >
            {eyebrow}
          </Text>
          <Text style={[Typography.cardTitle, { color: colors.ink }]} numberOfLines={2}>
            {title}
          </Text>
          {metaText ? (
            <Text style={[Typography.meta, { color: colors.sub }]} numberOfLines={1}>
              {metaText}
            </Text>
          ) : null}
          {subtitle ? (
            <Text style={[Typography.hint, { color: colors.sub }]} numberOfLines={3}>
              {subtitle}
            </Text>
          ) : null}
        </Pressable>
        <AppButton label={actionLabel} icon="play" onPress={handleActionPress} />
      </View>
    </View>
  );
}

const styles = StyleSheet.create({
  card: {
    width: '100%',
    borderWidth: 1,
    borderRadius: Radius.card,
    overflow: 'hidden',
  },
  thumbWrap: {
    width: '100%',
    aspectRatio: 16 / 9,
    position: 'relative',
  },
  thumb: {
    width: '100%',
    height: '100%',
  },
  thumbPlaceholder: {
    width: '100%',
    height: '100%',
  },
  playOverlay: {
    position: 'absolute',
    top: 0,
    right: 0,
    bottom: 0,
    left: 0,
    backgroundColor: 'rgba(17, 17, 17, 0.28)',
    alignItems: 'center',
    justifyContent: 'center',
  },
  playCircle: {
    width: 56,
    height: 56,
    borderRadius: 28,
    alignItems: 'center',
    justifyContent: 'center',
  },
  durationBadge: {
    position: 'absolute',
    right: Spacing.componentGap,
    bottom: Spacing.componentGap,
    backgroundColor: 'rgba(17, 17, 17, 0.82)',
    paddingHorizontal: Spacing.sm,
    paddingVertical: 3,
    borderRadius: Radius.xs,
  },
  body: {
    padding: Spacing.cardPadding,
    gap: Spacing.sm,
  },
  detailsPressable: {
    gap: Spacing.sm,
  },
});
