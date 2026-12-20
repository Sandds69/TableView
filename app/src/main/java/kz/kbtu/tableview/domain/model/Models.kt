package kz.kbtu.tableview.domain.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp

enum class VenueCategory(val label: String) {
    RESTAURANT("Restaurants"),
    BILLIARDS("Billiards"),
}

data class MenuItem(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val price: Int = 0,
    val category: String = "",
    val photoUrl: String? = null,
)

/** A place where the user can reserve a table. */
data class Venue(
    val id: Int = 0,
    val name: String = "",
    val category: VenueCategory = VenueCategory.RESTAURANT,
    val description: String = "",
    val address: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val rating: Double = 0.0,
    /** Average check per person (restaurants) or price per hour (billiards), in KZT. */
    val priceFrom: Int = 0,
    val tables: Int = 0,
    val openHour: Int = 0,
    val closeHour: Int = 0,
    val tags: List<String> = emptyList(),
    val hasFloorPlan: Boolean = false,
    val phone: String? = null,
    val email: String? = null,
    val galleryPhotos: List<String> = emptyList(),
    val menuItems: List<MenuItem> = emptyList(),
) {
    val priceLabel: String
        get() = when (category) {
            VenueCategory.RESTAURANT -> "from ₸$priceFrom / person"
            VenueCategory.BILLIARDS -> "from ₸$priceFrom / hour"
        }
}

/** One bookable hour of one day. */
data class TimeSlot(
    val time: String = "",
    val available: Boolean = true,
)

data class Booking(
    @DocumentId val id: String = "",
    val venueId: Int = 0,
    val venueName: String = "",
    val categoryName: String = VenueCategory.RESTAURANT.name,
    /** 0 = today, 1 = tomorrow, ... */
    val dayOffset: Int = 0,
    /** Real calendar date in YYYY-MM-DD format for permanent storage. */
    val bookingDate: String = "",
    val time: String = "",
    val guests: Int = 1,
    val tableNumber: Int? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
) {
    val category: VenueCategory
        get() = try {
            VenueCategory.valueOf(categoryName)
        } catch (_: Exception) {
            VenueCategory.RESTAURANT
        }
}
