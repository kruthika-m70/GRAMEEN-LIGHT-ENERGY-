# Grameen-Light (Energy)

Grameen-Light is a citizen-led smart streetlight audit Android app for villages. Villagers can report faulty poles, flag lights burning during daytime, track complaint status, and help Panchayat authorities estimate energy savings.

## Tech Stack

- Kotlin
- Jetpack Compose with Material 3
- MVVM with ViewModel and StateFlow
- Room for offline-first local storage
- Firebase Firestore integration layer
- Navigation Compose
- Coroutines

## Project Structure

```text
app/src/main/java/com/grameenlight/energy/
  data/firebase/      Firestore helper code
  data/repository/    Repository, settings storage, network monitor
  data/roomdb/        Room entities, DAO, database
  model/              App domain models and enums
  navigation/         Compose routes and NavHost
  ui/screens/         Splash, dashboard, map, report, tracker, energy, settings
  ui/theme/           Material 3 color and theme setup
  viewmodel/          MVVM ViewModels
```

## Firebase Setup

The app is scaffolded so it can compile before private Firebase credentials are added.

1. Create a Firebase project.
2. Add an Android app with package name `com.grameenlight.energy`.
3. Download `google-services.json`.
4. Place it in `app/google-services.json`.
5. Uncomment `alias(libs.plugins.google.services)` in `app/build.gradle.kts`.
6. Create Firestore collections:
   - `poles`
   - `complaints`
   - `users`

Complaint documents use:

```text
complaintId
poleId
issueType
status
timestamp
description
```

## Room Offline Storage

Room stores:

- `complaints`
- `poles`

When internet is unavailable, reports are saved locally with `synced = false`. The tracker screen includes a sync action to push pending complaints to Firestore once internet is available.

## Screens

- Splash screen
- Home dashboard
- Simulated pole map
- Pole detail
- Quick report form
- Complaint tracker
- Energy saving dashboard
- Settings with dark theme, village name, and offline sync toggle

## Sample Data

The repository seeds 24 sample village poles on first launch. Some poles are marked as fused, burning in daytime, or completely off to demonstrate dashboard and map behavior.

## Build

Open the folder in Android Studio, let Gradle sync, then run the `app` configuration.

Command-line build, if Gradle and Android SDK are installed:

```bash
gradle :app:assembleDebug
```

## Placeholder Assets

The project includes a simple vector logo and adaptive launcher icon. Screenshot placeholders are documented in `docs/screenshots/README.md`.
