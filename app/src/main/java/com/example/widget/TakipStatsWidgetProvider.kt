package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R

/**
 * Zero-dependency Home Screen widget displaying live daily likes, follows,
 * safety score, and latest unfollowers count persisted locally by TakipAnaliz.
 */
class TakipStatsWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        appWidgetIds.forEach { appWidgetId ->
            updateSingleWidget(context, appWidgetManager, appWidgetId)
        }
    }

    companion object {
        private const val WIDGET_PREFS = "takip_analiz_widget"

        fun saveAndRefresh(
            context: Context,
            unfollowersCount: Int,
            dailyLikes: Int,
            dailyFollows: Int,
            safetyScore: Int,
            profileName: String
        ) {
            val prefs = context.getSharedPreferences(WIDGET_PREFS, Context.MODE_PRIVATE)
            prefs.edit()
                .putInt("unfollowers", unfollowersCount)
                .putInt("daily_likes", dailyLikes)
                .putInt("daily_follows", dailyFollows)
                .putInt("safety_score", safetyScore)
                .putString("profile_name", profileName)
                .apply()
            refreshAll(context)
        }

        fun refreshAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, TakipStatsWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)
            ids.forEach { id -> updateSingleWidget(context, manager, id) }
        }

        private fun updateSingleWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val prefs = context.getSharedPreferences(WIDGET_PREFS, Context.MODE_PRIVATE)
            val unfollowers = prefs.getInt("unfollowers", 0)
            val dailyLikes = prefs.getInt("daily_likes", 0)
            val dailyFollows = prefs.getInt("daily_follows", 0)
            val safetyScore = prefs.getInt("safety_score", 92)
            val profile = prefs.getString("profile_name", "Ana Hesap").orEmpty()

            val views = RemoteViews(context.packageName, R.layout.takip_widget_layout)
            views.setTextViewText(R.id.widget_title, "TakipAnaliz · $profile")
            views.setTextViewText(R.id.widget_safety_badge, "Skor $safetyScore")
            views.setTextViewText(R.id.widget_unfollowers_value, unfollowers.toString())
            views.setTextViewText(R.id.widget_likes_value, dailyLikes.toString())
            views.setTextViewText(R.id.widget_follows_value, dailyFollows.toString())

            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pending = PendingIntent.getActivity(
                context,
                appWidgetId,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pending)
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
