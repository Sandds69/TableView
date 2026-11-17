package kz.kbtu.tableview.data.remote

import kz.kbtu.tableview.BuildConfig
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    // The base URL comes from gradle.properties (tableview.apiBaseUrl) and MUST end with "/".
    val venueApi: VenueApi by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create()) // JSON -> Kotlin objects
            .build()
            .create(VenueApi::class.java)
    }
}
