# Documentation map

Each fact lives in exactly one document. Link to it instead of copying it. One deliberate exception:
the root [README.md](../README.md) repeats the prerequisites and the install and run commands from
`AGENTS.md`, so a person can start the project from it. It holds no status or other changing facts.

| Document | Holds | Update when |
|---|---|---|
| [SPEC.md](SPEC.md) | Required behavior: objective, requirements, constraints, acceptance criteria | Requirements change (with the user's agreement) |
| [ARCHITECTURE.md](ARCHITECTURE.md) | How it is built: components, dependencies, interfaces, design decisions (current outcome) | The design changes |
| [PLAN.md](PLAN.md) | What is being done: tasks, checkpoints, open questions (to do and in progress only) | At each checkpoint |
| [HANDOFF.md](HANDOFF.md) | Where the work stands right now and how to resume | Before stopping work |
| [history/](history/README.md) | Why things are as they are: dated, append-only records with an index | After a significant decision or finding |
| [DEVELOPMENT.md](DEVELOPMENT.md) | Command and verification convention, conditional rules, optional tooling | The workflow changes |

How they differ: the specification says what must be true; the architecture says how it is arranged
now; the plan says what to do next; the handoff says what is true right now; the history keeps the
reasoning over time, including decisions that were later superseded.
