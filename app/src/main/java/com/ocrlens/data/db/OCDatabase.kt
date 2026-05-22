package com.ocrlens.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.ocrlens.data.model.OCRHistory
import com.ocrlens.data.model.OCRTag
import com.ocrlens.logger.DebugLogger

@Database(
    entities = [OCRHistory::class, OCRTag::class],
    version = 1,
    exportSchema = false
)
abstract class OCRDatabase : RoomDatabase() {
    abstract fun ocrHistoryDao(): OCRHistoryDao
    abstract fun ocrTagDao(): OCRTagDao

    companion object {
        @Volatile
        private var INSTANCE: OCRDatabase? = null

        fun getInstance(context: Context): OCRDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(context: Context): OCRDatabase {
            return try {
                Room.databaseBuilder(
                    context.applicationContext,
                    OCRDatabase::class.java,
                    "ocr_lens.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
            } catch (e: Exception) {
                DebugLogger.e("OCDatabase", "Failed to create database", "DB-ERR-001", e)
                Room.databaseBuilder(
                    context.applicationContext,
                    OCRDatabase::class.java,
                    "ocr_lens_fallback.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
            }
        }
    }
}
