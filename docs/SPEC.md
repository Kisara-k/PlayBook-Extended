---
status: draft
updated: 2026-12-10
---

# Specification: playbook-app

Required product behavior: what must be true and why, not how. Design is in
[ARCHITECTURE.md](ARCHITECTURE.md), work in [PLAN.md](PLAN.md). Requirements and acceptance criteria
exist only here; other documents refer to their ids (R1, AC1). Lasting behavior only; refine a
covered requirement in place.

## Objective
A personal build of the PlayBook 4.1.1 audiobook player, in its full (unlocked) edition, that can be
changed from source to fix bugs and add features.

## Functional requirements
- R1 (P1): The app must build from this repository on Windows and install on an Android 8.0+ device.
- R2 (P1): The build must behave as the full edition: every paid option usable, no purchase prompts required.
- R3 (P1): It must keep the 4.1.1 behavior: library scanning, chapters, covers, playback, bookmarks, sleep timer, widget, Android Auto.
- R4 (P2): Reported defects chosen by the owner must be fixed. [NEEDS CLARIFICATION: which bugs have you hit?]
- R5 (P3): Owner-chosen features must be added. [NEEDS CLARIFICATION: which features?]

## Constraints
- GPL-3.0 (`LICENSE.md`): keep the license and notices; any copy given to others needs its source and a note that it was modified.
- minSdk 26, as in the original.

## Out of scope
- Publishing to any app store, or distributing builds under the original author's identity.

## Acceptance criteria
Observable and checkable; each names the requirement it covers and how it is checked. Tick `[x]` only
after the check has been run.
- [ ] AC1 (R1): Given a clean checkout and the documented toolchain, when the debug build runs, then an APK is produced and launches on a device. Check: Gradle assemble, then install with `adb`.
- [ ] AC2 (R2): Given a fresh install, when Settings is opened, then theme and color options change without a purchase screen. Check: manual on device.
- [ ] AC3 (R3): Given a folder with an M4B (embedded chapters and cover) and an MP3 folder book, when scanned, then both show chapters and covers and play, matching the original APK. Check: manual comparison on device.
