# Decision log

Short records of the significant technical decisions in CareLink. Each one says what was chosen, why, and what was given up.

## 1. Room for local storage

**Status:** accepted

**Context:** The app needs offline appointments, prescriptions and results, and the backend API does not exist yet.

**Decision:** Use Room as the single source of truth. Screens read `Flow`s from the DAO through the repository.

**Consequences:** Data survives restarts, and the offline banner is accurate. When the API arrives, the repository will sync remote data into Room. The downside is a schema to migrate later. `exportSchema` is off for now.

## 2. Manual dependency injection, not Hilt

**Status:** accepted

**Context:** The app has one database, one repository and a handful of ViewModels.

**Decision:** `di/AppContainer.kt` builds the database and repository. ViewModels get them through `ViewModelProvider.Factory`.

**Consequences:** No annotation processing or generated code to debug, and the wiring fits on one screen. If the app grows, the container maps one-to-one onto Hilt modules.

## 3. ViewModels depend on interfaces

**Status:** accepted

**Context:** Login and prescription logic needs unit tests that run on the JVM without Room.

**Decision:** `AuthDataSource` and `PrescriptionDataSource` are interfaces that `CareLinkRepository` implements. The ViewModels take the interface, and the tests pass in fakes.

**Consequences:** Fast tests with no emulator. The cost is one extra interface for each ViewModel.

## 4. PBKDF2 for passwords

**Status:** accepted

**Context:** The demo login stores credentials locally, so the password must not be stored in plain text.

**Decision:** Hash with PBKDF2WithHmacSHA256, 120,000 iterations, a 256-bit key and a random 16-byte salt per user. Compare with `MessageDigest.isEqual`.

**Consequences:** Login takes a moment, so hashing runs on `Dispatchers.Default`. The PBKDF2 standard is available on every API level without extra libraries. A real service would use server-side authentication, not local hashes.

## 5. Biometric unlock with the device PIN as fallback

**Status:** accepted

**Context:** Users expect fingerprint or face login, and emulators often have no enrolled biometric.

**Decision:** Use `BiometricPrompt` with `BIOMETRIC_STRONG | DEVICE_CREDENTIAL` on API 30+, and `BIOMETRIC_WEAK | DEVICE_CREDENTIAL` on API 26–29. The session starts only after the prompt succeeds.

**Consequences:** Users can unlock with a PIN, pattern or password when biometrics fail. On API 26–29, the weaker biometric class is the only one that can be combined with device credentials.

## 6. Sandboxed WebView with an origin-scoped bridge

**Status:** accepted

**Context:** The health record and results are shown in a WebView, which is a common security risk.

**Decision:**
- Serve the bundled page through `WebViewAssetLoader` at `https://appassets.androidplatform.net`. No file access.
- Allow only trusted origins to load in the WebView. Other URLs open outside the app.
- Expose the JavaScript bridge only to trusted origins.

**Consequences:** The page works offline. JavaScript is on, which the bridge needs. Pointing the app at a hosted page means adding its origin to `trustedOrigins`.

## 7. Session lives in memory

**Status:** accepted

**Context:** A health app should not keep the user logged in after the process is killed without a check.

**Decision:** The logged-in user is held in a `StateFlow` only. After a process death or logout, the back stack sends the user to Login.

**Consequences:** No token to store or leak. The user signs in again after a restart, or unlocks with biometrics.

## 8. Backups turned off

**Status:** accepted

**Context:** Health records must not leave the device through Android backup.

**Decision:** `android:allowBackup="false"` in the manifest. The data extraction rules are left as the empty template, because backup is already off.

**Consequences:** Restoring the app to a new phone starts fresh. This is intentional.

## 9. KSP and built-in Kotlin on AGP 9

**Status:** accepted, temporary

**Context:** Room needs KSP. The KSP version that matches Kotlin 2.2.10 registers generated sources in a way AGP 9's built-in Kotlin blocks.

**Decision:** Pin KSP to `2.2.10-2.0.2` and set `android.disallowKotlinSourceSets=false` in `gradle.properties`.

**Consequences:** The build works today. The flag is a workaround, so it should be removed once Room and KSP support AGP 9's built-in Kotlin directly.

## 10. MVI instead of plain MVVM

**Status:** accepted

**Context:** The team's standard is MVI. Plain ViewModels exposed several separate flows (state, events, a refresh method) that the screen had to coordinate, and one-off events were stored in state, so they could fire twice after a rotation.

**Decision:**
- Every ViewModel extends `MviViewModel<State, Intent, Effect>` ([ui/mvi/MviViewModel.kt](../app/src/main/java/com/inouiw/carelink/ui/mvi/MviViewModel.kt)).
- The screen renders one `state` and sends `Intent`s through `onIntent()`. Only the ViewModel changes state, through `reduce {}`.
- One-off results (toast, "logged out", "order sent") go out as `Effect`s through a buffered channel, so they are delivered once.
- Navigation (back, moving to another screen) stays a callback from the navigation host. Effects are used only for results the ViewModel produces. Splash has no logic, so it has no ViewModel.

**Consequences:**
- Every state change goes through one place, which makes tests simpler: send intents, check the state and the effects.
- More types per screen (a state, an intent, an effect), which is the cost of MVI.
- The health record page is also an MVI screen, with progress, error and retry as intents.
