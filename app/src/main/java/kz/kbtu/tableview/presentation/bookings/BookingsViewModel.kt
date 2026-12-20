package kz.kbtu.tableview.presentation.bookings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kz.kbtu.tableview.domain.model.Booking
import kz.kbtu.tableview.domain.repository.BookingRepository

data class BookingsUiState(
    val bookings: List<Booking> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
) {
    val isEmpty: Boolean get() = bookings.isEmpty()
}

class BookingsViewModel(
    private val repository: BookingRepository,
) : ViewModel() {

    val uiState: StateFlow<BookingsUiState> = repository.bookings
        .map { BookingsUiState(bookings = it, isLoading = false) }
        .catch { e -> emit(BookingsUiState(isLoading = false, errorMessage = e.message ?: "Failed to load bookings.")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BookingsUiState(isLoading = true))

    fun onCancelClick(bookingId: String) {
        viewModelScope.launch {
            try {
                repository.cancel(bookingId)
            } catch (_: Exception) {
            }
        }
    }
}
