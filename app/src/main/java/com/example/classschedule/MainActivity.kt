package com.example.classschedule

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime
import java.time.Duration

private val LocalGlassStrength = compositionLocalOf { 2 }

private val DarkColors = darkColorScheme(
    primary = Color(0xFFB7A9FF),
    onPrimary = Color(0xFF211A40),
    background = Color(0xFF090D18),
    onBackground = Color(0xFFF4F3FC),
    surface = Color(0xFF172136),
    onSurface = Color(0xFFF4F3FC),
    surfaceVariant = Color(0xFF29344C),
    onSurfaceVariant = Color(0xFFB9C1D5)
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF6554C0),
    onPrimary = Color.White,
    background = Color(0xFFEEF2FA),
    onBackground = Color(0xFF191B27),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF191B27),
    surfaceVariant = Color(0xFFE2E8F5),
    onSurfaceVariant = Color(0xFF606A80)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ScheduleWidgetUpdater.updateAll(this)
        setContent { ScheduleApp() }
    }
}

@Composable
private fun ScheduleApp() {
    val context = LocalContext.current
    val preferences = remember {
        context.getSharedPreferences("schedule_preferences", Context.MODE_PRIVATE)
    }
    var themeMode by remember { mutableIntStateOf(preferences.getInt("theme_mode", if (preferences.getBoolean("dark_theme", true)) 2 else 1)) }
    var animationsEnabled by remember { mutableStateOf(preferences.getBoolean("animations_enabled", true)) }
    var glassStrength by remember { mutableIntStateOf(preferences.getInt("glass_strength", 2)) }
    val systemDark = isSystemInDarkTheme()
    val isDark = when (themeMode) { 1 -> false; 2 -> true; else -> systemDark }
    val todayIndex = LocalDate.now().dayOfWeek.value - 1
    var selectedDay by rememberSaveable {
        mutableIntStateOf(if (todayIndex in ScheduleData.schoolDays.indices) todayIndex else 0)
    }
    var currentTime by remember { mutableStateOf(LocalTime.now()) }

    LaunchedEffect(Unit) {
        while (true) {
            currentTime = LocalTime.now()
            delay(15_000)
        }
    }

    MaterialTheme(colorScheme = if (isDark) DarkColors else LightColors) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            CompositionLocalProvider(LocalGlassStrength provides glassStrength) {
                ScheduleScreen(
                    selectedDay = selectedDay,
                    onDaySelected = { selectedDay = it.coerceIn(ScheduleData.schoolDays.indices) },
                    isDark = isDark,
                    onThemeToggle = {
                        themeMode = if (isDark) 1 else 2
                        preferences.edit().putInt("theme_mode", themeMode).putBoolean("dark_theme", themeMode == 2).apply()
                        ScheduleWidgetUpdater.updateAll(context)
                    },
                    currentTime = currentTime,
                    themeMode = themeMode,
                    onThemeModeChange = { mode ->
                        themeMode = mode
                        val widgetDark = when (mode) { 1 -> false; 2 -> true; else -> systemDark }
                        preferences.edit().putInt("theme_mode", mode).putBoolean("dark_theme", widgetDark).apply()
                        ScheduleWidgetUpdater.updateAll(context)
                    },
                    animationsEnabled = animationsEnabled,
                    onAnimationsEnabledChange = {
                        animationsEnabled = it
                        preferences.edit().putBoolean("animations_enabled", it).apply()
                    },
                    glassStrength = glassStrength,
                    onGlassStrengthChange = {
                        glassStrength = it
                        preferences.edit().putInt("glass_strength", it).apply()
                    }
                )
            }
        }
    }
}

@Composable
private fun ScheduleScreen(
    selectedDay: Int,
    onDaySelected: (Int) -> Unit,
    isDark: Boolean,
    onThemeToggle: () -> Unit,
    currentTime: LocalTime,
    themeMode: Int,
    onThemeModeChange: (Int) -> Unit,
    animationsEnabled: Boolean,
    onAnimationsEnabledChange: (Boolean) -> Unit,
    glassStrength: Int,
    onGlassStrengthChange: (Int) -> Unit
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    Column(Modifier.fillMaxSize()) {
        Box(Modifier.weight(1f).fillMaxWidth()) {
            if (selectedTab == 0) {
                ScheduleHome(
                    selectedDay = selectedDay,
                    onDaySelected = onDaySelected,
                    isDark = isDark,
                    onThemeToggle = onThemeToggle,
                    currentTime = currentTime,
                    animationsEnabled = animationsEnabled
                )
            } else {
                SettingsScreen(
                    isDark = isDark,
                    themeMode = themeMode,
                    onThemeModeChange = onThemeModeChange,
                    animationsEnabled = animationsEnabled,
                    onAnimationsEnabledChange = onAnimationsEnabledChange,
                    glassStrength = glassStrength,
                    onGlassStrengthChange = onGlassStrengthChange
                )
            }
        }
        GlassPanel(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            isDark = isDark,
            shape = RoundedCornerShape(26.dp)
        ) {
            Row(Modifier.fillMaxWidth().padding(6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                BottomNavItem(
                    modifier = Modifier.weight(1f),
                    selected = selectedTab == 0,
                    icon = { Icon(Icons.Filled.CalendarMonth, contentDescription = null) },
                    label = "Расписание",
                    onClick = { selectedTab = 0 }
                )
                BottomNavItem(
                    modifier = Modifier.weight(1f),
                    selected = selectedTab == 1,
                    icon = { Icon(Icons.Filled.Settings, contentDescription = null) },
                    label = "Настройки",
                    onClick = { selectedTab = 1 }
                )
            }
        }
    }
}

@Composable
private fun BottomNavItem(
    modifier: Modifier = Modifier,
    selected: Boolean,
    icon: @Composable () -> Unit,
    label: String,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1f else 0.97f,
        animationSpec = spring(dampingRatio = 0.86f, stiffness = 520f),
        label = "bottom-nav-scale"
    )
    Column(
        modifier = modifier.graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(RoundedCornerShape(20.dp))
            .background(if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 9.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        CompositionLocalProvider(LocalContentColor provides if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant) {
            icon()
            Text(label, fontSize = 11.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium)
        }
    }
}

@Composable
private fun SettingsScreen(
    isDark: Boolean,
    themeMode: Int,
    onThemeModeChange: (Int) -> Unit,
    animationsEnabled: Boolean,
    onAnimationsEnabledChange: (Boolean) -> Unit,
    glassStrength: Int,
    onGlassStrengthChange: (Int) -> Unit
) {
    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(28.dp))
        Text("НАСТРОЙКИ", color = MaterialTheme.colorScheme.primary, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Text("Под себя", color = MaterialTheme.colorScheme.onBackground, fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(22.dp))
        Text("Оформление", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
        Spacer(Modifier.height(10.dp))
        GlassPanel(Modifier.fillMaxWidth(), isDark, RoundedCornerShape(24.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Тема приложения", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                listOf("Системная", "Светлая", "Тёмная").forEachIndexed { index, title ->
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                            .background(if (themeMode == index) MaterialTheme.colorScheme.primary.copy(alpha = 0.13f) else Color.Transparent)
                            .clickable { onThemeModeChange(index) }.padding(11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(title, Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp)
                        if (themeMode == index) Text("✓", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        Text("Эффекты", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
        Spacer(Modifier.height(10.dp))
        GlassPanel(Modifier.fillMaxWidth(), isDark, RoundedCornerShape(24.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Плавные анимации", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                        Text("Переходы и отклик на касания", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                    }
                    Switch(checked = animationsEnabled, onCheckedChange = onAnimationsEnabledChange)
                }
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Выраженность стекла", Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                        Text(listOf("Лёгкая", "Средняя", "Яркая")[glassStrength.coerceIn(0, 2)], color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                    }
                    Slider(value = glassStrength.toFloat(), onValueChange = { onGlassStrengthChange(it.toInt().coerceIn(0, 2)) }, valueRange = 0f..2f, steps = 1)
                    Text("Настройки сохраняются только на этом телефоне.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        GlassPanel(Modifier.fillMaxWidth(), isDark, RoundedCornerShape(22.dp)) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("Liquid Glass", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                    Text("Полупрозрачные панели и мягкие блики", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun ScheduleHome(
    selectedDay: Int,
    onDaySelected: (Int) -> Unit,
    isDark: Boolean,
    onThemeToggle: () -> Unit,
    currentTime: LocalTime,
    animationsEnabled: Boolean
) {
    val day = ScheduleData.schoolDays[selectedDay]
    val todayIndex = ScheduleData.weekdayIndex()
    val isTodaySelected = todayIndex == selectedDay

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Размытые световые пятна создают глубину и мягкий стеклянный фон.
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 96.dp, y = (-74).dp)
                .size(280.dp)
                .blur(48.dp)
                .background(
                    Brush.radialGradient(
                        listOf(
                            if (isDark) Color(0xFF7667FF).copy(alpha = 0.45f)
                            else Color(0xFF9D8EFF).copy(alpha = 0.38f),
                            Color.Transparent
                        )
                    ),
                    CircleShape
                )
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = (-108).dp, y = 90.dp)
                .size(300.dp)
                .blur(54.dp)
                .background(
                    Brush.radialGradient(
                        listOf(
                            if (isDark) Color(0xFF2E9BCB).copy(alpha = 0.28f)
                            else Color(0xFF80C8E8).copy(alpha = 0.34f),
                            Color.Transparent
                        )
                    ),
                    CircleShape
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "РАСПИСАНИЕ",
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                    Text(
                        text = "9А класс",
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 31.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                GlassPanel(
                    modifier = Modifier.size(50.dp),
                    isDark = isDark,
                    shape = CircleShape
                ) {
                    IconButton(onClick = onThemeToggle, modifier = Modifier.fillMaxSize()) {
                        Icon(
                            imageVector = if (isDark) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                            contentDescription = if (isDark) "Включить светлую тему" else "Включить тёмную тему",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            NextLessonPanel(
                dayIndex = selectedDay,
                isToday = isTodaySelected,
                currentTime = currentTime,
                isDark = isDark
            )
            Spacer(Modifier.height(18.dp))
            Text(
                text = "Учебная неделя",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 14.sp
            )
            Spacer(Modifier.height(17.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                ScheduleData.schoolDays.forEachIndexed { index, schoolDay ->
                    val selected = selectedDay == index
                    val scale by animateFloatAsState(
                        targetValue = if (selected) 1.045f else 1f,
                        animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
                        label = "day-chip-scale-$index"
                    )
                    Box(
                        modifier = Modifier
                            .width(59.dp)
                            .height(62.dp)
                            .graphicsLayer { scaleX = scale; scaleY = scale }
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                if (selected) Brush.linearGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.primary,
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.72f)
                                    )
                                ) else Brush.linearGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.surface.copy(alpha = 0.74f),
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.48f)
                                    )
                                )
                            )
                            .border(
                                BorderStroke(
                                    1.dp,
                                    if (selected) Color.White.copy(alpha = 0.30f)
                                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                                ),
                                RoundedCornerShape(18.dp)
                            )
                            .clickable { onDaySelected(index) },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = schoolDay.shortName,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            if (index == todayIndex) {
                                Spacer(Modifier.height(4.dp))
                                Box(
                                    Modifier
                                        .size(4.dp)
                                        .clip(CircleShape)
                                        .background(if (selected) MaterialTheme.colorScheme.onPrimary else Color(0xFF43C98B))
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(22.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = day.fullName,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${day.lessons.size} уроков",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp
                    )
                }
                if (isTodaySelected) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF45C486))
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "СЕГОДНЯ",
                            color = Color(0xFF45C486),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            AnimatedContent(
                targetState = selectedDay,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                transitionSpec = {
                    // Никакого эффекта «перелистывания слайда»: короткое мягкое
                    // появление с едва заметным масштабированием.
                    if (animationsEnabled) {
                        (fadeIn(animationSpec = tween(260)) +
                            scaleIn(initialScale = 0.992f, animationSpec = tween(300))) togetherWith
                            (fadeOut(animationSpec = tween(180)) +
                                scaleOut(targetScale = 0.996f, animationSpec = tween(200)))
                    } else {
                        fadeIn(animationSpec = tween(0)) togetherWith fadeOut(animationSpec = tween(0))
                    }
                },
                label = "schedule-day-transition"
            ) { animatedDay ->
                DayScheduleList(
                    dayIndex = animatedDay,
                    isToday = animatedDay == todayIndex,
                    currentTime = currentTime,
                    onSwipeNext = { onDaySelected((animatedDay + 1).coerceAtMost(4)) },
                    onSwipePrevious = { onDaySelected((animatedDay - 1).coerceAtLeast(0)) }
                )
            }
        }
    }
}

@Composable
private fun NextLessonPanel(
    dayIndex: Int,
    isToday: Boolean,
    currentTime: LocalTime,
    isDark: Boolean
) {
    val lessons = remember(dayIndex) { ScheduleData.lessonsForDay(dayIndex) }
    val nextLesson = if (isToday) lessons.firstOrNull {
        currentTime < LocalTime.parse(it.end)
    } else lessons.firstOrNull()
    val activeLesson = nextLesson?.takeIf {
        isToday && currentTime >= LocalTime.parse(it.start) && currentTime < LocalTime.parse(it.end)
    }
    val remainingText = when {
        nextLesson == null -> "На сегодня уроков больше нет"
        activeLesson != null -> {
            val minutes = Duration.between(currentTime, LocalTime.parse(activeLesson.end)).toMinutes().coerceAtLeast(0)
            "До конца урока $minutes мин"
        }
        isToday && currentTime < LocalTime.parse(nextLesson.start) -> {
            val minutes = Duration.between(currentTime, LocalTime.parse(nextLesson.start)).toMinutes().coerceAtLeast(0)
            "До начала $minutes мин"
        }
        isToday -> "Уроки на сегодня закончились"
        else -> "Первый урок дня"
    }
    val progress = if (isToday && activeLesson != null) {
        val start = LocalTime.parse(activeLesson.start).toSecondOfDay().toFloat()
        val end = LocalTime.parse(activeLesson.end).toSecondOfDay().toFloat()
        ((currentTime.toSecondOfDay() - start) / (end - start)).coerceIn(0f, 1f)
    } else 0f

    GlassPanel(
        modifier = Modifier.fillMaxWidth(),
        isDark = isDark,
        shape = RoundedCornerShape(26.dp)
    ) {
        Column(Modifier.padding(horizontal = 17.dp, vertical = 15.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = if (activeLesson != null) "СЕЙЧАС ИДЁТ" else "СЛЕДУЮЩИЙ УРОК",
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.4.sp
                    )
                    Spacer(Modifier.height(5.dp))
                    Text(
                        text = nextLesson?.subject ?: "Отдыхай!",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = nextLesson?.let { "${it.start} — ${it.end}" } ?: "Занятия завершены",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.13f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = nextLesson?.number?.toString() ?: "✓",
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(Modifier.height(11.dp))
            Text(
                text = remainingText,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp
            )
            if (activeLesson != null) {
                Spacer(Modifier.height(8.dp))
                Box(
                    Modifier.fillMaxWidth().height(5.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                ) {
                    Box(
                        Modifier.fillMaxWidth(progress).height(5.dp)
                            .clip(CircleShape)
                            .background(Brush.horizontalGradient(listOf(
                                MaterialTheme.colorScheme.primary,
                                Color(0xFF82D8F4)
                            )))
                    )
                }
            }
        }
    }
}

@Composable
private fun DayScheduleList(
    dayIndex: Int,
    isToday: Boolean,
    currentTime: LocalTime,
    onSwipeNext: () -> Unit,
    onSwipePrevious: () -> Unit
) {
    val lessons = ScheduleData.lessonsForDay(dayIndex)
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(dayIndex) {
                var totalDrag = 0f
                detectHorizontalDragGestures(
                    onHorizontalDrag = { _, amount -> totalDrag += amount },
                    onDragEnd = {
                        when {
                            totalDrag < -70f -> onSwipeNext()
                            totalDrag > 70f -> onSwipePrevious()
                        }
                        totalDrag = 0f
                    },
                    onDragCancel = { totalDrag = 0f }
                )
            },
        verticalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        items(lessons, key = { it.number }) { lesson ->
            val isCurrent = isToday &&
                currentTime >= LocalTime.parse(lesson.start) &&
                currentTime < LocalTime.parse(lesson.end)
            LessonCard(lesson = lesson, isCurrent = isCurrent)
        }
        item {
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Листай влево или вправо, чтобы сменить день",
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                fontSize = 11.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp)
            )
        }
    }
}

@Composable
private fun LessonCard(lesson: Lesson, isCurrent: Boolean) {
    val accent = subjectColor(lesson.subject)
    val borderAlpha by animateFloatAsState(
        targetValue = if (isCurrent) 0.82f else 0.26f,
        animationSpec = spring(stiffness = 300f),
        label = "lesson-border-${lesson.number}"
    )
    GlassPanel(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isCurrent) Modifier.border(
                    1.5.dp,
                    MaterialTheme.colorScheme.primary.copy(alpha = borderAlpha),
                    RoundedCornerShape(21.dp)
                ) else Modifier
            ),
        isDark = MaterialTheme.colorScheme.background == DarkColors.background,
        shape = RoundedCornerShape(21.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 15.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(44.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(accent)
            )
            Spacer(Modifier.width(13.dp))
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = lesson.number.toString(),
                    color = accent,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.width(13.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = lesson.subject,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${lesson.start} — ${lesson.end}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                )
            }
            if (isCurrent) {
                Column(horizontalAlignment = Alignment.End) {
                    Icon(
                        imageVector = Icons.Filled.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = "СЕЙЧАС",
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun GlassPanel(
    modifier: Modifier = Modifier,
    isDark: Boolean,
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(20.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val surface = MaterialTheme.colorScheme.surface
    val variant = MaterialTheme.colorScheme.surfaceVariant
    val glassFactor = when (LocalGlassStrength.current.coerceIn(0, 2)) { 0 -> 0.72f; 1 -> 0.88f; else -> 1f }
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(
                        surface.copy(alpha = (if (isDark) 0.78f else 0.84f) * glassFactor),
                        variant.copy(alpha = (if (isDark) 0.52f else 0.48f) * glassFactor)
                    )
                )
            )
            .border(
                BorderStroke(
                    1.dp,
                    Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = if (isDark) 0.25f else 0.72f),
                            surface.copy(alpha = 0.08f),
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                        )
                    )
                ),
                shape
            )
    ) {
        // Два отражения и лёгкая верхняя вуаль создают глубину стеклянной панели.
        Box(
            modifier = Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = if (isDark) 0.075f else 0.24f),
                        Color.Transparent,
                        MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.035f else 0.055f)
                    )
                )
            )
        )
        Box(
            modifier = Modifier.fillMaxWidth().height(1.dp).align(Alignment.TopCenter)
                .background(Brush.horizontalGradient(listOf(
                    Color.Transparent,
                    Color.White.copy(alpha = if (isDark) 0.58f else 0.88f),
                    Color.Transparent
                )))
        )
        content()
    }
}

private fun subjectColor(subject: String): Color {
    return when {
        subject.contains("математ", ignoreCase = true) -> Color(0xFF9B8CFF)
        subject.contains("рус", ignoreCase = true) ||
            subject.contains("литератур", ignoreCase = true) -> Color(0xFFFF8C9D)
        subject.contains("физ", ignoreCase = true) -> Color(0xFF59B8E8)
        subject.contains("англ", ignoreCase = true) -> Color(0xFF63C9A5)
        subject.contains("хим", ignoreCase = true) -> Color(0xFFFFB45E)
        subject.contains("биолог", ignoreCase = true) -> Color(0xFF83C96B)
        subject.contains("истор", ignoreCase = true) ||
            subject.contains("обществ", ignoreCase = true) -> Color(0xFFD69AE8)
        else -> Color(0xFF7EA6FF)
    }
}
