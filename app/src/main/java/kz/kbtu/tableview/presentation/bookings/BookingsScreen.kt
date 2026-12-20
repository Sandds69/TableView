package kz.kbtu.tableview.presentation.bookings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kz.kbtu.tableview.data.analytics.AnalyticsHelper
import kz.kbtu.tableview.domain.model.Booking
import kz.kbtu.tableview.domain.model.VenueCategory
import kz.kbtu.tableview.presentation.components.BookingCard
import kz.kbtu.tableview.presentation.components.StateMessage
import kz.kbtu.tableview.presentation.components.TableViewTopBar
import kz.kbtu.tableview.presentation.preview.LightDarkPreviews
import kz.kbtu.tableview.presentation.theme.Spacing
import kz.kbtu.tableview.presentation.theme.TableViewTheme
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

@Composable
fun BookingsRoute(
    onBack: () -> Unit,
    viewModel: BookingsViewModel = koinViewModel(),
    analytics: AnalyticsHelper = koinInject(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        analytics.logScreenView("BookingsScreen")
    }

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
    onCancelClick: (String) -> Unit = {},
) {
    var bookingToCancel by remember { mutableStateOf<Booking?>(null) }

    if (bookingToCancel != null) {
        val booking = bookingToCancel!!
        AlertDialog(
            onDismissRequest = { bookingToCancel = null },
            title = { Text("Cancel Booking") },
            text = { Text("Are you sure you want to cancel your booking at ${booking.venueName}?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        val id = booking.id
                        bookingToCancel = null
                        onCancelClick(id)
                    },
                ) {
                    Text("Cancel Booking", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { bookingToCancel = null }) {
                    Text("Keep Booking")
                }
            },
        )
    }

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
                        onCancelClick = { bookingToCancel = booking },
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
                    Booking(id = "1", venueId = 7, venueName = "Green Cue Billiards", categoryName = VenueCategory.BILLIARDS.name, dayOffset = 0, time = "19:00", guests = 4),
                    Booking(id = "2", venueId = 4, venueName = "Zhetysu Steakhouse", categoryName = VenueCategory.RESTAURANT.name, dayOffset = 2, time = "20:00", guests = 2),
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
