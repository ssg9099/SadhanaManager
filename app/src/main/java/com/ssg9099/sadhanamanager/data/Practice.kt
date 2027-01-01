package com.ssg9099.sadhanamanager.data

import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val clock = DateTimeFormatter.ofPattern("hh:mm a", Locale.US)
fun LocalTime.display(): String = format(clock)
fun minutes(value: String): Int? {
    val clean = value.trim().map { it.digitToIntOrNull()?.digitToChar() ?: it }.joinToString("")
    return runCatching { LocalTime.parse(clean.uppercase(Locale.US), clock) }
        .recoverCatching { LocalTime.parse(clean) }.getOrNull()?.toSecondOfDay()?.div(60)
}

val SadhanaWithSessions.rounds get() = sessions.sumOf { it.rounds }
val SadhanaWithSessions.ordered get() = sessions.sortedBy { minutes(it.time) ?: Int.MAX_VALUE }
fun SadhanaWithSessions.target(default: Int) = record.goal.takeIf { it > 0 } ?: default
enum class JapaStatus { EMPTY, PARTIAL, COMPLETE }

fun SadhanaWithSessions.japaStatus(default: Int): JapaStatus = when (rounds) {
    0 -> JapaStatus.EMPTY
    in 1 until target(default) -> JapaStatus.PARTIAL
    else -> JapaStatus.COMPLETE
}

fun SadhanaWithSessions.completion(default: Int): String {
    if (japaStatus(default) != JapaStatus.COMPLETE) return ""
    if (record.chantingCompletedTime.isNotBlank()) return record.chantingCompletedTime
    var count = 0
    return ordered.firstOrNull {
        count += it.rounds
        count >= target(default)
    }?.time.orEmpty()
}
fun emptyDay(date: LocalDate) = SadhanaWithSessions(SadhanaRecord(date.toString()), emptyList())

fun SadhanaWithSessions.normalized(): SadhanaWithSessions {
    // Pre-upgrade cards can contain an aggregate without individual sessions.
    return if (sessions.isEmpty() && record.roundsCompleted > 0)
        copy(sessions = listOf(ChantingSession(sadhanaDate = record.date, time = "", rounds = record.roundsCompleted)))
    else this
}

data class Totals(
    val rounds: Int, val days: Int, val goals: Int, val reading: Int, val hearing: Int,
    val service: Int, val wake: Int?, val sleep: Int?, val longest: Int, val current: Int
)

fun totals(cards: List<SadhanaWithSessions>, goal: Int, through: LocalDate): Totals {
    val met = cards.filter { it.japaStatus(goal) == JapaStatus.COMPLETE }.map { LocalDate.parse(it.record.date) }.toSet()
    var longest = 0
    var run = 0
    for (day in met.sorted()) {
        run = if (day.minusDays(1) in met) run + 1 else 1
        longest = maxOf(run, longest)
    }
    var cursor = through
    while (cursor in met) cursor = cursor.minusDays(1)
    fun List<Int>.mean() = if (isEmpty()) null else average().toInt()
    val rows = cards.map { it.record }
    return Totals(cards.sumOf { it.rounds }, rows.size, met.size,
        rows.sumOf { it.readingDurationMinutes }, rows.sumOf { it.hearingDurationMinutes },
        rows.sumOf { it.serviceTime.toIntOrNull() ?: 0 },
        rows.mapNotNull { minutes(it.wakeUpTime) }.mean(),
        rows.mapNotNull {
            val wake = minutes(it.wakeUpTime) ?: return@mapNotNull null
            val bed = minutes(it.sleepTime) ?: return@mapNotNull null
            (wake - bed + 1440) % 1440
        }.mean(), longest, through.toEpochDay().minus(cursor.toEpochDay()).toInt())
}
