package kz.kbtu.tableview.data.repository

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kz.kbtu.tableview.domain.model.Booking
import kz.kbtu.tableview.domain.model.Venue
import kz.kbtu.tableview.domain.repository.BookingRepository

/** Keeps the user's bookings in memory (they are lost when the app closes; Room is a later step). */
class InMemoryBookingRepository(
    private val saveDelayMs: Long = 600L,
) : BookingRepository {

    private val _bookings = MutableStateFlow<List<Booking>>(emptyList())
    override val bookings: StateFlow<List<Booking>> = _bookings.asStateFlow()

    private var nextId = 1L

    override suspend fun createBooking(venue: Venue, dayOffset: Int, time: String, guests: Int): Booking {
        delay(saveDelayMs)
        val booking = Booking(
            id = nextId++,
            venueId = venue.id,
            venueName = venue.name,
            category = venue.category,
            dayOffset = dayOffset,
            time = time,
            guests = guests,
        )
        _bookings.update { it + booking }
        return booking
    }

    override fun cancel(bookingId: Long) {
        _bookings.update { list -> list.filterNot { it.id == bookingId } }
    }
}
