# Screen designs — index

> **Purpose**: the index of the 21 MVP screen designs required before G2 (REQ-F-SCREEN-001, UC-002).
> **Location**: `docs/features/lrep-web-renewal/design/screens/`, beside `design/contracts/` (AMB-006, §5.3.1). Moved here with `git mv` from `docs/design/screens/` on 2026-12-16 by task "Screen designs 1–11".
> **Acceptance**: no design is accepted by an agent. **All 21 were accepted by the PM on 2026-12-17**: "PM confirms Yes (approval 4 + push choice)" (screens option A, planning chat; recorded here by an agent from the PM's words). Legacy coverage (row 12) is accepted while CR-001 is open: it is re-checked at sprint 1 task 0 and goes back to pending if the re-check finds a difference.

## Rules for each screen

Each screen has one folder, `docs/features/lrep-web-renewal/design/screens/<slug>/`, with:

- `spec.md`: purpose and persona; menu position (same section, name and order as lrep-web); every field, button, column, filter, empty, loading and error state, and dialog, each cited as a baseline `file:line` (Worklyn reference `lrep-web`, CR-001; AMB-009); the API operations it calls (path + method, matching the contract's `x-screen`); the REQ-IDs; Rebuild notes for Next.js-specific mechanisms without changing what the user sees.
- `mock.html`: lrep-web design tokens and Tailwind preset (`design/tokens.json`, `design/tailwind.preset.cjs`, cited) through the shared base in [`_shared/`](_shared/README.md); works at 1280, 768 and 375 px; WCAG 2.1 AA; sample data only. A "Mock state" bar (not part of the screen) switches between the loaded, empty, loading, error, no-workspace, detail and dialog states.

## Status (2026-12-17)

**21 of 21 drafted and accepted by the PM on 2026-12-17** (approval 4, screens option A). Drafted on 2026-12-16: screens 1–11 by task "Screen designs 1–11", screens 12–21 by task "Screen designs 12–21". **Legacy coverage (row 12) carries a CR-001 note**: the baseline has no `src/app/(app)/coverage/page.tsx`, so `/coverage` is served by the placeholder `src/app/(app)/[slug]/page.tsx:13-27` ("This screen exists in the design demo only"). The design follows that rendering and lists the coverage data the legacy computes elsewhere (`lrep/lib/coverage.mjs`) as context only. It must be re-checked against the newer `coverage/page.tsx` at sprint 1 task 0 (CR-001 item 3); the PM accepted it while CR-001 is open, and it goes back to pending if that re-check finds a difference.

Checks run on screens 12–21 (same method as 1–11):
- **API ↔ contract**: all 65 `/api` rows in the §6 tables match a contract operation by method, path and operationId. These screens call no later route. The Pieces panel on Gates & signatures uses the later `/api/pieces` routes, and Screen designs reads `legacyUrl` from the later `/api/preview` settings. Both are noted under **Q-MVP-CALLS-LATER**, with no contract invented. **2026-12-17, AMB-011**: the Pieces panel is hidden in the MVP ("Hidden in MVP (AMB-011)" note in the spec and mock). Legacy coverage calls no API.
- **Gaps**: 15 more first-view loads with no contract read operation (Q-SCREEN-LOAD items 16–30), 6 more `x-screen` gaps (Q-SCREEN-XSCREEN); both closed on 2026-12-17, see "First-view loads" below. Also 3 non-blocking questions (Q-SCREEN-STANDARD-CHECK-1, Q-SCREEN-FIRST-RUN-SETUP-4, Q-SCREEN-FLOW-KEYBOARD).
- **Responsive**: every mock state rendered at 1280, 768 and 375 px (in iframes, since headless Chrome has a 500 px minimum window) with no page-level horizontal overflow.
- **Secrets**: `gitleaks dir` over the whole screens folder: no leaks. Legacy placeholders (names, hosts, home paths) are replaced by sample values and cited by line only (AMB-009).
- **First-run Setup** is outside the `(app)` shell (`src/app/setup/`), so its mock does not load `shell.js` and has its own "Mock state" bar.
- **Labels**: the legacy part label is "Design" (`workspace-adapter.ts:185`), and Standard check sits in section 3 Final (`:193-197`). The column below keeps the REQUIREMENTS-SPEC §5.1 labels; each spec §2 gives the legacy position.

Checks run on screens 1–11:
- **API ↔ contract**: every `/api` call in each spec's §6 table was matched by method and path against `design/contracts/*.json`. All match an operation, except `GET`/`POST /api/preview` on Menu groups & scope and Epics & jobs. That is a later route with no MVP contract (**Q-MVP-CALLS-LATER**). **2026-12-17, AMB-011**: those controls are hidden in the MVP: the Live screen tab on Menu groups & scope, and the Compare popup with its "Screens of this job" card on the Epic detail. Each spec and mock carries a "Hidden in MVP (AMB-011)" note. The NextStep element of 12 start questions carries x-open-question **CR-002** (AMB-012).
- **Gaps**: the legacy pages are server components, so a React SPA needs a read call for their data. Where no contract operation returns that data, the spec's §9 records a gap. These are logged as **Q-SCREEN-LOAD** (items 1–15; minor `x-screen` gaps in **Q-SCREEN-XSCREEN**) in the [questions-log](../../../../requirements/questions-log.md). Closed on 2026-12-17 by AMB-010, see "First-view loads" below.
- **Responsive**: every mock was rendered at 1280, 768 and 375 px in headless Chrome with no page-level horizontal overflow (default state).
- **Secrets**: gitleaks reports no leaks in this folder. No legacy value is copied, and placeholders are neutral `example.test` values (AMB-009).

The earlier blockers (Q-SCREEN-ACCESS, Q-CONTRACT-ACCESS, Q-REFERENCE-STALE) are closed by AMB-009 and CR-001.

## First-view loads: 0 GAP left (2026-12-17, AMB-010)

All 29 Q-SCREEN-LOAD items except 17 are now served by **renewal-only, read-only `GET` operations** in [`design/contracts/renewal-views.json`](../contracts/renewal-views.json). That is 23 operations under `/api/views/...`; items that load the same data share one. They have no legacy route and are listed separately in the [parity summary §5](../../mapping/contract-legacy-parity-summary.md). Item 17 (the Pieces panel) needs none, because AMB-011 hides the panel. Every spec that said "GAP: no contract operation" now names its view operation in §6/§7, and each §9 question is marked "Answered (AMB-010)". A search of the 21 specs finds no "GAP" left.

The **Q-SCREEN-XSCREEN** callers are added to the existing `x-screen` lists of `runsList`, `runsStart`, `runDiff`, `runRevert`, `designGet`, `screensAction`, `activityGet` and `settingsGet`. Only `x-screen` changed: no path, method, field or status.

| # | Screen | View operation(s) (`GET /api/views/...`) | Q-SCREEN-LOAD items |
|---|---|---|---|
| — | Shell (every `(app)` screen) | `viewsDashboard` (`/dashboard`), `viewsJourney` (`/journey`, step chip) | 2, 1 |
| 1 | Workflow | `viewsJourney` | 1 |
| 2 | Status report | `viewsDashboard`, `viewsSchedule` (`/schedule`) | 2, 3 |
| 3 | My work | `viewsMyWork` (`/my-work`), `viewsMe` (`/me`) | 4, 5 |
| 4 | Setup & settings | `viewsSettings` (`/settings`) | 6 |
| 5 | Team & sharing | `viewsSpend` (`/spend`) | 7 |
| 6 | Menu groups & scope | `viewsMenuGroups` (`/menu-groups`), `viewsMenuGroupMeasure` (`/menu-groups/{id}/measure`) | 8, 9 |
| 8 | Routes & call chains | `viewsLegacyAnalysis` (`/legacy-analysis`) | 10 |
| 9 | Risks & security | `viewsRisks` (`/risks`) | 11 |
| 10 | Owner decisions | `viewsDecisions` (`/decisions`), `viewsDecision` (`/decisions/{id}`) | 12 |
| 11 | Epics & jobs | `viewsJobs` (`/jobs`), `viewsJob` (`/jobs/{id}`), `viewsCoverage` (`/coverage?group=`), `viewsConsole` (evolve flag) | 13, 15, 14, 25 |
| 12 | Legacy coverage | `viewsCoverage` | 16 |
| 13 | Screen designs | `viewsScreens` (`/screens`) | 19, 20, 21 |
| 14 | API contracts | `viewsContracts` (`/contracts`), `viewsContractScope` (`/contracts/{group}`) | 22, 23 |
| 16 | Target architecture | `viewsArchitecture` (`/architecture`) | 18 |
| 17 | Gates & signatures | — (Pieces panel hidden, AMB-011) | 17 |
| 19 | Agent console | `viewsConsole` (`/console`) | 24, 25 |
| 20 | Runs monitor | `viewsRun` (`/runs/{id}`) | 26, 27, 28 |
| 21 | First-run Setup | `viewsSetup` (`/setup`, no workspace needed) | 29, 30 |

| # | Screen | Menu section · part (REQUIREMENTS-SPEC §5.1) | Slug | REQ-IDs | Status | Acceptance |
|---|--------|------------------------------|------|---------|--------|------------|
| 1 | Workflow | Overview | `workflow` | REQ-F-NAV-001, REQ-F-OVW-001 | drafted — [spec](<workflow/spec.md>) · [mock](<workflow/mock.html>) | **accepted 2026-12-17** (PM) |
| 2 | Status report | Overview | `status-report` | REQ-F-OVW-002 | drafted — [spec](<status-report/spec.md>) · [mock](<status-report/mock.html>) | **accepted 2026-12-17** (PM) |
| 3 | My work | Overview | `my-work` | REQ-F-OVW-003 | drafted — [spec](<my-work/spec.md>) · [mock](<my-work/mock.html>) | **accepted 2026-12-17** (PM) |
| 4 | Setup & settings | 1 Starting | `setup-settings` | REQ-F-SETUP-004, REQ-F-SETUP-005 | drafted — [spec](<setup-settings/spec.md>) · [mock](<setup-settings/mock.html>) | **accepted 2026-12-17** (PM) |
| 5 | Team & sharing | 1 Starting | `team-sharing` | REQ-F-TEAM-001 | drafted — [spec](<team-sharing/spec.md>) · [mock](<team-sharing/mock.html>) | **accepted 2026-12-17** (PM) |
| 6 | Menu groups & scope | 2 Processing · Understand | `menu-groups-scope` | REQ-F-GROUP-001, REQ-F-SCOPE-001 | drafted — [spec](<menu-groups-scope/spec.md>) · [mock](<menu-groups-scope/mock.html>) | **accepted 2026-12-17** (PM) |
| 7 | 12 start questions | 2 Processing · Understand | `start-questions` | REQ-F-START-001, REQ-F-NAV-002 | drafted — [spec](<start-questions/spec.md>) · [mock](<start-questions/mock.html>) | **accepted 2026-12-17** (PM) |
| 8 | Routes & call chains | 2 Processing · Understand | `routes-call-chains` | REQ-F-LEGACY-001 | drafted — [spec](<routes-call-chains/spec.md>) · [mock](<routes-call-chains/mock.html>) | **accepted 2026-12-17** (PM) |
| 9 | Risks & security | 2 Processing · Understand | `risks-security` | REQ-F-SEC-001, REQ-F-SEC-002 | drafted — [spec](<risks-security/spec.md>) · [mock](<risks-security/mock.html>) | **accepted 2026-12-17** (PM) |
| 10 | Owner decisions | 2 Processing · Decide & specify | `owner-decisions` | REQ-F-DEC-001, REQ-C-HUMAN-001 | drafted — [spec](<owner-decisions/spec.md>) · [mock](<owner-decisions/mock.html>) | **accepted 2026-12-17** (PM) |
| 11 | Epics & jobs | 2 Processing · Decide & specify | `epics-jobs` | REQ-F-JOB-001, REQ-F-JOB-002 | drafted — [spec](<epics-jobs/spec.md>) · [mock](<epics-jobs/mock.html>) | **accepted 2026-12-17** (PM) |
| 12 | Legacy coverage | 2 Processing · Decide & specify | `legacy-coverage` | REQ-F-COV-001, REQ-F-NAV-002 | drafted — [spec](<legacy-coverage/spec.md>) · [mock](<legacy-coverage/mock.html>) · **CR-001 note**: designed from the reference's `[slug]` rendering; re-check against the newer `src/app/(app)/coverage/page.tsx` at sprint 1 task 0 | **accepted 2026-12-17** (PM), **conditional**: CR-001 open; back to pending if the sprint 1 task 0 re-check finds a difference |
| 13 | Screen designs | 2 Processing · Design & gates | `screen-designs` | REQ-F-SCREEN-001 | drafted — [spec](<screen-designs/spec.md>) · [mock](<screen-designs/mock.html>) | **accepted 2026-12-17** (PM) |
| 14 | API contracts | 2 Processing · Design & gates | `api-contracts` | REQ-F-CONTRACT-001 | drafted — [spec](<api-contracts/spec.md>) · [mock](<api-contracts/mock.html>) | **accepted 2026-12-17** (PM) |
| 15 | Stack & plans | 2 Processing · Design & gates | `stack-plans` | REQ-F-PLAN-001 | drafted — [spec](<stack-plans/spec.md>) · [mock](<stack-plans/mock.html>) | **accepted 2026-12-17** (PM) |
| 16 | Target architecture | 2 Processing · Design & gates | `target-architecture` | REQ-F-ARCH-001 | drafted — [spec](<target-architecture/spec.md>) · [mock](<target-architecture/mock.html>) | **accepted 2026-12-17** (PM) |
| 17 | Gates & signatures | 2 Processing · Design & gates | `gates-signatures` | REQ-F-GATE-001…003 | drafted — [spec](<gates-signatures/spec.md>) · [mock](<gates-signatures/mock.html>) | **accepted 2026-12-17** (PM) |
| 18 | Standard check | Standard check | `standard-check` | REQ-F-STD-001 | drafted — [spec](<standard-check/spec.md>) · [mock](<standard-check/mock.html>) | **accepted 2026-12-17** (PM) |
| 19 | Agent console | Agents & runs | `agent-console` | REQ-F-RUN-001…003 | drafted — [spec](<agent-console/spec.md>) · [mock](<agent-console/mock.html>) | **accepted 2026-12-17** (PM) |
| 20 | Runs monitor | Agents & runs | `runs-monitor` | REQ-F-RUN-002, REQ-F-RUN-004 | drafted — [spec](<runs-monitor/spec.md>) · [mock](<runs-monitor/mock.html>) | **accepted 2026-12-17** (PM) |
| 21 | First-run Setup | 1 Starting | `first-run-setup` | REQ-F-SETUP-001…003 | drafted — [spec](<first-run-setup/spec.md>) · [mock](<first-run-setup/mock.html>) | **accepted 2026-12-17** (PM) |

The section and part come from REQUIREMENTS-SPEC §2 and §5.1. The legacy URL of each screen is in its spec §2. Menu order and labels for rows 1–20 were checked (row 21, `/setup`, is not in the menu) against `src/lib/server/workspace-adapter.ts:166-204` (REQ-F-NAV-001); the slugs are the renewal's folder names, not legacy URLs.
