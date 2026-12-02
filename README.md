# CareLink

A demo Android app inspired by the NHS App. It is a UI and data-layer prototype for learning and interview practice, not a real NHS service.

> Not affiliated with the NHS. All patient details are made-up demo data. The NHS number 943 476 5919 is a published NHS test number.

## Features

- **Login** with email and password, plus biometric or device-PIN unlock
- **Home** with the next appointment, service tiles and unread messages
- **Appointments**: upcoming and past lists, stored in Room. Appointment detail with "Add to calendar" and a confirm dialog before cancelling
- **Order prescription**: choose repeat medicines, review, then send. Orders are saved with a reference number
- **Test results and GP health record** in a WebView. The page talks to the app through a JavaScript bridge that only trusted origins can use
- **Profile**: biometric on/off, text size, log out
- **Accessibility**: screen-reader labels and headings, 48dp touch targets, scalable `sp` text

## Tech stack

- Kotlin, Jetpack Compose, Material 3
- Room (local database), Kotlin coroutines and Flow
- AndroidX Biometric, AndroidX WebKit (`WebViewAssetLoader`)
- MVI (Model-View-Intent) with a small manual dependency container (`di/AppContainer.kt`)
- Min SDK 26, target SDK 37
- JUnit, kotlinx-coroutines-test, Compose UI tests, Room in-memory tests

## Architecture

MVI (Model-View-Intent), layered over a repository and Room:

```
Compose screen  --intent-->  ViewModel  --reads/writes-->  Repository  -->  Room DAO
      ^                          |
      +----- state (one object) -+
      +----- effects (one-off: toast, done) ----------------+
```

- **State**: each screen renders one immutable `UiState` object.
- **Intents**: every user action is a sealed `UiIntent` sent to `onIntent()`.
- **Effects**: one-off results (toasts, "logged out") are sent once and never replayed.
- **Navigation**: back and screen-to-screen moves are callbacks from the navigation host (see decision 10).
- The shared base class is [ui/mvi/MviViewModel.kt](app/src/main/java/com/inouiw/carelink/ui/mvi/MviViewModel.kt).

Main source folders under `app/src/main/java/com/inouiw/carelink/`:

| Folder | Contents |
|---|---|
| `ui/screens` | The nine screens |
| `ui/viewmodel` | ViewModels and UI state |
| `ui/components` | Shared buttons, top bar, bottom bar, cards |
| `data` | Repository, Room database, DAO, entities, seed data |
| `data/security` | PBKDF2 password hashing |
| `ui/biometric` | BiometricPrompt wrapper |
| `navigation` | Back stack and route definitions |

## Demo account

- Email: `manojmourya@gmail.com`
- Password: `test1234`

The database is seeded on first run.

## Running the app

1. Open the project in Android Studio and click **Sync Now**.
2. Pick an emulator or device and press **Run**.
3. For biometric login on an emulator, first set a screen lock PIN under Settings → Security. For fingerprint, use Extended controls → Fingerprint.

## Tests

- **Unit tests** (`app/src/test`): run on the JVM with no emulator. Right-click `app/src/test/java` → *Run 'Tests in…'*.
- **Instrumented tests** (`app/src/androidTest`): need an emulator or device. They cover the Room DAO and the login screen.

## Web page

The test results and health record page is [docs/index.html](docs/index.html). GitHub Pages serves it at https://manojmourya2505.github.io/carelink-android/, and the app loads it from there (`WebContent.HOSTED_URL` in `HealthRecordScreen.kt`).

The app also keeps a bundled copy under `app/src/main/assets/web/`, used only if `HOSTED_URL` is blank.

## Known gaps

- No real backend. Data comes from Room and a seed file. The repository layer is where Retrofit would plug in.
- Messages and Test results are partly placeholder.
- Continuous integration (GitHub Actions) is not set up yet.

## Decisions

Design decisions and their reasons are recorded in [docs/decisions.md](docs/decisions.md), including the switch to MVI (decision 10).

## Author

Manoj Mourya Neeli
