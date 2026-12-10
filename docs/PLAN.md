---
status: active
updated: 2026-12-10
---

# Plan

The current implementation plan: work still to do or in progress. Requirements are in
[SPEC.md](SPEC.md) and design in [ARCHITECTURE.md](ARCHITECTURE.md). Completed work is recorded in
[HANDOFF.md](HANDOFF.md) and `history/`, not kept here; replace this plan when it is done.

## Objective
A buildable full-edition debug APK with 4.1.1 behavior (R1 to R3). Migrations and fixes come after.

## Tasks
`needs` lists task ids that must finish first. Tick a task only after its check has passed.
- [ ] T1 Install JDK 17 and Android SDK command-line tools (platform 35, build tools, platform-tools); add `local.properties` with `sdk.dir` - needs: owner approval; done when: `gradlew.bat help` succeeds; verify: that command
- [ ] T2 Replace the unavailable `com.arthenica:ffmpeg-kit-audio` (try Media3 metadata parsing first, else a maintained fork) - needs: T1; done when: scanner builds and AC3 files parse; verify: scanner tests and AC3
- [ ] T3 Remove Play and RuStore billing and the purchase screens (RuStore artifact returns 404) - needs: T1; done when: no billing dependency or permission remains; verify: assemble
- [ ] T4 First debug build and device check - needs: T2, T3; done when: AC1 to AC3 pass; verify: `gradlew.bat :app:assembleGithubLibreDebug`, unit tests, `adb install`
- [ ] T5 Modernize, one step per commit: Gradle, AGP, Kotlin, Media3 first; then kapt/Anvil to KSP or Metro; then material-dialogs and Conductor to Compose - needs: T4; done when: each step builds and passes tests; verify: same as T4
- [ ] T6 Fix chosen bugs and add chosen features (R4, R5) - needs: T4; done when: each has a criterion in SPEC.md that passes; verify: per criterion

## Checkpoints
- C1 after T4: the app builds, tests pass, and the full edition runs on a device.

## Open questions
- Which bugs and features matter (R4, R5)? Unconfirmed candidates from upstream issues (Goodwy/PlayBook): playback stops at file boundaries (#127, #137), sleep timer (#131, #138), online cover search (#141, #115), M4B not playing (#123), playback continues after Bluetooth disconnect (#153).
- Keep `applicationId` `com.goodwy.audiobooklite` or use an own id? A self-signed build cannot update an installed original; an own id installs beside it.
- Before T5: compare with current upstream Voice (release 26.12.4), which may already have solved some bugs and migrations.
