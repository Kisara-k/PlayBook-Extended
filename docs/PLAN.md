---
status: active
updated: 2026-12-13
---

# Plan

The current implementation plan: work still to do or in progress. Requirements are in
[SPEC.md](SPEC.md) and design in [ARCHITECTURE.md](ARCHITECTURE.md). Completed work is recorded in
[HANDOFF.md](HANDOFF.md) and `history/`, not kept here; replace this plan when it is done.

## Objective
Confirm the build on a phone.

## Tasks
`needs` lists task ids that must finish first. Tick a task only after its check has passed.
- [ ] T1 Finish the device check on a phone (the emulator check is done) - needs: a phone; done when: AC2 and AC3 pass, and Bluetooth disconnect and Android Auto behave; verify: manual, by the criteria
- [ ] T2 Device check of AC13 to AC16, and recheck the one emulator run where a quick bookmark was not marked new (history 2026-12-13-bookmark-import-and-list-gestures) - needs: a device

## Checkpoints
- C1 after T1: the full edition runs on a device.
- C2 after T2: bookmark import and list changes confirmed on a device.

## Open questions
- Known and left alone:
  - Renaming the file being listened to resets that book to its start, because files are identified by their path.
  - The scheduled sleep timer starts only from the player screen, not from a headset, notification or widget.
  - Online cover search finds nothing (not a priority).
  - Reported upstream (Goodwy/PlayBook), not reproduced: playback stops at file boundaries (#127, #137), M4B not playing (#123), playback continues after Bluetooth disconnect (#153).
