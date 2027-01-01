package com.ssg9099.sadhanamanager.repository

import android.content.Context
import com.ssg9099.sadhanamanager.data.*
import com.ssg9099.sadhanamanager.database.SadhanaDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import java.time.LocalDate

class SadhanaRepository(context: Context) {
    val dao = SadhanaDatabase.getDatabase(context.applicationContext).sadhanaDao()
    suspend fun day(date: LocalDate) = dao.day(date.toString())?.normalized() ?: emptyDay(date)
    fun range(start: LocalDate, end: LocalDate) =
        dao.range(start.toString(), end.toString()).map { list -> list.map { it.normalized() } }
            .flowOn(Dispatchers.Default)
    suspend fun all() = dao.range("0001","9999-12-31").first().map { it.normalized() }
}
