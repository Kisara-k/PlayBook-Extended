---
id: 2026-12-13-bookmark-undo-and-add-dedup
title: Undo on bookmark toasts, no duplicate bookmarks when adding
date: 2026-12-13
kind: decision
summary: Toast gets an Undo text button (not X or trash); adding a bookmark within 100 ms of one in the same chapter returns the existing one, using the import duplicate rule with its own window.
tags: [bookmarks, player, ui]
decided-by: owner
owner-words: "So I think an undo would work best. And additionally, also do deduplication on bookmark creation" (2026-12-13)
supersedes: []
related: [2026-12-13-bookmark-toasts, 2026-12-13-bookmark-import-and-list-gestures]
commits: []
---

# Undo on bookmark toasts, no duplicate bookmarks when adding

## Context
The owner wanted a way to take back a bookmark from its toast, and taps at a position already
bookmarked (for example while paused) created identical bookmarks.

## Decision
- An Undo text button, as Material snackbars do: an X reads as "close" and a trash can as an
  ambiguous delete. Undo deletes the bookmark, forgets it as new, and closes the toast. Tapping the
  rest of the toast still goes to the bookmark.
- One duplicate rule, `isDuplicateBookmark` in the data module, used by import and by
  `BookmarkRepo.addBookmarkAtBookPosition`: within a window and the same name (normalized) or either
  untitled. Import keeps 2 s (files and devices round differently); adding uses 100 ms, the tenth of a
  second positions are shown at, so taps that would read the same merge but quick deliberate taps
  still add. A hundredth was rejected: while playing two taps are never that close, and paused taps
  are 0 ms apart, so it would only matter for positions the user cannot tell apart anyway.
- Adding compares within the bookmark's own chapter file and is serialized with a mutex, so two quick
  taps cannot both miss each other.
- A tap that finds an existing bookmark shows "Already bookmarked" with no Undo, since undoing would
  delete a bookmark the tap did not make. The bookmark list's + scrolls to the existing one.
- Who chose what: the owner chose Undo and deduplication on add; the 100 ms window and the details of
  the duplicate rule were the agent's, which the owner left open ("as appropriate").

## Rejected
- Changing the import window to a tenth of a second: exports round positions, and re-imports
  would then add near copies.
