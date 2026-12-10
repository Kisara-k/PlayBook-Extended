# Architecture

How the system is, or is planned to be, built. States the current outcome only: reasoning and rejected
alternatives belong in [history/](history/README.md), required behavior in [SPEC.md](SPEC.md), upcoming
work in [PLAN.md](PLAN.md).

Status: implemented upstream (tag 4.1.1), not yet built here

## Overview
Multi-module Android app in Kotlin 2.1.10: Jetpack Compose with Conductor and Reimagined navigation,
Media3 1.5.1 playback, Room, Dagger with Anvil, Gradle 8.12.1 with AGP 8.8.0 and convention plugins
in `plugins/`. compileSdk 35, targetSdk 34, Java toolchain 17.

## Components
| Component | Responsibility | Location |
|---|---|---|
| app | Entry points, navigation, DI graph, widget, billing | `app/` |
| playback | Media3 session and player | `playback/` |
| scanner, ffmpeg | Library import, chapter and cover extraction (FFmpegKit) | `scanner/`, `ffmpeg/` |
| data, datastore, pref | Room database and settings storage | `data/`, `datastore/`, `pref/` |
| feature screens | One module per screen | `bookOverview/`, `playbackScreen/`, `settings/` and others |
| common, strings | Shared code and resources | `common/`, `strings/` |

## Dependencies
- Feature modules depend on `common`, `data` and `playback`; `app` wires them together.
- FFmpegKit is reached only through `ffmpeg/`, used only by `scanner/`.

## Interfaces
- Room database schemas in `data/schemas/`: existing libraries must keep migrating.
- Edition switches (marked `TODO` in source): `common/src/main/res/values/bool.xml` (`is_pro_app`),
  `applicationId` in `app/build.gradle.kts`, `app/src/main/res/xml/shortcuts.xml`, launcher colors.

## Design decisions
- D1: Work from the published GPL source at tag 4.1.1, not a decompile of the APK (history: see index).
