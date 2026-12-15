---
doc: DEV-PLAN
approval: gate G2 — signatures in docs/gates/approvals.json
---

# Development plan — lrep-web-renewal

> **버전**: 1.0
> **작성일**: 2026-12-14
> **선행**: [REQUIREMENTS-SPEC.md](../requirements/REQUIREMENTS-SPEC.md) (G1 approved 2026-12-14, [G1 record](../gates/G1-2026-12-14.md))
> **상태**: DRAFT. It becomes APPROVED (G2) when the PM and the Architect sign.

---

## 1. 프로젝트 개요

| 항목 | 내용 |
|------|------|
| 프로젝트명 | lrep-web-renewal: LREP renewed on coach v1.20 (option D) |
| 기간 | Design: 2026-12-14 → G2 2027-01-25 (REQ-C-SCHED-001). Build: from 2027-01-26; dates are forecast (see Schedule) |
| Sprint 수 | Design phase: 6 weeks (sprint 0). Build: 7 sprints of 2 weeks (forecast) |
| 범위 | MVP A: scenarios 1–2 up to G2; 21 screens; 65 MVP API routes; 8 Epics JOB-001..008. Later: 7 screens, 12 routes (REQ-F-LATER-001..004) |
| 적용 표준 | coach v1.20.7, profile `standard`, with the option D structure exceptions (REQ-C-STRUCT-001, REQ-C-KIT-001) |

## 2. 기술 스택 (ADR-001 결정)

| 영역 | 선정 | 근거 ADR |
|------|------|---------|
| 언어 / 런타임 | Java 21 (backend), TypeScript (frontend), Node ≥ 20.9 `.mjs` (CLI) | [ADR-001](adr/ADR-001-tech-stack.md) |
| 프레임워크 | Spring Boot 3.5 (Spring Web); React 19 + Vite + Tailwind 3.4 | ADR-001 |
| DB | None: files + git | ADR-001 |
| 메시징 | 해당 없음 | — |
| 빌드 | Gradle Kotlin DSL (backend), npm (frontend, CLI) | ADR-001 |
| CI/CD | GitHub Actions L2 on PRs to `dev` | ADR-001 |
| 컨테이너 | 해당 없음: a local process on each machine, bound to 127.0.0.1 | ADR-001 |

## 3. 아키텍처 개요

See [architecture-overview.md](architecture-overview.md) and [threat-model.md](threat-model.md). The core components are the React SPA, the Spring REST API, the process gateway (`lrep`, `claude`, `git`, Chromium) and the workspace file store.

## Stack (ADR-001)

Candidate A of ADR-001: Spring Boot 3.5 / Java 21 backend, React 19 + Vite + TypeScript + Tailwind 3.4 frontend, `lrep` Node CLI kept, no DB, hosted on 127.0.0.1.

## Build order (one menu group at a time)

The routes of PROPOSAL 부록 C, grouped by the Epic they serve. The final route-to-Epic mapping is fixed by the API contracts (REQ-F-CONTRACT-001) before G2.

| Order | Epic | Menu part | Routes (부록 C areas) | Count |
|-------|------|-----------|----------------------|-------|
| 1 | JOB-008 Platform | Platform | Files `fs`, `files`; Settings and machine `settings`, `health`, `models`, `agents` | 6 |
| 2 | JOB-002 Starting | 1 Starting | Setup ×11 (`setup/*`); `team` | 12 |
| 3 | JOB-003 Understand | 2 Processing | Legacy ×5; Groups and scope ×2; Security ×2; `protect` | 10 |
| 4 | JOB-001 Overview | Overview | `start`, `next`, `activity`, `changes`, `my-work` | 5 |
| 5 | JOB-004 Decide and specify | 2 Processing | Decisions ×5; Jobs ×6 | 11 |
| 6 | JOB-005 Design | 2 Processing | Design ×2; Screens ×7; Gates `gates` | 10 |
| 7 | JOB-007 Agents and runs | Agents & runs | Runs ×9; `reviews` | 10 |
| 8 | JOB-006 Standard check | 3 Final | `harness` | 1 |
| | | | **Total** | **65** |

## Schedule

The design phase is committed to the PM's G2 target. Build dates are a forecast, and are replaced by the PM's per-unit estimates and LREP's measured pace on the Schedule page, as lrep-web does (`lrep/lib/schedule.mjs:6-9,41`).

### Design phase (sprint 0) — to G2

| Week | Dates | Work | Exit |
|------|-------|------|------|
| W1 | 2026-12-14 → 12-18 | Skills 01–02; G1 signed (2026-12-14). Skill 03: ADR-001, DEV-PLAN, TEST-PLAN, architecture overview, threat model, risk register | Skill 03 docs on `dev` |
| W2 | 12-21 → 12-24 | API contracts for Platform, Starting and Understand (28 routes), drafted from what the legacy declares (`lrep/lib/contract.mjs:1-4`) | Contracts reviewed |
| W3 | 12-28 → 12-31 | API contracts for the other 37 routes; screen designs begin | 65 / 65 routes in a contract (REQ-F-CONTRACT-001, REQ-F-COV-001) |
| W4 | 2027-01-04 → 01-08 | Screen designs 1–11 of 21 (REQ-F-SCREEN-001) | Accepted by a person |
| W5 | 01-11 → 01-15 | Screen designs 12–21 | 21 / 21 accepted (KPI 4) |
| W6 | 01-18 → 01-22 | Legacy coverage closed; Standard check with no FAIL; G2 record prepared (hashes) | G2 ready |
| — | **2027-01-25** | **G2 signed: PM + Architect** | Gate G2 |

### Build phase (forecast, after G2)

| Sprint | Dates (forecast) | Scope | DoD |
|--------|------------------|-------|-----|
| S1 | 2027-01-26 → 02-05 | Foundation + JOB-008 Platform ([sprint-1-tasks.md](sprint-1-tasks.md)) | CI green on Windows 11 and macOS 14; REQ-NF-SEC-001 tests pass; 6 platform routes at parity |
| S2 | 02-08 → 02-19 | JOB-002 Starting | 12 routes at parity; onboarding rehearsal ≤ 15 min (REQ-NF-USE-001) |
| S3 | 02-22 → 03-05 | JOB-003 Understand | 10 routes at parity; 5,000-file analysis ≤ 10 min (REQ-NF-SCALE-001) |
| S4 | 03-08 → 03-19 | JOB-001 Overview + JOB-004 Decide and specify | 16 routes at parity |
| S5 | 03-22 → 04-02 | JOB-005 Design | 10 routes at parity |
| S6 | 04-05 → 04-16 | JOB-007 Agents and runs + JOB-006 Standard check | 11 routes at parity |
| S7 | 04-19 → 04-30 | Hardening: E2E TOP 5, performance, security tests, skill 05 review | 65 / 65 routes at parity; 7-dimension ≥ 90; no CVSS ≥ 7.0 |

Holidays follow the team calendar. The PM moves dates on the Schedule page, not in this file, so the G2 signature is not invalidated.

## Team

As PROPOSAL §8 (people), with the agents of the coach Team-with-Leader model.

| 역할 | 인원 | 이름 | 주 책임 |
|------|------|------|--------|
| PM | 1 | 짠티 (Neo Chanthy) | Approvals G1/G2/G3, scope, schedule targets, owner decisions |
| Tech Lead / Architect | 1 | 짠티 (Neo Chanthy) | ADR approval, Epic spec acceptance, G2 signature (`samePerson` WARN, REQ-F-GATE-003) |
| Developers | 2 | Named by the Team Lead in the team roster (`README.md:31`) | Own and review the Epics; review agent output |
| QA | part-time | Named at the gate | TEST-PLAN review; E2E TOP 5 |
| InfoSec | part-time | 짠티 for egress (EGRESS-20261214-01, `samePerson` WARN) | AI egress; G3 security signature |
| Operations | at G3 | Named at G3 | G3 signature; cut-over from the legacy |

Agent teams. Each team writes only in its own directories.

| 팀 | 에이전트 | Leader | Write 디렉터리 |
|----|---------|--------|----------------|
| Build | backend-developer ×2, frontend-developer, code-reviewer | code-reviewer | `backend/`, `frontend/`, `lrep/` |
| Validation | qa-engineer, security-auditor, code-reviewer | security-auditor | `backend/src/test/`, `frontend/src/**/*.test.*`, `reviews/`, `mapping/trace/` |
| Docs | docs-writer, trace-mapper | docs-writer | `docs/`, `README.md`, `ONBOARDING.md` |

LLM assignment: Claude Code (Team account) for every agent. Cross-validation in skill 05 uses OpenAI Codex, which needs a separate egress approval EGRESS-…-02 (state file, skill 05 pre-answer).

## Risks and mitigations

Full register: [risk-register.md](risk-register.md) (18 entries). TOP 3:

1. **RISK-012: behaviour lost in the rewrite from Next.js to Spring Boot (H/H).** Every route gets an OpenAPI contract before G2, and a parity test against the running lrep-web in the sprint that builds it. A route is not done until its parity case passes.
2. **RISK-001: hidden legacy behaviour (H/H).** Legacy coverage gates G2 (REQ-F-COV-001). Each controller cites its legacy source with `// source: lrep-web file:line`.
3. **RISK-016: 65 contracts and 21 screen designs in 6 weeks, over the year-end holidays (H/M).** Contracts first (W2–W3), screens next (W4–W5), with a weekly status to the PM. If W3 ends with fewer than 65 contracts, the PM decides in W4 whether to move the G2 target.

## 9. 품질 목표

| 지표 | 목표 |
|------|------|
| 단위 테스트 커버리지 (라인) | ≥ 80% (backend JaCoCo; frontend and CLI Vitest v8) |
| 단위 테스트 커버리지 (브랜치) | ≥ 70% |
| Parity | 65 / 65 MVP routes |
| 7 차원 자체 평가 | ≥ 90 |
| CVSS ≥ 7.0 결함 | 0 at G3 |
| Standard check / 07 | No FAIL; option D WARNs accepted (KPI 5) |

## 10. 의사소통 / 결재

| 게이트 | 시점 | 결재자 | 산출물 |
|--------|------|--------|--------|
| G1 분석 | Skill 2 done — **signed 2026-12-14** | PM | Scope + Epics JOB-001..008 ([record](../gates/G1-2026-12-14.md)) |
| G2 설계 | Skill 3 done — target 2027-01-25 | PM + Architect | ADR-001, DEV-PLAN, TEST-PLAN, API contracts, accepted screen designs (`lrep/lib/signoff.mjs:30`) |
| Sprint review | End of each sprint | PM | Sprint log in `docs/reports/` |
| G3 릴리즈 | Skill 5 done (later cycle) | PM + Security + Operations | Quality gates, parity, security findings (`lrep/lib/signoff.mjs:31`) |

Weekly status goes to the PM; a short summary goes to management every two weeks (PROPOSAL §12).

## 11. 백업 / 롤백 정책

- The workspace and this repository are backed up through git, pushed at least daily (REQ-NF-OPS-001).
- The legacy lrep-web keeps running until G3 (REQ-C-OPS-001). Rollback means using lrep-web again; no data migration is needed, because both read the same workspace files.
- `main` changes only by a `--no-ff` merge from `dev` after the PM confirms (CLAUDE.md §6).

## 12. 금융권 추가 항목

해당 없음: `regulated: false`, no PII, no keys, no external channel (state file `security`).

---

**G2 결재 (설계 게이트)**
| 일자 | 결재자 | 의견 | 상태 |
|------|--------|------|------|
| | PM 짠티 (Neo Chanthy) | | PENDING |
| | Architect 짠티 (Neo Chanthy) | `samePerson` WARN | PENDING |
