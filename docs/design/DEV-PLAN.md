---
doc: DEV-PLAN
approval: gate G2 — signatures in docs/gates/approvals.json
---

# Development plan — lrep-web-renewal

> **Version**: 1.1 (draft)
> **Written**: 2026-12-14; updated 2026-12-16 with the PM answers (sets A, C, D)
> **Preceded by**: [REQUIREMENTS-SPEC.md](../requirements/REQUIREMENTS-SPEC.md) (G1 approved 2026-12-14, [G1 record](../gates/G1-2026-12-14.md))
> **Status**: DRAFT. It becomes APPROVED (G2) when the PM and the Architect sign.

---

## 1. Project overview

| Item | Content |
|------|------|
| Project | lrep-web-renewal: LREP renewed on Spring Boot + React, run by coach v1.20 (decision D, revised by AMB-006) |
| Period | Design: 2026-12-14 → G2 2027-01-25 (REQ-C-SCHED-001). Build: from 2027-01-26; dates are forecast (see Schedule) |
| Sprints | Design phase: 6 weeks (sprint 0). Build: 7 sprints of 2 weeks (forecast) |
| Scope | MVP A: scenarios 1–2 up to G2; 21 screens; 8 Epics JOB-001..008. API routes: **78 = 65 MVP + 13 later**, counted in the local legacy on 2026-12-16 (`protect` MVP and `autopilot` later by AMB-001; `build` later by AMB-004). Later: 7 screens, 13 routes (REQ-F-LATER-001..005) |
| Standard | coach v1.20.7, profile `standard`. Repository documents follow §5.3.1 (AMB-006); the only approved exception is C2, the agent kit copied into each workspace (REQ-C-KIT-001, 07 WARN accepted). Documents are in English, headings included (AMB-007) |

## 2. Technology stack (ADR-001 decision)

| Area | Choice | ADR |
|------|------|---------|
| Language / runtime | Java 21 (backend), TypeScript (frontend), Node ≥ 20.9 `.mjs` (CLI) | [ADR-001](adr/ADR-001-tech-stack.md) |
| Framework | Spring Boot 3.5 (Spring Web); React 19 + Vite + Tailwind 3.4 | ADR-001 |
| DB | None: files + git | ADR-001 |
| Messaging | 해당 없음 | — |
| Build | Gradle Kotlin DSL (backend), npm (frontend, CLI) | ADR-001 |
| CI/CD | GitHub Actions L2 on PRs to `dev` | ADR-001 |
| Container | 해당 없음: a local process on each machine, bound to 127.0.0.1 | ADR-001 |
| Security (team identity data, AMB-008) | Handling of team names and work e-mails | [ADR-002](adr/ADR-002-security.md) (required by skill 01 §6; written in W2) |

## 3. Architecture overview

See [architecture-overview.md](architecture-overview.md) and [threat-model.md](threat-model.md). The core components are the React SPA, the Spring REST API, the process gateway (`lrep`, `claude`, `git`, Chromium) and the workspace file store.

## 4. Stack (ADR-001)

Candidate A of ADR-001: Spring Boot 3.5 / Java 21 backend, React 19 + Vite + TypeScript + Tailwind 3.4 frontend, `lrep` Node CLI kept, no DB, hosted on 127.0.0.1.

## 5. Build order (one menu group at a time)

The routes of PROPOSAL appendix C, grouped by the Epic they serve. A route file can hold more than one operation (method). The final route-to-Epic mapping is fixed by the API contracts (REQ-F-CONTRACT-001) before G2; operation counts for orders 4–8 are fixed by the W3 contracts.

| Order | Epic | Menu part | Routes (appendix C areas) | Route files | Operations |
|-------|------|-----------|----------------------|-------|-------|
| 1 | JOB-008 Platform | Platform | Files `fs` GET, `files` GET; Settings and machine `settings` GET + POST, `models` ×2, `health` GET, `agents` GET | 6 | 8 |
| 2 | JOB-002 Starting | 1 Starting | Setup ×11 (`setup/create`, `forget`, `git`, `git-init`, `hook-install`, `join`, `open`, `suggest`, `tool`, `trust`, `update-tool`); `team` ×2 | 12 | 13 |
| 3 | JOB-003 Understand | 2 Processing | Legacy ×5 (`asset`, `file`, `render`, `screen`, `search`); `groups/confirm`; `scope` ×2; `security` ×2; `security/leads` ×2; `protect` ×2 | 10 | 14 |
| | | | **W2 subtotal** | **28** | **35** |
| 4 | JOB-001 Overview | Overview | `start`, `next`, `activity`, `changes`, `my-work` | 5 | W3 |
| 5 | JOB-004 Decide and specify | 2 Processing | Decisions ×5; Jobs ×6 | 11 | W3 |
| 6 | JOB-005 Design | 2 Processing | Design ×2; Screens ×7; Gates `gates` | 10 | W3 |
| 7 | JOB-007 Agents and runs | Agents & runs | Runs ×9; `reviews` | 10 | W3 |
| 8 | JOB-006 Standard check | 3 Final | `harness` | 1 | W3 |
| | | | **W3 subtotal** | **37** | W3 |
| | | | **MVP total** (28 + 37) | **65** | 35 + W3 |
| — | Later (not built in this release) | — | REQ-F-LATER-003 (12, with `autopilot`) + REQ-F-LATER-005 (`build`, AMB-004) | 13 | — |
| | | | **All route files** (65 + 13) | **78** | |

## 6. Schedule

The design phase is committed to the PM's G2 target. Build dates are a forecast, and are replaced by the PM's per-unit estimates and LREP's measured pace on the Schedule page, as lrep-web does (`lrep/lib/schedule.mjs:6-9,41`).

### 6.1 Design phase (sprint 0) — to G2

| Week | Dates | Work | Exit |
|------|-------|------|------|
| W1 | 2026-12-14 → 12-18 | Skills 01–02; G1 signed (2026-12-14). Skill 03: ADR-001, DEV-PLAN, TEST-PLAN, architecture overview, threat model, risk register | Skill 03 docs on `dev` |
| W2 | 12-21 → 12-24 | (a) Document migration to §5.3.1 under `docs/features/lrep-web-renewal/` (AMB-006; `git mv`, link check, G1 path note; RISK-020). (b) Full legacy analysis from the masked copy, with the baseline date and source signature recorded (RISK-019). (c) ADR-002 security (AMB-008). (d) API contracts for Platform, Starting and Understand: **28 route files, 35 operations** in `design/contracts/platform.json` (8), `starting.json` (13) and `understand.json` (14). Contracts are made from the masked-copy baseline route files (`x-source` file:line), not from what `lrep/lib/contract.mjs` declares alone | Migration checked; baseline recorded; ADR-002 drafted; 35 operations with 0 differences in the legacy-vs-contract check |
| W3 | 12-28 → 12-31 | API contracts for the other 37 route files; screen designs begin | 65 / 65 routes in a contract (REQ-F-CONTRACT-001, REQ-F-COV-001) |
| W4 | 2027-01-04 → 01-08 | Screen designs 1–11 of 21 (REQ-F-SCREEN-001). **W4 check**: the PM reviews contracts, analysis and screen progress and decides whether to move the G2 target | Accepted by a person; W4 decision recorded |
| W5 | 01-11 → 01-15 | Screen designs 12–21 | 21 / 21 accepted (KPI 4) |
| W6 | 01-18 → 01-22 | Legacy coverage closed; Standard check with no FAIL; G2 record prepared (hashes, the legacy-vs-contract check table with 0 differences for all 65 MVP routes, the legacy baseline date and source signature) | G2 ready |
| — | **2027-01-25** (target; the W4 check decides whether to move it) | **G2 signed: PM + Architect** (`samePerson` WARN); the sprint 1 task list is confirmed at G2 | Gate G2 |

### 6.2 Build phase (forecast, after G2)

| Sprint | Dates (forecast) | Scope | DoD |
|--------|------------------|-------|-----|
| S1 | 2027-01-26 → 02-05 | **HARD CONDITION first (task S1-00, PM AMB-012):** before any sprint 1 work, the Worklyn reference is refreshed without the folder filter, CR-001 and CR-002 are re-checked, a new baseline hash is recorded, and the affected contracts and screen specs are updated; no sprint 1 code before that. Then Foundation + JOB-008 Platform ([sprint-1-tasks.md](sprint-1-tasks.md), confirmed at G2). The build copies `lrep/` from the legacy and needs `lrep/bin` (CR-002 D4, RISK-021) | S1-00 done (new baseline hash recorded; CR-001 and CR-002 re-checked); CI green on Windows 11 and macOS 14; REQ-NF-SEC-001 tests pass; 6 platform routes (8 operations) at parity |
| S2 | 02-08 → 02-19 | JOB-002 Starting | 12 routes (13 operations) at parity; onboarding rehearsal ≤ 15 min (REQ-NF-USE-001) |
| S3 | 02-22 → 03-05 | JOB-003 Understand | 10 routes (14 operations) at parity; 5,000-file analysis ≤ 10 min (REQ-NF-SCALE-001) |
| S4 | 03-08 → 03-19 | JOB-001 Overview + JOB-004 Decide and specify | 16 routes at parity |
| S5 | 03-22 → 04-02 | JOB-005 Design | 10 routes at parity |
| S6 | 04-05 → 04-16 | JOB-007 Agents and runs + JOB-006 Standard check | 11 routes at parity |
| S7 | 04-19 → 04-30 | Hardening: E2E TOP 5, performance, security tests, skill 05 review | 65 / 65 routes at parity against the frozen baseline; 7-dimension ≥ 90; no CVSS ≥ 7.0 |

Sprint route totals: 6 + 12 + 10 + 16 + 10 + 11 = 65. Holidays follow the team calendar. The PM moves dates on the Schedule page, not in this file, so the G2 signature is not invalidated.

## 7. Team

As PROPOSAL §8 (people), with the agents of the coach Team-with-Leader model.

| Role | People | Name | Main responsibility |
|------|------|------|--------|
| PM | 1 | 짠티 (Neo Chanthy) | Approvals G1/G2/G3, scope, schedule targets, owner decisions; approves the document migration, archiving and any change to the legacy baseline (CQ3) |
| Tech Lead / Architect | 1 | 짠티 (Neo Chanthy) | ADR approval, Epic spec acceptance, G2 signature (`samePerson` WARN, REQ-F-GATE-003) |
| Developers | 2 | Named by the Team Lead in the team roster (`README.md:31`) | Own and review the Epics; review agent output |
| QA | part-time | Named at the gate | TEST-PLAN review; E2E TOP 5 |
| InfoSec | part-time | 짠티 for egress (EGRESS-20261214-01, `samePerson` WARN) | AI egress; ADR-002; G3 security signature |
| Operations | at G3 | Named at G3 | G3 signature; cut-over from the legacy |

Agent teams. Each team writes only in its own directories.

| Team | Agents | Leader | Write directories |
|----|---------|--------|----------------|
| Build | backend-developer ×2, frontend-developer, code-reviewer | code-reviewer | `backend/`, `frontend/`, `lrep/` |
| Validation | qa-engineer, security-auditor, code-reviewer | security-auditor | `backend/src/test/`, `frontend/src/**/*.test.*`, the feature's `reviews/` and `mapping/` |
| Docs | docs-writer, trace-mapper | docs-writer | `docs/`, `README.md`, `ONBOARDING.md` |

LLM assignment: Claude Code (Team account) for every agent. Cross-validation in skill 05 uses OpenAI Codex, which needs its own egress record EGRESS-…-02 (state file, skill 05 pre-answer).

## 8. Risks and mitigations

Full register: [risk-register.md](risk-register.md) (RISK-001..020). TOP 3:

1. **RISK-012: behaviour lost in the rewrite from Next.js to Spring Boot (H/H).** Every route gets an OpenAPI contract before G2, checked against the legacy with 0 differences, and a parity test against lrep-web at the frozen baseline in the sprint that builds it. A route is not done until its parity case passes.
2. **RISK-001: hidden legacy behaviour (H/H).** Legacy coverage gates G2 (REQ-F-COV-001). Each controller cites its legacy source with `// source: lrep-web file:line`. RISK-019 (M/H) keeps the target fixed: the baseline signature catches later legacy changes, which become PM-approved change requests.
3. **RISK-016: 65 contracts and 21 screen designs in 6 weeks, over the year-end holidays, with the migration, legacy analysis and ADR-002 also in W2 (M/H).** Contracts first (W2–W3), screens next (W4–W5), with a weekly status to the PM. The W4 check decides whether to move the G2 target.

## 9. Quality targets

| Metric | Target |
|------|------|
| Unit test coverage (line) | ≥ 80% (backend JaCoCo; frontend and CLI Vitest v8) |
| Unit test coverage (branch) | ≥ 70% |
| Legacy-vs-contract check | 0 differences for every contract operation (KPI 3) |
| Parity | 65 / 65 MVP routes against the frozen baseline |
| 7-dimension self-assessment | ≥ 90 |
| CVSS ≥ 7.0 defects | 0 at G3 |
| Standard check / 07 | No FAIL; WARNs accepted only for C2 and AMB-007; no structure WARN or FAIL (KPI 5) |

## 10. Communication / approvals

| Gate | When | Signers | Deliverables |
|--------|------|--------|--------|
| G1 analysis | Skill 2 done — **signed 2026-12-14** | PM | Scope + Epics JOB-001..008 ([record](../gates/G1-2026-12-14.md)) |
| G2 design | Skill 3 done — target 2027-01-25 (W4 check) | PM + Architect (`samePerson` WARN) | ADR-001, ADR-002, DEV-PLAN, TEST-PLAN, API contracts with the legacy-vs-contract check table (0 differences, 65 MVP routes), the legacy baseline (date and source signature), accepted screen designs, the sprint 1 task list (`lrep/lib/signoff.mjs:30`) |
| Sprint review | End of each sprint | PM | Sprint log |
| G3 release | Skill 5 done (later cycle) | PM + Security + Operations | Quality gates, parity, security findings (`lrep/lib/signoff.mjs:31`) |

Weekly status goes to the PM; a short summary goes to management every two weeks (PROPOSAL §12).

## 11. Backup / rollback policy

- The workspace and this repository are backed up through git, pushed at least daily (REQ-NF-OPS-001).
- The legacy lrep-web keeps running until G3 (REQ-C-OPS-001). Rollback means using lrep-web again; no data migration is needed, because both read the same workspace files.
- `main` changes only by a `--no-ff` merge from `dev` after the PM confirms (CLAUDE.md §6).

## 12. Financial-sector additional items

해당 없음: `regulated: false`, no customer data, no keys, no external channel (state file `security`). The only PII is limited team identity data (team names and work e-mails, AMB-008), handled as [ADR-002](adr/ADR-002-security.md) decides (REQ-NF-SEC-005).

---

**G2 approval (design gate)**
| Date | Signer | Comment | Status |
|------|--------|------|------|
| | PM 짠티 (Neo Chanthy) | | PENDING |
| | Architect 짠티 (Neo Chanthy) | `samePerson` WARN | PENDING |
