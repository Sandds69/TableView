package kz.kbtu.tableview.domain.repository

import kotlinx.coroutines.flow.Flow
import kz.kbtu.tableview.domain.model.Booking
import kz.kbtu.tableview.domain.model.Venue

interface BookingRepository {
    /** The current user's bookings. */
    val bookings: Flow<List<Booking>>

    /** Flow of booked table numbers for a specific venue, day, and time slot across ALL users. */
    fun getBookedTables(venueId: Int, dayOffset: Int, time: String): Flow<Set<Int>>

    suspend fun createBooking(
        venue: Venue,
        dayOffset: Int,
        time: String,
        guests: Int,
        tableNumber: Int? = null,
    ): Booking

    suspend fun cancel(bookingId: String)
}
