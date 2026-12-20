package kz.kbtu.tableview.di

import kz.kbtu.tableview.data.location.LocationRepositoryImpl
import kz.kbtu.tableview.data.repository.VenueRepositoryImpl
import kz.kbtu.tableview.domain.repository.LocationRepository
import kz.kbtu.tableview.domain.repository.VenueRepository
import kz.kbtu.tableview.presentation.bookings.BookingsViewModel
import kz.kbtu.tableview.presentation.detail.DetailViewModel
import kz.kbtu.tableview.presentation.home.HomeViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/** Repositories (bound to their interfaces from `domain`) and ViewModels. */
val appModule = module {

    single<VenueRepository> { VenueRepositoryImpl(get()) }
    single<LocationRepository> { LocationRepositoryImpl(get()) }

    viewModel { HomeViewModel(get(), get(), get()) }
    viewModel { BookingsViewModel(get()) }
    viewModel { (venueId: Int) -> DetailViewModel(venueId, get(), get(), get()) }
}
