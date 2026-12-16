---
id: JOB-008
title: Platform
status: specified
source: group:platform
group: platform
domain: platform
owner: "짠티 (Neo Chanthy)"
routes: []
tables: []
decisions: []
tests: [TC-001-02, TC-001-05, TC-002-04]
---

> Cross-cutting Epic **Platform** (REQUIREMENTS-SPEC §5.1, E-08): the Spring Boot backend behind all 65 MVP routes, the lrep CLI bridge, local interfaces and the non-functional requirements. It also owns the `platform` menu-group routes: 6 route files, 8 operations — Appendix C "Files" (`fs` folder browser for the Setup page, `files` download of allow-listed evidence and renewal documents) and "Settings and machine" (`settings`, `models`, `health`, `agents`). The Files routes sit here, not in Understand (JOB-003), although REQUIREMENTS-SPEC §5.1 lists "Files (2)" under E-03 (questions-log Q-EPIC-MAP). During this renewal agents read the legacy lrep-web through the Worklyn reference under the S1 exception (AMB-009; file:line only), not through a masked copy.

## Behavior today

- Every MVP route answers as in lrep-web; the renewal replaces each Next.js route 1:1 with a Spring Boot REST controller (PROPOSAL 부록 C, BR-016, BR-046).
- The backend calls the `lrep` Node CLI as a local process (`README.md:28`); the workspace is shared through git (`README.md:31`); screen work drives Chromium through `playwright-core` (`lrep/lib/screencompare.mjs:503-519`).
- The console binds to 127.0.0.1 only and accepts writes only as same-origin JSON (`docs/OPERATING_MODEL.md:161`); guardrails as in `docs/OPERATING_MODEL.md:151-162`.

## Acceptance criteria

- REQ-F-API-001: The 65 MVP routes are Spring Boot controllers with a contract and a parity test.
- REQ-F-API-002: The backend calls the lrep CLI as a local process.
- REQ-F-API-003: The workspace is shared through git.
- REQ-F-API-004: Chromium via playwright-core.
- REQ-NF-PERF-001: API P95 < 1 s.
- REQ-NF-SEC-001: 127.0.0.1 only; loopback Host; same-origin JSON writes.
- REQ-NF-SEC-002: Guardrails kept 1:1.
- REQ-NF-SEC-004: Security profile standard.
- REQ-NF-AVAIL-001: Availability not applicable (local tool).
- REQ-NF-OPS-001: Git backup pushed at least daily.
- REQ-NF-OPS-AUDIT-001: Legal audit-log retention not applicable.
- REQ-C-PRIO-001: lrep-web wins structure and features; coach governs process.
- REQ-C-ROUTE-001: Keep/drop decisions only for the 65 MVP routes.
- REQ-C-EGRESS-001: AI egress approval before G1; AI reads the masked copy only.
- REQ-C-TECH-001: Preferred stack Spring Boot 3 + React 19; no Next.js; no DB.
- REQ-C-OPS-001: Legacy lrep-web runs until G3.
- REQ-C-SCHED-001: G2 target 2027-01-25.

## Tests

- TC-001-02 (Windows paths with spaces), TC-001-05 and TC-002-04 (parity of all 65 routes).

## Design

- Spring Boot 3 / Java 21 backend, React 19 + Vite frontend served on 127.0.0.1 (ADR-001 at skill 03). Contract: [`design/contracts/platform.json`](../../features/lrep-web-renewal/design/contracts/platform.json) (W2): 6 route files including Files (`fs`, `files`), 8 operations (6 GET, 2 POST), checked against the legacy baseline with 0 missing and 0 extra ([parity W2](../../features/lrep-web-renewal/mapping/contract-legacy-parity-w2.md)); draft for G2. The `checkRequest` / `requireWorkspace` guard of all 65 MVP routes becomes `LoopbackGuardFilter` + `WorkspaceInterceptor` in `com.kosign.lrep.web` with the same codes and texts (contract `x-guard`).

## Not carried over

- The 12 later routes, including `autopilot` (REQ-F-LATER-003, AMB-001 answered by the PM 2026-12-14).
