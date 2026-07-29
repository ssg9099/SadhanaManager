package com.ssg9099.sadhanamanager.repository

import com.ssg9099.sadhanamanager.data.SadhanaRecord
import com.ssg9099.sadhanamanager.database.SadhanaDao
import kotlinx.coroutines.flow.Flow

class SadhanaRepository(private val sadhanaDao: SadhanaDao) {
    fun getRecordByDate(date: String): Flow<SadhanaRecord?> {
        return sadhanaDao.getRecordByDate(date)
    }

    suspend fun saveRecord(record: SadhanaRecord) {
        sadhanaDao.insertOrUpdate(record)
    }
}
