# Backend connection

Decided on 2026-12-06 (gtfs-platform/mobile#18).

## Decision

- **Wiring in `app`.** Hilt modules in `app/.../network/` provide one `OkHttpClient`, one `Retrofit` built by `GtfsApi.retrofit` and the generated interfaces of `core/api`. A repository, in `app` or later in a `feature/*` module, asks for an interface in its constructor.
- **The address is build configuration.** `BuildConfig.API_BASE_URL` comes from the Gradle property `gtfsApiBaseUrl`. Each build type has a default:
  - debug: `http://10.0.2.2:8080/`, the development machine as the emulator sees it;
  - release: `https://api.invalid/`, a placeholder in the reserved `.invalid` domain (RFC 2606) until the API has its public address (gtfs-platform/infra#7, gtfs-platform/mobile#26).

  When a variant's `BuildConfig` is generated, the build checks the address: HTTPS for release, and a host and a trailing `/` for every variant.
- **Plain HTTP only in debug, only to the development machine.** The network security config in `src/main` blocks plain HTTP. The one in `src/debug` overrides it for debug builds and allows plain HTTP to `10.0.2.2` and `localhost` only.

## Assumes

One address per build means one backend serves every city, and the request picks the city, not the address. That is the backend's working assumption until gtfs-platform/backend#15 decides it. How a request names the city is gtfs-platform/backend#16. If each city gets its own backend, the app has to choose the address at runtime, when the user picks a city, and this decision has to be revisited.

## Why

- `docs/decisions/modules.md` puts dependency injection wiring in `app`. The types come from `core/api`, so a feature module can inject them without depending on `app`.
- A wrong address fails when the app is built, not on a phone. A release build cannot be pointed at plain HTTP by mistake.
- The check runs lazily, per variant, so overriding the address for a debug build never trips the release rule.
- There is one backend environment (gtfs-platform/infra#3: test and production at once), so build types are enough and flavors would add nothing.

## Rejected

- **A `core/network` Android library module:** one small Hilt module does not justify the first Android library module and its convention plugin.
- **A `resValue` string:** a string resource is subject to translation and lint rules that do not fit an address.
- **A flavor per environment:** there is only one environment.
- **Choosing the address at runtime (a settings screen, a remote config):** nobody needs it yet. The Assumes section says when that would change.
- **Plain HTTP in debug to any host (`base-config cleartextTrafficPermitted="true"`):** a debug build would then make plain HTTP calls to anything it is pointed at. Two hosts cover the emulator and a phone over `adb reverse`.
