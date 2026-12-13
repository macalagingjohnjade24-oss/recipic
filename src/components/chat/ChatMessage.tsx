import React from 'react';
import { ActivityIndicator, StyleProp, StyleSheet, Text, View, ViewStyle } from 'react-native';
import { useTheme } from '@/contexts/ThemeContext';
import { Typography } from '@/constants/typography';
import { Radius, Spacing } from '@/constants/spacing';
import { ChatErrorKind } from '@/types';
import { AppButton } from '@/components/buttons/AppButton';

export interface ChatMessageBubbleProps {
  message: string;
  speaker: 'user' | 'assistant';
  error?: boolean;
  errorKind?: ChatErrorKind;
  onRetry?: () => void;
  retryLabel?: string;
  style?: StyleProp<ViewStyle>;
}

const ERROR_HEADER_BY_KIND: Record<ChatErrorKind, { eyebrow: string; title: string }> = {
  offline: {
    eyebrow: 'NETWORK STATUS',
    title: "You're offline",
  },
  config: {
    eyebrow: 'AI SETUP REQUIRED',
    title: 'AI assistant is not configured',
  },
  'rate-limit': {
    eyebrow: 'SERVICE BUSY',
    title: 'Assistant is temporarily busy',
  },
  timeout: {
    eyebrow: 'REQUEST TIMED OUT',
    title: "Couldn't get an answer.",
  },
  error: {
    eyebrow: 'REQUEST FAILED',
    title: "Couldn't get an answer.",
  },
};

/**
 * Exact Figma Chat Message component (node 2:315) + Chat Error (2:79) & Connection Error (2:81):
 * rounded-18, padding 14, User in tint aligned right, Assistant in surface aligned left.
 */
export function ChatMessageBubble({
  message,
  speaker,
  error = false,
  errorKind = 'error',
  onRetry,
  retryLabel = 'Try Again',
  style,
}: ChatMessageBubbleProps) {
  const { colors } = useTheme();
  const isUser = speaker === 'user';

  if (error) {
    const header = ERROR_HEADER_BY_KIND[errorKind] || ERROR_HEADER_BY_KIND.error;
    return (
      <View
        style={[
          styles.bubble,
          styles.assistantAlign,
          { backgroundColor: colors.tint },
          style,
        ]}
      >
        <Text style={[Typography.eyebrow, { color: colors.bad }]}>{header.eyebrow}</Text>
        <Text style={[Typography.calloutTitle, { color: colors.ink }]}>{header.title}</Text>
        <Text style={[Typography.bodySmall, { color: colors.sub }]}>{message}</Text>
        {onRetry ? (
          <AppButton
            label={retryLabel}
            variant="quiet"
            fullWidth={false}
            style={styles.retryBtn}
            onPress={onRetry}
          />
        ) : null}
      </View>
    );
  }

  return (
    <View
      style={[
        styles.bubble,
        isUser ? styles.userAlign : styles.assistantAlign,
        {
          backgroundColor: isUser ? colors.tint : colors.surface,
        },
        style,
      ]}
    >
      <Text
        style={[
          isUser ? Typography.rowTitle : Typography.bodySmall,
          { color: colors.ink },
        ]}
      >
        {message}
      </Text>
    </View>
  );
}

export interface AssistantTypingBubbleProps {
  label?: string;
  subtitle?: string;
  state?: 'typing' | 'loading';
}

/**
 * Exact Figma Assistant Typing (2:69) & Assistant Loading (2:71) indicators.
 */
export function AssistantTypingBubble({
  label,
  subtitle,
  state = 'typing',
}: AssistantTypingBubbleProps) {
  const { colors } = useTheme();
  const heading =
    label ?? (state === 'loading' ? 'Finding a recipe for you…' : 'Recipic is typing…');
  const detail =
    subtitle ??
    (state === 'loading'
      ? 'Checking pantry staples and beginner-friendly options.'
      : 'Reading your question.');

  return (
    <View style={[styles.statusBubble, { backgroundColor: colors.surface }]}>
      <ActivityIndicator size="small" color={colors.orange} />
      <View style={styles.statusCopy}>
        <Text style={[Typography.rowTitle, { color: colors.ink }]}>{heading}</Text>
        <Text style={[Typography.meta, { color: colors.sub }]}>{detail}</Text>
      </View>
    </View>
  );
}

const styles = StyleSheet.create({
  bubble: {
    padding: Spacing.cardPadding,
    borderRadius: Radius.bubble,
    gap: Spacing.xs,
  },
  userAlign: {
    alignSelf: 'flex-end',
    maxWidth: '84%',
  },
  assistantAlign: {
    alignSelf: 'flex-start',
    maxWidth: '94%',
  },
  statusBubble: {
    alignSelf: 'flex-start',
    flexDirection: 'row',
    alignItems: 'center',
    gap: Spacing.componentGap,
    paddingHorizontal: Spacing.cardPadding,
    paddingVertical: Spacing.md,
    borderRadius: Radius.bubble,
    maxWidth: '94%',
  },
  statusCopy: {
    flexShrink: 1,
    gap: 2,
  },
  retryBtn: {
    alignSelf: 'flex-start',
    marginTop: Spacing.xs,
    minHeight: 38,
    paddingVertical: Spacing.sm,
  },
});
