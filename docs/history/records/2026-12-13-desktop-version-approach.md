---
id: 2026-12-13-desktop-version-approach
title: Desktop version - shared Kotlin Multiplatform core, not a second app
date: 2026-12-13
kind: finding
summary: Assessed a desktop (Windows) build; proposed a KMP shared core with Android and desktop shells, playback behind an engine interface (Media3 / libVLC). Not started.
tags: [desktop, architecture, multiplatform, playback]
related: [2026-12-10-migrate-toolchain-and-libraries]
commits: [f8c25f3]
---

# Desktop version - shared Kotlin Multiplatform core, not a second app

Status: proposed, waiting on the owner's decision. Nothing has been built.

## Context
The owner asked whether a desktop version should be a shared core with separate mobile and desktop
interfaces, or a separate app that shares nothing. A functional change should preferably reach both.

## Findings about the code (repo survey at f8c25f3, reported by a read-only survey of every module)
- Every module is an Android library (`voice.library` applies `com.android.library`). `baseSetup.kt`
  adds Android-only dependencies everywhere. There are no KMP source sets.
- Little of the code is pure Kotlin today: `logging:core`, comparators, the mark and chapter math,
  `Book`, and the sleep timer logic.
- Most modules mix portable logic with a few Android calls (class "split behind an interface"):
  `data`, `common`, `scanner`, `pref`, `datastore`, `documentfile`, `bookmark`, `bookOverview`,
  `settings`, `playbackScreen`. Screens already split `*ViewModel` from `@Composable` views.
- `android.net.Uri` is in public types: `BookId`, `ChapterId`, `CachedDocumentFile.uri`. Room stores
  `content://` strings. `documentfile` already has a `FileBasedDocumentFile`, so it is the natural
  seam for desktop files.
- Playback is Media3 throughout: `PlayerController` wraps a `MediaController`, `VoicePlayer` is a
  `ForwardingPlayer` over ExoPlayer, and the service owns the session. The scanner uses the Media3
  inspector and extractor classes, plus jebml (pure JVM) for Matroska.
- Strings are Android XML in `strings` (about 45 locales). DI is Metro with an `Application`-rooted
  graph and `@ContributesTo` modules.

## Ecosystem (web, December 2026; reported, not tried here)
- Compose Multiplatform desktop has been stable since 1.5. 1.12 is current and follows Jetpack Compose
  by 1 to 3 months.
- Room has KMP and JVM support through the bundled SQLite driver. DataStore, lifecycle and ViewModel
  are multiplatform too. Navigation 3 is multiplatform from CMP 1.10, alpha off Android. Desktop
  ViewModels need `kotlinx-coroutines-swing` for `Dispatchers.Main`.
- Metro supports JVM and every KMP target. Coil 3 is multiplatform. Compose resources read the same
  `strings.xml` format, plurals included.
- Media3 has no desktop target. Desktop playback options:
  - libVLC through vlcj: plays M4B and AAC, and the `scaletempo` filter changes speed without changing
    pitch. libVLC can be bundled, but the threading rules are strict.
  - JavaFX Media: AAC in MP4 works on Windows, but pitch behavior at other speeds is unconfirmed.
  - Small KMP player wrappers (for example ComposeMediaPlayer): immature and limited in speed range.
- Windows Subsystem for Android has been gone since March 2025, so running the APK is not an option.

## Proposal
One repository and one Gradle build. Modules become KMP with `androidMain` and `jvmMain` (desktop)
targets:
1. Shared core in `commonMain`: models with platform-neutral ids (a `BookId` string type, `Uri`
   only in `androidMain`), Room KMP DAOs and repositories, the `Pref` interface on DataStore,
   bookmark export, the sleep timer, chapter math, and the scanner's own MP4 and Matroska parsers.
2. A `PlaybackEngine` interface in the core: position, speed, chapters, volume gain, events.
   - Android implements it with the existing Media3 service and controller.
   - Desktop implements it with bundled libVLC through vlcj (proposed; confirm with a spike).
   `PositionUpdater`, live-position bookmarks and the sleep timer then work the same on both.
3. ViewModels and most composables shared through Compose Multiplatform.
   - Each platform keeps its own shell: Android has the Activity, service, widget, SAF folder picker,
     notification, Android Auto and the shake sensor; desktop has the window, a file chooser, the tray
     and media keys.
   - The desktop layout can diverge (wide two-pane library and player) by using different
     composables over the same ViewModels.
4. Move step by step: Android must build and pass its tests after every step. Order:
   - Convention plugins: add a KMP library plugin.
   - Leaf modules: logging, prefs, sleep timer.
   - Ids without `Uri`. Stored ids keep their strings, so this needs no Room migration.
   - Room on the KMP builder. The `SupportSQLiteDatabase` migrations stay in `androidMain`, because
     the desktop database starts at the current schema.
   - Strings to Compose resources.
   - A desktop playback spike.
   - The desktop shell.

## Alternatives considered
- Two separate apps (a desktop app in another repository or stack): rejected.
  - Every functional change would be written twice, and the two copies would drift.
  - Parsers, the database schema, export formats and bookmark precision would have to match by hand.
  - Its advantage, zero risk to the Android app, also comes from moving step by step with tests.
- A desktop app that depends only on the portable pieces, without KMP: it would still need the same
  extraction of `Uri` and Android calls, only with worse tooling. KMP is the native way to do that.
- Sharing all UI unchanged: would give a phone layout in a window. Shared ViewModels with
  platform-specific screen layouts keep the reuse without that.

## Consequences
- Upstream merges (Goodwy/PlayBook) get harder once modules move to `commonMain`.
- Desktop playback is the main risk: libVLC size, threading, chapter seeking and gapless file
  boundaries. Prove it in the spike before the shell is built.
- Navigation 3 off Android is alpha; a plain back stack is a fallback on desktop if it misbehaves.
