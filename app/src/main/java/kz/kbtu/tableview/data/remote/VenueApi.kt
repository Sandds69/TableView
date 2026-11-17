package kz.kbtu.tableview.data.remote

import kz.kbtu.tableview.data.remote.dto.VenueDto
import retrofit2.http.GET

/** Retrofit turns this interface into real HTTP calls: GET {BASE_URL}venues.json */
interface VenueApi {
    @GET("venues.json")
    suspend fun getVenues(): List<VenueDto>
}
