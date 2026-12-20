package kz.kbtu.tableview.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * The venue exactly as the API sends it (see api/venues.json). It is NOT used outside `data`:
 * the repository turns it into the domain model `Venue`.
 */
data class VenueDto(
    val id: Int,
    val name: String,
    val category: String,
    val description: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val rating: Double,
    @SerializedName("price_from") val priceFrom: Int,
    val tables: Int,
    @SerializedName("open_hour") val openHour: Int,
    @SerializedName("close_hour") val closeHour: Int,
    val tags: List<String>?,
    @SerializedName("has_floor_plan") val hasFloorPlan: Boolean? = null,
)
