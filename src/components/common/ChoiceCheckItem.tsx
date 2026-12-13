import React from 'react';
import { Pressable, StyleSheet, Text, View } from 'react-native';
import { useTheme } from '@/contexts/ThemeContext';
import { Typography } from '@/constants/typography';
import { Radius } from '@/constants/spacing';
import { Icon } from '@/components/common/Icons';

interface ChoiceCheckItemProps {
  label: string;
  selected: boolean;
  onToggle: () => void;
  subtitle?: string;
}

/**
 * Exact Figma Choice / Check item component (node 2:9828):
 * minHeight 48, rounded-14, tint when selected else surface, rounded-6 square selection mark with + or check.
 */
export function ChoiceCheckItem({ label, selected, onToggle, subtitle }: ChoiceCheckItemProps) {
  const { colors } = useTheme();

  return (
    <Pressable
      onPress={onToggle}
      accessibilityRole="checkbox"
      accessibilityState={{ checked: selected }}
      style={({ pressed }) => [
        styles.row,
        {
          backgroundColor: selected ? colors.tint : colors.surface,
          opacity: pressed ? 0.88 : 1,
        },
      ]}
    >
      <View
        style={[
          styles.checkbox,
          {
            backgroundColor: selected ? colors.orange : colors.card,
            borderColor: selected ? colors.orange : colors.line,
          },
        ]}
      >
        <Icon
          name={selected ? 'check' : 'plus'}
          size={14}
          color={selected ? colors.paper : colors.sub}
        />
      </View>
      <View style={styles.textCol}>
        <Text style={[Typography.rowTitle, { color: colors.ink }]}>{label}</Text>
        {subtitle ? (
          <Text style={[Typography.metaRegular, { color: colors.sub }]}>{subtitle}</Text>
        ) : null}
      </View>
    </Pressable>
  );
}

const styles = StyleSheet.create({
  row: {
    minHeight: 48,
    paddingHorizontal: 14,
    paddingVertical: 10,
    borderRadius: Radius.control,
    flexDirection: 'row',
    alignItems: 'center',
    gap: 12,
    width: '100%',
  },
  checkbox: {
    padding: 3,
    borderRadius: Radius.xs,
    borderWidth: 1,
    alignItems: 'center',
    justifyContent: 'center',
  },
  textCol: {
    flex: 1,
    gap: 2,
  },
});
