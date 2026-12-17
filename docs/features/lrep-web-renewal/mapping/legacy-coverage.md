# Legacy coverage — lrep-web → lrep-web-renewal (G2)

> **Requirement**: REQ-F-COV-001 — every legacy function of the part being renewed is **specified** (contract, screen spec or ADR) or **dropped/deferred by an answered owner decision that names it**; G2 waits until each MVP route is in a contract.
> **Baseline**: Worklyn reference project `lrep-web` (`main`, commit `5e92767`), CR-001. **SHA-256** `64e9c36b31844f5e7b7fc6ec41bc0cdba0fd9f7a92754c4134920e525242d3c8` — **recomputed 2026-12-17 in this task** with the EGRESS-20261216-01 §5 method (665 files, the Worklyn `.git` pointer file excluded): **identical** to the recorded value. Route files 77, page files 37 (re-counted).
> **Checked**: 2026-12-17, task "Close coverage, run 07, prepare the unsigned G2 record" (QA / Reviewer), read-only under the S1 exception AMB-009 (file:line only; no legacy value copied).
> **Status**: draft for G2. Not accepted by anyone.

## 1. Result

| Area | Legacy functions | Specified | Deferred / dropped by an answered decision | **Uncovered** |
|---|---|---|---|---|
| MVP route files (`src/app/api/**/route.ts`) | 65 files / 86 operations | 65 / 86 — one contract operation each (§2) | — | **0** |
| Later route files in the baseline | 12 files / 22 operations | — | 12 / 22 — C5, AMB-001 (§5) | **0** |
| Later route not in the baseline | `build` | — | AMB-004 (later); CR-001 item 1 | **0** |
| MVP screens (PROPOSAL §5.1) | 21 | 21 — `design/screens/<slug>/spec.md` (§3) | — | **0** |
| Page files (`src/app/**/page.tsx`) | 37 | 31 MVP pages → 21 screen specs (§3.2) | 6 later pages — C5 (§5) | **0** |
| Shell (shared by all screens) and client-side data | 14 functions | 14 (§4) | — | **0** |
| Non-route functions: `lrep/lib`, `src/lib/server`, CLI, kit, external interfaces, storage, Next.js behaviour | 9 groups | 9 (§6) | — | **0** |
| **Total** | | | | **0 uncovered** |

**Open change requests**: **CR-001** (§7) — the PM's local legacy is newer by 3 known files; the Legacy coverage screen is accepted only after the re-check. **CR-002** (§7, AMB-012, 2026-12-17) — the baseline copy lost `lrep/bin/` (D4) and `src/components/build/` (D5); every dependent operation and screen element carries `x-open-question` "CR-002"; re-checked with CR-001 as the HARD CONDITION before sprint 1.
**First-view loads (Q-SCREEN-LOAD)**: **0 GAP**. Answered by AMB-010 and done on 2026-12-17: 23 renewal-only `GET` operations in [`renewal-views.json`](../design/contracts/renewal-views.json) serve the 29 items other than 17. Item 17 needs none because AMB-011 hides the Pieces panel. The operations are listed separately in [parity summary §5](contract-legacy-parity-summary.md) and are not counted in the 86 (§3.1, §8).

"Specified" means the function has a named place in a design document that a developer builds from: a contract operation (with `x-source`, `x-target`, `x-screen`), a screen spec item with its baseline `file:line`, or an ADR / DEV-PLAN row. An open question attached to a specified function (x-open-question) does not make it uncovered: the legacy behaviour is fixed in the contract until the question is answered (contract rule "follow the legacy exactly").

## 2. MVP routes: 65 route files, 86 operations

Source of the rows: the eight contracts in [`design/contracts/`](../design/contracts/) (read by script on 2026-12-17: 86 operations with `operationId`), the parity tables ([summary](contract-legacy-parity-summary.md): 65/65, 86/86, 0 missing, 0 extra, 0 differences), and a search of the 21 `spec.md` files for each `operationId`.
"OQ" = the operation carries an `x-open-question` (questions-log). Every one of the 65 route files appears below; the route index is [legacy-analysis §2](legacy-analysis.md) rows 1–65.

| # | Operation | Contract # operationId | x-source (handler) | MVP screen spec(s) naming it | OQ | Coverage |
|---|---|---|---|---|---|---|
| 1 | GET `/api/fs` | `platform#fsList` | `src/app/api/fs/route.ts:9-14` | `agent-console`, `first-run-setup`, `screen-designs` | yes | specified |
| 2 | GET `/api/files` | `platform#filesDownload` | `src/app/api/files/route.ts:9-21` | `api-contracts`, `epics-jobs`, `stack-plans`, `standard-check`, `status-report`, `target-architecture` | yes | specified |
| 3 | GET `/api/settings` | `platform#settingsGet` | `src/app/api/settings/route.ts:9-12` | `agent-console`, `first-run-setup`, `setup-settings`, `workflow` | — | specified |
| 4 | POST `/api/settings` | `platform#settingsUpdate` | `src/app/api/settings/route.ts:15-28` | `agent-console`, `first-run-setup`, `setup-settings`, `workflow` | — | specified |
| 5 | GET `/api/models` | `platform#modelsGet` | `src/app/api/models/route.ts:9-13` | `setup-settings` | — | specified |
| 6 | POST `/api/models` | `platform#modelsUpdate` | `src/app/api/models/route.ts:16-25` | `setup-settings` | — | specified |
| 7 | GET `/api/health` | `platform#healthGet` | `src/app/api/health/route.ts:7-11` | `agent-console`, `setup-settings` | yes | specified |
| 8 | GET `/api/agents` | `platform#agentsList` | `src/app/api/agents/route.ts:5-9` | `agent-console` | — | specified |
| 9 | POST `/api/setup/create` | `starting#setupCreate` | `src/app/api/setup/create/route.ts:6-14` | `first-run-setup` | yes | specified |
| 10 | POST `/api/setup/forget` | `starting#setupForget` | `src/app/api/setup/forget/route.ts:6-13` | none in MVP (caller: later Projects screen, C5) | — | specified |
| 11 | POST `/api/setup/git` | `starting#setupGit` | `src/app/api/setup/git/route.ts:12-21` | `workflow` | — | specified |
| 12 | POST `/api/setup/git-init` | `starting#setupGitInit` | `src/app/api/setup/git-init/route.ts:6-11` | `setup-settings`, `workflow` | — | specified |
| 13 | POST `/api/setup/hook-install` | `starting#setupHookInstall` | `src/app/api/setup/hook-install/route.ts:7-14` | `setup-settings` | yes | specified |
| 14 | POST `/api/setup/join` | `starting#setupJoin` | `src/app/api/setup/join/route.ts:6-12` | `first-run-setup` | yes | specified |
| 15 | POST `/api/setup/open` | `starting#setupOpen` | `src/app/api/setup/open/route.ts:6-12` | `first-run-setup` | — | specified |
| 16 | GET `/api/setup/suggest` | `starting#setupSuggest` | `src/app/api/setup/suggest/route.ts:10-19` | `first-run-setup` | — | specified |
| 17 | POST `/api/setup/tool` | `starting#setupTool` | `src/app/api/setup/tool/route.ts:7-15` | `workflow` | — | specified |
| 18 | POST `/api/setup/trust` | `starting#setupTrust` | `src/app/api/setup/trust/route.ts:6-11` | `setup-settings`, `workflow` | — | specified |
| 19 | POST `/api/setup/update-tool` | `starting#setupUpdateTool` | `src/app/api/setup/update-tool/route.ts:7-13` | `setup-settings`, `workflow` | yes | specified |
| 20 | GET `/api/team` | `starting#teamGet` | `src/app/api/team/route.ts:11-15` | `my-work`, `team-sharing` | — | specified |
| 21 | POST `/api/team` | `starting#teamUpdate` | `src/app/api/team/route.ts:27-43` | `team-sharing` | — | specified |
| 22 | GET `/api/legacy/asset` | `understand#legacyAsset` | `src/app/api/legacy/asset/route.ts:8-17` | `menu-groups-scope`, `screen-designs` | — | specified |
| 23 | GET `/api/legacy/file` | `understand#legacyFile` | `src/app/api/legacy/file/route.ts:8-13` | `menu-groups-scope` | — | specified |
| 24 | GET `/api/legacy/render` | `understand#legacyRender` | `src/app/api/legacy/render/route.ts:12-22` | `menu-groups-scope`, `screen-designs` | — | specified |
| 25 | GET `/api/legacy/screen` | `understand#legacyScreen` | `src/app/api/legacy/screen/route.ts:8-13` | `menu-groups-scope` | — | specified |
| 26 | GET `/api/legacy/search` | `understand#legacySearch` | `src/app/api/legacy/search/route.ts:8-13` | `epics-jobs` | yes | specified |
| 27 | POST `/api/groups/confirm` | `understand#groupsConfirm` | `src/app/api/groups/confirm/route.ts:8-24` | `menu-groups-scope` | — | specified |
| 28 | GET `/api/scope` | `understand#scopePreview` | `src/app/api/scope/route.ts:8-15` | `menu-groups-scope` | — | specified |
| 29 | POST `/api/scope` | `understand#scopeChoose` | `src/app/api/scope/route.ts:18-33` | `menu-groups-scope` | — | specified |
| 30 | GET `/api/security` | `understand#securityGet` | `src/app/api/security/route.ts:8-12` | `risks-security` | — | specified |
| 31 | POST `/api/security` | `understand#securityCloseFinding` | `src/app/api/security/route.ts:15-24` | `risks-security` | — | specified |
| 32 | GET `/api/security/leads` | `understand#securityLeadsGet` | `src/app/api/security/leads/route.ts:9-14` | `epics-jobs`, `risks-security` | — | specified |
| 33 | POST `/api/security/leads` | `understand#securityLeadsDismiss` | `src/app/api/security/leads/route.ts:17-27` | `epics-jobs`, `risks-security` | — | specified |
| 34 | GET `/api/protect` | `understand#protectGet` | `src/app/api/protect/route.ts:9-13` | `risks-security` | — | specified |
| 35 | POST `/api/protect` | `understand#protectAction` | `src/app/api/protect/route.ts:16-28` | `risks-security`, `workflow` | — | specified |
| 36 | GET `/api/start` | `overview#startGet` | `src/app/api/start/route.ts:9-13` | `start-questions` | — | specified |
| 37 | POST `/api/start` | `overview#startUpdate` | `src/app/api/start/route.ts:16-27` | `start-questions` | — | specified |
| 38 | GET `/api/next` | `overview#nextGet` | `src/app/api/next/route.ts:22-26` | `runs-monitor`, `start-questions` | yes | specified |
| 39 | POST `/api/next` | `overview#nextDo` | `src/app/api/next/route.ts:29-72` | `gates-signatures`, `start-questions` | yes | specified |
| 40 | GET `/api/activity` | `overview#activityGet` | `src/app/api/activity/route.ts:10-14` | `api-contracts`, `workflow` | — | specified |
| 41 | GET `/api/changes` | `overview#changesGet` | `src/app/api/changes/route.ts:10-23` | `api-contracts`, `epics-jobs`, `gates-signatures` | — | specified |
| 42 | GET `/api/my-work` | `overview#myWorkGet` | `src/app/api/my-work/route.ts:7-11` | `my-work` | — | specified |
| 43 | GET `/api/decisions/{id}/advise` | `decide-specify#decisionAdviseThreads` | `src/app/api/decisions/[id]/advise/route.ts:10-16` | `owner-decisions` | — | specified |
| 44 | POST `/api/decisions/{id}/advise` | `decide-specify#decisionAdviseAsk` | `src/app/api/decisions/[id]/advise/route.ts:19-33` | `owner-decisions` | — | specified |
| 45 | POST `/api/decisions/{id}/defer` | `decide-specify#decisionDefer` | `src/app/api/decisions/[id]/defer/route.ts:8-22` | `owner-decisions` | — | specified |
| 46 | POST `/api/decisions/{id}/reopen` | `decide-specify#decisionReopen` | `src/app/api/decisions/[id]/reopen/route.ts:7-15` | `owner-decisions` | — | specified |
| 47 | POST `/api/decisions/{id}/resolve` | `decide-specify#decisionResolve` | `src/app/api/decisions/[id]/resolve/route.ts:9-32` | `owner-decisions` | — | specified |
| 48 | GET `/api/decisions/upcoming` | `decide-specify#decisionsUpcoming` | `src/app/api/decisions/upcoming/route.ts:8-12` | `owner-decisions` | yes | specified |
| 49 | GET `/api/jobs/{id}` | `decide-specify#jobGet` | `src/app/api/jobs/[id]/route.ts:7-12` | `epics-jobs` | — | specified |
| 50 | POST `/api/jobs/{id}/ask` | `decide-specify#jobAsk` | `src/app/api/jobs/[id]/ask/route.ts:11-37` | `epics-jobs` | — | specified |
| 51 | POST `/api/jobs/{id}/check` | `decide-specify#jobCheckEvidence` | `src/app/api/jobs/[id]/check/route.ts:8-15` | `epics-jobs` | yes | specified |
| 52 | POST `/api/jobs/{id}/reopen` | `decide-specify#jobReopen` | `src/app/api/jobs/[id]/reopen/route.ts:7-15` | `epics-jobs` | — | specified |
| 53 | POST `/api/jobs/{id}/sections` | `decide-specify#jobSectionEdit` | `src/app/api/jobs/[id]/sections/route.ts:8-21` | `epics-jobs` | — | specified |
| 54 | POST `/api/jobs/{id}/status` | `decide-specify#jobSetStatus` | `src/app/api/jobs/[id]/status/route.ts:9-17` | `epics-jobs` | yes | specified |
| 55 | GET `/api/design` | `design#designGet` | `src/app/api/design/route.ts:13-17` | `epics-jobs`, `stack-plans`, `target-architecture` | — | specified |
| 56 | POST `/api/design` | `design#designUpdate` | `src/app/api/design/route.ts:22-63` | `stack-plans` | yes | specified |
| 57 | GET `/api/contracts/{group}` | `design#contractGet` | `src/app/api/contracts/[group]/route.ts:12-17` | `api-contracts` | — | specified |
| 58 | POST `/api/contracts/{group}` | `design#contractUpdate` | `src/app/api/contracts/[group]/route.ts:20-41` | `api-contracts` | yes | specified |
| 59 | GET `/api/screens` | `design#screensGet` | `src/app/api/screens/route.ts:19-26` | `screen-designs` | — | specified |
| 60 | POST `/api/screens` | `design#screensAction` | `src/app/api/screens/route.ts:34-108` | `screen-designs` | yes | specified |
| 61 | GET `/api/screens/flows` | `design#flowsGet` | `src/app/api/screens/flows/route.ts:9-13` | `screen-designs` | — | specified |
| 62 | POST `/api/screens/flows` | `design#flowsAction` | `src/app/api/screens/flows/route.ts:16-29` | `screen-designs` | — | specified |
| 63 | GET `/api/screens/reference/{name}/{path}` | `design#styleReferenceFile` | `src/app/api/screens/reference/[name]/[...path]/route.ts:17-29` | `screen-designs` | yes | specified |
| 64 | GET `/api/screens/render` | `design#screenRender` | `src/app/api/screens/render/route.ts:7-15` | `screen-designs` | — | specified |
| 65 | GET `/api/screens/shot` | `design#screenShot` | `src/app/api/screens/shot/route.ts:9-19` | `screen-designs` | — | specified |
| 66 | GET `/api/screens/style` | `design#styleGet` | `src/app/api/screens/style/route.ts:12-16` | `screen-designs` | — | specified |
| 67 | POST `/api/screens/style` | `design#styleAction` | `src/app/api/screens/style/route.ts:22-46` | `screen-designs` | yes | specified |
| 68 | GET `/api/prototype` | `design#prototypeGet` | `src/app/api/prototype/route.ts:16-29` | `screen-designs` | — | specified |
| 69 | POST `/api/prototype` | `design#prototypeAction` | `src/app/api/prototype/route.ts:32-43` | `screen-designs` | — | specified |
| 70 | GET `/api/gates` | `design#gatesGet` | `src/app/api/gates/route.ts:10-14` | `epics-jobs`, `gates-signatures` | — | specified |
| 71 | POST `/api/gates` | `design#gatesSign` | `src/app/api/gates/route.ts:17-29` | `gates-signatures` | — | specified |
| 72 | GET `/api/runs` | `agents-runs#runsList` | `src/app/api/runs/route.ts:9-24` | `agent-console`, `api-contracts`, `epics-jobs`, `gates-signatures`, `menu-groups-scope`, `my-work`, `risks-security`, `routes-call-chains`, `runs-monitor`, `stack-plans`, `status-report`, `target-architecture` | yes | specified |
| 73 | POST `/api/runs` | `agents-runs#runsStart` | `src/app/api/runs/route.ts:26-49` | `agent-console`, `api-contracts`, `epics-jobs`, `gates-signatures`, `menu-groups-scope`, `my-work`, `risks-security`, `routes-call-chains`, `runs-monitor`, `setup-settings`, `stack-plans`, `status-report`, `target-architecture`, `workflow` | yes | specified |
| 74 | GET `/api/runs/{id}` | `agents-runs#runGet` | `src/app/api/runs/[id]/route.ts:7-15` | `agent-console`, `epics-jobs`, `first-run-setup`, `owner-decisions`, `runs-monitor`, `screen-designs` | yes | specified |
| 75 | POST `/api/runs/{id}/cancel` | `agents-runs#runCancel` | `src/app/api/runs/[id]/cancel/route.ts:5-10` | `agent-console` | yes | specified |
| 76 | POST `/api/runs/{id}/copy` | `agents-runs#runCopyAction` | `src/app/api/runs/[id]/copy/route.ts:14-29` | `runs-monitor` | — | specified |
| 77 | GET `/api/runs/{id}/diff` | `agents-runs#runDiff` | `src/app/api/runs/[id]/diff/route.ts:8-20` | `agent-console`, `owner-decisions`, `runs-monitor` | yes | specified |
| 78 | POST `/api/runs/{id}/revert` | `agents-runs#runRevert` | `src/app/api/runs/[id]/revert/route.ts:10-21` | `agent-console`, `owner-decisions`, `runs-monitor` | — | specified |
| 79 | POST `/api/runs/{id}/share` | `agents-runs#runShare` | `src/app/api/runs/[id]/share/route.ts:9-17` | `runs-monitor` | — | specified |
| 80 | GET `/api/runs/by-group` | `agents-runs#runsByGroup` | `src/app/api/runs/by-group/route.ts:8-12` | `runs-monitor`, `team-sharing` | yes | specified |
| 81 | GET `/api/runs/queue` | `agents-runs#runQueueGet` | `src/app/api/runs/queue/route.ts:10-14` | `my-work` | — | specified |
| 82 | POST `/api/runs/queue` | `agents-runs#runQueueUpdate` | `src/app/api/runs/queue/route.ts:17-25` | `my-work` | — | specified |
| 83 | GET `/api/reviews` | `agents-runs#reviewsGet` | `src/app/api/reviews/route.ts:14-21` | `epics-jobs`, `runs-monitor` | yes | specified |
| 84 | POST `/api/reviews` | `agents-runs#reviewsRecord` | `src/app/api/reviews/route.ts:30-53` | `epics-jobs`, `runs-monitor` | — | specified |
| 85 | GET `/api/harness` | `standard-check#harnessChecks` | `src/app/api/harness/route.ts:7-11` | `standard-check` | yes | specified |
| 86 | POST `/api/harness` | `standard-check#harnessWrite` | `src/app/api/harness/route.ts:13-19` | `standard-check` | yes | specified |

Checks behind the table:
- **Route files**: 65 distinct route files across the 86 rows = legacy-analysis §2 rows 1–65, all present in the baseline (re-counted: `find src/app/api -name route.ts` = 77).
- **Screens**: 85 of 86 operations are named by at least one MVP screen spec. The one exception is `starting#setupForget`: its only baseline caller is the **later** Projects screen (`src/app/(app)/projects/page.tsx:16 → ProjectsTable.tsx:22`); the route itself is MVP and contracted (C5: the 65 MVP routes are kept; the Projects screen is later, REQ-F-LATER-002). First-run Setup records that it does not call it (`first-run-setup/spec.md:185`).
- Operations with no **browser** caller in the baseline (server-rendered first views, `decisions/upcoming`) are listed in the parity tables (W2 §5, W3 §5) and Q-W3-UPCOMING-CALLER; they are specified as contract operations and named in the screen that uses them as its load call.

## 3. MVP screens: 21 screen specs, 31 MVP page files

### 3.1 The 21 screens

Each screen has `spec.md` + `mock.html` in [`design/screens/<slug>/`](../design/screens/README.md). "Ops" = distinct contract `operationId`s named in the spec. "Ops" counts the legacy-contract operations only (the earlier count, unchanged). "First-view loads" = the Q-SCREEN-LOAD items and the renewal-only view operation that serves each one ([`renewal-views.json`](../design/contracts/renewal-views.json), AMB-010). **0 GAP** remain.

| # | Screen | Slug | Baseline page file(s) (`src/app/…`) | Ops | First-view loads (Q-SCREEN-LOAD item → view operation) | Acceptance | Coverage |
|---|---|---|---|---|---|---|---|
| 1 | Workflow | `workflow` | `(app)/start-here/page.tsx`; `(app)/page.tsx` (redirect) | 10 | 1 → `viewsJourney` | pending PM | specified |
| 2 | Status report | `status-report` | `(app)/status/page.tsx` | 3 | 2 → `viewsDashboard`; 3 → `viewsSchedule` | pending PM | specified |
| 3 | My work | `my-work` | `(app)/my-work/page.tsx` | 6 | 4 → `viewsMyWork`; 5 → `viewsMe` | pending PM | specified |
| 4 | Setup & settings | `setup-settings` | `(app)/settings/page.tsx` | 10 | 6 → `viewsSettings` | pending PM | specified |
| 5 | Team & sharing | `team-sharing` | `(app)/team/page.tsx` | 3 | 7 → `viewsSpend` | pending PM | specified |
| 6 | Menu groups & scope | `menu-groups-scope` | `(app)/menu-groups/page.tsx`, `menu-groups/[id]/page.tsx` | 9 | 8 → `viewsMenuGroups`; 9 → `viewsMenuGroupMeasure` | pending PM | specified |
| 7 | 12 start questions | `start-questions` | `(app)/renewal-start/page.tsx` | 4 | — (NextStep widget: D5, CR-002, §7) | pending PM | specified |
| 8 | Routes & call chains | `routes-call-chains` | `(app)/legacy-analysis-results/page.tsx` | 2 | 10 → `viewsLegacyAnalysis` | pending PM | specified |
| 9 | Risks & security | `risks-security` | `(app)/security-compliance-audit/page.tsx` | 8 | 11 → `viewsRisks` | pending PM | specified |
| 10 | Owner decisions | `owner-decisions` | `(app)/unknowns-and-decisions/page.tsx`, `[id]/page.tsx` | 9 | 12 → `viewsDecisions`, `viewsDecision` | pending PM | specified |
| 11 | Epics & jobs | `epics-jobs` | `(app)/business-jobs-explorer/page.tsx`, `[id]/page.tsx` | 18 | 13 → `viewsJobs`; 14 → `viewsCoverage`; 15 → `viewsJob`; 25 → `viewsConsole` | pending PM | specified |
| 12 | Legacy coverage | `legacy-coverage` | `(app)/[slug]/page.tsx` (placeholder for `/coverage`) — **CR-001 item 3** | 0 | 16 → `viewsCoverage` (CR-001 re-check) | **pending PM, after the CR-001 re-check** | specified (from the baseline rendering; CR-001 open) |
| 13 | Screen designs | `screen-designs` | `(app)/screens/page.tsx`, `screens/flow`, `screens/prototype`, `screens/style`, `screens/view` | 15 | 19, 20, 21 → `viewsScreens` | pending PM | specified |
| 14 | API contracts | `api-contracts` | `(app)/contracts/page.tsx`, `contracts/[group]/page.tsx` | 7 | 22 → `viewsContracts`; 23 → `viewsContractScope` | pending PM | specified |
| 15 | Stack & plans | `stack-plans` | `(app)/design/page.tsx` | 5 | — | pending PM | specified |
| 16 | Target architecture | `target-architecture` | `(app)/target-architecture-draft/page.tsx` | 4 | 18 → `viewsArchitecture` | pending PM | specified |
| 17 | Gates & signatures | `gates-signatures` | `(app)/gates/page.tsx` | 6 | 17 → none (Pieces panel hidden, AMB-011) | pending PM | specified |
| 18 | Standard check | `standard-check` | `(app)/harness/page.tsx` | 3 | — | pending PM | specified |
| 19 | Agent console | `agent-console` | `(app)/console/page.tsx` | 11 | 24, 25 → `viewsConsole` | pending PM | specified |
| 20 | Runs monitor | `runs-monitor` | `(app)/runs/page.tsx`, `runs/[id]/page.tsx` | 11 | 26, 27, 28 → `viewsRun` | pending PM | specified |
| 21 | First-run Setup | `first-run-setup` | `setup/page.tsx` (outside the shell) | 8 | 29, 30 → `viewsSetup` | pending PM | specified |

The `(app)` shell on every screen also loads `viewsDashboard` (nav, engine, top bar) and `viewsJourney` (current-step chip). See §4 rows 1, 2 and 8.

### 3.2 The 37 page files

| Set | Page files | Accounted for by |
|---|---|---|
| MVP pages → screens (table 3.1) | **31**: 20 top-level screen pages + 9 detail pages + `(app)/page.tsx` (redirect to Workflow) + `(app)/[slug]/page.tsx` (Legacy coverage placeholder; also the `build` and typed `project-dashboard` slugs) | the 21 screen specs |
| Later pages | **6**: `projects`, `parity`, `delivery`, `ci-cd-pipelines`, `ship-quality-report`, `schedule` | **deferred** — REQ-F-LATER-002 (C5; G1-signed scope) |
| **Check** | 31 + 6 = **37** = `find src/app -name page.tsx` (re-counted 2026-12-17) | balanced |

Not in the baseline: `(app)/build/page.tsx` (later, REQ-F-LATER-002, CR-001 item 2) and `(app)/coverage/page.tsx` (MVP, CR-001 item 3, §7).

### 3.3 MVP controls that call later routes

| Control (MVP screen) | Later route | Accounted for by |
|---|---|---|
| ScreenPreview Live screen tab (Menu groups & scope), ComparePopup (Epics & jobs detail) | `GET`/`POST /api/preview` | **hidden in MVP — AMB-011** (answers Q-MVP-CALLS-LATER): "Hidden in MVP (AMB-011)" note in both specs and mocks; route deferred by REQ-F-LATER-003 |
| PiecesPanel (Gates & signatures) | `POST /api/pieces`, `POST /api/pieces/accept` | **hidden in MVP — AMB-011**; note in the spec and mock; routes later |
| Screen designs `legacyUrl` | `GET /api/preview` settings | not a call from the MVP screen (it only reads the value inside `screensGet`); the settings are written only through the later route |

## 4. Shell and client-side data (shared by every `(app)` screen)

| # | Function | Baseline source | Specified in |
|---|---|---|---|
| 1 | Sidebar sections, parts, items, names and order | `src/lib/server/workspace-adapter.ts:166-204` | each spec §2; [`_shared/shell.js`](../design/screens/_shared/README.md) |
| 2 | Sidebar adornments (counts, LIVE chip, dots) | `src/components/shell/Sidebar.tsx:24-33` | specs §2 (e.g. `status-report/spec.md:23`, `runs-monitor/spec.md:22`) |
| 3 | Active state on detail routes | `Sidebar.tsx:80` | `api-contracts/spec.md:23`, `screen-designs/spec.md:23` |
| 4 | Section folded by default unless the page is in it | `Sidebar.tsx:88-92` | `agent-console/spec.md:18`, `runs-monitor/spec.md:18` |
| 5 | **Fold state remembered in `localStorage` key `lrep.nav.open`** (JSON map; storage errors ignored) | `Sidebar.tsx:12,15-16` | **this table** (baseline citation, "follow the legacy exactly") |
| 6 | **Collapsed sidebar (56 px), remembered in `localStorage` key `lrep.sidebar.collapsed`** | `src/components/shell/ShellContext.tsx:13,23,29,44` | **this table**; `_shared/README.md:17` records that the mocks do not draw it |
| 7 | **Route search in the top bar (from `xl`)** | `src/components/shell/RouteSearch.tsx:13`; `TopBar.tsx:6,44` | **this table**; `_shared/README.md:17` records that the mocks do not draw it |
| 8 | Current-step chip | `CurrentStepChip.tsx`; `(app)/layout.tsx:20` | `workflow/spec.md` (Q-SCREEN-WORKFLOW-1) |
| 9 | Health status chip and HealthList fix buttons | `(app)/layout.tsx:19,25`; `TopBar.tsx:49` | `setup-settings/spec.md`; contract `x-screen` of `setupHookInstall`, `setupTrust`, `setupGitInit`, `setupUpdateTool` |
| 10 | Activity indicator, polled every 5 s | `src/components/activity/ActivityIndicator.tsx:31,33` | `api-contracts/spec.md:176`; `runs-monitor/spec.md:24`; `overview#activityGet` |
| 11 | **Usage-limit alert, dismissal remembered in `localStorage` key `lrep.limit.seen`** (`runId:at`) | `ActivityIndicator.tsx:23,48-50` | alert text in `agent-console/spec.md:99,128`; **the remembered dismissal in this table** |
| 12 | Run notices, auto refresh | `src/components/shell/RunNotices.tsx`, `AutoRefresh.tsx` | specs that use them (`first-run-setup`, `api-contracts`, `epics-jobs`, `menu-groups-scope`, `screen-designs` …); legacy-analysis §7 C.8 |
| 13 | Section error boundary | `src/components/shell/SectionBoundary.tsx` | `status-report/spec.md` |
| 14 | Skip link, `(app)` loading / error / not-found | legacy-analysis §7 C.2 | `_shared/README.md`; each spec's loading / error states; Q-SCREEN-FIRST-RUN-SETUP-4 for `/setup` |

Rows 5, 6, 7 and the dismissal in row 11 had no screen-spec item before this task; they are specified here by baseline citation. **Recommendation**: copy them into `_shared/README.md` at the next screen revision, so the frontend has them in one place. No other client-side storage exists in the baseline (`localStorage`, `sessionStorage`, `document.cookie` searched in `src/`: only these three keys).

## 5. Deferred or dropped by an answered decision

| Function | Baseline | Decision (answered) |
|---|---|---|
| 12 later route files / 22 operations: `pieces`, `pieces/accept`, `pieces/start`, `gate-steps`, `parity`, `delivery`, `release`, `app`, `legacy-run`, `preview`, `schedule`, `autopilot` | legacy-analysis §2 rows 66–77 | **Later** — C5 (FINAL), AMB-001 (`autopilot` later, `protect` MVP), REQ-F-LATER-003 (G1) |
| `build` route | not in baseline | **Later** — AMB-004 (FINAL 2026-12-16), REQ-F-LATER-005; CR-001 item 1 |
| 6 later pages (§3.2) and the Build screen | 6 page files; `build` not in baseline | **Later** — REQ-F-LATER-002 (C5); CR-001 item 2 |
| Scenario 3 (build, parity, release to G3) | `lrep/lib/signoff.mjs:31` | **Later** — REQ-F-LATER-001 |
| Team chat webhook, parity requests to the renewed app | `lrep/lib/digest.mjs:60-66`, `lrep/lib/parity.mjs:223` | **Later** — REQ-F-LATER-004 |

No MVP function is dropped. "Later" means out of this release's scope by a decision that names the item; the routes stay in the baseline for a later cycle (AMB-004: "No route is dropped").

## 6. Non-route functions

| Group | Baseline | Specified in |
|---|---|---|
| `lrep/lib` (73 modules) | legacy-analysis §7 A.1 | **kept as is**: ADR-001 (CLI "carried over from lrep-web `lrep/`"); called by Spring through the CLI or ported per contract `x-target`; RISK-012 |
| `src/lib/server` (52 files) and `src/lib/data/get-dashboard.ts` | §7 A.2 | ported to Spring services behind the contracts (`x-target` of each operation); ADR-001 "Cost" (RISK-012) |
| `lrep` CLI (41 subcommands, 10 inferred) | §7 B.5 | kept (ADR-001); entry `lrep/bin/lrep.mjs` missing from the baseline — **D4**, **CR-002** (open, §7) |
| Agent kit (`kit/claude/**`: hooks, agents, skills, settings; `kit/evolve`, `kit/templates`) | §7 B.1–B.4 | kept and copied into each workspace — **C2** (FINAL; accepted 07 WARN) |
| External interface: Claude Code CLI child process (stream-json, per-run budget) | ADR-001 F-06 | ADR-001; contract `agents-runs` (`runsStart`, `runGet`, `runCancel`); Q-W3-CANCELTREE |
| External interface: git (team sharing, identities, hooks) | `lrep/lib/identity.mjs`, `piececommit.mjs`; setup routes | contracts `starting` (`setupGit`, `setupGitInit`, `setupHookInstall`), `agents-runs` (`runShare`, `runCopyAction`); ADR-002 (limited PII) |
| External interface: Chromium via `playwright-core` 1.63.0 | ADR-001 F-07 | ADR-001 (pinned); contract `design#screensAction` (`compare`, `signin`) |
| Storage: SQL / database | none — files + git (ADR-001 F-10) | **none to cover**: no SQL in the baseline; ADR-001 "no DB" |
| Next.js behaviour (layouts, redirects, guard, non-JSON responses, in-process state, polling, process spawning) | §7 C.1–C.9 | contracts `x-guard` / `x-target` (guard filter 403/403/415, interceptor 409; content types; no cache); screen specs' Rebuild notes; DEV-PLAN |

## 7. Open change requests: CR-001 and CR-002

**CR-001 `[OPEN — re-check on refresh]`** ([questions-log](../../../requirements/questions-log.md), [EGRESS-20261216-01 §5](../../../security/EGRESS-20261216-01.md)). The baseline is the Worklyn copy (hash above, recomputed and unchanged). The PM's local legacy has 3 known extra files:

| # | File (local legacy only) | Class | Effect on coverage |
|---|---|---|---|
| 1 | `src/app/api/build/route.ts` | later route | none (AMB-004) |
| 2 | `src/app/(app)/build/page.tsx` | later screen | none (REQ-F-LATER-002) |
| 3 | `src/app/(app)/coverage/page.tsx` | **MVP Legacy coverage screen** | screen 12 is specified from the baseline `[slug]` placeholder and carries the CR-001 note; **the PM accepts it only after the re-check** against this page; its API calls (if any) may add contract operations |

**CR-002 `[OPEN — re-check on refresh; HARD CONDITION before sprint 1]`** ([questions-log CR-002](../../../requirements/questions-log.md); PM decision AMB-012, 2026-12-17, which answers Q-BASELINE-FILTER with option B: keep the baseline). The copy step most likely skipped every folder named `build`, `bin`, `dist`, `out`, `target` or `coverage`. Two more differences:

| # | Missing from the baseline | Impact | Effect on coverage |
|---|---|---|---|
| D4 | `lrep/bin/` — the CLI entry `lrep/bin/lrep.mjs` (41 subcommands rebuilt from callers, 10 inferred) | high | covered by citation of the callers (§6); 13 D4-dependent operations carry `x-open-question` "CR-002": `setupCreate`, `setupJoin`, `setupHookInstall`, `setupUpdateTool`, `runsStart`, `runQueueUpdate`, `reviewsRecord`, `decisionAdviseAsk`, `jobAsk`, `screensAction`, `styleAction`, `healthGet`, `nextDo` (with D5 on `nextGet` and `nextDo`: 14 operations in all) |
| D5 | `src/components/build/` (NextStep, GateSteps) | medium | the NextStep element of screen 7 (12 start questions) carries `x-open-question` "CR-002"; GateSteps is on a later screen |

Neither difference makes a function uncovered: each is specified from its callers and marked open. **HARD CONDITION** (sprint-1-tasks task S1-00, DEV-PLAN S1, RISK-021): before any sprint 1 work the reference is refreshed without the folder filter, CR-001 and CR-002 are re-checked, a new baseline hash is recorded, and the affected contracts and specs are updated.

## 8. Open questions that do not make a function uncovered

Answered on 2026-12-17 (they had to be answered before G2 is signed):

| Question | Answer |
|---|---|
| **Q-SCREEN-LOAD** (CQ3, items 1–30) | **AMB-010 (A)**: renewal-only read-only GETs under `/api/views/...` in `renewal-views.json`, listed separately in the parity summary; item 17 needs none (AMB-011). **Done 2026-12-17**: 23 operations cover the 29 items (§3.1); 0 GAP in the screen specs |
| **Q-MVP-CALLS-LATER** (CQ3) | **AMB-011 (A)**: the controls are hidden in the MVP; `preview`, `pieces`, `pieces/accept` stay later; MVP stays at 65 route files |
| **Q-BASELINE-FILTER** (CQ3) | **AMB-012 (B)**: the baseline is kept; **CR-002** is raised and stays open (§7) |

Not blocking G2 (recorded on the operations as `x-open-question`; the legacy behaviour is kept until answered): Q-EPIC-MAP, Q-W2-500, Q-W2-WINPATH, Q-W3-NEXTSTEP, Q-W3-UPCOMING-CALLER, Q-W3-MANIFEST, Q-W3-CANCELTREE, Q-W3-CMDNAME, Q-W3-COSTSUM, Q-W3-REFDECODE, Q-W3-GROUPPROBE, Q-W3-BODYSIZE, Q-W3-DESIGNWRITES, Q-SCREEN-STANDARD-CHECK-1, Q-SCREEN-FIRST-RUN-SETUP-4, Q-SCREEN-FLOW-KEYBOARD.

**Closed 2026-12-17**: Q-SCREEN-XSCREEN. Its callers were added to the `x-screen` lists of `runsList`, `runsStart`, `runDiff`, `runRevert`, `designGet`, `screensAction`, `activityGet` and `settingsGet`. Only `x-screen` changed.

---

*Evidence footer (STANDARD §5.9)*: produced by the task "Close coverage, run 07, prepare the unsigned G2 record", 2026-12-17, QA / Reviewer agent; sources: the eight contracts, the 21 screen specs, legacy-analysis §2/§7/§8, questions-log; baseline `64e9c36b…d3c8` recomputed (665 files, identical); S1 exception AMB-009 conditions applied (file:line only). No person has accepted this document.
