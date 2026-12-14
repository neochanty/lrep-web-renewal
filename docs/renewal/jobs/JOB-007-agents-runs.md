---
id: JOB-007
title: Agents and runs
status: specified
source: group:agents-runs
group: agents-runs
domain: agents-runs
owner: "짠티 (Neo Chanthy)"
routes: []
tables: []
decisions: []
tests: [TC-001-01, TC-002-04]
---

> Epic for the menu group **Agents & runs** (REQUIREMENTS-SPEC §5.1, E-07). Screens: Agent console, Runs monitor (Schedule is later). Routes: 부록 C "Runs" (9). Legacy read through the masked copy only.

## Behavior today

- Agent runs start the Claude Code CLI locally (`claude -p … --output-format stream-json`) with a per-run budget (`src/lib/server/claude-stream.ts:3`, `src/lib/server/config.ts:12`).
- Agent steps run from buttons; the Runs monitor shows status, cost per run and today's spend (`README.md:11`).
- Every agent run has a review: accept, or request changes applied in the same session (`README.md:32`).
- Runs and `lrep` commands are recorded append-only in `.lrep/runs/*.jsonl`, `.lrep/history.jsonl` and `.lrep/runs/blocked.jsonl` (`docs/OPERATING_MODEL.md:176,184,188-189`).

## Acceptance criteria

- REQ-F-RUN-001: Claude Code CLI runs with a per-run budget.
- REQ-F-RUN-002: Agent console and Runs monitor with spend.
- REQ-F-RUN-003: Every run has a review.
- REQ-F-RUN-004: Append-only run ledger, history and blocked actions.
- REQ-C-COST-001: USD 5 per run; no monthly cap.
- REQ-NF-OPS-002: Run logs are kept in git for the life of the project.

## Tests

- TC-001-01, TC-002-04 (parity of the 9 Runs routes).

## Design

- Pages: Agent console, Runs monitor. Contracts: 9 routes (skill 03 / G2).

## Not carried over

- None in this Epic. (Schedule screen is later — REQ-F-LATER-002.)
