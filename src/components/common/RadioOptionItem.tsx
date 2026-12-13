import React from 'react';
import { Pressable, StyleSheet, Text, View } from 'react-native';
import { useTheme } from '@/contexts/ThemeContext';
import { Typography } from '@/constants/typography';
import { Radius } from '@/constants/spacing';
import { Icon } from '@/components/common/Icons';

interface RadioOptionItemProps {
  title: string;
  subtitle?: string;
  selected: boolean;
  onSelect: () => void;
}

/**
 * Exact Figma single-choice preference group item (nodes 2:11371, 2:11495, 2:11586).
 */
export function RadioOptionItem({ title, subtitle, selected, onSelect }: RadioOptionItemProps) {
  const { colors } = useTheme();

  return (
    <Pressable
      onPress={onSelect}
      accessibilityRole="radio"
      accessibilityState={{ selected }}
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
          styles.radio,
          {
            backgroundColor: selected ? colors.orange : colors.card,
            borderColor: selected ? colors.orange : colors.line,
          },
        ]}
      >
        {selected ? <Icon name="check" size={12} color={colors.paper} /> : null}
      </View>
      <View style={styles.textCol}>
        <Text style={[Typography.rowTitle, { color: colors.ink }]}>{title}</Text>
        {subtitle ? (
          <Text style={[Typography.metaRegular, { color: colors.sub }]}>{subtitle}</Text>
        ) : null}
      </View>
    </Pressable>
  );
}

const styles = StyleSheet.create({
  row: {
    minHeight: 54,
    paddingHorizontal: 14,
    paddingVertical: 11,
    borderRadius: Radius.control,
    flexDirection: 'row',
    alignItems: 'center',
    gap: 12,
    width: '100%',
  },
  radio: {
    width: 22,
    height: 22,
    borderRadius: 11,
    borderWidth: 1.5,
    alignItems: 'center',
    justifyContent: 'center',
  },
  textCol: {
    flex: 1,
    gap: 2,
  },
});
