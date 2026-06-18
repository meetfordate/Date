package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        MvpConfigEntity::class,
        UserEntity::class,
        ProfileEntity::class,
        LikeEntity::class,
        MatchEntity::class,
        MessageEntity::class,
        ReportEntity::class,
        BlockEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDao(): AppDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "milan_database"
                )
                .fallbackToDestructiveMigration() // Automatically clear entries if schema changes during rapid development
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
