package com.example.classschedule

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.widget.RemoteViews
import android.util.TypedValue
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

abstract class BaseScheduleWidgetProvider : AppWidgetProvider() {
    protected abstract val expanded: Boolean

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        appWidgetIds.forEach { appWidgetId ->
            ScheduleWidgetRenderer.update(context, appWidgetManager, appWidgetId, expanded)
        }
    }
}

/** Компактный виджет: ближайшие уроки на сегодня. */
class ScheduleCompactWidgetProvider : BaseScheduleWidgetProvider() {
    override val expanded: Boolean = false
}

/** Большой виджет: полное расписание текущего учебного дня. */
class ScheduleExpandedWidgetProvider : BaseScheduleWidgetProvider() {
    override val expanded: Boolean = true
}

object ScheduleWidgetUpdater {
    fun updateAll(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        val providers = listOf(
            ComponentName(context, ScheduleCompactWidgetProvider::class.java) to false,
            ComponentName(context, ScheduleExpandedWidgetProvider::class.java) to true
        )
        providers.forEach { (component, expanded) ->
            manager.getAppWidgetIds(component).forEach { appWidgetId ->
                ScheduleWidgetRenderer.update(context, manager, appWidgetId, expanded)
            }
        }
    }
}

private object ScheduleWidgetRenderer {
    fun update(
        context: Context,
        manager: AppWidgetManager,
        appWidgetId: Int,
        expanded: Boolean
    ) {
        val preferences = context.getSharedPreferences("schedule_preferences", Context.MODE_PRIVATE)
        val isDark = preferences.getBoolean("dark_theme", true)
        val layoutId = if (expanded) R.layout.widget_schedule_expanded else R.layout.widget_schedule_compact
        val views = RemoteViews(context.packageName, layoutId)
        val date = LocalDate.now()
        val weekdayIndex = ScheduleData.weekdayIndex(date)
        val dateText = date.format(DateTimeFormatter.ofPattern("d MMMM", Locale.forLanguageTag("ru-RU")))

        val subtitle: String
        val content: String
        if (weekdayIndex == null) {
            subtitle = "ВЫХОДНОЙ · $dateText"
            content = if (expanded) {
                "Сегодня занятий нет.\n\nСледующий учебный день — понедельник."
            } else {
                "Сегодня можно отдохнуть.\nВ понедельник снова уроки."
            }
        } else {
            val day = ScheduleData.schoolDays[weekdayIndex]
            val lessons = ScheduleData.lessonsForDay(weekdayIndex)
            val now = LocalTime.now()
            val currentLesson = lessons.firstOrNull { lesson ->
                now >= LocalTime.parse(lesson.start) && now < LocalTime.parse(lesson.end)
            }
            subtitle = "${day.fullName.uppercase(Locale.forLanguageTag("ru-RU"))} · $dateText"
            content = if (expanded) {
                lessons.joinToString("\n") { lesson ->
                    val marker = if (currentLesson?.number == lesson.number) "●" else "○"
                    val current = if (currentLesson?.number == lesson.number) "  СЕЙЧАС" else ""
                    "$marker ${lesson.number}. ${lesson.start}–${lesson.end}  ${lesson.subject}$current"
                }
            } else {
                val startIndex = when {
                    currentLesson != null -> lessons.indexOf(currentLesson)
                    else -> lessons.indexOfFirst { now < LocalTime.parse(it.start) }
                }
                if (startIndex < 0) {
                    "Уроки на сегодня закончились.\nХорошего дня!"
                } else {
                    lessons.drop(startIndex).take(3).joinToString("\n") { lesson ->
                        val marker = if (currentLesson?.number == lesson.number) "●" else "·"
                        "$marker ${lesson.start}  ${lesson.subject}"
                    }
                }
            }
        }

        views.setTextViewText(R.id.widget_subtitle, subtitle)
        views.setTextViewText(R.id.widget_content, content)
        views.setTextViewText(
            R.id.widget_footer,
            if (expanded) "Нажми, чтобы открыть приложение" else "РАСПИСАНИЕ 9А · открыть"
        )
        views.setInt(
            R.id.widget_root,
            "setBackgroundResource",
            if (isDark) R.drawable.widget_glass_dark else R.drawable.widget_glass_light
        )
        val titleColor = Color.parseColor(if (isDark) "#F4F3FC" else "#20243A")
        val secondaryColor = Color.parseColor(if (isDark) "#B9C1D5" else "#657089")
        val contentColor = Color.parseColor(if (isDark) "#F4F3FC" else "#252A3D")
        views.setTextColor(R.id.widget_title, titleColor)
        views.setTextColor(R.id.widget_subtitle, secondaryColor)
        views.setTextColor(R.id.widget_content, contentColor)
        views.setTextColor(R.id.widget_footer, secondaryColor)

        val openAppIntent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context,
            appWidgetId,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)
        manager.updateAppWidget(appWidgetId, views)
    }
}
