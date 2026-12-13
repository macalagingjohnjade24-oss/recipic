import type * as SQLite from 'expo-sqlite';

async function ensureColumn(
  db: SQLite.SQLiteDatabase,
  table: string,
  column: string,
  definition: string
): Promise<void> {
  const cols = await db.getAllAsync<{ name: string }>(`PRAGMA table_info(${table});`);
  if (!cols.some((c) => c.name === column)) {
    await db.execAsync(`ALTER TABLE ${table} ADD COLUMN ${column} ${definition};`);
  }
}

/**
 * Idempotent SQLite schema migrations.
 * Preserves existing user data across application restarts.
 */
export async function runMigrations(db: SQLite.SQLiteDatabase): Promise<void> {
  await db.execAsync(`
    CREATE TABLE IF NOT EXISTS user_profile (
      id INTEGER PRIMARY KEY CHECK (id = 1),
      nickname TEXT NOT NULL DEFAULT 'Alex',
      profileImage TEXT,
      cookingExperience TEXT NOT NULL DEFAULT 'Beginner',
      onboardingCompleted INTEGER NOT NULL DEFAULT 0,
      createdAt TEXT NOT NULL,
      updatedAt TEXT NOT NULL
    );

    CREATE TABLE IF NOT EXISTS user_preferences (
      id INTEGER PRIMARY KEY CHECK (id = 1),
      language TEXT NOT NULL DEFAULT 'en',
      theme TEXT NOT NULL DEFAULT 'system',
      defaultServings INTEGER NOT NULL DEFAULT 4,
      dietaryPreferences TEXT NOT NULL DEFAULT '[]',
      allergies TEXT NOT NULL DEFAULT '[]',
      notifications TEXT NOT NULL DEFAULT '{"cookingReminders":true,"recipeSuggestions":false,"appUpdates":false}',
      soundHaptics TEXT NOT NULL DEFAULT '{"timerSound":true,"hapticFeedback":true,"scanCaptureSound":false}'
    );

    CREATE TABLE IF NOT EXISTS saved_recipes (
      id TEXT PRIMARY KEY NOT NULL,
      scanId TEXT,
      dishName TEXT NOT NULL,
      description TEXT NOT NULL,
      category TEXT NOT NULL,
      recipeData TEXT NOT NULL,
      imageUri TEXT,
      createdAt TEXT NOT NULL
    );

    CREATE TABLE IF NOT EXISTS scan_history (
      id TEXT PRIMARY KEY NOT NULL,
      dishName TEXT NOT NULL,
      description TEXT NOT NULL,
      category TEXT DEFAULT 'Filipino Ulam',
      visibleIngredients TEXT DEFAULT '[]',
      source TEXT DEFAULT 'ai',
      confirmed INTEGER DEFAULT 1,
      recipeId TEXT,
      imageUri TEXT,
      recipeData TEXT,
      scannedAt TEXT NOT NULL
    );

    CREATE TABLE IF NOT EXISTS chat_conversations (
      id TEXT PRIMARY KEY NOT NULL,
      title TEXT NOT NULL DEFAULT 'New conversation',
      createdAt TEXT NOT NULL,
      updatedAt TEXT NOT NULL
    );

    CREATE TABLE IF NOT EXISTS chat_messages (
      id TEXT PRIMARY KEY NOT NULL,
      conversationId TEXT NOT NULL,
      sender TEXT NOT NULL,
      message TEXT NOT NULL,
      recommendedRecipe TEXT,
      videoSuggestion TEXT,
      createdAt TEXT NOT NULL
    );
  `);

  // Additive migrations for databases initialized prior to Phase 5/6
  await ensureColumn(db, 'saved_recipes', 'scanId', 'TEXT');
  await ensureColumn(db, 'scan_history', 'category', "TEXT DEFAULT 'Filipino Ulam'");
  await ensureColumn(db, 'scan_history', 'visibleIngredients', "TEXT DEFAULT '[]'");
  await ensureColumn(db, 'scan_history', 'source', "TEXT DEFAULT 'ai'");
  await ensureColumn(db, 'scan_history', 'confirmed', 'INTEGER DEFAULT 1');
  await ensureColumn(db, 'scan_history', 'recipeId', 'TEXT');

  const now = new Date().toISOString();
  await db.runAsync(
    `INSERT OR IGNORE INTO user_profile (id, nickname, profileImage, cookingExperience, onboardingCompleted, createdAt, updatedAt)
     VALUES (1, 'Alex', NULL, 'Beginner', 0, ?, ?)`,
    now,
    now
  );
  await db.runAsync(
    `INSERT OR IGNORE INTO user_preferences (id, language, theme, defaultServings, dietaryPreferences, allergies, notifications, soundHaptics)
     VALUES (1, 'en', 'system', 4, '["No specific preference"]', '[]', '{"cookingReminders":true,"recipeSuggestions":false,"appUpdates":false}', '{"timerSound":true,"hapticFeedback":true,"scanCaptureSound":false}')`
  );

  // Preserve any pre-Phase-7 chat_messages into chat_conversations without losing history
  await db.runAsync(
    `INSERT OR IGNORE INTO chat_conversations (id, title, createdAt, updatedAt)
     SELECT DISTINCT conversationId, 'Previous conversation', MIN(createdAt), MAX(createdAt)
     FROM chat_messages
     GROUP BY conversationId`
  );
}
