package kz.kbtu.tableview.presentation.util

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val dayFormatter = DateTimeFormatter.ofPattern("EEE, d MMM", Locale.ENGLISH)
private val isoDateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd", Locale.US)

/** 0 -> "Today", 1 -> "Tomorrow", otherwise "Fri, 6 Nov". */
fun dayLabel(dayOffset: Int): String = when (dayOffset) {
    0 -> "Today"
    1 -> "Tomorrow"
    else -> LocalDate.now().plusDays(dayOffset.toLong()).format(dayFormatter)
}

/** Converts dayOffset (0, 1, ...) to a permanent YYYY-MM-DD date string. */
fun dayOffsetToDateString(dayOffset: Int): String {
    return LocalDate.now().plusDays(dayOffset.toLong()).format(isoDateFormatter)
}
