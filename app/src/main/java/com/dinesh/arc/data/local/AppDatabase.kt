package com.dinesh.arc.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.dinesh.arc.data.news.BriefingCacheDao
import com.dinesh.arc.data.news.BriefingCacheEntity
import com.dinesh.arc.data.news.BriefingConverters

@Database(entities = [ArticleEntity::class, BriefingCacheEntity::class], version = 2, exportSchema = false)
@TypeConverters(BriefingConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun articleDao(): ArticleDao
    abstract fun briefingCacheDao(): BriefingCacheDao

    companion object {
        /** Adds the news summary cache, keeping saved articles. */
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `briefing_cache` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`prompt` TEXT NOT NULL, `text` TEXT NOT NULL, `sources` TEXT NOT NULL, `timestamp` INTEGER NOT NULL)"
                )
            }
        }

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "arc_reader_db"
                ).addMigrations(MIGRATION_1_2).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
