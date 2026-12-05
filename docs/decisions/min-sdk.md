# SDK levels

Decided on 2026-12-05 (gtfs-platform/mobile#5, gtfs-platform/mobile#6).

## Decision

- `minSdk` 29 (Android 10).
- `targetSdk` 37 and `compileSdk` 37.2, the newest stable platform.

The levels live in the version catalog and are applied by the convention plugins.

## Why

- Android 10 and newer covers the large majority of phones in use, and the app is built first for its author's own phone. In return the code needs no paths for old system versions: dark theme, gesture navigation and edge-to-edge, scoped storage and `java.time` are all there.
- Targeting the newest platform from the first day means no behaviour migration is ever owed.
- The compile SDK is 37.2 rather than 37.0 because Compose 1.13 requires at least 37.1.

## Rejected

- **A lower `minSdk` (24 or 26):** more devices nobody in the audience uses, paid for with compatibility code and wider testing.
- **A higher `minSdk`:** no feature of Release 1 needs it.
