package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "abotalal_ui_prefs")

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val NIGHT_MODE = booleanPreferencesKey("night_mode")
        val LANGUAGE = stringPreferencesKey("language")
    }

    val nightMode: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.NIGHT_MODE] ?: false
    }

    val language: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.LANGUAGE] ?: "system"
    }

    suspend fun setNightMode(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.NIGHT_MODE] = enabled
        }
    }

    suspend fun setLanguage(langCode: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = langCode
        }
    }
}
