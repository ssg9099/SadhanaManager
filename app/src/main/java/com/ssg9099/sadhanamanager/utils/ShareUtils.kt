package com.ssg9099.sadhanamanager.utils

import android.content.Context
import android.content.Intent
import com.ssg9099.sadhanamanager.viewmodel.SadhanaUiState

object ShareUtils {
    fun shareReport(context: Context, state: SadhanaUiState) {
        val chantingText = if (state.chantingSessions.isEmpty()) {
            "No sessions"
        } else {
            state.chantingSessions.joinToString("\n") { 
                "${it.time} - ${it.rounds} rounds"
            }
        }

        // Build the report manually to ensure strict left-alignment
        val sb = StringBuilder()
        sb.append(state.shareHeader.trim()).append("\n\n")
        sb.append("Sadhana Report - ").append(DateUtils.getDisplayDate(state.date)).append("\n\n")
        
        sb.append("🌅 Wake-up : ").append(state.wakeUpTime)
        if (state.shareNotes && state.wakeUpNotes.isNotEmpty()) {
            sb.append(" (").append(state.wakeUpNotes).append(")")
        }
        sb.append("\n")
        
        sb.append("🌙 Sleep : ").append(state.sleepTime)
        if (state.shareNotes && state.sleepNotes.isNotEmpty()) {
            sb.append(" (").append(state.sleepNotes).append(")")
        }
        sb.append("\n\n")
        
        sb.append("📿 Chanting\n").append(chantingText).append("\n\n")
        sb.append("Total Rounds : ").append(state.totalRounds).append("\n\n")
        
        sb.append("📖 Reading\n")
        sb.append("Topic : ").append(state.readingTopic).append("\n")
        sb.append("Duration : ").append(state.readingDurationMinutes).append(" mins\n\n")
        
        sb.append("👂 Hearing\n")
        sb.append("Topic : ").append(state.hearingTopic).append("\n")
        sb.append("Duration : ").append(state.hearingDurationMinutes).append(" mins\n\n")
        
        sb.append(state.shareFooter.trim())

        val report = sb.toString()

        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, report)
            type = "text/plain"
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        try {
            val whatsappIntent = Intent(sendIntent).apply {
                `package` = "com.whatsapp"
            }
            context.startActivity(whatsappIntent)
        } catch (e: Exception) {
            val chooserIntent = Intent.createChooser(sendIntent, "Share Sadhana Report").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(chooserIntent)
            } catch (ex: Exception) {
                ex.printStackTrace()
            }
        }
    }
}
