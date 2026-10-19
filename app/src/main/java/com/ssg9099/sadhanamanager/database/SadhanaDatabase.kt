package com.ssg9099.sadhanamanager.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.ssg9099.sadhanamanager.data.ChantingSession
import com.ssg9099.sadhanamanager.data.SadhanaRecord

@Database(entities = [SadhanaRecord::class, ChantingSession::class], version = 5, exportSchema = false)
abstract class SadhanaDatabase : RoomDatabase() {
    abstract fun sadhanaDao(): SadhanaDao

    companion object {
        @Volatile
        private var INSTANCE: SadhanaDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Add Hearing fields
                db.execSQL("ALTER TABLE sadhana_records ADD COLUMN hearingTopic TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE sadhana_records ADD COLUMN hearingDurationMinutes INTEGER NOT NULL DEFAULT 0")
                
                // Create ChantingSession table
                db.execSQL("CREATE TABLE IF NOT EXISTS `chanting_sessions` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `sadhanaDate` TEXT NOT NULL, `time` TEXT NOT NULL, `rounds` INTEGER NOT NULL, FOREIGN KEY(`sadhanaDate`) REFERENCES `sadhana_records`(`date`) ON UPDATE NO ACTION ON DELETE CASCADE )")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_chanting_sessions_sadhanaDate` ON `chanting_sessions` (`sadhanaDate`)")
                
                // Optional: Migrate existing roundsCompleted to sessions
                db.execSQL("INSERT INTO chanting_sessions (sadhanaDate, time, rounds) SELECT date, '12:00 AM', roundsCompleted FROM sadhana_records WHERE roundsCompleted > 0")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE sadhana_records ADD COLUMN wakeUpNotes TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE sadhana_records ADD COLUMN sleepNotes TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE sadhana_records ADD COLUMN serviceName TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE sadhana_records ADD COLUMN serviceTime TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE sadhana_records ADD COLUMN chantingCompletedTime TEXT NOT NULL DEFAULT ''")
            }
        }

        fun getDatabase(context: Context): SadhanaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SadhanaDatabase::class.java,
                    "sadhana_database"
                )
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
