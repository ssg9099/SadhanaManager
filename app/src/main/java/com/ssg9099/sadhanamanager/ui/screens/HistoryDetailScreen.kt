package com.ssg9099.sadhanamanager.ui.screens

import androidx.compose.foundation.*
import com.ssg9099.sadhanamanager.ui.theme.colors
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource as t
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ssg9099.sadhanamanager.R
import com.ssg9099.sadhanamanager.data.*
import com.ssg9099.sadhanamanager.viewmodel.*
import com.ssg9099.sadhanamanager.ui.components.TimePickerDialog
import java.time.*
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.launch

@Composable
fun HistoryDetailScreen(card: SadhanaWithSessions, o: Options, edit: () -> Unit) {
    val r = card.record
    Panel {
        Text(r.date,style = MaterialTheme.typography.titleLarge)
        Text(t(R.string.wake) + "  " + r.wakeUpTime + "   ·   " + t(R.string.sleep) + "  " + r.sleepTime)
        Text(t(R.string.japa) + "   ${card.rounds} / ${card.target(o.goal)}   " + card.completion(o.goal),
            modifier = Modifier.background(card.japaStatus(o.goal).colors().background, RoundedCornerShape(12.dp)).padding(10.dp),
            color = card.japaStatus(o.goal).colors().ink)
        card.ordered.forEach { Text("${it.time} · ${it.rounds} " + t(if (it.rounds == 1) R.string.one_round else R.string.rounds)) }
        Text(t(R.string.reading) + "   ${r.readingTopic} ${r.chapter} · ${r.readingDurationMinutes} " + t(R.string.mins))
        if (r.hearingTopic.isNotBlank()) {
            Text(t(R.string.topic) + "   " + r.hearingTopic.trim())
        }
        if (r.hearingSpeaker.isNotBlank()) {
            Text(t(R.string.speaker) + "   " + r.hearingSpeaker.trim())
        }
        if (r.hearingDurationMinutes > 0) {
            Text(t(R.string.hearing) + "   ${r.hearingDurationMinutes} " + t(R.string.mins))
        }
        Text(t(R.string.service) + "   ${r.serviceName} ${r.serviceTime}")
        listOf(r.wakeUpNotes,r.sleepNotes,r.notes).filter { it.isNotBlank() }.forEach { Text(it) }
        Button(edit) { Text(t(R.string.edit)) }
    }
}
