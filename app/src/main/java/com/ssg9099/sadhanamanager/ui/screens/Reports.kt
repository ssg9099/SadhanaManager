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
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.*
import com.ssg9099.sadhanamanager.utils.*
import com.ssg9099.sadhanamanager.repository.SadhanaRepository
import com.ssg9099.sadhanamanager.worker.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import android.net.Uri
import android.widget.Toast
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle

@Composable
fun ReportPreview(cards: List<SadhanaWithSessions>, o: Options, dismiss: () -> Unit) {
    val context = LocalContext.current
    val preview = remember(cards, o) {
        buildAnnotatedString {
            ShareUtils.lines(cards, o).forEachIndexed { index, line ->
                if (index > 0) append("\n")
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(line.label) }
                if (line.label.isNotEmpty() && line.text.isNotEmpty()) append(" ")
                append(line.text)
            }
        }
    }
    fun send(whatsapp: Boolean) {
        ShareUtils.send(context, ShareUtils.report(cards, o, whatsapp), whatsapp)
    }
    AlertDialog(onDismissRequest = dismiss,title = { Text(t(R.string.preview)) },
        text = { Text(preview,Modifier.verticalScroll(rememberScrollState())) },
        confirmButton = { TextButton({ send(true) }) { Text("WhatsApp") } },
        dismissButton = { TextButton({ send(false) }) { Text(t(R.string.share)) } })
}

@Composable
fun ExportPanel(first: LocalDate, last: LocalDate, o: Options) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var start by rememberSaveable(first) { mutableLongStateOf(first.toEpochDay()) }
    var end by rememberSaveable(last) { mutableLongStateOf(last.toEpochDay()) }
    var picking by rememberSaveable { mutableIntStateOf(0) }
    val from = LocalDate.ofEpochDay(start)
    val to = LocalDate.ofEpochDay(end)
    val period = "$from - $to"
    fun export(uri: Uri?, pdf: Boolean) {
        if (uri == null) return
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val cards = SadhanaRepository(context).range(from,to).first()
                    requireNotNull(context.contentResolver.openOutputStream(uri,"wt")).use {
                        if (pdf) ExportImportUtils.pdf(cards,o.goal,period,it)
                        else it.write(ExportImportUtils.csv(cards,o.goal,period).toByteArray())
                    }
                }
            }
            Toast.makeText(context,if (result.isSuccess) R.string.done else R.string.error, Toast.LENGTH_LONG).show()
        }
    }
    val csv = rememberLauncherForActivityResult(CreateDocument("text/csv")) { export(it,false) }
    val pdf = rememberLauncherForActivityResult(CreateDocument("application/pdf")) { export(it,true) }
    Panel {
        Text(t(R.string.export),style = MaterialTheme.typography.titleMedium)
        Row {
            TextButton({ picking = 1 },Modifier.weight(1f)) { Text(from.toString()) }
            TextButton({ picking = 2 },Modifier.weight(1f)) { Text(to.toString()) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton({ csv.launch("Sadhana $period.csv") }, enabled = start <= end) { Text("CSV") }
            OutlinedButton({ pdf.launch("Sadhana $period.pdf") }, enabled = start <= end) { Text("PDF") }
        }
    }
    if (picking > 0) PickDate(if (picking == 1) from else to,{ picking = 0 }) {
        if (picking == 1) start = it.toEpochDay() else end = it.toEpochDay()
    }
}

@Composable
fun Backups(editor: SadhanaViewModel, o: Options, apply: (Options) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var message by rememberSaveable { mutableStateOf("") }
    fun run(action: suspend () -> String) {
        if (busy) return
        busy = true
        scope.launch {
            try {
                check(editor.persist())
                message = withContext(Dispatchers.IO) { action() }
                refreshWidget(context)
                editor.ui.value.card?.let { editor.open(LocalDate.parse(it.record.date)) }
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { message = context.getString(R.string.error) }
            finally { busy = false }
        }
    }
    val backup = rememberLauncherForActivityResult(CreateDocument("application/json")) { uri ->
        if (uri != null) run {
            val json = ExportImportUtils.exportToJson(editor.repo.all())
            requireNotNull(context.contentResolver.openOutputStream(uri,"wt")).use { it.write(json.toByteArray()) }
            context.getString(R.string.done)
        }
    }
    suspend fun restore(json: String): String {
        val cards = ExportImportUtils.parse(json)
        val count = editor.repo.dao.restoreMissing(cards)
        return context.getString(R.string.restored) + " $count / ${cards.size}"
    }
    val restoreFile = rememberLauncherForActivityResult(OpenDocument()) { uri ->
        if (uri != null) run { restore(readBackup(context,uri)) }
    }
    val folder = rememberLauncherForActivityResult(OpenDocumentTree()) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(uri,3)
                apply(o.copy(syncUri = uri.toString()))
            } catch (_: SecurityException) { message = context.getString(R.string.error) }
        }
    }
    Panel {
        Text(t(R.string.backup), style = MaterialTheme.typography.titleLarge)
        Text(t(R.string.privacy))
        Toggle(t(R.string.automatic),o.backup) { apply(o.copy(backup = it)) }
        OutlinedButton({ backup.launch("Sadhana-${LocalDate.now()}.json") },enabled = !busy) { Text(t(R.string.backup_file)) }
        Text(t(R.string.skip))
        TextButton({ restoreFile.launch(arrayOf("*/*")) },enabled = !busy) { Text(t(R.string.restore)) }
        TextButton({ run { restore(localBackup(context).openRead().bufferedReader().use { it.readText() }) } },
            enabled = !busy) { Text(t(R.string.local)) }
        Text(t(R.string.sync_info),style = MaterialTheme.typography.bodySmall)
        if (o.syncUri.isBlank()) OutlinedButton({ folder.launch(null) }) { Text(t(R.string.folder)) }
        else {
            Button({ run {
                val count = syncFolder(context,o)
                context.getString(R.string.restored) + " $count"
            } },enabled = !busy) { Text(t(R.string.sync)) }
            TextButton({ apply(o.copy(syncUri = "")) }) { Text(t(R.string.disconnect)) }
        }
        if (busy) LinearProgressIndicator()
        if (message.isNotBlank()) Text(message)
    }
}
