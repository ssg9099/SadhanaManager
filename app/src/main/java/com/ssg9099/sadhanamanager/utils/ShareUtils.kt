package com.ssg9099.sadhanamanager.utils

import android.content.Context
import android.content.Intent
import com.ssg9099.sadhanamanager.data.*

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

object ShareUtils {
    private val dateFormat = DateTimeFormatter.ofPattern("EEE, d MMM yyyy", Locale.ENGLISH)

    // Keep user-entered text separate from formatting added for WhatsApp.
    data class Line(val label: String = "", val text: String = "") {
        fun render(whatsapp: Boolean): String {
            val title = if (whatsapp && label.isNotEmpty()) "*$label*" else label
            return listOf(title, text).filter { it.isNotEmpty() }.joinToString(" ")
        }
    }

    fun report(cards: List<SadhanaWithSessions>, o: Options, whatsapp: Boolean = true): String =
        lines(cards, o).joinToString("\n") { it.render(whatsapp) }

    fun lines(cards: List<SadhanaWithSessions>, o: Options): List<Line> = buildList {
        val daily = cards.size == 1
        if (o.header.isNotBlank()) {
            add(Line(text = o.header.trim()))
            add(Line())
        }
        add(Line(if (daily) "🪷 Daily Sadhana" else "🪷 Sadhana Report"))
        if (!daily && cards.isNotEmpty()) {
            val goals = cards.count { it.japaStatus(o.goal) == JapaStatus.COMPLETE }
            add(Line(text = "📿 ${rounds(cards.sumOf { it.rounds })} · $goals/${cards.size} days on target"))
        }
        for (card in cards.sortedBy { it.record.date }) {
            val r = card.record
            val date = LocalDate.parse(r.date).format(dateFormat)
            if (!daily) add(Line())
            add(Line("📅 $date"))
            val details = buildList {
                fun field(label: String, vararg parts: String) {
                    val value = parts.map { it.trim() }.filter { it.isNotBlank() }.joinToString(" · ")
                    if (value.isNotEmpty()) add(Line(label, value))
                }
                if (o.times) {
                    field("🌅 Wake-up", r.wakeUpTime)
                    field("🌙 Bedtime", r.sleepTime)
                }
                if (card.rounds > 0) {
                    val goal = card.target(o.goal)
                    val remaining = goal - card.rounds
                    field("📿 Japa", "${card.rounds}/$goal rounds")
                    if (remaining <= 0) {
                        val time = card.completion(o.goal).trim()
                        add(Line(text = if (time.isEmpty()) "✅ Goal reached" else "✅ Goal reached at $time"))
                    } else {
                        add(Line(text = "🟡 ${rounds(remaining)} left"))
                    }
                    if (daily) {
                        val byTime = card.ordered.groupBy { it.time.trim() }
                        if (byTime.size > 1) {
                            byTime.forEach { (time, sessions) ->
                                val prefix = if (time.isEmpty()) "" else "$time · "
                                add(Line(text = "   • $prefix${rounds(sessions.sumOf { it.rounds })}"))
                            }
                        } else if (remaining > 0) {
                            field("🕒 Session", byTime.keys.single())
                        }
                    }
                }
                if (o.learning) {
                    field("📖 Reading", r.readingTopic, r.chapter, duration(r.readingDurationMinutes))
                    val hearingLabel = if (r.hearingTopic.isBlank()) "🎧 Hearing" else "🎧 Hearing topic"
                    field(hearingLabel, r.hearingTopic, duration(r.hearingDurationMinutes))
                    field("🎙️ Speaker", r.hearingSpeaker)
                }
                if (o.service) {
                    val time = r.serviceTime.trim()
                    field("🤲 Service", r.serviceName, time.toIntOrNull()?.let(::duration) ?: time)
                }
                if (o.notes) {
                    field("🌤 Wake-up note", r.wakeUpNotes)
                    field("🌙 Bedtime note", r.sleepNotes)
                    field("📝 Notes", r.notes)
                }
            }
            if (daily) add(Line())
            if (details.isEmpty()) add(Line(text = "No activities to share yet.")) else addAll(details)
        }
        if (o.footer.isNotBlank()) {
            add(Line())
            add(Line(text = o.footer.trim()))
        }
    }

    private fun rounds(count: Int) = if (count == 1) "1 round" else "$count rounds"
    private fun duration(value: Int) = if (value > 0) "$value min" else ""

    fun send(context: Context, text: String, whatsapp: Boolean) {
        val intent = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,text)
        if (whatsapp) {
            try {
                context.startActivity(Intent(intent).setPackage("com.whatsapp").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                return
            } catch (_: android.content.ActivityNotFoundException) { }
        }
        context.startActivity(Intent.createChooser(intent,null).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
