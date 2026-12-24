package com.fitera.app.data.local.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject

private val AppThemeKey = stringPreferencesKey("app_theme")

class PreferencesDataSource @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) {

    val appTheme: Flow<String?> = dataStore.data
        .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }
        .map { it[AppThemeKey] }
        .distinctUntilChanged()

    suspend fun setAppTheme(value: String) {
        dataStore.edit { it[AppThemeKey] = value }
    }
}
