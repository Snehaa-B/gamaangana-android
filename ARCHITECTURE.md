# Android Architecture — Grama-Angana

## Pattern: MVVM (Model-View-ViewModel)

```
Fragment (View)
    |
    | observes LiveData
    v
ViewModel
    |
    | calls suspend functions
    v
Repository
    |
    | wraps Retrofit calls in Result<T>
    v
ApiService (Retrofit)
    |
    | HTTP request with Firebase token
    v
Backend API
```

## Why MVVM?

- Fragment is destroyed on rotation — ViewModel survives configuration changes.
- LiveData is lifecycle-aware — no memory leaks, no NPEs from observing after fragment is gone.
- Repository is a single source of truth — if you add local caching later, only the Repository changes.

## Authentication Flow

```
1. User enters email + password
2. Firebase signInWithEmailAndPassword()
3. Firebase returns FirebaseUser
4. getIdToken() returns a short-lived JWT (~1 hour)
5. Android sends: Authorization: Bearer <token>
6. Backend: admin.auth().verifyIdToken(token)
7. Backend gets Firebase UID + email from decoded token
8. Backend looks up user in PostgreSQL by email
9. Returns user data + protected resources
```

Tokens are fetched fresh before each API call in the Repositories.

## Navigation

Navigation Component is used with a single-activity architecture.

- `MainActivity` hosts the `NavHostFragment`
- `BottomNavigationView` IDs match Fragment IDs in `nav_graph.xml`
- Navigation Component handles back stack automatically
- Arguments are passed via `Bundle` (e.g. `hallId` from Home to Booking)

## Booking Flow

```
HomeFragment
  User taps "Book Now" on a hall
        |
        | navigate with hallId argument
        v
BookingFragment
  User selects date (DatePickerDialog)
  User enters purpose
  Taps "Submit Booking"
        |
        | BookingViewModel.createBooking()
        v
BookingRepository
  Gets fresh Firebase token
  POST /api/bookings
        |
        v
Backend creates Booking (status: PENDING)
Admin reviews in Supabase or future admin screen
Admin PATCH /api/bookings/:id/status { status: "APPROVED" }
Backend creates Event automatically
```

## Error Handling

- Repository wraps all Retrofit calls in `Result<T>`
- ViewModel exposes `_error: MutableLiveData<String?>`
- Fragment observes error and shows a Toast
- After showing, fragment calls `viewModel.clearError()` to reset

## Key Libraries

| Library | Version | Purpose |
|---|---|---|
| Retrofit2 | 2.11.0 | HTTP client |
| OkHttp3 | 4.12.0 | HTTP engine + logging |
| Gson | 2.10.1 | JSON parsing |
| Firebase Auth | BOM 33.1.0 | Authentication |
| ViewModel | 2.8.2 | Lifecycle-aware state |
| LiveData | 2.8.2 | Observable data |
| Navigation | 2.7.7 | Fragment navigation |
| Coroutines | 1.8.1 | Async operations |
| Glide | 4.16.0 | Image loading |
| Material | 1.12.0 | UI components |

## View Binding

View Binding is enabled in `build.gradle.kts`:

```kotlin
buildFeatures {
    viewBinding = true
}
```

Every layout file gets a generated binding class. Binding is nulled in `onDestroyView()` to prevent memory leaks:

```kotlin
override fun onDestroyView() {
    super.onDestroyView()
    _binding = null
}
```
