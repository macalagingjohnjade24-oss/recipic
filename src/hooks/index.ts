import { useApp } from '@/contexts/AppContext';
import { useTheme } from '@/contexts/ThemeContext';

export function useTranslation() {
  const { t, preferences } = useApp();
  return { t, language: preferences.language };
}

export function useThemeColors() {
  const { colors, isDark, mode } = useTheme();
  return { colors, isDark, mode };
}
