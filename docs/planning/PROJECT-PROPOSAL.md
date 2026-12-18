# Project proposal — lrep-web-renewal

> **Version**: 1.1
> **Written**: 2026-12-14 (v1.0); revised 2026-12-16 (v1.1)
> **Author**: Neo Chanthy (neochanty) / PM
> **Approver**: Neo Chanthy / PM (PM self-approval)
> **Status**: v1.1 APPROVED (2026-12-17, PM, "Approve v1.1, with the line 14 fix"); v1.0 approved 2026-12-14 (see the approval history at the end).
> **Scale**: L (12 questions), confirmed by the PM
> **Project name**: lrep-web-renewal

Sources and how this file was made:

- Template: coach v1.20 `templates/planning/PROJECT-PROPOSAL.template.md`; process: skill `01-plan-project`, steps C/E/F.
- Legacy reference (read-only): lrep-web. Citations below are `file:line` inside that repository. From v1.1, the legacy source for counts is the legacy baseline (CR-001): the Worklyn reference copy of lrep-web, counted on 2026-12-16 at **77 route files and 37 page files**. Agents read the original legacy only through that Worklyn reference, under the written S1 exception AMB-009 (EGRESS-20261216-01): `file:line` citations only, no flagged value copied, gitleaks on. The PM's local legacy (78 / 39) is newer; the differences are tracked as CR-001 and CR-002.
- Document layout: this repository's documents follow coach HARNESS-PROCESS-STANDARD §5.3.1 under `docs/features/lrep-web-renewal/` (AMB-006). The product the renewal builds keeps lrep-web's output layout in user workspaces (§2.4).
- Pass 1 filled the header and §1–§7 (this template puts NFR/security in §7, not §6). Pass 2 filled §8–§12, appendices A–C and the approval history, from the PM's answers to Q8–Q12.
- v1.1 (2026-12-16) applies PM answer set A (the 12 start questions as answered on 2026-12-16, `start.json`) and the final AMB-001..008 (questions-log). The whole document is now in English, headings included (AMB-007).

---

## 1. One-line project definition

> Renew lrep-web on Spring Boot + React with behaviour identical to the legacy, run by the company coach harness standard (gates G1–G3, skills 01–06 in order, and its §5.3.1 document layout).

## 2. Business background and problem

### 2.1 Why now

lrep-web already has its own version of the standard:

- **12 start questions** (`lrep/lib/start.mjs:19-30`)
- **G1/G2 sign-offs** (`src/app/(app)/renewal-start/page.tsx:19-20`)
- a **Standard check** (`src/app/(app)/harness/page.tsx:17`)

It was built before coach v1.20, and there is no record of where it matches the standard and where it differs. lrep-web also runs on Next.js, which the team does not maintain well: the team builds in Java/Spring Boot.

### 2.2 Problem to solve

The renewal does four things:

- keeps all of lrep-web's **behaviour**: features, screens, API and the outputs it creates in user workspaces;
- rebuilds it on Spring Boot + React;
- runs the project itself by coach v1.20: process, gates, profiles, security checklist and the §5.3.1 document layout;
- records each deliberate difference as an approved exception.

### 2.3 Core value proposition

- Teams keep the LREP workflow, screens and outputs they know. Nothing in product behaviour is lost (lrep-web wins on these).
- The renewal project can be checked against coach v1.20: same gates, same profiles, same security checklist, same document layout. Each deliberate difference is written down as an approved exception.
- The platform moves to the company stack: Spring Boot (Java 21) + React. It also runs on Windows 11 and has GitHub Actions CI.

### 2.4 Design principles (decision D, revised by AMB-006)

Rules for what the renewal follows. Where lrep-web and coach v1.20 differ, these decide.

| ID | Principle | Source / citation |
|----|-----------|-------------------|
| C1 | **lrep-web wins on product behaviour and the outputs the product creates** (features, screens, API, files written into user workspaces). **Coach v1.20 governs** process, gates, profiles, the security checklist and **this repository's document structure** (§5.3.1, under `docs/features/lrep-web-renewal/`). Revised by AMB-006 on 2026-12-16; the earlier option D folder exception for this repository no longer applies. | product output table below; questions-log C1, AMB-006 |
| C2 | The renewed LREP **keeps copying the agent kit into each workspace it creates**, as `lrep init` does today. This is an approved exception to §5.3.1 rule 4; the 07 WARN is accepted. | `lrep/test/workspace.test.mjs:10-11` (init lays down `.claude/settings.json`, `.claude/hooks/guard.mjs`, `.claude/agents/…`, `.claude/skills/…`) |
| C3 | **Keep the 12-question screen as it is**; the product saves answers to `docs/planning/` in the user workspace. The questions are identical to coach skill 01. | `lrep/lib/start.mjs:19-30` (12 questions), `lrep/lib/start.mjs:4,34-35` (`docs/planning/start.json`, `docs/planning/PROJECT-PROPOSAL.md`); coach `skills/01-plan-project/SKILL.md:184-197` |
| C4 | **G1 contents as in lrep-web**: the renewal scope plus the Epics, with REQ-IDs. | `lrep/lib/signoff.mjs:29` (G1 approves scope + Epic jobs), `lrep/lib/harness.mjs:108` (every Epic has REQ-IDs) |
| C5 | Routes behind non-MVP screens are marked **later**. Only the **65 MVP routes** need a keep/drop decision. | §5.1 (MVP vs later screens), appendix C |

Where the product puts its outputs in a user workspace today (C1). The renewed product keeps every path. This table describes product behaviour, not this repository's layout.

| Output | lrep-web path (user workspace) | Citation |
|--------|--------------------------------|----------|
| Planning (12 questions, proposal) | `docs/planning/` | `lrep/lib/start.mjs:4,34-35` |
| Design (ADR-001, DEV-PLAN, TEST-PLAN, architecture overview, risk register) | `docs/design/`, `docs/design/adr/` | `lrep/lib/design.mjs:22-30` |
| Renewal work (Epics/jobs, decisions, architecture, reviews, pieces) | `docs/renewal/` | `lrep/lib/workspace.mjs:36-39`, `lrep/lib/reviews.mjs:166`, `lrep/lib/pieces.mjs:24` |
| Reports | `docs/reports/` | `lrep/lib/schedule.mjs:457` |
| Security findings | `docs/security/` | `lrep/lib/security.mjs:18`, `lrep/lib/signoff.mjs:115` |
| Harness state file | `docs/.harness-state.yaml` | `lrep/lib/harness.mjs:3,252` |
| Traceability matrix | `mapping/trace/requirements-trace.csv` | `lrep/lib/harness.mjs:4,252` |
| Standard validation report | `reviews/standard-validation-{YYYYMMDD}.md` | `lrep/lib/harness.mjs:252` |
| Setup and onboarding | `README.md` + `ONBOARDING.md` | `README.md:29` |

This repository's own documents (AMB-006, §5.3.1):

| Content | Repository path |
|---------|-----------------|
| Planning, requirements (with `epics/` JOB-001..008), design (with `adr/` and `contracts/`) | `docs/features/lrep-web-renewal/{planning,requirements,design}/` |
| Traceability | `docs/features/lrep-web-renewal/mapping/` |
| Gate records | `docs/features/lrep-web-renewal/reviews/gates/` |
| State file | `docs/features/lrep-web-renewal/.harness-state.yaml` |
| Egress records | `docs/security/` (repository level) |
| Repository-level 07 reports | `docs/reviews/` |

#### Match with lrep-web

| ID | same | changed by decision | added | later |
|----|------|---------------------|-------|-------|
| C1 | All product output folders and files in the first table; features, screens, API and screen behaviour | Backend Spring Boot (Java 21) and frontend React + Vite replace lrep-web's Next.js stack; coach v1.20 governs process, gates, profiles, the security checklist and this repository's document layout (AMB-006) | Not applicable | Not applicable |
| C2 | Agent kit copied into each new workspace (`lrep/test/workspace.test.mjs:10-11`) | Recorded as an approved exception to §5.3.1 rule 4 (07 WARN accepted) | Not applicable | Not applicable |
| C3 | 12-question screen and its questions (`lrep/lib/start.mjs:19-30`); saved to `docs/planning/` in the workspace (`lrep/lib/start.mjs:34-35`) | Not applicable | Not applicable | Not applicable |
| C4 | G1 = scope + Epics with REQ-IDs (`lrep/lib/signoff.mjs:29`, `lrep/lib/harness.mjs:108`) | Not applicable | InfoSec AI egress approval as a G1 precondition (§7) | Not applicable |
| C5 | MVP screens behave as in lrep-web (§5.1) | Keep/drop decision limited to the 65 MVP routes | Not applicable | Routes behind non-MVP screens (Projects, Build, Parity, Delivery & proof, Quality gates, Ship readiness & release, Schedule) and `autopilot` |
| Platform | Loopback-only local tool; guardrails 1:1 (§7) | Spring Boot (Java 21) + React + Vite | Windows 11 support; GitHub Actions CI | Not applicable |

## 3. Users and personas

All roles below already exist in lrep-web: `docs/OPERATING_MODEL.md:193-200` (§7 Roles), `README.md:31-32` (items 4–5), `lrep/lib/signoff.mjs:29-31` (gate signers) and `lrep/lib/team.mjs:24` (role list).

| User | Persona | Main scenario |
|------|---------|---------------|
| Primary | **Developer**: drives agents from the console, owns Epics, code and PR (`docs/OPERATING_MODEL.md:197`) | Creates the workspace, runs analysis and spec agents, works through My work (scenarios 1–2) |
| Primary | **PM**: chooses the renewal scope, signs G1 and G2 (`lrep/lib/signoff.mjs:29-30`) | Answers the 12 start questions, chooses the scope, signs G1/G2 |
| Primary | **Tech Lead / Architect**: Tech Lead confirms menu groups and accepts Epic specs; Architect reviews contracts, chooses the stack, co-signs G2 (`README.md:32`, `lrep/lib/signoff.mjs:30`) | Reviews specs, API contracts, screen designs and Stack & plans; co-signs G2 |
| Secondary | **Team Lead**: keeps the roster and assigns Epic owners and reviewers (`README.md:31`) | Sets up Team & sharing, assigns work |
| Secondary | **Business Owner** (role `Owner`): resolves owner decisions (`docs/OPERATING_MODEL.md:199`, `lrep/lib/team.mjs:24`) | Answers owner decisions |
| Secondary | **QA**: owns parity test quality (`docs/OPERATING_MODEL.md:200`) | Reviews TEST-PLAN in MVP; parity in a later cycle |
| Secondary | **InfoSec (Security)**: G3 signer (`lrep/lib/signoff.mjs:31`) | Reviews Risks & security; gives the AI egress approval (§7) |
| Operations | **Operations**: G3 signer (`lrep/lib/signoff.mjs:31`) | Release sign-off in a later cycle; Not applicable in MVP |

## 4. Core scenarios (MVP scope)

Behaviour must match lrep-web.

| # | Scenario | Users | Result |
|---|----------|-------|--------|
| 1 | Create workspace → analyse legacy → menu groups and renewal scope → legacy coverage → skill 01 → 02 → **G1** | Developer, PM, Tech Lead | Workspace exists with analysis, confirmed scope, Epics with REQ-IDs and full legacy coverage; G1 signed |
| 2 | Epic specs → owner decisions → API contracts → screen designs → DEV-PLAN / TEST-PLAN / ADR-001 → skill 03 → **G2** | Developer, Tech Lead/Architect, PM, Business Owner | Specs accepted, decisions answered, contracts and screens accepted, plans and ADR-001 written; G2 signed |
| 3 | Build, parity and release (G3): **later cycle**, not in MVP | Not applicable (later) | Not applicable (later) |

## 5. Screens and menu

### 5.1 Menu tree

The renewal reproduces lrep-web's left menu exactly as `src/lib/server/workspace-adapter.ts:166-204` defines it: same sections, names and order. Marks: `[MVP]` or `[later]`. Slugs are in brackets.

```
lrep-web-renewal
├─ Overview                                   (pinned, :167)
│  ├─ Workflow               [start-here]                [MVP]
│  ├─ Status report          [project-dashboard]         [MVP]
│  └─ My work                [my-work]                   [MVP]
├─ 1 Starting                                 (:172)
│  ├─ Setup & settings       [settings]                  [MVP]
│  ├─ Team & sharing         [team]                      [MVP]
│  └─ Projects               [projects]                  [later]
├─ 2 Processing                               (:177)
│  ├─ (Understand)
│  │  ├─ Menu groups & scope     [menu-groups]                 [MVP]
│  │  ├─ 12 start questions      [renewal-start]               [MVP]
│  │  ├─ Routes & call chains    [legacy-analysis-results]     [MVP]
│  │  └─ Risks & security        [security-compliance-audit]   [MVP]
│  ├─ (Decide & specify)
│  │  ├─ Owner decisions         [unknowns-and-decisions]      [MVP]
│  │  ├─ Epics & jobs            [business-jobs-explorer]      [MVP]
│  │  └─ Legacy coverage         [coverage]                    [MVP]
│  ├─ (Design)
│  │  ├─ Screen designs          [screens]                     [MVP]
│  │  ├─ API contracts           [contracts]                   [MVP]
│  │  ├─ Stack & plans           [design]                      [MVP]
│  │  ├─ Target architecture     [target-architecture-draft]   [MVP]
│  │  └─ Gates & signatures      [gates]                       [MVP]
│  └─ (Build)
│     ├─ Build                   [build]                       [later]
│     └─ Parity                  [parity]                      [later]
├─ 3 Final                                    (:193)
│  ├─ Delivery & proof       [delivery]                  [later]
│  ├─ Quality gates          [ci-cd-pipelines]           [later]
│  ├─ Ship readiness & release [ship-quality-report]     [later]
│  └─ Standard check         [harness]                   [MVP]
└─ Agents & runs                              (tools, :199)
   ├─ Agent console          [console]                   [MVP]
   ├─ Runs monitor           [runs]                      [MVP]
   └─ Schedule               [schedule]                  [later]
```

Notes taken from the same file:

- The part labels (Understand, Decide & specify, Design, Build) are attached to the first item of each part. Each one shows that part's progress (`workspace-adapter.ts:160-163,178,182,185,190`).
- In evolve mode, "12 start questions" is hidden and "Legacy coverage" is labelled "Function coverage" (`workspace-adapter.ts:179,184`).
- v1.1: the screen list was checked against the local legacy on 2026-12-16 (39 page files). Build and Legacy coverage now have their own pages there; both were already in the list, so the list is unchanged.

**MVP screens (21)**, each together with its detail pages:

1. Workflow
2. Status report
3. My work
4. Setup & settings
5. Team & sharing
6. Menu groups & scope
7. 12 start questions
8. Routes & call chains
9. Risks & security
10. Owner decisions
11. Epics & jobs
12. Legacy coverage
13. Screen designs
14. API contracts
15. Stack & plans
16. Target architecture
17. Gates & signatures
18. Standard check
19. Agent console
20. Runs monitor
21. Setup page: the first-run page outside the menu (`src/app/setup/page.tsx`)

**Later (7):** Projects, Build, Parity, Delivery & proof, Quality gates, Ship readiness & release, Schedule.

**API routes:** 78 = 65 MVP + 13 later, counted in the local legacy on 2026-12-16. `protect` is MVP and `autopilot` is later (AMB-001); `build` is later (AMB-004). None are dropped: every MVP route gets a Spring Boot controller, an API contract and a parity test against lrep-web (appendix C).

### 5.2 Screen mock-ups and wireframes

Use lrep-web's own screenshots and design reference as the visual baseline (read-only, in the reference repo):

- `docs/screens/*.png`: console, dashboard, decision-detail, decision-resolved, gates, job-detail, jobs, routes, run-detail, runs, screen-design-before-after, security, ship
- `docs/reference/`: `DESIGN.md`, `code.html`, `render_1280.png`, `render_1920.png`, `screen.png`

## 6. External systems

There is no outside network service, DB, MQ or SFTP.

| # | System | Protocol | Direction | Notes |
|---|--------|----------|-----------|-------|
| 1 | Claude Code CLI | Local process: `claude -p … --output-format stream-json`, per-run budget `--max-budget-usd` | Both ways (prompt out, event stream in) | MVP. `src/lib/server/claude-stream.ts:3`, `src/lib/server/config.ts:12` |
| 2 | git | Local process (git CLI) | Both ways | MVP. The workspace is shared through git (`README.md:31`) |
| 3 | Local file system | File I/O: legacy source (read-only), `~/.lrep/settings.json`, `~/.claude.json` (workspace trust) | In (legacy) / both ways (settings, trust) | MVP. `README.md:28,37`, `src/lib/server/settings.ts:29`, `src/lib/server/claude-trust.ts:35` |
| 4 | Chromium (Chrome / Edge) via playwright-core | Local process (CDP via playwright-core) | Out | MVP. `lrep/lib/screencompare.mjs:503-519` |
| 5 | lrep Node CLI | Local process, called by the Spring Boot backend | Both ways | MVP. lrep-web runs `lrep init` / `lrep analyze` (`README.md:28`) and calls the lrep library from its pages (`src/app/(app)/harness/page.tsx:2`) |
| 6 | Team chat webhook | HTTPS POST, Slack-compatible JSON `{text}` | Out | **Later**. `lrep/lib/digest.mjs:60-66` |
| 7 | Renewed application under test | HTTP (parity requests) | Out | **Later**. `lrep/lib/parity.mjs:223` |

## 7. Non-functional requirements (NFR baseline)

| Area | Requirement | Unit |
|------|-------------|------|
| Performance | API P95 < 1 s. Page load P95 < 2 s. Measured on a production build on a developer laptop with the `examples/legacy-shop` workspace. | ms (P95) |
| Availability | Not applicable: a local tool per machine, with no SLA | Not applicable |
| Security | Profile **standard** (see below). Guardrails kept 1:1 with lrep-web, including the loopback-only API that accepts writes only as same-origin JSON. InfoSec AI egress approval: approved 2026-12-14 (EGRESS-20261214-01); region: no data-residency requirement (2026-12-16). Secrets/PII screening of legacy sources kept. PCI-DSS / KISA: Not applicable. | profile / checklist |
| Scalability | Analysis of a legacy of about 5,000 files finishes in ≤ 10 minutes. Progress is shown and the UI stays usable during the run. | minutes per ~5,000 files |
| Usability | A new user creates and analyses a first workspace in ≤ 15 minutes by following ONBOARDING (`README.md:28-29`, item 1) | minutes |
| Operations | Workspace files are backed up through git, pushed at least daily. Run logs and history stay in git for the life of the project (`.lrep/runs/*.jsonl`, `.lrep/history.jsonl`; `docs/OPERATING_MODEL.md:176,184`). Legal audit-log retention: Not applicable. | push frequency / retention |
| Platform | Windows 11 and macOS 14+. Chrome and Edge. JDK 21 and Node ≥ 20.9 on every machine. Binds to 127.0.0.1 only. | supported OS / browser / runtime |
| Cost | USD 5 cap per agent run (lrep-web default: `docs/OPERATING_MODEL.md:162`, `src/lib/server/config.ts:12`) | USD per run |

**Security profile (coach v1.20): stay on `standard`** (confirmed by the PM on 2026-12-16)

| Item | Value |
|------|-------|
| security level | standard |
| active checklist items | 13 |
| block threshold | CVSS ≥ 7.0 |
| cross-validation | once (OpenAI Codex; needs its own egress record) |
| 7-dimension threshold | 90 |
| internet_facing | false |
| sensitive_data | `[team-identity]` (AMB-008) |
| regulated | false |

**Skill 01 §6 checks for financial and regulated work.** One answer is now yes (limited PII, AMB-008), so skill 03 must write **ADR-002 (security)**.

| Check | Answer |
|-------|--------|
| Personal data processed (PII columns expected) | Yes, limited: team members' names and work e-mails in the team roster and in git identities (`lrep/lib/identity.mjs:37,66`; `lrep/lib/piececommit.mjs:37`). No customer data. Handled per ADR-002. PII found in legacy sources is screened and masked (`lrep/lib/sensitive.mjs:1-5`). |
| Financial transactions (exact decimal arithmetic required) | No |
| Regulated (Electronic Financial Supervision Regulation / ISMS-P / Credit Information Act) | Not applicable (`regulated: false`) |
| Audit-log retention duty (7 / 3 years) | Not applicable |
| PCI-DSS / KISA certification | Not applicable |

**Guardrails kept 1:1** from the table in `docs/OPERATING_MODEL.md:151-162` (§4):

- legacy source is read-only;
- agents never read or write secrets;
- dangerous commands are denied (`git push`, `rm -rf`, deploy, destructive SQL and so on);
- agents cannot resolve decisions or weaken guardrails or gates;
- read-only and docs-only agent scopes;
- the code-rules gate and pre-push hook;
- the console API accepts only a loopback Host, and only same-origin JSON for writes (`:161`);
- a spend cap per run.

**Preconditions and controls**

- **G1 precondition:** an InfoSec AI egress approval (coach `templates/security/AI-EGRESS-APPROVAL.template.md`) that covers legacy code sent to Claude. Met by EGRESS-20261214-01 (approved 2026-12-14). Region: no data-residency requirement; the vendor's standard processing region is acceptable (internal, unregulated data).
- **Secrets/PII screening:** keep the screening of legacy sources, with findings masked and kept away from agents and git (`lrep/lib/sensitive.mjs:1-5`). Agents read only the masked copy.
- **Security level:** confirmed by a person when skill 05 first runs.

---

## 8. Constraints

| Category | Content |
|----------|---------|
| Schedule | **Target: G2 within 6 weeks (design only).** The PM enters this as the committed target date on the Schedule page (2027-01-25, six weeks from 2026-12-14). W2 also holds the document migration (AMB-006) and the full legacy analysis. The G2 target stays 2027-01-25; the W4 check in DEV-PLAN decides whether to move it. The build after G2 takes longer, because the backend is rewritten in Java. Dates are forecast the way lrep-web does it: from the PM's per-unit team estimates and, once there is one, LREP's measured pace, compared with the committed target (`lrep/lib/schedule.mjs:6-9`, `lrep/lib/schedule.mjs:41`). |
| Budget | People cost: Not applicable (internal team). Agent spend is tracked as lrep-web does it: a cap per run (`docs/OPERATING_MODEL.md:162`, default USD 5) and today's spend shown in the Runs monitor (`docs/OPERATING_MODEL.md:174`). There is no monthly cap. |
| People | 1 PM: Neo Chanthy. 1 Tech Lead / Architect (one person in both roles). 2 developers. QA and InfoSec part-time, at the gates. Operations at G3. The Team Lead fills the other names in the team roster, as in lrep-web (`README.md:31`). |
| Technology | JDK 21, Spring Boot 3.5, Node ≥ 20.9 (lrep-web's own floor: `package.json:6-8`). |
| Operations | Legacy lrep-web keeps running until the renewal passes G3. |

## 9. Success metrics (KPI)

Measured as lrep-web measures them, from files LREP already writes (`docs/OPERATING_MODEL.md:178-191`, §6).

| # | KPI | Target | How measured |
|---|-----|--------|--------------|
| 1 | G2 signed on time | G2 signed by the committed target date (§8) | Signature date in the gate approvals record (`lrep/lib/signoff.mjs:36`) compared with the Schedule target |
| 2 | Decision wait time | Median ≤ 3 working days (created → resolved) | Decision frontmatter `created` / `resolved` (`docs/OPERATING_MODEL.md:185`) |
| 3 | Legacy coverage | 100% of in-scope legacy functions specified, or dropped by an answered owner decision; every route in a contract; every contract operation passes the automated legacy-vs-contract check with 0 differences | Legacy coverage page; G1 and G2 wait on it (`README.md:34`); legacy-vs-contract check table at G2 |
| 4 | Screen designs accepted | 21 / 21 MVP screens (§5.1) accepted before G2 | Screen designs page; G2 needs every screen accepted (`README.md:35`) |
| 5 | Standard compliance | No Standard check or 07 FAIL at G1/G2; WARNs accepted only for the C2 exception (kit copied into workspaces) and AMB-007 (English headings); the repository layout follows §5.3.1, so there must be no structure WARN or FAIL | Standard check report and the 07 review (`docs/reviews/`) |
| 6 | Agent spend per Epic | Within the per-run cap; the average per Epic is reported | Run ledger `costUsd` grouped by job (`docs/OPERATING_MODEL.md:188`) |
| 7 | Blocked-action rate | Trending down over the 6 weeks | `.lrep/runs/blocked.jsonl` (`docs/OPERATING_MODEL.md:189`) |
| 8 | Behaviour kept | Every lrep-web behaviour in the 21 MVP screens and every one of the 65 MVP API routes (appendix C) is kept or dropped by a recorded decision. The rest is marked `later`. | Traceability matrix in `docs/features/lrep-web-renewal/mapping/` |

- **Baseline:** 2–3 jobs measured in legacy LREP before comparing (`docs/OPERATING_MODEL.md:191`).
- **Deferred to Build:** Epic cycle time (`docs/OPERATING_MODEL.md:184`) and gate first-pass rate (`docs/OPERATING_MODEL.md:186`). They need build and gate runs, which come after G2.

## 10. Known risks and assumptions

### Assumptions

- **The legacy is frozen at a baseline**: the analysis and contracts record the date and source signature of the masked copy they were made from; any later legacy change is a change request re-checked against the baseline.
- Legacy lrep-web stays available read-only until G3.
- Everyone uses Claude Code with a Claude Team account.
- coach v1.20 stays fixed for the MVP.
- The MVP has no DB and no outside service (§6).
- The signers (§12) are available within the 6-week window.

### Risks (detailed in the skill 03 risk register)

Impact / likelihood: H = high, M = medium, L = low. Ratings marked * were not stated by the PM and were assigned here. RISK-014..018 were added in skill 03 (risk register, 2026-12-14); RISK-019..020 were added in v1.1 (2026-12-16).

| ID | Risk | Impact | Likelihood | Response |
|----|------|--------|------------|----------|
| RISK-001 | Hidden legacy behaviour is lost: lrep-web does things no document describes | H | H | Legacy coverage to 100% before G1 (KPI 3); every MVP behaviour kept or dropped by recorded decision (KPI 8) |
| RISK-002 | lrep-web's built-in standard is older than coach v1.20 and differs from it | M | H | Check each step against coach v1.20; record each deliberate difference as an approved exception (§2.4) |
| RISK-003 | Windows support. lrep-web is Mac-first (`README.md:15`): browser lookup lists macOS and Linux paths first (`lrep/lib/screencompare.mjs:510-512`), and the digest setup uses `chmod` / `crontab` (`lrep/lib/digest.mjs:93`). Paths with spaces, such as `D:\Real Projects COOCON\…`, will break unquoted commands. | M | H | Quote every path; test on Windows 11 from sprint 1 |
| RISK-004 | Breaking changes in Spring Boot 3.5, React or Vite | M | M | Pin versions in ADR-001; upgrade only on purpose, with the checks green |
| RISK-005 | Claude Code CLI changes (flags, stream-json events, permissions) | H | M | Keep the CLI call in one backend module; pin and test the CLI version the team uses |
| RISK-006 | Shell deny rules are pattern-based and can be bypassed (`docs/OPERATING_MODEL.md:165`) | H | M | Keep Claude Code's own permission system as the primary control, as lrep-web does (`docs/OPERATING_MODEL.md:165`); unknown commands need a person's approval |
| RISK-007 | AI egress: legacy code, and any secrets or PII in it, sent to Claude | H | M | InfoSec AI egress approval EGRESS-20261214-01 (§7); keep the secrets/PII screening (`lrep/lib/sensitive.mjs:1-5`); agents read only the masked copy |
| RISK-008 | Owner decisions are slow (`docs/OPERATING_MODEL.md:185`: owner latency is usually the bottleneck) | H | M | Median ≤ 3 working days (KPI 2); weekly status to the PM (§12) |
| RISK-009 | Scope creep past MVP A | M | M | Non-MVP screens and their 13 routes stay `later` (§5.1, appendix C); any change goes through the PM |
| RISK-010 | Hooks declared in an agent's frontmatter did not apply when it ran as the main session (`docs/OPERATING_MODEL.md:168`) | H* | L* | Keep the global guard as well as the per-agent hooks (`docs/OPERATING_MODEL.md:168`) |
| RISK-011 | Scanner gaps: XML-only URL mappings and Struts are not supported (`README.md:102`); pattern rules are leads, not verdicts (`docs/OPERATING_MODEL.md:169`) | M* | M* | security-auditor confirms or dismisses each lead; record a gap as a decision when a legacy uses those mappings |
| RISK-012 | The backend rewrite from Next.js API routes (78 `src/app/api/**/route.ts` files plus `src/lib/server/`, `README.md:87`) to Java Spring Boot loses behaviour | H | H | An API contract, an automated legacy-vs-contract check and a parity test against lrep-web for every MVP endpoint (appendix C) |
| RISK-013 | Standard drift: only the C2 exception (kit copied into workspaces) shows as a 07 WARN | L | L | Accept and record the WARN (KPI 5) |
| RISK-014 | Spring Boot 3.5 open-source support ends before or during the build | M | H | Check the spring.io support table before sprint 1; a move to a newer line is a new ADR, decided by the PM; OWASP Dependency Check on every PR |
| RISK-015 | Every machine needs both JDK 21 and Node ≥ 20.9; setup may exceed the 15-minute onboarding target | M | M | Start script checks both runtimes; Setup lists missing items; timed rehearsal in S2 |
| RISK-016 | 65 API contracts and 21 screen designs must be done in 6 weeks, over the year-end holidays, for G2 on 2027-01-25 | H | M | Contracts W2–W3, screens W4–W5, weekly status; the W4 check in DEV-PLAN decides whether to move the target |
| RISK-017 | One person holds every signing role, so no gate has an independent reviewer | M | H | samePerson WARN recorded at each gate; skill 05 cross-validation by another vendor; QA and Operations named at G3 |
| RISK-018 | Parity runs need lrep-web and the renewal side by side; both writing the same workspace would corrupt results | M | M | Fresh workspace copy per server per run; two loopback ports |
| RISK-019 | The legacy changes during the renewal (it already happened with `build` and `coverage`) | M | H | Baseline signature recorded in the analysis and contracts; tasks report files that differ from the baseline; any change is a change request approved by the PM |
| RISK-020 | The document migration (AMB-006) breaks links or references | L | M | `git mv`; link check; G1 path note; 07 afterwards |

## 11. Technology stack

Confirmed by ADR-001 (Accepted 2026-12-14, decision D); final once G2 is signed. **The renewal does not use Next.js.** In lrep-web, Next.js did two jobs: the React pages and the API routes (`package.json:11,31`; `src/app/api/**/route.ts`). The renewal splits them into a Spring Boot backend and a React + Vite frontend.

| Area | Choice |
|------|--------|
| Language / runtime | Java 21 (backend); TypeScript (frontend); JavaScript `.mjs` on Node ≥ 20.9 (CLI) |
| Framework (backend) | Spring Boot 3.5 (Spring Web, REST + JSON), Gradle Kotlin DSL, base package `com.kosign.lrep`. REST controllers replace lrep-web's API routes 1:1 (appendix C). Agent runs (`claude -p` stream-json, spawned by lrep-web's run manager: `README.md:87`) and the `lrep` CLI are started with `ProcessBuilder`. |
| Framework (frontend) | React 19 + Vite + TypeScript + Tailwind 3.4, with lrep-web's `design/tokens.json` and `design/tailwind.preset.cjs`; `react-markdown` + `remark-gfm`; `mermaid` (versions in lrep-web: `package.json:30,33,35-36,47`). Reuse lrep-web's React page code where possible. In production, Spring Boot serves the built React files on 127.0.0.1; during development the Vite dev server is used. |
| CLI | `lrep` Node `.mjs`, zero dependencies, carried over from lrep-web `lrep/` (`README.md:9`, `HANDOFF.md:22`); `playwright-core` 1.63 for screen work (`package.json:32`) |
| DB | None. Files (JSON, JSONL, Markdown with YAML frontmatter) shared through git, as in lrep-web (`README.md:31`) |
| Messaging | Not applicable |
| CI/CD | GitHub Actions on `neochanty/lrep-web-renewal`, running the standard L2 checks on every PR: security-auditor (coach `hooks/ci-security-auditor.yml`), build and tests. Workflow files are written after G2. (lrep-web has no shared CI: `README.md:102`.) |
| Checks | Frontend and CLI: Vitest + ESLint + `tsc` (as in lrep-web: `package.json:16-18`). Backend: JUnit 5 + ArchUnit + Checkstyle / SpotBugs + OWASP Dependency Check (coach STANDARD §5.5). L1: gitleaks. |
| Language (UI / documents / code) | UI in English, as lrep-web (`src/app/layout.tsx:18`, `lang="en"`). Documents fully in English, headings included (AMB-007; the 07 template-structure WARN is accepted). Code comments: English first, then one Korean line, plus `// source: lrep-web file:line` (coach STANDARD §5.3 with the order reversed; recorded in ADR-001). |
| Repository layout | `backend/`, `frontend/`, `lrep/`, `design/`, `docs/features/lrep-web-renewal/` (planning, requirements with `epics/`, design with `adr/` and `contracts/`, mapping, reviews/gates, state file), `docs/security/`, `docs/reviews/`, `.github/workflows/`, `CLAUDE.md`, `AGENTS.md`, `README.md`, `ONBOARDING.md`, `.gitignore`. Code folders are created after G2. |

## 12. Approvals and governance

### Gate mapping

Signers and contents as in lrep-web (`lrep/lib/signoff.mjs:28-32`), with the v1.1 additions.

| Gate | When | Signers | What is approved |
|------|------|---------|------------------|
| G1 analysis | Skill 02 done | PM (`lrep/lib/signoff.mjs:29`) | The renewal scope and the Epic jobs of every in-scope menu group (`lrep/lib/signoff.mjs:29`), each Epic carrying REQ-IDs (`lrep/lib/harness.mjs:108`). Precondition: InfoSec AI egress approval on file (§7). **Signed 2026-12-14** (PM; egress precondition met by EGRESS-20261214-01; samePerson WARN). |
| G2 design | Skill 03 done | PM + Architect (`lrep/lib/signoff.mjs:30`); samePerson WARN | ADR-001, ADR-002 (security), DEV-PLAN, TEST-PLAN, the API contracts and the accepted screen designs (`lrep/lib/signoff.mjs:30`); **added in v1.1:** the legacy-vs-contract check table with 0 differences for all 65 MVP routes, and the legacy baseline (date and source signature). |
| G3 release | Skill 05 done | PM + InfoSec (Security) + Operations (`lrep/lib/signoff.mjs:31`) | The latest full quality-gate run, the latest parity run (measured against the baseline) and the security findings, every in-scope Epic verified (`lrep/lib/signoff.mjs:31`). Later cycle. |

Rules kept from lrep-web:

- **Hash-bound signatures.** Each signature records a hash of exactly the documents it approves. If any of them changes afterwards, the signature turns `changed` and the gate must be signed again (`lrep/lib/signoff.mjs:2-3`).
- **One person, several roles** is flagged (`samePerson`, `lrep/lib/signoff.mjs:366`), and the Standard check shows it as WARN (`lrep/lib/harness.mjs:136-137`). Here the PM self-approves the proposal and the Tech Lead / Architect is one person, so the flag is expected.
- **Tech Lead accepts every Epic spec** before G1 can be signed (`lrep/lib/signoff.mjs:222-234`).
- **Human-only actions** (`docs/OPERATING_MODEL.md:145`): resolving owner decisions; confirming menu groups and choosing the renewal scope; changing guardrails and gate config; `git push`, deploy, publish; architecture approval; release go / no-go.
- **PM approvals (CQ3), added in v1.1:** the document migration, archiving a finished requirement, and any change to the legacy baseline.
- **Signed commits** are optional.
- **Profile or security-level downgrade** needs both PM and InfoSec.
- **Destructive actions** (production, DB, deletion, force-push) always need human approval (coach STANDARD §5.11).

### Regular reporting

| Frequency | Audience | Format |
|-----------|----------|--------|
| Weekly | PM | md: LREP Status report |
| Every two weeks | Management | Short summary |
| At each gate (G1 / G2 / G3) | Requester | Schedule report (`README.md:36`, item 9; `lrep/lib/schedule.mjs:457`) |

---

## Appendix A. Glossary

Terms as lrep-web uses them.

| Term | Definition |
|------|------------|
| Epic | The unit of renewal work: one per menu group, with acceptance criteria that carry REQ-IDs (`lrep/lib/harness.mjs:108`). Has an owner and a reviewer (`README.md:31`). |
| job | The file that holds an Epic, under `docs/renewal/jobs/` in a product workspace (`lrep/lib/harness.mjs:108`); in this repository, under `docs/features/lrep-web-renewal/requirements/epics/`. lrep-web uses "Epic job" for the two together (`lrep/lib/signoff.mjs:29`). |
| owner decision | A question only the business owner can answer. Agents raise it; only a person resolves it (`docs/OPERATING_MODEL.md:145,156`). |
| menu group | A group of legacy screens under one menu, confirmed by a person (the Tech Lead, §3). Each one gets one Epic (`lrep/lib/harness.mjs:105`, `lrep/lib/signoff.mjs:227`). |
| renewal scope | The menu groups this renewal covers, chosen by the PM. The others stay on the legacy (`README.md:30`). |
| legacy coverage | Every function of the part being renewed, and where it is accounted for: spec, contract, design, code, parity (`README.md:34`). |
| legacy baseline | The masked copy of the legacy that the analysis and contracts were made from, identified by date and source signature. A later legacy change is a change request re-checked against it. |
| legacy-vs-contract check | The automated check that each contract operation matches the legacy route at the baseline (paths, methods, fields, shapes, status codes, error messages); the G2 target is 0 differences. |
| contract | An OpenAPI draft per confirmed menu group, built only from what the legacy declares (`lrep/lib/contract.mjs:1-4`). |
| screen design | A design for each screen in scope, drawn from what the legacy screen shows and accepted by a person before G2 (`README.md:35`). |
| piece | One step of a renewal built piece by piece: piece 1 is the foundation, each later piece is one or more menu groups, each with its own G1 / G2 (`lrep/lib/pieces.mjs:1-5`). Later cycle. |
| parity | "Same input, same output" between the legacy and the new system, checked over HTTP with one case per contract endpoint (`lrep/lib/parity.mjs:1-4`). |
| gate | One of the three human approval gates G1 / G2 / G3, signed by people in named roles (`lrep/lib/signoff.mjs:1-4`). |
| run | One agent run or `lrep` command, shown in the Runs monitor with status, cost and blocked actions (`docs/OPERATING_MODEL.md:174-175`). |
| ledger | The plain-JSON run records `.lrep/runs/*.json[l]` and `blocked.jsonl` (`docs/OPERATING_MODEL.md:176`), written by the ledger hook (`README.md:84`). |
| workspace | The folder `lrep init` creates beside the legacy (legacy read-only), holding all renewal outputs and shared through git (`README.md:28,31`). |

## Appendix B. References

lrep-web (read-only reference; agents read only the masked copy):

- `README.md`: what LREP does, the workflow items 1–10, repository layout, status
- `ONBOARDING.md`: first-time use
- `docs/OPERATING_MODEL.md`: cycle, human-only actions (§3), guardrails (§4), metrics (§6), roles (§7)
- `docs/IMPLEMENTATION_SPEC.md`: implementation specification
- `docs/reference/DESIGN.md`: design reference (with `docs/reference/` renders)
- `HANDOFF.md`: handoff notes and repository map

coach v1.20:

- `README.md`
- `HARNESS-PROCESS-STANDARD.md`
- `templates/planning/PROJECT-PROPOSAL.template.md` (this file's template)

## Appendix C. API inventory (lrep-web routes)

Counted in the local legacy on 2026-12-16: **78** files match `src/app/api/**/route.ts` (v1.0 counted 77 on 2026-12-14; the new one is `build`). Paths below are relative to `/api/`. Split: **65 MVP + 13 later = 78**. `protect` is MVP and `autopilot` is later (AMB-001); `build` is later (AMB-004). **None are dropped**: every MVP route keeps its behaviour and gets a Spring Boot controller, an API contract and a parity test against lrep-web (RISK-012). The count is tied to the legacy baseline; a later change to the route list is a change request (RISK-019).

**MVP (65)**

| # | Area | Routes | Count |
|---|------|--------|-------|
| 1 | Setup | `setup/create`, `setup/forget`, `setup/git`, `setup/git-init`, `setup/hook-install`, `setup/join`, `setup/open`, `setup/suggest`, `setup/tool`, `setup/trust`, `setup/update-tool` | 11 |
| 2 | Settings and machine | `settings`, `health`, `models`, `agents` | 4 |
| 3 | Legacy | `legacy/asset`, `legacy/file`, `legacy/render`, `legacy/screen`, `legacy/search` | 5 |
| 4 | Groups and scope | `groups/confirm`, `scope` | 2 |
| 5 | Files | `fs`, `files` | 2 |
| 6 | Start and overview | `start`, `next`, `activity`, `changes`, `my-work`, `team` | 6 |
| 7 | Decisions | `decisions/[id]/advise`, `decisions/[id]/defer`, `decisions/[id]/reopen`, `decisions/[id]/resolve`, `decisions/upcoming` | 5 |
| 8 | Jobs (Epics) | `jobs/[id]`, `jobs/[id]/ask`, `jobs/[id]/check`, `jobs/[id]/reopen`, `jobs/[id]/sections`, `jobs/[id]/status` | 6 |
| 9 | Reviews | `reviews` | 1 |
| 10 | Design | `contracts/[group]`, `design` | 2 |
| 11 | Screens | `screens`, `screens/flows`, `screens/reference/[name]/[...path]`, `screens/render`, `screens/shot`, `screens/style`, `prototype` | 7 |
| 12 | Security | `security`, `security/leads`, `protect` | 3 |
| 13 | Gates and standard | `gates`, `harness` | 2 |
| 14 | Runs | `runs`, `runs/[id]`, `runs/[id]/cancel`, `runs/[id]/copy`, `runs/[id]/diff`, `runs/[id]/revert`, `runs/[id]/share`, `runs/by-group`, `runs/queue` | 9 |
| | | **MVP total** | **65** |

**Later (13)**: behind non-MVP screens (§5.1, C5), plus `autopilot` (AMB-001) and `build` (AMB-004)

`pieces`, `pieces/accept`, `pieces/start`, `gate-steps`, `parity`, `delivery`, `release`, `app`, `legacy-run`, `preview`, `schedule`, `autopilot`, `build`

---

**Approval history**

| Date | Approver | Comment | Status |
|------|----------|---------|--------|
| 2026-12-14 | Neo Chanthy / PM | Step D review | PENDING |
| 2026-12-14 | Neo Chanthy / PM | Approved in Worklyn chat: "I approve PROJECT-PROPOSAL v1.0" | APPROVED |
| 2026-12-17 | Neo Chanthy / PM | v1.1 approved in the planning chat: "Approve v1.1, with the line 14 fix" (line 14 = legacy reference and baseline counts, fixed before this entry) | APPROVED |

**Revision history**

| Version | Date | Change | PM approval |
|---------|------|--------|-------------|
| 1.0 | 2026-12-14 | First approved version | Approved 2026-12-14 (see approval history) |
| 1.1 | 2026-12-16 | PM answer set A applied (Q1, Q2, Q5, Q7–Q12; Q3, Q4, Q6 unchanged); routes 78 = 65 MVP + 13 later (AMB-001, AMB-004); C1 revised by AMB-006 (repository documents follow §5.3.1); limited PII and ADR-002 required (AMB-008); legacy baseline assumption; RISK-001..020; G2 additions; whole document translated to English, headings included (AMB-007); 2026-12-17 line 14 fix (Worklyn reference under AMB-009; baseline 77 routes / 37 pages, CR-001) | Approved 2026-12-17 (see approval history) |
