---
id: 2026-12-10-migrate-toolchain-and-libraries
title: Migrate the toolchain and retired libraries
date: 2026-12-10
kind: decision
summary: Gradle 9.9, JDK 25, Kotlin 2.5; Metro, Media3 scanner, Navigation3 and Coil 3 replace retired libraries; billing removed; own application id.
tags: [build, dependencies, edition]
decided-by: agent
---

# Migrate the toolchain and retired libraries

## Context
4.1.1 could not be built: ffmpeg-kit-audio 6.0-2 and the RuStore billing 5.1.1 artifacts return 404.
The owner asked to migrate first, then build the full edition.
Their note on frameworks left the choice open: "If appropriate, you may migrate to better frameworks".

## Decision
Take the versions upstream Voice 26.12.4 ships together, and its replacements where the code matches:
- Dagger, Anvil and kapt became Metro. Anvil does not support the K2 compiler.
- FFmpegKit became Media3 `MetadataRetriever` plus Voice's MP4 and Matroska parsers.
- Conductor preview, reimagined, accompanist and material-dialogs became Navigation3 and Compose.
- Coil 2 became Coil 3.
- Billing, product flavors, publishing scripts and the edition switch were deleted.
- Application id `local.playbook.full`, signed with the local debug key.

## Alternatives considered
- Rebase onto Voice: loses PlayBook's own interface.
- An ffmpeg-kit fork: keeps a native dependency that only read metadata. Playback was always Media3, so no playable format is lost.
- Keep the id `com.goodwy.audiobooklite`: our signature differs, so it could not install over the original anyway.

## Evidence
- Verified: unit tests, lint, debug and release builds pass; see `docs/HANDOFF.md` for what was and was not run.
- Verified: KSP 2.3.15 incremental builds fail with "Number of loaded files in snapshots differs" when a dependency module changes; turned off.
- Verified: the Android emulator exits 139 here without hardware acceleration.

## Consequences
- The build installs beside the original and cannot import its library or positions.
- The back stack is saved as parcelables, so a new destination needs `@Parcelize`.
