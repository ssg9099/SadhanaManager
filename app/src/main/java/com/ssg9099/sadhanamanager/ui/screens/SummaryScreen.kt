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
import androidx.compose.ui.semantics.*
import java.time.temporal.ChronoUnit

@Composable
fun SummaryScreen(o: Options,today: LocalDate,vm: SummaryViewModel = viewModel()) {
    var monthly by rememberSaveable { mutableStateOf(false) }
    var offset by rememberSaveable { mutableLongStateOf(0L) }
    var share by rememberSaveable { mutableStateOf(false) }
    val start = if (monthly) today.withDayOfMonth(1).plusMonths(offset)
        else today.with(DayOfWeek.MONDAY).plusWeeks(offset)
    val end = if (monthly) start.plusMonths(1).minusDays(1) else start.plusDays(6)
    val previous = if (monthly) start.minusMonths(1) else start.minusWeeks(1)
    val rows by remember(previous,end) { vm.period(previous,end) }.collectAsStateWithLifecycle(initialValue = emptyList())
    val cards = rows.filter { it.record.date in start.toString()..end.toString() }
    val old = rows.filter { it.record.date < start.toString() }.sumOf { it.rounds }
    val stats = totals(cards,o.goal,minOf(end,today))
    val byDate = cards.associateBy { it.record.date }
    val count = ChronoUnit.DAYS.between(start,end).toInt()+1
    Page(t(R.string.stats)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FilterChip(!monthly,{ monthly = false; offset = 0 },{ Text(t(R.string.week)) })
            FilterChip(monthly,{ monthly = true; offset = 0 },{ Text(t(R.string.month)) })
        }
        Period(if (monthly) start.format(DateTimeFormatter.ofPattern("MMMM yyyy")) else "$start – $end",
            { offset += it }, { offset = 0 })
        Panel {
            Text("${stats.rounds} " + t(R.string.rounds), style = MaterialTheme.typography.headlineMedium)
            Text(t(R.string.previous) + " · $old")
            val peak = maxOf(o.goal,cards.maxOfOrNull { it.rounds } ?: 0)
            Row(Modifier.fillMaxWidth().height(112.dp), verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                repeat(count) { i ->
                    val date = start.plusDays(i.toLong())
                    val c = byDate[date.toString()]
                    val n = c?.rounds ?: 0
                    val status = c?.japaStatus(o.goal) ?: JapaStatus.EMPTY
                    val barColor = status.colors().fill
                    Box(Modifier.weight(1f).fillMaxHeight((n.toFloat()/peak).coerceAtLeast(0.02f))
                        .background(barColor, RoundedCornerShape(4.dp))
                        .semantics { contentDescription = "$date · $n" })
                }
            }
            Row(Modifier.fillMaxWidth(),horizontalArrangement = Arrangement.SpaceBetween) {
                Text(start.toString()); Text(end.toString())
            }
        }
        Panel {
            fun duration(n: Int) = "%d:%02d".format(n/60,n%60)
            val days = stats.days.coerceAtLeast(1)
            listOf(t(R.string.days) to "${stats.days} / $count", t(R.string.met) to "${stats.goals} · ${stats.goals*100/days}%",
                t(R.string.average) to "%.1f".format(stats.rounds.toDouble()/days),
                t(R.string.streak) to "${stats.current} / ${stats.longest}",
                t(R.string.wake) to (stats.wake?.let { duration(it) } ?: "—"),
                t(R.string.sleep_avg) to (stats.sleep?.let { duration(it) } ?: "—"),
                t(R.string.reading) to duration(stats.reading), t(R.string.hearing) to duration(stats.hearing),
                t(R.string.service) to duration(stats.service)).forEach { (key,value) ->
                Row { Text(key,Modifier.weight(1f)); Text(value) }
            }
            Text(t(R.string.basis),style = MaterialTheme.typography.bodySmall)
        }
        Button({ share = true },enabled = cards.isNotEmpty()) { Text(t(R.string.share)) }
        ExportPanel(start,end,o)
    }
    if (share) ReportPreview(cards.sortedBy { it.record.date },o) { share = false }
}
