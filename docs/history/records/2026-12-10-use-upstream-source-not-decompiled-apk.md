---
id: 2026-12-10-use-upstream-source-not-decompiled-apk
title: Use upstream source, not decompiled APK
date: 2026-12-10
kind: decision
summary: Build from published GPL source at tag 4.1.1 instead of decompiling; APK is the Lite build, full edition is a source switch.
tags: [source, edition]
decided-by: agent
---

# Use upstream source, not decompiled APK

## Context
The task was to turn `playbook-4-1-1.apk` into editable source. The APK is R8-minified.
The owner left the route open: "if you are using it directly from the source without decompiling the APK".

## Decision
Use https://github.com/Goodwy/PlayBook at tag `4.1.1` (commit 650cb7c) with its history. Build the
full edition from it by setting the source's own switch, `is_pro_app`, to true.

## Alternatives considered
- Decompile with jadx or apktool: loses names, comments and build files, and cannot give a clean rebuild.
- Rebase onto current upstream Voice: not rejected, to be assessed before modernization.

## Evidence
- Verified: the APK has package `com.goodwy.audiobooklite`, version 4.1.1, Kotlin 2.1.10, AGP 8.8.0, `is_pro_app=false`, app name `PlayBook`, all consistent with the tag.
- Verified: the release asset `app-github-libre-release-lite-411.apk` has the same byte size. Hash not compared; no build from source has been compared with the APK.
- Reported (web search): the paid edition is a separate Play app, `com.goodwy.audiobook`. Whether it differs beyond the source's `TODO` switches is unknown.

## Consequences
- GPL-3.0 applies to the whole project.
- The APK is kept outside the repository for behavior comparison (`data-manifest.toml`).
