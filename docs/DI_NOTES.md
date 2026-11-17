# SIS6 study notes: dependency injection with Koin

These notes are for understanding your own code before the demo. At the demo, answer in your own words.

## The one idea

A class should **ask** for what it needs in its constructor, not **build** it.

```kotlin
// Before (SIS5): the ViewModel built its own dependency
class HomeViewModel : ViewModel() {
    private val repository = VenueRepositoryImpl(RetrofitClient.venueApi)
}

// After: it asks, Koin provides
class HomeViewModel(
    private val repository: VenueRepository,
    private val locationRepository: LocationRepository,
) : ViewModel()
```

## Where to point at in the demo

| What | File |
|---|---|
| Koin is started | `TableViewApp.kt` (`startKoin`), registered with `android:name=".TableViewApp"` in `AndroidManifest.xml` |
| Network objects (`single`) | `di/NetworkModule.kt` |
| Repositories bound to interfaces, ViewModels | `di/AppModule.kt` |
| ViewModel asks in its constructor | `presentation/home/HomeViewModel.kt` |
| Repository asks for the API | `data/repository/VenueRepositoryImpl.kt` |
| Screen gets the ViewModel | `HomeRoute`: `viewModel: HomeViewModel = koinViewModel()` |
| Parameter example | `DetailRoute`: `koinViewModel { parametersOf(venueId) }` and `viewModel { (venueId: Int) -> ... }` in `AppModule` |
| Graph check | `KoinModulesTest.kt` |

How a `get()` chain resolves for `HomeViewModel`: `koinViewModel()` -> `viewModel { HomeViewModel(get(), get()) }` -> `VenueRepository` = `VenueRepositoryImpl(get())` -> `VenueApi` = `get<Retrofit>().create(...)` -> `Retrofit` needs `OkHttpClient` -> `OkHttpClient` is built. `LocationRepository` = `LocationRepositoryImpl(get())` where `get()` is the `Context` registered by `androidContext(this)`.

## The questions you may get (short answers to learn from)

1. **What is dependency injection, in one sentence?** A class receives the objects it needs from outside (usually through its constructor) instead of creating them itself.
2. **Why is Retrofit `single` and the ViewModel `viewModel`?** Retrofit (and OkHttp, the API) is expensive and stateless, so one shared instance for the whole app is right. A ViewModel holds the state of one screen: `viewModel { }` gives each screen its own, keeps it alive over rotation and clears it when the screen is gone. A `single` ViewModel would be shared by every screen and never cleared.
3. **`single` vs `factory`?** `single` builds the object once and returns that same instance every time; `factory` builds a new object every time it is asked.
4. **Why does the ViewModel depend on the interface, not `VenueRepositoryImpl`?** So the ViewModel does not care where data comes from: tests can pass a fake repository (see `HomeViewModelTest`), and the real source can change without touching the ViewModel. Koin binds the interface to the implementation in one line.
5. **What if you forget `androidContext(this)`?** Koin has no `Context`, so anything that asks for one (here `LocationRepositoryImpl`) fails at runtime with "No definition found for type Context".
6. **Koin resolves dependencies at runtime: downside and alternative?** A missing or wrong definition is found only when the app runs (a crash), not at compile time. Alternatives: Hilt/Dagger, which check the graph at compile time through code generation (at the cost of build time and more setup). Koin's own mitigation: the `verify()` test in this project.

## Common errors from the task sheet, mapped to this project

| Error | Cause |
|---|---|
| `KoinApplication has not been started` | `TableViewApp` missing in the manifest |
| `No definition found for type 'VenueRepository'` | registered as `single { VenueRepositoryImpl(get()) }` instead of `single<VenueRepository> { ... }` |
| `No definition found for type 'VenueApi'` | `networkModule` not listed in `modules(...)` |
| data reloads on rotation | ViewModel declared with `single`/`factory` instead of `viewModel` |
