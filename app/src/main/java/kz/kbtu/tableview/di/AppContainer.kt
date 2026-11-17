package kz.kbtu.tableview.di

import android.content.Context
import kz.kbtu.tableview.data.location.LocationRepositoryImpl
import kz.kbtu.tableview.data.remote.RetrofitClient
import kz.kbtu.tableview.data.repository.InMemoryBookingRepository
import kz.kbtu.tableview.data.repository.VenueRepositoryImpl
import kz.kbtu.tableview.domain.repository.BookingRepository
import kz.kbtu.tableview.domain.repository.LocationRepository
import kz.kbtu.tableview.domain.repository.VenueRepository

/**
 * Tiny hand-written service locator: the one place that knows which implementation is used.
 * ViewModels only see the interfaces from `domain`. (Replaced by Koin in SIS6.)
 */
object AppContainer {
    private lateinit var appContext: Context

    /** Called once from [kz.kbtu.tableview.TableViewApp]. */
    fun init(context: Context) {
        appContext = context.applicationContext
    }

    val venueRepository: VenueRepository by lazy { VenueRepositoryImpl(RetrofitClient.venueApi) }
    val bookingRepository: BookingRepository by lazy { InMemoryBookingRepository() }
    val locationRepository: LocationRepository by lazy { LocationRepositoryImpl(appContext) }
}
