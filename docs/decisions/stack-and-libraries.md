# Stack and libraries

Decided on 2026-12-05 (research in gtfs-platform/mobile#5, set up in gtfs-platform/mobile#6).

## Decision

| Area | Choice |
|---|---|
| UI | Jetpack Compose with Material 3, a single activity |
| Navigation | Navigation 3 (added with the first real screen) |
| Screen state | a ViewModel exposing one `uiState: StateFlow`, unidirectional data flow; no `Context` in a ViewModel, no events sent from the ViewModel to the UI |
| Data | a repository over every data source, coroutines and Flow |
| Dependency injection | Hilt, with KSP |
| Network | Retrofit, OkHttp, kotlinx.serialization; the client is generated from the backend's OpenAPI spec (`docs/decisions/generated-api-client.md` in the `docs` repository) |
| Local storage | DataStore for settings; Room only once a cache is needed |
| Build | Android Gradle Plugin 9 with built-in Kotlin, a version catalog, convention plugins in `build-logic/`, the same layout as `backend` |
| Java | JDK 25 runs Gradle and the tests; the code compiles to Java 17 bytecode |

Versions at the start: AGP 9.5.3, Gradle 9.7.0, Kotlin 2.4.21, KSP 2.3.15, Hilt 2.61, Compose BOM 2026.12.00, Retrofit 3.0.0, OkHttp 5.5.1, kotlinx.serialization 1.13.0. The version catalog (`gradle/libs.versions.toml`) is the only place they live; this list is not kept current.

## Why

- Google's architecture recommendations and the Now in Android sample agree on this stack, so documentation, `android docs` and the Android skills describe exactly what the project uses.
- One `StateFlow` per screen and a stateless `XScreen(uiState, onAction)` make every state of a screen a value: it can be previewed, rendered to an image and tested without a device.
- Versions were read from official release notes and then confirmed by building, because the published compatibility ranges lag behind:
  - Kotlin 2.4.21 documents AGP only up to 9.3.1 and Gradle up to 9.7.0. AGP 9.5.3 with it builds debug and release (R8), runs lint, KSP, Hilt, Robolectric and Roborazzi without a compatibility warning. Gradle stays at 9.7.0, the newest inside Kotlin's documented range (AGP 9.5 needs 9.6.0 or newer).
  - Compose 1.13 refuses to build against API 37.0, so the compile SDK is 37.2.
  - Everything runs on JDK 25, the JDK `backend` already uses; JDK 21 was not needed.

## Rejected

- **Kotlin 2.5.0:** released three days before the setup; Hilt's release notes do not mention it yet. Revisit with a Dependabot update once Hilt and KSP name it.
- **AGP 9.4.1** (the newest inside Kotlin 2.5.0's documented range): would have meant taking Kotlin 2.5.0 as well.
- **Navigation 2:** Navigation 3 is stable and recommended for new Compose apps.
- **kapt:** not supported with built-in Kotlin; KSP replaces it.
- **Koin or manual injection instead of Hilt:** Hilt is what the recommendations, samples and skills assume, and its wiring is checked at compile time.
- **Room from the start:** Release 1 has nothing to cache.

## Not verified

- Navigation 3 and DataStore are decided but not yet used by any code. The Retrofit wiring inside the app has been used since gtfs-platform/mobile#18 (`backend-connection.md`).
