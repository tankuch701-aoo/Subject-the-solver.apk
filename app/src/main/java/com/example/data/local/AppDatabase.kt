package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        ChatSessionEntity::class,
        ChatMessageEntity::class,
        LocalUserEntity::class,
        McpConnectorEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun chatDao(): ChatDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `lesson_memories` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `title` TEXT NOT NULL,
                        `sourceType` TEXT NOT NULL,
                        `sourceRef` TEXT NOT NULL,
                        `subjectId` TEXT NOT NULL,
                        `extractedText` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `local_users` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `email` TEXT NOT NULL,
                        `passwordHash` TEXT NOT NULL,
                        `profileImagePath` TEXT,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_local_users_email` ON `local_users` (`email`)"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `created_lesson_posts` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `authorUserId` INTEGER NOT NULL,
                        `authorName` TEXT NOT NULL,
                        `authorAvatarPath` TEXT,
                        `title` TEXT NOT NULL,
                        `subjectId` TEXT NOT NULL,
                        `sourceNotes` TEXT NOT NULL,
                        `imagePathsJoined` TEXT NOT NULL,
                        `generatedPagesContent` TEXT NOT NULL,
                        `pageCount` INTEGER NOT NULL,
                        `isPublic` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DROP TABLE IF EXISTS `lesson_memories`")
                db.execSQL("DROP TABLE IF EXISTS `created_lesson_posts`")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `mcp_connectors` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `connectorType` TEXT NOT NULL,
                        `url` TEXT NOT NULL,
                        `iconKey` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `isEnabled` INTEGER NOT NULL,
                        `lastStatusNote` TEXT,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `mcp_connectors` ADD COLUMN `customLogoPath` TEXT")
                db.execSQL("ALTER TABLE `mcp_connectors` ADD COLUMN `mcpServerUrl` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `mcp_connectors` ADD COLUMN `serverUrl` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `mcp_connectors` ADD COLUMN `useOAuth` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `mcp_connectors` ADD COLUMN `oauthVerified` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `mcp_connectors` ADD COLUMN `discoveredToolsJson` TEXT NOT NULL DEFAULT ''")
                db.execSQL(
                    "UPDATE `mcp_connectors` SET `mcpServerUrl` = `url` WHERE `connectorType` = 'custom' AND `mcpServerUrl` = ''"
                )
                db.execSQL(
                    "UPDATE `mcp_connectors` SET `serverUrl` = `url` WHERE `connectorType` = 'browser' AND `serverUrl` = ''"
                )
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "dorsray_lomhat.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
