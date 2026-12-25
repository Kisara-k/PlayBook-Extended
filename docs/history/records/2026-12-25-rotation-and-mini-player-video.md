---
id: 2026-12-25-rotation-and-mini-player-video
title: Rotation without a restart, video in the mini player
date: 2026-12-25
kind: decision
summary: Rotation recreated the activity and with it the video decoder; the activity now handles it itself, and the mini player shows the loaded video.
tags: [player, video, playback, ui, bug]
decided-by: owner
owner-words: "while the video is playing, do show it playing in this place" (2026-12-25)
related: [2026-12-23-video-books]
commits: []
---

# Rotation without a restart, video in the mini player

## Context
Turning the phone during a video showed the default cover, then black, for about a second. Cause, seen
in the emulator's log: Android recreated the activity, which ended the collection of
`PlayerController.video`, turned the video track off and on, and created a new decoder. The owner asked
for that to stop, for audio too, and for the video in the mini player. How is the agent's choice.

## Decision
- `MainActivity` declares `configChanges` for orientation, size and keyboard. Compose lays itself out
  again, and the player and decoder never notice. The library and Settings read `LocalConfiguration`,
  as their automatic grid depends on the screen width.
- The video track goes off 2 s after its last viewer left, not at once. This also covers restarts that
  remain (such as a theme change) and moving between the player and the library.
- `PlayerController` is app-scoped. With one `MediaController` per screen, the closing screen would
  clear the surface the opening screen had just set.
- The mini player shows the video cropped to its cover square, playing or paused, only for a book
  already in the player: it does not load one. It does not keep the screen on.

## Consequences
- The mini player decodes video while the library is visible, which costs battery there.
- Only the mini player bar has it; the round play button styles show no cover and so no video.
- Not checked on a phone's hardware decoder.
