package com.ssg9099.sadhanamanager.utils

import com.ssg9099.sadhanamanager.data.SadhanaWithSessions
import org.json.JSONArray
import org.json.JSONObject

object ExportImportUtils {

    fun generateSadhanaChartCsv(records: List<SadhanaWithSessions>, monthYear: String): String {
        val sb = StringBuilder()
        sb.append("Sadhana Chart\n")
        sb.append("Month/Year:,$monthYear\n\n")
        sb.append("Date,Wake Up Time,Sleep Time,Chanting Rounds,Chanting Completed Time,Reading time (mins),Reading Topic,Hearing time (mins),Hearing Topic,Service Name,Service Time\n")

        for (item in records.sortedBy { it.record.date }) {
            val r = item.record
            val totalRounds = item.sessions.sumOf { it.rounds }.let { if (it > 0) it else r.roundsCompleted }
            sb.append("${r.date},")
            sb.append("\"${r.wakeUpTime}\",")
            sb.append("\"${r.sleepTime}\",")
            sb.append("$totalRounds,")
            sb.append("\"${r.chantingCompletedTime}\",")
            sb.append("${r.readingDurationMinutes},")
            sb.append("\"${r.readingTopic.replace("\"", "\"\"")}\",")
            sb.append("${r.hearingDurationMinutes},")
            sb.append("\"${r.hearingTopic.replace("\"", "\"\"")}\",")
            sb.append("\"${r.serviceName.replace("\"", "\"\"")}\",")
            sb.append("\"${r.serviceTime.replace("\"", "\"\"")}\"\n")
        }

        sb.append("\nHereby I am confirming that whatever mentioned in my above sadhana chart is true and correct.\n")
        return sb.toString()
    }

    fun exportToJson(records: List<SadhanaWithSessions>): String {
        val root = JSONObject()
        val recordsArray = JSONArray()

        for (item in records) {
            val recObj = JSONObject().apply {
                put("date", item.record.date)
                put("wakeUpTime", item.record.wakeUpTime)
                put("sleepTime", item.record.sleepTime)
                put("roundsCompleted", item.record.roundsCompleted)
                put("readingTopic", item.record.readingTopic)
                put("readingDurationMinutes", item.record.readingDurationMinutes)
                put("hearingTopic", item.record.hearingTopic)
                put("hearingDurationMinutes", item.record.hearingDurationMinutes)
                put("serviceName", item.record.serviceName)
                put("serviceTime", item.record.serviceTime)
                put("chantingCompletedTime", item.record.chantingCompletedTime)
                put("wakeUpNotes", item.record.wakeUpNotes)
                put("sleepNotes", item.record.sleepNotes)

                val sessionsArray = JSONArray()
                for (s in item.sessions) {
                    val sObj = JSONObject().apply {
                        put("time", s.time)
                        put("rounds", s.rounds)
                    }
                    sessionsArray.put(sObj)
                }
                put("sessions", sessionsArray)
            }
            recordsArray.put(recObj)
        }
        root.put("version", 1)
        root.put("records", recordsArray)
        return root.toString(2)
    }
}
