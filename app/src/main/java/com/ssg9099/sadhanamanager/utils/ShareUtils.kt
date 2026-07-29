package com.ssg9099.sadhanamanager.utils

import android.content.Context
import android.content.Intent
import com.ssg9099.sadhanamanager.viewmodel.SadhanaUiState

object ShareUtils {
    fun shareToWhatsApp(context: Context, state: SadhanaUiState) {
        val report = """
            Hare Krishna 🙏
            
            *Sadhana Report - ${DateUtils.getDisplayDate(state.date)}*
            
            🌅 Wake-up: ${state.wakeUpTime}
            🌙 Sleep: ${state.sleepTime}
            
            📿 Chanting: ${state.roundsCompleted}/16
            
            📖 Reading
            Topic: ${state.readingTopic}
            Duration: ${state.readingDurationMinutes} mins
            
            Hare Krishna 🙏
        """.trimIndent()

        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, report)
            type = "text/plain"
            `package` = "com.whatsapp"
        }

        try {
            context.startActivity(sendIntent)
        } catch (e: Exception) {
            // Fallback to generic share if WhatsApp is not installed
            val genericIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, report)
                type = "text/plain"
            }
            context.startActivity(Intent.createChooser(genericIntent, "Share Sadhana Report"))
        }
    }
}
