---
id: JOB-006
title: Standard check
status: specified
source: group:standard-check
group: standard-check
domain: standard-check
owner: "짠티 (Neo Chanthy)"
routes: []
tables: []
decisions: []
tests: [TC-002-01]
---

> Epic for the menu group **3 Final · Standard check** (REQUIREMENTS-SPEC §5.1, E-06). Screen: Standard check (Delivery & proof, Quality gates and Ship readiness are later). Routes: shares 부록 C "Gates and standard". Legacy read through the masked copy only.

## Behavior today

- Standard check validates the workspace against the harness standard and writes `docs/.harness-state.yaml`, `mapping/trace/requirements-trace.csv` (REQ-ID → Epic → legacy citations → endpoints → parity → new code) and `reviews/standard-validation-{YYYYMMDD}.md` (`lrep/lib/harness.mjs:3-4,252-256`).
- It checks that every Epic has REQ-IDs in its acceptance criteria (`lrep/lib/harness.mjs:108`).

## Acceptance criteria

- REQ-F-STD-001: Standard check writes the state, trace and review files; approved option D exceptions show as WARN.
- REQ-C-STRUCT-001: lrep-web folder structure kept; only docs/requirements added.

## Tests

- TC-002-01 (Standard check has no FAIL before G2).

## Design

- Page: Standard check. Contract: [`design/contracts/standard-check.json`](../../features/lrep-web-renewal/design/contracts/standard-check.json) (W3). It covers 1 route file (`harness`) and 2 operations (1 GET, 1 POST). Checked against the legacy baseline with 0 missing and 0 extra ([parity W3](../../features/lrep-web-renewal/mapping/contract-legacy-parity-w3.md)); draft for G2 (skill 03). `gates` is in the `design` contract (JOB-005, DEV-PLAN §5).

## Not carried over

- None in this Epic. (Delivery & proof, Quality gates, Ship readiness & release are later — REQ-F-LATER-002.)
