# Architecture

How the system is, or is planned to be, built. States the current outcome only: reasoning and rejected
alternatives belong in [history/](history/README.md), required behavior in [SPEC.md](SPEC.md), upcoming
work in [PLAN.md](PLAN.md).

Status: implemented; checked on an Android 16 emulator

## Overview
Multi-module Android app in Kotlin: Jetpack Compose with Navigation3, Media3 playback, Room, and
Metro for dependency injection. Versions are in `gradle/libs.versions.toml`, shared build logic in
`plugins/`.

## Components
| Component | Responsibility | Location |
|---|---|---|
| app | Entry points, navigation, cover cropping, DI graph, widget | `app/` |
| playback | Media3 session and player | `playback/` |
| scanner | Library import; tags, chapters and covers through Media3 plus own MP4 and Matroska parsers | `scanner/` |
| data, datastore, pref | Room database and settings storage | `data/`, `datastore/`, `pref/` |
| feature screens | One module per screen | `bookOverview/`, `playbackScreen/`, `settings/` and others |
| common, strings | Shared code and resources | `common/`, `strings/` |

## Dependencies
- Feature modules depend on `common`, `data` and `playback`; `app` wires them together.
- Screens never navigate directly: they send commands to `Navigator` (`common`), and `AppNavigation` (`app`) owns the single back stack.

## Interfaces
- Room database schemas in `data/schemas/`: existing libraries must keep migrating.
- The full edition is unconditional; there is no edition switch.
- Bookmark files: `bookmark/.../export/BookmarkFile.kt` writes the text and CSV formats and `BookmarkFileReader.kt` reads them back; a format change must keep both and `BookmarkImportTest` in step. `BookmarkMerge.kt` holds the pure book matching, duplicate rules and fit checks (`ImportIssue`), `BookmarkImporter` the I/O; it returns an `ImportResult` with counts, unmatched books and issues.
- Bookmark positions are shown with `formatTimeFraction` and faded by `dimmedSecondFraction` (`common/.../compose/SecondFraction.kt`), in the bookmark list and the player's toasts. The toasts (`playbackScreen/.../view/BookmarkToasts.kt`) are a stack beside the snackbar host, one per bookmark with its own timer; tapping one seeks through `BookPlayViewModel.onBookmarkToastClick`.
- `NewBookmarks` (`data`, app-scoped, in memory) carries bookmarks added from the player to the bookmark list, which takes them once on opening.
- Video: `PlayerController.video` (`playback`) is a flow of the current file's `BookVideo`; collecting it turns the video track on, until 2 s after the last collector left, so only a screen showing the video may collect it (the player and the library's mini player). `Video.kt` (`playback`) draws it in the cover's place. `PlayerController` is app-scoped, as one `MediaController` must own the video surface, and `VideoErrorFallback` drops a video that fails to decode.

## Design decisions
- D1: Work from the published GPL source at tag 4.1.1, not a decompile of the APK (history: see index).
- D2: Current toolchain and libraries, following upstream Voice 26.12.4 (history: see index).
- D3: Bookmark import matches books by title and merges by position; new bookmarks are tracked in memory only (history: 2026-12-13-bookmark-import-and-list-gestures).
- D4: Video is decoded only while the player or the mini player shows it (history: 2026-12-23-video-books, 2026-12-25-rotation-and-mini-player-video).
- D5: `MainActivity` handles size and orientation changes itself (`configChanges`), so code that depends on the screen size must read `LocalConfiguration` (history: 2026-12-25-rotation-and-mini-player-video).
