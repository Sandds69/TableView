package kz.kbtu.tableview.presentation.detail

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kz.kbtu.tableview.domain.model.MenuItem
import kz.kbtu.tableview.domain.model.TimeSlot
import kz.kbtu.tableview.domain.model.Venue
import kz.kbtu.tableview.presentation.components.CategoryImage
import kz.kbtu.tableview.presentation.components.FloorPlanView
import kz.kbtu.tableview.presentation.components.LoadingIndicator
import kz.kbtu.tableview.presentation.components.RatingBadge
import kz.kbtu.tableview.presentation.components.SectionHeader
import kz.kbtu.tableview.presentation.components.StateMessage
import kz.kbtu.tableview.presentation.components.TableViewTopBar
import kz.kbtu.tableview.presentation.components.TagChip
import kz.kbtu.tableview.presentation.preview.LightDarkPreviews
import kz.kbtu.tableview.presentation.preview.SampleData
import kz.kbtu.tableview.presentation.theme.Sizes
import kz.kbtu.tableview.presentation.theme.Spacing
import kz.kbtu.tableview.presentation.theme.TableViewTheme
import kz.kbtu.tableview.presentation.util.dayLabel
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun DetailRoute(
    venueId: Int,
    onBack: () -> Unit,
    onBooked: () -> Unit,
    viewModel: DetailViewModel = koinViewModel { parametersOf(venueId) },
    analytics: kz.kbtu.tableview.data.analytics.AnalyticsHelper = org.koin.compose.koinInject(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        analytics.logScreenView("DetailScreen")
    }

    LaunchedEffect(uiState.bookingDone) {
        if (uiState.bookingDone) onBooked()
    }

    DetailScreen(
        uiState = uiState,
        onBack = onBack,
        onDaySelected = viewModel::onDaySelected,
        onTimeSelected = viewModel::onTimeSelected,
        onTableSelected = viewModel::onTableSelected,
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
    onTableSelected: (Int) -> Unit = {},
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
                    onTableSelected = onTableSelected,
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
    onTableSelected: (Int) -> Unit,
    onGuestsChange: (Int) -> Unit,
) {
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

        // Description with working Expand / Collapse
        Column {
            Text(
                text = venue.description,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = if (descriptionExpanded) Int.MAX_VALUE else 3,
                overflow = if (descriptionExpanded) TextOverflow.Clip else TextOverflow.Ellipsis,
                modifier = Modifier.animateContentSize(),
            )
            TextButton(onClick = { descriptionExpanded = !descriptionExpanded }) {
                Text(if (descriptionExpanded) "Show less" else "Read more")
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            items(venue.tags) { tag -> TagChip(tag) }
        }

        // About & Contact Section
        SectionHeader("About & Contact")
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        ) {
            Column(
                modifier = Modifier.padding(Spacing.md),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(Spacing.sm))
                    Text(text = venue.address, style = MaterialTheme.typography.bodyMedium)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(Spacing.sm))
                    Text(text = "Open daily from ${venue.openHour}:00 to ${venue.closeHour}:00", style = MaterialTheme.typography.bodyMedium)
                }
                if (!venue.phone.isNullOrBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Phone, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(Spacing.sm))
                        Text(text = venue.phone, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                if (!venue.email.isNullOrBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Email, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(Spacing.sm))
                        Text(text = venue.email, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Place, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(Spacing.sm))
                    Text(text = "Coordinates: ${venue.latitude}, ${venue.longitude}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // Photo Gallery Section
        SectionHeader("Photo Gallery")
        if (venue.galleryPhotos.isEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            ) {
                Row(
                    modifier = Modifier.padding(Spacing.md),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                ) {
                    Icon(Icons.Filled.PhotoLibrary, contentDescription = null)
                    Text(text = "No photos uploaded yet", style = MaterialTheme.typography.bodyMedium)
                }
            }
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                items(venue.galleryPhotos) { photoTag ->
                    Card(
                        modifier = Modifier
                            .size(width = 140.dp, height = 90.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = photoTag.replace("_", " ").uppercase(),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }
                }
            }
        }

        // Menu Section
        SectionHeader("Menu")
        if (venue.menuItems.isEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            ) {
                Row(
                    modifier = Modifier.padding(Spacing.md),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                ) {
                    Icon(Icons.Filled.RestaurantMenu, contentDescription = null)
                    Text(text = "Menu is not available yet", style = MaterialTheme.typography.bodyMedium)
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                venue.menuItems.forEach { menuItem ->
                    MenuItemCard(menuItem = menuItem)
                }
            }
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

        FloorPlanView(
            hasFloorPlan = venue.hasFloorPlan,
            guests = uiState.guests,
            selectedTableNumber = uiState.selectedTableNumber,
            bookedTableNumbers = uiState.bookedTableNumbers,
            onTableSelected = onTableSelected,
        )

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
private fun MenuItemCard(menuItem: MenuItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Row(
            modifier = Modifier.padding(Spacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = menuItem.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "₸${menuItem.price}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(modifier = Modifier.height(Spacing.xs))
                Text(
                    text = menuItem.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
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
            val venue = uiState.venue
            when {
                uiState.isBooking -> CircularProgressIndicator(
                    modifier = Modifier.size(Sizes.iconSmall * 1.5f),
                    color = MaterialTheme.colorScheme.onPrimary,
                )
                uiState.selectedTime == null -> Text("Choose a time slot")
                venue != null && venue.hasFloorPlan && uiState.selectedTableNumber == null -> Text("Select a table on the floor plan")
                venue != null && venue.hasFloorPlan && uiState.selectedTableNumber != null -> Text(
                    "Book Table #${uiState.selectedTableNumber} · ${dayLabel(uiState.selectedDay)} at ${uiState.selectedTime}",
                )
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
                venue = SampleData.venues[0],
                slots = previewSlots,
                selectedTime = "19:00",
                guests = 4,
            ),
        )
    }
}

@LightDarkPreviews
@Composable
private fun DetailNoFloorPlanPreview() {
    TableViewTheme {
        DetailScreen(
            uiState = DetailUiState(
                isLoading = false,
                venue = SampleData.venues[1],
                slots = previewSlots,
                selectedTime = "19:00",
                guests = 2,
            ),
        )
    }
}
