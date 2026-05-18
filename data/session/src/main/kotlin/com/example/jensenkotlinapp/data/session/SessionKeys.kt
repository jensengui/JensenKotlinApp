package com.example.jensenkotlinapp.data.session

import androidx.datastore.preferences.core.booleanPreferencesKey

internal object SessionKeys {
    val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
}
