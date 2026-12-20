package kz.kbtu.tableview.di

import android.content.Context
import kz.kbtu.tableview.data.analytics.AnalyticsHelper
import kz.kbtu.tableview.data.remote.VenueApi
import kz.kbtu.tableview.domain.repository.AuthRepository
import kz.kbtu.tableview.domain.repository.BookingRepository
import kz.kbtu.tableview.domain.repository.FavouritesRepository
import org.junit.Test
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.test.verify.verify

/**
 * Catches a missing definition before the app runs: if a ViewModel or repository asks for a type
 * Koin cannot provide, this test fails (instead of the app crashing on launch).
 */
@OptIn(KoinExperimentalAPI::class)
class KoinModulesTest {

    @Test
    fun `appModule can provide everything its classes ask for`() {
        appModule.verify(
            extraTypes = listOf(
                VenueApi::class,
                Context::class,
                Int::class,
                BookingRepository::class,
                AuthRepository::class,
                FavouritesRepository::class,
                AnalyticsHelper::class,
            ),
        )
    }
}
