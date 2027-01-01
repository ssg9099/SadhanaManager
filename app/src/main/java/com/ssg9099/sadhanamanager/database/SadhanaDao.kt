package com.ssg9099.sadhanamanager.database

import androidx.room.*
import com.ssg9099.sadhanamanager.data.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SadhanaDao {
    @Transaction
    @Query("SELECT * FROM sadhana_records WHERE date = :date")
    suspend fun day(date: String): SadhanaWithSessions?

    @Transaction
    @Query("SELECT * FROM sadhana_records WHERE date BETWEEN :start AND :end ORDER BY date DESC")
    fun range(start: String, end: String): Flow<List<SadhanaWithSessions>>

    @Query("""
        UPDATE sadhana_records SET goal = :goal, chantingCompletedTime = ''
        WHERE date >= :start AND goal != :goal
    """)
    suspend fun applyGoalFrom(start: String, goal: Int)

    @Upsert
    suspend fun saveRecord(record: SadhanaRecord)

    @Query("DELETE FROM chanting_sessions WHERE sadhanaDate = :date")
    suspend fun clearSessions(date: String)

    @Insert
    suspend fun insertSessions(sessions: List<ChantingSession>)

    @Transaction
    suspend fun save(card: SadhanaWithSessions) {
        val date = card.record.date
        saveRecord(card.record.copy(roundsCompleted = card.rounds))
        clearSessions(date)
        insertSessions(card.sessions.map { it.copy(id = 0, sadhanaDate = date) })
    }

    @Transaction
    suspend fun restoreMissing(cards: List<SadhanaWithSessions>): Int {
        var count = 0
        for (card in cards) {
            if (day(card.record.date) == null) {
                save(card)
                count++
            }
        }
        return count
    }
}
