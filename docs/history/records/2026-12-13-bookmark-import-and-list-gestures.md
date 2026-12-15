---
id: 2026-12-13-bookmark-import-and-list-gestures
title: Bookmark import, duplicate rules and list gestures
date: 2026-12-13
kind: decision
summary: Import reads our own text and CSV exports, matches books by normalized title and merges by position within 2 s; swipe right deletes, hold renames, new bookmarks sit at the bottom until re-sort or reopen.
tags: [bookmarks, import, ui]
decided-by: agent
supersedes: []
related: [2026-12-12-bookmarks-use-live-position, 2026-12-12-bookmark-sort-menu-not-updating]
commits: []
---

# Bookmark import, duplicate rules and list gestures

## Context
The owner asked for bookmark import that does not duplicate bookmarks on a repeated import (matching
by title was their suggestion, left to the agent), plus list changes: + adds without a dialog, hold renames, swipe right deletes
(a left swipe was deleting bookmarks during the back gesture), and new bookmarks shown at the bottom.

## Decisions
- **Formats**: only the files this app exports (text and CSV, R5). The position in the book is the
  key, so a rescan that moves chapter boundaries still lands bookmarks on the same moment; the
  chapter column only tells untitled bookmarks apart (the export names them after their chapter).
- **Book matching**: title compared after NFKC, lowercase and whitespace collapsing; author, then the
  most recently played book, breaks ties. Rejected: matching by file path or book id, which differ
  between devices and reinstalls (the app id changed in this fork). From a book's own list, a file
  holding a single book imports into that book whatever its title, as the user chose the book.
- **Duplicates**: same book, within 2 s, and the same name ignoring case, or either untitled.
  Exports keep milliseconds, so a re-import matches exactly; 2 s also absorbs a bookmark made twice by
  hand. Two different names at one moment are kept, as they are different notes. An untitled
  existing bookmark takes an imported name instead of getting a twin.
- **Result**: a dialog, not a toast, as Android shows only two lines of a toast and the
  "not in the library" count was cut off (seen on the emulator). It lists the books that matched
  none in the library (title, author, bookmark count) and, per matched book, bookmarks that do not
  fit it: past its end (skipped, counted apart from unmatched books), a chapter name the book lacks,
  a position beyond the chapter's length, or a position landing in another chapter. The last three
  are still imported at their position in the book and only reported; the file's chapter and
  position in chapter are used for checking, not placement.
- **Not built yet**: assigning an unmatched book to a library book by hand. The owner asked for the
  list first; the picker was deferred.
- **New bookmarks**: an in-memory, app-scoped `NewBookmarks` (data module) records bookmarks added
  from the player; the list takes them once when it opens. Bookmarks added in the list join them.
  They sit at the bottom, oldest first, marked "New", until a sort order is picked or the list is
  reopened; a process restart forgets them. Not persisted: "new since I last looked" has no meaning
  after the app was closed, per the owner's request.
- **Gestures**: swipe right deletes, swipe left does nothing (renaming moved to hold and the row
  menu). An empty rename restores the default (chapter) name.

Correction (2026-12-16): matching by title was the owner's suggestion, not their decision.

## Verification
On the emulator, the first quick bookmark after install once appeared without the "New" mark. It did
not recur in four later runs, one of them from a fresh process, so it was closed as passed.
