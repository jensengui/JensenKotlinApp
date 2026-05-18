package com.example.jensenkotlinapp.core.datastore

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore

val Context.appPreferencesDataStore by preferencesDataStore(name = "app_preferences")
