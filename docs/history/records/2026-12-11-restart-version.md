---
id: 2026-12-11-restart-version
title: Restart the version at 1.0.0
date: 2026-12-11
kind: decision
summary: Own version numbers from 1.0.0 while the version code keeps rising; the unpublished 4.2.0 was rewritten out of history.
tags: [release, versioning, git]
decided-by: agent
supersedes: []
related: [2026-12-10-migrate-toolchain-and-libraries]
commits: []
---

# Restart the version at 1.0.0

## Context
The project moved onto the owner's public fork, Kisara-k/PlayBook-Extended. Continuing upstream's
numbers (4.2.0) would look like a release of the original app.
The owner asked for a new number: "search the web if it should be 0 point something or 1 point".

## Decision
- Version name 1.0.0, version code 413.
- Rewrite the local, never pushed commits so that none carries 4.2.0. Upstream's commits are unchanged.
- `master` became `main` on the fork and locally.

## Alternatives considered
- 0.1.0: Semantic Versioning keeps 0.y.z for initial development. This app is a mature, usable one.
- Version code 1: Android refuses to install a lower code over the existing build (412).
