---
updated: 2026-12-10
branch: migrate/modern-toolchain
history: [2026-12-10-migrate-toolchain-and-libraries]
plan: docs/PLAN.md
---

# Handoff

Current development state, written so a different person or coding agent can continue without the
previous conversation. Overwrite it at each handoff (git keeps earlier versions). Durable decisions
go to `docs/history/`, not here.

## Goal
Deliver what [SPEC.md](SPEC.md) specifies. Next: checkpoint C1 in [PLAN.md](PLAN.md).

## Constraints
- Requirements are in [SPEC.md](SPEC.md); design in [ARCHITECTURE.md](ARCHITECTURE.md).

## State
- [verified] Debug and release APKs build; unit tests and lint pass.
- [verified] On the JVM (Robolectric, debug code): onboarding, player and unlocked theme settings render, back works.
- [verified] The new scanner read tags and chapters from real MP3, M4A, OGG and Opus files, and covers from MP3 and M4A.
- [unverified] Nothing has run on a device: real playback, folder picking, cover cropping, the widget, Android Auto, and the minified release build.

## Done since last handoff
- Toolchain and library migration, billing removal, trimming (see the history record).

## In progress
- Nothing.

## Working tree
- Branch `migrate/modern-toolchain`, not merged.

## Next steps
1. PLAN.md T1.
2. Ask the owner which bugs and features to take (PLAN.md open questions).

## Blockers and open questions
- The Android emulator needs a hypervisor, which is off on this PC; software emulation crashes (exit 139). A phone over USB works instead.

## Relevant files and records
- Plan: [PLAN.md](PLAN.md). Specification: [SPEC.md](SPEC.md). Architecture: [ARCHITECTURE.md](ARCHITECTURE.md). History: [history/INDEX.md](history/INDEX.md).

## Run and verify
Commands are listed under Commands in [../AGENTS.md](../AGENTS.md); they are not repeated here.
Last verification run: 2026-12-10, 135 tests, 0 failed, 4 skipped; release build and lint passed.

## Gotchas
- The 4 skipped tests: three Room migration tests cannot run on Windows, one live web test is ignored (cover search is broken).
- KSP runs non-incrementally on purpose (`gradle.properties`).
- The app id is `local.playbook.full`, so it cannot read the original app's data.
