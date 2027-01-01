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
import android.app.KeyguardManager
import android.app.NotificationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import android.os.Build
import android.Manifest
import android.widget.Toast

@Composable
fun Toggle(label: String, checked: Boolean, change: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label,Modifier.weight(1f))
        Switch(checked,change)
    }
}

@Composable
fun SettingsScreen(vm: SettingsViewModel, editor: SadhanaViewModel, o: Options) {
    val ctx = LocalContext.current
    val goalSaveFailed by editor.goalSaveFailed.collectAsStateWithLifecycle()
    val failed by vm.failed.collectAsStateWithLifecycle()
    var permissionFor by rememberSaveable { mutableStateOf("") }
    var eventDate by rememberSaveable { mutableStateOf(false) }
    var event by rememberSaveable { mutableStateOf("") }
    var goal by rememberSaveable(o.goal) { mutableStateOf(o.goal.toString()) }
    fun apply(options: Options) = vm.change(options)
    fun enable(key: String) {
        when (key) {
            "am" -> apply(o.copy(reminders = true))
            "pm" -> apply(o.copy(eveningEnabled = true))
            else -> eventDate = true
        }
    }
    val request = rememberLauncherForActivityResult(RequestPermission()) {
        if (it) enable(permissionFor) else Toast.makeText(ctx,R.string.blocked,Toast.LENGTH_LONG).show()
    }
    fun ask(key: String) {
        val manager = ctx.getSystemService(NotificationManager::class.java)
        if (manager.areNotificationsEnabled()) enable(key)
        else if (Build.VERSION.SDK_INT >= 33) {
            permissionFor = key
            request.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else Toast.makeText(ctx,R.string.blocked,Toast.LENGTH_LONG).show()
    }
    fun format(value: Int) = LocalTime.of(value/60,value%60).display()
    Page(t(R.string.more)) {
        if (goalSaveFailed) Button({ editor.applyGoal(o.goal) }) { Text(t(R.string.retry)) }
        if (failed) Button({ apply(o) }) { Text(t(R.string.retry)) }
        Panel {
            Field(t(R.string.name),o.name) { vm.change(o.copy(name = it),true) }
            Field(t(R.string.goal),goal,true) { goal = it }
            Text(t(R.string.goal_hint), style = MaterialTheme.typography.bodySmall)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(16, 25, 32, 64).forEach { n ->
                    FilterChip(selected = goal.toIntOrNull() == n, onClick = { goal = n.toString() },
                        label = { Text(n.toString()) })
                }
            }
            if (goal != o.goal.toString()) Button({
                val n = goal.toInt()
                apply(o.copy(goal = n))
                editor.applyGoal(n)
            },enabled = goal.toIntOrNull() in 1..1440) { Text(t(R.string.apply_goal)) }
            TimeButton(t(R.string.cutoff),format(o.cutoff)) { apply(o.copy(cutoff = minutes(it)!!)) }
            Text(t(R.string.theme))
            Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("SYSTEM" to t(R.string.system),"LIGHT" to t(R.string.light),"DARK" to t(R.string.dark)).forEach { (key,label) ->
                    FilterChip(o.theme == key,{ apply(o.copy(theme = key)) },{ Text(label) })
                }
            }
            Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("" to t(R.string.system),"en" to "English","hi" to "हिन्दी","mr" to "मराठी").forEach { (key,label) ->
                    FilterChip(o.language == key,{ apply(o.copy(language = key)) },{ Text(label) })
                }
            }
            Toggle(t(R.string.lock),o.locked) {
                if (!it || ctx.getSystemService(KeyguardManager::class.java).isDeviceSecure)
                    apply(o.copy(locked = it))
                else Toast.makeText(ctx,R.string.need_pin,Toast.LENGTH_LONG).show()
            }
        }
        Panel {
            Text(t(R.string.reminders),style = MaterialTheme.typography.titleLarge)
            Toggle(t(R.string.morning),o.reminders) { if (it) ask("am") else apply(o.copy(reminders = false)) }
            if (o.reminders) TimeButton(t(R.string.time),format(o.morning)) { apply(o.copy(morning = minutes(it)!!)) }
            Toggle(t(R.string.evening),o.eveningEnabled) { if (it) ask("pm") else apply(o.copy(eveningEnabled = false)) }
            if (o.eveningEnabled) TimeButton(t(R.string.time),format(o.evening)) { apply(o.copy(evening = minutes(it)!!)) }
            Field(t(R.string.festival),event) { event = it.replace("\n"," ") }
            TextButton({ ask("event") },enabled = event.isNotBlank()) { Text(t(R.string.add_date)) }
            val entries = o.events.lines().filter { it.isNotBlank() }
            entries.forEach { line ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(line, Modifier.weight(1f))
                    IconButton({ apply(o.copy(events = (entries-line).joinToString("\n"))) }) {
                        Icon(Icons.Default.Delete,t(R.string.delete))
                    }
                }
            }
            if (eventDate) PickDate(LocalDate.now(),{ eventDate = false }) {
                apply(o.copy(events = (entries + "$it $event").distinct().sorted().joinToString("\n")))
                event = ""
            }
        }
        Panel {
            Text(t(R.string.share),style = MaterialTheme.typography.titleLarge)
            Field(t(R.string.header),o.header) { vm.change(o.copy(header = it),true) }
            Field(t(R.string.footer),o.footer) { vm.change(o.copy(footer = it),true) }
            Toggle(t(R.string.times),o.times) { apply(o.copy(times = it)) }
            Toggle(t(R.string.learning),o.learning) { apply(o.copy(learning = it)) }
            Toggle(t(R.string.service),o.service) { apply(o.copy(service = it)) }
            Toggle(t(R.string.notes),o.notes) { apply(o.copy(notes = it)) }
        }
        Backups(editor,o,::apply)
        var privacyOpen by rememberSaveable { mutableStateOf(false) }
        TextButton(onClick = { privacyOpen = true }) { Text(t(R.string.policy_title)) }
        if (privacyOpen) {
            val resources = LocalContext.current.resources
            val policy = remember(resources) {
                resources.openRawResource(R.raw.privacy_policy).bufferedReader().use { it.readText() }
            }
            AlertDialog(
                onDismissRequest = { privacyOpen = false },
                title = { Text(t(R.string.policy_title)) },
                text = { Text(policy, Modifier.verticalScroll(rememberScrollState())) },
                confirmButton = {
                    TextButton(onClick = { privacyOpen = false }) { Text(t(R.string.ok)) }
                }
            )
        }
    }
}
