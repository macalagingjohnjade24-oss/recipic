import React, { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import { AppState } from 'react-native';
import * as Haptics from 'expo-haptics';
import {
  ChatRepository,
  PreferencesRepository,
  ProfileRepository,
  SavedRecipeRepository,
  ScanHistoryRepository,
} from '@/database/repositories';
import { SEED_RECIPES } from '@/data/seedRecipes';
import { useTheme } from '@/contexts/ThemeContext';
import { Translations, TranslationStrings } from '@/i18n/translations';
import {
  createIdleTimerState,
  pauseTimerFromState,
  resetTimerFromState,
  startTimerFromState,
  syncTimerWithClock,
} from '@/utils/timer';
import {
  ChatConversationSummary,
  ChatMessageRecord,
  ChatRecipeRecommendation,
  CookingTimerState,
  FoodRecognitionResult,
  IngredientSubstitution,
  Recipe,
  SavedRecipeRecord,
  ScanHistoryRecord,
  UserPreferences,
  UserProfile,
} from '@/types';

interface AppContextValue {
  ready: boolean;
  dbError: string | null;
  profile: UserProfile;
  preferences: UserPreferences;
  t: TranslationStrings;
  savedRecipes: SavedRecipeRecord[];
  scanHistory: ScanHistoryRecord[];
  activeConversationId: string;
  chatConversations: ChatConversationSummary[];
  chatMessages: ChatMessageRecord[];
  activeRecipe: Recipe | null;
  activeServings: number;
  activeSubstitutions: Record<string, IngredientSubstitution>;
  pendingScanUri: string | null;
  lastScanResult: FoodRecognitionResult | null;
  cookingStepIndex: number;
  cookingTimer: CookingTimerState;
  setActiveRecipe: (recipe: Recipe | null, servingsOverride?: number) => void;
  setActiveServings: (servings: number) => void;
  toggleSubstitution: (sub: IngredientSubstitution) => void;
  clearSubstitutions: () => void;
  setPendingScanUri: (uri: string | null) => void;
  setLastScanResult: (result: FoodRecognitionResult | null) => void;
  setCookingStepIndex: (idx: number) => void;
  configureCookingTimer: (minutes: number, recipeId?: string | null, stepIndex?: number) => void;
  startCookingTimer: () => void;
  pauseCookingTimer: () => void;
  resetCookingTimer: () => void;
  adjustCookingTimerMinutes: (deltaMinutes: number) => void;
  updateProfile: (partial: Partial<Omit<UserProfile, 'id' | 'createdAt'>>) => Promise<void>;
  updatePreferences: (partial: Partial<Omit<UserPreferences, 'id'>>) => Promise<void>;
  resetPreferences: () => Promise<void>;
  saveRecipe: (recipe: Recipe) => Promise<SavedRecipeRecord>;
  removeSavedRecipe: (id: string) => Promise<void>;
  isRecipeSaved: (recipeIdOrName: string) => boolean;
  recordScan: (entry: {
    id?: string;
    dishName: string;
    description: string;
    category?: string;
    visibleIngredients?: string[];
    source?: 'ai' | 'manual';
    confirmed?: boolean;
    recipeId?: string | null;
    imageUri?: string | null;
    recipeData?: Recipe | null;
  }) => Promise<ScanHistoryRecord>;
  attachRecipeToLatestScan: (dishName: string, recipe: Recipe, scanId?: string) => Promise<void>;
  clearTransientScan: () => void;
  clearScanHistory: () => Promise<void>;
  addChatMessage: (msg: ChatMessageRecord) => Promise<void>;
  removeChatMessage: (id: string) => Promise<void>;
  attachRecipeToChatMessage: (
    messageId: string,
    recommendedRecipe: ChatRecipeRecommendation
  ) => Promise<void>;
  startNewConversation: () => Promise<string>;
  selectConversation: (conversationId: string) => Promise<void>;
  clearChat: () => Promise<void>;
  findRecipeById: (id: string) => Recipe | undefined;
  triggerHaptic: (kind?: 'light' | 'medium' | 'success' | 'error') => void;
  reloadAll: () => Promise<void>;
}

const DEFAULT_PROFILE: UserProfile = {
  id: 1,
  nickname: 'Alex',
  profileImage: null,
  cookingExperience: 'Beginner',
  onboardingCompleted: false,
  createdAt: new Date().toISOString(),
  updatedAt: new Date().toISOString(),
};

const DEFAULT_PREFERENCES: UserPreferences = {
  id: 1,
  language: 'en',
  theme: 'system',
  defaultServings: 4,
  dietaryPreferences: ['No specific preference'],
  allergies: [],
  notifications: {
    cookingReminders: true,
    recipeSuggestions: false,
    appUpdates: false,
  },
  soundHaptics: {
    timerSound: true,
    hapticFeedback: true,
    scanCaptureSound: false,
  },
};

const AppContext = createContext<AppContextValue | null>(null);

export function AppProvider({ children }: { children: React.ReactNode }) {
  const { hydrateTheme, setThemeMode } = useTheme();
  const [ready, setReady] = useState(false);
  const [dbError, setDbError] = useState<string | null>(null);
  const [profile, setProfile] = useState<UserProfile>(DEFAULT_PROFILE);
  const [preferences, setPreferences] = useState<UserPreferences>(DEFAULT_PREFERENCES);
  const [savedRecipes, setSavedRecipes] = useState<SavedRecipeRecord[]>([]);
  const [scanHistory, setScanHistory] = useState<ScanHistoryRecord[]>([]);
  const [activeConversationId, setActiveConversationId] = useState<string>('default');
  const [chatConversations, setChatConversations] = useState<ChatConversationSummary[]>([]);
  const [chatMessages, setChatMessages] = useState<ChatMessageRecord[]>([]);

  const [activeRecipe, setActiveRecipeState] = useState<Recipe | null>(null);
  const [activeServings, setActiveServings] = useState<number>(4);
  const [activeSubstitutions, setActiveSubstitutions] = useState<
    Record<string, IngredientSubstitution>
  >({});
  const [pendingScanUri, setPendingScanUri] = useState<string | null>(null);
  const [lastScanResult, setLastScanResult] = useState<FoodRecognitionResult | null>(null);
  const [cookingStepIndex, setCookingStepIndex] = useState<number>(0);
  const [cookingTimer, setCookingTimer] = useState<CookingTimerState>(() =>
    createIdleTimerState(10)
  );

  const reloadAll = useCallback(async () => {
    try {
      setDbError(null);
      const [p, pref, saved, history, convId] = await Promise.all([
        ProfileRepository.get(),
        PreferencesRepository.get(),
        SavedRecipeRepository.getAll(),
        ScanHistoryRepository.getAll(),
        ChatRepository.getOrCreateLatestConversationId(),
      ]);
      const [chat, conversations] = await Promise.all([
        ChatRepository.getAll(convId),
        ChatRepository.listConversations(),
      ]);
      setProfile(p);
      setPreferences(pref);
      hydrateTheme(pref.theme);
      setSavedRecipes(saved);
      setScanHistory(history);
      setActiveConversationId(convId);
      setChatConversations(conversations);
      setChatMessages(chat);
      setActiveServings(pref.defaultServings || 4);
    } catch (err) {
      setDbError(err instanceof Error ? err.message : 'Unable to initialize local storage.');
    } finally {
      setReady(true);
    }
  }, [hydrateTheme]);

  useEffect(() => {
    reloadAll();
  }, [reloadAll]);

  const setActiveRecipe = useCallback(
    (recipe: Recipe | null, servingsOverride?: number) => {
      setActiveRecipeState((prev) => {
        if (recipe && prev?.id !== recipe.id) {
          setActiveSubstitutions({});
          setCookingStepIndex(0);
        }
        return recipe;
      });
      if (recipe) {
        setActiveServings(servingsOverride ?? recipe.servings ?? preferences.defaultServings ?? 4);
      }
    },
    [preferences.defaultServings]
  );

  const toggleSubstitution = useCallback((sub: IngredientSubstitution) => {
    const key = sub.original.trim().toLowerCase();
    setActiveSubstitutions((prev) => {
      const next = { ...prev };
      if (next[key] && next[key].substitute.toLowerCase() === sub.substitute.toLowerCase()) {
        delete next[key];
      } else {
        next[key] = sub;
      }
      return next;
    });
  }, []);

  const clearSubstitutions = useCallback(() => {
    setActiveSubstitutions({});
  }, []);

  const configureCookingTimer = useCallback(
    (minutes: number, recipeId: string | null = null, stepIndex = 0) => {
      setCookingTimer(createIdleTimerState(minutes, recipeId, stepIndex));
    },
    []
  );

  const startCookingTimer = useCallback(() => {
    setCookingTimer((prev) => startTimerFromState(prev, Date.now()));
  }, []);

  const pauseCookingTimer = useCallback(() => {
    setCookingTimer((prev) => pauseTimerFromState(prev, Date.now()));
  }, []);

  const resetCookingTimer = useCallback(() => {
    setCookingTimer((prev) => resetTimerFromState(prev));
  }, []);

  const adjustCookingTimerMinutes = useCallback((deltaMinutes: number) => {
    setCookingTimer((prev) => {
      const base = prev.status === 'running' && prev.endTimestampMs
        ? Math.max(0, Math.ceil((prev.endTimestampMs - Date.now()) / 1000))
        : prev.remainingSeconds;
      const nextSecs = Math.max(60, Math.min(180 * 60, base + deltaMinutes * 60));
      if (prev.status === 'running') {
        return {
          ...prev,
          durationSeconds: Math.max(prev.durationSeconds, nextSecs),
          remainingSeconds: nextSecs,
          endTimestampMs: Date.now() + nextSecs * 1000,
          completionNotified: false,
        };
      }
      return {
        ...prev,
        status: prev.status === 'complete' ? 'idle' : prev.status,
        durationSeconds: nextSecs,
        remainingSeconds: nextSecs,
        endTimestampMs: null,
        completionNotified: false,
      };
    });
  }, []);

  const updateProfile = useCallback(async (partial: Partial<Omit<UserProfile, 'id' | 'createdAt'>>) => {
    const next = await ProfileRepository.update(partial);
    setProfile(next);
  }, []);

  const updatePreferences = useCallback(
    async (partial: Partial<Omit<UserPreferences, 'id'>>) => {
      const next = await PreferencesRepository.update(partial);
      setPreferences(next);
      if (partial.theme) {
        await setThemeMode(partial.theme);
      }
    },
    [setThemeMode]
  );

  const resetPreferences = useCallback(async () => {
    const next = await PreferencesRepository.reset();
    setPreferences(next);
    await setThemeMode(next.theme);
  }, [setThemeMode]);

  const saveRecipe = useCallback(async (recipe: Recipe) => {
    const rec = await SavedRecipeRepository.save(recipe);
    const all = await SavedRecipeRepository.getAll();
    setSavedRecipes(all);
    return rec;
  }, []);

  const removeSavedRecipe = useCallback(async (id: string) => {
    await SavedRecipeRepository.remove(id);
    setSavedRecipes((prev) => prev.filter((item) => item.id !== id));
  }, []);

  const isRecipeSaved = useCallback(
    (recipeIdOrName: string) => {
      const lower = recipeIdOrName.toLowerCase();
      return savedRecipes.some(
        (r) => r.id.toLowerCase() === lower || r.dishName.toLowerCase() === lower
      );
    },
    [savedRecipes]
  );

  const recordScan = useCallback(
    async (entry: {
      id?: string;
      dishName: string;
      description: string;
      category?: string;
      visibleIngredients?: string[];
      source?: 'ai' | 'manual';
      confirmed?: boolean;
      recipeId?: string | null;
      imageUri?: string | null;
      recipeData?: Recipe | null;
    }) => {
      const rec = await ScanHistoryRepository.add(entry);
      const all = await ScanHistoryRepository.getAll();
      setScanHistory(all);
      return rec;
    },
    []
  );

  const attachRecipeToLatestScan = useCallback(
    async (dishName: string, recipe: Recipe, scanId?: string) => {
      if (scanId) {
        await ScanHistoryRepository.updateRecipeByScanId(scanId, dishName, recipe);
      } else {
        await ScanHistoryRepository.updateRecipeForLatest(dishName, recipe);
      }
      const all = await ScanHistoryRepository.getAll();
      setScanHistory(all);
    },
    []
  );

  const clearTransientScan = useCallback(() => {
    setPendingScanUri(null);
    setLastScanResult(null);
  }, []);

  const clearScanHistory = useCallback(async () => {
    await ScanHistoryRepository.clearAll();
    setScanHistory([]);
  }, []);

  const addChatMessage = useCallback(async (msg: ChatMessageRecord) => {
    setChatMessages((prev) => {
      const idx = prev.findIndex((m) => m.id === msg.id);
      if (idx >= 0) {
        const copy = [...prev];
        copy[idx] = msg;
        return copy;
      }
      return [...prev, msg];
    });
    if (!msg.error) {
      await ChatRepository.add(msg);
      const conversations = await ChatRepository.listConversations();
      setChatConversations(conversations);
    }
  }, []);

  const removeChatMessage = useCallback(async (id: string) => {
    setChatMessages((prev) => prev.filter((m) => m.id !== id));
    await ChatRepository.removeMessage(id);
  }, []);

  const attachRecipeToChatMessage = useCallback(
    async (messageId: string, recommendedRecipe: ChatRecipeRecommendation) => {
      setChatMessages((prev) =>
        prev.map((m) => (m.id === messageId ? { ...m, recommendedRecipe } : m))
      );
      await ChatRepository.updateMessageRecipe(messageId, recommendedRecipe);
    },
    []
  );

  const startNewConversation = useCallback(async () => {
    // Preserve previous conversation in SQLite; create a fresh conversation ID
    const created = await ChatRepository.createConversation();
    const conversations = await ChatRepository.listConversations();
    setActiveConversationId(created.id);
    setChatConversations(conversations);
    setChatMessages([]);
    return created.id;
  }, []);

  const selectConversation = useCallback(async (conversationId: string) => {
    const msgs = await ChatRepository.getAll(conversationId);
    setActiveConversationId(conversationId);
    setChatMessages(msgs);
  }, []);

  const clearChat = useCallback(async () => {
    await startNewConversation();
  }, [startNewConversation]);

  const findRecipeById = useCallback(
    (id: string): Recipe | undefined => {
      if (activeRecipe && activeRecipe.id === id) return activeRecipe;
      const saved = savedRecipes.find((s) => s.id === id);
      if (saved) return saved.recipeData;
      const fromScan = scanHistory.find((h) => h.recipeData?.id === id || h.id === id);
      if (fromScan?.recipeData) return fromScan.recipeData;
      const fromChat = chatMessages.find((m) => m.recommendedRecipe?.recipe?.id === id);
      if (fromChat?.recommendedRecipe?.recipe) return fromChat.recommendedRecipe.recipe;
      return SEED_RECIPES.find((r) => r.id === id);
    },
    [activeRecipe, savedRecipes, scanHistory, chatMessages]
  );

  const triggerHaptic = useCallback(
    (kind: 'light' | 'medium' | 'success' | 'error' = 'light') => {
      if (!preferences.soundHaptics.hapticFeedback) return;
      if (kind === 'success') {
        Haptics.notificationAsync(Haptics.NotificationFeedbackType.Success).catch(() => {});
      } else if (kind === 'error') {
        Haptics.notificationAsync(Haptics.NotificationFeedbackType.Error).catch(() => {});
      } else if (kind === 'medium') {
        Haptics.impactAsync(Haptics.ImpactFeedbackStyle.Medium).catch(() => {});
      } else {
        Haptics.impactAsync(Haptics.ImpactFeedbackStyle.Light).catch(() => {});
      }
    },
    [preferences.soundHaptics.hapticFeedback]
  );

  // Wall-clock cooking timer sync across screens and background/foreground transitions
  useEffect(() => {
    if (cookingTimer.status !== 'running') return;

    const tick = () => {
      setCookingTimer((prev) => {
        const { next, justCompleted } = syncTimerWithClock(prev, Date.now());
        if (justCompleted) {
          triggerHaptic('success');
        }
        return next;
      });
    };

    tick();
    const interval = setInterval(tick, 500);
    const sub = AppState.addEventListener('change', (state) => {
      if (state === 'active') tick();
    });

    return () => {
      clearInterval(interval);
      sub.remove();
    };
  }, [cookingTimer.status, triggerHaptic]);

  const t = Translations[preferences.language] || Translations.en;

  const value = useMemo<AppContextValue>(
    () => ({
      ready,
      dbError,
      profile,
      preferences,
      t,
      savedRecipes,
      scanHistory,
      activeConversationId,
      chatConversations,
      chatMessages,
      activeRecipe,
      activeServings,
      activeSubstitutions,
      pendingScanUri,
      lastScanResult,
      cookingStepIndex,
      cookingTimer,
      setActiveRecipe,
      setActiveServings,
      toggleSubstitution,
      clearSubstitutions,
      setPendingScanUri,
      setLastScanResult,
      setCookingStepIndex,
      configureCookingTimer,
      startCookingTimer,
      pauseCookingTimer,
      resetCookingTimer,
      adjustCookingTimerMinutes,
      updateProfile,
      updatePreferences,
      resetPreferences,
      saveRecipe,
      removeSavedRecipe,
      isRecipeSaved,
      recordScan,
      attachRecipeToLatestScan,
      clearTransientScan,
      clearScanHistory,
      addChatMessage,
      removeChatMessage,
      attachRecipeToChatMessage,
      startNewConversation,
      selectConversation,
      clearChat,
      findRecipeById,
      triggerHaptic,
      reloadAll,
    }),
    [
      ready,
      dbError,
      profile,
      preferences,
      t,
      savedRecipes,
      scanHistory,
      activeConversationId,
      chatConversations,
      chatMessages,
      activeRecipe,
      activeServings,
      activeSubstitutions,
      pendingScanUri,
      lastScanResult,
      cookingStepIndex,
      cookingTimer,
      setActiveRecipe,
      toggleSubstitution,
      clearSubstitutions,
      configureCookingTimer,
      startCookingTimer,
      pauseCookingTimer,
      resetCookingTimer,
      adjustCookingTimerMinutes,
      updateProfile,
      updatePreferences,
      resetPreferences,
      saveRecipe,
      removeSavedRecipe,
      isRecipeSaved,
      recordScan,
      attachRecipeToLatestScan,
      clearTransientScan,
      clearScanHistory,
      addChatMessage,
      removeChatMessage,
      attachRecipeToChatMessage,
      startNewConversation,
      selectConversation,
      clearChat,
      findRecipeById,
      triggerHaptic,
      reloadAll,
    ]
  );

  return <AppContext.Provider value={value}>{children}</AppContext.Provider>;
}

export function useApp(): AppContextValue {
  const ctx = useContext(AppContext);
  if (!ctx) throw new Error('useApp must be used within AppProvider');
  return ctx;
}
