package com.ssg9099.sadhanamanager.data

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map

private val Context.store by preferencesDataStore("settings")

data class Options(
    val name: String = "", val theme: String = "SYSTEM", val goal: Int = 16,
    val cutoff: Int = 480, val morning: Int = 360, val evening: Int = 1200,
    val reminders: Boolean = false, val eveningEnabled: Boolean = false,
    val header: String = "Hare Krishna 🙏", val footer: String = "",
    val notes: Boolean = false, val times: Boolean = true, val service: Boolean = true,
    val learning: Boolean = true, val locked: Boolean = false,
    val events: String = "", val language: String = "", val syncUri: String = "",
    val backup: Boolean = true
)

class SettingsDataStore(private val context: Context) {
    val options = context.store.data.map { p ->
        fun str(key: String, default: String = "") = p[stringPreferencesKey(key)] ?: default
        fun int(key: String, default: Int) = p[intPreferencesKey(key)] ?: default
        fun flag(key: String, default: Boolean = false) = p[booleanPreferencesKey(key)] ?: default
        Options(str("name"), str("theme_mode", "SYSTEM"), int("goal",16),
            int("cutoff",480), int("reminder_hour",6)*60 + int("reminder_minute",0),
            int("evening",1200), flag("reminders_enabled"), flag("evening_enabled"),
            str("share_header", Options().header), str("share_footer"), flag("share_notes"),
            flag("times",true), flag("service",true), flag("learning",true), flag("lock"),
            str("events"), str("language"), str("sync"), flag("backup",true))
    }

    suspend fun save(o: Options) {
        context.store.edit { p ->
            mapOf("name" to o.name, "theme_mode" to o.theme, "share_header" to o.header,
                "share_footer" to o.footer, "events" to o.events, "language" to o.language,
                "sync" to o.syncUri).forEach { (k,v) -> p[stringPreferencesKey(k)] = v }
            mapOf("goal" to o.goal, "cutoff" to o.cutoff, "reminder_hour" to o.morning/60,
                "reminder_minute" to o.morning%60, "evening" to o.evening)
                .forEach { (k,v) -> p[intPreferencesKey(k)] = v }
            mapOf("reminders_enabled" to o.reminders, "evening_enabled" to o.eveningEnabled,
                "share_notes" to o.notes, "times" to o.times, "service" to o.service,
                "learning" to o.learning, "lock" to o.locked, "backup" to o.backup)
                .forEach { (k,v) -> p[booleanPreferencesKey(k)] = v }
        }
    }
}
