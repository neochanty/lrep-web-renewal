---
id: JOB-005
title: Design
status: specified
source: group:design
group: design
domain: design
owner: "짠티 (Neo Chanthy)"
routes: []
tables: []
decisions: []
tests: [TC-002-01, TC-002-02, TC-002-03, TC-002-04]
---

> Epic for the menu group **2 Processing · Design** (REQUIREMENTS-SPEC §5.1, E-05). Screens: Screen designs, API contracts, Stack & plans, Target architecture, Gates & signatures (Build and Parity are later). Routes: 부록 C "Design" (2), "Screens" (7), "Gates and standard" (2). Legacy read through the masked copy only.

## Behavior today

- Screen designs are drawn from what the legacy screen shows, viewed at three widths, changed by chat on a clicked element with the previous version kept, and accepted by a person; G2 needs every screen accepted (`README.md:35`).
- One API contract per in-scope route; G2 waits until every route is in a contract (`README.md:34`).
- Gates: G1 signed by PM; G2 by PM + Architect (`lrep/lib/signoff.mjs:28-32`). Each signature records a hash of the documents it approves and turns `changed` if they change; LREP never signs (`lrep/lib/signoff.mjs:1-4,34`). One person in several roles is flagged `samePerson` (`lrep/lib/signoff.mjs:366`).

## Acceptance criteria

- REQ-F-SCREEN-001: Screen designs are drawn from the legacy and accepted by a person.
- REQ-F-CONTRACT-001: One API contract per in-scope route.
- REQ-F-PLAN-001: Stack & plans holds ADR-001, DEV-PLAN and TEST-PLAN.
- REQ-F-ARCH-001: Target architecture page.
- REQ-F-GATE-001: G1 by PM; G2 by PM + Architect.
- REQ-F-GATE-002: Hash-bound signatures; LREP never signs.
- REQ-F-GATE-003: samePerson WARN.
- REQ-C-GATE-001: G1 = scope + Epics with REQ-IDs.

## Tests

- TC-002-01…TC-002-04 (UC-002).

## Design

- Pages: Screen designs, API contracts, Stack & plans, Target architecture, Gates & signatures. Contract: [`design/contracts/design.json`](../../features/lrep-web-renewal/design/contracts/design.json) (W3). It covers 10 MVP route files and 17 operations (10 GET, 7 POST): `design`, `contracts/[group]`, Screens ×7 (`screens`, `flows`, `reference/[name]/[...path]`, `render`, `shot`, `style`; `prototype`) and `gates`. Checked against the legacy baseline with 0 missing and 0 extra ([parity W3](../../features/lrep-web-renewal/mapping/contract-legacy-parity-w3.md)); draft for G2 (skill 03). `gate-steps` is a later route and is not contracted.

## Not carried over

- None in this Epic. (Build and Parity screens are later — REQ-F-LATER-002.)
