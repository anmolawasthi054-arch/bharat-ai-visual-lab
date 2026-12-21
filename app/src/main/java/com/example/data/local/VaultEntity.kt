package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "revision_vault")
data class VaultEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val simId: String,
    val customTitle: String,
    val paramsEncoded: String,
    val headlineResult: String,
    val viewMode: String,
    val timestamp: Long = System.currentTimeMillis()
)
