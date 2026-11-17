package kz.kbtu.tableview.domain.model

import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/** Where the user is (approximately). Pure Kotlin: no Android `Location` class in `domain`. */
data class UserLocation(
    val latitude: Double,
    val longitude: Double,
) {
    /** Straight-line distance to [venue] in kilometres (haversine formula). */
    fun distanceKmTo(venue: Venue): Double {
        val lat1 = Math.toRadians(latitude)
        val lat2 = Math.toRadians(venue.latitude)
        val dLat = lat2 - lat1
        val dLon = Math.toRadians(venue.longitude - longitude)
        val a = sin(dLat / 2).pow(2) + cos(lat1) * cos(lat2) * sin(dLon / 2).pow(2)
        return 2 * EARTH_RADIUS_KM * asin(sqrt(a))
    }

    private companion object {
        const val EARTH_RADIUS_KM = 6371.0
    }
}
