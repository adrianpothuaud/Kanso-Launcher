package com.kanso.launcher.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.kanso.launcher.data.model.GroupAppEntity
import com.kanso.launcher.data.model.GroupEntity

@Database(
    entities = [GroupEntity::class, GroupAppEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun groupDao(): GroupDao
    abstract fun groupAppDao(): GroupAppDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "kanso_launcher_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
