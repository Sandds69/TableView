package kz.kbtu.tableview.data.repository

import kotlinx.coroutines.test.runTest
import kz.kbtu.tableview.data.remote.VenueApi
import kz.kbtu.tableview.data.remote.dto.VenueDto
import kz.kbtu.tableview.domain.model.NoInternetException
import kz.kbtu.tableview.domain.model.ServerException
import kz.kbtu.tableview.domain.model.VenueCategory
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class VenueRepositoryImplTest {

    private fun dto(id: Int, category: String = "restaurant", tags: List<String>? = listOf("Tea")) = VenueDto(
        id = id, name = "Place $id", category = category, description = "Desc", address = "Street $id", latitude = 43.2, longitude = 76.9,
        rating = 4.5, priceFrom = 5000, tables = 10, openHour = 12, closeHour = 15, tags = tags,
    )

    private class FakeApi(private val action: suspend () -> List<VenueDto>) : VenueApi {
        override suspend fun getVenues(): List<VenueDto> = action()
    }

    @Test
    fun `API classes are turned into model classes`() = runTest {
        val repository = VenueRepositoryImpl(FakeApi { listOf(dto(1), dto(2, category = "billiards", tags = null)) })

        val venues = repository.getVenues()

        assertEquals(2, venues.size)
        assertEquals(VenueCategory.RESTAURANT, venues[0].category)
        assertEquals(VenueCategory.BILLIARDS, venues[1].category)
        assertEquals(listOf("Tea"), venues[0].tags)
        assertTrue(venues[1].tags.isEmpty()) // null tags from the API become an empty list
        assertEquals(5000, venues[0].priceFrom)
    }

    @Test
    fun `no network becomes NoInternetException`() = runTest {
        val repository = VenueRepositoryImpl(FakeApi { throw IOException("Unable to resolve host") })

        try {
            repository.getVenues()
            throw AssertionError("expected NoInternetException")
        } catch (e: NoInternetException) {
            assertTrue(e.message!!.contains("Retry"))
        }
    }

    @Test
    fun `HTTP error becomes ServerException with the code`() = runTest {
        val body = "".toResponseBody("application/json".toMediaType())
        val repository = VenueRepositoryImpl(FakeApi { throw HttpException(Response.error<Any>(500, body)) })

        try {
            repository.getVenues()
            throw AssertionError("expected ServerException")
        } catch (e: ServerException) {
            assertEquals(500, e.code)
        }
    }

    @Test
    fun `getVenue finds by id and returns null for an unknown id`() = runTest {
        val repository = VenueRepositoryImpl(FakeApi { listOf(dto(1), dto(2)) })

        assertEquals("Place 2", repository.getVenue(2)?.name)
        assertNull(repository.getVenue(99))
    }

    @Test
    fun `time slots cover opening hours`() = runTest {
        val repository = VenueRepositoryImpl(FakeApi { listOf(dto(1)) })
        val venue = repository.getVenue(1)!!

        val slots = repository.getTimeSlots(venue, dayOffset = 0)

        assertEquals(listOf("12:00", "13:00", "14:00"), slots.map { it.time })
    }
}
