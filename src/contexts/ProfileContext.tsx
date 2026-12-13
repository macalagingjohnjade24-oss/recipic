import { useApp } from '@/contexts/AppContext';
import type { UserPreferences, UserProfile } from '@/types';

export interface ProfileContextValue {
  profile: UserProfile;
  preferences: UserPreferences;
  updateProfile: (partial: Partial<Omit<UserProfile, 'id' | 'createdAt'>>) => Promise<void>;
  updatePreferences: (partial: Partial<Omit<UserPreferences, 'id'>>) => Promise<void>;
  resetPreferences: () => Promise<void>;
}

/**
 * Focused hook exposing user profile and cooking preferences from SQLite-backed AppContext.
 */
export function useProfile(): ProfileContextValue {
  const { profile, preferences, updateProfile, updatePreferences, resetPreferences } = useApp();
  return {
    profile,
    preferences,
    updateProfile,
    updatePreferences,
    resetPreferences,
  };
}
