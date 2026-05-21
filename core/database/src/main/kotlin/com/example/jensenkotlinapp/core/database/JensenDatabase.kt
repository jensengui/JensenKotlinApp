package com.example.jensenkotlinapp.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.jensenkotlinapp.core.database.dao.ContentDao
import com.example.jensenkotlinapp.core.database.entity.ContentEntity

@Database(
    entities = [ContentEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class JensenDatabase : RoomDatabase() {
    abstract fun contentDao(): ContentDao
}
