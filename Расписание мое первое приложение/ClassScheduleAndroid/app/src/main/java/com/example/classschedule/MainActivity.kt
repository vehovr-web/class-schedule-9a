package com.example.classschedule

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.IconButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

private data class LessonTime(
    val number: Int,
    val start: String,
    val end: String
)

private data class Lesson(
    val number: Int,
    val subject: String,
    val start: String,
    val end: String
)

private data class SchoolDay(
    val shortName: String,
    val fullName: String,
    val lessons: List<String>
)

private val lessonTimes = listOf(
    LessonTime(1, "08:00", "08:40"),
    LessonTime(2, "08:50", "09:30"),
    LessonTime(3, "09:45", "10:25"),
    LessonTime(4, "10:40", "11:20"),
    LessonTime(5, "11:35", "12:15"),
    LessonTime(6, "12:30", "13:10"),
    LessonTime(7, "13:20", "14:00"),
    LessonTime(8, "14:10", "14:50")
)

private val schoolDays = listOf(
    SchoolDay("ПН", "Понедельник", listOf(
        "Математика", "Химия", "Русский язык", "Литература", "Физика", "Биология"
    )),
    SchoolDay("ВТ", "Вторник", listOf(
        "Информатика", "Математика", "Математика", "Литература",
        "География", "Английский язык", "Физра"
    )),
    SchoolDay("СР", "Среда", listOf(
        "Русский язык", "Математика", "Физра", "Пр. по математ",
        "Англ. язык", "География", "ОБЗР"
    )),
    SchoolDay("ЧТ", "Четверг", listOf(
        "Математика", "Математика", "История", "Русский язык",
        "Физра", "Физика", "Физика"
    )),
    SchoolDay("ПТ", "Пятница", listOf(
        "История", "Обществозн", "Англ. язык", "Биология",
        "Труд", "Литература", "Химия"
    ))
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFA99BFF),
    onPrimary = Color(0xFF211B42),
    background = Color(0xFF0B0D12),
    onBackground = Color(0xFFF3F1FA),
    surface = Color(0xFF151923),
    onSurface = Color(0xFFF3F1FA),
    surfaceVariant = Color(0xFF222838),
    onSurfaceVariant = Color(0xFFB5B9C8)
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF6554C0),
    onPrimary = Color.White,
    background = Color(0xFFF5F6FA),
    onBackground = Color(0xFF191A22),
    surface = Color.White,
    onSurface = Color(0xFF191A22),
    surfaceVariant = Color(0xFFE9EAF2),
    onSurfaceVariant = Color(0xFF606273)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ScheduleApp()
        }
    }
}

@Composable
private fun ScheduleApp() {
    val context = LocalContext.current
    val preferences = remember {
        context.getSharedPreferences("schedule_preferences", android.content.Context.MODE_PRIVATE)
    }
    var isDark by remember {
        mutableStateOf(preferences.getBoolean("dark_theme", true))
    }
    var selectedDay by rememberSaveable {
        val todayIndex = LocalDate.now().dayOfWeek.value - 1
        mutableIntStateOf(if (todayIndex in 0..4) todayIndex else 0)
    }
    var currentTime by remember { mutableStateOf(LocalTime.now()) }

    LaunchedEffect(Unit) {
        while (true) {
            currentTime = LocalTime.now()
            delay(30_000)
        }
    }

    MaterialTheme(colorScheme = if (isDark) DarkColors else LightColors) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            ScheduleScreen(
                selectedDay = selectedDay,
                onDaySelected = { selectedDay = it },
                isDark = isDark,
                onThemeToggle = {
                    isDark = !isDark
                    preferences.edit().putBoolean("dark_theme", isDark).apply()
                },
                currentTime = currentTime
            )
        }
    }
}

@Composable
private fun ScheduleScreen(
    selectedDay: Int,
    onDaySelected: (Int) -> Unit,
    isDark: Boolean,
    onThemeToggle: () -> Unit,
    currentTime: LocalTime
) {
    val day = schoolDays[selectedDay]
    val todayIndex = LocalDate.now().dayOfWeek.value - 1
    val isTodaySelected = todayIndex == selectedDay
    val lessons = day.lessons.mapIndexed { index, subject ->
        val time = lessonTimes[index]
        Lesson(index + 1, subject, time.start, time.end)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(22.dp))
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
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            IconButton(
                onClick = onThemeToggle,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                Icon(
                    imageVector = if (isDark) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                    contentDescription = if (isDark) "Включить светлую тему" else "Включить тёмную тему",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        Text(
            text = "Учебная неделя",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 14.sp
        )
        Spacer(Modifier.height(18.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            schoolDays.forEachIndexed { index, schoolDay ->
                val selected = selectedDay == index
                Surface(
                    onClick = { onDaySelected(index) },
                    shape = RoundedCornerShape(15.dp),
                    color = if (selected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .width(58.dp)
                        .height(62.dp)
                        .then(
                            if (!selected) Modifier.border(
                                1.dp,
                                MaterialTheme.colorScheme.surfaceVariant,
                                RoundedCornerShape(15.dp)
                            ) else Modifier
                        )
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = schoolDay.shortName,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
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
                    text = "${lessons.size} уроков",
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
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(lessons) { lesson ->
                val isCurrent = isTodaySelected &&
                    currentTime >= LocalTime.parse(lesson.start) &&
                    currentTime < LocalTime.parse(lesson.end)
                LessonCard(lesson = lesson, isCurrent = isCurrent)
            }
            item {
                Spacer(Modifier.height(18.dp))
                Text(
                    text = "Расписание фиксированное · 9А",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 18.dp)
                )
            }
        }
    }
}

@Composable
private fun LessonCard(lesson: Lesson, isCurrent: Boolean) {
    val accent = subjectColor(lesson.subject)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isCurrent) Modifier.border(
                    1.5.dp,
                    MaterialTheme.colorScheme.primary,
                    RoundedCornerShape(19.dp)
                ) else Modifier
            ),
        shape = RoundedCornerShape(19.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isCurrent) MaterialTheme.colorScheme.surfaceVariant
            else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isCurrent) 2.dp else 0.dp)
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
                    .height(43.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(accent)
            )
            Spacer(Modifier.width(13.dp))
            Box(
                modifier = Modifier
                    .size(37.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.14f)),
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

private fun subjectColor(subject: String): Color {
    return when {
        subject.contains("математ", ignoreCase = true) -> Color(0xFF9B8CFF)
        subject.contains("рус", ignoreCase = true) ||
            subject.contains("литератур", ignoreCase = true) -> Color(0xFFFF8C9D)
        subject.contains("физ", ignoreCase = true) ||
            subject.contains("физра", ignoreCase = true) -> Color(0xFF59B8E8)
        subject.contains("англ", ignoreCase = true) -> Color(0xFF63C9A5)
        subject.contains("хим", ignoreCase = true) -> Color(0xFFFFB45E)
        subject.contains("биолог", ignoreCase = true) -> Color(0xFF83C96B)
        subject.contains("истор", ignoreCase = true) ||
            subject.contains("обществ", ignoreCase = true) -> Color(0xFFD69AE8)
        else -> Color(0xFF7EA6FF)
    }
}
