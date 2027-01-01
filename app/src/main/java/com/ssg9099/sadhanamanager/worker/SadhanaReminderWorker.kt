package com.ssg9099.sadhanamanager.worker

import android.Manifest
import android.app.*
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.*
import com.ssg9099.sadhanamanager.MainActivity
import com.ssg9099.sadhanamanager.R
import com.ssg9099.sadhanamanager.data.*
import com.ssg9099.sadhanamanager.repository.SadhanaRepository
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import java.time.*
import java.util.concurrent.TimeUnit

fun schedule(context: Context, options: Options) {
    val wm = WorkManager.getInstance(context)
    wm.cancelUniqueWork("sadhana_daily_reminder")
    fun daily(key: String, at: Int, enabled: Boolean) {
        val tag = "daily-$key"
        if (!enabled) { wm.cancelUniqueWork(tag); return }
        val now = ZonedDateTime.now()
        var next = now.withHour(at/60).withMinute(at%60).withSecond(0).withNano(0)
        if (!next.isAfter(now)) next = next.plusDays(1)
        val prefs = context.getSharedPreferences("alarms",Context.MODE_PRIVATE)
        val policy = if (prefs.getInt(key,-1) == at) ExistingPeriodicWorkPolicy.KEEP
            else ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE
        val job = PeriodicWorkRequestBuilder<SadhanaReminderWorker>(24,TimeUnit.HOURS)
            .setInitialDelay(Duration.between(now,next).toMillis(),TimeUnit.MILLISECONDS)
            .setInputData(workDataOf("kind" to key)).build()
        wm.enqueueUniquePeriodicWork(tag,policy,job)
        prefs.edit().putInt(key,at).apply()
    }
    daily("am",options.morning,options.reminders || options.events.isNotBlank())
    daily("pm",options.evening,options.eveningEnabled)
    daily("backup",130,options.backup || options.syncUri.isNotEmpty())
}

class SadhanaReminderWorker(private val ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx,params) {
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val o = SettingsDataStore(ctx).options.first()
            val repo = SadhanaRepository(ctx)
            val kind = inputData.getString("kind")
            if (kind == "backup") {
                if (o.backup) writeLocal(ctx,com.ssg9099.sadhanamanager.utils.ExportImportUtils.exportToJson(repo.all()))
                if (o.syncUri.isNotEmpty()) syncFolder(ctx,o)
                refreshWidget(ctx)
            } else {
                val day = LocalDate.now()
                val card = repo.day(day)
                val r = card.record
                val met = card.rounds >= card.target(o.goal)
                val event = o.events.lines().filter { it.startsWith("$day ") }.joinToString(", ") { it.drop(11) }
                if (kind == "am" && event.isNotEmpty()) notify(3,if (o.locked) ctx.getString(R.string.festival) else event)
                if (kind == "am" && o.reminders && !met) notify(1,ctx.getString(R.string.morning))
                if (kind == "pm" && o.eveningEnabled && (!met || r.wakeUpTime.isBlank() || r.sleepTime.isBlank()))
                    notify(2,ctx.getString(R.string.evening))
            }
            Result.success()
        } catch (e: CancellationException) { throw e }
        catch (e: Exception) { if (runAttemptCount < 3) Result.retry() else Result.failure() }
    }

    private fun notify(id: Int, message: String) {
        if (Build.VERSION.SDK_INT >= 33 && ctx.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED) return
        val nm = ctx.getSystemService(NotificationManager::class.java)
        val channel = "sadhana_reminder_channel"
        nm.createNotificationChannel(NotificationChannel(channel,ctx.getString(R.string.reminders),NotificationManager.IMPORTANCE_DEFAULT))
        nm.notify(id,NotificationCompat.Builder(ctx,channel).setSmallIcon(android.R.drawable.ic_menu_agenda)
            .setContentTitle(ctx.getString(R.string.app_name)).setContentText(message)
            .setContentIntent(openToday(ctx)).setAutoCancel(true).build())
    }
}

fun openToday(ctx: Context): PendingIntent = PendingIntent.getActivity(ctx,42,
    Intent(ctx,MainActivity::class.java).setAction("com.techhelpstudio.sadhanamanager.TODAY")
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP),
    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
