---
id: JOB-004
title: Decide and specify
status: specified
source: group:decide-specify
group: decide-specify
domain: decide-specify
owner: "짠티 (Neo Chanthy)"
routes: []
tables: []
decisions: []
tests: [TC-001-04, TC-001-05]
---

> Epic for the menu group **2 Processing · Decide & specify** (REQUIREMENTS-SPEC §5.1, E-04). Screens: Owner decisions, Epics & jobs, Legacy coverage. Routes: 부록 C "Decisions" (5), "Jobs" (6), "Reviews" (1). Legacy read through the masked copy only.

## Behavior today

- Agents raise owner decisions; only a person resolves them (`docs/OPERATING_MODEL.md:145,156`).
- One Epic job per confirmed in-scope menu group, `JOB-NNN` with status `discovered` → `specified` → `in_progress` → `implemented` → `verified` (`lrep/lib/epic.mjs:114-133`, `lrep/lib/workspace.mjs:21,98-105`); acceptance criteria carry REQ-IDs (`lrep/lib/harness.mjs:108`).
- The Tech Lead accepts each Epic spec, bound to the exact text (`lrep/lib/reviews.mjs:2-4,70-75`); G1 waits for every in-scope Epic (`lrep/lib/signoff.mjs:225-236`).
- Legacy coverage lists every function of the renewed part; G1 waits until each is specified or dropped by an answered decision (`README.md:34`).

## Acceptance criteria

- REQ-F-DEC-001: Owner decisions are raised by agents and resolved only by a person.
- REQ-F-JOB-001: One Epic per in-scope menu group with REQ-IDs.
- REQ-F-JOB-002: The Tech Lead accepts each Epic spec before G1.
- REQ-F-COV-001: Legacy coverage gates G1 and G2.
- REQ-C-HUMAN-001: Human-only actions stay human-only.

## Tests

- TC-001-04 (G1 refused while an Epic is unaccepted), TC-001-05 (parity of the 12 routes).

## Design

- Pages: Owner decisions, Epics & jobs, Legacy coverage. Contracts: 12 routes (skill 03 / G2).

## Not carried over

- None.
