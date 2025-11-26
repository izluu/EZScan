package com.fpoly.beeflix.movie.qrcodescanning.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.fpoly.beeflix.movie.qrcodescanning.data.local.entity.QrHistoryEntity


@Dao
interface QrHistoryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(history: QrHistoryEntity)

    @Query("SELECT * FROM qr_history ORDER BY createdAt DESC")
    fun getAllHistory(): LiveData<List<QrHistoryEntity>>

    @Delete
    suspend fun delete(history: QrHistoryEntity)

    @Query("DELETE FROM qr_history")
    suspend fun clearAll()
}