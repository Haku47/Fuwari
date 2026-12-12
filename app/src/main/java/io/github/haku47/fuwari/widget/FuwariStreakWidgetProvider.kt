package io.github.haku47.fuwari.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import io.github.haku47.fuwari.MainActivity
import io.github.haku47.fuwari.R
import io.github.haku47.fuwari.data.local.FuwariDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * Sumi-Indigo Home Screen Widget displaying daily streak, total XP, and SRS due cards.
 */
class FuwariStreakWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val db = FuwariDatabase.getInstance(context)
                val progress = db.progressDao().getUserProgress()
                val dueCount = db.progressDao()
                    .observeDueCards(LocalDate.now().toEpochDay())
                    .first()
                    .size

                val streak = progress?.streakDays ?: 0
                val xp = progress?.totalXp ?: 0
                val jlpt = progress?.currentJlpt ?: "N5"
                val trackBadge = when (jlpt) {
                    "EN_A1" -> "EN A1"
                    "EN_A2" -> "EN A2"
                    "EN_B1" -> "EN B1"
                    "JV_NGOKO" -> "JV Ngoko"
                    "JV_KRAMA" -> "JV Krama"
                    "JV_AKSARA" -> "JV Aksara"
                    else -> "JLPT $jlpt"
                }

                val openIntent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
                val pendingIntent = PendingIntent.getActivity(
                    context,
                    0,
                    openIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                for (widgetId in appWidgetIds) {
                    val views = RemoteViews(context.packageName, R.layout.widget_fuwari_streak).apply {
                        setTextViewText(R.id.widget_jlpt_badge, trackBadge)
                        setTextViewText(R.id.widget_streak_value, "${streak}d")
                        setTextViewText(R.id.widget_xp_value, "$xp XP")
                        setTextViewText(R.id.widget_due_value, "$dueCount due")
                        setOnClickPendingIntent(R.id.widget_root, pendingIntent)
                    }
                    appWidgetManager.updateAppWidget(widgetId, views)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        fun requestUpdate(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, FuwariStreakWidgetProvider::class.java)
            )
            if (ids.isNotEmpty()) {
                val intent = Intent(context, FuwariStreakWidgetProvider::class.java).apply {
                    action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                }
                context.sendBroadcast(intent)
            }
        }
    }
}
