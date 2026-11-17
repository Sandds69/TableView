package kz.kbtu.tableview.presentation.home

import kz.kbtu.tableview.domain.model.UserLocation
import kz.kbtu.tableview.domain.model.Venue
import kz.kbtu.tableview.domain.model.VenueCategory

enum class SortOrder(val label: String) {
    NAME("Name"),
    RATING("Rating"),
}

/** The three situations of loading data from the API. */
sealed interface VenuesState {
    data object Loading : VenuesState

    /** [items] are already searched, filtered and sorted by the ViewModel. */
    data class Success(val items: List<Venue>) : VenuesState

    data class Error(val message: String) : VenuesState
}

/** The "Near me" feature: where we are in the permission -> location -> distances flow. */
sealed interface NearMeState {
    /** Feature is switched off (default). */
    data object Off : NearMeState

    /** Permission granted, waiting for the location. */
    data object Locating : NearMeState

    /** We know where the user is; [distancesKm] maps venue id -> distance and is filled by the ViewModel. */
    data class Active(
        val location: UserLocation,
        val distancesKm: Map<Int, Double> = emptyMap(),
    ) : NearMeState

    /**
     * Something went wrong (permission denied, GPS off, timeout). The user sees [message] in a banner.
     * [needsSettings] = the system will not ask again, so the banner offers "Settings" instead of "Try again".
     */
    data class Error(val message: String, val needsSettings: Boolean = false) : NearMeState
}

/** Everything the home screen needs to draw itself. Only `val`, updated with copy(). */
data class HomeUiState(
    // The state starts as Loading.
    val venuesState: VenuesState = VenuesState.Loading,
    val searchQuery: String = "",
    val selectedCategory: VenueCategory? = null,
    val onlyFavourites: Boolean = false,
    val sortOrder: SortOrder = SortOrder.NAME,
    val favouriteIds: Set<Int> = emptySet(),
    val nearMe: NearMeState = NearMeState.Off,
)
