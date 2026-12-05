# Modules

Decided on 2026-12-05 (gtfs-platform/mobile#5, gtfs-platform/mobile#6).

## Decision

Architecture boundaries are Gradle modules, enforced by the build:

- `app` — the application: the activity, navigation, dependency injection wiring.
- `core/*` — what features share. Today `core/api`, the API client generated from the backend's spec, a plain Kotlin module. `core/designsystem` (theme and components) comes with the visual direction.
- `feature/*` — one module per feature, added with the first real screen. A feature depends on `core` modules, never on another feature or on `app`.

Build configuration is shared through convention plugins in `build-logic/`, never copied between modules: `gtfs.android-application`, `gtfs.compose`, `gtfs.hilt`, `gtfs.android-testing`, `gtfs.kotlin-jvm`, `gtfs.api-client`, `gtfs.ktlint`. A module that needs no Android is a plain Kotlin module.

## Why

- A dependency that is not declared does not compile, so a boundary cannot erode silently and needs no extra tool or review rule.
- Small modules keep incremental builds and tests fast, which matters for an agent that rebuilds after every change.
- The same layout as `backend` (`build-logic`, version catalog) means one way of working across repositories.

## Rejected

- **A single module with package conventions:** nothing enforces the packages.
- **Konsist or ArchUnit-style tests:** Konsist looks unmaintained, and module boundaries are checked earlier, at compile time.
- **Creating `feature/*` and `core/designsystem` now:** empty modules describe a structure nobody has needed yet. The sample screen lives in `app` until the first feature exists; the convention plugin for Android library modules is written with the first such module.
