package kz.kbtu.tableview.domain.repository

import kotlinx.coroutines.flow.StateFlow
import kz.kbtu.tableview.domain.model.Booking
import kz.kbtu.tableview.domain.model.Venue

interface BookingRepository {
    val bookings: StateFlow<List<Booking>>

    suspend fun createBooking(venue: Venue, dayOffset: Int, time: String, guests: Int): Booking

    fun cancel(bookingId: Long)
}
