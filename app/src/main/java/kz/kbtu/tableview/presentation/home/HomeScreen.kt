package kz.kbtu.tableview.presentation.home

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kz.kbtu.tableview.domain.model.UserLocation
import kz.kbtu.tableview.domain.model.Venue
import kz.kbtu.tableview.domain.model.VenueCategory
import kz.kbtu.tableview.presentation.components.LoadingIndicator
import kz.kbtu.tableview.presentation.components.NearMeBanner
import kz.kbtu.tableview.presentation.components.SectionHeader
import kz.kbtu.tableview.presentation.components.StateMessage
import kz.kbtu.tableview.presentation.components.TableViewTopBar
import kz.kbtu.tableview.presentation.components.VenueCard
import kz.kbtu.tableview.presentation.preview.LightDarkPreviews
import kz.kbtu.tableview.presentation.preview.SampleData
import kz.kbtu.tableview.presentation.theme.Spacing
import kz.kbtu.tableview.presentation.theme.TableViewTheme
import kz.kbtu.tableview.presentation.util.LOCATION_PERMISSION
import kz.kbtu.tableview.presentation.util.findActivity
import kz.kbtu.tableview.presentation.util.hasLocationPermission
import kz.kbtu.tableview.presentation.util.openAppSettings
import org.koin.androidx.compose.koinViewModel

/**
 * Route = the only place that knows the ViewModel (and the Android permission dialog).
 * It collects the state and hands plain values + lambdas to the stateless [HomeScreen].
 */
@Composable
fun HomeRoute(
    onVenueClick: (Int) -> Unit,
    onBookingsClick: () -> Unit,
    onSignOutClick: () -> Unit = {},
    viewModel: HomeViewModel = koinViewModel(),
    analytics: kz.kbtu.tableview.data.analytics.AnalyticsHelper = org.koin.compose.koinInject(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    androidx.compose.runtime.LaunchedEffect(Unit) {
        analytics.logScreenView("HomeScreen")
    }

    // The system permission dialog. Its result goes straight to the ViewModel.
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            viewModel.onNearMeRequested()
        } else {
            // After "Don't allow" twice the system stops asking: then only Settings can help.
            val activity = context.findActivity()
            val canAskAgain = activity != null &&
                ActivityCompat.shouldShowRequestPermissionRationale(activity, LOCATION_PERMISSION)
            viewModel.onNearMePermissionDenied(canAskAgain)
        }
    }

    HomeScreen(
        uiState = uiState,
        onSearchChange = viewModel::onSearchChange,
        onCategorySelected = viewModel::onCategorySelected,
        onFavouritesFilterToggle = viewModel::onFavouritesFilterToggle,
        onSortToggle = viewModel::onSortToggle,
        onFavouriteClick = { venueId ->
            val isFav = venueId in uiState.favouriteIds
            analytics.logFavouriteToggled(venueId, !isFav)
            viewModel.onFavouriteClick(venueId)
        },
        onResetFilters = viewModel::onResetFilters,
        onRetry = viewModel::onRetry,
        onNearMeClick = {
            when {
                uiState.nearMe is NearMeState.Active -> viewModel.onNearMeOff() // chip tapped again
                context.hasLocationPermission() -> viewModel.onNearMeRequested()
                else -> permissionLauncher.launch(LOCATION_PERMISSION)
            }
        },
        onNearMeDismiss = viewModel::onNearMeOff,
        onOpenSettings = { context.openAppSettings() },
        onVenueClick = onVenueClick,
        onBookingsClick = onBookingsClick,
        onSignOutClick = onSignOutClick,
    )
}

/** Stateless: draws [uiState] and reports user actions through lambdas. No ViewModel here. */
@Composable
fun HomeScreen(
    uiState: HomeUiState,
    modifier: Modifier = Modifier,
    onSearchChange: (String) -> Unit = {},
    onCategorySelected: (VenueCategory?) -> Unit = {},
    onFavouritesFilterToggle: () -> Unit = {},
    onSortToggle: () -> Unit = {},
    onFavouriteClick: (Int) -> Unit = {},
    onResetFilters: () -> Unit = {},
    onRetry: () -> Unit = {},
    onNearMeClick: () -> Unit = {},
    onNearMeDismiss: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onVenueClick: (Int) -> Unit = {},
    onBookingsClick: () -> Unit = {},
    onSignOutClick: () -> Unit = {},
) {
    var showSignOutDialog by remember { mutableStateOf(false) }

    if (showSignOutDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutDialog = false },
            title = { Text("Sign Out") },
            text = { Text("Are you sure you want to sign out?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSignOutDialog = false
                        onSignOutClick()
                    },
                ) {
                    Text("Sign Out", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TableViewTopBar(
                title = "TableView",
                actions = {
                    IconButton(onClick = onBookingsClick) {
                        Icon(Icons.Filled.DateRange, contentDescription = "My bookings")
                    }
                    IconButton(onClick = { showSignOutDialog = true }) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Sign out")
                    }
                },
            )
        },
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            when (val state = uiState.venuesState) {
                // Loading -> spinner
                VenuesState.Loading -> LoadingIndicator()

                // Success -> the list
                is VenuesState.Success -> HomeContent(
                    uiState = uiState,
                    venues = state.items,
                    onSearchChange = onSearchChange,
                    onCategorySelected = onCategorySelected,
                    onFavouritesFilterToggle = onFavouritesFilterToggle,
                    onSortToggle = onSortToggle,
                    onFavouriteClick = onFavouriteClick,
                    onResetFilters = onResetFilters,
                    onNearMeClick = onNearMeClick,
                    onNearMeDismiss = onNearMeDismiss,
                    onOpenSettings = onOpenSettings,
                    onVenueClick = onVenueClick,
                )

                // Error -> the message and a Retry button
                is VenuesState.Error -> StateMessage(
                    icon = Icons.Filled.Warning,
                    title = "Can't load places",
                    message = state.message,
                    actionLabel = "Retry",
                    onAction = onRetry,
                )
            }
        }
    }
}

@Composable
private fun HomeContent(
    uiState: HomeUiState,
    venues: List<Venue>,
    onSearchChange: (String) -> Unit,
    onCategorySelected: (VenueCategory?) -> Unit,
    onFavouritesFilterToggle: () -> Unit,
    onSortToggle: () -> Unit,
    onFavouriteClick: (Int) -> Unit,
    onResetFilters: () -> Unit,
    onNearMeClick: () -> Unit,
    onNearMeDismiss: () -> Unit,
    onOpenSettings: () -> Unit,
    onVenueClick: (Int) -> Unit,
) {
    val nearMe = uiState.nearMe
    val nearMeActive = nearMe is NearMeState.Active

    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = onSearchChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.md, vertical = Spacing.sm),
            placeholder = { Text("Search by name, street or tag") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            trailingIcon = {
                if (uiState.searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchChange("") }) {
                        Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                    }
                }
            },
            singleLine = true,
            shape = MaterialTheme.shapes.large,
        )

        // Row 1: Action filters [Near Me] and [Favorites]
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.md, vertical = Spacing.xs),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            FilterChip(
                selected = nearMeActive || nearMe is NearMeState.Locating,
                onClick = onNearMeClick,
                label = { Text(if (nearMe is NearMeState.Locating) "Locating…" else "Near me") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        modifier = Modifier.size(FilterChipDefaults.IconSize),
                    )
                },
            )
            FilterChip(
                selected = uiState.onlyFavourites,
                onClick = onFavouritesFilterToggle,
                label = { Text("Favorites") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Favorite,
                        contentDescription = null,
                        modifier = Modifier.size(FilterChipDefaults.IconSize),
                    )
                },
            )
        }

        // Row 2: Category filters [All] [Restaurants] [Billiards]
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.md, vertical = Spacing.xs),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            FilterChip(
                selected = uiState.selectedCategory == null,
                onClick = { onCategorySelected(null) },
                label = { Text("All") },
            )
            VenueCategory.entries.forEach { category ->
                FilterChip(
                    selected = uiState.selectedCategory == category,
                    onClick = { onCategorySelected(category) },
                    label = { Text(category.label) },
                )
            }
        }

        // Near me went wrong (permission denied, GPS off, timeout): say it, offer one way out.
        if (nearMe is NearMeState.Error) {
            NearMeBanner(
                message = nearMe.message,
                actionLabel = if (nearMe.needsSettings) "Settings" else "Try again",
                onAction = if (nearMe.needsSettings) onOpenSettings else onNearMeClick,
                onDismiss = onNearMeDismiss,
                modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.xs),
            )
        }

        SectionHeader(
            title = "${venues.size} places",
            modifier = Modifier.padding(horizontal = Spacing.md),
            trailing = {
                // With "Near me" on the list is always nearest-first, so the sort button is off.
                TextButton(onClick = onSortToggle, enabled = !nearMeActive) {
                    Text(if (nearMeActive) "Nearest first" else "Sort: ${uiState.sortOrder.label}")
                }
            },
        )

        if (venues.isEmpty()) {
            // Loaded fine, but nothing matches the search / filters
            StateMessage(
                icon = Icons.Filled.Search,
                title = "No places found",
                message = "Nothing matches your search and filters. Try something else or reset them.",
                modifier = Modifier.weight(1f),
                actionLabel = "Reset filters",
                onAction = onResetFilters,
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(Spacing.md),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                items(items = venues, key = { it.id }) { venue ->
                    VenueCard(
                        venue = venue,
                        isFavourite = venue.id in uiState.favouriteIds,
                        onClick = { onVenueClick(venue.id) },
                        onFavouriteClick = { onFavouriteClick(venue.id) },
                        distanceKm = (nearMe as? NearMeState.Active)?.distancesKm?.get(venue.id),
                    )
                }
            }
        }
    }
}

// ---- Previews: one per state, fake UiState objects, no ViewModel and no network ---------

@LightDarkPreviews
@Composable
private fun HomeSuccessPreview() {
    TableViewTheme {
        HomeScreen(
            uiState = HomeUiState(
                venuesState = VenuesState.Success(SampleData.venues),
                favouriteIds = setOf(1, 7),
            ),
        )
    }
}

@LightDarkPreviews
@Composable
private fun HomeNearMePreview() {
    TableViewTheme {
        val me = UserLocation(43.2420, 76.9040)
        val venues = SampleData.venues.sortedBy { me.distanceKmTo(it) }
        HomeScreen(
            uiState = HomeUiState(
                venuesState = VenuesState.Success(venues),
                nearMe = NearMeState.Active(me, SampleData.venues.associate { it.id to me.distanceKmTo(it) }),
            ),
        )
    }
}

@LightDarkPreviews
@Composable
private fun HomeNearMeErrorPreview() {
    TableViewTheme {
        HomeScreen(
            uiState = HomeUiState(
                venuesState = VenuesState.Success(SampleData.venues),
                nearMe = NearMeState.Error(
                    message = "Location permission is off, so we can't show places near you.",
                    needsSettings = true,
                ),
            ),
        )
    }
}

@LightDarkPreviews
@Composable
private fun HomeLoadingPreview() {
    TableViewTheme { HomeScreen(uiState = HomeUiState(venuesState = VenuesState.Loading)) }
}

@LightDarkPreviews
@Composable
private fun HomeEmptyPreview() {
    TableViewTheme {
        HomeScreen(
            uiState = HomeUiState(
                venuesState = VenuesState.Success(emptyList()),
                searchQuery = "sushi",
            ),
        )
    }
}

@LightDarkPreviews
@Composable
private fun HomeErrorPreview() {
    TableViewTheme {
        HomeScreen(
            uiState = HomeUiState(
                venuesState = VenuesState.Error(
                    "No internet connection. Check Wi-Fi or mobile data and press Retry.",
                ),
            ),
        )
    }
}
