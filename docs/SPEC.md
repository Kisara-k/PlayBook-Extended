---
status: draft
updated: 2026-12-23
---

# Specification: playbook-app

Required product behavior: what must be true and why, not how. Design is in
[ARCHITECTURE.md](ARCHITECTURE.md), work in [PLAN.md](PLAN.md). Requirements and acceptance criteria
exist only here; other documents refer to their ids (R1, AC1). Lasting behavior only; refine a
covered requirement in place.

## Objective
A personal build of the PlayBook 4.1.1 audiobook player, in its full (unlocked) edition, that can be
changed from source to fix bugs and add features.

## Functional requirements
- R1 (P1): The app must build from this repository on Windows and install on an Android 8.0+ device.
- R2 (P1): The build must behave as the full edition: every paid option usable, no purchase prompts required.
- R3 (P1): It must keep the 4.1.1 behavior: library scanning, chapters, covers, playback, bookmarks, sleep timer, widget, Android Auto.
- R4 (P2): Defects that affect everyday listening must be fixed. Online cover search is not a priority.
- R5 (P2): Bookmarks of one book, or of every book in the library, must be exportable to a file.
- R6 (P3): The dark theme must offer a pure black variant for AMOLED screens.
- R7 (P2): The chapter list must be compact: no per-chapter covers, the name on up to two lines, the duration at the top right.
- R8 (P2): Tapping the player's bookmark button must add an untitled bookmark at once; holding it must open the bookmark list.
- R9 (P2): Bookmarks must record the position to the millisecond, show it to a tenth of a second, and export it to the millisecond.
- R10 (P2): The bookmark sort menu must show the chosen order as soon as it is picked.
- R11 (P2): Bookmark files exported by this app (text or CSV) must be importable, from a book's bookmark list or for the whole library from Settings, matched to books by title. Importing the same bookmarks again must not create duplicates. The result must name the books that matched none in the library and the bookmarks that do not fit the book they matched.
- R12 (P2): In the bookmark list, the add button must add an untitled bookmark at once; holding a bookmark must open renaming, with its current name or an empty box if it was never named; swiping right must delete it and swiping left must do nothing.
- R13 (P2): Bookmarks added since the bookmark list was last open, from its add button or the player's bookmark button, must appear at the bottom of the list and be marked new, until the list is reopened or re-sorted. Bookmarks added from the player stop counting as new once their list has been shown or the app process ends.
- R14 (P2): Each bookmark added from the player's bookmark button must get its own confirmation, "Bookmarked" with its position, on a background close to the app's own in its light, dark and AMOLED themes; tapping it must go to that bookmark as tapping it in the bookmark list does, without closing it early. Bookmark positions, there and in the list, must show the tenth of a second faded. A bookmark added under a minute ago must be marked "Just now" in the accent color, like the New mark.
- R15 (P3): In the portrait player the cover must take most of the width on a typical phone. Playback speeds must use a dot as the decimal separator in every locale, and the speed slider must show no step marks.
- R16 (P2): Times shown for listening must be scaled by the book's playback speed: the player's chapter position and length, the chapter list's lengths, its remaining and total book time, and the library's remaining time. Seeking and bookmark positions stay in audio time. The chapter list must show how many bookmarks each chapter holds, faded like a bookmark's tenths, without narrowing the chapter names noticeably. In the player's bottom bar the sleep timer comes first and the speed third.
- R17 (P2): Adding a bookmark in the app (player button, bookmark list +, sleep timer) must not create a duplicate: a bookmark at exactly the position of one already in that chapter, by the same rule import uses for names, is not added again; one even a millisecond away is added. The player's toast for a bookmark it added must offer Undo, which deletes that bookmark and closes the toast; a tap that found one already there says so and offers no Undo.
- R18 (P2): Video files must be treated as audiobooks like audio files, with every player function (speed, seeking, chapters, bookmarks, sleep timer, background playback) unchanged. While a file with video is loaded, the player must show the video instead of the cover, at the top of the cover's space, in its own shape without black bars. A video the device cannot decode must play as sound with the cover. While a video is loaded, the library's mini player must show it, playing or paused, in place of its cover.
- R19 (P2): Turning the screen must not interrupt playback, of sound or video.

## Constraints
- GPL-3.0 (`LICENSE.md`): keep the license and notices; any copy given to others needs its source and a note that it was modified.
- minSdk 26, as in the original.

## Out of scope
- Publishing to any app store, or distributing builds under the original author's identity.

## Acceptance criteria
Observable and checkable; each names the requirement it covers and how it is checked. Tick `[x]` only
after the check has been run.
- [x] AC1 (R1): Given a clean checkout and the documented toolchain, when the debug build runs, then an APK is produced and launches on a device. Check: Gradle assemble, then install with `adb`.
- [ ] AC2 (R2): Given a fresh install, when Settings is opened, then theme and color options change without a purchase screen. Check: manual on device.
- [ ] AC3 (R3): Given a folder with an M4B (embedded chapters and cover) and an MP3 folder book, when scanned, then both show chapters and covers and play, matching the original APK. Check: manual comparison on device.
- [x] AC4 (R4): Given a finished book, when Play is pressed, then it starts from the beginning. Check: `VoicePlayerTest` and emulator.
- [x] AC5 (R4): Given a book loaded in the player, when it is marked as completed or not started, then the player follows. Check: emulator (completed).
- [x] AC6 (R4): Given a book with repeat on, when the app restarts, then it still repeats. Check: `VoicePlayerTest` and emulator.
- [x] AC7 (R5): Given bookmarks, when exported from a book or from Settings as text or CSV, then the saved file lists each in book order with chapter, position and date. Check: `BookmarkFileTest` and emulator.
- [x] AC8 (R6): Given the dark theme with AMOLED black on, then screen backgrounds are pure black. Check: emulator screenshots.
- [ ] AC9 (R7): Given a book with chapters, when the chapter list opens, then each row has no cover and at most two lines with the duration top right. Check: device.
- [ ] AC10 (R8): Given the player, when the bookmark button is tapped, then a bookmark is added and a toast confirms it (AC17), with no dialog; when held, the bookmark list opens. Check: `BookPlayViewModelTest` (passed) and device.
- [ ] AC11 (R9): Given a bookmark, then the list shows its position as m:ss.t and both export formats as h:mm:ss.mmm. Check: `FormatTimeKtTest`, `BookmarkFileTest` (passed) and device.
- [ ] AC12 (R10): Given the bookmark list, when a sort order is picked, then the menu marks it and the list reorders without leaving the screen. Check: device.
- [x] AC13 (R11): Given a text or CSV file exported by this app, when imported in Settings, then each bookmark is added to the library book with the same title (ignoring case and spacing; the author breaks ties) at the same position, and books not in the library are skipped. When imported from a book's list, its entries for that book are added, or every entry when the file holds a single book. The result lists each skipped book (title, author, bookmark count) and, per matched book, each bookmark that is past its end (skipped), names a chapter the book lacks, lies beyond the length of its chapter, or lands in a different chapter (these three are imported at their position in the book). Check: `BookmarkImportTest` and emulator.
- [x] AC14 (R11): Given a file already imported, when imported again, then no bookmark is added. A bookmark within 2 seconds of an existing one in the same book, with the same name ignoring case or with either untitled, counts as a duplicate; an untitled existing bookmark takes the imported name. A message reports added, renamed and skipped counts. Check: `BookmarkImportTest` and emulator.
- [x] AC15 (R12): Given the bookmark list, when + is tapped, then a bookmark is added with no dialog; when a bookmark is held, then a rename dialog opens with its name, or empty with the chapter name as a hint if never named, and confirming an empty box restores the default name; swiping right deletes, swiping left does nothing. Check: emulator.
- [x] AC16 (R13): Given bookmarks added from the player since the list was last shown, when the list opens, then they are at the bottom, marked new, scrolled into view; after leaving and reopening, or picking a sort order, they are in sorted order. Same for bookmarks added with +. Check: `NewBookmarksTest`, `BookmarkOrderTest` and emulator.
- [x] AC17 (R14): Given the player, when the bookmark button is tapped three times, then three toasts read "Bookmarked" with each position as m:ss.t, the tenth faded, on a shade of the screen background in light, dark and AMOLED; each closes after about 4 seconds; tapping one moves playback to its position and keeps playing, and the toast stays. In the bookmark list the tenth is faded and "Just now" is in the accent color. Check: `BookPlayViewModelTest`, `FormatTimeKtTest` and emulator.
- [x] AC18 (R15): Given a portrait phone (1080x2400), then the cover spans about 88% of the width with 24 dp margins; the speed dialog's slider has no dots and its buttons, the speed in the bar and the remaining time read 1.0x, 1.5x, 2.0x with dots. Check: emulator.
- [x] AC19 (R16): Given a 3-minute book of three 1-minute chapters at 2.0x, then the player and the chapter list show each chapter as 0:30, the chapter list header reads remaining / 1:30, and the library halves the remaining time; given bookmarks in a chapter, then the chapter list shows their count in faded text in the start margin, updated when one is added from the player. Check: `FormatTimeKtTest`, `ChapterBookmarkCountsTest` and emulator.
- [x] AC20 (R17): Given the player paused at a bookmarked position, when the bookmark button is tapped, then no bookmark is added and the toast reads "Already bookmarked" with no Undo; at a new position the toast has Undo, and tapping it closes the toast and the bookmark is gone from the list. A bookmark a millisecond from an existing one is added. Check: `BookmarkRepoTest`, `BookmarkDuplicatesTest`, `BookPlayViewModelTest` and emulator.
- [x] AC21 (R18): Given a folder book of a wide MP4, a tall MP4 and an MP3, when it is opened, then the first frame shows before play, full width and top anchored; the tall one keeps its shape, and the MP3 shows the cover. At 2.0x picture and position agree within a second; sound goes on in the background, into the next file, and the picture is current on return. A video the device cannot decode plays with the cover. Check: `BookVideoTest`, `MediaAnalyzerTest` and emulator.
- [x] AC22 (R18): Given a playing video book, when the player is closed, then the mini player shows the moving video, and its still picture when paused; opening the player again, or letting go of a half back swipe, shows the video there. A book not loaded yet shows its cover. Check: emulator.
- [x] AC23 (R19): Given a playing video or audio book, when the screen is turned both ways, then the activity and the video decoder are not recreated and the picture is there right after the turn; a paused video keeps its picture. Check: emulator (`logcat -b all`, screen recording).
