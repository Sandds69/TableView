package kz.kbtu.tableview.presentation.detail

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kz.kbtu.tableview.presentation.preview.SampleData
import kz.kbtu.tableview.domain.model.TimeSlot
import kz.kbtu.tableview.domain.model.Venue
import kz.kbtu.tableview.presentation.components.CategoryImage
import kz.kbtu.tableview.presentation.components.LoadingIndicator
import kz.kbtu.tableview.presentation.components.RatingBadge
import kz.kbtu.tableview.presentation.components.SectionHeader
import kz.kbtu.tableview.presentation.components.StateMessage
import kz.kbtu.tableview.presentation.components.TableViewTopBar
import kz.kbtu.tableview.presentation.components.TagChip
import kz.kbtu.tableview.presentation.preview.LightDarkPreviews
import kz.kbtu.tableview.presentation.theme.Sizes
import kz.kbtu.tableview.presentation.theme.Spacing
import kz.kbtu.tableview.presentation.theme.TableViewTheme
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf
import kz.kbtu.tableview.presentation.util.dayLabel

@Composable
fun DetailRoute(
    venueId: Int,
    onBack: () -> Unit,
    onBooked: () -> Unit,
    // Koin builds the ViewModel and passes venueId to the `viewModel { (venueId: Int) -> ... }` definition.
    viewModel: DetailViewModel = koinViewModel { parametersOf(venueId) },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // One-shot navigation once the booking was saved.
    LaunchedEffect(uiState.bookingDone) {
        if (uiState.bookingDone) onBooked()
    }

    DetailScreen(
        uiState = uiState,
        onBack = onBack,
        onDaySelected = viewModel::onDaySelected,
        onTimeSelected = viewModel::onTimeSelected,
        onGuestsChange = viewModel::onGuestsChange,
        onBookClick = viewModel::onBookClick,
        onRetry = viewModel::onRetry,
    )
}

@Composable
fun DetailScreen(
    uiState: DetailUiState,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
    onDaySelected: (Int) -> Unit = {},
    onTimeSelected: (String) -> Unit = {},
    onGuestsChange: (Int) -> Unit = {},
    onBookClick: () -> Unit = {},
    onRetry: () -> Unit = {},
) {
    val venue = uiState.venue
    Scaffold(
        modifier = modifier,
        topBar = { TableViewTopBar(title = venue?.name ?: "Details", onBack = onBack) },
        bottomBar = {
            if (venue != null) {
                BookBar(uiState = uiState, onBookClick = onBookClick)
            }
        },
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            val errorMessage = uiState.errorMessage
            when {
                uiState.isLoading -> LoadingIndicator()
                errorMessage != null && venue == null -> StateMessage(
                    icon = Icons.Filled.Warning,
                    title = "Can't load this place",
                    message = errorMessage,
                    actionLabel = "Try again",
                    onAction = onRetry,
                )
                venue != null -> DetailContent(
                    venue = venue,
                    uiState = uiState,
                    onDaySelected = onDaySelected,
                    onTimeSelected = onTimeSelected,
                    onGuestsChange = onGuestsChange,
                )
            }
        }
    }
}

@Composable
private fun DetailContent(
    venue: Venue,
    uiState: DetailUiState,
    onDaySelected: (Int) -> Unit,
    onTimeSelected: (String) -> Unit,
    onGuestsChange: (Int) -> Unit,
) {
    // Purely visual state (is the text expanded?) -> remember is fine, no need for the ViewModel.
    var descriptionExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(Spacing.md),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        CategoryImage(venue.category, Modifier.fillMaxWidth().height(Sizes.hero))

        Text(
            text = venue.name,
            style = MaterialTheme.typography.headlineSmall,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            RatingBadge(venue.rating)
            Text(
                text = venue.priceLabel,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            Icon(
                imageVector = Icons.Filled.LocationOn,
                contentDescription = null,
                modifier = Modifier.size(Sizes.iconSmall),
                tint = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = "${venue.address} · open ${venue.openHour}:00–${venue.closeHour}:00",
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Column {
            Text(
                text = venue.description,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = if (descriptionExpanded) Int.MAX_VALUE else 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.animateContentSize(),
            )
            TextButton(onClick = { descriptionExpanded = !descriptionExpanded }) {
                Text(if (descriptionExpanded) "Show less" else "Read more")
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            items(venue.tags) { tag -> TagChip(tag) }
        }

        SectionHeader("Day")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            items(DetailUiState.dayOffsets) { offset ->
                FilterChip(
                    selected = uiState.selectedDay == offset,
                    onClick = { onDaySelected(offset) },
                    label = { Text(dayLabel(offset)) },
                )
            }
        }

        SectionHeader("Time")
        when {
            uiState.slotsLoading -> Box(
                modifier = Modifier.fillMaxWidth().heightIn(min = Sizes.touchTarget),
                contentAlignment = Alignment.Center,
            ) { CircularProgressIndicator(modifier = Modifier.size(Sizes.touchTarget / 2)) }

            uiState.slots.isEmpty() -> Text(
                text = "No tables are available on this day.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            else -> {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    items(uiState.slots, key = { it.time }) { slot ->
                        FilterChip(
                            selected = uiState.selectedTime == slot.time,
                            onClick = { onTimeSelected(slot.time) },
                            enabled = slot.available,
                            label = { Text(slot.time) },
                        )
                    }
                }
                Text(
                    text = "Greyed-out times are already booked.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        SectionHeader("Guests")
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            IconButton(
                onClick = { onGuestsChange(uiState.guests - 1) },
                enabled = uiState.guests > DetailUiState.MIN_GUESTS,
            ) {
                Icon(Icons.Filled.Remove, contentDescription = "Fewer guests")
            }
            Text(text = uiState.guests.toString(), style = MaterialTheme.typography.titleLarge)
            IconButton(
                onClick = { onGuestsChange(uiState.guests + 1) },
                enabled = uiState.guests < DetailUiState.MAX_GUESTS,
            ) {
                Icon(Icons.Filled.Add, contentDescription = "More guests")
            }
        }
    }
}

@Composable
private fun BookBar(
    uiState: DetailUiState,
    onBookClick: () -> Unit,
) {
    Surface(
        tonalElevation = Spacing.xs,
        modifier = Modifier.navigationBarsPadding(),
    ) {
        Button(
            onClick = onBookClick,
            enabled = uiState.canBook,
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.md)
                .heightIn(min = Sizes.touchTarget),
        ) {
            when {
                uiState.isBooking -> CircularProgressIndicator(
                    modifier = Modifier.size(Sizes.iconSmall * 1.5f),
                    color = MaterialTheme.colorScheme.onPrimary,
                )
                uiState.selectedTime == null -> Text("Choose a time")
                else -> Text(
                    "Book ${dayLabel(uiState.selectedDay)} at ${uiState.selectedTime} · " +
                        if (uiState.guests == 1) "1 guest" else "${uiState.guests} guests",
                )
            }
        }
    }
}

// ---- Previews ----------------------------------------------------------------------------

private val previewSlots = listOf(
    TimeSlot("17:00", true), TimeSlot("18:00", false), TimeSlot("19:00", true), TimeSlot("20:00", true),
)

@LightDarkPreviews
@Composable
private fun DetailContentPreview() {
    TableViewTheme {
        DetailScreen(
            uiState = DetailUiState(
                isLoading = false,
                venue = SampleData.venues[3],
                slots = previewSlots,
                selectedTime = "19:00",
                guests = 4,
            ),
        )
    }
}

@LightDarkPreviews
@Composable
private fun DetailLoadingPreview() {
    TableViewTheme { DetailScreen(uiState = DetailUiState(isLoading = true)) }
}

@LightDarkPreviews
@Composable
private fun DetailErrorPreview() {
    TableViewTheme {
        DetailScreen(
            uiState = DetailUiState(isLoading = false, errorMessage = "Can't reach the server. Check your connection."),
        )
    }
}
