package kz.kbtu.tableview.di

import android.content.Context
import kz.kbtu.tableview.data.remote.VenueApi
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
        // Types that live outside appModule are declared as "extra":
        //  - VenueApi comes from networkModule
        //  - Context is registered by androidContext(this) in TableViewApp
        //  - Int is the venueId parameter passed with parametersOf(...)
        appModule.verify(extraTypes = listOf(VenueApi::class, Context::class, Int::class))
    }
}
