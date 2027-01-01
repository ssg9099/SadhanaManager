package com.ssg9099.sadhanamanager

import android.app.KeyguardManager
import android.hardware.biometrics.BiometricPrompt
import android.os.*
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.*
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.*
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ssg9099.sadhanamanager.data.Options
import com.ssg9099.sadhanamanager.ui.screens.*
import com.ssg9099.sadhanamanager.ui.theme.SadhanaManagerTheme
import com.ssg9099.sadhanamanager.viewmodel.*
import java.time.LocalDate
import java.util.Locale

class MainActivity : ComponentActivity() {
    private val settings by viewModels<SettingsViewModel>()
    private val editor by viewModels<SadhanaViewModel>()
    private var unlocked by mutableStateOf(false)
    private var today by mutableStateOf(LocalDate.now())
    private var prompt: CancellationSignal? = null
    private val credential = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        unlocked = it.resultCode == RESULT_OK
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settingsState by settings.options.collectAsStateWithLifecycle()
            val o = settingsState ?: return@setContent
            val config = LocalConfiguration.current
            val localized = remember(config,o.language) {
                android.content.res.Configuration(config).apply {
                    if (o.language.isNotBlank()) setLocale(Locale.forLanguageTag(o.language))
                }
            }
            val context = remember(localized) {
                android.view.ContextThemeWrapper(this@MainActivity, theme).apply {
                    applyOverrideConfiguration(localized)
                }
            }
            CompositionLocalProvider(LocalConfiguration provides localized, LocalContext provides context) {
                SadhanaManagerTheme(o.theme) {
                    LaunchedEffect(o.locked) {
                        if (o.locked) window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                        else {
                            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                            unlocked = false
                        }
                    }
                    if (o.locked && !unlocked) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Button({ authenticate() }) { Text(stringResource(R.string.unlock)) }
                        }
                    } else key(todayRequest) { Dashboard(editor,settings,o,today) }
                }
            }
        }
    }

    private var todayRequest by mutableIntStateOf(0)
    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        if (intent.action == "com.techhelpstudio.sadhanamanager.TODAY") {
            todayRequest++
            editor.open(LocalDate.now())
        }
    }

    override fun onResume() {
        super.onResume()
        val now = LocalDate.now()
        if (today != now && editor.ui.value.card?.record?.date == today.toString()) editor.open(now)
        today = now
    }

    override fun onStop() {
        editor.flush()
        settings.flush()
        unlocked = false
        prompt?.cancel()
        super.onStop()
    }

    @Suppress("DEPRECATION")
    private fun authenticate() {
        val manager = getSystemService(KeyguardManager::class.java)
        fun fallback() {
            manager.createConfirmDeviceCredentialIntent(getString(R.string.app_name),null)?.let { credential.launch(it) }
        }
        if (Build.VERSION.SDK_INT < 28) { fallback(); return }
        val signal = CancellationSignal()
        prompt = signal
        BiometricPrompt.Builder(this).setTitle(getString(R.string.unlock))
            .setNegativeButton(getString(R.string.pin),mainExecutor) { _,_ -> fallback() }
            .build().authenticate(signal, mainExecutor,object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    if (!signal.isCanceled) unlocked = true
                }
                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    if (!signal.isCanceled && errorCode !in listOf(5,10,13)) fallback()
                }
            })
    }
}

@Composable
private fun Dashboard(editor: SadhanaViewModel, settings: SettingsViewModel, o: Options, today: LocalDate) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val holder = rememberSaveableStateHolder()
    val labels = listOf(R.string.today,R.string.history,R.string.stats,R.string.more)
    val icons = listOf(Icons.Default.Home,Icons.Default.CalendarMonth,Icons.Default.BarChart,Icons.Default.Settings)
    val wide = LocalConfiguration.current.screenWidthDp >= 680
    fun select(index: Int) {
        editor.flush()
        settings.flush()
        if (index == 0 && tab == 0) editor.open(today)
        tab = index
    }
    BackHandler(tab != 0) { select(0) }
    Scaffold(modifier = Modifier.imePadding(), bottomBar = {
        if (!wide) NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
            labels.forEachIndexed { i,label ->
                NavigationBarItem(tab == i,{ select(i) },{ Icon(icons[i],null) },label = { Text(stringResource(label)) })
            }
        }
    }) { insets ->
        Row(Modifier.padding(insets).consumeWindowInsets(insets)) {
            if (wide) NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                labels.forEachIndexed { i,label ->
                    NavigationRailItem(tab == i,{ select(i) },{ Icon(icons[i],null) },label = { Text(stringResource(label)) })
                }
            }
            Box(Modifier.weight(1f).fillMaxHeight(),contentAlignment = Alignment.TopCenter) {
                holder.SaveableStateProvider(tab) {
                    when(tab) {
                        0 -> HomeScreen(editor,o,today)
                        1 -> HistoryScreen(o,today,{ editor.open(it); tab = 0 })
                        2 -> SummaryScreen(o,today)
                        else -> SettingsScreen(settings,editor,o)
                    }
                }
            }
        }
    }
}
