package com.Arina.tooltrackerfinal

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import android.content.Context

@Database(
    entities = [ToolOperation::class],
    version = 1
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun toolOperationDao(): ToolOperationDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "tool_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}