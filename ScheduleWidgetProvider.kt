package com.example.classschedule

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.LinearGradient
import android.widget.RemoteViews
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

abstract class BaseScheduleWidgetProvider : AppWidgetProvider() {
    protected abstract val expanded: Boolean

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { id -> ScheduleWidgetRenderer.update(context, manager, id, expanded) }
    }
}

class ScheduleCompactWidgetProvider : BaseScheduleWidgetProvider() {
    override val expanded: Boolean = false
}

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

private data class WidgetPalette(
    val backgroundStart: Int,
    val backgroundEnd: Int,
    val accent: Int,
    val text: Int,
    val secondary: Int,
    val border: Int
)

private object ScheduleWidgetRenderer {
    fun update(context: Context, manager: AppWidgetManager, appWidgetId: Int, expanded: Boolean) {
        val prefs = context.getSharedPreferences("schedule_preferences", Context.MODE_PRIVATE)
        val isDark = prefs.getBoolean("dark_theme", true)
        val selectedWidgetTheme = prefs.getString(
            if (expanded) "widget_expanded_theme" else "widget_compact_theme", "app"
        ) ?: "app"
        val palette = widgetPalette(prefs, selectedWidgetTheme, isDark)
        val layoutId = if (expanded) R.layout.widget_schedule_expanded else R.layout.widget_schedule_compact
        val views = RemoteViews(context.packageName, layoutId)
        views.setImageViewBitmap(R.id.widget_background, createBackground(context, palette, expanded))

        val date = LocalDate.now()
        val dayIndex = ScheduleData.weekdayIndex(date)
        val dateText = date.format(DateTimeFormatter.ofPattern("d MMMM", Locale.forLanguageTag("ru-RU")))
        val subtitle: String
        val content: String
        if (dayIndex == null) {
            subtitle = "ВЫХОДНОЙ · $dateText"
            content = if (expanded) "Сегодня занятий нет.\n\nСледующий учебный день — понедельник." else "Сегодня можно отдохнуть.\nВ понедельник снова уроки."
        } else {
            val day = ScheduleData.schoolDays[dayIndex]
            val lessons = ScheduleData.lessonsForDay(dayIndex)
            val now = LocalTime.now()
            val current = lessons.firstOrNull { now >= LocalTime.parse(it.start) && now < LocalTime.parse(it.end) }
            subtitle = "${day.fullName.uppercase(Locale.forLanguageTag("ru-RU"))} · $dateText"
            content = if (expanded) {
                lessons.joinToString("\n") { lesson ->
                    val marker = if (current?.number == lesson.number) "●" else "○"
                    val suffix = if (current?.number == lesson.number) "  СЕЙЧАС" else ""
                    "$marker ${lesson.number}. ${lesson.start}–${lesson.end}  ${lesson.subject}$suffix"
                }
            } else {
                val startIndex = if (current != null) lessons.indexOf(current) else lessons.indexOfFirst { now < LocalTime.parse(it.start) }
                if (startIndex < 0) "Уроки на сегодня закончились.\nХорошего дня!"
                else lessons.drop(startIndex).take(3).joinToString("\n") { lesson ->
                    val marker = if (current?.number == lesson.number) "●" else "·"
                    "$marker ${lesson.start}  ${lesson.subject}"
                }
            }
        }

        views.setTextViewText(R.id.widget_title, "РАСПИСАНИЕ 9А")
        views.setTextViewText(R.id.widget_subtitle, subtitle)
        views.setTextViewText(R.id.widget_content, content)
        views.setTextViewText(R.id.widget_footer, if (expanded) "Нажми, чтобы открыть приложение" else "РАСПИСАНИЕ 9А · открыть")
        views.setTextColor(R.id.widget_title, palette.accent)
        views.setTextColor(R.id.widget_subtitle, palette.secondary)
        views.setTextColor(R.id.widget_content, palette.text)
        views.setTextColor(R.id.widget_footer, palette.secondary)

        val intent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context,
            if (expanded) appWidgetId + 100_000 else appWidgetId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)
        manager.updateAppWidget(appWidgetId, views)
    }

    private fun widgetPalette(
        prefs: android.content.SharedPreferences,
        selected: String,
        appDark: Boolean
    ): WidgetPalette {
        val id = if (selected == "app") prefs.getString("palette_id", "midnight") ?: "midnight" else selected
        val startHex: String
        val endHex: String
        val accentHex: String
        val textHex: String
        val secondaryHex: String
        val borderHex = "#66FFFFFF"
        when (id) {
            "ocean" -> {
                startHex = if (appDark) "#0C3145" else "#DDF4FA"
                endHex = if (appDark) "#102032" else "#F4FBFD"
                accentHex = if (appDark) "#63C8E8" else "#167C9D"
                textHex = if (appDark) "#F3FBFF" else "#17313C"
                secondaryHex = if (appDark) "#B5D9E7" else "#587485"
            }
            "purple" -> {
                startHex = if (appDark) "#34234F" else "#EAE4FB"
                endHex = if (appDark) "#1B142C" else "#F8F5FF"
                accentHex = if (appDark) "#B7A9FF" else "#6554C0"
                textHex = if (appDark) "#FBF8FF" else "#28213F"
                secondaryHex = if (appDark) "#C9C0E8" else "#6E668A"
            }
            "sunset" -> {
                startHex = if (appDark) "#4A2930" else "#FFE0D0"
                endHex = if (appDark) "#25171E" else "#FFF5EF"
                accentHex = if (appDark) "#FF9B75" else "#B64E31"
                textHex = if (appDark) "#FFF7F2" else "#3C2420"
                secondaryHex = if (appDark) "#E6C7BD" else "#85685F"
            }
            "custom" -> {
                startHex = prefs.getString(if (appDark) "custom_dark_surface" else "custom_light_surface", if (appDark) "#202C42" else "#FFFFFF") ?: "#202C42"
                endHex = prefs.getString(if (appDark) "custom_dark_background" else "custom_light_background", if (appDark) "#111827" else "#EEF2FA") ?: "#111827"
                accentHex = prefs.getString("custom_accent", "#83B8FF") ?: "#83B8FF"
                textHex = prefs.getString(if (appDark) "custom_dark_text" else "custom_light_text", if (appDark) "#F4F3FC" else "#191B27") ?: "#F4F3FC"
                secondaryHex = prefs.getString(if (appDark) "custom_dark_secondary" else "custom_light_secondary", if (appDark) "#B9C1D5" else "#606A80") ?: "#B9C1D5"
            }
            else -> {
                startHex = if (appDark) "#263B61" else "#DEE8FF"
                endHex = if (appDark) "#10192D" else "#F5F7FF"
                accentHex = if (appDark) "#8DA6FF" else "#445DAA"
                textHex = if (appDark) "#F4F3FC" else "#191B27"
                secondaryHex = if (appDark) "#B9C1D5" else "#606A80"
            }
        }
        return WidgetPalette(
            backgroundStart = parseColor(startHex, Color.DKGRAY),
            backgroundEnd = parseColor(endHex, Color.BLACK),
            accent = parseColor(accentHex, Color.CYAN),
            text = parseColor(textHex, Color.WHITE),
            secondary = parseColor(secondaryHex, Color.LTGRAY),
            border = parseColor(borderHex, Color.WHITE)
        )
    }

    private fun parseColor(raw: String, fallback: Int): Int = runCatching { Color.parseColor(raw) }.getOrDefault(fallback)

    private fun createBackground(context: Context, palette: WidgetPalette, expanded: Boolean): Bitmap {
        // Bitmap is deliberately kept compact to stay below Binder transaction limits.
        val width = 480
        val height = if (expanded) 360 else 240
        val density = context.resources.displayMetrics.density
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val rect = RectF(2f, 2f, width - 2f, height - 2f)
        val radius = 30f * density
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, width.toFloat(), height.toFloat(), palette.backgroundStart, palette.backgroundEnd, Shader.TileMode.CLAMP)
        }
        canvas.drawRoundRect(rect, radius, radius, fill)
        val shine = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            alpha = 22
            style = Paint.Style.STROKE
            strokeWidth = 2f * density
        }
        canvas.drawRoundRect(RectF(3f, 3f, width - 3f, height - 3f), radius, radius, shine)
        val topLine = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, width.toFloat(), 0f, intArrayOf(Color.TRANSPARENT, palette.border, Color.TRANSPARENT), null, Shader.TileMode.CLAMP)
            strokeWidth = 2f * density
        }
        canvas.drawLine(40f * density, 3f, width - 40f * density, 3f, topLine)
        return bitmap
    }
}
