# Test and screenshot tools

Decided on 2026-12-05 (research in gtfs-platform/mobile#5, set up in gtfs-platform/mobile#6).

## Decision

The agent has to see and check its own work without a device and without the user. `./gradlew check` is the single gate, locally and in CI, and runs all of this:

1. **Static gates:** Android Lint with warnings as errors, ktlint with the `android_studio` style, compose-rules as a ktlint rule set.
2. **JVM tests** (JUnit 4): ViewModels and repositories with fakes, not mocks.
3. **Robolectric tests** for the behaviour of composables (what is shown, what a click sends).
4. **Screenshot tests with Roborazzi:** every `@Preview` is rendered and compared with a reference image committed in `app/src/test/screenshots/`.

Outside the gate:

- **`android preview render`** (Android CLI) renders a preview to a PNG in seconds, for looking at a screen while working on it.
- **The emulator**, headless inside WSL, for what only a device shows; `android run`, `android screen capture`, `android layout`.
- **Maestro** for a few critical paths on a device: later, not installed.

## Why

- A state of a screen that has a preview gets a screenshot test for free, so "every state has a preview" is enough to protect its look.
- Reference images in the repository make a visual change a reviewable diff in the pull request, and an unintended one a red build.
- Lint with warnings as errors keeps the warning count at zero, the only count that stays readable. Three checks about newer dependency versions are off (`GradleDependency`, `NewerVersionAvailable`, `AndroidGradlePluginVersion`): otherwise a library release would break unrelated pull requests; Dependabot proposes the updates.
- Fakes keep tests on behaviour instead of on calls.
- Local tests run on the debug variant only, so `check` does not run every test twice.

## Rejected

- **Compose Preview Screenshot Testing** (Google) and **Paparazzi 2**: both alpha at the time.
- **detekt:** its stable release does not support the Kotlin version in use and 2.0 is alpha. Lint, ktlint and compose-rules cover the start.
- **Konsist** for architecture rules: looks unmaintained; module boundaries do the job (`modules.md`).
- **JUnit 5 or 6:** Android local tests support it only through an experimental AGP feature; Robolectric and the Compose test rule are JUnit 4.
- **Instrumented tests in CI:** slow and flaky on hosted runners; Robolectric and screenshots cover what the gate needs.

## Known limits

- Roborazzi 1.81.0 works only with ComposablePreviewScanner 0.9.3; newer scanners fail at run time (gtfs-platform/mobile#16).
- Nothing catches a hardcoded text in a composable yet (gtfs-platform/mobile#13).
- ktlint does not check `build-logic/` (gtfs-platform/mobile#14).
- Screenshots are rendered by Robolectric at API 36, the newest level it ships, not at the target SDK.
