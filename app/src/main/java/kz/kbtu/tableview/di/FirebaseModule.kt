package kz.kbtu.tableview.di

import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kz.kbtu.tableview.data.analytics.AnalyticsHelper
import kz.kbtu.tableview.data.repository.AuthRepositoryImpl
import kz.kbtu.tableview.data.repository.FirestoreBookingRepositoryImpl
import kz.kbtu.tableview.data.repository.FirestoreFavouritesRepositoryImpl
import kz.kbtu.tableview.domain.repository.AuthRepository
import kz.kbtu.tableview.domain.repository.BookingRepository
import kz.kbtu.tableview.domain.repository.FavouritesRepository
import kz.kbtu.tableview.presentation.auth.LoginViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val firebaseModule = module {
    single { FirebaseAuth.getInstance() }
    single { FirebaseFirestore.getInstance() }
    single { FirebaseAnalytics.getInstance(get()) }
    single { AnalyticsHelper(get()) }

    single<AuthRepository> { AuthRepositoryImpl(get()) }
    single<BookingRepository> { FirestoreBookingRepositoryImpl(get(), get()) }
    single<FavouritesRepository> { FirestoreFavouritesRepositoryImpl(get(), get()) }

    viewModel { LoginViewModel(get()) }
}
