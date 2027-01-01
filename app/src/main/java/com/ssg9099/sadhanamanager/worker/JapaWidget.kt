package com.ssg9099.sadhanamanager.worker

import android.appwidget.*
import android.content.*
import android.widget.RemoteViews
import androidx.work.*
import com.ssg9099.sadhanamanager.R
import com.ssg9099.sadhanamanager.data.*
import com.ssg9099.sadhanamanager.repository.SadhanaRepository
import kotlinx.coroutines.flow.first
import java.time.LocalDate

class JapaWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) = refreshWidget(context)
}

fun refreshWidget(context: Context) {
    val manager = AppWidgetManager.getInstance(context)
    if (manager.getAppWidgetIds(ComponentName(context,JapaWidget::class.java)).isEmpty()) return
    WorkManager.getInstance(context).enqueueUniqueWork("refresh-japa",ExistingWorkPolicy.REPLACE,
        OneTimeWorkRequestBuilder<WidgetWorker>().build())
}

class WidgetWorker(private val ctx: Context,params: WorkerParameters) : CoroutineWorker(ctx,params) {
    override suspend fun doWork(): Result {
        val options = SettingsDataStore(ctx).options.first()
        val card = SadhanaRepository(ctx).day(LocalDate.now())
        val goal = card.target(options.goal)
        val views = RemoteViews(ctx.packageName,R.layout.japa_widget)
        views.setTextViewText(R.id.count,if (options.locked) ctx.getString(R.string.unlock)
            else ctx.getString(R.string.japa) + "   ${card.rounds} / $goal")
        val status = if (options.locked) JapaStatus.EMPTY else card.japaStatus(options.goal)
        val background = when (status) {
            JapaStatus.COMPLETE -> 0xFF115B36
            JapaStatus.PARTIAL -> 0xFF704800
            JapaStatus.EMPTY -> 0xFF343834
        }
        views.setInt(R.id.widget, "setBackgroundColor", background.toInt())
        views.setProgressBar(R.id.progress,goal,if (options.locked) 0 else card.rounds,false)
        views.setOnClickPendingIntent(R.id.widget,openToday(ctx))
        AppWidgetManager.getInstance(ctx).updateAppWidget(ComponentName(ctx,JapaWidget::class.java),views)
        return Result.success()
    }
}
