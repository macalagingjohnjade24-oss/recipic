import React from 'react';
import { Modal, Pressable, StyleSheet, Text, View } from 'react-native';
import { useTheme } from '@/contexts/ThemeContext';
import { Typography } from '@/constants/typography';
import { Radius } from '@/constants/spacing';
import { Icon, IconName } from '@/components/common/Icons';
import { AppButton } from '@/components/buttons/AppButton';

interface AppDialogProps {
  visible: boolean;
  icon?: IconName;
  title: string;
  description: string;
  primaryLabel: string;
  onPrimary: () => void;
  secondaryLabel?: string;
  onSecondary?: () => void;
  onRequestClose?: () => void;
  destructive?: boolean;
  children?: React.ReactNode;
}

/**
 * Exact Figma modal dialog card (Section 12, node 2:138):
 * Scrim backdrop, card bg rounded-25, p-20, gap-12, tint rounded-16 icon badge, 24px bold title, 14px body, stacked buttons.
 */
export function AppDialog({
  visible,
  icon = 'alert',
  title,
  description,
  primaryLabel,
  onPrimary,
  secondaryLabel,
  onSecondary,
  onRequestClose,
  destructive = false,
  children,
}: AppDialogProps) {
  const { colors } = useTheme();

  return (
    <Modal
      visible={visible}
      transparent
      animationType="fade"
      onRequestClose={onRequestClose || onSecondary}
    >
      <Pressable
        style={[styles.backdrop, { backgroundColor: colors.scrim }]}
        onPress={onRequestClose || onSecondary}
      >
        <Pressable
          style={[styles.card, { backgroundColor: colors.card }]}
          onPress={(e) => e.stopPropagation()}
        >
          <View style={[styles.badge, { backgroundColor: colors.tint }]}>
            <Icon name={icon} size={24} color={destructive ? colors.bad : colors.accent} />
          </View>
          <Text style={[Typography.dialogTitle, { color: colors.ink }]}>{title}</Text>
          <Text style={[Typography.bodySmall, { color: colors.sub }]}>{description}</Text>
          {children}
          <View style={styles.actions}>
            <AppButton
              label={primaryLabel}
              onPress={onPrimary}
              variant={destructive ? 'danger' : 'primary'}
            />
            {secondaryLabel && onSecondary ? (
              <AppButton label={secondaryLabel} onPress={onSecondary} variant="quiet" />
            ) : null}
          </View>
        </Pressable>
      </Pressable>
    </Modal>
  );
}

const styles = StyleSheet.create({
  backdrop: {
    flex: 1,
    justifyContent: 'center',
    alignItems: 'center',
    paddingHorizontal: 30,
  },
  card: {
    width: '100%',
    maxWidth: 360,
    padding: 20,
    borderRadius: Radius.dialog,
    gap: 12,
  },
  badge: {
    alignSelf: 'flex-start',
    padding: 11,
    borderRadius: Radius.badge,
  },
  actions: {
    width: '100%',
    gap: 8,
    marginTop: 4,
  },
});
