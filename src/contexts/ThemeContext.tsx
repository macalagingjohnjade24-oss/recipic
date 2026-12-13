import React, { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import { useColorScheme } from 'react-native';
import * as SystemUI from 'expo-system-ui';
import { darkColors, lightColors, ThemeColors } from '@/constants/colors';
import { PreferencesRepository } from '@/database/repositories';
import { AppearanceMode } from '@/types';

export interface ThemeContextValue {
  mode: AppearanceMode;
  isDark: boolean;
  colors: ThemeColors;
  setMode: (mode: AppearanceMode) => Promise<void>;
  setThemeMode: (mode: AppearanceMode) => Promise<void>;
  hydrateTheme: (mode: AppearanceMode) => void;
}

const ThemeContext = createContext<ThemeContextValue | null>(null);

export function ThemeProvider({ children }: { children: React.ReactNode }) {
  const systemScheme = useColorScheme();
  const [mode, setModeState] = useState<AppearanceMode>('system');

  const isDark = mode === 'dark' || (mode === 'system' && systemScheme === 'dark');
  const colors = isDark ? darkColors : lightColors;

  useEffect(() => {
    SystemUI.setBackgroundColorAsync(colors.bg).catch(() => {});
  }, [colors.bg]);

  const hydrateTheme = useCallback((savedMode: AppearanceMode) => {
    setModeState(savedMode);
  }, []);

  const setThemeMode = useCallback(async (nextMode: AppearanceMode) => {
    setModeState(nextMode);
    await PreferencesRepository.update({ theme: nextMode });
  }, []);

  const value = useMemo<ThemeContextValue>(
    () => ({
      mode,
      isDark,
      colors,
      setMode: setThemeMode,
      setThemeMode,
      hydrateTheme,
    }),
    [mode, isDark, colors, setThemeMode, hydrateTheme]
  );

  return <ThemeContext.Provider value={value}>{children}</ThemeContext.Provider>;
}

export function useTheme(): ThemeContextValue {
  const ctx = useContext(ThemeContext);
  if (!ctx) throw new Error('useTheme must be used within ThemeProvider');
  return ctx;
}
