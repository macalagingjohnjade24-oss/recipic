import { getDatabase } from '@/database/database';
import {
  ChatConversationSummary,
  ChatMessageRecord,
  ChatRecipeRecommendation,
  CookingExperience,
  LanguageCode,
  NotificationSettings,
  Recipe,
  SavedRecipeRecord,
  ScanHistoryRecord,
  SoundHapticsSettings,
  UserPreferences,
  UserProfile,
  AppearanceMode,
} from '@/types';

function safeJsonParse<T>(raw: string | null | undefined, fallback: T): T {
  if (!raw) return fallback;
  try {
    return JSON.parse(raw) as T;
  } catch {
    return fallback;
  }
}

export const ProfileRepository = {
  async get(): Promise<UserProfile> {
    const db = await getDatabase();
    const row = await db.getFirstAsync<{
      id: number;
      nickname: string;
      profileImage: string | null;
      cookingExperience: string;
      onboardingCompleted: number;
      createdAt: string;
      updatedAt: string;
    }>('SELECT * FROM user_profile WHERE id = 1');

    if (!row) {
      const now = new Date().toISOString();
      return {
        id: 1,
        nickname: 'Alex',
        profileImage: null,
        cookingExperience: 'Beginner',
        onboardingCompleted: false,
        createdAt: now,
        updatedAt: now,
      };
    }

    return {
      id: row.id,
      nickname: row.nickname,
      profileImage: row.profileImage,
      cookingExperience: (row.cookingExperience as CookingExperience) || 'Beginner',
      onboardingCompleted: row.onboardingCompleted === 1,
      createdAt: row.createdAt,
      updatedAt: row.updatedAt,
    };
  },

  async update(partial: Partial<Omit<UserProfile, 'id' | 'createdAt'>>): Promise<UserProfile> {
    const current = await this.get();
    const updated: UserProfile = {
      ...current,
      ...partial,
      updatedAt: new Date().toISOString(),
    };
    const db = await getDatabase();
    await db.runAsync(
      `UPDATE user_profile
       SET nickname = ?, profileImage = ?, cookingExperience = ?, onboardingCompleted = ?, updatedAt = ?
       WHERE id = 1`,
      updated.nickname,
      updated.profileImage,
      updated.cookingExperience,
      updated.onboardingCompleted ? 1 : 0,
      updated.updatedAt
    );
    return updated;
  },
};

const DEFAULT_NOTIFICATIONS: NotificationSettings = {
  cookingReminders: true,
  recipeSuggestions: false,
  appUpdates: false,
};

const DEFAULT_SOUND_HAPTICS: SoundHapticsSettings = {
  timerSound: true,
  hapticFeedback: true,
  scanCaptureSound: false,
};

export const PreferencesRepository = {
  async get(): Promise<UserPreferences> {
    const db = await getDatabase();
    const row = await db.getFirstAsync<{
      id: number;
      language: string;
      theme: string;
      defaultServings: number;
      dietaryPreferences: string;
      allergies: string;
      notifications: string;
      soundHaptics: string;
    }>('SELECT * FROM user_preferences WHERE id = 1');

    if (!row) {
      return {
        id: 1,
        language: 'en',
        theme: 'system',
        defaultServings: 4,
        dietaryPreferences: ['No specific preference'],
        allergies: [],
        notifications: DEFAULT_NOTIFICATIONS,
        soundHaptics: DEFAULT_SOUND_HAPTICS,
      };
    }

    return {
      id: row.id,
      language: (row.language as LanguageCode) || 'en',
      theme: (row.theme as AppearanceMode) || 'system',
      defaultServings: row.defaultServings || 4,
      dietaryPreferences: safeJsonParse<string[]>(row.dietaryPreferences, ['No specific preference']),
      allergies: safeJsonParse<string[]>(row.allergies, []),
      notifications: safeJsonParse<NotificationSettings>(row.notifications, DEFAULT_NOTIFICATIONS),
      soundHaptics: safeJsonParse<SoundHapticsSettings>(row.soundHaptics, DEFAULT_SOUND_HAPTICS),
    };
  },

  async update(partial: Partial<Omit<UserPreferences, 'id'>>): Promise<UserPreferences> {
    const current = await this.get();
    const updated: UserPreferences = { ...current, ...partial };
    const db = await getDatabase();
    await db.runAsync(
      `UPDATE user_preferences
       SET language = ?, theme = ?, defaultServings = ?, dietaryPreferences = ?, allergies = ?, notifications = ?, soundHaptics = ?
       WHERE id = 1`,
      updated.language,
      updated.theme,
      updated.defaultServings,
      JSON.stringify(updated.dietaryPreferences),
      JSON.stringify(updated.allergies),
      JSON.stringify(updated.notifications),
      JSON.stringify(updated.soundHaptics)
    );
    return updated;
  },

  async reset(): Promise<UserPreferences> {
    return this.update({
      language: 'en',
      theme: 'system',
      defaultServings: 4,
      dietaryPreferences: ['No specific preference'],
      allergies: [],
      notifications: DEFAULT_NOTIFICATIONS,
      soundHaptics: DEFAULT_SOUND_HAPTICS,
    });
  },
};

export const SavedRecipeRepository = {
  async getAll(): Promise<SavedRecipeRecord[]> {
    const db = await getDatabase();
    const rows = await db.getAllAsync<{
      id: string;
      scanId: string | null;
      dishName: string;
      description: string;
      category: string;
      recipeData: string;
      imageUri: string | null;
      createdAt: string;
    }>('SELECT * FROM saved_recipes ORDER BY createdAt DESC');

    const records: SavedRecipeRecord[] = [];
    for (const row of rows) {
      const recipe = safeJsonParse<Recipe | null>(row.recipeData, null);
      if (!recipe) continue;
      records.push({
        id: row.id,
        scanId: row.scanId ?? recipe.scanId ?? null,
        dishName: row.dishName,
        description: row.description,
        category: row.category,
        recipeData: row.scanId && !recipe.scanId ? { ...recipe, scanId: row.scanId } : recipe,
        imageUri: row.imageUri,
        createdAt: row.createdAt,
      });
    }
    return records;
  },

  async save(recipe: Recipe): Promise<SavedRecipeRecord> {
    const db = await getDatabase();
    const now = new Date().toISOString();
    const scanId = recipe.scanId || null;
    // Deduplicate by id, scanId (when present), or case-insensitive dishName
    const existing = scanId
      ? await db.getFirstAsync<{ id: string }>(
          'SELECT id FROM saved_recipes WHERE id = ? OR scanId = ? OR LOWER(dishName) = LOWER(?)',
          recipe.id,
          scanId,
          recipe.dishName
        )
      : await db.getFirstAsync<{ id: string }>(
          'SELECT id FROM saved_recipes WHERE id = ? OR LOWER(dishName) = LOWER(?)',
          recipe.id,
          recipe.dishName
        );
    const id = existing ? existing.id : recipe.id;
    const payload: Recipe = { ...recipe, id, ...(scanId ? { scanId } : {}) };

    await db.runAsync(
      `INSERT OR REPLACE INTO saved_recipes (id, scanId, dishName, description, category, recipeData, imageUri, createdAt)
       VALUES (?, ?, ?, ?, ?, ?, ?, ?)`,
      id,
      scanId,
      payload.dishName,
      payload.description,
      payload.category,
      JSON.stringify(payload),
      payload.imageUri || null,
      now
    );

    return {
      id,
      scanId,
      dishName: payload.dishName,
      description: payload.description,
      category: payload.category,
      recipeData: payload,
      imageUri: payload.imageUri || null,
      createdAt: now,
    };
  },

  async remove(id: string): Promise<void> {
    const db = await getDatabase();
    await db.runAsync('DELETE FROM saved_recipes WHERE id = ?', id);
  },
};

export const ScanHistoryRepository = {
  async getAll(): Promise<ScanHistoryRecord[]> {
    const db = await getDatabase();
    const rows = await db.getAllAsync<{
      id: string;
      dishName: string;
      description: string;
      category: string | null;
      visibleIngredients: string | null;
      source: string | null;
      confirmed: number | null;
      recipeId: string | null;
      imageUri: string | null;
      recipeData: string | null;
      scannedAt: string;
    }>('SELECT * FROM scan_history ORDER BY scannedAt DESC LIMIT 50');

    return rows.map((row) => ({
      id: row.id,
      dishName: row.dishName,
      description: row.description,
      category: row.category || 'Filipino Ulam',
      visibleIngredients: safeJsonParse<string[]>(row.visibleIngredients, []),
      source: row.source === 'manual' ? 'manual' : 'ai',
      confirmed: row.confirmed !== 0,
      recipeId: row.recipeId || null,
      imageUri: row.imageUri,
      recipeData: safeJsonParse<Recipe | null>(row.recipeData, null),
      scannedAt: row.scannedAt,
    }));
  },

  async add(entry: {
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
  }): Promise<ScanHistoryRecord> {
    const db = await getDatabase();
    const id = entry.id || `scan-${Date.now()}-${Math.random().toString(36).slice(2, 7)}`;
    const scannedAt = new Date().toISOString();
    const category = entry.category || 'Filipino Ulam';
    const visibleIngredients = entry.visibleIngredients || [];
    const source = entry.source || 'ai';
    const confirmed = entry.confirmed ?? true;
    const recipeId = entry.recipeId ?? entry.recipeData?.id ?? null;

    await db.runAsync(
      `INSERT OR REPLACE INTO scan_history (id, dishName, description, category, visibleIngredients, source, confirmed, recipeId, imageUri, recipeData, scannedAt)
       VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)`,
      id,
      entry.dishName,
      entry.description,
      category,
      JSON.stringify(visibleIngredients),
      source,
      confirmed ? 1 : 0,
      recipeId,
      entry.imageUri || null,
      entry.recipeData ? JSON.stringify(entry.recipeData) : null,
      scannedAt
    );

    return {
      id,
      dishName: entry.dishName,
      description: entry.description,
      category,
      visibleIngredients,
      source,
      confirmed,
      recipeId,
      imageUri: entry.imageUri || null,
      recipeData: entry.recipeData || null,
      scannedAt,
    };
  },

  async updateRecipeByScanId(scanId: string, dishName: string, recipe: Recipe): Promise<void> {
    const db = await getDatabase();
    const existing = await db.getFirstAsync<{ id: string }>(
      'SELECT id FROM scan_history WHERE id = ?',
      scanId
    );
    if (existing) {
      await db.runAsync(
        'UPDATE scan_history SET dishName = ?, category = ?, recipeId = ?, recipeData = ?, confirmed = 1 WHERE id = ?',
        dishName,
        recipe.category,
        recipe.id,
        JSON.stringify(recipe),
        scanId
      );
      return;
    }
    await this.updateRecipeForLatest(dishName, recipe);
  },

  async updateRecipeForLatest(dishName: string, recipe: Recipe): Promise<void> {
    const db = await getDatabase();
    const row = await db.getFirstAsync<{ id: string }>(
      'SELECT id FROM scan_history WHERE LOWER(dishName) = LOWER(?) ORDER BY scannedAt DESC LIMIT 1',
      dishName
    );
    if (row) {
      await db.runAsync(
        'UPDATE scan_history SET recipeId = ?, recipeData = ?, confirmed = 1 WHERE id = ?',
        recipe.id,
        JSON.stringify(recipe),
        row.id
      );
    }
  },

  async clearAll(): Promise<void> {
    const db = await getDatabase();
    await db.runAsync('DELETE FROM scan_history');
  },
};

export const ChatRepository = {
  async listConversations(): Promise<ChatConversationSummary[]> {
    const db = await getDatabase();
    const rows = await db.getAllAsync<{
      id: string;
      title: string;
      createdAt: string;
      updatedAt: string;
      messageCount: number;
    }>(
      `SELECT c.id, c.title, c.createdAt, c.updatedAt,
              (SELECT COUNT(*) FROM chat_messages m WHERE m.conversationId = c.id) AS messageCount
       FROM chat_conversations c
       ORDER BY c.updatedAt DESC
       LIMIT 30`
    );
    return rows.map((row) => ({
      id: row.id,
      title: row.title,
      messageCount: Number(row.messageCount) || 0,
      createdAt: row.createdAt,
      updatedAt: row.updatedAt,
    }));
  },

  async createConversation(title = 'New conversation'): Promise<ChatConversationSummary> {
    const db = await getDatabase();
    const now = new Date().toISOString();
    const id = `conv-${Date.now()}-${Math.random().toString(36).slice(2, 6)}`;
    await db.runAsync(
      `INSERT INTO chat_conversations (id, title, createdAt, updatedAt)
       VALUES (?, ?, ?, ?)`,
      id,
      title,
      now,
      now
    );
    return { id, title, messageCount: 0, createdAt: now, updatedAt: now };
  },

  async getOrCreateLatestConversationId(): Promise<string> {
    const list = await this.listConversations();
    if (list.length > 0) return list[0].id;
    const created = await this.createConversation();
    return created.id;
  },

  async getAll(conversationId: string): Promise<ChatMessageRecord[]> {
    const db = await getDatabase();
    const rows = await db.getAllAsync<{
      id: string;
      conversationId: string;
      sender: string;
      message: string;
      recommendedRecipe: string | null;
      videoSuggestion: string | null;
      createdAt: string;
    }>(
      'SELECT * FROM chat_messages WHERE conversationId = ? ORDER BY createdAt ASC',
      conversationId
    );
    return rows.map((row) => ({
      id: row.id,
      conversationId: row.conversationId,
      sender: row.sender === 'user' ? 'user' : 'assistant',
      message: row.message,
      recommendedRecipe: safeJsonParse(row.recommendedRecipe, null),
      videoSuggestion: safeJsonParse(row.videoSuggestion, null),
      status: 'sent',
      createdAt: row.createdAt,
    }));
  },

  async add(msg: ChatMessageRecord): Promise<void> {
    const db = await getDatabase();
    const now = msg.createdAt || new Date().toISOString();
    await db.runAsync(
      `INSERT OR IGNORE INTO chat_conversations (id, title, createdAt, updatedAt)
       VALUES (?, ?, ?, ?)`,
      msg.conversationId,
      'New conversation',
      now,
      now
    );

    await db.runAsync(
      `INSERT OR REPLACE INTO chat_messages (id, conversationId, sender, message, recommendedRecipe, videoSuggestion, createdAt)
       VALUES (?, ?, ?, ?, ?, ?, ?)`,
      msg.id,
      msg.conversationId,
      msg.sender,
      msg.message,
      msg.recommendedRecipe ? JSON.stringify(msg.recommendedRecipe) : null,
      msg.videoSuggestion ? JSON.stringify(msg.videoSuggestion) : null,
      now
    );

    if (msg.sender === 'user') {
      const existingConv = await db.getFirstAsync<{ title: string }>(
        'SELECT title FROM chat_conversations WHERE id = ?',
        msg.conversationId
      );
      const nextTitle =
        existingConv &&
        (existingConv.title === 'New conversation' || existingConv.title === 'Previous conversation')
          ? msg.message.trim().slice(0, 60)
          : existingConv?.title || msg.message.trim().slice(0, 60);
      await db.runAsync(
        'UPDATE chat_conversations SET title = ?, updatedAt = ? WHERE id = ?',
        nextTitle,
        now,
        msg.conversationId
      );
    } else {
      await db.runAsync(
        'UPDATE chat_conversations SET updatedAt = ? WHERE id = ?',
        now,
        msg.conversationId
      );
    }
  },

  async updateMessageRecipe(
    messageId: string,
    recommendedRecipe: ChatRecipeRecommendation
  ): Promise<void> {
    const db = await getDatabase();
    await db.runAsync(
      'UPDATE chat_messages SET recommendedRecipe = ? WHERE id = ?',
      JSON.stringify(recommendedRecipe),
      messageId
    );
  },

  async removeMessage(id: string): Promise<void> {
    const db = await getDatabase();
    await db.runAsync('DELETE FROM chat_messages WHERE id = ?', id);
  },

  async clear(conversationId: string): Promise<void> {
    const db = await getDatabase();
    await db.runAsync('DELETE FROM chat_messages WHERE conversationId = ?', conversationId);
  },
};
