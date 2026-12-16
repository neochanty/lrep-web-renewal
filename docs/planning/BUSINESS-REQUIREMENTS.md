# Business requirements — lrep-web-renewal

> **Version**: 1.1
> **Written**: 2026-12-14 (v1.0); counts and stack updated 2026-12-16 (v1.1)
> **Author**: Neo Chanthy (neochanty) / PM
> **Approver**: Neo Chanthy / PM (PM self-approval)
> **Preceding document**: [PROJECT-PROPOSAL.md](PROJECT-PROPOSAL.md)
> **Status**: v1.0 APPROVED (2026-12-14, PM — together with PROJECT-PROPOSAL v1.0; questions-log AMB-003). v1.1 goes with PROJECT-PROPOSAL v1.1 and waits for PM approval.
> **Scale**: L (12 questions), confirmed by PM

Sources and how this file was made:

- Template: coach v1.20 `templates/planning/BUSINESS-REQUIREMENTS.template.md`; process: skill `01-plan-project`, step E (L scale, so this annex is required).
- Content: taken only from [PROJECT-PROPOSAL.md](PROJECT-PROPOSAL.md) (the source of truth) and the PM's pre-answers in [questions-log.md](../requirements/questions-log.md). The meaning of each answer is unchanged. The 12 answers are also kept in lrep-web's format in [start.json](start.json).
- Legacy reference (read-only): lrep-web. Citations are `file:line` inside that repository, carried over from the proposal.
- Folder layout (v1.0): lrep-web's own structure (PM decision option D). From 2026-12-16 this repository's own documents follow HARNESS-PROCESS-STANDARD §5.3.1 (AMB-006); BR-003/BR-004 keep the decision D history and describe the outputs the product creates in user workspaces.
- v1.1 (2026-12-16): route counts updated to 78 = 65 MVP + 13 later (AMB-001, AMB-004), Spring Boot 3.5, KPI 3 and 5, RISK-001..020, the legacy baseline assumption, limited PII (AMB-008) and the G2 additions, as in PROPOSAL v1.1. Headings translated to English (AMB-007). Other rules are unchanged.
- Each BR carries the start question it comes from (Q1–Q12 = coach skill 01 §2 = lrep-web `lrep/lib/start.mjs:19-30`).

---

## 1. Overview

This document sets out the requirements from the business point of view. The technical detail is in [REQUIREMENTS-SPEC.md](../requirements/REQUIREMENTS-SPEC.md).

- This file holds the business rules (BR-001 to BR-055) that skill 02 turns into REQ-IDs.
- **MVP = scenarios 1 and 2** (up to G2): **21 MVP screens** and **65 MVP API routes**. **Out of MVP (later)**: scenario 3 (build, parity, release / G3), **7 later screens** and **13 later routes**. 65 + 13 = 78 routes, counted in the local legacy on 2026-12-16 (PROPOSAL appendix C; AMB-001, AMB-004).
- Priority: **Must** = needed for the MVP or a gate; **Should** = wanted, can be adjusted by a recorded decision; **Later** = outside the MVP, kept for a later cycle.

## 2. Business areas and domain

LREP is a local tool. The "departments" below are the roles that own each area (PROPOSAL §3; `docs/OPERATING_MODEL.md:193-200`, `lrep/lib/team.mjs:24`).

| Area | Description | Owning role |
|------|-------------|-------------|
| Workspace setup | Create, join and open a workspace beside the legacy (legacy read-only); machine settings, tools and trust (Setup page, Setup & settings, Team & sharing) | Developer; Team Lead (roster) |
| Legacy analysis | Analyse the legacy: routes and call chains, menu groups, risks and security leads, secrets/PII screening | Developer; Tech Lead (menu groups); InfoSec (security leads) |
| Planning (skill 01) | The 12 start questions, saved to `docs/planning/` in the workspace; renewal scope | PM |
| Decide & specify (skill 02) | Owner decisions, Epics & jobs with REQ-IDs, legacy coverage | PM; Business Owner (decisions); Tech Lead (spec acceptance) |
| Design (skill 03) | Screen designs, API contracts, stack & plans (ADR-001, DEV-PLAN, TEST-PLAN), target architecture | Tech Lead / Architect; QA (TEST-PLAN review) |
| Gates & standard | G1 / G2 sign-offs (G3 later); Standard check against coach v1.20 | PM; Architect; InfoSec and Operations (G3, later) |
| Agents & runs | Agent console, runs monitor, run ledger, spend per run | Developer |
| Reporting | Status report, My work, schedule report per gate | PM |
| Build, parity, release | Build, Parity, Delivery & proof, Quality gates, Ship readiness & release, Schedule | Not applicable in MVP (later cycle) |

## 3. Business rules

| BR-ID | Rule | Basis / source | Source question | Priority |
|-------|------|----------------|-----------------|----------|
| BR-001 | The renewal renews lrep-web on Spring Boot + React with behaviour identical to the legacy, run by the coach v1.20 harness standard: gates G1–G3, skills 01–06 in order, and its §5.3.1 document layout. | PROPOSAL §1 | Q1 goal | Must |
| BR-002 | **lrep-web wins** on product behaviour and the outputs the product creates (features, screens, API, workspace outputs); **coach v1.20 governs** process, gates, profiles, the security checklist and this repository's document structure (decision D as revised by AMB-006). Nothing in product behaviour is lost. | PROPOSAL §2.2–§2.4 (C1); questions-log C1, AMB-006 | Q2 why | Must |
| BR-003 | Every output path the product writes into a user workspace is kept: `docs/planning/`, `docs/design/` (+ `adr/`), `docs/renewal/`, `docs/reports/`, `docs/security/`, `docs/.harness-state.yaml`, `mapping/trace/requirements-trace.csv`, `reviews/standard-validation-{YYYYMMDD}.md`, `README.md` + `ONBOARDING.md`. (v1.0 also applied this layout to this repository with `docs/requirements/` as the only addition; AMB-006 replaced that with §5.3.1 for the repository.) | PROPOSAL §2.4 table; `lrep/lib/start.mjs:4,34-35`, `lrep/lib/design.mjs:22-30`, `lrep/lib/workspace.mjs:36-39`, `lrep/lib/schedule.mjs:457`, `lrep/lib/security.mjs:18`, `lrep/lib/harness.mjs:3-4,252`, `README.md:29` | Q2 why | Must |
| BR-004 | Each deliberate difference from coach v1.20 is recorded as an **approved exception**. Since AMB-006 the only structural one is the agent kit copied into each workspace (BR-005); its 07 WARN is accepted, not FAIL. The AMB-007 English-heading WARN is also accepted. | PROPOSAL §2.4 C1–C2, RISK-013; questions-log C1–C2, AMB-006, AMB-007 | Q2 why | Must |
| BR-005 | The renewed LREP **keeps copying the agent kit** (`.claude/settings.json`, `.claude/hooks/guard.mjs`, `.claude/agents/…`, `.claude/skills/…`) into each workspace it creates, as `lrep init` does today. Approved exception to §5.3.1 rule 4. | PROPOSAL §2.4 C2; `lrep/test/workspace.test.mjs:10-11`; questions-log C2 | Q2 why | Must |
| BR-006 | Roles are lrep-web's: Developer, PM, Tech Lead / Architect (primary); Team Lead, Business Owner (`Owner`), QA, InfoSec (Security) (secondary); Operations (G3). | PROPOSAL §3; `docs/OPERATING_MODEL.md:193-200`, `README.md:31-32`, `lrep/lib/signoff.mjs:29-31`, `lrep/lib/team.mjs:24` | Q3 users | Must |
| BR-007 | **Human-only actions** stay human-only: resolving owner decisions; confirming menu groups and choosing the renewal scope; changing guardrails and gate config; `git push`, deploy, publish; architecture approval; release go / no-go. Agents raise decisions; only a person resolves them. | PROPOSAL §12, appendix A; `docs/OPERATING_MODEL.md:145,156` | Q3 users | Must |
| BR-008 | **Scenario 1 (MVP)**: create workspace → analyse legacy → menu groups and renewal scope → legacy coverage → skill 01 → 02 → **G1**. Result: analysis, confirmed scope, Epics with REQ-IDs, full legacy coverage; G1 signed. Behaviour matches lrep-web. | PROPOSAL §4 #1 | Q4 scenarios | Must |
| BR-009 | **Scenario 2 (MVP)**: Epic specs → owner decisions → API contracts → screen designs → DEV-PLAN / TEST-PLAN / ADR-001 → skill 03 → **G2**. Result: specs accepted, decisions answered, contracts and screens accepted, plans and ADR-001 written; G2 signed. Behaviour matches lrep-web. | PROPOSAL §4 #2 | Q4 scenarios | Must |
| BR-010 | **Scenario 3** (build, parity and release, G3) is a **later cycle**, out of MVP. | PROPOSAL §4 #3 | Q4 scenarios | Later |
| BR-011 | The left menu is reproduced exactly as lrep-web defines it: same sections (Overview, 1 Starting, 2 Processing, 3 Final, Agents & runs), names, order and part labels with progress. | PROPOSAL §5.1; `src/lib/server/workspace-adapter.ts:160-163,166-204` | Q5 screens | Must |
| BR-012 | The **21 MVP screens**, each with its detail pages, behave as in lrep-web: Workflow, Status report, My work, Setup & settings, Team & sharing, Menu groups & scope, 12 start questions, Routes & call chains, Risks & security, Owner decisions, Epics & jobs, Legacy coverage, Screen designs, API contracts, Stack & plans, Target architecture, Gates & signatures, Standard check, Agent console, Runs monitor, and the Setup page (first-run page outside the menu, `src/app/setup/page.tsx`). Checked against the local legacy on 2026-12-16 (39 page files). | PROPOSAL §5.1 | Q5 screens | Must |
| BR-013 | The **7 later screens** are out of MVP: Projects, Build, Parity, Delivery & proof, Quality gates, Ship readiness & release, Schedule. | PROPOSAL §5.1; questions-log C5 | Q5 screens | Later |
| BR-014 | Evolve mode keeps lrep-web's variants: "12 start questions" is hidden and "Legacy coverage" is labelled "Function coverage". | PROPOSAL §5.1; `src/lib/server/workspace-adapter.ts:179,184` | Q5 screens | Must |
| BR-015 | The **12-question screen is kept as it is**; the questions are identical to coach skill 01. The product saves answers to `docs/planning/start.json` and writes `docs/planning/PROJECT-PROPOSAL.md` in the workspace. | PROPOSAL §2.4 C3; `lrep/lib/start.mjs:4,19-30,34-35`; coach `skills/01-plan-project/SKILL.md:184-197`; questions-log C3 | Q5 screens | Must |
| BR-016 | Each of the **65 MVP API routes** (PROPOSAL appendix C: Setup 11, Settings and machine 4, Legacy 5, Groups and scope 2, Files 2, Start and overview 6, Decisions 5, Jobs 6, Reviews 1, Design 2, Screens 7, Security 3 incl. `protect`, Gates and standard 2, Runs 9) is **kept or dropped by a recorded decision**. As of the proposal **none are dropped**: each keeps its behaviour, gets a Spring Boot controller, an API contract and a **parity test against lrep-web**. | PROPOSAL §2.4 C5, appendix C, RISK-012; questions-log C5 | Q5 screens | Must |
| BR-017 | The **13 later routes** (`pieces`, `pieces/accept`, `pieces/start`, `gate-steps`, `parity`, `delivery`, `release`, `app`, `legacy-run`, `preview`, `schedule`, `autopilot`, `build`) are marked **later**; no keep/drop decision in MVP. | PROPOSAL appendix C; questions-log C5, AMB-001, AMB-004 | Q5 screens | Later |
| BR-018 | The 2 routes left unclassified in v1.0 were classified in skill 02: `protect` is MVP and `autopilot` is later (AMB-001). The `build` route found on 2026-12-16 is later (AMB-004). | PROPOSAL appendix C; questions-log AMB-001, AMB-004 | Q5 screens | Must |
| BR-019 | The MVP has **no outside network service, DB, MQ or SFTP**. All interfaces are local processes or files. | PROPOSAL §6 | Q6 interfaces | Must |
| BR-020 | Agent runs use the **Claude Code CLI** as a local process (`claude -p … --output-format stream-json`) with a per-run budget (`--max-budget-usd`); prompt out, event stream in. | PROPOSAL §6 #1; `src/lib/server/claude-stream.ts:3`, `src/lib/server/config.ts:12` | Q6 interfaces | Must |
| BR-021 | The workspace is shared through **git** (local git CLI). | PROPOSAL §6 #2; `README.md:31` | Q6 interfaces | Must |
| BR-022 | **Local file system**: legacy source is read only; `~/.lrep/settings.json` and `~/.claude.json` (workspace trust) are read and written. | PROPOSAL §6 #3; `README.md:28,37`, `src/lib/server/settings.ts:29`, `src/lib/server/claude-trust.ts:35` | Q6 interfaces | Must |
| BR-023 | Screen work drives **Chromium (Chrome / Edge) via playwright-core** (CDP) as a local process. | PROPOSAL §6 #4; `lrep/lib/screencompare.mjs:503-519` | Q6 interfaces | Must |
| BR-024 | The Spring Boot backend calls the **lrep Node CLI** as a local process (`lrep init`, `lrep analyze`, and the lrep library functions lrep-web pages call). | PROPOSAL §6 #5; `README.md:28`, `src/app/(app)/harness/page.tsx:2` | Q6 interfaces | Must |
| BR-025 | The **team chat webhook** (HTTPS POST, Slack-compatible `{text}`) and **parity requests to the renewed application** (HTTP) are later. | PROPOSAL §6 #6–#7; `lrep/lib/digest.mjs:60-66`, `lrep/lib/parity.mjs:223` | Q6 interfaces | Later |
| BR-026 | **Performance**: API P95 < 1 s; page load P95 < 2 s. Measured on a production build on a developer laptop with the `examples/legacy-shop` workspace. | PROPOSAL §7; questions-log A1 | Q7 nfr | Must |
| BR-027 | **Scalability**: analysis of a legacy of about **5,000 files finishes in ≤ 10 minutes**; progress is shown and the UI stays usable during the run. | PROPOSAL §7; questions-log A2 | Q7 nfr | Must |
| BR-028 | **Usability**: a new user creates and analyses a **first workspace in ≤ 15 minutes** by following ONBOARDING. | PROPOSAL §7; `README.md:28-29`; questions-log A3 | Q7 nfr | Must |
| BR-029 | **Availability**: not applicable — a local tool per machine, no SLA, RTO or RPO. Recovery is through git (BR-030). | PROPOSAL §7; questions-log A4 | Q7 nfr | Must |
| BR-030 | **Operations**: workspace files are backed up through git, **pushed at least daily**; run logs and history (`.lrep/runs/*.jsonl`, `.lrep/history.jsonl`) stay in git for the life of the project. Legal audit-log retention: not applicable. | PROPOSAL §7; `docs/OPERATING_MODEL.md:176,184`; questions-log A5 | Q7 nfr | Must |
| BR-031 | **Cost**: **USD 5 cap per agent run** (lrep-web default). | PROPOSAL §7; `docs/OPERATING_MODEL.md:162`, `src/lib/server/config.ts:12` | Q7 nfr | Must |
| BR-032 | **Network**: binds to **127.0.0.1 only**. The console API accepts only a loopback Host, and writes only as same-origin JSON. | PROPOSAL §7; `docs/OPERATING_MODEL.md:161` | Q7 nfr | Must |
| BR-033 | **Platform**: **Windows 11 and macOS 14+**; **Chrome and Edge**; JDK 21 and Node ≥ 20.9 on every machine. Every path is quoted (paths with spaces). | PROPOSAL §7, §8, RISK-003; `package.json:6-8` | Q7 nfr | Must |
| BR-034 | **Security profile `standard`**: 13 active checklist items, block at CVSS ≥ 7.0, cross-validation once, 7-dimension threshold 90; `internet_facing: false`, `sensitive_data: [team-identity]` (AMB-008), `regulated: false`. PCI-DSS / KISA: not applicable. | PROPOSAL §7 security profile | Q7 nfr | Must |
| BR-035 | **Guardrails kept 1:1** with lrep-web: legacy read-only; agents never read or write secrets; dangerous commands denied (`git push`, `rm -rf`, deploy, destructive SQL …); agents cannot resolve decisions or weaken guardrails or gates; read-only and docs-only agent scopes; code-rules gate and pre-push hook; loopback / same-origin API (BR-032); spend cap per run (BR-031). | PROPOSAL §7; `docs/OPERATING_MODEL.md:151-162` | Q7 nfr | Must |
| BR-036 | **G1 precondition**: an InfoSec **AI egress approval** (coach `templates/security/AI-EGRESS-APPROVAL.template.md`) covering legacy code sent to Claude is on file before G1. Met by EGRESS-20261214-01 (approved 2026-12-14); region: no data-residency requirement (2026-12-16). | PROPOSAL §7, §12, RISK-007 | Q7 nfr | Must |
| BR-037 | **Secrets/PII screening** of legacy sources is kept: findings are masked and kept away from agents and git. LREP's own PII is limited to team names and work e-mails in the roster and git identities, handled per ADR-002 (AMB-008). | PROPOSAL §7; `lrep/lib/sensitive.mjs:1-5` | Q7 nfr | Must |
| BR-038 | **Schedule**: target **G2 within 6 weeks** (design only), entered by the PM as the committed target date **2027-01-25** on the Schedule page. W2 also holds the document migration (AMB-006) and the full legacy analysis; the W4 check in DEV-PLAN decides whether to move the target. Dates are forecast as lrep-web does: PM's per-unit team estimates and, once there is one, LREP's measured pace, against the committed target. Build after G2 takes longer (Java rewrite). | PROPOSAL §8; `lrep/lib/schedule.mjs:6-9,41` | Q8 constraints | Must |
| BR-039 | **Budget**: people cost not applicable (internal team). Agent spend is tracked as in lrep-web: cap per run (BR-031) and today's spend in the Runs monitor. **No monthly cap.** | PROPOSAL §8; `docs/OPERATING_MODEL.md:162,174` | Q8 constraints | Must |
| BR-040 | **People**: 1 PM (Neo Chanthy); 1 Tech Lead / Architect (one person, both roles); 2 developers; QA and InfoSec part-time at the gates; Operations at G3. The Team Lead fills the other names in the roster. | PROPOSAL §8; `README.md:31` | Q8 constraints | Must |
| BR-041 | **Operations**: legacy lrep-web keeps running until the renewal passes G3. | PROPOSAL §8 | Q8 constraints | Must |
| BR-042 | Success is measured by the **8 KPIs** in §3.1, from files LREP already writes. | PROPOSAL §9; `docs/OPERATING_MODEL.md:178-191` | Q9 kpi | Must |
| BR-043 | **KPI baseline**: 2–3 jobs measured in legacy LREP before comparing. Epic cycle time and gate first-pass rate are **deferred to Build** (after G2). | PROPOSAL §9; `docs/OPERATING_MODEL.md:184,186,191` | Q9 kpi | Should |
| BR-044 | The **assumptions** hold for the MVP: the legacy is frozen at a baseline (the analysis and contracts record the date and source signature of the masked copy; a later legacy change is a change request re-checked against the baseline); legacy lrep-web stays read-only available until G3; everyone uses Claude Code with a Claude Team account; coach v1.20 stays fixed; no DB and no outside service; signers available within 6 weeks. A broken assumption is raised to the PM. | PROPOSAL §10 assumptions | Q10 risks | Must |
| BR-045 | **RISK-001 to RISK-020** are kept in skill 03's `risk-register.md` (RISK-001..013 from PROPOSAL v1.0, RISK-014..018 from skill 03, RISK-019..020 from PROPOSAL v1.1; RISK-013 is now L/L, only the C2 WARN); RISK-010 H*/L* and RISK-011 M*/M* ratings assigned, not PM-stated. | PROPOSAL §10 | Q10 risks | Must |
| BR-046 | **Stack (confirmed by ADR-001, Accepted 2026-12-14; final once G2 is signed)**: **no Next.js**. Backend Spring Boot 3.5 on Java 21, Gradle Kotlin DSL, base package `com.kosign.lrep`, REST controllers replacing lrep-web API routes 1:1; agent runs and `lrep` started with `ProcessBuilder`. Frontend React 19 + Vite + TypeScript + Tailwind 3.4 with lrep-web's design tokens and preset; Spring Boot serves the built React files on 127.0.0.1. CLI: `lrep` Node `.mjs`, zero dependencies, `playwright-core` 1.63. **No DB** (files shared through git). CI: GitHub Actions running the L2 checks on every PR. | PROPOSAL §11; `package.json:11,30-36,47`, `README.md:9,31,87`, `HANDOFF.md:22` | Q11 stack | Should |
| BR-047 | **Checks and languages (ADR-001)**: frontend and CLI Vitest + ESLint + `tsc`; backend JUnit 5 + ArchUnit + Checkstyle / SpotBugs + OWASP Dependency Check; L1 gitleaks. UI in English (`lang="en"`); documents fully in English, headings included (AMB-007); code comments English first, then one Korean line, plus `// source: lrep-web file:line`. | PROPOSAL §11; `package.json:16-18`, `src/app/layout.tsx:18` | Q11 stack | Should |
| BR-048 | **G1 analysis** (after skill 02), signed by **PM**: the renewal scope and the Epic jobs of every in-scope menu group, each Epic carrying REQ-IDs. Precondition: BR-036. The Tech Lead accepts every Epic spec before G1 can be signed. Signed 2026-12-14 (samePerson WARN). | PROPOSAL §2.4 C4, §12; `lrep/lib/signoff.mjs:29,222-234`, `lrep/lib/harness.mjs:108`; questions-log C4 | Q12 approval | Must |
| BR-049 | **G2 design** (after skill 03), signed by **PM + Architect**: ADR-001, ADR-002, DEV-PLAN, TEST-PLAN, the API contracts, the accepted screen designs, the legacy-vs-contract check table with 0 differences for all 65 MVP routes, and the legacy baseline (date and source signature). | PROPOSAL §12; `lrep/lib/signoff.mjs:30` | Q12 approval | Must |
| BR-050 | **G3 release** (after skill 05), signed by **PM + InfoSec (Security) + Operations**: latest full quality-gate run, latest parity run, security findings, every in-scope Epic verified. Later cycle. | PROPOSAL §12; `lrep/lib/signoff.mjs:31` | Q12 approval | Later |
| BR-051 | **Hash-bound signatures**: each signature records a hash of exactly the documents it approves; if any changes, the signature turns `changed` and the gate is signed again. Gate approval and approver are recorded by a person only; LREP never signs. | PROPOSAL §12; `lrep/lib/signoff.mjs:2-4` | Q12 approval | Must |
| BR-052 | **One person, several roles** is flagged (`samePerson`) and shown as WARN in the Standard check. Expected here: PM self-approval and one Tech Lead / Architect. | PROPOSAL §12; `lrep/lib/signoff.mjs:366`, `lrep/lib/harness.mjs:136-137` | Q12 approval | Must |
| BR-053 | **Approval controls**: profile or security-level downgrade needs PM + InfoSec; destructive actions (production, DB, deletion, force-push) always need human approval (coach STANDARD §5.11); signed commits are optional. The PM approves (CQ3) the document migration, archiving a finished requirement, and any change to the legacy baseline. | PROPOSAL §12 | Q12 approval | Must |
| BR-054 | **Reporting**: weekly to the PM (md, LREP Status report); every two weeks to management (short summary); at each gate (G1 / G2 / G3) to the requester (schedule report). | PROPOSAL §12 regular reporting; `README.md:36`, `lrep/lib/schedule.mjs:457` | Q12 approval | Must |
| BR-055 | **Traceability**: every lrep-web behaviour in the 21 MVP screens and every one of the 65 MVP routes is traced as kept or dropped by a recorded decision; the rest is marked `later`. | PROPOSAL §9 KPI 8; `lrep/lib/harness.mjs:4` | Q9 kpi | Must |

### 3.1 KPIs (BR-042 detail)

| # | KPI | Target | How measured |
|---|-----|--------|--------------|
| 1 | G2 signed on time | G2 signed by the committed target date (BR-038) | Signature date in the gate approvals record (`lrep/lib/signoff.mjs:36`) vs. the Schedule target |
| 2 | Decision wait time | Median ≤ 3 working days (created → resolved) | Decision frontmatter `created` / `resolved` (`docs/OPERATING_MODEL.md:185`) |
| 3 | Legacy coverage | 100% of in-scope legacy functions specified, or dropped by an answered owner decision; every route in a contract; every contract operation passes the automated legacy-vs-contract check with 0 differences | Legacy coverage page; G1 and G2 wait on it (`README.md:34`) |
| 4 | Screen designs accepted | 21 / 21 MVP screens accepted before G2 | Screen designs page (`README.md:35`) |
| 5 | Standard compliance | No Standard check or 07 FAIL at G1/G2; WARNs accepted only for the C2 exception (kit copied into workspaces) and AMB-007 (English headings); the repository layout follows §5.3.1, so no structure WARN or FAIL | Standard check report and the 07 review |
| 6 | Agent spend per Epic | Within the per-run cap; average per Epic reported | Run ledger `costUsd` grouped by job (`docs/OPERATING_MODEL.md:188`) |
| 7 | Blocked-action rate | Trending down over the 6 weeks | `.lrep/runs/blocked.jsonl` (`docs/OPERATING_MODEL.md:189`) |
| 8 | Behaviour kept | See BR-055 (21 MVP screens, 65 MVP routes) | Traceability matrix (`lrep/lib/harness.mjs:4`) |

### 3.2 BR ↔ question map (skill 02 input)

| Question | id (`start.mjs`) | BR-ID |
|----------|------------------|-------|
| Q1 | goal | BR-001 |
| Q2 | why | BR-002 – BR-005 |
| Q3 | users | BR-006 – BR-007 |
| Q4 | scenarios | BR-008 – BR-010 |
| Q5 | screens | BR-011 – BR-018 |
| Q6 | interfaces | BR-019 – BR-025 |
| Q7 | nfr | BR-026 – BR-037 |
| Q8 | constraints | BR-038 – BR-041 |
| Q9 | kpi | BR-042 – BR-043, BR-055 |
| Q10 | risks | BR-044 – BR-045 |
| Q11 | stack | BR-046 – BR-047 |
| Q12 | approval | BR-048 – BR-054 |

Counts: 55 BRs; **Must 47**, **Should 3** (BR-043, BR-046, BR-047), **Later 5** (BR-010, BR-013, BR-017, BR-025, BR-050).

## 4. Data lifecycle

LREP keeps no DB; all data is files (JSON, JSONL, Markdown with YAML frontmatter) shared through git (PROPOSAL §11). Its own PII is limited to team identity (BR-037, AMB-008).

| Data | Created | Changed | Deleted / destroyed | Retention |
|------|---------|---------|---------------------|-----------|
| Legacy source | Not applicable (exists before LREP) | Never: read-only | Never by LREP | Not applicable (owned outside LREP) |
| Masked legacy copy (secrets/PII findings) | `lrep protect` scan | Rescanned; must come out clean | Never committed; local only (`lrep/lib/sensitive.mjs:8-11`) | Local machine only; not in git |
| Start answers `docs/planning/start.json` + `PROJECT-PROPOSAL.md` (workspace) | A person saves an answer on the 12 start questions screen | Saved again by a person (who / when recorded) | Clearing an answer removes it (`lrep/lib/start.mjs:115`) | Life of the project (git) |
| Renewal outputs (`docs/renewal/`, `docs/design/`, `mapping/trace/`, `reviews/` in the workspace) | Agents and people during skills 01–03 | Through the workflow; a change after signing re-opens the gate (BR-051) | Only by a person through git | Life of the project (git) |
| Gate signatures (approvals record) | A person signs a gate | Never edited; a changed document turns the signature `changed` | Not applicable | Life of the project (git) |
| Run ledger and history (`.lrep/runs/*.jsonl`, `.lrep/history.jsonl`, `blocked.jsonl`) | Every agent run / `lrep` command (ledger hook) | Append only | Not applicable | Life of the project in git (BR-030); legal retention not applicable |
| Team roster and git identities (names, work e-mails) | Team Lead / git config | By the Team Lead or the user | By a person through git | Life of the project (git); handled per ADR-002 (AMB-008) |
| Machine settings `~/.lrep/settings.json`, trust `~/.claude.json` | Setup page / Setup & settings | By the user on that machine | By the user | Per machine; not in the workspace |

## 5. Permissions and roles

Role names as in lrep-web (`lrep/lib/team.mjs:24`). Gate signing is checked by role (`lrep/lib/signoff.mjs:29-31`).

| Role | Permissions | Area |
|------|-------------|------|
| Developer | Create / join workspaces; run analysis and spec agents; work items in My work; owns Epics, code and PR | Workspace, assigned Epics |
| PM | Answer the 12 start questions; choose the renewal scope; choose gating mode; sign G1, G2 (and G3 later); enter schedule targets | Whole renewal |
| Tech Lead / Architect | Confirm menu groups; accept Epic specs; review contracts, screen designs, Stack & plans; choose the stack; co-sign G2 | Design and specs |
| Team Lead | Keep the roster; assign Epic owners and reviewers | Team & sharing |
| Business Owner (`Owner`) | Resolve owner decisions | Owner decisions |
| QA | Review TEST-PLAN (MVP); parity quality (later) | Test plans, parity |
| InfoSec (Security) | Review Risks & security; give the AI egress approval (G1 precondition); co-sign G3 (later); co-approve a profile / security downgrade | Security |
| Operations | Co-sign G3 (later); not applicable in MVP | Release |
| Agents | Read-only and docs-only scopes; cannot resolve decisions, weaken guardrails or gates, push, deploy, or read secrets (BR-035) | Workspace (never legacy write) |

## 6. External interfaces (business view)

There is no outside network service, DB, MQ or SFTP (BR-019). SLA: not applicable for all (local tool, BR-029).

| External | Work | Frequency | SLA |
|----------|------|-----------|-----|
| Claude Code CLI | Agent runs (analysis, specs, contracts, designs), per-run budget USD 5 | On demand (each run) | Not applicable (per-run cap BR-031) |
| git | Share and back up the workspace | On change; push at least daily | Not applicable |
| Local file system | Read legacy (read-only); settings and workspace trust | On demand | Not applicable |
| Chromium (Chrome / Edge) via playwright-core | Screen renders, shots and comparison | On demand | Not applicable |
| lrep Node CLI | `lrep init` / `analyze` and library calls from the backend | On demand | Not applicable |
| Team chat webhook | Digest posts | Later | Not applicable (later) |
| Renewed application under test | Parity requests | Later | Not applicable (later) |

## 7. Compliance and regulation

`regulated: false` (state file). Skill 01 §6: limited PII (team identity, AMB-008), so skill 03 writes ADR-002 (security) (PROPOSAL §7).

| Regulation | Applies | Requirement |
|------------|---------|-------------|
| Electronic Financial Supervision Regulation | N | Not applicable |
| Personal Information Protection Act | Limited | Team names and work e-mails only (AMB-008), handled per ADR-002; PII found in legacy sources is screened and masked (BR-037) |
| Credit Information Act | N | Not applicable |
| ISMS-P | N | Not applicable |
| PCI-DSS | N | Not applicable (KISA certification not applicable either) |
| Company harness standard (coach v1.20) | Y | Profile `standard`, 13 checklist items (BR-034); gates G1–G3 (BR-048–BR-050); InfoSec AI egress approval before G1 (BR-036); approved C2 exception (BR-005); repository layout per §5.3.1 (AMB-006) |

## 8. Operating policy

### 8.1 Availability
- Service hours: not applicable — local tool, runs when the user starts it on their own machine (127.0.0.1 only, BR-029, BR-032)
- Scheduled maintenance window: not applicable

### 8.2 Backup and recovery
- Backup frequency: workspace pushed to git at least daily (BR-030)
- RTO (Recovery Time Objective): not applicable (no SLA; recover by cloning the workspace from git)
- RPO (Recovery Point Objective): not applicable as a formal target; in practice at most one day of work, given the daily push

### 8.3 Monitoring
- Monitored: run status, cost per run and today's spend, blocked actions (Runs monitor); KPI 1–8 (§3.1); Status report
- Alert channel: not applicable in MVP (in-app Runs monitor and Status report; the team chat webhook is later, BR-025)

---

**Approval history**

| Date | Approver | Comment | Status |
|------|----------|---------|--------|
| 2026-12-14 | Neo Chanthy / PM | Step D review | PENDING |
| 2026-12-14 | Neo Chanthy / PM | Approved with PROJECT-PROPOSAL v1.0 (PM "ok all", 2026-12-14, AMB-003) | APPROVED |
| 2026-12-16 | Neo Chanthy / PM | v1.1: counts 78 = 65 + 13, Spring Boot 3.5, KPI 3/5, RISK-001..020, limited PII, G2 additions, English headings (with PROPOSAL v1.1) | |
