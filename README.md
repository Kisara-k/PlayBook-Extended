# PlayBook

An open source audiobook player, based on [Voice](https://github.com/PaulWoitaschek/Voice).

## This copy

A modified personal copy of [Goodwy/PlayBook](https://github.com/Goodwy/PlayBook) 4.1.1, changed from
December 2026 and versioned on its own from 1.0.0: full edition only, no billing, current Android toolchain. Licensed under GPL-3.0
([LICENSE.md](LICENSE.md)). Runs on Android 8.0 or newer.

Needs JDK 25 and an Android SDK; name the SDK in `local.properties` as `sdk.dir=C\:/path/to/android-sdk`.

```
./gradlew.bat :app:assembleRelease
adb install -r app/build/outputs/apk/release/app-release.apk
```

Finished builds are kept in `releases/` (git-ignored), copied there from the Gradle output so that a clean
build does not remove them.
