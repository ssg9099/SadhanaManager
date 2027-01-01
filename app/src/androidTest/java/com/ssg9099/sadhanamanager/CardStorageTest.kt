package com.ssg9099.sadhanamanager

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.ssg9099.sadhanamanager.data.*
import com.ssg9099.sadhanamanager.database.SadhanaDatabase
import com.ssg9099.sadhanamanager.utils.ExportImportUtils
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class CardStorageTest {
    @Test fun saveDeleteAndRestoreAcrossYearBoundary() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val db = Room.inMemoryDatabaseBuilder(context, SadhanaDatabase::class.java).build()
        try {
            val dao = db.sadhanaDao()
            val date = "2026-12-31"
            val card = SadhanaWithSessions(SadhanaRecord(date, readingTopic = "Gita", chapter = "4",
                notes = "draft", hearingTopic = "Bhagavatam", hearingSpeaker = "Ananda Das", goal = 12),listOf(ChantingSession(0,date,"06:00 AM",12)))
            dao.save(card)
            val before = requireNotNull(dao.day(date))
            assertEquals("draft",before.record.notes)
            assertEquals(12,before.rounds)
            val encoded = ExportImportUtils.exportToJson(listOf(before))
            val restored = ExportImportUtils.parse(encoded)
            assertEquals("4",restored.single().record.chapter)
            assertEquals("Bhagavatam",restored.single().record.hearingTopic)
            assertEquals("Ananda Das",restored.single().record.hearingSpeaker)
            val legacy = org.json.JSONObject(encoded)
            legacy.getJSONArray("records").getJSONObject(0).remove("hearingSpeaker")
            assertEquals("", ExportImportUtils.parse(legacy.toString()).single().record.hearingSpeaker)
            dao.save(before.copy(sessions = emptyList()))
            assertEquals(0,dao.restoreMissing(restored))
            assertEquals(0,dao.day(date)?.normalized()?.rounds)
            dao.save(card.copy(record = card.record.copy(date = "2027-01-01")))
            assertEquals(listOf(date),dao.range("2026-12-01",date).first().map { it.record.date })
        } finally {
            db.close()
        }
    }

    @Test fun goalChangeKeepsPastDaysAndRecalculatesCompletion() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val db = Room.inMemoryDatabaseBuilder(context, SadhanaDatabase::class.java).build()
        try {
            val dao = db.sadhanaDao()
            for (date in listOf("2026-12-31","2027-01-01")) {
                dao.save(SadhanaWithSessions(
                    SadhanaRecord(date, goal = 16, chantingCompletedTime = "06:00 AM"),
                    listOf(ChantingSession(0, date, "06:00 AM", 16))))
            }
            dao.applyGoalFrom("2027-01-01", 25)
            val old = requireNotNull(dao.day("2026-12-31"))
            assertEquals(16, old.record.goal)
            assertEquals("06:00 AM", old.record.chantingCompletedTime)
            val today = requireNotNull(dao.day("2027-01-01"))
            assertEquals(25, today.record.goal)
            assertEquals("", today.record.chantingCompletedTime)
            assertEquals(JapaStatus.PARTIAL, today.japaStatus(16))
            assertEquals(16, today.rounds)
        } finally { db.close() }
    }

    @Test fun upgradePreservesAnExistingCard() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val file = "migration-${java.util.UUID.randomUUID()}.db"
        val date = "2026-01-02"
        try {
            context.openOrCreateDatabase(file,0,null).use { db ->
                db.execSQL("""CREATE TABLE sadhana_records (
                    date TEXT NOT NULL PRIMARY KEY, wakeUpTime TEXT NOT NULL, sleepTime TEXT NOT NULL,
                    roundsCompleted INTEGER NOT NULL, readingTopic TEXT NOT NULL, readingDurationMinutes INTEGER NOT NULL,
                    hearingTopic TEXT NOT NULL, hearingDurationMinutes INTEGER NOT NULL, wakeUpNotes TEXT NOT NULL,
                    sleepNotes TEXT NOT NULL, serviceName TEXT NOT NULL, serviceTime TEXT NOT NULL,
                    chantingCompletedTime TEXT NOT NULL)""")
                db.execSQL("""CREATE TABLE chanting_sessions (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, sadhanaDate TEXT NOT NULL,
                    time TEXT NOT NULL, rounds INTEGER NOT NULL,
                    FOREIGN KEY(sadhanaDate) REFERENCES sadhana_records(date) ON DELETE CASCADE)""")
                db.execSQL("CREATE INDEX index_chanting_sessions_sadhanaDate ON chanting_sessions(sadhanaDate)")
                db.execSQL("INSERT INTO sadhana_records VALUES ('$date','','',8,'Gita',20,'',0,'early','','','','')")
                db.execSQL("INSERT INTO chanting_sessions VALUES (1,'$date','05:30 AM',8)")
                db.version = 5
            }
            val db = Room.databaseBuilder(context,SadhanaDatabase::class.java,file)
                .addMigrations(SadhanaDatabase.MIGRATION_5_6, SadhanaDatabase.MIGRATION_6_7).build()
            try {
                val card = requireNotNull(db.sadhanaDao().day(date))
                assertEquals("early",card.record.wakeUpNotes)
                assertEquals("Gita",card.record.readingTopic)
                assertEquals(8,card.rounds)
                assertEquals("",card.record.chapter)
                assertEquals("",card.record.hearingSpeaker)
            } finally { db.close() }
        } finally { context.deleteDatabase(file) }
    }
}
