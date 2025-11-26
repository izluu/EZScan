package com.fpoly.beeflix.movie.qrcodescanning.data.repository

import com.fpoly.beeflix.movie.qrcodescanning.data.local.dao.QrHistoryDao
import com.fpoly.beeflix.movie.qrcodescanning.data.local.entity.QrHistoryEntity

class QrHistoryRepository(private val dao: QrHistoryDao) {

    fun getAllHistory() = dao.getAllHistory()

    suspend fun insert(history: QrHistoryEntity) = dao.insert(history)

    suspend fun delete(history: QrHistoryEntity) = dao.delete(history)

    suspend fun clearAll() = dao.clearAll()
}