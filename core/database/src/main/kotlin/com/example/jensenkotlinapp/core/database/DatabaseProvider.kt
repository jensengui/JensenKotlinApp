package com.example.jensenkotlinapp.core.database

import android.content.Context
import androidx.room.Room

object DatabaseProvider {
    fun create(context: Context): JensenDatabase =
        Room
            .databaseBuilder(
                context.applicationContext,
                JensenDatabase::class.java,
                "jensen.db",
            ).build()
}
