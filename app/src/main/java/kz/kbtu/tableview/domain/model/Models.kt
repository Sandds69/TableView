package kz.kbtu.tableview.domain.model

enum class VenueCategory(val label: String) {
    RESTAURANT("Restaurants"),
    BILLIARDS("Billiards"),
}

/** A place where the user can reserve a table. */
data class Venue(
    val id: Int,
    val name: String,
    val category: VenueCategory,
    val description: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val rating: Double,
    /** Average check per person (restaurants) or price per hour (billiards), in KZT. */
    val priceFrom: Int,
    val tables: Int,
    val openHour: Int,
    val closeHour: Int,
    val tags: List<String>,
) {
    val priceLabel: String
        get() = when (category) {
            VenueCategory.RESTAURANT -> "from ₸$priceFrom / person"
            VenueCategory.BILLIARDS -> "from ₸$priceFrom / hour"
        }
}

/** One bookable hour of one day. */
data class TimeSlot(
    val time: String,
    val available: Boolean,
)

data class Booking(
    val id: Long,
    val venueId: Int,
    val venueName: String,
    val category: VenueCategory,
    /** 0 = today, 1 = tomorrow, ... */
    val dayOffset: Int,
    val time: String,
    val guests: Int,
)
