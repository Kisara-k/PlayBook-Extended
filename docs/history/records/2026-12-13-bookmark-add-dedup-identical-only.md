---
id: 2026-12-13-bookmark-add-dedup-identical-only
title: Bookmark adding merges identical positions only
date: 2026-12-13
kind: decision
summary: The add duplicate window drops from 100 ms to 0; only a bookmark at the exact same position (same name rule) is not added again.
tags: [bookmarks]
decided-by: owner
owner-words: "then remove this handling only identical this time" (2026-12-13)
supersedes: [2026-12-13-bookmark-undo-and-add-dedup]
related: [2026-12-13-bookmark-import-and-list-gestures]
commits: []
---

# Bookmark adding merges identical positions only

## Context
Adding a bookmark merged with one within 100 ms (the shown tenth of a second). The owner pointed out
that 100 ms is audible in speech (part of a syllable) and chose to merge only identical positions.

## Decision
- `ADD_DUPLICATE_WINDOW_MS` is 0: only a bookmark at the exact same position in the same chapter file,
  with a compatible name, is returned instead of added. That still catches the common case, repeat
  taps while paused.
- Accidental double taps while playing (about 100 to 250 ms apart) now each add a bookmark; Undo on
  the toast removes the extra one.
- Everything else in 2026-12-13-bookmark-undo-and-add-dedup stands: the shared `isDuplicateBookmark`
  rule, import's 2 s window, the mutex, and "Already bookmarked" without Undo.
