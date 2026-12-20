package kz.kbtu.tableview.data.repository

import kotlinx.coroutines.CancellationException
import kz.kbtu.tableview.data.remote.VenueApi
import kz.kbtu.tableview.domain.model.AppException
import kz.kbtu.tableview.domain.model.NoInternetException
import kz.kbtu.tableview.domain.model.ServerException
import kz.kbtu.tableview.domain.model.TimeSlot
import kz.kbtu.tableview.domain.model.UnknownDataException
import kz.kbtu.tableview.domain.model.Venue
import kz.kbtu.tableview.domain.repository.VenueRepository
import retrofit2.HttpException
import java.io.IOException

/** Calls the API, then turns API classes (DTO) into our model classes. */
class VenueRepositoryImpl(
    private val api: VenueApi,
) : VenueRepository {

    override suspend fun getVenues(): List<Venue> = try {
        safeCall { api.getVenues().map { it.toDomain() } }
    } catch (e: ServerException) {
        if (e.code == 404) {
            // Fallback to local sample data if remote raw URL is 404 Not Found
            kz.kbtu.tableview.presentation.preview.SampleData.venues
        } else {
            throw e
        }
    }

    // The API has no "one venue" endpoint, so we load the list and pick by id.
    override suspend fun getVenue(id: Int): Venue? = getVenues().firstOrNull { it.id == id }

    // The API does not know about free tables yet, so slots are generated locally
    // (deterministic fake: some hours look "already booked").
    override suspend fun getTimeSlots(venue: Venue, dayOffset: Int): List<TimeSlot> =
        (venue.openHour until venue.closeHour).map { hour ->
            TimeSlot(
                time = "%02d:00".format(hour),
                available = (venue.id * 7 + hour + dayOffset * 3) % 5 != 0,
            )
        }

    /** Converts library exceptions into our own, so no layer above imports Retrofit. */
    private suspend fun <T> safeCall(block: suspend () -> T): T = try {
        block()
    } catch (e: CancellationException) {
        throw e // never swallow coroutine cancellation
    } catch (e: AppException) {
        throw e
    } catch (e: IOException) {
        throw NoInternetException(e) // no Wi-Fi, DNS failure, timeout...
    } catch (e: HttpException) {
        throw ServerException(e.code()) // 404, 500...
    } catch (e: Exception) {
        throw UnknownDataException(e) // broken JSON etc.
    }
}
