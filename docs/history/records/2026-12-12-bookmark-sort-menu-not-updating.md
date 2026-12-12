---
id: 2026-12-12-bookmark-sort-menu-not-updating
title: Bookmark sort menu did not show the picked order
date: 2026-12-12
kind: finding
summary: The sort choice was read from a plain Pref, not Compose state, so the menu redrew only when the list order changed.
tags: [bookmarks, ui, bug]
supersedes: []
related: [2026-12-12-bookmarks-use-live-position]
commits: []
---

# Bookmark sort menu did not show the picked order

## Context
Picking a sort order in the bookmark list worked (the setting was saved), but the menu kept showing
the old choice until the screen was opened again.

## Finding
`BookmarkViewModel` passed `sortingBookmarkPref.value` to the view state. A `Pref` is not Compose
state, so changing it does not redraw the screen. The screen redrew only because `bookmarks`
changed; when re-sorting left the order the same (for example sorting by name when no bookmark has
a title, since name sorting used the raw title), nothing redrew.

## Fix
- The chosen order is a `mutableStateOf` in the view model, saved to the pref as before.
- Name sorting uses the name the list shows: the title, or the chapter name for untitled bookmarks,
  then position.
- After a sort the list scrolls to its first item.
