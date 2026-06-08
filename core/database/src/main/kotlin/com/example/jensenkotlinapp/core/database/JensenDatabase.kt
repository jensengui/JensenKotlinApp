package com.example.jensenkotlinapp.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.jensenkotlinapp.core.database.dao.ContentDao
import com.example.jensenkotlinapp.core.database.entity.ContentEntity

/**
 * 应用唯一的 Room 数据库定义。
 *
 * 当前只有一张 content 表。exportSchema = false（Sample 项目，
 * 不跟踪迁移历史）。DAO 接口通过 contentDao() 暴露，供 data 层
 * RoomContentLocalDataSource 使用。
 */
@Database(
    entities = [ContentEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class JensenDatabase : RoomDatabase() {
    abstract fun contentDao(): ContentDao
}
