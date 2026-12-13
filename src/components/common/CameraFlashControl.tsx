import React from 'react';
import { Pressable, StyleProp, StyleSheet, ViewStyle } from 'react-native';
import { useTheme } from '@/contexts/ThemeContext';
import { ComponentMetrics } from '@/constants/spacing';
import { Icon } from '@/components/common/Icons';

export interface CameraFlashControlProps {
  enabled: boolean;
  onToggle: () => void;
  style?: StyleProp<ViewStyle>;
}

/**
 * Exact Figma Camera Flash control (node 2:11635):
 * 41x41 circular button (p-10, radius 20), 21px flash icon, #111 when off, orange when on.
 */
export function CameraFlashControl({
  enabled,
  onToggle,
  style,
}: CameraFlashControlProps) {
  const { colors } = useTheme();

  return (
    <Pressable
      onPress={onToggle}
      accessibilityRole="switch"
      accessibilityLabel={enabled ? 'Turn camera flash off' : 'Turn camera flash on'}
      accessibilityState={{ checked: enabled }}
      style={({ pressed }) => [
        styles.button,
        {
          backgroundColor: enabled
            ? pressed
              ? colors.accent
              : colors.orange
            : colors.bannerBase,
          opacity: pressed && !enabled ? 0.8 : 1,
        },
        style,
      ]}
    >
      <Icon name="flash" size={21} color={colors.paper} />
    </Pressable>
  );
}

const styles = StyleSheet.create({
  button: {
    width: ComponentMetrics.flashButtonSize,
    height: ComponentMetrics.flashButtonSize,
    borderRadius: 20,
    padding: 10,
    alignItems: 'center',
    justifyContent: 'center',
  },
});
