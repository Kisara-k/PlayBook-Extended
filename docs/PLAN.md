---
status: active
updated: 2026-12-11
---

# Plan

The current implementation plan: work still to do or in progress. Requirements are in
[SPEC.md](SPEC.md) and design in [ARCHITECTURE.md](ARCHITECTURE.md). Completed work is recorded in
[HANDOFF.md](HANDOFF.md) and `history/`, not kept here; replace this plan when it is done.

## Objective
Confirm the migrated build on a device, then fix bugs and add features.

## Tasks
`needs` lists task ids that must finish first. Tick a task only after its check has passed.
- [ ] T1 Finish the device check on a phone (the emulator check is done) - needs: a phone; done when: AC2 and AC3 pass, and Bluetooth disconnect and Android Auto behave; verify: manual, by the criteria
- [ ] T2 Fix chosen bugs and add chosen features (R4, R5) - needs: T1; done when: each has a criterion in SPEC.md that passes; verify: per criterion

## Checkpoints
- C1 after T1: the full edition runs on a device; merge `migrate/modern-toolchain` into `main`.

## Open questions
- Which bugs and features matter (R4, R5)?
  - Verified here: online cover search gets no token from DuckDuckGo, so it finds nothing (the ignored `CoverApiTest`).
  - Reported upstream (Goodwy/PlayBook), not reproduced: playback stops at file boundaries (#127, #137; a two-file MP3 book crossed fine here), sleep timer (#131, #138), M4B not playing (#123; a generated M4B played fine here), playback continues after Bluetooth disconnect (#153).
