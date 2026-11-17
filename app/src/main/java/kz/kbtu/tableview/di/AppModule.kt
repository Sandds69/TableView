package kz.kbtu.tableview.di

import kz.kbtu.tableview.data.location.LocationRepositoryImpl
import kz.kbtu.tableview.data.repository.InMemoryBookingRepository
import kz.kbtu.tableview.data.repository.VenueRepositoryImpl
import kz.kbtu.tableview.domain.repository.BookingRepository
import kz.kbtu.tableview.domain.repository.LocationRepository
import kz.kbtu.tableview.domain.repository.VenueRepository
import kz.kbtu.tableview.presentation.bookings.BookingsViewModel
import kz.kbtu.tableview.presentation.detail.DetailViewModel
import kz.kbtu.tableview.presentation.home.HomeViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/** Repositories (bound to their interfaces from `domain`) and ViewModels. */
val appModule = module {

    // single<Interface> { Impl(...) }: Koin knows the INTERFACE type, so a ViewModel can ask for it.
    // get() = "Koin, give me whatever type this parameter needs".
    single<VenueRepository> { VenueRepositoryImpl(get()) } // gets VenueApi from networkModule
    single<BookingRepository> { InMemoryBookingRepository() } // one shared list of bookings for all screens

    // Context was registered by androidContext(this) in TableViewApp
    single<LocationRepository> { LocationRepositoryImpl(get()) }

    // viewModel { } (not single / factory): survives rotation, dies with its screen.
    viewModel { HomeViewModel(get(), get()) }
    viewModel { BookingsViewModel(get()) }

    // This one needs a value only the screen knows (the venue id), so it comes in as a parameter.
    viewModel { (venueId: Int) -> DetailViewModel(venueId, get(), get()) }
}
