# playbook-app

Personal full-edition build of the PlayBook audiobook player (GPL-3.0 fork of Voice) with bug fixes and new features. Branch `main` starts at upstream tag `4.1.1`; remote `upstream` is Goodwy/PlayBook, never push to it.

## Commands
Not verified yet: no Android toolchain installed (`docs/PLAN.md` T1). Add each command here once it has run.
- Install: n/a until T1
- Run: n/a until T4
- Lint/format: n/a until T1
- Test: n/a until T1
- Verify (whole check set; scope to the change): n/a until T1

## Rules
- Requirements and acceptance criteria only in `docs/SPEC.md`, design only in `docs/ARCHITECTURE.md`; link, don't restate.
- Meaningful change: follow `docs/DEVELOPMENT.md`. Over 3 substantive files: plan first. Over 3 relevant files or a broad survey: delegate read-only exploration.
- Done means the check ran; report command and result. Label claims verified, reported, proposed or unknown.
- Commit, branch and merge locally without asking; never push unasked.
- Record decisions and failed approaches in `docs/history/`. Update `docs/HANDOFF.md` before stopping; on resuming, read it and confirm `git status`.

## Read on demand
- `docs/README.md` maps every document, including the plan.
