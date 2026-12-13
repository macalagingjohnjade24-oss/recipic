import React from 'react';
import { Image, Pressable, StyleSheet, Text, View } from 'react-native';
import { useRouter } from 'expo-router';
import { useTheme } from '@/contexts/ThemeContext';
import { useApp } from '@/contexts/AppContext';
import { Typography } from '@/constants/typography';
import { LocalImages } from '@/constants/assets';
import { Radius, Spacing } from '@/constants/spacing';
import { RecipicLogo } from '@/components/common/RecipicLogo';
import { Icon, IconName } from '@/components/common/Icons';

interface TopBarProps {
  variant?: 'brand' | 'tab' | 'inner';
  title?: string;
  showBack?: boolean;
  onBack?: () => void;
  showAvatar?: boolean;
  showLogoRight?: boolean;
  rightIcon?: IconName;
  rightIconFilled?: boolean;
  rightIconColor?: string;
  onRightPress?: () => void;
  rightAccessibilityLabel?: string;
}

/**
 * Exact Figma 57px Top App Bar across Brand (Home/Scan/Onboarding), Tab (AI Chat/My Recipes/Profile), and Inner screens.
 */
export function TopBar({
  variant = 'inner',
  title,
  showBack,
  onBack,
  showAvatar = false,
  showLogoRight = false,
  rightIcon,
  rightIconFilled = false,
  rightIconColor,
  onRightPress,
  rightAccessibilityLabel,
}: TopBarProps) {
  const { colors } = useTheme();
  const { profile } = useApp();
  const router = useRouter();

  const handleBack = () => {
    if (onBack) {
      onBack();
    } else if (router.canGoBack()) {
      router.back();
    } else {
      router.replace('/(tabs)/home');
    }
  };

  const avatarSource =
    profile.profileImage &&
    (profile.profileImage.startsWith('file://') ||
      profile.profileImage.startsWith('content://') ||
      profile.profileImage.startsWith('http'))
      ? { uri: profile.profileImage }
      : LocalImages.avatar;

  return (
    <View style={[styles.bar, { backgroundColor: colors.bg }]}>
      <View style={styles.left}>
        {variant === 'brand' ? (
          <View style={styles.brandRow}>
            <RecipicLogo size={32} />
            <Text style={[Typography.wordmark, { color: colors.ink }]}>Recipic</Text>
          </View>
        ) : (
          <View style={styles.innerLeft}>
            {(showBack ?? variant === 'inner') ? (
              <Pressable
                onPress={handleBack}
                accessibilityRole="button"
                accessibilityLabel="Back"
                style={({ pressed }) => [
                  styles.iconButton,
                  { backgroundColor: pressed ? colors.line : colors.surface },
                ]}
              >
                <Icon name="back" size={18} color={colors.ink} />
              </Pressable>
            ) : null}
            {title ? (
              <Text
                style={[Typography.topBarTitle, { color: colors.ink }]}
                numberOfLines={1}
              >
                {title}
              </Text>
            ) : null}
          </View>
        )}
      </View>

      <View style={styles.right}>
        {showLogoRight ? <RecipicLogo size={30} /> : null}
        {rightIcon && onRightPress ? (
          <Pressable
            onPress={onRightPress}
            accessibilityRole="button"
            accessibilityLabel={rightAccessibilityLabel || rightIcon}
            style={({ pressed }) => [
              styles.iconButton,
              { backgroundColor: pressed ? colors.line : colors.surface },
            ]}
          >
            <Icon
              name={rightIcon}
              size={18}
              color={rightIconColor ?? colors.ink}
              filled={rightIconFilled}
            />
          </Pressable>
        ) : null}
        {showAvatar ? (
          <Pressable
            onPress={() => router.push('/(tabs)/profile')}
            accessibilityRole="button"
            accessibilityLabel="Open profile"
          >
            <Image source={avatarSource} style={styles.avatar} />
          </Pressable>
        ) : null}
      </View>
    </View>
  );
}

const styles = StyleSheet.create({
  bar: {
    height: 57,
    paddingHorizontal: Spacing.toolbarHorizontal,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
  },
  left: {
    flex: 1,
    flexDirection: 'row',
    alignItems: 'center',
  },
  brandRow: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 8,
  },
  innerLeft: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 10,
    flex: 1,
  },
  right: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 10,
  },
  iconButton: {
    width: 40,
    height: 40,
    borderRadius: Radius.control,
    alignItems: 'center',
    justifyContent: 'center',
  },
  avatar: {
    width: 36,
    height: 36,
    borderRadius: 18,
  },
});
