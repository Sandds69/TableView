package kz.kbtu.tableview.presentation.home

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kz.kbtu.tableview.domain.model.LocationUnavailableException
import kz.kbtu.tableview.domain.model.NoInternetException
import kz.kbtu.tableview.domain.model.TimeSlot
import kz.kbtu.tableview.domain.model.UserLocation
import kz.kbtu.tableview.domain.model.Venue
import kz.kbtu.tableview.domain.model.VenueCategory
import kz.kbtu.tableview.domain.repository.FavouritesRepository
import kz.kbtu.tableview.domain.repository.LocationRepository
import kz.kbtu.tableview.domain.repository.VenueRepository
import kz.kbtu.tableview.presentation.preview.SampleData
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Fake repository: no network, we decide when it succeeds and when it fails. */
private class FakeVenueRepository : VenueRepository {
    var shouldFail = false

    override suspend fun getVenues(): List<Venue> {
        delay(500)
        if (shouldFail) throw NoInternetException()
        return SampleData.venues
    }

    override suspend fun getVenue(id: Int): Venue? = getVenues().firstOrNull { it.id == id }

    override suspend fun getTimeSlots(venue: Venue, dayOffset: Int): List<TimeSlot> = emptyList()
}

/** Fake GPS: by default the user stands exactly at "Silk Road Kitchen" (venue id 1). */
private class FakeLocationRepository : LocationRepository {
    var location = UserLocation(latitude = 43.2420, longitude = 76.9040)
    var error: Exception? = null

    override suspend fun getCurrentLocation(): UserLocation {
        delay(200)
        error?.let { throw it }
        return location
    }
}

private class FakeFavouritesRepository : FavouritesRepository {
    private val _favs = MutableStateFlow<Set<Int>>(emptySet())
    override val favouriteIds: Flow<Set<Int>> = _favs

    override suspend fun toggleFavourite(venueId: Int) {
        _favs.update { if (venueId in it) it - venueId else it + venueId }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(
        venues: FakeVenueRepository = FakeVenueRepository(),
        location: FakeLocationRepository = FakeLocationRepository(),
        favourites: FakeFavouritesRepository = FakeFavouritesRepository(),
    ) = HomeViewModel(venues, location, favourites)

    private fun HomeViewModel.items(): List<Venue> =
        (uiState.value.venuesState as VenuesState.Success).items

    @Test
    fun `state starts as Loading and then becomes Success with the items`() = runTest(dispatcher) {
        val viewModel = viewModel()
        assertEquals(VenuesState.Loading, viewModel.uiState.value.venuesState)

        advanceUntilIdle()

        assertEquals(SampleData.venues.size, viewModel.items().size)
    }

    @Test
    fun `failure gives Error with the message and Retry recovers`() = runTest(dispatcher) {
        val repository = FakeVenueRepository().apply { shouldFail = true }
        val viewModel = viewModel(venues = repository)
        advanceUntilIdle()

        val error = viewModel.uiState.value.venuesState as VenuesState.Error
        assertEquals(NoInternetException().message, error.message)

        repository.shouldFail = false
        viewModel.onRetry()
        assertEquals(VenuesState.Loading, viewModel.uiState.value.venuesState)
        advanceUntilIdle()

        assertEquals(SampleData.venues.size, viewModel.items().size)
    }

    @Test
    fun `search filters by name and unknown text gives an empty list`() = runTest(dispatcher) {
        val viewModel = viewModel()
        advanceUntilIdle()

        viewModel.onSearchChange("snooker")
        assertEquals(listOf("Snooker House Almaty"), viewModel.items().map { it.name })

        viewModel.onSearchChange("zzz-nothing")
        assertTrue(viewModel.items().isEmpty())
    }

    @Test
    fun `category filter keeps only that category`() = runTest(dispatcher) {
        val viewModel = viewModel()
        advanceUntilIdle()

        viewModel.onCategorySelected(VenueCategory.BILLIARDS)

        assertTrue(viewModel.items().isNotEmpty())
        assertTrue(viewModel.items().all { it.category == VenueCategory.BILLIARDS })
    }

    @Test
    fun `favourite toggle and favourites-only filter work together`() = runTest(dispatcher) {
        val viewModel = viewModel()
        advanceUntilIdle()

        viewModel.onFavouriteClick(4)
        advanceUntilIdle()
        viewModel.onFavouritesFilterToggle()
        assertEquals(listOf(4), viewModel.items().map { it.id })

        viewModel.onFavouriteClick(4) // un-favourite
        advanceUntilIdle()
        assertTrue(viewModel.items().isEmpty())
    }

    @Test
    fun `filters set while loading are applied when the data arrives`() = runTest(dispatcher) {
        val viewModel = viewModel()

        viewModel.onSearchChange("snooker") // still Loading here
        advanceUntilIdle()

        assertEquals(listOf("Snooker House Almaty"), viewModel.items().map { it.name })
    }

    @Test
    fun `sort toggle orders by rating descending`() = runTest(dispatcher) {
        val viewModel = viewModel()
        advanceUntilIdle()

        viewModel.onSortToggle()

        val ratings = viewModel.items().map { it.rating }
        assertEquals(SortOrder.RATING, viewModel.uiState.value.sortOrder)
        assertEquals(ratings.sortedDescending(), ratings)
    }

    // ---- Near me ------------------------------------------------------------------------

    @Test
    fun `near me starts Off`() = runTest(dispatcher) {
        val viewModel = viewModel()
        advanceUntilIdle()

        assertEquals(NearMeState.Off, viewModel.uiState.value.nearMe)
    }

    @Test
    fun `near me goes Locating then Active and sorts nearest first`() = runTest(dispatcher) {
        val viewModel = viewModel()
        advanceUntilIdle()

        viewModel.onNearMeRequested()
        assertEquals(NearMeState.Locating, viewModel.uiState.value.nearMe)
        advanceUntilIdle()

        val nearMe = viewModel.uiState.value.nearMe as NearMeState.Active
        assertEquals(SampleData.venues.size, nearMe.distancesKm.size)
        assertEquals(1, viewModel.items().first().id) // the user stands at venue 1
        assertEquals(0.0, nearMe.distancesKm.getValue(1), 0.001)
        val distances = viewModel.items().map { nearMe.distancesKm.getValue(it.id) }
        assertEquals(distances.sorted(), distances)
    }

    @Test
    fun `near me switched off goes back to the normal sort`() = runTest(dispatcher) {
        val viewModel = viewModel()
        advanceUntilIdle()
        viewModel.onNearMeRequested()
        advanceUntilIdle()

        viewModel.onNearMeOff()

        assertEquals(NearMeState.Off, viewModel.uiState.value.nearMe)
        val names = viewModel.items().map { it.name }
        assertEquals(names.sorted(), names)
    }

    @Test
    fun `no location gives an error state with the message and the app keeps working`() = runTest(dispatcher) {
        val location = FakeLocationRepository().apply { error = LocationUnavailableException() }
        val viewModel = viewModel(location = location)
        advanceUntilIdle()

        viewModel.onNearMeRequested()
        advanceUntilIdle()

        val error = viewModel.uiState.value.nearMe as NearMeState.Error
        assertEquals(LocationUnavailableException().message, error.message)
        assertEquals(false, error.needsSettings)
        assertEquals(SampleData.venues.size, viewModel.items().size) // the list is still there
    }

    @Test
    fun `permission denied for good asks for Settings, denied once offers Try again`() = runTest(dispatcher) {
        val viewModel = viewModel()
        advanceUntilIdle()

        viewModel.onNearMePermissionDenied(canAskAgain = true)
        assertEquals(false, (viewModel.uiState.value.nearMe as NearMeState.Error).needsSettings)

        viewModel.onNearMePermissionDenied(canAskAgain = false)
        assertEquals(true, (viewModel.uiState.value.nearMe as NearMeState.Error).needsSettings)
    }

    @Test
    fun `retry after a location error can succeed`() = runTest(dispatcher) {
        val location = FakeLocationRepository().apply { error = LocationUnavailableException() }
        val viewModel = viewModel(location = location)
        advanceUntilIdle()
        viewModel.onNearMeRequested()
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.nearMe is NearMeState.Error)

        location.error = null
        viewModel.onNearMeRequested()
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.nearMe is NearMeState.Active)
    }
}
