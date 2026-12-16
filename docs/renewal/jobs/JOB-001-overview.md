---
id: JOB-001
title: Overview
status: specified
source: group:overview
group: overview
domain: overview
owner: "짠티 (Neo Chanthy)"
routes: []
tables: []
decisions: []
tests: [TC-001-01, TC-001-05]
---

> Epic for the menu group **Overview** (REQUIREMENTS-SPEC §5.1, E-01). Screens: Workflow, Status report, My work. Routes: 부록 C "Start and overview" (6). Legacy read through the masked copy only (EGRESS-20261214-01).

## Behavior today

- The left menu has the sections Overview, 1 Starting, 2 Processing, 3 Final, Agents & runs, with fixed item names, order, icons and part labels with progress (`src/lib/server/workspace-adapter.ts:160-163,166-204`).
- Evolve mode hides "12 start questions" and shows "Function coverage" (`workspace-adapter.ts:179,184`).
- The current step is always in the top bar and opens the page where it is done; the Workflow page lists every step with who does it (`README.md:29`).
- Status report shows the project state computed from files; My work shows each person's queue (`README.md:11,31`).

## Acceptance criteria

- REQ-F-NAV-001: The left menu is reproduced exactly as lrep-web defines it.
- REQ-F-NAV-002: Evolve mode hides "12 start questions" and labels "Legacy coverage" as "Function coverage".
- REQ-F-OVW-001: Workflow page lists every step with who does it; the current step is in the top bar.
- REQ-F-OVW-002: Status report shows the live project state computed from files.
- REQ-F-OVW-003: My work shows each person their own queue.
- REQ-NF-PERF-002: Page load P95 < 2 s.

## Tests

- TC-001-01 (UC-001 normal flow) and TC-001-05 (parity of the 6 "Start and overview" routes against lrep-web).

## Design

- Pages: Workflow, Status report, My work. Contract: [`design/contracts/overview.json`](../../features/lrep-web-renewal/design/contracts/overview.json) (W3). It covers 5 MVP route files and 7 operations (5 GET, 2 POST): `start`, `next`, `activity`, `changes`, `my-work`. Appendix C's sixth "Start and overview" route, `team`, is contracted in `starting.json` (JOB-002, DEV-PLAN §5). Checked against the legacy baseline with 0 missing and 0 extra ([parity W3](../../features/lrep-web-renewal/mapping/contract-legacy-parity-w3.md)); draft for G2 (skill 03).

## Not carried over

- None.
