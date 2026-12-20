package kz.kbtu.tableview.data.repository

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kz.kbtu.tableview.domain.model.Booking
import kz.kbtu.tableview.domain.model.Venue
import kz.kbtu.tableview.domain.repository.BookingRepository

/** Keeps the user's bookings in memory. */
class InMemoryBookingRepository(
    private val saveDelayMs: Long = 600L,
) : BookingRepository {

    private val _bookings = MutableStateFlow<List<Booking>>(emptyList())
    override val bookings: StateFlow<List<Booking>> = _bookings.asStateFlow()

    private var nextId = 1L

    override fun getBookedTables(venueId: Int, dayOffset: Int, time: String): Flow<Set<Int>> {
        return _bookings.map { list ->
            list.filter { it.venueId == venueId && it.dayOffset == dayOffset && it.time == time }
                .mapNotNull { it.tableNumber }
                .toSet()
        }
    }

    override suspend fun createBooking(
        venue: Venue,
        dayOffset: Int,
        time: String,
        guests: Int,
        tableNumber: Int?,
    ): Booking {
        if (saveDelayMs > 0) delay(saveDelayMs)
        val booking = Booking(
            id = (nextId++).toString(),
            venueId = venue.id,
            venueName = venue.name,
            categoryName = venue.category.name,
            dayOffset = dayOffset,
            time = time,
            guests = guests,
            tableNumber = tableNumber,
        )
        _bookings.update { it + booking }
        return booking
    }

    override suspend fun cancel(bookingId: String) {
        _bookings.update { list -> list.filterNot { it.id == bookingId } }
    }
}
