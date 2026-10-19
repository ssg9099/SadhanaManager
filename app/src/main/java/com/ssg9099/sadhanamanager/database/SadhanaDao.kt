package com.ssg9099.sadhanamanager.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.ssg9099.sadhanamanager.data.ChantingSession
import com.ssg9099.sadhanamanager.data.SadhanaRecord
import com.ssg9099.sadhanamanager.data.SadhanaWithSessions
import kotlinx.coroutines.flow.Flow

@Dao
interface SadhanaDao {
    @Transaction
    @Query("SELECT * FROM sadhana_records WHERE date = :date")
    fun getSadhanaWithSessions(date: String): Flow<SadhanaWithSessions?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(record: SadhanaRecord)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: ChantingSession)

    @Delete
    suspend fun deleteSession(session: ChantingSession)
    
    @Query("SELECT * FROM sadhana_records WHERE date = :date")
    suspend fun getRecordSync(date: String): SadhanaRecord?

    @Query("SELECT date FROM sadhana_records")
    fun getAllRecordedDates(): Flow<List<String>>

    @Transaction
    @Query("SELECT * FROM sadhana_records WHERE date BETWEEN :startDate AND :endDate")
    fun getRecordsInRange(startDate: String, endDate: String): Flow<List<SadhanaWithSessions>>

    @Transaction
    @Query("SELECT * FROM sadhana_records")
    fun getAllRecordsList(): Flow<List<SadhanaWithSessions>>
}
