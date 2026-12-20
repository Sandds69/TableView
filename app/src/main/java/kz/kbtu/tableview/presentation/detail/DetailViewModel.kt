package kz.kbtu.tableview.presentation.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kz.kbtu.tableview.data.analytics.AnalyticsHelper
import kz.kbtu.tableview.domain.repository.BookingRepository
import kz.kbtu.tableview.domain.repository.VenueRepository

/**
 * Detail screen ViewModel. It asks for everything in its constructor:
 * the repositories come from Koin, [venueId] is a parameter the screen passes
 * (`koinViewModel { parametersOf(venueId) }`, see di/AppModule.kt).
 */
class DetailViewModel(
    private val venueId: Int,
    private val venueRepository: VenueRepository,
    private val bookingRepository: BookingRepository,
    private val analyticsHelper: AnalyticsHelper,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    private var slotsJob: Job? = null
    private var bookedTablesJob: Job? = null

    init {
        load()
    }

    fun onRetry() = load()

    fun onDaySelected(dayOffset: Int) {
        _uiState.update { it.copy(selectedDay = dayOffset, selectedTime = null, slots = emptyList(), selectedTableNumber = null) }
        loadSlots(dayOffset)
        updateBookedTables()
    }

    fun onTimeSelected(time: String) {
        _uiState.update { it.copy(selectedTime = time, selectedTableNumber = null) }
        updateBookedTables()
    }

    fun onTableSelected(tableNumber: Int) {
        val state = _uiState.value
        if (tableNumber in state.bookedTableNumbers) return // Prevent double booking on already booked table
        val next = if (state.selectedTableNumber == tableNumber) null else tableNumber
        _uiState.update { it.copy(selectedTableNumber = next) }
    }

    fun onGuestsChange(guests: Int) = _uiState.update {
        it.copy(guests = guests.coerceIn(DetailUiState.MIN_GUESTS, DetailUiState.MAX_GUESTS))
    }

    fun onBookClick() {
        val state = _uiState.value
        val venue = state.venue ?: return
        val time = state.selectedTime ?: return

        // Validate floor plan & double booking prevention
        if (venue.hasFloorPlan && (state.selectedTableNumber == null || state.selectedTableNumber in state.bookedTableNumbers)) return
        if (state.isBooking) return

        _uiState.update { it.copy(isBooking = true, capacityErrorMessage = null) }
        viewModelScope.launch {
            try {
                bookingRepository.createBooking(
                    venue = venue,
                    dayOffset = state.selectedDay,
                    time = time,
                    guests = state.guests,
                    tableNumber = state.selectedTableNumber,
                )
                analyticsHelper.logBookingCreated(venue.name, state.guests)
                _uiState.update { it.copy(isBooking = false, bookingDone = true) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isBooking = false,
                        capacityErrorMessage = e.message ?: "Double-booking error: Table is already reserved.",
                    )
                }
                updateBookedTables()
            }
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
                updateBookedTables()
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

    private fun updateBookedTables() {
        val state = _uiState.value
        val selectedTime = state.selectedTime

        bookedTablesJob?.cancel()
        if (selectedTime == null) {
            _uiState.update { it.copy(bookedTableNumbers = emptySet(), selectedTableNumber = null) }
            return
        }

        bookedTablesJob = viewModelScope.launch {
            bookingRepository.getBookedTables(venueId, state.selectedDay, selectedTime)
                .collect { bookedSet ->
                    _uiState.update { current ->
                        val newSelected = if (current.selectedTableNumber in bookedSet) null else current.selectedTableNumber
                        current.copy(bookedTableNumbers = bookedSet, selectedTableNumber = newSelected)
                    }
                }
        }
    }
}
