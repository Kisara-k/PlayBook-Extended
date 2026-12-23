---
id: 2026-12-23-video-books
title: Video files are audiobooks, their video replaces the cover
date: 2026-12-23
kind: decision
summary: The player shows a file's video at the top instead of the cover; decoded only while the player screen is visible, so background listening stays sound only.
tags: [player, video, playback, ui, scanner]
decided-by: owner
owner-words: "if there's a video, instead of showing the cover, it should show the video anchored to the top without black bars" (2026-12-23)
related: [2026-12-13-player-layout-and-speed]
commits: []
---

# Video files are audiobooks, their video replaces the cover

## Context
MP4, MKV and WebM files already scanned as books, but the player had no video renderer. The owner asked
for video in place of the cover, with everything else unchanged. The choices below are the agent's.

## Decision
- Media3 stays the only engine. The UI hands a `TextureView` to the existing `MediaController`; no new
  library. A `SurfaceView` would ignore the rounded corners and screen transitions.
- The video track is off by default and on only while the player screen is visible. ExoPlayer otherwise
  keeps decoding to a placeholder surface with the screen off. On the emulator the app used about 47% CPU
  with the video shown and 5% in the background.
- `setBackBuffer(0, true)` keeps the last keyframe, meant to let the video come back without a gap in the sound.
- Opening a video book loads it paused, so its picture shows before the first play. Other books still
  load on their first action. The content type decides, so a sound-only `.mp4` also loads early.
- A video that fails to decode is turned off for that file and the sound goes on (`VideoErrorFallback`).
- Portrait: full width below the app bar, square corners. Landscape: in the cover's place, rounded.
- The screen stays on while a video plays.

## Alternatives considered
- Storing "has video" in the database: needs a migration for something the player already knows.
- `media3-ui` / `media3-ui-compose`: a dependency for one view.

## Consequences
- Library, notification and widget still show the cover, or the default art for a video without one.
- Subtitles are not shown.
