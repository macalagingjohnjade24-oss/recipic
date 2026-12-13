package com.recipic.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        UserProfileEntity::class,
        UserPreferencesEntity::class,
        SavedRecipeEntity::class,
        ScanHistoryEntity::class,
        ChatConversationEntity::class,
        ChatMessageEntity::class,
        CookingTimerEntity::class,
        OnlineImageCacheEntity::class,
    ],
    version = 4,
    exportSchema = true,
)
abstract class RecipicDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun userPreferencesDao(): UserPreferencesDao
    abstract fun savedRecipeDao(): SavedRecipeDao
    abstract fun scanHistoryDao(): ScanHistoryDao
    abstract fun chatDao(): ChatDao
    abstract fun cookingTimerDao(): CookingTimerDao
    abstract fun onlineImageCacheDao(): OnlineImageCacheDao

    companion object {
        private const val DB_NAME = "recipic.db"

        /**
         * Additive migration preserving all Milestone 1 user profile, preferences,
         * saved recipes, and scan history rows.
         */
        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE scan_history ADD COLUMN recognizedDishName TEXT NOT NULL DEFAULT ''"
                )
                db.execSQL(
                    "ALTER TABLE scan_history ADD COLUMN status TEXT NOT NULL DEFAULT 'identified'"
                )
                db.execSQL(
                    "ALTER TABLE scan_history ADD COLUMN confidenceLabel TEXT NOT NULL DEFAULT ''"
                )
                db.execSQL(
                    "ALTER TABLE scan_history ADD COLUMN alternativesJson TEXT NOT NULL DEFAULT '[]'"
                )
                db.execSQL(
                    "ALTER TABLE scan_history ADD COLUMN updatedAt TEXT NOT NULL DEFAULT ''"
                )
                db.execSQL(
                    "UPDATE scan_history SET recognizedDishName = dishName WHERE recognizedDishName = ''"
                )
                db.execSQL(
                    "UPDATE scan_history SET updatedAt = scannedAt WHERE updatedAt = ''"
                )
            }
        }

        /**
         * Additive Milestone 3 migration adding saved recipe serving persistence &
         * wall-clock cooking timer recovery table while preserving all Milestone 1 & 2 rows.
         */
        val MIGRATION_2_3: Migration = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE saved_recipes ADD COLUMN selectedServings INTEGER NOT NULL DEFAULT 4"
                )
                db.execSQL(
                    "ALTER TABLE saved_recipes ADD COLUMN updatedAt TEXT NOT NULL DEFAULT ''"
                )
                db.execSQL(
                    "UPDATE saved_recipes SET updatedAt = createdAt WHERE updatedAt = ''"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `cooking_timer_state` (
                        `id` INTEGER NOT NULL,
                        `recipeId` TEXT NOT NULL,
                        `recipeTitle` TEXT NOT NULL,
                        `stepIndex` INTEGER NOT NULL,
                        `stepTitle` TEXT NOT NULL,
                        `totalDurationSec` INTEGER NOT NULL,
                        `remainingSec` INTEGER NOT NULL,
                        `phase` TEXT NOT NULL,
                        `endTimestampMs` INTEGER NOT NULL,
                        `lastUpdatedMs` INTEGER NOT NULL,
                        `completionAlertShown` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        /**
         * Additive Milestone 4 migration adding persistent recipe context on chat conversations,
         * structured recommendation/video storage on chat messages, and 24-hour dish-image cache table
         * while preserving all Milestone 1, 2, and 3 data intact.
         */
        val MIGRATION_3_4: Migration = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE chat_conversations ADD COLUMN recipeContextJson TEXT DEFAULT NULL"
                )
                db.execSQL(
                    "ALTER TABLE chat_messages ADD COLUMN recommendedRecipesJson TEXT DEFAULT NULL"
                )
                db.execSQL(
                    "ALTER TABLE chat_messages ADD COLUMN resolvedVideosJson TEXT DEFAULT NULL"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `online_image_cache` (
                        `cacheKey` TEXT NOT NULL,
                        `dishName` TEXT NOT NULL,
                        `imageUrl` TEXT NOT NULL,
                        `provider` TEXT NOT NULL,
                        `photographer` TEXT NOT NULL,
                        `license` TEXT,
                        `licenseUrl` TEXT,
                        `sourceUrl` TEXT NOT NULL,
                        `attribution` TEXT NOT NULL,
                        `width` INTEGER NOT NULL,
                        `height` INTEGER NOT NULL,
                        `fetchedAtMs` INTEGER NOT NULL,
                        PRIMARY KEY(`cacheKey`)
                    )
                    """.trimIndent()
                )
            }
        }

        fun create(context: Context): RecipicDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                RecipicDatabase::class.java,
                DB_NAME,
            )
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                .build()
    }
}
