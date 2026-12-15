---
id: 2026-12-13-bookmark-toasts
title: Bookmark toasts, one per bookmark
date: 2026-12-13
kind: decision
summary: The player's "Bookmark added" snackbar became a themed toast per bookmark with its position, tap to go there; faded tenths shared with the list.
tags: [bookmarks, ui, player]
decided-by: owner
owner-words: "It should show for as many bookmarks that are added individually, and also it should match the light or dark theme appropriately." (2026-12-13)
supersedes: []
related: [2026-12-12-bookmarks-use-live-position, 2026-12-13-bookmark-import-and-list-gestures]
commits: []
---

# Bookmark toasts, one per bookmark

## Context
Tapping the player's bookmark button showed a Material snackbar, "Bookmark added". Tapping several
times showed only one: the view effect flow had a one-slot buffer and its collector was suspended in
`showSnackbar`, so further `tryEmit` calls were dropped. The snackbar used inverse colors (light in
the dark theme) and could not be tapped.

## Decision
- A toast per bookmark, stacked above the snackbar host, each closing after the short snackbar time
  (4 s, lengthened by the accessibility timeout setting); beyond four, the oldest give way.
- Text "Bookmarked m:ss.t" (string `bookmark_added_at`). Tapping seeks to the bookmark and resumes
  playback if it was playing, as tapping it in the bookmark list does; the toast stays until its time.
- Colors: the screen background tinted 10% toward the text color, no border, so the toast sits
  close to the app background in the light, dark and AMOLED themes. Derived rather than
  `surfaceContainer*`, which the custom scheme leaves at Material defaults. Tried first and
  replaced at the owner's request: `surfaceVariant` (too far from the background, too tall at 14 dp
  vertical padding, now 9), then an `outlineVariant` border (too distinct).
- The tenth of a second is drawn at 40% alpha of the text color, by one shared helper used by the
  list and the toast. "Darker" is read as "less prominent": in the light theme it is lighter.
- The bookmark effect is sent with `emit`, and the battery snackbar runs in its own coroutine, so
  no effect is dropped or held back.
- Translations of the old `bookmark_added` were removed; other languages show the English text until
  translated.

## Rejected
- Queuing snackbars one after another: five taps would take 20 seconds to show.
- Replacing the current snackbar on each tap: only the last bookmark would be confirmed.
