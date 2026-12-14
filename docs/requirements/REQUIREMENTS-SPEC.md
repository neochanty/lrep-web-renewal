# 요구사항 정의서 — lrep-web-renewal

> **버전**: 1.0
> **작성일**: 2026-12-14
> **선행**: [PROJECT-PROPOSAL.md](../planning/PROJECT-PROPOSAL.md) (APPROVED v1.0), [BUSINESS-REQUIREMENTS.md](../planning/BUSINESS-REQUIREMENTS.md) (BR-001–BR-055)
> **추적 매트릭스**: [requirements-matrix.csv](requirements-matrix.csv)
> **질의 로그**: [questions-log.md](questions-log.md)
> **Use cases**: [use-cases/](use-cases/)
> **상태**: **APPROVED (G1)** — 2026-12-14, 짠티 PM ([G1 record](../gates/G1-2026-12-14.md))

How this file was made:

- Process: coach v1.20 skill `02-define-requirements` (steps A–F); template `templates/requirements/REQUIREMENTS-SPEC.template.md`.
- Location: `docs/requirements/` instead of `docs/features/{feature}/requirements/` (option D; state file `sources.requirements`).
- **REQ-ID format is lrep-web's**: `REQ-F-<AREA>-NNN`, `REQ-NF-<AREA>-NNN`, `REQ-C-<AREA>-NNN`, so the renewed LREP's own checks recognise them (`lrep/lib/harness.mjs:25`, `lrep/lib/design.mjs:382`, `lrep/lib/contract.mjs:99`). Coach FR / NFR / CONST map to F / NF / C. NFR areas use coach skill 02 §2 (PERF, SEC, AVAIL, SCALE, USE, COMPAT, OPS).
- Legacy citations are `file:line` in lrep-web, read **only from the masked copy** (`lrep protect`, EGRESS-20261214-01). Most rows cite the BR they come from; the BR carries the legacy citation.
- `mapping/trace/requirements-trace.csv` is **not** written by hand. The lrep tool generates it from code and Epics (`lrep/lib/harness.mjs:252-256`).

---

## 1. 개요

본 문서는 Skill 1 의 기획서 / 비즈니스 요구사항을 Functional / Non-Functional / Constraint 3 분류로 구체화한 요구사항 정의서다.

- **MVP A = scenarios 1–2 up to G2** (BR-008, BR-009): **21 MVP screens**, **65 MVP API routes**, **12 later routes**. The route counts changed from the proposal's 64 / 11 / 2: the PM classified `protect` as MVP and `autopilot` as later (AMB-001, 2026-12-14).
- Scenario 3 (build, parity, release / G3), the 7 later screens and the 12 later routes are **Won't (this release)**.

### 1.1 분류 체계

| 분류 | 접두어 (lrep-web 형식) | coach 대응 | 설명 |
|------|----------------------|-----------|------|
| Functional Requirement | `REQ-F-<AREA>-NNN` | `FR-` | 시스템이 무엇을 해야 하는가 |
| Non-Functional Requirement | `REQ-NF-<영역>-NNN` | `NFR-<영역>-` | 어떤 품질 속성을 가져야 하는가 |
| Constraint | `REQ-C-<AREA>-NNN` | `CONST-<영역>-` | 절대 변경 불가 제약 |
| Use Case | `UC-NNN` | `UC-` | 시나리오 단위 사용 흐름 |

### 1.2 우선순위 (MoSCoW)

| 등급 | 의미 |
|------|------|
| Must | 본 릴리즈 필수 (MVP 또는 게이트에 필요) |
| Should | 본 릴리즈 권고 (기록된 결정으로 조정 가능 — 예: ADR-001 이 확정하는 스택) |
| Could | 가능하면 본 릴리즈, 아니면 다음 |
| Won't | 본 릴리즈 제외 (later cycle — BR "Later") |

### 1.3 검증 방법

`test` (자동 테스트 — 단위 / 통합 / E2E / parity), `measure` (측정), `review` (사람 검토).

---

## 2. Functional Requirements

Grouped by the Epic (menu part) they belong to — see §5.1 Epics for G1.

### 2.1 E-01 Overview (Workflow · Status report · My work)

| REQ-ID | 요구사항 | 출처 | 우선순위 | 검증 |
|--------|---------|------|---------|------|
| REQ-F-NAV-001 | The left menu is reproduced exactly as lrep-web defines it: sections Overview, 1 Starting, 2 Processing, 3 Final, Agents & runs; same item names, order, icons and part labels with progress (e.g. "Understand · 1/2"). | BR-011; `src/lib/server/workspace-adapter.ts:160-163,166-204` | Must | test (E2E) |
| REQ-F-NAV-002 | Evolve mode hides "12 start questions" and labels "Legacy coverage" as "Function coverage". | BR-014; `workspace-adapter.ts:179,184` | Must | test (E2E) |
| REQ-F-OVW-001 | Workflow page (home) lists every step with who does it; the current step is always in the top bar and opens the page where it is done. | BR-012; `README.md:29` | Must | test (E2E) |
| REQ-F-OVW-002 | Status report shows the live project state computed from files. | BR-012, BR-054; `README.md:11` | Must | test (E2E) |
| REQ-F-OVW-003 | My work shows each person their own queue (Epics they own or review, decisions to answer). | BR-012; `README.md:31` | Must | test (E2E) |

### 2.2 E-02 Starting (Setup page · Setup & settings · Team & sharing)

| REQ-ID | 요구사항 | 출처 | 우선순위 | 검증 |
|--------|---------|------|---------|------|
| REQ-F-SETUP-001 | The Setup page opens by itself on first run: the user enters a name, chooses *Renew a legacy project* (or evolve), picks the legacy folder in a folder browser and presses *Create workspace and analyze*; LREP runs `lrep init` then `lrep analyze` and shows progress. | BR-012, BR-024; `README.md:28` | Must | test (E2E) |
| REQ-F-SETUP-002 | The workspace is created beside the legacy (suggested name `<legacy>-renewal`); the legacy stays read-only. The user can change the suggested folder. | BR-022; `src/app/api/setup/suggest/route.ts:15-16`, `README.md:28` | Must | test (integration) |
| REQ-F-SETUP-003 | Creating a workspace copies the agent kit (`.claude/settings.json`, hooks, agents, skills) and `CLAUDE.md` into it, as `lrep init` does. | BR-005; `README.md:10` | Must | test (integration) |
| REQ-F-SETUP-004 | Setup & settings holds the user's name, agent-run settings (Claude Code command, budget per run) and switches or creates workspaces; saved in `~/.lrep/settings.json`. A Setup chip lists what the machine and workspace still need, each with its button. | BR-022; `README.md:29,37`, `src/lib/server/settings.ts:29` | Must | test (integration) |
| REQ-F-SETUP-005 | LREP trusts the workspace for Claude Code (on Create workspace, Update tool, or *Trust this workspace*), writing `~/.claude.json`; no terminal step is needed. | BR-022; `README.md:39`, `src/lib/server/claude-trust.ts:35` | Must | test (integration) |
| REQ-F-TEAM-001 | Team & sharing: the Team Lead keeps the roster (roles bound to people) and assigns each Epic an owner and a reviewer; the team shares through git and agent runs from every machine appear in the team run log. | BR-006, BR-021; `README.md:31` | Must | test (E2E) |

### 2.3 E-03 Understand (Menu groups & scope · 12 start questions · Routes & call chains · Risks & security)

| REQ-ID | 요구사항 | 출처 | 우선순위 | 검증 |
|--------|---------|------|---------|------|
| REQ-F-GROUP-001 | Analysis proposes menu groups; a person (Tech Lead) confirms them. | BR-007; `README.md:30` | Must | test (E2E) |
| REQ-F-SCOPE-001 | Renewal scope: the PM ticks the in-scope menu groups (or *Renew all*) and saves. Out-of-scope groups get no Epic spec, contract, build or parity; LREP refuses those steps and their decisions stop counting. LREP shows what the renewed part shares with the part that stays and raises coexistence decisions. | BR-007; `README.md:30` | Must | test (E2E) |
| REQ-F-START-001 | The 12 start questions screen is kept as it is (questions identical to coach skill 01); answers are saved to `docs/planning/start.json` and written as `docs/planning/PROJECT-PROPOSAL.md`; who and when are recorded. | BR-015; `lrep/lib/start.mjs:4,19-30,34-35` | Must | test (integration) |
| REQ-F-LEGACY-001 | Routes & call chains: analysis maps the legacy (screens → routes → SQL → tables) with `file:line` for each link; unresolved links stay listed. | BR-012; `README.md:9` | Must | test (integration) |
| REQ-F-SEC-001 | Risks & security shows risk findings and security leads; its Data protection part builds the masked copy of the legacy (`lrep protect`), shows the scan by file, line and kind (never the value) and whether the copy is clean. | BR-037; `lrep/lib/sensitive.mjs:7-17`, `lrep/lib/startguide.mjs:67` | Must | test (integration) |
| REQ-F-SEC-002 | Agents read only the masked copy (`.lrep/legacy-safe/`): the guard refuses agent access to the original legacy and agents cannot change the masked copy. | BR-035, BR-037; `lrep/lib/sensitive.mjs:12-13`, `kit/claude/hooks/guard.mjs:154` | Must | test (integration) |

### 2.4 E-04 Decide & specify (Owner decisions · Epics & jobs · Legacy coverage)

| REQ-ID | 요구사항 | 출처 | 우선순위 | 검증 |
|--------|---------|------|---------|------|
| REQ-F-DEC-001 | Owner decisions: agents raise decisions with options; only a person (Business Owner) resolves them. | BR-007; `docs/OPERATING_MODEL.md:145,156` | Must | test (integration) |
| REQ-F-JOB-001 | Epics & jobs: one Epic per in-scope menu group; every Epic's acceptance criteria carry REQ-IDs. | BR-048; `lrep/lib/harness.mjs:108`, `lrep/lib/signoff.mjs:29` | Must | test (integration) |
| REQ-F-JOB-002 | The Tech Lead accepts each Epic spec; G1 cannot be signed until every in-scope Epic spec is accepted. | BR-048; `README.md:32`, `lrep/lib/signoff.mjs:222-234` | Must | test (integration) |
| REQ-F-COV-001 | Legacy coverage lists every function of the part being renewed (actions, SQL, external interfaces, client-side data, screens) and where it is accounted for; G1 waits until each is specified or dropped by an answered owner decision that names it; G2 waits until each route is in a contract. | BR-055, KPI 3; `README.md:34` | Must | test (integration) |

### 2.5 E-05 Design & gates (Screen designs · API contracts · Stack & plans · Target architecture · Gates & signatures)

| REQ-ID | 요구사항 | 출처 | 우선순위 | 검증 |
|--------|---------|------|---------|------|
| REQ-F-SCREEN-001 | Screen designs: after G1 each in-scope screen gets a design drawn from what the legacy screen shows (fields, buttons, list columns with `file:line`); shown at desktop, tablet and mobile width; a change is asked in chat on a clicked element and the previous version is kept; a person accepts it when LREP's check passes. G2 needs every screen accepted. | BR-009, KPI 4; `README.md:35` | Must | test (E2E) |
| REQ-F-CONTRACT-001 | API contracts: one contract per in-scope route; G2 waits until every route is in a contract. | BR-009, BR-016; `README.md:34` | Must | test (integration) |
| REQ-F-PLAN-001 | Stack & plans holds ADR-001, DEV-PLAN and TEST-PLAN. | BR-009, BR-049 | Must | review |
| REQ-F-ARCH-001 | Target architecture page shows the target architecture draft. | BR-012; `workspace-adapter.ts:188` | Must | test (E2E) |
| REQ-F-GATE-001 | Gates & signatures: G1 is signed by the PM; G2 by the PM and the Architect; signing is checked by role. | BR-048, BR-049; `lrep/lib/signoff.mjs:29-30` | Must | test (integration) |
| REQ-F-GATE-002 | Each signature records a hash of exactly the documents it approves; if any changes, the signature turns `changed` and the gate must be signed again. LREP never signs; statuses and signatures written by hand are caught. | BR-051; `lrep/lib/signoff.mjs:2-4`, `README.md:32` | Must | test (unit) |
| REQ-F-GATE-003 | One person holding several signing roles is flagged (`samePerson`) and shown as WARN in the Standard check. | BR-052; `lrep/lib/signoff.mjs:366`, `lrep/lib/harness.mjs:136-137` | Must | test (unit) |

### 2.6 E-06 Standard check

| REQ-ID | 요구사항 | 출처 | 우선순위 | 검증 |
|--------|---------|------|---------|------|
| REQ-F-STD-001 | Standard check validates the workspace against coach v1.20 and writes `docs/.harness-state.yaml`, `mapping/trace/requirements-trace.csv` (REQ-ID → Epic → legacy citations → endpoints → parity → new code) and `reviews/standard-validation-{YYYYMMDD}.md`. Approved option D exceptions show as WARN, not FAIL. | BR-003, BR-004, BR-055, KPI 5; `lrep/lib/harness.mjs:3-4,252-256` | Must | test (integration) |

### 2.7 E-07 Agents & runs (Agent console · Runs monitor)

| REQ-ID | 요구사항 | 출처 | 우선순위 | 검증 |
|--------|---------|------|---------|------|
| REQ-F-RUN-001 | Agent runs start the Claude Code CLI as a local process (`claude -p … --output-format stream-json`) with a per-run budget (`--max-budget-usd`); the event stream is shown live. | BR-020; `src/lib/server/claude-stream.ts:3`, `src/lib/server/config.ts:12` | Must | test (integration) |
| REQ-F-RUN-002 | Agent console runs agent steps from one-click buttons; Runs monitor lists runs with status, cost per run and today's spend. | BR-012, BR-039; `README.md:11` | Must | test (E2E) |
| REQ-F-RUN-003 | Every agent run has a review: accept, or request changes that the agent applies in the same session. | BR-012; `README.md:32` | Must | test (integration) |
| REQ-F-RUN-004 | Every run and `lrep` command is recorded append-only in the run ledger (`.lrep/runs/*.jsonl`), history (`.lrep/history.jsonl`) and blocked actions (`.lrep/runs/blocked.jsonl`). | BR-030, KPI 6–7; `docs/OPERATING_MODEL.md:176,184,188-189` | Must | test (integration) |

### 2.8 E-08 Platform (backend, CLI bridge, local interfaces)

| REQ-ID | 요구사항 | 출처 | 우선순위 | 검증 |
|--------|---------|------|---------|------|
| REQ-F-API-001 | Each of the **65 MVP API routes** (PROPOSAL 부록 C, plus `protect`) is kept with its behaviour as a Spring Boot REST controller, with an API contract and a **parity test against lrep-web**. None is dropped unless a recorded decision drops it. | BR-016, BR-046, AMB-001 | Must | test (parity) |
| REQ-F-API-002 | The backend calls the `lrep` Node CLI as a local process (`lrep init`, `lrep analyze`, `lrep protect` and the library functions lrep-web pages call). | BR-024; `README.md:28` | Must | test (integration) |
| REQ-F-API-003 | The workspace is shared and backed up through the local git CLI. | BR-021; `README.md:31` | Must | test (integration) |
| REQ-F-API-004 | Screen work drives Chromium (Chrome / Edge) through `playwright-core` (CDP) as a local process. | BR-023; `lrep/lib/screencompare.mjs:503-519` | Must | test (integration) |

### 2.9 Won't (this release — later cycle)

| REQ-ID | 요구사항 | 출처 | 우선순위 | 검증 |
|--------|---------|------|---------|------|
| REQ-F-LATER-001 | Scenario 3: build, parity and release up to G3 (PM + InfoSec + Operations). | BR-010, BR-050; `lrep/lib/signoff.mjs:31` | Won't | review |
| REQ-F-LATER-002 | The 7 later screens: Projects, Build, Parity, Delivery & proof, Quality gates, Ship readiness & release, Schedule. | BR-013 | Won't | review |
| REQ-F-LATER-003 | The 12 later routes: `pieces`, `pieces/accept`, `pieces/start`, `gate-steps`, `parity`, `delivery`, `release`, `app`, `legacy-run`, `preview`, `schedule`, `autopilot`. No keep/drop decision in this release. | BR-017, AMB-001 | Won't | review |
| REQ-F-LATER-004 | Team chat webhook (Slack-compatible `{text}`) and parity requests to the renewed application. | BR-025; `lrep/lib/digest.mjs:60-66`, `lrep/lib/parity.mjs:223` | Won't | review |

---

## 3. Non-Functional Requirements

### 3.1 NFR-PERF (성능) — questions-log A1

| REQ-ID | 요구사항 | 측정 |
|--------|---------|------|
| REQ-NF-PERF-001 | API response P95 < 1 s (production build, developer laptop, `examples/legacy-shop` workspace). | measure |
| REQ-NF-PERF-002 | Page load P95 < 2 s (same conditions). | measure |

### 3.2 NFR-SEC (보안)

| REQ-ID | 요구사항 | 검증 |
|--------|---------|------|
| REQ-NF-SEC-001 | Binds to `127.0.0.1` only; the API accepts only a loopback Host and accepts writes only as same-origin JSON. (BR-032; `docs/OPERATING_MODEL.md:161`) | test (integration) |
| REQ-NF-SEC-002 | Guardrails kept 1:1 with lrep-web: legacy read-only; agents never read or write secrets; dangerous commands denied (`git push`, `rm -rf`, deploy, destructive SQL …); agents cannot resolve decisions or weaken guardrails or gates; read-only and docs-only agent scopes; code-rules gate and pre-push hook. (BR-035; `docs/OPERATING_MODEL.md:151-162`) | test (integration) |
| REQ-NF-SEC-003 | Secrets and PII found in the legacy are masked in a local copy that is never committed; what the team writes is re-scanned for the same patterns before a gate is signed and before a commit (pre-commit hook). Reports show file, line and kind, never the value. (BR-037; `lrep/lib/sensitive.mjs:7-17`) | test (integration) |
| REQ-NF-SEC-004 | Security profile `standard`: 13 active checklist items, block at CVSS ≥ 7.0, cross-validation once, 7-dimension threshold 90; `internet_facing: false`, `sensitive_data: []`. (BR-034) | review |

### 3.3 NFR-AVAIL (가용성) — questions-log A4

| REQ-ID | 요구사항 | 측정 |
|--------|---------|------|
| REQ-NF-AVAIL-001 | 해당 없음 — a local tool on each machine; no SLA, RTO or RPO. Recovery is by cloning the workspace from git (REQ-NF-OPS-001). | review |

### 3.4 NFR-SCALE (확장성) — questions-log A2

| REQ-ID | 요구사항 | 검증 |
|--------|---------|------|
| REQ-NF-SCALE-001 | Analysis of a legacy of about 5,000 files finishes in ≤ 10 minutes; progress is shown and the UI stays usable during the run. | measure (synthetic or real 5,000-file tree) |

### 3.5 NFR-USE (사용성) — questions-log A3

| REQ-ID | 요구사항 | 검증 |
|--------|---------|------|
| REQ-NF-USE-001 | A new user creates and analyses a first workspace in ≤ 15 minutes by following ONBOARDING only. | review (timed rehearsal, ≥ 1 new user) |

### 3.6 NFR-COMPAT (호환성)

| REQ-ID | 요구사항 | 검증 |
|--------|---------|------|
| REQ-NF-COMPAT-001 | Runs on Windows 11 and macOS 14+; Chrome and Edge; JDK 21 and Node ≥ 20.9 on every machine; every path is quoted (paths with spaces). (BR-033; `package.json:6-8`) | test (CI on both OSes) |

### 3.7 NFR-OPS (운영) — questions-log A5

| REQ-ID | 요구사항 | 검증 |
|--------|---------|------|
| REQ-NF-OPS-001 | Workspace files are backed up through git and pushed at least daily. | review (Runbook) |
| REQ-NF-OPS-002 | Run logs and history (`.lrep/runs/*.jsonl`, `.lrep/history.jsonl`) stay in git for the life of the project; `.gitignore` does not exclude them. | review (`.gitignore` check) |
| REQ-NF-OPS-AUDIT-001 | Legal audit-log retention (skill 02 §7): 해당 없음 — not regulated (`regulated: false`). | review |

---

## 4. Constraints

| REQ-ID | 제약 | 근거 | 우선순위 | 검증 |
|--------|------|------|---------|------|
| REQ-C-PRIO-001 | lrep-web wins on structure, outputs, features and screen behaviour; coach v1.20 governs process, gates, profiles and the security checklist. | C1; BR-002 | Must | review |
| REQ-C-STRUCT-001 | lrep-web's folder structure is kept (`docs/planning`, `docs/design` + `adr/`, `docs/renewal`, `docs/reports`, `docs/security`, `docs/.harness-state.yaml`, `mapping/trace`, `reviews`, README + ONBOARDING). The only addition is `docs/requirements/`; no `docs/features/`, no `docs/SETUP.md`. Approved exception (07 WARN accepted). | C1; BR-003, BR-004 | Must | review (07) |
| REQ-C-KIT-001 | The renewed LREP keeps copying the agent kit into each workspace. Approved exception to STANDARD §5.3.1 rule 4 (07 WARN accepted). | C2; BR-005 | Must | test (integration) |
| REQ-C-START-001 | The 12-question start screen is kept as it is; answers are saved in `docs/planning/`. | C3; BR-015 | Must | test (integration) |
| REQ-C-GATE-001 | G1 signs the renewal scope and the REQ-ID-carrying Epics, as lrep-web does. | C4; BR-048; `lrep/lib/signoff.mjs:29`, `lrep/lib/harness.mjs:108` | Must | review |
| REQ-C-ROUTE-001 | Routes behind non-MVP screens are `later`; keep/drop decisions are made only for the 65 MVP routes. | C5; BR-016, BR-017, AMB-001 | Must | review |
| REQ-C-HUMAN-001 | Human-only actions stay human-only: resolving owner decisions; confirming menu groups and the renewal scope; changing guardrails and gate config; `git push`, deploy, publish; architecture approval; release go / no-go. | BR-007; `docs/OPERATING_MODEL.md:145` | Must | test (integration) |
| REQ-C-EGRESS-001 | Before G1, an InfoSec AI egress approval is on file (`docs/security/EGRESS-20261214-01.md`); AI reads the legacy only through the `lrep protect` masked copy. | BR-036; EGRESS-20261214-01 | Must | review |
| REQ-C-TECH-001 | Preferred stack (ADR-001 confirms): Spring Boot 3 / Java 21 / Gradle Kotlin DSL / `com.kosign.lrep`; React 19 + Vite + Tailwind 3.4 with lrep-web's design tokens; **no Next.js**; `lrep` Node CLI kept; **no DB**; GitHub Actions L2 checks. | BR-046, BR-047 | Should | review (ADR-001) |
| REQ-C-COST-001 | Agent spend cap USD 5 per run (lrep-web default); no monthly cap. | BR-031, BR-039; `src/lib/server/config.ts:12` | Must | test (integration) |
| REQ-C-OPS-001 | The legacy lrep-web keeps running until the renewal passes G3. | BR-041 | Must | review |
| REQ-C-SCHED-001 | G2 target 2027-01-25 (6 weeks, design only), entered by the PM on the Schedule. | BR-038 | Must | review |

---

## 5. Use Cases (요약)

| UC-ID | 시나리오 | 1차 사용자 | 관련 REQ |
|-------|---------|-----------|---------|
| [UC-001](use-cases/UC-001.md) | Scenario 1 — create workspace → analyse → menu groups & scope → legacy coverage → skill 01 → 02 → **G1** | Developer, PM, Tech Lead | NAV, OVW, SETUP, TEAM, GROUP, SCOPE, START, LEGACY, SEC, DEC, JOB, COV, GATE-001/002/003, STD, RUN, API |
| [UC-002](use-cases/UC-002.md) | Scenario 2 — Epic specs → owner decisions → API contracts → screen designs → plans / ADR-001 → skill 03 → **G2** | Tech Lead / Architect, PM, Business Owner | DEC, JOB-002, COV, SCREEN, CONTRACT, PLAN, ARCH, GATE, STD, RUN, API |
| [UC-003](use-cases/UC-003.md) | Scenario 3 — build, parity, release → **G3** (Won't, later cycle) | Developer, QA, InfoSec, Operations | LATER-001…004 |

Every Must / Should REQ maps to UC-001 or UC-002; every Won't REQ maps to UC-003 (orphans: 0 — see the matrix).

### 5.1 Epics for G1 (one per in-scope menu group)

G1 signs the scope and these Epics, each carrying its REQ-IDs (`lrep/lib/signoff.mjs:29`, `lrep/lib/harness.mjs:108`). The menu groups are lrep-web's own left-menu parts (`src/lib/server/workspace-adapter.ts:166-204`), restricted to the 21 MVP screens — **confirmed by the PM (AMB-002 = A, 2026-12-14)**. Epic job files: `docs/renewal/jobs/JOB-001…JOB-008` (E-01 = JOB-001 … E-08 = JOB-008, lrep-web job format `lrep/lib/epic.mjs:114-133`); each lists its REQ-IDs in "Acceptance criteria". Non-functional REQs are listed in the Epic where they apply.

| Epic | Menu group (lrep-web) | MVP screens | Routes (부록 C groups) | REQ-IDs |
|------|----------------------|-------------|------------------------|---------|
| E-01 | Overview | Workflow, Status report, My work | Start and overview (6) | REQ-F-NAV-001, REQ-F-NAV-002, REQ-F-OVW-001…003 |
| E-02 | 1 Starting | Setup page, Setup & settings, Team & sharing | Setup (11), Settings and machine (4) | REQ-F-SETUP-001…005, REQ-F-TEAM-001, REQ-C-KIT-001 |
| E-03 | 2 Processing · Understand | Menu groups & scope, 12 start questions, Routes & call chains, Risks & security | Legacy (5), Groups and scope (2), Files (2), Security (2 + `protect`) | REQ-F-GROUP-001, REQ-F-SCOPE-001, REQ-F-START-001, REQ-F-LEGACY-001, REQ-F-SEC-001, REQ-F-SEC-002, REQ-C-START-001 |
| E-04 | 2 Processing · Decide & specify | Owner decisions, Epics & jobs, Legacy coverage | Decisions (5), Jobs (6), Reviews (1) | REQ-F-DEC-001, REQ-F-JOB-001, REQ-F-JOB-002, REQ-F-COV-001, REQ-C-HUMAN-001 |
| E-05 | 2 Processing · Design | Screen designs, API contracts, Stack & plans, Target architecture, Gates & signatures | Design (2), Screens (7), Gates and standard (2) | REQ-F-SCREEN-001, REQ-F-CONTRACT-001, REQ-F-PLAN-001, REQ-F-ARCH-001, REQ-F-GATE-001…003, REQ-C-GATE-001 |
| E-06 | 3 Final · Standard check | Standard check | (shares Gates and standard) | REQ-F-STD-001, REQ-C-STRUCT-001 |
| E-07 | Agents & runs | Agent console, Runs monitor | Runs (9) | REQ-F-RUN-001…004, REQ-C-COST-001 |
| E-08 | (cross-cutting platform) | — | all 65 | REQ-F-API-001…004, all REQ-NF-* |

Screens: 3 + 3 + 4 + 3 + 5 + 1 + 2 = **21**. Routes: 6 + 15 + 12 + 12 + 11 + 9 = **65** (Security 2 + `protect` 1).

---

## 6. AMBIGUOUS / 보류 항목

| ID | 항목 | 후보안 | PM 회신 | 상태 |
|----|------|--------|---------|------|
| AMB-001 | Classify the 2 unclassified routes `autopilot`, `protect` (BR-018) | A: `protect` MVP, `autopilot` later / B: both MVP / C: both later | **A** — PM "ok all", 2026-12-14. `protect` builds the masked copy the egress approval depends on (`lrep/lib/sensitive.mjs:8`) | RESOLVED |
| AMB-002 | Which "menu groups" define the G1 Epics? lrep-web's G1 expects Epics per menu group found by `lrep analyze` and confirmed by a person (`README.md:30`, `signoff.mjs:29`); here the legacy is lrep-web itself. | **A (recommended): the left-menu parts in §5.1 (8 Epics)** — matches how users see lrep-web; ready now / B: run `lrep analyze` on the masked copy and adopt the menu groups it proposes, after Tech Lead confirmation — closest to lrep-web's mechanism, adds one step | **A** — PM "ok all", 2026-12-14 | RESOLVED |
| AMB-003 | `BUSINESS-REQUIREMENTS.md` header still says DRAFT / PENDING though PROPOSAL v1.0 is approved | **A (recommended): record BR v1.0 as approved together with PROPOSAL v1.0** (it is PROPOSAL's annex, same content) / B: separate PM review of BR | **A** — PM "ok all", 2026-12-14 | RESOLVED |

## 6.1 규모 재확인 (skill 02 §5.9)

| 확인 항목 | 결과 |
|-----------|------|
| REQ 건수 | 41 F (incl. 4 Won't) + 13 NF + 12 C = 66 (scale L — no upper limit; L is the top grade) |
| 신규 인터페이스 | Local processes only (Claude Code CLI, git, lrep CLI, Chromium); no outside service in MVP |
| 데이터 모델 | No DB, no new tables (files in git) |
| 규제 | `regulated: false`; no PII / 금융 / 신용정보 requirement appeared |

→ **scale L confirmed**, no change.

## 6.2 금융권 추가 점검 (skill 02 §7)

No requirement involves 실명번호, 계좌, 카드, 신용정보 or 전자금융 거래. LREP keeps no PII of its own; PII-shaped values found in the legacy are masked (REQ-NF-SEC-003). → No separate NFR-SEC card required. `NFR-OPS-AUDIT`: 해당 없음 (REQ-NF-OPS-AUDIT-001).

---

## 7. 변경 이력

| 일자 | 버전 | 변경 내용 | 작성자 |
|------|------|----------|--------|
| 2026-12-14 | 1.0 | 초안 — skill 02 (REQ-F 41 · REQ-NF 13 · REQ-C 12, UC-001…003, Epics E-01…E-08) | 짠티 (Neo Chanthy) / PM, drafted with Claude |

---

**G1 결재 (분석 게이트)**
| 일자 | 결재자 | 의견 | 상태 |
|------|--------|------|------|
| 2026-12-14 | 짠티 (Neo Chanthy) / PM | Epics JOB-001…008 accepted (Tech Lead = PM, samePerson WARN); EGRESS-20261214-01 approved; [G1 record](../gates/G1-2026-12-14.md) | APPROVED |
