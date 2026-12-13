import React from 'react';
import { Pressable, StyleProp, StyleSheet, Text, View, ViewStyle } from 'react-native';
import { useTheme } from '@/contexts/ThemeContext';
import { Typography } from '@/constants/typography';
import { Radius, Spacing } from '@/constants/spacing';
import { Icon } from '@/components/common/Icons';

export interface CookingStepIndicatorProps {
  totalSteps: number;
  currentStepIndex: number;
  eyebrow?: string;
}

/**
 * Exact Figma Cooking Mode segmented step indicator (node 2:56).
 */
export function CookingStepIndicator({
  totalSteps,
  currentStepIndex,
  eyebrow,
}: CookingStepIndicatorProps) {
  const { colors } = useTheme();
  const count = Math.max(1, totalSteps);

  return (
    <View style={styles.stepWrap}>
      {eyebrow ? (
        <Text style={[Typography.eyebrow, { color: colors.accent }]}>{eyebrow}</Text>
      ) : null}
      <View style={styles.segmentRow}>
        {Array.from({ length: count }).map((_, idx) => (
          <View
            key={idx}
            style={[
              styles.segment,
              {
                backgroundColor: idx <= currentStepIndex ? colors.orange : colors.line,
              },
            ]}
          />
        ))}
      </View>
    </View>
  );
}

export interface RecipeStatTileProps {
  value: string;
  actionLabel: string;
  onPress?: () => void;
  style?: StyleProp<ViewStyle>;
}

/**
 * Exact Figma Recipe Details stat tile (4 servings / ₱228 est., node 2:45).
 */
export function RecipeStatTile({
  value,
  actionLabel,
  onPress,
  style,
}: RecipeStatTileProps) {
  const { colors } = useTheme();

  return (
    <Pressable
      onPress={onPress}
      disabled={!onPress}
      accessibilityRole={onPress ? 'button' : 'none'}
      style={({ pressed }) => [
        styles.statTile,
        {
          backgroundColor: colors.surface,
          opacity: pressed && onPress ? 0.85 : 1,
        },
        style,
      ]}
    >
      <Text style={[Typography.cardTitle, { color: colors.ink }]}>{value}</Text>
      <Text style={[Typography.link, { color: colors.accent }]}>{actionLabel}</Text>
    </Pressable>
  );
}

export interface TimerDisplayCardProps {
  formattedTime: string;
  statusLabel: string;
  completed?: boolean;
}

/**
 * Exact Figma Cooking Timer readout card (node 2:58):
 * warm tint rounded-24, py-36 px-20, rounded-19 clock/check badge, 62/69 bold timer digits.
 */
export function TimerDisplayCard({
  formattedTime,
  statusLabel,
  completed = false,
}: TimerDisplayCardProps) {
  const { colors } = useTheme();
  const accentColor = completed ? colors.good : colors.accent;

  return (
    <View style={[styles.timerCard, { backgroundColor: colors.tint }]}>
      <View style={[styles.timerBadge, { backgroundColor: colors.card }]}>
        <Icon name={completed ? 'check' : 'clock'} size={32} color={accentColor} />
      </View>
      <Text style={[Typography.timerReadout, { color: colors.ink }]}>
        {formattedTime}
      </Text>
      <Text style={[Typography.rowTitle, { color: accentColor }]}>{statusLabel}</Text>
    </View>
  );
}

const styles = StyleSheet.create({
  stepWrap: {
    width: '100%',
    gap: Spacing.componentGap,
  },
  segmentRow: {
    flexDirection: 'row',
    gap: 6,
    width: '100%',
  },
  segment: {
    flex: 1,
    height: 6,
    borderRadius: 4,
  },
  statTile: {
    flex: 1,
    padding: Spacing.cardPadding,
    borderRadius: Radius.bubble,
    gap: Spacing.xs,
  },
  timerCard: {
    width: '100%',
    paddingHorizontal: Spacing.dialogPadding,
    paddingVertical: 36,
    borderRadius: Radius.feature,
    alignItems: 'center',
    gap: Spacing.sm,
  },
  timerBadge: {
    padding: Spacing.base,
    borderRadius: Radius.iconTile,
  },
});
