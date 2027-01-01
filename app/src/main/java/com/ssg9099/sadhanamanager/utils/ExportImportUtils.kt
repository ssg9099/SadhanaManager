package com.ssg9099.sadhanamanager.utils

import com.ssg9099.sadhanamanager.data.*
import java.time.LocalDate
import org.json.*
import android.graphics.*
import android.graphics.pdf.PdfDocument
import java.io.OutputStream

object ExportImportUtils {
    fun exportToJson(records: List<SadhanaWithSessions>): String {
        val root = JSONObject()
        val recordsArray = JSONArray()

        for (item in records) {
            val completedTime = item.record.chantingCompletedTime
            val recObj = JSONObject().apply {
                put("goal", item.record.goal)
                put("notes", item.record.notes)
                put("chapter", item.record.chapter)
                put("date", item.record.date)
                put("wakeUpTime", item.record.wakeUpTime)
                put("sleepTime", item.record.sleepTime)
                put("roundsCompleted", item.rounds)
                put("readingTopic", item.record.readingTopic)
                put("readingDurationMinutes", item.record.readingDurationMinutes)
                put("hearingTopic", item.record.hearingTopic)
                put("hearingSpeaker", item.record.hearingSpeaker)
                put("hearingDurationMinutes", item.record.hearingDurationMinutes)
                put("serviceName", item.record.serviceName)
                put("serviceTime", item.record.serviceTime)
                put("chantingCompletedTime", completedTime)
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
        root.put("version", 2)
        root.put("records", recordsArray)
        return root.toString(2)
    }

    fun parse(json: String): List<SadhanaWithSessions> {
        val root = JSONObject(json)
        require(root.getInt("version") in 1..2)
        val records = root.getJSONArray("records")
        return List(records.length()) { i ->
            val obj = records.getJSONObject(i)
            val date = LocalDate.parse(obj.getString("date")).toString()
            val list = obj.getJSONArray("sessions")
            val sessions = List(list.length()) { index ->
                val s = list.getJSONObject(index)
                ChantingSession(sadhanaDate = date, time = s.getString("time"),
                    rounds = s.getInt("rounds").also { require(it in 1..100000) })
            }
            val record = SadhanaRecord(date, obj.optString("wakeUpTime"),obj.optString("sleepTime"),
                obj.getInt("roundsCompleted").also { require(it in 0..1000000) },obj.optString("readingTopic"),
                obj.optInt("readingDurationMinutes"),obj.optString("hearingTopic"),obj.optInt("hearingDurationMinutes"),
                obj.optString("wakeUpNotes"),obj.optString("sleepNotes"),obj.optString("serviceName"),
                obj.optString("serviceTime"),obj.optString("chantingCompletedTime"),obj.optString("chapter"),
                obj.optString("notes"),obj.optInt("goal",16).also { require(it in 0..100000) },
                hearingSpeaker = obj.optString("hearingSpeaker"))
            SadhanaWithSessions(record,sessions).normalized()
        }
    }

    private fun table(cards: List<SadhanaWithSessions>, goal: Int): List<List<String>> =
        listOf(listOf("Date","Wake","Sleep","Japa","Completed","Reading (min)","Hearing (min)","Speaker","Service")) +
            cards.sortedBy { it.record.date }.map { c ->
                val r = c.record
                listOf(r.date,r.wakeUpTime,r.sleepTime,"${c.rounds}/${c.target(goal)}",c.completion(goal),
                    "${r.readingDurationMinutes}  ${r.readingTopic} ${r.chapter}",
                    "${r.hearingDurationMinutes}  ${r.hearingTopic}", r.hearingSpeaker.trim(), "${r.serviceTime}  ${r.serviceName}")
            }

    fun csv(cards: List<SadhanaWithSessions>, goal: Int, period: String): String {
        fun quote(value: String): String {
            val safe = if (value.trimStart().firstOrNull() in listOf('=','+','-','@')) "'$value" else value
            return "\"" + safe.replace("\"","\"\"") + "\""
        }
        return "Sadhana,$period\r\n" + table(cards,goal).joinToString("\r\n") { row ->
            row.joinToString(",") { quote(it) }
        }
    }

    fun pdf(cards: List<SadhanaWithSessions>, goal: Int, period: String, stream: OutputStream) {
        val rows = table(cards,goal)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 9f }
        val widths = listOf(75,62,62,50,72,137,128,98,112)
        val doc = PdfDocument()
        try {
            (rows.drop(1).chunked(20).ifEmpty { listOf(emptyList()) }).forEachIndexed { index, chunk ->
                val page = doc.startPage(PdfDocument.PageInfo.Builder(842,595,index+1).create())
                val canvas = page.canvas
                paint.textSize = 16f
                canvas.drawText("Sadhana   ·   $period",24f,35f,paint)
                paint.textSize = 9f
                (listOf(rows.first()) + chunk).forEachIndexed { i,row ->
                    val y = 52f+i*24f
                    paint.color = if (i == 0) Color.rgb(44,88,60) else if (i%2 == 1) Color.rgb(255,247,230) else Color.WHITE
                    canvas.drawRect(23f,y,819f,y+24,paint)
                    paint.color = if (i == 0) Color.WHITE else Color.BLACK
                    var x = 26f
                    row.forEachIndexed { col,value ->
                        val text = value.replace('\n',' ')
                        val len = paint.breakText(text,true,widths[col]-10f,null)
                        canvas.drawText(text.take(len) + if (len < text.length) "…" else "",x,y+15,paint)
                        x += widths[col]
                    }
                }
                doc.finishPage(page)
            }
            doc.writeTo(stream)
        } finally { doc.close() }
    }
}
