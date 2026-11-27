package com.example.studenthelper.ui

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

// DateTimeFormatter is immutable and thread-safe. Reusing it avoids creating a
// formatter for every task row during list composition and scroll.
private val TASK_DATE_FORMATTER: DateTimeFormatter by lazy {
    DateTimeFormatter.ofPattern("EEE، d MMM", Locale.forLanguageTag("fa"))
}

fun taskDueLabel(
    dueDateEpochDay: Long,
    todayEpochDay: Long = LocalDate.now().toEpochDay(),
    isCompleted: Boolean = false,
    isPersian: Boolean = false
): String {
    if (isCompleted) {
        val date = LocalDate.ofEpochDay(dueDateEpochDay).format(TASK_DATE_FORMATTER)
        return text("Completed · $date", "انجام‌شده · $date", isPersian)
    }

    return when {
        dueDateEpochDay < todayEpochDay -> {
            val date = LocalDate.ofEpochDay(dueDateEpochDay).format(TASK_DATE_FORMATTER)
            text("Overdue · $date", "عقب‌افتاده · $date", isPersian)
        }
        dueDateEpochDay == todayEpochDay -> text("Due today", "موعد امروز", isPersian)
        dueDateEpochDay == todayEpochDay + 1L -> text("Due tomorrow", "موعد فردا", isPersian)
        else -> {
            val date = LocalDate.ofEpochDay(dueDateEpochDay).format(TASK_DATE_FORMATTER)
            text("Due $date", "موعد $date", isPersian)
        }
    }
}

fun pickerMillisToEpochDay(millis: Long): Long =
    java.time.Instant.ofEpochMilli(millis)
        .atZone(java.time.ZoneOffset.UTC)
        .toLocalDate()
        .toEpochDay()

fun epochDayToPickerMillis(epochDay: Long): Long =
    LocalDate.ofEpochDay(epochDay)
        .atStartOfDay(java.time.ZoneOffset.UTC)
        .toInstant()
        .toEpochMilli()
