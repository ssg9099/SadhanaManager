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
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.text.font.FontWeight

@Composable
fun HomeScreen(vm: SadhanaViewModel, o: Options, today: LocalDate) {
    val state by vm.ui.collectAsStateWithLifecycle()
    val card = state.card
    if (card == null) {
        if (state.failed) Button(vm::retry) { Text(t(R.string.retry)) } else CircularProgressIndicator()
        return
    }
    val r = card.record
    val day = LocalDate.parse(r.date)
    val scope = rememberCoroutineScope()
    var calendar by rememberSaveable { mutableStateOf(false) }
    var share by rememberSaveable { mutableStateOf(false) }
    fun update(row: SadhanaRecord) = vm.edit(card.copy(record = row), o.goal)
    Page(listOf(t(R.string.greeting),o.name,"🙏").filter { it.isNotBlank() }.joinToString(" ")) {
        Period(day.format(DateTimeFormatter.ofPattern("EEE, d MMM yyyy", androidx.compose.ui.platform.LocalConfiguration.current.locales[0])),
            { vm.open(day.plusDays(it)) }, { calendar = true })
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically) {
            if (day != today) TextButton({ vm.open(today) }) { Text(t(R.string.today)) }
            else Text(t(R.string.today), style = MaterialTheme.typography.titleMedium)
            if (state.failed) Button(vm::retry) { Text(t(R.string.retry)) }
            else Text(if (state.saving) t(R.string.saving) else t(R.string.saved), color = MaterialTheme.colorScheme.secondary)
        }
        key(r.date) {
            Japa(card, o) { vm.edit(it, o.goal, true) }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TimeButton(t(R.string.wake), r.wakeUpTime, Modifier.weight(1f)) { update(r.copy(wakeUpTime = it)) }
                TimeButton(t(R.string.sleep), r.sleepTime, Modifier.weight(1f)) { update(r.copy(sleepTime = it)) }
            }
            Expand(t(R.string.reading), r.readingDurationMinutes.toString() + " " + t(R.string.mins), Icons.Default.Book) {
                Field(t(R.string.book), r.readingTopic) { update(r.copy(readingTopic = it)) }
                Field(t(R.string.chapter), r.chapter) { update(r.copy(chapter = it)) }
                Field(t(R.string.mins), r.readingDurationMinutes.takeIf { it > 0 }?.toString().orEmpty(), true) {
                    update(r.copy(readingDurationMinutes = it.toIntOrNull() ?: 0))
                }
                TextButton({ scope.launch {
                    val old = vm.repo.day(day.minusDays(1)).record
                    val current = vm.ui.value.card?.record ?: return@launch
                    if (old.readingTopic.isNotBlank() && current.date == r.date)
                        vm.edit(vm.ui.value.card!!.copy(record = current.copy(readingTopic = old.readingTopic, chapter = old.chapter)),o.goal)
                } }) { Text(t(R.string.copy)) }
            }
            Panel {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.Default.Headphones, null, tint = MaterialTheme.colorScheme.secondary)
                    Text(t(R.string.hearing), style = MaterialTheme.typography.titleMedium)
                }
                Field(t(R.string.topic), r.hearingTopic) { update(r.copy(hearingTopic = it)) }
                Field(t(R.string.speaker_optional), r.hearingSpeaker) { update(r.copy(hearingSpeaker = it)) }
                Field(t(R.string.mins), r.hearingDurationMinutes.takeIf { it > 0 }?.toString().orEmpty(), true) {
                    update(r.copy(hearingDurationMinutes = it.toIntOrNull() ?: 0))
                }
            }
            Expand(t(R.string.service), r.serviceTime, Icons.Default.VolunteerActivism) {
                Field(t(R.string.service), r.serviceName) { update(r.copy(serviceName = it)) }
                Field(t(R.string.mins), r.serviceTime) { update(r.copy(serviceTime = it)) }
                TextButton({ scope.launch {
                    val old = vm.repo.day(day.minusDays(1)).record
                    val now = vm.ui.value.card ?: return@launch
                    if (old.serviceName.isNotBlank() && now.record.date == r.date)
                        vm.edit(now.copy(record = now.record.copy(serviceName = old.serviceName, serviceTime = old.serviceTime)),o.goal)
                } }) { Text(t(R.string.copy)) }
            }
            Expand(t(R.string.notes), "", Icons.Default.Edit) {
                Field(t(R.string.wake), r.wakeUpNotes) { update(r.copy(wakeUpNotes = it)) }
                Field(t(R.string.sleep), r.sleepNotes) { update(r.copy(sleepNotes = it)) }
                Field(t(R.string.notes), r.notes) { update(r.copy(notes = it)) }
            }
        }
        Button({ share = true },Modifier.fillMaxWidth()) { Text(t(R.string.share)) }
        Text(listOf(t(R.string.quote_a), t(R.string.quote_b), t(R.string.quote_c))[day.dayOfYear % 3],
            color = MaterialTheme.colorScheme.secondary, style = MaterialTheme.typography.bodyLarge)
    }
    if (calendar) PickDate(day, { calendar = false }, vm::open)
    if (share) ReportPreview(listOf(card),o) { share = false }
}

@Composable
private fun Expand(title: String, detail: String, icon: androidx.compose.ui.graphics.vector.ImageVector,
                   content: @Composable ColumnScope.() -> Unit) {
    var open by rememberSaveable { mutableStateOf(false) }
    Panel {
        Row(Modifier.fillMaxWidth().clickable { open = !open }.heightIn(min = 48.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(icon,null,tint = MaterialTheme.colorScheme.secondary)
            Text(title,Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
            Text(detail.take(12))
            Icon(if (open) Icons.Default.ExpandLess else Icons.Default.ExpandMore,null)
        }
        if (open) content()
    }
}

@Composable
private fun Japa(card: SadhanaWithSessions, o: Options, change: (SadhanaWithSessions) -> Unit) {
    val goal = card.target(o.goal)
    val status = card.japaStatus(o.goal)
    val palette = status.colors()
    val complete = status == JapaStatus.COMPLETE
    val sessions = card.sessions
    var editing by rememberSaveable { mutableIntStateOf(-2) }
    var removed by remember { mutableStateOf<ChantingSession?>(null) }
    fun replace(list: List<ChantingSession>) = change(card.copy(sessions = list,
        record = card.record.copy(chantingCompletedTime = "")))
    val progress by animateFloatAsState((card.rounds.toFloat()/goal).coerceIn(0f,1f), label = "japa")
    Panel {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Box(contentAlignment = Alignment.Center) {
                CircularProgressIndicator(progress = { progress }, modifier = Modifier.size(108.dp), strokeWidth = 9.dp,
                    color = palette.fill, trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f))
                Text("${card.rounds} / $goal", fontWeight = FontWeight.Bold)
            }
            Column(Modifier.weight(1f)) {
                Text(t(R.string.japa), style = MaterialTheme.typography.titleLarge)
                Text(if (complete) "✓ " + t(R.string.met) else "${goal-card.rounds} " + t(R.string.left),
                    fontWeight = FontWeight.SemiBold)
                Text(t(R.string.before) + " " + LocalTime.of(o.cutoff/60,o.cutoff%60).display() + " · " +
                    sessions.filter { (minutes(it.time) ?: 1440) < o.cutoff }.sumOf { it.rounds },
                    style = MaterialTheme.typography.bodySmall)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(1,2,4,8).forEach { count ->
                FilledTonalButton({ replace(sessions + ChantingSession(sadhanaDate = card.record.date,
                    time = LocalTime.now().display(), rounds = count)) },Modifier.weight(1f),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.primary),
                    contentPadding = PaddingValues(4.dp)) {
                    Text("+$count")
                }
            }
        }
        TextButton({ editing = -1 }) { Text("+ " + t(R.string.session)) }
        sessions.withIndex().sortedBy { minutes(it.value.time) ?: 1440 }.forEach { (index,s) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${s.time}   ·   ${s.rounds} " + t(if (s.rounds == 1) R.string.one_round else R.string.rounds), Modifier.weight(1f))
                IconButton({ editing = index }) { Icon(Icons.Default.Edit,t(R.string.edit)) }
                IconButton({ removed = s; replace(sessions.filterIndexed { i,_ -> i != index }) }) {
                    Icon(Icons.Default.Delete,t(R.string.delete), tint = MaterialTheme.colorScheme.error)
                }
            }
        }
        removed?.let { last -> TextButton({ replace(sessions + last); removed = null }) { Text(t(R.string.undo)) } }
        if (complete) {
            TimeButton(t(R.string.completed),card.completion(o.goal)) { value ->
                change(card.copy(record = card.record.copy(chantingCompletedTime = value)))
            }
        }
        if (goal != o.goal) {
            TextButton({ change(card.copy(record = card.record.copy(goal = o.goal, chantingCompletedTime = ""))) }) {
                Text(t(R.string.goal) + " → " + o.goal)
            }
        }
    }
    if (editing >= -1) {
        val old = sessions.getOrNull(editing)
        var time by rememberSaveable { mutableStateOf(old?.time ?: LocalTime.now().display()) }
        var rounds by rememberSaveable { mutableStateOf(old?.rounds?.toString() ?: "1") }
        AlertDialog(onDismissRequest = { editing = -2 },title = { Text(t(R.string.session)) },
            text = { Column { TimeButton(t(R.string.time), time) { time = it }; Field(t(R.string.rounds),rounds,true) { rounds = it } } },
            confirmButton = { Button({
                val session = ChantingSession(sadhanaDate = card.record.date,time = time,rounds = rounds.toInt())
                replace(sessions.toMutableList().apply { if (old == null) add(session) else set(editing,session) })
                editing = -2
            }, enabled = rounds.toIntOrNull() in 1..1440) { Text(t(R.string.ok)) } },
            dismissButton = { TextButton({ editing = -2 }) { Text(t(R.string.cancel)) } })
    }
}
