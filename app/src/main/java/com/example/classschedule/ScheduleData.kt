package com.example.classschedule

import java.time.LocalDate

/** Общий источник расписания для экрана приложения и домашних виджетов. */
data class LessonTime(
    val number: Int,
    val start: String,
    val end: String
)

data class Lesson(
    val number: Int,
    val subject: String,
    val start: String,
    val end: String
)

data class SchoolDay(
    val shortName: String,
    val fullName: String,
    val lessons: List<String>
)

object ScheduleData {
    val lessonTimes = listOf(
        LessonTime(1, "08:00", "08:40"),
        LessonTime(2, "08:50", "09:30"),
        LessonTime(3, "09:45", "10:25"),
        LessonTime(4, "10:40", "11:20"),
        LessonTime(5, "11:35", "12:15"),
        LessonTime(6, "12:30", "13:10"),
        LessonTime(7, "13:20", "14:00"),
        LessonTime(8, "14:10", "14:50")
    )

    val schoolDays = listOf(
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

    fun lessonsForDay(dayIndex: Int): List<Lesson> {
        val day = schoolDays.getOrNull(dayIndex) ?: return emptyList()
        return day.lessons.mapIndexed { index, subject ->
            val time = lessonTimes[index]
            Lesson(index + 1, subject, time.start, time.end)
        }
    }

    fun weekdayIndex(date: LocalDate = LocalDate.now()): Int? {
        val index = date.dayOfWeek.value - 1
        return index.takeIf { it in schoolDays.indices }
    }
}
