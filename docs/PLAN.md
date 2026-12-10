---
status: active
updated: 2026-12-11
---

# Plan

The current implementation plan: work still to do or in progress. Requirements are in
[SPEC.md](SPEC.md) and design in [ARCHITECTURE.md](ARCHITECTURE.md). Completed work is recorded in
[HANDOFF.md](HANDOFF.md) and `history/`, not kept here; replace this plan when it is done.

## Objective
Confirm the build on a phone, then merge it.

## Tasks
`needs` lists task ids that must finish first. Tick a task only after its check has passed.
- [ ] T1 Finish the device check on a phone (the emulator check is done) - needs: a phone; done when: AC2 and AC3 pass, and Bluetooth disconnect and Android Auto behave; verify: manual, by the criteria

## Checkpoints
- C1 after T1: the full edition runs on a device; merge `migrate/modern-toolchain` into `main`.

## Open questions
- Known and left alone:
  - Renaming the file being listened to resets that book to its start, because files are identified by their path.
  - The scheduled sleep timer starts only from the player screen, not from a headset, notification or widget.
  - Online cover search finds nothing (not a priority).
  - Reported upstream (Goodwy/PlayBook), not reproduced: playback stops at file boundaries (#127, #137), M4B not playing (#123), playback continues after Bluetooth disconnect (#153).
