package com.os2027.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        TaskEntity::class, EventEntity::class, GoalEntity::class, JournalEntity::class,
        NoteEntity::class, ProjectEntity::class, TxEntity::class, DocEntity::class,
        ItemEntity::class, HabitLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): AppDao

    companion object {
        const val NAME = "os2027.db"
        const val SCHEMA = 1

        @Volatile
        private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, NAME)
                    .build()
                    .also { instance = it }
            }

        fun close() {
            synchronized(this) {
                instance?.close()
                instance = null
            }
        }
    }
}
