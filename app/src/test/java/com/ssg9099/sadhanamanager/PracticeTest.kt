package com.ssg9099.sadhanamanager

import com.ssg9099.sadhanamanager.data.*
import com.ssg9099.sadhanamanager.utils.ExportImportUtils
import com.ssg9099.sadhanamanager.utils.ShareUtils
import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class PracticeTest {
    private val date = LocalDate.of(2026,12,31)
    private val card = emptyDay(date).copy(sessions = listOf(
        ChantingSession(1,date.toString(),"06:45 PM",4),
        ChantingSession(2,date.toString(),"04:30 AM",8),
        ChantingSession(3,date.toString(),"08:00 AM",4)
    ))

    @Test fun completionUsesChronologyAndCustomGoals() {
        assertEquals("08:00 AM",card.completion(12))
        assertEquals("06:45 PM",card.completion(16))
        assertEquals("",card.completion(20))
        assertEquals(0,minutes("12:00 AM"))
        assertEquals(720,minutes("12:00 PM"))
        assertEquals(270,minutes("०४:३० AM"))
    }

    @Test fun storedGoalsAreHistorical() {
        val row = card.copy(record = card.record.copy(goal = 8))
        assertEquals("04:30 AM",row.completion(18))
        assertEquals(1,totals(listOf(row),18,date).goals)
    }

    @Test fun legacyTotalsArePreserved() {
        val old = SadhanaWithSessions(SadhanaRecord("2025-01-01",roundsCompleted = 5),emptyList())
        assertEquals(5,old.normalized().normalized().rounds)
    }

    @Test fun separatesStreaksAndWrapsSleepAtMidnight() {
        val rows = listOf(0L,2L,3L).map { card.copy(record = card.record.copy(
            date = date.minusDays(it).toString(),wakeUpTime = "04:30 AM",sleepTime = "09:00 PM")) }
        val stats = totals(rows,16,date)
        assertEquals(2,stats.longest)
        assertEquals(1,stats.current)
        assertEquals(450,stats.sleep)
        assertEquals(48,stats.rounds)
    }

    @Test fun sharingRespectsPrivateNotesAndServiceOptions() {
        val row = card.copy(record = card.record.copy(notes = "private",serviceName = "kitchen"))
        val report = ShareUtils.report(listOf(row),Options())
        assertFalse(report.contains("private"))
        assertTrue(report.contains("kitchen"))
        assertFalse(ShareUtils.report(listOf(row),Options(service = false)).contains("kitchen"))
    }

    @Test fun chartEscapesInputAndUsesCorrectGoal() {
        val row = card.copy(record = card.record.copy(readingTopic = "A, \"B\""))
        val csv = ExportImportUtils.csv(listOf(row),12,"December")
        assertTrue(csv.contains("16/12"))
        assertTrue(csv.contains("A, \"\"B\"\""))
    }

    @Test fun japaStatusFollowsTheSelectedThreshold() {
        fun at(n: Int) = card.copy(sessions = listOf(card.sessions.first().copy(rounds = n)))
        assertEquals(JapaStatus.EMPTY,emptyDay(date).japaStatus(25))
        assertEquals(JapaStatus.PARTIAL,at(24).japaStatus(25))
        assertEquals(JapaStatus.COMPLETE,at(25).japaStatus(25))
        assertEquals(JapaStatus.COMPLETE,at(26).japaStatus(25))
        assertEquals(JapaStatus.PARTIAL,at(26).japaStatus(32))
        assertEquals(JapaStatus.COMPLETE,at(16).japaStatus(16))
        val old = at(26).copy(record = card.record.copy(goal = 32, chantingCompletedTime = "05:00 AM"))
        assertEquals(JapaStatus.PARTIAL,old.japaStatus(16))
        assertEquals("",old.completion(16))
    }

    @Test fun partialReportHidesUnfilledFieldsAndUnsharedNotes() {
        val row = card.copy(record = card.record.copy(
            wakeUpTime = "04:00 AM", readingTopic = "Gita", hearingDurationMinutes = 20,
            serviceName = "   ", serviceTime = "0", notes = "private"))
        val report = ShareUtils.report(listOf(row), Options(goal = 17, header = "", footer = " "))
        assertTrue(report.contains("*📿 Japa* 16/17 rounds"))
        assertTrue(report.contains("🟡 1 round left"))
        assertTrue(report.contains("*📖 Reading* Gita\n"))
        assertTrue(report.contains("*🎧 Hearing* 20 min"))
        for (missing in listOf("Bedtime","Goal reached","private","Service","· 0 min","\n\n\n"))
            assertFalse(report.contains(missing))
        assertTrue(report.lines().none { it.trim().endsWith("·") })
    }

    @Test fun hearingTopicCanBeSharedWithoutMinutes() {
        val row = emptyDay(date).copy(record = SadhanaRecord(date.toString(), hearingTopic = "Bhagavad Gita"))
        val report = ShareUtils.report(listOf(row), Options())
        assertTrue(report.contains("*🎧 Hearing topic* Bhagavad Gita"))
        assertFalse(report.contains("0 min"))
        assertFalse(ShareUtils.report(listOf(row), Options(learning = false)).contains("Bhagavad Gita"))
    }

    @Test fun optionalSpeakerRespectsHearingSharingAndAppearsInExports() {
        val row = card.copy(record = card.record.copy(hearingSpeaker = "  Ananda Das  "))
        val report = ShareUtils.report(listOf(row), Options())
        assertTrue(report.contains("*🎙️ Speaker* Ananda Das"))
        assertFalse(report.contains("🎧 Hearing"))
        assertFalse(ShareUtils.report(listOf(card), Options()).contains("Speaker"))
        assertFalse(ShareUtils.report(listOf(row), Options(learning = false)).contains("Ananda Das"))
        assertTrue(ExportImportUtils.csv(listOf(row), 16, "December").contains("\"Ananda Das\""))
    }

    @Test fun emptyCardHasACleanFallback() {
        val report = ShareUtils.report(listOf(emptyDay(date)), Options(header = "", footer = ""))
        assertEquals("*🪷 Daily Sadhana*\n*📅 Thu, 31 Dec 2026*\n\nNo activities to share yet.", report)
    }

    @Test fun completeReportUsesOnlySelectedSectionsAndChronologicalSessions() {
        val row = card.copy(record = card.record.copy(wakeUpTime = "03:55 AM", serviceTime = "45",
            readingTopic = "Private book", notes = "Grateful"))
        val options = Options(times = false, learning = false, notes = true, footer = "  Thank you  ")
        val text = ShareUtils.report(listOf(row),options)
        assertTrue(text.contains("✅ Goal reached at 06:45 PM"))
        assertTrue(text.contains("*🤲 Service* 45 min"))
        assertTrue(text.contains("*📝 Notes* Grateful"))
        assertTrue(text.endsWith("\n\nThank you"))
        assertTrue(text.indexOf("04:30 AM") < text.indexOf("08:00 AM"))
        assertFalse(text.contains("Private book"))
        assertFalse(text.contains("03:55 AM"))
        assertFalse(ShareUtils.report(listOf(row),options,whatsapp = false).contains("*"))
    }

    @Test fun periodReportSummarizesEachDaysOwnGoal() {
        val other = card.copy(record = card.record.copy(date = "2027-01-01", goal = 26))
        val text = ShareUtils.report(listOf(other,card),Options())
        assertTrue(text.contains("32 rounds · 1/2 days on target"))
        assertTrue(text.indexOf("31 Dec") < text.indexOf("1 Jan"))
        assertFalse(text.contains("•"))
    }
}
