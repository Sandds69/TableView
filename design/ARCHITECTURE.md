# TableView architecture (SIS4 + SIS5)

![Architecture](architecture.png)

## Layers and packages

| Layer | Package | What is inside | May import |
|---|---|---|---|
| presentation | `presentation/` | screens, ViewModels, theme, navigation | `domain` |
| domain | `domain/model`, `domain/repository` | model classes, repository interfaces, our own exceptions | nothing (pure Kotlin: no Retrofit, no Android) |
| data | `data/remote`, `data/repository` | Retrofit API, DTOs, repository implementations, mapper | `domain` |
| di | `di/NetworkModule.kt`, `di/AppModule.kt` | Koin modules: they create the objects and hand them out | everything |

The ViewModels only know the **interfaces** from `domain` and ask for them in their constructors. Only the Koin modules in `di/` know which implementation is used, so the data source can change without touching the screens.

## The API call, step by step (SIS5)

1. `VenueApi` (`data/remote`) is a Retrofit interface: `@GET("venues.json") suspend fun getVenues(): List<VenueDto>`.
2. `networkModule` (Koin) builds `OkHttpClient`, then Retrofit with `BuildConfig.API_BASE_URL` (set in `gradle.properties`) and Gson, then creates `VenueApi`. All three are `single`.
3. `VenueRepositoryImpl` (`data/repository`) implements `VenueRepository`: it calls `api.getVenues()`, then maps every `VenueDto` to a `Venue` with `toDomain()` (`VenueMapper.kt`).
4. If something goes wrong, `safeCall` converts the library exception into ours: `IOException` -> `NoInternetException`, `HttpException` -> `ServerException(code)`, anything else -> `UnknownDataException`. Each has a user-ready message.
5. `HomeViewModel` calls `repository.getVenues()` inside `viewModelScope.launch { try { ... } catch ... }` and sets `venuesState`.
6. `HomeScreen` does `when (state)` on `VenuesState`.

## States of the home screen

```kotlin
sealed interface VenuesState {
    data object Loading : VenuesState                       // starts here
    data class Success(val items: List<Venue>) : VenuesState
    data class Error(val message: String) : VenuesState
}
```

| State | Set by | Screen shows |
|---|---|---|
| `Loading` | `HomeUiState()` default, and at the start of every `loadVenues()` | spinner |
| `Success(items)` | `try` branch after `repository.getVenues()`; `items` are already searched, filtered, sorted | list (or "No places found" when `items` is empty) |
| `Error(message)` | `catch` branch, `message` = the exception message | message + **Retry** button -> `viewModel.onRetry()` -> `loadVenues()` |

## UiState fields

**HomeUiState**: `venuesState`, `searchQuery`, `selectedCategory`, `onlyFavourites`, `sortOrder`, `favouriteIds`

**DetailUiState**: `isLoading`, `errorMessage`, `venue`, `selectedDay`, `slots`, `slotsLoading`, `selectedTime`, `guests`, `isBooking`, `bookingDone`

**BookingsUiState**: `bookings`

## Events

- Home: `onSearchChange`, `onCategorySelected`, `onFavouritesFilterToggle`, `onSortToggle`, `onFavouriteClick`, `onResetFilters`, `onRetry`
- Detail: `onDaySelected`, `onTimeSelected`, `onGuestsChange`, `onBookClick`, `onRetry`
- Bookings: `onCancelClick`

## Trace one click: pressing Retry on the error screen

1. The user taps the **Retry** button in `StateMessage` (`presentation/components/StateMessage.kt`).
2. It calls `onAction`, which `HomeScreen` set to its `onRetry` parameter; `HomeRoute` gave it `viewModel::onRetry`.
3. `HomeViewModel.onRetry()` calls `loadVenues()`: cancels the old job, sets `venuesState = Loading` (the screen shows the spinner).
4. `repository.getVenues()` -> `VenueRepositoryImpl` -> `VenueApi.getVenues()` -> HTTPS request.
5. Internet is back: `Success(items)`, the screen shows the list. Still offline: `IOException` -> `NoInternetException` -> `catch` -> `Error(message)`, the screen shows the message and Retry again. The app does not crash.

Events go **up** (button -> screen -> route -> ViewModel). State comes **down** (ViewModel -> route -> screen).

## What lives where (rotation rule)

- In the ViewModel (survives rotation): loaded data, search text, category, sort order, favourites, selected day/time/guests.
- In `remember` (visual only): whether the venue description on the detail screen is expanded.

## Near me: permission -> location -> distances

| Step | Where |
|---|---|
| Manifest declares `ACCESS_COARSE_LOCATION` | `AndroidManifest.xml` |
| Check / ask for the permission (Android UI work) | `HomeRoute` (`rememberLauncherForActivityResult`, `PermissionUtils.kt`) |
| Granted -> `onNearMeRequested()`, denied -> `onNearMePermissionDenied(canAskAgain)` | `HomeViewModel` |
| Get one position (Fused Location, 10 s timeout) | `LocationRepositoryImpl` behind the `LocationRepository` interface |
| Distance (haversine) and nearest-first sort | `UserLocation.distanceKmTo()` (domain) and `HomeViewModel.withFilters()` |
| Draw "1.2 km away", banner on errors | `VenueCard`, `NearMeBanner` |

```kotlin
sealed interface NearMeState {
    data object Off                                   // default
    data object Locating                              // permission granted, waiting for GPS
    data class Active(location, distancesKm)          // distances ready, list sorted nearest first
    data class Error(message, needsSettings)          // denied / GPS off / timeout
}
```

Errors are our own exceptions (`LocationPermissionException`, `LocationUnavailableException`), so no layer above `data` imports Google Play services.
