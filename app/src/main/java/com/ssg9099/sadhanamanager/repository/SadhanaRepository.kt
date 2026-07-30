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

    suspend fun saveShareHeader(header: String) = settingsDataStore.saveShareHeader(header)
    suspend fun saveShareFooter(footer: String) = settingsDataStore.saveShareFooter(footer)
    suspend fun saveShareNotes(share: Boolean) = settingsDataStore.saveShareNotes(share)
}
