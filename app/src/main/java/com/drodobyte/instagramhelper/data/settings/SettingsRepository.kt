package com.drodobyte.instagramhelper.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsRepository(private val context: Context) {

    private val lastImportedFileKey = stringPreferencesKey("last_imported_file_name")

    val lastImportedFileName: Flow<String?> = context.dataStore.data
        .map { preferences ->
            preferences[lastImportedFileKey]
        }

    suspend fun setLastImportedFileName(fileName: String) {
        context.dataStore.edit { preferences ->
            preferences[lastImportedFileKey] = fileName
        }
    }
}
