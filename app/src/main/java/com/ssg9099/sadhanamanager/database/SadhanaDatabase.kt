package com.ssg9099.sadhanamanager.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.ssg9099.sadhanamanager.data.SadhanaRecord

@Database(entities = [SadhanaRecord::class], version = 1, exportSchema = false)
abstract class SadhanaDatabase : RoomDatabase() {
    abstract fun sadhanaDao(): SadhanaDao

    companion object {
        @Volatile
        private var INSTANCE: SadhanaDatabase? = null

        fun getDatabase(context: Context): SadhanaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SadhanaDatabase::class.java,
                    "sadhana_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
