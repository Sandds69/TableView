package kz.kbtu.tableview.presentation.util

import java.util.Locale
import kotlin.math.roundToInt

/** 0.85 -> "850 m", 3.42 -> "3.4 km", 5200.0 -> "5200 km". */
fun formatDistance(km: Double): String = when {
    km < 1.0 -> "${(km * 1000).roundToInt()} m"
    km < 100.0 -> String.format(Locale.ENGLISH, "%.1f km", km)
    else -> "${km.roundToInt()} km"
}
