package com.flipclock.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.RemoteViews
import com.flipclock.app.MainActivity
import com.flipclock.app.R
import com.flipclock.app.model.SettingsRepository

class FlipClockWidgetProvider : AppWidgetProvider() {

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        updateAllWidgets(context)
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        updateWidget(context, appWidgetManager, appWidgetId)
    }

    companion object {
        fun updateAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, FlipClockWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)
            if (ids.isNotEmpty()) {
                for (id in ids) {
                    updateWidget(context, manager, id)
                }
            }
        }

        fun requestPinWidget(context: Context): Boolean {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
            val manager = context.getSystemService(AppWidgetManager::class.java) ?: return false
            if (!manager.isRequestPinAppWidgetSupported) return false
            val provider = ComponentName(context, FlipClockWidgetProvider::class.java)
            return manager.requestPinAppWidget(provider, null, null)
        }

        private fun updateWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val settings = SettingsRepository(context).load()
            val views = RemoteViews(context.packageName, R.layout.widget_flip_clock)

            val hourPattern = when {
                settings.is24Hour -> "HH"
                settings.leadingZeroHour -> "hh"
                else -> "h"
            }
            views.setCharSequence(R.id.widget_hour, "setFormat12Hour", hourPattern)
            views.setCharSequence(R.id.widget_hour, "setFormat24Hour", hourPattern)
            views.setCharSequence(R.id.widget_minute, "setFormat12Hour", "mm")
            views.setCharSequence(R.id.widget_minute, "setFormat24Hour", "mm")
            views.setCharSequence(R.id.widget_ampm, "setFormat12Hour", "a")
            views.setCharSequence(R.id.widget_ampm, "setFormat24Hour", "a")
            views.setCharSequence(R.id.widget_date, "setFormat12Hour", "EEE · MMM dd")
            views.setCharSequence(R.id.widget_date, "setFormat24Hour", "EEE · MMM dd")
            views.setViewVisibility(
                R.id.widget_ampm,
                if (settings.is24Hour) View.GONE else View.VISIBLE
            )

            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
