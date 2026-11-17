package kz.kbtu.tableview.presentation.bookings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kz.kbtu.tableview.domain.model.Booking
import kz.kbtu.tableview.domain.repository.BookingRepository

data class BookingsUiState(
    val bookings: List<Booking> = emptyList(),
) {
    val isEmpty: Boolean get() = bookings.isEmpty()
}

/** Asks for the repository in its constructor; Koin provides it (see di/AppModule.kt). */
class BookingsViewModel(
    private val repository: BookingRepository,
) : ViewModel() {

    // The repository already exposes a StateFlow; we only map it to this screen's UiState.
    val uiState: StateFlow<BookingsUiState> = repository.bookings
        .map { BookingsUiState(bookings = it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BookingsUiState())

    fun onCancelClick(bookingId: Long) = repository.cancel(bookingId)
}
