package kz.kbtu.tableview.presentation.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kz.kbtu.tableview.di.AppContainer
import kz.kbtu.tableview.domain.repository.BookingRepository
import kz.kbtu.tableview.domain.repository.VenueRepository
import kz.kbtu.tableview.presentation.navigation.Routes

/**
 * Detail screen ViewModel. The venue id arrives through [SavedStateHandle]:
 * Navigation puts the `venueId` route argument there automatically.
 */
class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val venueRepository: VenueRepository,
    private val bookingRepository: BookingRepository,
) : ViewModel() {

    private val venueId: Int = checkNotNull(savedStateHandle[Routes.ARG_VENUE_ID]) {
        "Missing navigation argument ${Routes.ARG_VENUE_ID}"
    }

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    private var slotsJob: Job? = null

    init {
        load()
    }

    fun onRetry() = load()

    fun onDaySelected(dayOffset: Int) {
        _uiState.update { it.copy(selectedDay = dayOffset, selectedTime = null, slots = emptyList()) }
        loadSlots(dayOffset)
    }

    fun onTimeSelected(time: String) = _uiState.update { it.copy(selectedTime = time) }

    fun onGuestsChange(guests: Int) = _uiState.update {
        it.copy(guests = guests.coerceIn(DetailUiState.MIN_GUESTS, DetailUiState.MAX_GUESTS))
    }

    fun onBookClick() {
        val state = _uiState.value
        val venue = state.venue ?: return
        val time = state.selectedTime ?: return
        if (state.isBooking) return
        _uiState.update { it.copy(isBooking = true) }
        viewModelScope.launch {
            bookingRepository.createBooking(venue, state.selectedDay, time, state.guests)
            _uiState.update { it.copy(isBooking = false, bookingDone = true) }
        }
    }

    private fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val venue = venueRepository.getVenue(venueId)
                if (venue == null) {
                    _uiState.update { it.copy(isLoading = false, errorMessage = "This place no longer exists.") }
                    return@launch
                }
                val slots = venueRepository.getTimeSlots(venue, _uiState.value.selectedDay)
                _uiState.update { it.copy(isLoading = false, venue = venue, slots = slots) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message ?: "Something went wrong") }
            }
        }
    }

    private fun loadSlots(dayOffset: Int) {
        val venue = _uiState.value.venue ?: return
        slotsJob?.cancel()
        slotsJob = viewModelScope.launch {
            _uiState.update { it.copy(slotsLoading = true) }
            val slots = venueRepository.getTimeSlots(venue, dayOffset)
            _uiState.update { it.copy(slotsLoading = false, slots = slots) }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                DetailViewModel(
                    savedStateHandle = createSavedStateHandle(),
                    venueRepository = AppContainer.venueRepository,
                    bookingRepository = AppContainer.bookingRepository,
                )
            }
        }
    }
}
