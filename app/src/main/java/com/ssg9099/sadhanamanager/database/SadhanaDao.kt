package com.ssg9099.sadhanamanager.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ssg9099.sadhanamanager.data.SadhanaRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface SadhanaDao {
    @Query("SELECT * FROM sadhana_records WHERE date = :date")
    fun getRecordByDate(date: String): Flow<SadhanaRecord?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(record: SadhanaRecord)
}
