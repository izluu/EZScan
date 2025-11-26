package com.fpoly.beeflix.movie.qrcodescanning.screens.main.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fpoly.beeflix.movie.qrcodescanning.data.local.db.AppDatabase
import com.fpoly.beeflix.movie.qrcodescanning.data.local.entity.QrHistoryEntity
import com.fpoly.beeflix.movie.qrcodescanning.data.repository.QrHistoryRepository
import kotlinx.coroutines.launch

class QrHistoryViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getDB(application).qrHistoryDao()
    private val repository = QrHistoryRepository(dao)

    val historyList = repository.getAllHistory()

    fun insert(type: String, content: String, imagePath: String? = null) {
        viewModelScope.launch {
            val item = QrHistoryEntity(
                type = type,
                content = content,
                createdAt = System.currentTimeMillis(),
                imagePath = imagePath
            )
            repository.insert(item)
        }
    }

    fun delete(item: QrHistoryEntity) {
        viewModelScope.launch {
            repository.delete(item)
        }
    }

    fun clearAll() {
        viewModelScope.launch {
            repository.clearAll()
        }
    }
}