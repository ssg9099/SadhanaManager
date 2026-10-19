package com.ssg9099.sadhanamanager.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Calendar
import java.util.concurrent.TimeUnit

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsDataStore(private val context: Context) {

    companion object {
        val SHARE_HEADER = stringPreferencesKey("share_header")
        val SHARE_FOOTER = stringPreferencesKey("share_footer")
        val SHARE_NOTES = androidx.datastore.preferences.core.booleanPreferencesKey("share_notes")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val REMINDERS_ENABLED = androidx.datastore.preferences.core.booleanPreferencesKey("reminders_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        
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

    val themeMode: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[THEME_MODE] ?: "SYSTEM"
    }

    val remindersEnabled: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[REMINDERS_ENABLED] ?: false
    }

    val reminderHour: Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[REMINDER_HOUR] ?: 6
    }

    val reminderMinute: Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[REMINDER_MINUTE] ?: 0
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

    suspend fun saveThemeMode(mode: String) {
        context.dataStore.edit { preferences ->
            preferences[THEME_MODE] = mode
        }
    }

    suspend fun saveRemindersEnabled(enabled: Boolean, hour: Int = 6, minute: Int = 0) {
        context.dataStore.edit { preferences ->
            preferences[REMINDERS_ENABLED] = enabled
        }
        scheduleReminder(context, enabled, hour, minute)
    }

    suspend fun saveReminderTime(hour: Int, minute: Int) {
        context.dataStore.edit { preferences ->
            preferences[REMINDER_HOUR] = hour
            preferences[REMINDER_MINUTE] = minute
        }
    }

    fun scheduleReminder(context: Context, enabled: Boolean, targetHour: Int, targetMinute: Int) {
        val workManager = androidx.work.WorkManager.getInstance(context)
        if (enabled) {
            val currentDate = Calendar.getInstance()
            val dueDate = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, targetHour)
                set(Calendar.MINUTE, targetMinute)
                set(Calendar.SECOND, 0)
                if (before(currentDate)) {
                    add(Calendar.HOUR_OF_DAY, 24)
                }
            }
            val initialDelay = dueDate.timeInMillis - currentDate.timeInMillis

            val constraints = androidx.work.Constraints.Builder()
                .setRequiredNetworkType(androidx.work.NetworkType.NOT_REQUIRED)
                .build()
            val periodicRequest = androidx.work.PeriodicWorkRequestBuilder<com.ssg9099.sadhanamanager.worker.SadhanaReminderWorker>(
                24, TimeUnit.HOURS
            )
                .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
                .setConstraints(constraints)
                .build()
            workManager.enqueueUniquePeriodicWork(
                "sadhana_daily_reminder",
                androidx.work.ExistingPeriodicWorkPolicy.UPDATE,
                periodicRequest
            )
        } else {
            workManager.cancelUniqueWork("sadhana_daily_reminder")
        }
    }
}
