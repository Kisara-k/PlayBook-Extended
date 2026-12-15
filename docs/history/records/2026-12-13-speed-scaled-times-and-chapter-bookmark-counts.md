---
id: 2026-12-13-speed-scaled-times-and-chapter-bookmark-counts
title: Speed-scaled times, chapter bookmark counts, sleep button first
date: 2026-12-13
kind: decision
summary: Listening times divide by the book's speed (positions stay in audio time); chapter list shows per-chapter bookmark counts in the start margin; sleep and speed buttons swapped.
tags: [player, ui, bookmarks, speed]
decided-by: owner
owner-words: "to match the time when playback speed is applied (to be based on that speed)" (2026-12-13)
supersedes: []
related: [2026-12-13-player-layout-and-speed, 2026-12-13-bookmark-toasts]
commits: []
---

# Speed-scaled times, chapter bookmark counts, sleep button first

## Context
The owner listens at about 1.55x and wanted every time in the player to read as listening time, as
the remaining time already did. They also wanted each chapter's bookmark count in the chapter list
and the sleep timer button where the speed button was.

## Decision
- `listeningTimeMs` (common) divides by the speed. Scaled: slider position and chapter length, the
  chapter list's lengths, its remaining / total header, and the library's remaining time.
- Not scaled: bookmark positions, the jump-to-position dialog and the book details dialog. These name
  places in the audio (or are file metadata), and bookmark exports and imports use audio time.
- The chapter list showed `endMs` as a chapter's length, which is only right when each file has one
  chapter; it now shows `durationMs`.
- Bookmark counts come from a Room flow (`BookmarkRepo.bookmarksFlow`), so a bookmark added in the
  player shows at once. A bookmark counts for the mark that holds its position, using the player's
  own `markForPosition`.
- The count sits in a 20 dp slot replacing the row's 16 dp start padding (names lose about 6 dp),
  faded with the same alpha as a bookmark's tenths (`FRACTION_ALPHA`, now public); rows without
  bookmarks show nothing.
- Who chose what: the owner asked for speed-scaled times; keeping bookmark positions and the dialogs
  in audio time, and how counts are shown, were the agent's choices.

