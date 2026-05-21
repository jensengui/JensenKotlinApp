package com.example.jensenkotlinapp.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "contents")
data class ContentEntity(
    @PrimaryKey val id: String,
    val title: String,
    val summary: String,
    val body: String,
    val updatedAt: Long,
)
