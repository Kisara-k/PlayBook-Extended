---
updated: 2026-12-10
branch: main
history: [2026-12-10-use-upstream-source-not-decompiled-apk]
plan: docs/PLAN.md
---

# Handoff

Current development state, written so a different person or coding agent can continue without the
previous conversation. Overwrite it at each handoff (git keeps earlier versions). Durable decisions
go to `docs/history/`, not here.

## Goal
Deliver what [SPEC.md](SPEC.md) specifies. First milestone: checkpoint C1 in [PLAN.md](PLAN.md).

## Constraints
- Requirements are in [SPEC.md](SPEC.md); design in [ARCHITECTURE.md](ARCHITECTURE.md).
- Installing the JDK and Android SDK needs the owner's approval.

## State
- [verified] Source at tag 4.1.1 on `main`; workspace docs added; `is_pro_app` set to true.
- [verified] `com.arthenica:ffmpeg-kit-audio:6.0-2` and the RuStore 5.1.1 artifact return 404 from their configured repositories.
- [unverified] Nothing has been built or run.

## Done since last handoff
- Project set up from the upstream source.

## In progress
- Nothing.

## Working tree
- Branch `main`.

## Next steps
1. PLAN.md T1, after approval.
2. Ask the owner the open questions in PLAN.md.

## Blockers and open questions
- No JDK 17 or Android SDK installed. JDK 25 cannot run Gradle 8.12.1.

## Relevant files and records
- Plan: [PLAN.md](PLAN.md). Specification: [SPEC.md](SPEC.md). Architecture: [ARCHITECTURE.md](ARCHITECTURE.md). History: [history/INDEX.md](history/INDEX.md).

## Run and verify
Commands are listed under Commands in [../AGENTS.md](../AGENTS.md); they are not repeated here.
Last verification run: none yet.

## Gotchas
- `app/build.gradle.kts` fails without a `local.properties` file.
- `signing/ci/` holds upstream's public CI key; do not use it for builds you rely on.
