package kz.kbtu.tableview.domain.model

import kz.kbtu.tableview.presentation.preview.SampleData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UserLocationTest {

    private fun venueAt(latitude: Double, longitude: Double): Venue =
        SampleData.venues.first().copy(latitude = latitude, longitude = longitude)

    @Test
    fun `distance to the same point is zero`() {
        val me = UserLocation(43.2420, 76.9040)
        assertEquals(0.0, me.distanceKmTo(venueAt(43.2420, 76.9040)), 0.0001)
    }

    @Test
    fun `one degree of latitude is about 111 km`() {
        val me = UserLocation(43.0, 76.9)
        assertEquals(111.19, me.distanceKmTo(venueAt(44.0, 76.9)), 0.2)
    }

    @Test
    fun `distance is the same in both directions and grows with the gap`() {
        val a = UserLocation(43.2420, 76.9040)
        val near = venueAt(43.2500, 76.9100)
        val far = venueAt(43.3500, 77.0500)

        val back = UserLocation(near.latitude, near.longitude).distanceKmTo(venueAt(a.latitude, a.longitude))

        assertEquals(a.distanceKmTo(near), back, 0.0001)
        assertTrue(a.distanceKmTo(far) > a.distanceKmTo(near))
    }
}
