# 프로젝트 기획서 — lrep-web-renewal

> **버전**: 1.0
> **작성일**: 2026-12-14
> **작성자**: 짠티 (Neo Chanthy, neochanty) / PM
> **결재자**: 짠티 (Neo Chanthy) / PM (PM self-approval)
> **상태**: APPROVED v1.0 (2026-12-14, 짠티 PM)
> **개발 규모**: L (12 questions), confirmed by PM
> **프로젝트명**: lrep-web-renewal

Sources and how this file was made:

- Template: coach v1.20 `templates/planning/PROJECT-PROPOSAL.template.md`; process: skill `01-plan-project`, steps C/E/F.
- Legacy reference (read-only): lrep-web, local path `D:\Real Projects COOCON\irep-web\lrep-web`. Citations below are `file:line` inside that repository. Each one was opened and checked when this file was written.
- Folder layout: lrep-web's own structure (PM decision option D, approved exception to HARNESS-PROCESS-STANDARD §5.3.1). See §2.4.
- Pass 1 filled the header and §1–§7 (this template puts NFR/security in §7, not §6). Pass 2 filled §8–§12, appendices A–C and 결재 이력, from the PM's answers to Q8–Q12.

---

## 1. 프로젝트 한 줄 정의

> Bring LREP's renewal workflow in line with the company coach harness standard (게이트 G1–G3, skills 01–06 in order), and keep lrep-web's own folder structure as an approved exception.

## 2. 비즈니스 배경 / 문제

### 2.1 왜 지금 해야 하는가

lrep-web already has its own version of the standard:

- **12 start questions** (`lrep/lib/start.mjs:19-30`)
- **G1/G2 sign-offs** (`src/app/(app)/renewal-start/page.tsx:19-20`)
- a **Standard check** (`src/app/(app)/harness/page.tsx:17`)

It was built before coach v1.20. The company harness standard is now at v1.20, which defines profiles, a security checklist and gates. LREP's workflow therefore needs to be checked against that version.

### 2.2 해결하려는 문제

lrep-web's version of the standard is older than coach v1.20, and no one has recorded where it matches the standard and where it differs. The renewal does four things:

- keeps all of lrep-web's behaviour and structure;
- rebuilds it on Spring Boot + React;
- checks it against coach v1.20 (profiles, security checklist, gates);
- records each place where it deliberately differs.

### 2.3 핵심 가치 제안

- Teams keep the LREP workflow, screens and outputs they know. Nothing in behaviour or structure is lost (lrep-web wins on these).
- The renewal process can be checked against coach v1.20: same gates, same profiles, same security checklist. Each deliberate difference is written down as an approved exception.
- The platform moves to the company stack: Spring Boot (Java 21) + React. It also runs on Windows 11 and has GitHub Actions CI.

### 2.4 Design principles (PM decision D)

Rules for what the renewal follows. Where lrep-web and coach v1.20 differ, these decide.

| ID | Principle | Source / citation |
|----|-----------|-------------------|
| C1 | **lrep-web wins on structure and outputs**, and on features and screen behaviour. **Coach v1.20 governs** process, gates, profiles and the security checklist. The only structural addition is `docs/requirements/`. | see the folder table below |
| C2 | The renewed LREP **keeps copying the agent kit into each workspace it creates**, as `lrep init` does today. This is an approved exception to §5.3.1 rule 4; the 07 WARN is accepted. | `lrep/test/workspace.test.mjs:10-11` (init lays down `.claude/settings.json`, `.claude/hooks/guard.mjs`, `.claude/agents/…`, `.claude/skills/…`) |
| C3 | **Keep the 12-question screen as it is** and save answers to `docs/planning/`. The questions are identical to coach skill 01. | `lrep/lib/start.mjs:19-30` (12 questions), `lrep/lib/start.mjs:4,34-35` (`docs/planning/start.json`, `docs/planning/PROJECT-PROPOSAL.md`); coach `skills/01-plan-project/SKILL.md:184-197` |
| C4 | **G1 contents as in lrep-web**: the renewal scope plus the Epics, with REQ-IDs. | `lrep/lib/signoff.mjs:29` (G1 approves scope + Epic jobs), `lrep/lib/harness.mjs:108` (every Epic has REQ-IDs) |
| C5 | Routes behind non-MVP screens are marked **later**. Only the **64 MVP routes** need a keep/drop decision. | §5.1 (MVP vs later screens) |

Where lrep-web puts its outputs today (C1). The renewal keeps every path.

| Output | lrep-web path | Citation |
|--------|---------------|----------|
| Planning (12 questions, proposal) | `docs/planning/` | `lrep/lib/start.mjs:4,34-35` |
| Design (ADR-001, DEV-PLAN, TEST-PLAN, architecture overview, risk register) | `docs/design/`, `docs/design/adr/` | `lrep/lib/design.mjs:22-30` |
| Renewal work (Epics/jobs, decisions, architecture, reviews, pieces) | `docs/renewal/` | `lrep/lib/workspace.mjs:36-39`, `lrep/lib/reviews.mjs:166`, `lrep/lib/pieces.mjs:24` |
| Reports | `docs/reports/` | `lrep/lib/schedule.mjs:457` |
| Security findings | `docs/security/` | `lrep/lib/security.mjs:18`, `lrep/lib/signoff.mjs:115` |
| Harness state file | `docs/.harness-state.yaml` | `lrep/lib/harness.mjs:3,252` |
| Traceability matrix | `mapping/trace/requirements-trace.csv` | `lrep/lib/harness.mjs:4,252` |
| Standard validation report | `reviews/standard-validation-{YYYYMMDD}.md` | `lrep/lib/harness.mjs:252` |
| Setup and onboarding | `README.md` + `ONBOARDING.md` | `README.md:29` |
| Business requirements (**added**) | `docs/requirements/` | 해당 없음 (new; not in lrep-web) |

#### Match with lrep-web

| ID | same | changed by decision | added | later |
|----|------|---------------------|-------|-------|
| C1 | All output folders and files in the table above; features and screen behaviour | Backend Spring Boot (Java 21) and frontend React + Vite replace lrep-web's current web stack; coach v1.20 governs process, gates, profiles and the security checklist | `docs/requirements/` (the only structural addition) | 해당 없음 |
| C2 | Agent kit copied into each new workspace (`lrep/test/workspace.test.mjs:10-11`) | Recorded as an approved exception to §5.3.1 rule 4 (07 WARN accepted) | 해당 없음 | 해당 없음 |
| C3 | 12-question screen and its questions (`lrep/lib/start.mjs:19-30`); saved to `docs/planning/` (`lrep/lib/start.mjs:34-35`) | 해당 없음 | 해당 없음 | 해당 없음 |
| C4 | G1 = scope + Epics with REQ-IDs (`lrep/lib/signoff.mjs:29`, `lrep/lib/harness.mjs:108`) | 해당 없음 | InfoSec AI egress approval as a G1 precondition (§7) | 해당 없음 |
| C5 | MVP screens behave as in lrep-web (§5.1) | Keep/drop decision limited to the 64 MVP routes | 해당 없음 | Routes behind non-MVP screens (Projects, Build, Parity, Delivery & proof, Quality gates, Ship readiness & release, Schedule) |
| Platform | Loopback-only local tool; guardrails 1:1 (§7) | Spring Boot (Java 21) + React + Vite | Windows 11 support; GitHub Actions CI | 해당 없음 |

## 3. 사용자 / 페르소나

All roles below already exist in lrep-web: `docs/OPERATING_MODEL.md:193-200` (§7 Roles), `README.md:31-32` (items 4–5), `lrep/lib/signoff.mjs:29-31` (gate signers) and `lrep/lib/team.mjs:24` (role list).

| 사용자 | 페르소나 | 주 사용 시나리오 |
|--------|---------|----------------|
| 1차 | **Developer**: drives agents from the console, owns Epics, code and PR (`docs/OPERATING_MODEL.md:197`) | Creates the workspace, runs analysis and spec agents, works through My work (scenarios 1–2) |
| 1차 | **PM**: chooses the renewal scope, signs G1 and G2 (`lrep/lib/signoff.mjs:29-30`) | Answers the 12 start questions, chooses the scope, signs G1/G2 |
| 1차 | **Tech Lead / Architect**: Tech Lead confirms menu groups and accepts Epic specs; Architect reviews contracts, chooses the stack, co-signs G2 (`README.md:32`, `lrep/lib/signoff.mjs:30`) | Reviews specs, API contracts, screen designs and Stack & plans; co-signs G2 |
| 2차 | **Team Lead**: keeps the roster and assigns Epic owners and reviewers (`README.md:31`) | Sets up Team & sharing, assigns work |
| 2차 | **Business Owner** (role `Owner`): resolves owner decisions (`docs/OPERATING_MODEL.md:199`, `lrep/lib/team.mjs:24`) | Answers owner decisions |
| 2차 | **QA**: owns parity test quality (`docs/OPERATING_MODEL.md:200`) | Reviews TEST-PLAN in MVP; parity in a later cycle |
| 2차 | **InfoSec (Security)**: G3 signer (`lrep/lib/signoff.mjs:31`) | Reviews Risks & security; gives the AI egress approval (§7) |
| 운영 | **Operations**: G3 signer (`lrep/lib/signoff.mjs:31`) | Release sign-off in a later cycle; 해당 없음 in MVP |

## 4. 핵심 시나리오 (MVP 범위)

Behaviour must match lrep-web.

| # | 시나리오 | 사용자 | 결과 |
|---|---------|--------|------|
| 1 | Create workspace → analyse legacy → menu groups and renewal scope → legacy coverage → skill 01 → 02 → **G1** | Developer, PM, Tech Lead | Workspace exists with analysis, confirmed scope, Epics with REQ-IDs and full legacy coverage; G1 signed |
| 2 | Epic specs → owner decisions → API contracts → screen designs → DEV-PLAN / TEST-PLAN / ADR-001 → skill 03 → **G2** | Developer, Tech Lead/Architect, PM, Business Owner | Specs accepted, decisions answered, contracts and screens accepted, plans and ADR-001 written; G2 signed |
| 3 | Build, parity and release (G3): **later cycle**, not in MVP | 해당 없음 (later) | 해당 없음 (later) |

## 5. 화면 / 메뉴 구성

### 5.1 메뉴 트리 (있으면)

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

### 5.2 화면 시안 / 와이어프레임

Use lrep-web's own screenshots and design reference as the visual baseline (read-only, in the reference repo):

- `docs/screens/*.png`: console, dashboard, decision-detail, decision-resolved, gates, job-detail, jobs, routes, run-detail, runs, screen-design-before-after, security, ship
- `docs/reference/`: `DESIGN.md`, `code.html`, `render_1280.png`, `render_1920.png`, `screen.png`

## 6. 외부 시스템 연동

There is no outside network service, DB, MQ or SFTP.

| # | 시스템 | 프로토콜 | 방향 | 비고 |
|---|--------|---------|------|------|
| 1 | Claude Code CLI | Local process: `claude -p … --output-format stream-json`, per-run budget `--max-budget-usd` | 양방향 (prompt out, event stream in) | MVP. `src/lib/server/claude-stream.ts:3`, `src/lib/server/config.ts:12` |
| 2 | git | Local process (git CLI) | 양방향 | MVP. The workspace is shared through git (`README.md:31`) |
| 3 | Local file system | File I/O: legacy source (read-only), `~/.lrep/settings.json`, `~/.claude.json` (workspace trust) | 수신 (legacy) / 양방향 (settings, trust) | MVP. `README.md:28,37`, `src/lib/server/settings.ts:29`, `src/lib/server/claude-trust.ts:35` |
| 4 | Chromium (Chrome / Edge) via playwright-core | Local process (CDP via playwright-core) | 송신 | MVP. `lrep/lib/screencompare.mjs:503-519` |
| 5 | lrep Node CLI | Local process, called by the Spring Boot backend | 양방향 | MVP. lrep-web runs `lrep init` / `lrep analyze` (`README.md:28`) and calls the lrep library from its pages (`src/app/(app)/harness/page.tsx:2`) |
| 6 | Team chat webhook | HTTPS POST, Slack-compatible JSON `{text}` | 송신 | **Later**. `lrep/lib/digest.mjs:60-66` |
| 7 | Renewed application under test | HTTP (parity requests) | 송신 | **Later**. `lrep/lib/parity.mjs:223` |

## 7. 비기능 요구 (NFR Baseline)

| 영역 | 요구사항 | 측정 단위 |
|------|---------|----------|
| 성능 | API P95 < 1 s. Page load P95 < 2 s. Measured on a production build on a developer laptop with the `examples/legacy-shop` workspace. | ms (P95) |
| 가용성 | 해당 없음: a local tool per machine, with no SLA | 해당 없음 |
| 보안 | Profile **standard** (see below). Guardrails kept 1:1 with lrep-web, including the loopback-only API that accepts writes only as same-origin JSON. InfoSec AI egress approval required before G1. Secrets/PII screening of legacy sources kept. PCI-DSS / KISA: 해당 없음. | profile / checklist |
| 확장성 | Analysis of a legacy of about 5,000 files finishes in ≤ 10 minutes. Progress is shown and the UI stays usable during the run. | minutes per ~5,000 files |
| 사용성 | A new user creates and analyses a first workspace in ≤ 15 minutes by following ONBOARDING (`README.md:28-29`, item 1) | minutes |
| 운영 | Workspace files are backed up through git, pushed at least daily. Run logs and history stay in git for the life of the project (`.lrep/runs/*.jsonl`, `.lrep/history.jsonl`; `docs/OPERATING_MODEL.md:176,184`). Legal audit-log retention: 해당 없음. | push frequency / retention |
| 플랫폼 | Windows 11 and macOS 14+. Chrome and Edge. JDK 21 and Node ≥ 20.9 on every machine. Binds to 127.0.0.1 only. | supported OS / browser / runtime |
| 비용 | USD 5 cap per agent run (lrep-web default: `docs/OPERATING_MODEL.md:162`, `src/lib/server/config.ts:12`) | USD per run |

**Security profile (coach v1.20): stay on `standard`**

| Item | Value |
|------|-------|
| security level | standard |
| active checklist items | 13 |
| block threshold | CVSS ≥ 7.0 |
| cross-validation | once |
| 7-dimension threshold | 90 |
| internet_facing | false |
| sensitive_data | `[]` |
| regulated | false |

**Skill 01 §6 금융권 / 규제 산업 추가 점검:** all answers are no / 해당 없음, so skill 03 does not need a separate security ADR on this basis.

| 점검 항목 | 확인 |
|----------|------|
| 개인정보 처리 여부 (PII 컬럼 예상) | 아니오. LREP keeps no PII of its own. PII found in legacy sources is screened and masked (`lrep/lib/sensitive.mjs:1-5`). |
| 금융 거래 처리 여부 (BigDecimal 필수 영역) | 아니오 |
| 규제 대상 (전자금융감독규정 / ISMS-P / 신용정보법) | 해당 없음 |
| 감사 로그 보존 의무 (7 년 / 3 년) | 해당 없음 |
| PCI-DSS / KISA 인증 요구 | 해당 없음 |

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

- **G1 precondition:** an InfoSec AI egress approval (coach `templates/security/AI-EGRESS-APPROVAL.template.md`) that covers legacy code sent to Claude.
- **Secrets/PII screening:** keep the screening of legacy sources, with findings masked and kept away from agents and git (`lrep/lib/sensitive.mjs:1-5`).

---

## 8. 제약 사항

| 분류 | 내용 |
|------|------|
| 일정 | **Target: G2 within 6 weeks (design only).** The PM enters this as the committed target date on the Schedule page (2027-01-25, six weeks from this document's date 2026-12-14). The build after G2 takes longer, because the backend is rewritten in Java. Dates are forecast the way lrep-web does it: from the PM's per-unit team estimates and, once there is one, LREP's measured pace, compared with the committed target (`lrep/lib/schedule.mjs:6-9`, `lrep/lib/schedule.mjs:41` for the estimates and targets kept in the plan). |
| 예산 | People cost: 해당 없음 (internal team). Agent spend is tracked as lrep-web does it: a cap per run (`docs/OPERATING_MODEL.md:162`, default USD 5) and today's spend shown in the Runs monitor (`docs/OPERATING_MODEL.md:174`). There is no monthly cap. |
| 인력 | 1 PM: 짠티 (Neo Chanthy). 1 Tech Lead / Architect (one person in both roles). 2 developers. QA and InfoSec part-time, at the gates. Operations at G3. The Team Lead fills the other names in the team roster, as in lrep-web (`README.md:31`). |
| 기술 | JDK 21, Spring Boot 3, Node ≥ 20.9 (lrep-web's own floor: `package.json:6-8`). |
| 운영 | Legacy lrep-web keeps running until the renewal passes G3. |

## 9. 성공 지표 (KPI)

Measured as lrep-web measures them, from files LREP already writes (`docs/OPERATING_MODEL.md:178-191`, §6).

| # | KPI | 목표 | 측정 방법 |
|---|-----|------|---------|
| 1 | G2 signed on time | G2 signed by the committed target date (§8) | Signature date in `docs/gates/approvals.json` (`lrep/lib/signoff.mjs:36`) compared with the Schedule target |
| 2 | Decision wait time | Median ≤ 3 working days (created → resolved) | Decision frontmatter `created` / `resolved` (`docs/OPERATING_MODEL.md:185`) |
| 3 | Legacy coverage | 100% of in-scope legacy functions specified, or dropped by an answered owner decision; every route in a contract | Legacy coverage page; G1 and G2 wait on it (`README.md:34`) |
| 4 | Screen designs accepted | 21 / 21 MVP screens (§5.1) accepted before G2 | Screen designs page; G2 needs every screen accepted (`README.md:35`) |
| 5 | Standard compliance | No Standard check or 07 FAIL at G1 and G2. WARNs for the approved structure exceptions (C1, C2) are accepted. | Standard check report `reviews/standard-validation-{YYYYMMDD}.md` (`lrep/lib/harness.mjs:252`) and the 07 review |
| 6 | Agent spend per Epic | Within the per-run cap; the average per Epic is reported | Run ledger `costUsd` grouped by job (`docs/OPERATING_MODEL.md:188`) |
| 7 | Blocked-action rate | Trending down over the 6 weeks | `.lrep/runs/blocked.jsonl` (`docs/OPERATING_MODEL.md:189`) |
| 8 | Behaviour kept | Every lrep-web behaviour in the 21 MVP screens and every one of the 64 MVP API routes (부록 C) is kept or dropped by a recorded decision. The rest is marked `later`. | `mapping/trace/requirements-trace.csv` (`lrep/lib/harness.mjs:4`) |

- **Baseline:** 2–3 jobs measured in legacy LREP before comparing (`docs/OPERATING_MODEL.md:191`).
- **Deferred to Build:** Epic cycle time (`docs/OPERATING_MODEL.md:184`) and gate first-pass rate (`docs/OPERATING_MODEL.md:186`). They need build and gate runs, which come after G2.

## 10. 사전 식별 위험 / 가정

### 가정

- Legacy lrep-web stays available read-only until G3.
- Everyone uses Claude Code with a Claude Team account.
- coach v1.20 stays fixed for the MVP.
- The MVP has no DB and no outside service (§6).
- The signers (§12) are available within the 6-week window.

### 위험 (상세는 Skill 3 의 risk-register.md 에서 보강)

영향 / 확률: H = high, M = medium, L = low. Ratings marked * were not stated by the PM and were assigned here.

| ID | 위험 | 영향 | 확률 | 대응 |
|----|------|------|------|------|
| RISK-001 | Hidden legacy behaviour is lost: lrep-web does things no document describes | H | H | Legacy coverage to 100% before G1 (KPI 3); every MVP behaviour kept or dropped by recorded decision (KPI 8) |
| RISK-002 | lrep-web's built-in standard is older than coach v1.20 and differs from it | M | H | Check each step against coach v1.20; record each deliberate difference as an approved exception (§2.4) |
| RISK-003 | Windows support. lrep-web is Mac-first (`README.md:15`): browser lookup lists macOS and Linux paths first (`lrep/lib/screencompare.mjs:510-512`), and the digest setup uses `chmod` / `crontab` (`lrep/lib/digest.mjs:93`). Paths with spaces, such as `D:\Real Projects COOCON\…`, will break unquoted commands. | M | H | Quote every path; test on Windows 11 from sprint 1 |
| RISK-004 | Breaking changes in Spring Boot 3, React or Vite | M | M | Pin versions in ADR-001; upgrade only on purpose, with the checks green |
| RISK-005 | Claude Code CLI changes (flags, stream-json events, permissions) | H | M | Keep the CLI call in one backend module; pin and test the CLI version the team uses |
| RISK-006 | Shell deny rules are pattern-based and can be bypassed (`docs/OPERATING_MODEL.md:165`) | H | M | Keep Claude Code's own permission system as the primary control, as lrep-web does (`docs/OPERATING_MODEL.md:165`); unknown commands need a person's approval |
| RISK-007 | AI egress: legacy code, and any secrets or PII in it, sent to Claude | H | M | InfoSec AI egress approval before G1 (§7); keep the secrets/PII screening (`lrep/lib/sensitive.mjs:1-5`) |
| RISK-008 | Owner decisions are slow (`docs/OPERATING_MODEL.md:185`: owner latency is usually the bottleneck) | H | M | Median ≤ 3 working days (KPI 2); weekly status to the PM (§12) |
| RISK-009 | Scope creep past MVP A | M | M | Non-MVP screens and their routes stay `later` (§5.1, 부록 C); any change goes through the PM |
| RISK-010 | Hooks declared in an agent's frontmatter did not apply when it ran as the main session (`docs/OPERATING_MODEL.md:168`) | H* | L* | Keep the global guard as well as the per-agent hooks (`docs/OPERATING_MODEL.md:168`) |
| RISK-011 | Scanner gaps: XML-only URL mappings and Struts are not supported (`README.md:102`); pattern rules are leads, not verdicts (`docs/OPERATING_MODEL.md:169`) | M* | M* | security-auditor confirms or dismisses each lead; record a gap as a decision when a legacy uses those mappings |
| RISK-012 | The backend rewrite from Next.js API routes (77 `src/app/api/**/route.ts` plus `src/lib/server/`, `README.md:87`) to Java Spring Boot loses behaviour | H | H | An API contract and a parity test against lrep-web for every endpoint (부록 C) |
| RISK-013 | Standard drift from the approved structure exceptions (state file in `docs/`, kit copied into workspaces, §2.4 C1–C2) shows as 07 WARN | L | H | Accept and record each WARN (KPI 5) |

## 11. 기술 스택 선호 (참고용 — 확정은 ADR-001)

Reference only; ADR-001 at step 03 confirms it. **The renewal does not use Next.js.** In lrep-web, Next.js did two jobs: the React pages and the API routes (`package.json:11,31`; `src/app/api/**/route.ts`). The renewal splits them into a Spring Boot backend and a React + Vite frontend.

| 영역 | 선호 |
|------|------|
| 언어 / 런타임 | Java 21 (backend); TypeScript (frontend); JavaScript `.mjs` on Node ≥ 20.9 (CLI) |
| 프레임워크 (backend) | Spring Boot 3 (Spring Web, REST + JSON), Gradle Kotlin DSL, base package `com.kosign.lrep`. REST controllers replace lrep-web's API routes 1:1 (부록 C). Agent runs (`claude -p` stream-json, spawned by lrep-web's run manager: `README.md:87`) and the `lrep` CLI are started with `ProcessBuilder`. |
| 프레임워크 (frontend) | React 19 + Vite + Tailwind 3.4, with lrep-web's `design/tokens.json` and `design/tailwind.preset.cjs`; `react-markdown` + `remark-gfm`; `mermaid` (versions in lrep-web: `package.json:30,33,35-36,47`). Reuse lrep-web's React page code where possible. In production, Spring Boot serves the built React files on 127.0.0.1; during development the Vite dev server is used. |
| CLI | `lrep` Node `.mjs`, zero dependencies, carried over from lrep-web `lrep/` (`README.md:9`, `HANDOFF.md:22`); `playwright-core` 1.63 for screen work (`package.json:32`) |
| DB | None. Files (JSON, JSONL, Markdown with YAML frontmatter) shared through git, as in lrep-web (`README.md:31`) |
| 메시징 | 해당 없음 |
| CI/CD | GitHub Actions on `neochanty/lrep-web-renewal`, running the standard L2 checks on every PR: security-auditor (coach `hooks/ci-security-auditor.yml`), build and tests. Workflow files are written after G2. (lrep-web has no shared CI: `README.md:102`.) |
| 검사 | Frontend and CLI: Vitest + ESLint + `tsc` (as in lrep-web: `package.json:16-18`). Backend: JUnit 5 + ArchUnit + Checkstyle / SpotBugs + OWASP Dependency Check (coach STANDARD §5.5). L1: gitleaks. |
| 언어 (UI / 문서 / 코드) | UI in English, as lrep-web (`src/app/layout.tsx:18`, `lang="en"`). Documents keep the Korean template headings, with English content and Korean key terms. Code comments: English first, then one Korean line, plus `// source: lrep-web file:line` (coach STANDARD §5.3 with the order reversed; to be recorded in ADR-001). |
| 저장소 구조 | `backend/`, `frontend/`, `lrep/`, `design/`, `docs/`, `mapping/`, `reviews/`, `.github/workflows/`, `CLAUDE.md`, `AGENTS.md`, `README.md`, `ONBOARDING.md`, `.gitignore`. Code folders are created after G2. |

## 12. 결재 / 거버넌스

### 결재 게이트 매핑

Signers and contents as in lrep-web (`lrep/lib/signoff.mjs:28-32`).

| 게이트 | 시점 | 결재자 | 승인 대상 |
|--------|------|--------|----------|
| G1 분석 | Skill 2 완료 | PM (`lrep/lib/signoff.mjs:29`) | The renewal scope and the Epic jobs of every in-scope menu group (`lrep/lib/signoff.mjs:29`), each Epic carrying REQ-IDs (`lrep/lib/harness.mjs:108`). Precondition: InfoSec AI egress approval on file (§7). |
| G2 설계 | Skill 3 완료 | PM + 아키텍트 (`lrep/lib/signoff.mjs:30`) | ADR-001, DEV-PLAN, TEST-PLAN, the API contracts and the accepted screen designs (`lrep/lib/signoff.mjs:30`) |
| G3 릴리즈 | Skill 5 완료 | PM + 정보보호 (Security) + 운영 (Operations) (`lrep/lib/signoff.mjs:31`) | The latest full quality-gate run, the latest parity run and the security findings, every in-scope Epic verified (`lrep/lib/signoff.mjs:31`). Later cycle. |

Rules kept from lrep-web:

- **Hash-bound signatures.** Each signature records a hash of exactly the documents it approves. If any of them changes afterwards, the signature turns `changed` and the gate must be signed again (`lrep/lib/signoff.mjs:2-3`).
- **One person, several roles** is flagged (`samePerson`, `lrep/lib/signoff.mjs:366`), and the Standard check shows it as WARN (`lrep/lib/harness.mjs:136-137`). Here the PM self-approves the proposal and the Tech Lead / Architect is one person, so the flag is expected.
- **Tech Lead accepts every Epic spec** before G1 can be signed (`lrep/lib/signoff.mjs:222-234`).
- **Human-only actions** (`docs/OPERATING_MODEL.md:145`): resolving owner decisions; confirming menu groups and choosing the renewal scope; changing guardrails and gate config; `git push`, deploy, publish; architecture approval; release go / no-go.
- **Signed commits** are optional.
- **Profile or security-level downgrade** needs both PM and InfoSec.
- **Destructive actions** (production, DB, deletion, force-push) always need human approval (coach STANDARD §5.11).

### 정기 보고

| 주기 | 대상 | 형식 |
|------|------|------|
| 주간 | PM | md: LREP Status report |
| 격주 | 임원 (management) | Short summary |
| 게이트마다 (G1 / G2 / G3) | 발주처 (requester) | Schedule report kept in `docs/reports/` (`README.md:36`, item 9; `lrep/lib/schedule.mjs:457`) |

---

## 부록 A. 용어집

Terms as lrep-web uses them.

| 용어 | 정의 |
|------|------|
| Epic | The unit of renewal work: one per menu group, with acceptance criteria that carry REQ-IDs (`lrep/lib/harness.mjs:108`). Has an owner and a reviewer (`README.md:31`). |
| job | The file that holds an Epic, under `docs/renewal/jobs/` (`lrep/lib/harness.mjs:108`). lrep-web uses "Epic job" for the two together (`lrep/lib/signoff.mjs:29`). |
| owner decision (오너 결정) | A question only the business owner can answer. Agents raise it; only a person resolves it (`docs/OPERATING_MODEL.md:145,156`). |
| menu group (메뉴 그룹) | A group of legacy screens under one menu, confirmed by a person (the Tech Lead, §3). Each one gets one Epic (`lrep/lib/harness.mjs:105`, `lrep/lib/signoff.mjs:227`). |
| renewal scope (리뉴얼 범위) | The menu groups this renewal covers, chosen by the PM. The others stay on the legacy (`README.md:30`). |
| legacy coverage (레거시 커버리지) | Every function of the part being renewed, and where it is accounted for: spec, contract, design, code, parity (`README.md:34`). |
| contract (API 계약) | An OpenAPI draft per confirmed menu group, built only from what the legacy declares (`lrep/lib/contract.mjs:1-4`). |
| screen design (화면 설계) | A design for each screen in scope, drawn from what the legacy screen shows and accepted by a person before G2 (`README.md:35`). |
| piece (조각) | One step of a renewal built piece by piece: piece 1 is the foundation, each later piece is one or more menu groups, each with its own G1 / G2 (`lrep/lib/pieces.mjs:1-5`). Later cycle. |
| parity (패리티) | "Same input, same output" between the legacy and the new system, checked over HTTP with one case per contract endpoint (`lrep/lib/parity.mjs:1-4`). |
| gate (게이트) | One of the three human approval gates G1 / G2 / G3, signed by people in named roles (`lrep/lib/signoff.mjs:1-4`). |
| run (실행) | One agent run or `lrep` command, shown in the Runs monitor with status, cost and blocked actions (`docs/OPERATING_MODEL.md:174-175`). |
| ledger (원장) | The plain-JSON run records `.lrep/runs/*.json[l]` and `blocked.jsonl` (`docs/OPERATING_MODEL.md:176`), written by the ledger hook (`README.md:84`). |
| workspace (워크스페이스) | The folder `lrep init` creates beside the legacy (legacy read-only), holding all renewal outputs and shared through git (`README.md:28,31`). |

## 부록 B. 참고 문헌 / 자료

lrep-web (read-only reference, local path `D:\Real Projects COOCON\irep-web\lrep-web`):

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

## 부록 C. API 인벤토리 (lrep-web routes)

Counted in the reference repository on 2026-12-14: **77** files match `src/app/api/**/route.ts`. Paths below are relative to `/api/`. Split: **64 MVP + 11 later + 2 to classify = 77**. Every route in the repository was placed, and no listed route is missing from it, so there is no discrepancy to record. **None are dropped**: each one keeps its behaviour, gets a Spring Boot controller and a parity test against lrep-web (RISK-012).

**MVP (64)**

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
| 12 | Security | `security`, `security/leads` | 2 |
| 13 | Gates and standard | `gates`, `harness` | 2 |
| 14 | Runs | `runs`, `runs/[id]`, `runs/[id]/cancel`, `runs/[id]/copy`, `runs/[id]/diff`, `runs/[id]/revert`, `runs/[id]/share`, `runs/by-group`, `runs/queue` | 9 |
| | | **MVP total** | **64** |

**Later (11)**: behind non-MVP screens (§5.1, C5)

`pieces`, `pieces/accept`, `pieces/start`, `gate-steps`, `parity`, `delivery`, `release`, `app`, `legacy-run`, `preview`, `schedule`

**To classify in skill 02 legacy coverage (2)**

`autopilot`, `protect`

---

**결재 이력**

| 일자 | 결재자 | 의견 | 상태 |
|------|--------|------|------|
| 2026-12-14 | 짠티 (Neo Chanthy) / PM | step D review | PENDING |
| 2026-12-14 | 짠티 (Neo Chanthy) / PM | Approved in Worklyn chat: "I approve PROJECT-PROPOSAL v1.0" | APPROVED |
