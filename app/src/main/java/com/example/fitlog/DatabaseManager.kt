package com.example.fitlog

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.fitlog.data.AppDatabase

object DatabaseManager {
    private var database: AppDatabase? = null
    
    fun getDatabase(context: Context): AppDatabase {
        if (database == null) {
            val migration1to2 = object : Migration(1, 2) {
                override fun migrate(database: SupportSQLiteDatabase) {
                    // Drop and recreate meal_entry table with new schema (Long ID instead of String ID)
                    database.execSQL("DROP TABLE IF EXISTS meal_entry")
                    database.execSQL("""
                        CREATE TABLE IF NOT EXISTS meal_entry (
                            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                            food_name TEXT NOT NULL,
                            quantity REAL NOT NULL,
                            calories REAL NOT NULL,
                            protein REAL NOT NULL,
                            fat REAL NOT NULL,
                            carbs REAL NOT NULL,
                            date TEXT NOT NULL,
                            timestamp INTEGER NOT NULL DEFAULT 0
                        )
                    """.trimIndent())
                }
            }
            
            database = Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "fitlog.db"
            )
            .addMigrations(migration1to2)
            .fallbackToDestructiveMigration()
            .build()
        }
        return database!!
    }
}
