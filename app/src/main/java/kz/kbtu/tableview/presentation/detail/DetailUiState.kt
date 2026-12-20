package kz.kbtu.tableview.presentation.detail

import kz.kbtu.tableview.domain.model.TimeSlot
import kz.kbtu.tableview.domain.model.Venue

data class DetailUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val capacityErrorMessage: String? = null,
    val venue: Venue? = null,
    val selectedDay: Int = 0,
    val slots: List<TimeSlot> = emptyList(),
    val slotsLoading: Boolean = false,
    val selectedTime: String? = null,
    val guests: Int = 2,
    val selectedTableNumber: Int? = null,
    val bookedTableNumbers: Set<Int> = emptySet(),
    val isBooking: Boolean = false,
    /** Becomes true once the booking was saved; the Route then navigates away. */
    val bookingDone: Boolean = false,
) {
    val canBook: Boolean
        get() {
            if (venue == null || selectedTime == null || isBooking) return false
            if (venue.hasFloorPlan && (selectedTableNumber == null || selectedTableNumber in bookedTableNumbers)) return false
            return true
        }

    companion object {
        /** The user can book today and the next four days. */
        val dayOffsets: List<Int> = (0..4).toList()
        const val MIN_GUESTS = 1
        const val MAX_GUESTS = 12
    }
}
