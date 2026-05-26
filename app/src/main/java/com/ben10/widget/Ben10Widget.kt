package com.ben10.widget

import android.app.PendingIntent
import android.view.View
import java.util.Calendar
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

private const val ACTION_TOGGLE = "com.ben10.widget.ACTION_TOGGLE"
private const val PREFS_NAME    = "Ben10WidgetPrefs"
private const val KEY_ACTIVE    = "active_"

class Ben10Widget : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (id in appWidgetIds) {
            updateWidget(context, appWidgetManager, id)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_TOGGLE) {
            val id = intent.getIntExtra(
                AppWidgetManager.EXTRA_APPWIDGET_ID,
                AppWidgetManager.INVALID_APPWIDGET_ID
            )
            if (id == AppWidgetManager.INVALID_APPWIDGET_ID) return

            // Toggle the stored state
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val isActive = prefs.getBoolean(KEY_ACTIVE + id, false)
            prefs.edit().putBoolean(KEY_ACTIVE + id, !isActive).apply()

            updateWidget(context, AppWidgetManager.getInstance(context), id)
        }
    }

    companion object {
        fun updateWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val isActive = prefs.getBoolean(KEY_ACTIVE + appWidgetId, false)

            val views = RemoteViews(context.packageName, R.layout.widget_ben10)

            // Swap image based on state
            views.setImageViewResource(
                R.id.widget_image,
                if (isActive) R.drawable.omnitrix_bg else R.drawable.omnitrix_aod
            )

            // Show time only in active mode
            if (isActive) {
                val cal = Calendar.getInstance()
                val hour = cal.get(Calendar.HOUR).let { if (it == 0) 12 else it }
                val min  = cal.get(Calendar.MINUTE)
                views.setTextViewText(R.id.widget_time, "%02d:%02d".format(hour, min))
                views.setViewVisibility(R.id.widget_time, View.VISIBLE)
            } else {
                views.setViewVisibility(R.id.widget_time, View.GONE)
            }

            // Set up tap to toggle
            val toggleIntent = Intent(context, Ben10Widget::class.java).apply {
                action = ACTION_TOGGLE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                appWidgetId,
                toggleIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_image, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
