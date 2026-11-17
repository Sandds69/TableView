# TableView

Android app (Kotlin + Jetpack Compose) for booking a table online at a restaurant or a billiard hall: browse venues loaded from an API, see which hours are free, reserve for a group and manage your bookings. Built for the *Android Development* course (KBTU, Fall 2026): SIS1 (setup), SIS3 (Compose screens), SIS4 (MVVM), SIS5 (API + clean layers).

## Functionality

1. Load the list of 12 restaurants and billiard halls from the API (Retrofit) and show rating, price and address.
2. Search by name, street or tag.
3. Filter by category (All / Restaurants / Billiards) and by favourites only.
4. Sort by name or by rating.
5. Mark and unmark favourite venues.
6. Open a detail screen with description, tags and opening hours.
7. Choose a day (today + 4 days), see free and already-booked hourly slots, choose 1–12 guests and book a table.
8. See all bookings on "My bookings" and cancel one.
9. Loading spinner, empty state, and an error screen with a **Retry** button when the API cannot be reached; the app never crashes without internet.
10. Search, filters and favourites survive screen rotation; light and dark theme from one custom color scheme.
11. **Near me:** with the location permission the list shows how far each place is ("1.2 km away") and sorts nearest first.

Bookings are kept in memory only (closing the app clears them); a database is a later step.

## The API (SIS5)

The "server" is the file [`api/venues.json`](api/venues.json) of this repository, served over HTTPS by GitHub:

```
https://raw.githubusercontent.com/<your-github-login>/TableView/main/api/venues.json
```

**Before the first run:** push the repo to GitHub, then open `gradle.properties` and replace `YOUR_GITHUB_USERNAME` in `tableview.apiBaseUrl` with your login (the URL must end with `/`). Sync Gradle and run. Until this is done the app shows the error screen, because the placeholder URL does not exist.

### How it works (layers)

| Layer | Package | Files |
|---|---|---|
| domain | `domain/model` | `Models.kt` (`Venue`, `VenueCategory`, `TimeSlot`, `Booking`), `Errors.kt` (`NoInternetException`, `ServerException`, `UnknownDataException`) |
| domain | `domain/repository` | `VenueRepository` (`getVenues()`, `getVenue(id)`, `getTimeSlots()`), `BookingRepository`. No Retrofit, no Android. |
| data | `data/remote` | `VenueApi` (Retrofit interface), `dto/VenueDto` |
| data | `data/repository` | `VenueRepositoryImpl` (calls the API, maps `VenueDto` -> `Venue` in `VenueMapper.kt`), `InMemoryBookingRepository` |
| presentation | `presentation/home` | `HomeViewModel`, `HomeUiState` (`VenuesState`: `Loading` / `Success(items)` / `Error(message)`), `HomeScreen` (`when (state)`) |

Full explanation, diagram and "trace one click": [`design/ARCHITECTURE.md`](design/ARCHITECTURE.md).

![Architecture](design/architecture.png)

### Dependency injection (SIS6, Koin)

No class builds its own dependencies: each one *asks* for them in its constructor and Koin provides them. All the building happens in one place, the `di/` package.

| Module | Declares |
|---|---|
| `networkModule` (`di/NetworkModule.kt`) | `OkHttpClient`, `Retrofit`, `VenueApi`: each a `single` |
| `appModule` (`di/AppModule.kt`) | `single<VenueRepository>`, `single<BookingRepository>`, `single<LocationRepository>`, and `viewModel { }` for `HomeViewModel`, `BookingsViewModel`, `DetailViewModel` |

- `TableViewApp` (registered in the manifest) calls `startKoin { androidContext(...); modules(networkModule, appModule) }`.
- `VenueRepositoryImpl(api: VenueApi)` and `HomeViewModel(repository, locationRepository)` get everything through the constructor.
- Screens use `koinViewModel()`; the detail screen uses `koinViewModel { parametersOf(venueId) }` because the id is known only to the screen.
- `KoinModulesTest` runs `appModule.verify(...)`, so a missing definition fails the test instead of crashing the app.
- Study notes for the demo questions: [`docs/DI_NOTES.md`](docs/DI_NOTES.md).

### Test it (Wi-Fi off)

1. Run the app with internet: you see the spinner, then the list of venues.
2. Turn off Wi-Fi and mobile data on the emulator/phone, close and reopen the app (or restart it): you see the error message "No internet connection..." and a **Retry** button.
3. Press **Retry** while still offline: the same message, no crash.
4. Turn the internet back on and press **Retry**: the list appears.

TODO: add screenshots of the error screen and the list into `docs/screenshots/`.

## Near me (permission feature)

Permission: `ACCESS_COARSE_LOCATION` (approximate location is enough for distances), declared in `AndroidManifest.xml` and requested at runtime.

Flow: tap the **Near me** chip -> `HomeRoute` checks the permission -> if missing, the system dialog opens (`rememberLauncherForActivityResult`) -> granted: `HomeViewModel.onNearMeRequested()` -> `LocationRepository.getCurrentLocation()` (Fused Location, 10 s timeout) -> `NearMeState.Active` with distances -> list sorted nearest first. Tap the chip again to switch it off.

| What goes wrong | What the user sees |
|---|---|
| Permission denied once | banner "Location permission is off..." + **Try again** (asks again) |
| Denied twice ("Don't allow" for good) | the same banner with **Settings** (opens the app's settings page) |
| GPS is off / no fix / timeout | banner "We couldn't find your location..." + **Try again** |

The app never crashes and the venue list keeps working in all cases.

**Emulator:** the default emulator location is in California, so every distance would be about 10 000 km. Set it in *Extended controls (...) -> Location* to Almaty (43.238, 76.945). Place coordinates in `api/venues.json` are approximate and the addresses are fictional.

## Screens

Sketches with Compose containers labelled: [`design/wireframes.png`](design/wireframes.png). Screen flow: [`design/flowchart.png`](design/flowchart.png).

| Screen | Light | Dark |
|---|---|---|
| Home (list) | TODO `docs/screenshots/home_light.png` | TODO `docs/screenshots/home_dark.png` |
| Home error + Retry | TODO | TODO |
| Detail | TODO | TODO |
| My bookings | TODO | TODO |

### Sketch-to-app comparison

The app follows the sketches. Differences: a "Read more" button for the venue description, and the booking button lives in the bottom bar of the detail screen.

## Styling rules

All colors are in `presentation/theme/Color.kt`, text styles in `Type.kt`, spacing (4/8/16/24 dp) in `Spacing.kt`. Screens only use `MaterialTheme.colorScheme`, `MaterialTheme.typography` and `Spacing`. Change `primary` in `Color.kt` and the whole app changes.

## Proof: Activity is recreated, ViewModel is not (SIS4)

`MainActivity` logs `onCreate/onStart/onResume/onPause/onStop/onDestroy` and `HomeViewModel` logs `init`/`onCleared` (Logcat filter: `MainActivity|HomeViewModel`).

TODO: type a search, rotate the phone, paste your real Logcat output here:

```
(paste Logcat here)
```

TODO: explain in 3–4 sentences, in your own words, why the Activity was recreated but the ViewModel was not.

## Project structure

```
TableView/
├── .gitignore
├── build.gradle.kts              top-level build file (plugins only)
├── settings.gradle.kts
├── gradle.properties             includes tableview.apiBaseUrl (the API address)
├── gradle/
│   ├── libs.versions.toml        version catalog (Compose, Navigation, Retrofit, ...)
│   └── wrapper/gradle-wrapper.properties
├── api/
│   └── venues.json               the "server" data, served by GitHub
├── AI_USAGE.md                   how AI was used (fill the TODOs)
├── design/                       sketches, flow chart, architecture
│   ├── wireframes.png
│   ├── flowchart.png
│   ├── architecture.png
│   ├── ARCHITECTURE.md
│   └── src/*.dot                 Graphviz sources of the diagrams
├── docs/
│   ├── make_sis1_pdf.py          builds the SIS1 PDF for Teams
│   └── screenshots/              put your screenshots here
└── app/
    ├── build.gradle.kts
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml          INTERNET permission
        │   ├── res/                         drawables, themes, strings
        │   └── java/kz/kbtu/tableview/
        │       ├── MainActivity.kt          single Activity, lifecycle logs
        │       ├── TableViewApp.kt          Application class: startKoin(...)
        │       ├── di/                      Koin modules
        │       │   ├── NetworkModule.kt     OkHttpClient, Retrofit, VenueApi (all `single`)
        │       │   └── AppModule.kt         repositories bound to interfaces, ViewModels
        │       ├── domain/
        │       │   ├── model/               Models.kt, UserLocation.kt (distance), Errors.kt
        │       │   └── repository/          VenueRepository, BookingRepository, LocationRepository
        │       ├── data/
        │       │   ├── location/            LocationRepositoryImpl (Fused Location)
        │       │   ├── remote/              VenueApi, dto/VenueDto
        │       │   └── repository/          VenueRepositoryImpl, VenueMapper, InMemoryBookingRepository
        │       └── presentation/
        │           ├── navigation/          Routes + NavHost
        │           ├── theme/               Color, Type, Spacing, Theme
        │           ├── components/          reusable composables (VenueCard, BookingCard, TagChip, StateMessage, ...)
        │           ├── home/                HomeScreen, HomeUiState, HomeViewModel
        │           ├── detail/              DetailScreen, DetailUiState, DetailViewModel
        │           ├── bookings/            BookingsScreen, BookingsViewModel
        │           ├── preview/             LightDarkPreviews, SampleData (previews and tests only)
        │           └── util/                DateLabels, DistanceFormat, PermissionUtils
        └── test/java/kz/kbtu/tableview/
            ├── data/repository/VenueRepositoryImplTest.kt
            ├── di/KoinModulesTest.kt
            ├── domain/model/UserLocationTest.kt
            └── presentation/
                ├── home/HomeViewModelTest.kt
                └── util/DistanceFormatTest.kt
```

## Build and run

Requirements: Android Studio Ladybug (2024.2) or newer, JDK 17 (bundled), Android SDK 35.

1. Set your GitHub login in `gradle.properties` (see "The API" above).
2. Open the folder in Android Studio (*File -> Open*) and wait for the Gradle sync.
3. Choose an emulator (API 26+) or a USB device and press **Run**.
4. Unit tests: `./gradlew test`, or right-click a test class -> Run.
5. Previews: open a screen file in *Split* view. The home screen has previews for Loading, Success, Empty and Error, in light and dark.
