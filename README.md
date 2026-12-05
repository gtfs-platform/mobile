# mobile

The Android app of [gtfs-platform](https://github.com/gtfs-platform), written in Kotlin.
It consumes the [backend](https://github.com/gtfs-platform/backend) API (`gtfs-api`): open a stop and see the next departures with realtime delays.

Status: an empty app that builds, with its quality gates, tests and API client in place. No real screen yet.

## Stack

Kotlin, Jetpack Compose with Material 3, Hilt, Retrofit with kotlinx.serialization; Android Gradle Plugin 9 with a version catalog and convention plugins in `build-logic/`. The decisions and their reasons are in [`docs/decisions/`](docs/decisions/).

## Environment

The project is developed inside WSL2 (Ubuntu) on Windows 11; everything below lives on the Linux side.

| What | Where | Note |
|---|---|---|
| JDK 25 | on `PATH` | runs Gradle and the tests |
| [Android CLI](https://developer.android.com/tools/agents/android-cli) | `~/.local/bin/android` | `~/.androidrc` holds `--no-metrics` and `--sdk=$HOME/Android/Sdk` |
| Android SDK | `~/Android/Sdk` | `platform-tools`, `emulator`, `platforms/android-37.2`, `build-tools/36.0.0`, a system image for the emulator |
| Emulator | device `medium_phone` | needs `/dev/kvm` and the user in the `kvm` group; runs headless |

Setting it up on a new machine:

```bash
curl -fsSL https://dl.google.com/android/cli/latest/linux_x86_64/android -o ~/.local/bin/android
chmod +x ~/.local/bin/android
printf -- '--no-metrics\n--sdk=%s/Android/Sdk\n' "$HOME" > ~/.androidrc
android sdk install platform-tools
android sdk install emulator
android sdk install platforms/android-37.2
android sdk install build-tools/36.0.0
android emulator create medium_phone
echo "sdk.dir=$HOME/Android/Sdk" > local.properties   # in the checkout; or export ANDROID_HOME instead
```

`adb` and `emulator` are in `~/Android/Sdk/platform-tools` and `~/Android/Sdk/emulator`; the `android` commands find them on their own.

## Build and test

```bash
./gradlew check           # lint, ktlint, compose-rules, tests, screenshot comparison
./gradlew assembleDebug   # app/build/outputs/apk/debug/app-debug.apk
```

Run it on the emulator:

```bash
android emulator start --headless medium_phone
android run --apks=app/build/outputs/apk/debug/app-debug.apk
android screen capture -o screen.png
android emulator stop medium_phone
```

Render a Compose preview to a PNG without a device:

```bash
android preview list :app
android preview render :app --fqn=<fully qualified preview> -o previews/
```

More, including screenshots and the API client, is in [`CLAUDE.md`](CLAUDE.md).

## Memory

The development machine gives WSL 16 GB shared by the backend, this build and the emulator. `gradle.properties` limits the Gradle daemon to 3 GB and the Kotlin daemon to 2 GB; the reasons are in `docs/decisions/development-machine.md` of the [`docs`](https://github.com/gtfs-platform/docs) repository.
