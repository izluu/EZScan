package com.fpoly.beeflix.movie.qrcodescanning.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "qr_history")
data class QrHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val type: String,
    val content: String,
    val createdAt: Long,
    val imagePath: String? = null
)