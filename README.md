# TableView 🍽️🎱

**TableView** is a modern Android application built with **Kotlin** and **Jetpack Compose** (Material 3) for online restaurant and billiard hall table reservations. It features an interactive 2D floor plan layout, multi-floor map navigation with full-screen zoomable viewers, table capacity enforcement, real-time Cloud Firestore synchronization with atomic double-booking prevention, venue photo galleries, and food menus.

---

## 🚀 Key Features

### 1. Interactive 2D Floor Plan & Table Selection
* **Visual Table Selection:** 2D interactive table layout with 8 bookable tables (T1–T8) with capacity indicators.
* **Color-Coded Table Statuses:**
  - 🟢 **Available (Green):** Free to reserve.
  - 🟡 **Selected (Yellow):** Currently picked by the user.
  - 🔴 **Booked (Red):** Reserved by a user on the selected date and time slot. Selection is disabled.
  - ⚪ **Incompatible (Gray):** Seat capacity is less than the current guest count (`Max X`).
* **Non-Floor Plan Venues:** Displays a clear info banner (`"Venue floor plan has not been uploaded"`) for places without floor maps.

### 2. Multi-Floor Plans & Full-Screen Zoom Viewer
* **Multiple Floors Support:** Easily switch between floors (`Floor 1`, `Floor 2`) using floor tabs.
* **Static Image Preview:** Displays clean floor maps with `FIT_CENTER` aspect ratio.
* **Full-Screen Viewer:** Tap any floor map to launch a full-screen viewer supporting:
  - Pinch-to-zoom (1x to 4x) & panning gesture.
  - Double-tap quick zoom.
  - Close button (**X**) & native Android Back Button support.

### 3. Table Capacity Enforcement
* **Automatic Capacity Checks:** Disables tables whose seat count is smaller than the requested guest count (`guests > table.seats`).
* **Warning Banners:** Shows clear notices (`"This table supports a maximum of X guests."`) when table capacity is exceeded.
* **Double Validation:** Enforces capacity limits both in the UI and atomically before saving in the ViewModel/Repository.

### 4. Real-time Firebase Firestore & Double-Booking Prevention
* **Shared Table Availability:** Real-time synchronization across ALL connected users via the shared `venueBookings` Firestore collection.
* **Atomic `runTransaction`:** Uses Firestore transactions to guarantee that concurrent booking attempts for the same table, date, and time slot cannot both succeed.
* **Calendar Date Storage:** Stores permanent calendar dates (`YYYY-MM-DD`) in Firestore.
* **Owner Cancellations:** Cancelling a booking immediately releases the table slot for all users in real time.

### 5. My Bookings & Account Privacy
* **Authenticated Isolation:** User reservations are stored under `users/{uid}/bookings`.
* **Private Views:** *My Bookings* displays ONLY the currently authenticated user's reservations.
* **State Reset:** Switching accounts or logging out automatically clears user-specific state.

### 6. Venue Details, Menu & Photo Gallery
* **Expandable Description:** "Read More" expands full descriptions, and "Show Less" collapses them smoothly.
* **About & Contact:** Comprehensive information including address, daily operating hours, phone number, email, and location coordinates.
* **Photo Gallery:** Visual gallery of venue interiors and dining areas.
* **Categorized Menu:** Displays dishes with names, descriptions, prices in KZT (`₸`), and category badges. Displays `"Menu is not available yet"` for venues without a published menu.

### 7. Search, Filters, Favourites & Near Me GPS
* **Search & Filters:** Search by name, street, or tags; filter by category (*All*, *Restaurants*, *Billiards*); sort by name or rating.
* **Live Favourites:** Saved to Cloud Firestore (`users/{uid}/favourites`).
* **Near Me (GPS):** Uses `ACCESS_COARSE_LOCATION` and Fused Location Provider to calculate distances ("1.2 km away") and sort nearest first.

---

## 🛠 Tech Stack & Architecture

* **Language & UI:** Kotlin 2.0, Jetpack Compose, Material 3 Design System.
* **Architecture:** Clean Architecture (`domain`, `data`, `presentation`).
* **Dependency Injection:** Koin 4.0 (`networkModule`, `firebaseModule`, `appModule`) with automated Koin graph verification test (`KoinModulesTest`).
* **Backend & Cloud:** Firebase BoM 33.7 (Firebase Auth, Cloud Firestore, Firebase Analytics).
* **Networking & Async:** Retrofit 2, OkHttp 4, Kotlin Coroutines, StateFlow, Flow.
* **Location:** Google Play Services Location (Fused Location Provider).

```
┌─────────────────────────────────────────────────────────┐
│                   Presentation Layer                    │
│      Jetpack Compose UI  •  ViewModels  •  StateFlow    │
└────────────────────────────┬────────────────────────────┘
                             │
┌────────────────────────────▼────────────────────────────┐
│                      Domain Layer                       │
│    Entities (Venue, Booking)  •  Repository Interfaces   │
└────────────────────────────┬────────────────────────────┘
                             │
┌────────────────────────────▼────────────────────────────┐
│                       Data Layer                        │
│   Retrofit API  •  Firebase Auth  •  Cloud Firestore    │
└─────────────────────────────────────────────────────────┘
```

---

## 📂 Project Structure

```
TableView/
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   └── java/kz/kbtu/tableview/
│       │       ├── MainActivity.kt              Single Activity & navigation
│       │       ├── TableViewApp.kt              Application class (Koin initialization)
│       │       ├── di/                          Koin DI Modules
│       │       │   ├── NetworkModule.kt         Retrofit & OkHttp definitions
│       │       │   ├── FirebaseModule.kt        Firebase Auth & Firestore definitions
│       │       │   └── AppModule.kt            Repository bindings & ViewModels
│       │       ├── domain/
│       │       │   ├── model/                   Models.kt (Venue, Booking, MenuItem)
│       │       │   └── repository/              Repository Interfaces
│       │       ├── data/
│       │       │   ├── location/                LocationRepositoryImpl (Fused Location)
│       │       │   ├── remote/                  VenueApi & DTOs
│       │       │   └── repository/              Firestore & Venue Repositories
│       │       └── presentation/
│       │           ├── navigation/              Compose Navigation & Routes
│       │           ├── theme/                   Color, Type, Spacing, MaterialTheme
│       │           ├── components/              FloorPlanView, FloorImages, BookingCard, ...
│       │           ├── home/                    HomeScreen & HomeViewModel
│       │           ├── detail/                  DetailScreen & DetailViewModel
│       │           ├── bookings/                BookingsScreen & BookingsViewModel
│       │           ├── auth/                    LoginScreen & LoginViewModel
│       │           └── util/                    DateLabels, DistanceFormat
│       └── test/java/kz/kbtu/tableview/         Unit Tests & Koin Graph Verification
├── api/
│   └── venues.json                              Venues API endpoint data
├── design/                                      Sketches, flowchart & architecture docs
├── docs/                                        Study notes (DI_NOTES.md)
├── firestore.rules                              Cloud Firestore Security Rules
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

---

## 🔒 Cloud Firestore Security Rules

Ensure the following rules are published in the **Firebase Console -> Firestore Database -> Rules**:

```rules
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    // User's private bookings & favourites: read and write restricted to owner
    match /users/{userId}/{document=**} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
    }
    
    // Shared table availability: read and create for authenticated users; delete for booking owner
    match /venueBookings/{bookingId} {
      allow read, create: if request.auth != null;
      allow delete: if request.auth != null && request.auth.uid == resource.data.userId;
    }
  }
}
```

---

## 🧪 Build and Testing

1. **Gradle Build:**
   ```bash
   ./gradlew assembleDebug
   ```
2. **Run Unit Tests:**
   ```bash
   ./gradlew testDebugUnitTest
   ```
   *All 25 unit tests verify repository logic, ViewModels, and DI graph definitions.*
