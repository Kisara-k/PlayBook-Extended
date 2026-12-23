# History index

One line per record in `records/`, oldest first. Format and rules: [README.md](README.md).
Read this first, then open only the records you need.

<!-- history-index:start -->
- 2026-12-10 | decision | [Use upstream source, not decompiled APK](records/2026-12-10-use-upstream-source-not-decompiled-apk.md) - Build from published GPL source at tag 4.1.1 instead of decompiling; APK is the Lite build, full edition is a source switch. [tags: source, edition]
- 2026-12-10 | decision | [Migrate the toolchain and retired libraries](records/2026-12-10-migrate-toolchain-and-libraries.md) - Gradle 9.9, JDK 25, Kotlin 2.5; Metro, Media3 scanner, Navigation3 and Coil 3 replace retired libraries; billing removed; own application id. [tags: build, dependencies, edition]
- 2026-12-11 | decision | [Restart the version at 1.0.0](records/2026-12-11-restart-version.md) - Own version numbers from 1.0.0 while the version code keeps rising; the unpublished 4.2.0 was rewritten out of history. [tags: release, versioning, git]
- 2026-12-12 | decision | [Bookmarks take the player's live position](records/2026-12-12-bookmarks-use-live-position.md) - Positions read from the MediaController to the millisecond; the list shows tenths, exports milliseconds. [tags: bookmarks, player]
- 2026-12-12 | finding | [Bookmark sort menu did not show the picked order](records/2026-12-12-bookmark-sort-menu-not-updating.md) - Sort choice read from a plain Pref, not Compose state; now state, and name sort uses the shown name. [tags: bookmarks, ui, bug]
- 2026-12-13 | finding | [Desktop version - shared KMP core, not a second app](records/2026-12-13-desktop-version-approach.md) - Proposed a KMP shared core with Android and desktop shells, playback behind an engine interface (Media3 / libVLC); not started. [tags: desktop, architecture, multiplatform, playback]
- 2026-12-13 | decision | [Bookmark import, duplicate rules and list gestures](records/2026-12-13-bookmark-import-and-list-gestures.md) - Import our text/CSV exports, match books by normalized title, merge by position within 2 s; swipe right deletes, hold renames, new bookmarks at the bottom. [tags: bookmarks, import, ui]
- 2026-12-13 | decision | [Bookmark toasts, one per bookmark](records/2026-12-13-bookmark-toasts.md) - Themed toast per player bookmark with its position, tap to go there; tenths faded in list and toast; Just now in accent color. [tags: bookmarks, ui, player]
- 2026-12-13 | decision | [Larger player cover, plain speed slider, dot decimals](records/2026-12-13-player-layout-and-speed.md) - Cover weight 1.1 with 24 dp margins; no slider ticks; speeds always with a dot. [tags: player, ui, layout]
- 2026-12-13 | decision | [Speed-scaled times, chapter bookmark counts, sleep button first](records/2026-12-13-speed-scaled-times-and-chapter-bookmark-counts.md) - Listening times divide by the book's speed, positions stay in audio time; per-chapter bookmark counts in the chapter list; sleep and speed buttons swapped. [tags: player, ui, bookmarks, speed]
- 2026-12-13 | decision | [Undo on bookmark toasts, no duplicate bookmarks when adding](records/2026-12-13-bookmark-undo-and-add-dedup.md) - Undo text button deletes the toast's bookmark; adding reuses the import duplicate rule with a 100 ms window. [tags: bookmarks, player, ui]
- 2026-12-13 | decision | [Bookmark adding merges identical positions only](records/2026-12-13-bookmark-add-dedup-identical-only.md) - Add duplicate window 0 instead of 100 ms, as 100 ms is audible; supersedes the add window in the Undo record. [tags: bookmarks]
- 2026-12-23 | decision | [Video files are audiobooks, their video replaces the cover](records/2026-12-23-video-books.md) - The player shows a file's video at the top instead of the cover; decoded only while the player screen is visible, so background listening stays sound only. [tags: player, video, playback, ui, scanner]
<!-- history-index:end -->
