# 프로젝트 기획서 — lrep-web-renewal

> **버전**: 1.0
> **작성일**: 2026-12-14
> **작성자**: 짠티 (Neo Chanthy, neochanty) / PM
> **결재자**: 짠티 (Neo Chanthy) / PM (PM self-approval)
> **상태**: DRAFT (step D review pending)
> **개발 규모**: L (12 questions), confirmed by PM
> **프로젝트명**: lrep-web-renewal

Sources and how this file was made:

- Template: coach v1.20 `templates/planning/PROJECT-PROPOSAL.template.md`; process: skill `01-plan-project`, steps C/E/F.
- Legacy reference (read-only): lrep-web, local path `D:\Real Projects COOCON\irep-web\lrep-web`. Citations below are `file:line` inside that repository. Each one was opened and checked when this file was written.
- Folder layout: lrep-web's own structure (PM decision option D, approved exception to HARNESS-PROCESS-STANDARD §5.3.1). See §2.4.
- Pass 1 fills the header and §1–§7. §7 is included because this template puts NFR/security in §7, not §6. §8 onward is filled in pass 2.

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

_filled in pass 2_

## 9. 성공 지표 (KPI)

_filled in pass 2_

## 10. 사전 식별 위험 / 가정

_filled in pass 2_

## 11. 기술 스택 선호 (참고용 — 확정은 ADR-001)

_filled in pass 2_

## 12. 결재 / 거버넌스

_filled in pass 2_

---

## 부록 A. 용어집

_filled in pass 2_

## 부록 B. 참고 문헌 / 자료

_filled in pass 2_

---

**결재 이력**

_filled in pass 2_
