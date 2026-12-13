import React, { useEffect } from 'react';
import { StyleSheet, View } from 'react-native';
import { Stack } from 'expo-router';
import { StatusBar } from 'expo-status-bar';
import * as SplashScreen from 'expo-splash-screen';
import { SafeAreaProvider } from 'react-native-safe-area-context';
import {
  useFonts,
  Inter_400Regular,
  Inter_500Medium,
  Inter_600SemiBold,
  Inter_700Bold,
} from '@expo-google-fonts/inter';
import { ThemeProvider, useTheme } from '@/contexts/ThemeContext';
import { AppProvider, useApp } from '@/contexts/AppContext';

SplashScreen.preventAutoHideAsync().catch(() => {});

function RootNavigator() {
  const { colors, isDark } = useTheme();
  const { ready } = useApp();

  const [fontsLoaded, fontError] = useFonts({
    Inter_400Regular,
    Inter_500Medium,
    Inter_600SemiBold,
    Inter_700Bold,
  });

  useEffect(() => {
    if ((fontsLoaded || fontError) && ready) {
      SplashScreen.hideAsync().catch(() => {});
    }
  }, [fontsLoaded, fontError, ready]);

  if ((!fontsLoaded && !fontError) || !ready) {
    return <View style={[styles.blank, { backgroundColor: colors.bg }]} />;
  }

  return (
    <>
      <StatusBar style={isDark ? 'light' : 'dark'} />
      <Stack
        screenOptions={{
          headerShown: false,
          contentStyle: { backgroundColor: colors.bg },
          animation: 'slide_from_right',
        }}
      >
        <Stack.Screen name="index" options={{ animation: 'fade' }} />
        <Stack.Screen name="onboarding/index" options={{ animation: 'fade' }} />
        <Stack.Screen name="onboarding/setup" />
        <Stack.Screen name="(tabs)" options={{ animation: 'fade' }} />
        <Stack.Screen name="food/camera" options={{ animation: 'slide_from_bottom' }} />
        <Stack.Screen name="food/gallery" />
        <Stack.Screen name="food/preview" />
        <Stack.Screen name="food/analyzing" />
        <Stack.Screen name="food/result" />
        <Stack.Screen name="food/correct" />
        <Stack.Screen name="food/error" />
        <Stack.Screen name="recipe/[id]" />
        <Stack.Screen name="recipe/substitutions" />
        <Stack.Screen name="recipe/servings" />
        <Stack.Screen name="recipe/cost" />
        <Stack.Screen name="cooking/index" />
        <Stack.Screen name="cooking/timer" />
        <Stack.Screen name="cooking/complete" />
        <Stack.Screen name="videos/index" />
        <Stack.Screen name="videos/player" />
        <Stack.Screen name="profile/edit" />
        <Stack.Screen name="profile/preferences" />
        <Stack.Screen name="profile/allergies" />
        <Stack.Screen name="profile/language" />
        <Stack.Screen name="profile/servings" />
        <Stack.Screen name="profile/notifications" />
        <Stack.Screen name="profile/appearance" />
        <Stack.Screen name="profile/sound-haptics" />
        <Stack.Screen name="profile/about" />
        <Stack.Screen name="profile/privacy" />
        <Stack.Screen name="profile/ai-disclaimer" />
        <Stack.Screen name="profile/help" />
        <Stack.Screen name="profile/how-it-works" />
        {__DEV__ ? <Stack.Screen name="dev-showcase" /> : null}
      </Stack>
    </>
  );
}

export default function RootLayout() {
  return (
    <SafeAreaProvider>
      <ThemeProvider>
        <AppProvider>
          <RootNavigator />
        </AppProvider>
      </ThemeProvider>
    </SafeAreaProvider>
  );
}

const styles = StyleSheet.create({
  blank: {
    flex: 1,
  },
});
