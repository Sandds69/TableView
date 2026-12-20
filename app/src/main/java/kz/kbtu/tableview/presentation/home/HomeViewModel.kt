package kz.kbtu.tableview.presentation.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kz.kbtu.tableview.domain.model.LocationPermissionException
import kz.kbtu.tableview.domain.model.Venue
import kz.kbtu.tableview.domain.model.VenueCategory
import kz.kbtu.tableview.domain.repository.FavouritesRepository
import kz.kbtu.tableview.domain.repository.LocationRepository
import kz.kbtu.tableview.domain.repository.VenueRepository

/**
 * Takes events from the screen, prepares [HomeUiState]. Survives rotation.
 * Asks for its repositories in the constructor; Koin provides them (see di/AppModule.kt).
 */
class HomeViewModel(
    private val repository: VenueRepository,
    private val locationRepository: LocationRepository,
    private val favouritesRepository: FavouritesRepository,
) : ViewModel() {

    // Private: only this class may change the state. The screen sees the read-only view below.
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    /** Unfiltered list from the API; the state's list is derived from it. */
    private var allVenues: List<Venue> = emptyList()
    private var loadJob: Job? = null
    private var locationJob: Job? = null

    init {
        Log.d(TAG, "init: ViewModel created ($this)")
        loadVenues()
        observeFavourites()
    }

    private fun observeFavourites() {
        viewModelScope.launch {
            favouritesRepository.favouriteIds.collect { favourites ->
                updateFilters { it.copy(favouriteIds = favourites) }
            }
        }
    }

    // ---- Events from the screen ---------------------------------------------------------

    fun onSearchChange(query: String) = updateFilters { it.copy(searchQuery = query) }

    fun onCategorySelected(category: VenueCategory?) = updateFilters { it.copy(selectedCategory = category) }

    fun onFavouritesFilterToggle() = updateFilters { it.copy(onlyFavourites = !it.onlyFavourites) }

    fun onSortToggle() = updateFilters {
        val next = if (it.sortOrder == SortOrder.NAME) SortOrder.RATING else SortOrder.NAME
        it.copy(sortOrder = next)
    }

    fun onFavouriteClick(venueId: Int) {
        viewModelScope.launch {
            favouritesRepository.toggleFavourite(venueId)
        }
    }

    fun onResetFilters() = updateFilters {
        it.copy(searchQuery = "", selectedCategory = null, onlyFavourites = false)
    }

    /** Retry button on the Error screen: just load again. */
    fun onRetry() = loadVenues()

    // ---- "Near me" ----------------------------------------------------------------------

    /** Called by the screen AFTER the location permission is granted. */
    fun onNearMeRequested() {
        if (_uiState.value.nearMe is NearMeState.Locating) return // already waiting for a location
        locationJob?.cancel()
        _uiState.update { it.copy(nearMe = NearMeState.Locating) }
        locationJob = viewModelScope.launch {
            try {
                val location = locationRepository.getCurrentLocation()
                // updateFilters re-runs withFilters(): it computes the distances and sorts by them
                updateFilters { it.copy(nearMe = NearMeState.Active(location)) }
            } catch (e: CancellationException) {
                throw e // cancelled on purpose (e.g. user switched "Near me" off): not an error
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(nearMe = NearMeState.Error(e.message ?: "We couldn't find your location."))
                }
            }
        }
    }

    /** The user said no in the system permission dialog. */
    fun onNearMePermissionDenied(canAskAgain: Boolean) {
        locationJob?.cancel()
        _uiState.update {
            it.copy(
                nearMe = NearMeState.Error(
                    message = LocationPermissionException().message.orEmpty(),
                    needsSettings = !canAskAgain,
                ),
            )
        }
    }

    /** Switch off (chip tapped again) or dismiss the error banner. */
    fun onNearMeOff() {
        locationJob?.cancel()
        updateFilters { it.copy(nearMe = NearMeState.Off) }
    }

    // ---- Internals ----------------------------------------------------------------------

    private fun loadVenues() {
        loadJob?.cancel()
        _uiState.update { it.copy(venuesState = VenuesState.Loading) }
        loadJob = viewModelScope.launch {
            try {
                allVenues = repository.getVenues()
                _uiState.update { it.withFilters() } // sets Success(items)
            } catch (e: CancellationException) {
                throw e // the coroutine was cancelled on purpose: not an error
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(venuesState = VenuesState.Error(e.message ?: "Something went wrong"))
                }
            }
        }
    }

    private fun updateFilters(change: (HomeUiState) -> HomeUiState) {
        _uiState.update { current ->
            val changed = change(current)
            // Only re-run the filters when there is data to filter.
            if (changed.venuesState is VenuesState.Success) changed.withFilters() else changed
        }
    }

    /** All search / filter / sort business logic lives here, never inside composables. */
    private fun HomeUiState.withFilters(): HomeUiState {
        val query = searchQuery.trim()
        val filtered = allVenues
            .filter { selectedCategory == null || it.category == selectedCategory }
            .filter { !onlyFavourites || it.id in favouriteIds }
            .filter { venue ->
                query.isEmpty() ||
                    venue.name.contains(query, ignoreCase = true) ||
                    venue.address.contains(query, ignoreCase = true) ||
                    venue.tags.any { it.contains(query, ignoreCase = true) }
            }

        val near = nearMe
        if (near is NearMeState.Active) {
            // "Near me" is on: distance to every venue, nearest first (overrides the name/rating sort).
            val distances = allVenues.associate { it.id to near.location.distanceKmTo(it) }
            val sorted = filtered.sortedBy { distances.getValue(it.id) }
            return copy(
                venuesState = VenuesState.Success(sorted),
                nearMe = near.copy(distancesKm = distances),
            )
        }

        val sorted = when (sortOrder) {
            SortOrder.NAME -> filtered.sortedBy { it.name }
            SortOrder.RATING -> filtered.sortedByDescending { it.rating }
        }
        return copy(venuesState = VenuesState.Success(sorted))
    }

    override fun onCleared() {
        Log.d(TAG, "onCleared: ViewModel destroyed ($this)")
        super.onCleared()
    }

    private companion object {
        const val TAG = "HomeViewModel"
    }
}
