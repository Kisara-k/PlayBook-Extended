# playbook-app

Personal full-edition build of the PlayBook audiobook player (GPL-3.0 fork of Voice) with bug fixes and new features. Branch `main` starts at upstream tag `4.1.1`, but versions are our own from 1.0.0. Remote `origin` is the public fork Kisara-k/PlayBook-Extended; `upstream` is Goodwy/PlayBook, never push to it.

## Commands
JDK 25 (Gradle runs on it) and an Android SDK named by `sdk.dir` in the git-ignored `local.properties`.
- Build: `./gradlew.bat :app:assembleDebug` or `:app:assembleRelease` (output in `app/build/outputs/apk/`)
- Install: `adb install -r <apk>`
- Test: `./gradlew.bat testDebugUnitTest`
- Verify: `./gradlew.bat testDebugUnitTest :app:assembleRelease :app:lintDebug`

## Rules
- Requirements and acceptance criteria only in `docs/SPEC.md`, design only in `docs/ARCHITECTURE.md`; link, don't restate.
- Meaningful change: follow `docs/DEVELOPMENT.md`. Over 3 substantive files: plan first. Over 3 relevant files or a broad survey: delegate read-only exploration.
- Done means the check ran; report command and result. Label claims verified, reported, proposed or unknown.
- Commit, branch and merge locally without asking. With a remote, push finished, verified work (ordinary pushes only); force, delete or mirror pushes need approval.
- Record decisions and failed approaches in `docs/history/`. Update `docs/HANDOFF.md` before stopping; on resuming, read it and confirm `git status`.

## Read on demand
- `docs/README.md` maps every document, including the plan.
