package kz.kbtu.tableview.presentation.bookings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kz.kbtu.tableview.di.AppContainer
import kz.kbtu.tableview.domain.model.Booking
import kz.kbtu.tableview.domain.repository.BookingRepository

data class BookingsUiState(
    val bookings: List<Booking> = emptyList(),
) {
    val isEmpty: Boolean get() = bookings.isEmpty()
}

class BookingsViewModel(
    private val repository: BookingRepository,
) : ViewModel() {

    // The repository already exposes a StateFlow; we only map it to this screen's UiState.
    val uiState: StateFlow<BookingsUiState> = repository.bookings
        .map { BookingsUiState(bookings = it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BookingsUiState())

    fun onCancelClick(bookingId: Long) = repository.cancel(bookingId)

    companion object {
        val Factory = viewModelFactory {
            initializer { BookingsViewModel(AppContainer.bookingRepository) }
        }
    }
}
