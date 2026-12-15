---
id: 2026-12-12-bookmarks-use-live-position
title: Bookmarks take the player's live position
date: 2026-12-12
kind: decision
summary: Bookmarks read the position from the MediaController, to the millisecond; the list shows tenths and exports milliseconds.
tags: [bookmarks, player]
decided-by: agent
supersedes: []
related: []
commits: []
---

# Bookmarks take the player's live position

## Context
The owner wanted bookmark positions to the millisecond, shown in the list and in exports.
`Bookmark.time` was already stored in milliseconds, but bookmarks were made from the book's stored
position, which `PositionUpdater` writes only every 400 ms while playing. A bookmark could lag the
real position by up to 0.4 s.

## Decision
- `PlayerController.withLivePosition` reads the position from the MediaController when that book is
  loaded, and falls back to the stored position otherwise. Used by the quick bookmark, the named
  bookmark and the sleep timer bookmark. No schema change.
- The bookmark list shows a tenth of a second, truncated (`4:58.3`), via `formatTimeFraction`.
- Both export formats show milliseconds; CSV keeps hours so spreadsheets read it as a time
  (`0:04:58.379`).

## Alternatives considered
- Writing the stored position more often: costs a database write every few milliseconds and still
  lags.
