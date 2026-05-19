# Android — Grama-Angana App

Kotlin Android app for the Grama-Angana community platform.

## Prerequisites

- Android Studio Hedgehog (2023.1.1) or newer
- JDK 17
- Android SDK with API 34
- A Firebase project (see `backend/FIREBASE_SETUP.md`)

## Setup

### 1. Open in Android Studio

Open the `android/` folder (not the root `gamaangana/` folder) in Android Studio.

### 2. Add google-services.json

1. Go to Firebase Console > Project Settings > Your Apps
2. Add an Android app with package name `com.gamaangana`
3. Download `google-services.json`
4. Place it at: `android/app/google-services.json`

Gradle sync will fail without this file.

### 3. Set backend URL

In `android/app/build.gradle.kts`, find:

```kotlin
buildConfigField("String", "BASE_URL", "\"http://10.0.2.2:3000/\"")
```

- `10.0.2.2` is the Android emulator alias for `localhost` on your Mac.
- For a physical device, replace with your Mac's local network IP (e.g. `192.168.1.5`).
- For production, replace with your deployed server URL.

### 4. Sync and build

Click "Sync Project with Gradle Files" in Android Studio, then run the app.

## Running the Full Stack

1. Start the backend: `cd backend && npm run dev`
2. Run the Android app on emulator or device
3. Register a new account in the app
4. Use Supabase Table Editor or Prisma Studio to manually set a user's role to `ADMIN` for testing admin features

## App Screens

| Screen | Description |
|---|---|
| Login | Firebase email/password login |
| Register | Create Firebase account + backend user record |
| Home | Hall list + communal fund card |
| Booking | Select date and purpose, submit booking request |
| Maintenance | Maintenance items with fund progress bars |
| Profile | User info, bookings link, logout |

## Package Structure

```
com.gamaangana/
  MainActivity.kt           Bottom nav host
  ui/
    auth/
      LoginActivity.kt
      RegisterActivity.kt
    home/
      HomeFragment.kt
      HallAdapter.kt
    booking/
      BookingFragment.kt
    maintenance/
      MaintenanceFragment.kt
      MaintenanceAdapter.kt
    profile/
      ProfileFragment.kt
  network/
    ApiService.kt           Retrofit interface (all endpoints)
    RetrofitClient.kt       Singleton Retrofit instance
    AuthInterceptor.kt      Auto-attaches Firebase token (optional)
  models/                   Data classes matching backend JSON
  viewmodels/               LiveData-based ViewModels
  repository/               Wraps Retrofit calls in Result<T>
```

See `ARCHITECTURE.md` for design decisions.
