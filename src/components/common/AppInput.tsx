import React, { useState } from 'react';
import {
  Pressable,
  StyleProp,
  StyleSheet,
  Text,
  TextInput,
  TextInputProps,
  View,
  ViewStyle,
} from 'react-native';
import { useTheme } from '@/contexts/ThemeContext';
import { Typography } from '@/constants/typography';
import { ComponentMetrics, Radius, Spacing } from '@/constants/spacing';
import { Icon, IconName } from '@/components/common/Icons';

export interface AppInputProps extends Omit<TextInputProps, 'style'> {
  variant?: 'search' | 'standard';
  leadingIcon?: IconName | null;
  trailingAction?: React.ReactNode;
  showClear?: boolean;
  onClear?: () => void;
  error?: string | null;
  disabled?: boolean;
  compactMultiline?: boolean;
  containerStyle?: StyleProp<ViewStyle>;
}

/**
 * Exact Figma Input component (node 2:305):
 * minHeight 48, borderRadius 14, padding 14/13, input fill, 1px accent focused border,
 * Inter 14/19 SemiBold text, plus standard/search, multiline, trailing action, error, and disabled states.
 */
export function AppInput({
  variant = 'search',
  leadingIcon,
  trailingAction,
  showClear = true,
  onClear,
  error,
  disabled = false,
  multiline = false,
  compactMultiline = false,
  containerStyle,
  value,
  onFocus,
  onBlur,
  editable,
  ...rest
}: AppInputProps) {
  const { colors } = useTheme();
  const [focused, setFocused] = useState(false);

  const isEditable = editable ?? !disabled;
  const resolvedLeadingIcon =
    leadingIcon !== undefined ? leadingIcon : variant === 'search' ? 'search' : null;

  const borderColor = error
    ? colors.bad
    : focused
    ? colors.accent
    : 'transparent';

  return (
    <View style={[styles.wrapper, containerStyle]}>
      <View
        style={[
          styles.container,
          multiline && !compactMultiline && styles.multilineContainer,
          compactMultiline && styles.compactMultilineContainer,
          {
            backgroundColor: colors.input,
            borderColor,
            opacity: disabled ? 0.55 : 1,
          },
        ]}
      >
        {resolvedLeadingIcon ? (
          <Icon
            name={resolvedLeadingIcon}
            size={18}
            color={error ? colors.bad : focused ? colors.accent : colors.sub}
          />
        ) : null}
        <TextInput
          value={value}
          editable={isEditable}
          multiline={multiline}
          placeholderTextColor={colors.sub}
          onFocus={(e) => {
            setFocused(true);
            onFocus?.(e);
          }}
          onBlur={(e) => {
            setFocused(false);
            onBlur?.(e);
          }}
          style={[
            Typography.rowTitle,
            styles.input,
            multiline && !compactMultiline && styles.multilineInput,
            compactMultiline && styles.compactMultilineInput,
            { color: disabled ? colors.sub : colors.ink },
          ]}
          {...rest}
        />
        {showClear && isEditable && value && value.length > 0 && onClear ? (
          <Pressable onPress={onClear} hitSlop={8} accessibilityLabel="Clear text">
            <Icon name="close" size={16} color={colors.sub} />
          </Pressable>
        ) : null}
        {trailingAction}
      </View>
      {error ? (
        <Text style={[Typography.metaRegular, { color: colors.bad }]}>{error}</Text>
      ) : null}
    </View>
  );
}

const styles = StyleSheet.create({
  wrapper: {
    gap: Spacing.xs,
  },
  container: {
    minHeight: ComponentMetrics.inputMinHeight,
    paddingHorizontal: Spacing.inputPaddingX,
    paddingVertical: Spacing.inputPaddingY,
    borderRadius: Radius.control,
    borderWidth: 1,
    flexDirection: 'row',
    alignItems: 'center',
    gap: Spacing.iconGap,
  },
  multilineContainer: {
    alignItems: 'flex-start',
    minHeight: 88,
  },
  compactMultilineContainer: {
    alignItems: 'center',
    minHeight: ComponentMetrics.inputMinHeight,
    maxHeight: 112,
  },
  input: {
    flex: 1,
    padding: 0,
  },
  multilineInput: {
    textAlignVertical: 'top',
    minHeight: 62,
  },
  compactMultilineInput: {
    maxHeight: 84,
  },
});
