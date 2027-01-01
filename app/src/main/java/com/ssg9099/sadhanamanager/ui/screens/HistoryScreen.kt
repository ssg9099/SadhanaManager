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
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun HistoryScreen(o: Options, today: LocalDate, edit: (LocalDate) -> Unit, vm: HistoryViewModel = viewModel()) {
    var cursor by rememberSaveable { mutableLongStateOf(today.toEpochDay()) }
    val day = LocalDate.ofEpochDay(cursor)
    val first = day.withDayOfMonth(1)
    val rows by remember(first) { vm.month(first) }.collectAsStateWithLifecycle(initialValue = emptyList())
    val cards = rows.associateBy { it.record.date }
    val locale = androidx.compose.ui.platform.LocalConfiguration.current.locales[0]
    Page(t(R.string.history)) {
        Period(day.format(DateTimeFormatter.ofPattern("MMMM yyyy",locale)),
            { cursor = day.plusMonths(it).toEpochDay() }, { cursor = today.toEpochDay() })
        Panel {
            Row {
                DayOfWeek.values().forEach {
                    Box(Modifier.weight(1f),contentAlignment = Alignment.Center) {
                        Text(it.getDisplayName(TextStyle.SHORT,locale), style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
            val offset = first.dayOfWeek.value - 1
            repeat((offset + day.lengthOfMonth() + 6)/7) { week ->
                Row {
                    repeat(7) { column ->
                        val number = week*7 + column - offset + 1
                        if (number !in 1..day.lengthOfMonth()) Spacer(Modifier.weight(1f)) else {
                            val date = first.withDayOfMonth(number)
                            val card = cards[date.toString()]
                            val status = card?.japaStatus(o.goal) ?: JapaStatus.EMPTY
                            val palette = status.colors()
                            val met = status == JapaStatus.COMPLETE
                            val desc = when { card == null -> t(R.string.empty); met -> t(R.string.met); else -> t(R.string.partial) }
                            val colors = MaterialTheme.colorScheme
                            Surface({ cursor = date.toEpochDay() },Modifier.weight(1f).heightIn(min = 52.dp)
                                .semantics { stateDescription = desc; selected = day == date },shape = RoundedCornerShape(10.dp),
                                border = if (day == date) BorderStroke(2.dp, colors.primary) else null,
                                color = if (card == null) colors.surface else palette.background,
                                contentColor = palette.ink) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(number.toString())
                                    Text(if (met) "✓" else if (card != null) "◐" else "–")
                                }
                            }
                        }
                    }
                }
            }
            Text("✓ " + t(R.string.met) + "   ◐ " + t(R.string.partial) + "   – " + t(R.string.empty), style = MaterialTheme.typography.labelMedium)
        }
        HistoryDetailScreen(cards[day.toString()] ?: emptyDay(day),o) { edit(day) }
    }
}
