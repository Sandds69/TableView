package kz.kbtu.tableview.domain.repository

import kz.kbtu.tableview.domain.model.TimeSlot
import kz.kbtu.tableview.domain.model.Venue

/** What the app needs from the venue data. No Retrofit and no Android code here. */
interface VenueRepository {

    /** All venues. Throws an [kz.kbtu.tableview.domain.model.AppException] on failure. */
    suspend fun getVenues(): List<Venue>

    /** One venue, or null when no venue has this id. */
    suspend fun getVenue(id: Int): Venue?

    /** Hourly slots of [venue] for the given day (0 = today). */
    suspend fun getTimeSlots(venue: Venue, dayOffset: Int): List<TimeSlot>
}
