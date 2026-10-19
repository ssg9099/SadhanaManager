package com.ssg9099.sadhanamanager.repository

import com.ssg9099.sadhanamanager.data.ChantingSession
import com.ssg9099.sadhanamanager.data.SadhanaRecord
import com.ssg9099.sadhanamanager.data.SadhanaWithSessions
import com.ssg9099.sadhanamanager.data.SettingsDataStore
import com.ssg9099.sadhanamanager.database.SadhanaDao
import kotlinx.coroutines.flow.Flow

class SadhanaRepository(
    private val sadhanaDao: SadhanaDao,
    private val settingsDataStore: SettingsDataStore
) {
    fun getSadhanaWithSessions(date: String): Flow<SadhanaWithSessions?> {
        return sadhanaDao.getSadhanaWithSessions(date)
    }

    fun getAllRecordedDates(): Flow<List<String>> {
        return sadhanaDao.getAllRecordedDates()
    }

    fun getRecordsInRange(startDate: String, endDate: String): Flow<List<SadhanaWithSessions>> {
        return sadhanaDao.getRecordsInRange(startDate, endDate)
    }

    fun getAllRecordsList(): Flow<List<SadhanaWithSessions>> {
        return sadhanaDao.getAllRecordsList()
    }

    suspend fun saveRecord(record: SadhanaRecord) {
        sadhanaDao.insertOrUpdate(record)
    }

    suspend fun addChantingSession(session: ChantingSession) {
        // Ensure record exists before adding session due to foreign key
        val record = sadhanaDao.getRecordSync(session.sadhanaDate)
        if (record == null) {
            sadhanaDao.insertOrUpdate(SadhanaRecord(date = session.sadhanaDate))
        }
        sadhanaDao.insertSession(session)
    }

    suspend fun deleteChantingSession(session: ChantingSession) {
        sadhanaDao.deleteSession(session)
    }

    // Settings
    val shareHeader = settingsDataStore.shareHeader
    val shareFooter = settingsDataStore.shareFooter
    val shareNotes = settingsDataStore.shareNotes
    val themeMode = settingsDataStore.themeMode
    val remindersEnabled = settingsDataStore.remindersEnabled
    val reminderHour = settingsDataStore.reminderHour
    val reminderMinute = settingsDataStore.reminderMinute

    suspend fun saveShareHeader(header: String) = settingsDataStore.saveShareHeader(header)
    suspend fun saveShareFooter(footer: String) = settingsDataStore.saveShareFooter(footer)
    suspend fun saveShareNotes(share: Boolean) = settingsDataStore.saveShareNotes(share)
    suspend fun saveThemeMode(mode: String) = settingsDataStore.saveThemeMode(mode)
    suspend fun saveRemindersEnabled(enabled: Boolean, hour: Int, minute: Int) = settingsDataStore.saveRemindersEnabled(enabled, hour, minute)
    suspend fun saveReminderTime(hour: Int, minute: Int) = settingsDataStore.saveReminderTime(hour, minute)
}
