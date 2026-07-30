package com.ssg9099.sadhanamanager.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsDataStore(private val context: Context) {

    companion object {
        val SHARE_HEADER = stringPreferencesKey("share_header")
        val SHARE_FOOTER = stringPreferencesKey("share_footer")
        val SHARE_NOTES = androidx.datastore.preferences.core.booleanPreferencesKey("share_notes")
        
        const val DEFAULT_HEADER = "Hare Krishna 🙏\n\nHare Krishna Prabhuji\nDandavat Pranam"
        const val DEFAULT_FOOTER = "YAS\n\nSharad Murari Das"
    }

    val shareHeader: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[SHARE_HEADER] ?: DEFAULT_HEADER
    }

    val shareFooter: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[SHARE_FOOTER] ?: DEFAULT_FOOTER
    }

    val shareNotes: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[SHARE_NOTES] ?: false
    }

    suspend fun saveShareHeader(header: String) {
        context.dataStore.edit { preferences ->
            preferences[SHARE_HEADER] = header
        }
    }

    suspend fun saveShareFooter(footer: String) {
        context.dataStore.edit { preferences ->
            preferences[SHARE_FOOTER] = footer
        }
    }

    suspend fun saveShareNotes(share: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[SHARE_NOTES] = share
        }
    }
}
