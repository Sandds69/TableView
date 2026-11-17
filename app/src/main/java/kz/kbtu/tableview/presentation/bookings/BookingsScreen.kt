package kz.kbtu.tableview.presentation.bookings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kz.kbtu.tableview.domain.model.Booking
import kz.kbtu.tableview.domain.model.VenueCategory
import kz.kbtu.tableview.presentation.components.BookingCard
import kz.kbtu.tableview.presentation.components.StateMessage
import kz.kbtu.tableview.presentation.components.TableViewTopBar
import kz.kbtu.tableview.presentation.preview.LightDarkPreviews
import kz.kbtu.tableview.presentation.theme.Spacing
import kz.kbtu.tableview.presentation.theme.TableViewTheme

@Composable
fun BookingsRoute(
    onBack: () -> Unit,
    viewModel: BookingsViewModel = viewModel(factory = BookingsViewModel.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    BookingsScreen(
        uiState = uiState,
        onBack = onBack,
        onCancelClick = viewModel::onCancelClick,
    )
}

@Composable
fun BookingsScreen(
    uiState: BookingsUiState,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
    onCancelClick: (Long) -> Unit = {},
) {
    Scaffold(
        modifier = modifier,
        topBar = { TableViewTopBar(title = "My bookings", onBack = onBack) },
    ) { innerPadding ->
        if (uiState.isEmpty) {
            StateMessage(
                icon = Icons.Filled.DateRange,
                title = "No bookings yet",
                message = "Pick a place you like and reserve your first table.",
                modifier = Modifier.padding(innerPadding),
                actionLabel = "Browse places",
                onAction = onBack,
            )
        } else {
            LazyColumn(
                modifier = Modifier.padding(innerPadding),
                contentPadding = PaddingValues(Spacing.md),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                items(items = uiState.bookings, key = { it.id }) { booking ->
                    BookingCard(
                        booking = booking,
                        onCancelClick = { onCancelClick(booking.id) },
                    )
                }
            }
        }
    }
}

@LightDarkPreviews
@Composable
private fun BookingsContentPreview() {
    TableViewTheme {
        BookingsScreen(
            uiState = BookingsUiState(
                bookings = listOf(
                    Booking(1, 7, "Green Cue Billiards", VenueCategory.BILLIARDS, 0, "19:00", 4),
                    Booking(2, 4, "Zhetysu Steakhouse", VenueCategory.RESTAURANT, 2, "20:00", 2),
                ),
            ),
        )
    }
}

@LightDarkPreviews
@Composable
private fun BookingsEmptyPreview() {
    TableViewTheme { BookingsScreen(uiState = BookingsUiState()) }
}
