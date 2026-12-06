# CLAUDE.md

The Android app of `gtfs-platform`: Kotlin and Jetpack Compose, consuming the backend API (`gtfs-api`).

The rules shared by every repository of the organization (language, issues, agent constraints, branches and worktrees) live in the `ai-workspace` repository and load through the `CLAUDE.md` of the local `gtfs-platform/` directory; this file adds what is specific to the app. What is built and why is in the `docs` repository. Why things here are the way they are is in `docs/decisions/`, one file per decision; this file says only what holds now.

---

## Stack

- **UI:** Jetpack Compose with Material 3, a single activity
- **State:** a ViewModel exposing one `uiState: StateFlow`, unidirectional data flow
- **Dependency injection:** Hilt (KSP)
- **Network:** Retrofit, OkHttp, kotlinx.serialization; the client in `core/api` is generated from the backend's OpenAPI spec
- **Build:** Android Gradle Plugin 9 with built-in Kotlin, version catalog in `gradle/libs.versions.toml`, convention plugins in `build-logic/`
- **Java:** JDK 25 runs the build; the code compiles to Java 17 bytecode
- **SDK levels:** `minSdk` 29, `targetSdk` 37, `compileSdk` 37.2
- **Tests:** JUnit 4, Robolectric, Roborazzi screenshots

---

## Module Structure

```
root
├── build-logic            # Convention plugins: gtfs.android-application, gtfs.compose, gtfs.hilt,
│                          #   gtfs.android-testing, gtfs.kotlin-jvm, gtfs.api-client, gtfs.ktlint
├── gradle/libs.versions.toml
├── app                    # The application: activity, wiring, and until the first feature the sample screen
└── core
    └── api                # Plain Kotlin: API client generated from openapi/gtfs-api.json
```

- `feature/*` modules come with the first real screen; a feature depends on `core/*`, never on another feature or on `app`.
- Build configuration is shared through convention plugins, never copied between modules.
- Versions, including the SDK levels, live in the version catalog only.

---

## Build, Test, Verify

```bash
./gradlew check                  # the gate: lint, ktlint, compose-rules, all tests, screenshot comparison
./gradlew assembleDebug          # the debug APK, app/build/outputs/apk/debug/app-debug.apk
./gradlew ktlintFormat           # fix formatting
./gradlew recordRoborazziDebug   # record reference screenshots after an intended visual change
```

- A Task is done when `./gradlew check` passes. CI runs the same command.
- A failed screenshot comparison leaves `*_actual.png` and `*_compare.png` in `app/build/outputs/roborazzi/`: look at them before deciding whether the change is intended.
- Android Lint treats warnings as errors. Fix the cause; a suppression needs a comment saying why.

### Looking at a screen

Without a device, in seconds:

```bash
android preview list :app
android preview render :app --fqn=<fully qualified preview> -o <directory>   # add --component-tree for the layout as JSON
```

The module reference (`:app`) is required. Read the PNG before saying a screen looks right.

On the emulator (headless, inside WSL):

```bash
android emulator start --headless medium_phone
android run --apks=app/build/outputs/apk/debug/app-debug.apk
android screen capture -o <file.png>
android layout                                # the screen as a tree of texts and bounds
android emulator stop medium_phone            # it holds about 3 GB of memory: stop it when done
```

A backend running on the development machine is `http://10.0.2.2:8080` from the emulator.

### API client

- `core/api/openapi/gtfs-api.json` is a snapshot of the backend's `/v3/api-docs`; the Retrofit interfaces and models are generated from it at build time into `core/api/build/` and are never edited or committed.
- Refresh the snapshot from a running backend with `core/api/openapi/update.sh`, and commit the diff together with the code that adapts to it.
- `GTFS_API_BASE_URL=http://localhost:8080 ./gradlew :core:api:test` also runs the smoke test against a running backend; without the variable it is skipped.
- In the app, `network/NetworkModule.kt` provides the generated interfaces through Hilt: a repository asks for `StopControllerApi` (or another one) in its constructor. A test replaces `BackendUrlModule` with `@TestInstallIn` and a `MockWebServer`, as `NetworkModuleTest` does.
- The backend's address is `BuildConfig.API_BASE_URL`, set at build time: debug `http://10.0.2.2:8080/`, release a placeholder until gtfs-platform/mobile#26. `-PgtfsApiBaseUrl=<url>` overrides it. For example, a phone over USB with `adb reverse tcp:8080 tcp:8080` takes `-PgtfsApiBaseUrl=http://localhost:8080/`. The build refuses a release address that is not `https://`, and any address that does not end in `/`.
- Plain HTTP is allowed only in debug builds, and only to `10.0.2.2` and `localhost` (`src/debug/res/xml/network_security_config.xml`). Release builds use HTTPS only.

### Android CLI

- Before using an Android or Jetpack API you are not sure of, look it up: `android docs search <query>`. Invented and outdated APIs are the most common agent mistake on Android.
- Usage metrics stay off: `~/.androidrc` holds `--no-metrics`. Do not run `android init` (it installs skills for the whole machine) and do not remove that line.

---

## Screens

- A screen is a stateless composable `XScreen(uiState, onAction, modifier)` plus a ViewModel; a route composable connects the two. Mutually exclusive states are a sealed type. `app/src/main/kotlin/.../ui/sample/` is the pattern.
- Every state of a screen has a `@Preview`, at least one of them in Polish with an enlarged font. Each preview becomes a screenshot test on its own.
- A screen that the user sees follows its approved mockup; the rendered previews go into the pull request next to the mockup.
- No text in code: string resources in English (`values/`) and Polish (`values-pl/`); a missing translation is a lint error.
- Colours, type and spacing come from the theme only.
- Accessibility: content descriptions, touch targets of at least 48 dp, a preview with an enlarged font.

## Tests

- ViewModels and repositories are tested on the JVM with fakes, not mocks; `MainDispatcherRule` replaces the main dispatcher.
- The behaviour of a composable (what is shown, what a click sends) is tested with Robolectric and the Compose test rule.
- Test names are sentences in backticks saying what the user or caller observes.

## Security

- HTTPS only in release builds; no secrets in the repository; the minimum of permissions.
- R8 is on in release builds; backups are off.

## Code Style

- ktlint with the `android_studio` style and trailing commas; `./gradlew ktlintFormat` before committing.
- No single-letter or abbreviated names.

---

## Mockups

Mockups are drawn in Penpot through its MCP server (team `gtfs-platform`, project `mobile`): one screen is one page, its states side by side. It works only while the user's Penpot tab is open and connected, so design Tasks are done with the user present. Send small scripts (one state per call), export each board and look at it before showing it.

---

## Skills

`.claude/skills/` holds seven Android skills from Google (`android-cli`, `navigation-3`, `edge-to-edge`, `testing-setup`, `jetpack-compose-performance`, `android-permissions-security`, `android-intent-security`); where they come from is in `.claude/skills/README.md`. They are written for any Android project. Where a skill disagrees with this file or with `docs/decisions/`, the repository wins:

- **`android-cli`:** do not install or update the CLI (`install.sh`, `android update`), do not run `android init`, and do not add or update skills (`android skills add`, `update`) on your own: tools and skills from outside need the user's approval.
- **`navigation-3`:** `minSdk` stays 29 (the skill says to set 23); versions come from the version catalog, not from the skill; dependency injection is Hilt, so skip the Koin recipes.
- **`testing-setup`:** the test stack is decided (JUnit, Robolectric, Roborazzi). Do not add Dropshots, JaCoCo, Compose Preview Screenshot Testing or experimental Gradle flags, and do not create `AGENTS.md`.
- **`jetpack-compose-performance`:** strong skipping is on by default with this Kotlin, so no compiler flag; a new library (Coil) is a dependency decision, not a performance fix.
- **`edge-to-edge`:** the SDK levels are already above what it asks for; do not change them.

---

## Agent Constraints

The platform-wide constraints in `ai-workspace` apply here. In addition:

- A new dependency goes into the version catalog with its reason in the pull request; Dependabot keeps versions current.
- A new worktree needs the SDK path: copy `local.properties` from the main checkout (it is git-ignored) unless `ANDROID_HOME` is set.
- Two builds at once share 16 GB with the emulator and the backend: the limits in `gradle.properties` (3 GB Gradle, 2 GB Kotlin daemon) are there for that; do not raise them.
