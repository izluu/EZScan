package com.fpoly.beeflix.movie.qrcodescanning.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.fpoly.beeflix.movie.qrcodescanning.data.local.dao.QrHistoryDao
import com.fpoly.beeflix.movie.qrcodescanning.data.local.entity.QrHistoryEntity

@Database(
    entities = [QrHistoryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun qrHistoryDao(): QrHistoryDao

    companion object {

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDB(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "qr_scanner.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}