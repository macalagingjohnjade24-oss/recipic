import React from 'react';
import {
  KeyboardAvoidingView,
  Platform,
  ScrollView,
  StyleProp,
  StyleSheet,
  View,
  ViewStyle,
} from 'react-native';
import { useSafeAreaInsets } from 'react-native-safe-area-context';
import { useTheme } from '@/contexts/ThemeContext';
import { Spacing } from '@/constants/spacing';

interface ScreenShellProps {
  topBar?: React.ReactNode;
  bottomControls?: React.ReactNode;
  children: React.ReactNode;
  scrollable?: boolean;
  isTabScreen?: boolean;
  contentContainerStyle?: StyleProp<ViewStyle>;
  gap?: number;
  keyboardAware?: boolean;
}

export function ScreenShell({
  topBar,
  bottomControls,
  children,
  scrollable = true,
  isTabScreen = false,
  contentContainerStyle,
  gap = Spacing.sectionGap,
  keyboardAware = false,
}: ScreenShellProps) {
  const { colors } = useTheme();
  const insets = useSafeAreaInsets();

  const body = scrollable ? (
    <ScrollView
      style={styles.flex}
      contentContainerStyle={[
        styles.scrollContent,
        { gap },
        contentContainerStyle,
      ]}
      keyboardShouldPersistTaps="handled"
      showsVerticalScrollIndicator={false}
    >
      {children}
    </ScrollView>
  ) : (
    <View style={[styles.flex, contentContainerStyle]}>{children}</View>
  );

  const inner = (
    <View
      style={[
        styles.root,
        {
          backgroundColor: colors.bg,
          paddingTop: insets.top,
        },
      ]}
    >
      {topBar}
      {body}
      {bottomControls ? (
        <View
          style={[
            styles.bottom,
            {
              backgroundColor: colors.bg,
              paddingBottom: isTabScreen ? 8 : Math.max(insets.bottom, 16),
            },
          ]}
        >
          {bottomControls}
        </View>
      ) : !isTabScreen ? (
        <View style={{ height: Math.max(insets.bottom, 8) }} />
      ) : null}
    </View>
  );

  if (keyboardAware) {
    return (
      <KeyboardAvoidingView
        style={[styles.flex, { backgroundColor: colors.bg }]}
        behavior={Platform.OS === 'ios' ? 'padding' : 'height'}
      >
        {inner}
      </KeyboardAvoidingView>
    );
  }

  return inner;
}

const styles = StyleSheet.create({
  flex: {
    flex: 1,
  },
  root: {
    flex: 1,
  },
  scrollContent: {
    paddingHorizontal: Spacing.screenHorizontal,
    paddingTop: 12,
    paddingBottom: 24,
  },
  bottom: {
    width: '100%',
    paddingHorizontal: Spacing.screenHorizontal,
    paddingTop: 10,
    gap: 8,
  },
});
