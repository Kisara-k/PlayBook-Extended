---
updated: 2026-12-25
branch: main
history: [2026-12-13-speed-scaled-times-and-chapter-bookmark-counts, 2026-12-13-bookmark-undo-and-add-dedup, 2026-12-13-bookmark-add-dedup-identical-only, 2026-12-23-video-books, 2026-12-25-rotation-and-mini-player-video]
plan: docs/PLAN.md
---

# Handoff

Current development state, written so a different person or coding agent can continue without the
previous conversation. Overwrite it at each handoff (git keeps earlier versions). Durable decisions
go to `docs/history/`, not here.

## Goal
Deliver what [SPEC.md](SPEC.md) specifies. Next: checkpoint C1 in [PLAN.md](PLAN.md).

## Constraints
- Requirements are in [SPEC.md](SPEC.md); design in [ARCHITECTURE.md](ARCHITECTURE.md).

## State
- [verified] Debug and release APKs build; unit tests and lint pass.
- [verified] On the JVM (Robolectric, debug code): onboarding, player and unlocked theme settings render, back works.
- [verified] The new scanner read tags and chapters from real MP3, M4A, OGG and Opus files, and covers from MP3 and M4A.
- [verified] Minified release APK on an Android 16 emulator: onboarding, folder picking, scanning, chapters, playback across files and in the background, notification, bookmarks, both sleep timers, dark theme, cover cropping, rotation, widget, progress after a forced stop; no crashes.
- [verified] Also there: bookmark export (one book as CSV, library as text), AMOLED black, restarting a finished book, marking a loaded book completed, repeat after a restart.
- [verified] Emulator (release APK): bookmark import from a book's list and from Settings, re-import adds nothing, result dialog; + adds without a dialog, hold renames (empty box with the chapter name as hint), empty rename restores the default, swipe left does nothing, swipe right deletes; new bookmarks at the bottom marked New, cleared by a sort or reopening or a restart (AC13 to AC16).
- [verified] Emulator (release APK): one themed toast per player bookmark tap, "Bookmarked m:ss.t" with the tenth faded, tap goes to the bookmark and keeps playing; list tenths faded, Just now in accent; light and dark (AC17).
- [verified] Emulator (release APK) at 2.0x: slider times, chapter list lengths and header, library remaining time all halved; per-chapter bookmark counts faded in the start margin; sleep button first, speed third (AC19).
- [verified] Emulator (release APK): bookmark tap at a bookmarked position shows "Already bookmarked" without Undo and adds nothing; at a new position Undo closes the toast and deletes the bookmark (AC20).
- [verified] Emulator (release APK 1.1.0, installed over 1.0.0): video books, portrait and landscape, 2.0x, background and return, next file, undecodable video, audio books unchanged (AC21).
- [verified] Emulator (release APK 1.2.0): turning the screen keeps the activity and decoder, for video (playing and paused) and audio; video in the mini player (AC22, AC23).
- [unverified] Video on a phone: hardware decoders, HDR, sound gap when returning to the player. The runtime decode-error path is covered by a unit test only.
- [unverified] On a device: quick bookmark tap and hold, compact chapter list, bookmark sort menu, tenths in the bookmark list, and AC13 to AC16 (SPEC AC9 to AC16).
- [unverified] Audible sound, Bluetooth, Android Auto, shake to reset, color picker, migration of an old library, real audiobooks, and any physical phone.

## Done since last handoff
- Rotation no longer interrupts playback; the mini player shows the loaded video (SPEC R18, R19, AC22, AC23), version 1.2.0. History record 2026-12-25-rotation-and-mini-player-video.
- Video files as audiobooks (SPEC R18, AC21), version 1.1.0. The last build before it is kept as `releases/playbook-full-1.0.0-2026-12-13-before-video.apk`.
- Undo on bookmark toasts and no duplicate bookmarks when adding (SPEC R17, AC20); adding now merges identical positions only. History records 2026-12-13-bookmark-undo-and-add-dedup and 2026-12-13-bookmark-add-dedup-identical-only.
- Listening times scaled by speed, chapter bookmark counts, sleep and speed buttons swapped (SPEC R16, AC19); chapter list lengths now use the mark's duration, not its end. History record 2026-12-13-speed-scaled-times-and-chapter-bookmark-counts.
- Player: larger portrait cover, speed slider without dots, speeds with a dot (SPEC R15, AC18), emulator-checked.
- Bookmark toasts in the player (SPEC R14, AC17); decisions in history record 2026-12-13-bookmark-toasts.
- Bookmark import (text and CSV exports, matched by title, duplicates merged) from the bookmark list and Settings; its result lists unmatched books and bookmarks that do not fit their matched book (emulator-checked); bookmark list gestures and new-bookmark placement (SPEC R11 to R13). Decisions in history record 2026-12-13-bookmark-import-and-list-gestures.

## In progress
- Nothing.

## Working tree
- Branch `main`, tracking `origin/main` on the public fork. Local tag `backup/pre-1.0.0` holds the history before its rewrite; do not push it.

## Next steps
1. Check SPEC AC9 to AC23 on the device (PLAN.md T2), then PLAN.md T1.
2. Ask the owner whether the known issues in PLAN.md matter.
3. If the owner approves the desktop proposal: plan it (feature-planning), starting with the desktop playback spike.

## Blockers and open questions
- None.

## Relevant files and records
- Plan: [PLAN.md](PLAN.md). Specification: [SPEC.md](SPEC.md). Architecture: [ARCHITECTURE.md](ARCHITECTURE.md). History: [history/INDEX.md](history/INDEX.md).

## Run and verify
Commands are listed under Commands in [../AGENTS.md](../AGENTS.md); they are not repeated here.
Last verification run: 2026-12-25, 182 tests, 0 failed, 4 skipped; release build and lint passed.

## Gotchas
- The emulator needs Windows Hypervisor Platform (enabled); without it, it crashes. The AVD is `playbook`; its folder needs `ANDROID_AVD_HOME`.
- Screens pad themselves from the stored system bar sizes, so new Material components need `WindowInsets(0)`.
- The 4 skipped tests: three Room migration tests cannot run on Windows, one live web test is ignored (cover search is broken).
- KSP runs non-incrementally on purpose (`gradle.properties`).
- The app id is `local.playbook.full`, so it cannot read the original app's data.
