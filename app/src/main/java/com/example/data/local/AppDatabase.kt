package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        SurahEntity::class,
        AyahEntity::class,
        BookmarkEntity::class,
        FavoriteEntity::class,
        NoteEntity::class,
        ReadingProgressEntity::class,
        HadithEntity::class,
        TasbeehStateEntity::class,
        TasbeehHistoryEntity::class,
        DuaCompletionEntity::class,
        SearchHistoryEntity::class,
        PlaybackHistoryEntity::class,
        DownloadedAudioEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun quranDao(): QuranDao
    abstract fun userLibraryDao(): UserLibraryDao
    abstract fun hadithDao(): HadithDao
    abstract fun spiritualDao(): SpiritualDao
    abstract fun audioLibraryDao(): AudioLibraryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "quran_hadith_db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = false)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
