package kz.kbtu.tableview.presentation.util

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val dayFormatter = DateTimeFormatter.ofPattern("EEE, d MMM", Locale.ENGLISH)

/** 0 -> "Today", 1 -> "Tomorrow", otherwise "Fri, 6 Nov". */
fun dayLabel(dayOffset: Int): String = when (dayOffset) {
    0 -> "Today"
    1 -> "Tomorrow"
    else -> LocalDate.now().plusDays(dayOffset.toLong()).format(dayFormatter)
}
