package com.ssg9099.sadhanamanager.ui.screens

import androidx.compose.foundation.*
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
fun Panel(
    background: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.surface,
    content: @Composable ColumnScope.() -> Unit) {
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp),
        color = background) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp), content = content)
    }
}

@Composable
fun Page(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.widthIn(max = 760.dp).fillMaxSize().verticalScroll(rememberScrollState())
        .padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(title, style = MaterialTheme.typography.headlineSmall)
        content()
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun Field(label: String, value: String, numeric: Boolean = false, change: (String) -> Unit) {
    OutlinedTextField(value, {
        if (!numeric || it.isEmpty() || it.toIntOrNull() in 0..1440) change(it)
    }, Modifier.fillMaxWidth(), label = { Text(label) }, singleLine = numeric,
        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
            keyboardType = if (numeric) androidx.compose.ui.text.input.KeyboardType.Number
                else androidx.compose.ui.text.input.KeyboardType.Text))
}

@Composable
fun TimeButton(label: String, value: String, modifier: Modifier = Modifier, change: (String) -> Unit) {
    var picking by rememberSaveable { mutableStateOf(false) }
    OutlinedButton({ picking = true }, modifier, shape = RoundedCornerShape(16.dp)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, style = MaterialTheme.typography.labelMedium)
            Text(value.ifBlank { "—" }, style = MaterialTheme.typography.titleMedium)
        }
    }
    if (picking) TimePickerDialog({ picking = false }, { h,m -> change(LocalTime.of(h,m).display()) }, minutes(value))
}

@Composable
fun Period(label: String, shift: (Long) -> Unit, reset: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconButton({ shift(-1) }) { Icon(Icons.Default.ChevronLeft, t(R.string.previous)) }
        TextButton(reset, Modifier.weight(1f)) { Text(label, style = MaterialTheme.typography.titleMedium) }
        IconButton({ shift(1) }) { Icon(Icons.Default.ChevronRight, t(R.string.next)) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PickDate(day: LocalDate, close: () -> Unit, pick: (LocalDate) -> Unit) {
    val state = rememberDatePickerState(day.toEpochDay() * 86400000)
    DatePickerDialog(onDismissRequest = close, confirmButton = {
        TextButton({
            state.selectedDateMillis?.let { pick(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()) }
            close()
        }) { Text(t(R.string.ok)) }
    }, dismissButton = { TextButton(close) { Text(t(R.string.cancel)) } }) { DatePicker(state) }
}
