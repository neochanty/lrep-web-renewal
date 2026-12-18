# Status report — screen spec

> - **Slug**: `status-report` · **REQ-IDs**: REQ-F-OVW-002
> - **URL**: `/status` (nav slug `project-dashboard`, mapped by `hrefFor`: `src/lib/routes.ts:1-3`)
> - **Status**: drafted · **Acceptance**: **accepted 2026-12-17 by the PM** — "PM confirms Yes (approval 4 + push choice)" (screens option A; planning chat; recorded by an agent from the PM's words)
> - **Baseline**: Worklyn reference `lrep-web` commit `5e92767`, SHA-256 `64e9c36b31844f5e7b7fc6ec41bc0cdba0fd9f7a92754c4134920e525242d3c8` (CR-001). This spec cites `file:line` only (AMB-009).
> - **Mock**: [mock.html](mock.html) · shared tokens/preset/shell: [../_shared/](../_shared/)

## 1. Purpose and persona

A one-page project status for the whole renewal: what blocks the gate, the one next step, the expected sign-off date, legacy → target scope, the phase pipeline, key metrics, blocking owner decisions, test results, Epic progress, and the evidence files with their SHA-256 (`src/app/(app)/status/page.tsx:38-68`).

- **Primary persona**: PM and Team Lead reporting status (the page can be printed to PDF, `src/components/dashboard/PrintButton.tsx:5-7`).
- **Secondary**: reviewers and auditors checking evidence hashes (`src/components/dashboard/EvidenceList.tsx:15`).

## 2. Menu position

| Item | Value | Source |
|---|---|---|
| Section | Overview (`pinned`, plain, always open) | `src/lib/server/workspace-adapter.ts:167` |
| Label / order | **Status report**, item 2 of 3 in Overview | `workspace-adapter.ts:169` |
| Icon | `dashboard` | `workspace-adapter.ts:169` |
| Adornment | "LIVE" chip (`kind: 'live'`) | `workspace-adapter.ts:169`; `src/components/shell/Sidebar.tsx:24-25` |
| Href | `/status` (slug `project-dashboard` → `/status`) | `src/lib/routes.ts:1-3`; `Sidebar.tsx:45` |
| Page title | `Status report · LREP` | `status/page.tsx:20` |

Typing `/project-dashboard` shows the `[slug]` placeholder instead (`src/app/(app)/[slug]/page.tsx:13-24`); the rebuild keeps that route out of the menu and redirects nothing new (see §7).

## 3. Route and data loading

- Server component, `dynamic = 'force-dynamic'` (`status/page.tsx:21`).
- `searchParams.scenario` → `parseScenario` (`:23-24`); it is honoured only in demo mode (`src/lib/data/get-dashboard.ts:31-34`), so a real workspace always uses `default`.
- `tryGetDashboard(scenario)` (`:25`) → `getDashboard()` → `loadWorkspaceDashboard(ws)` (`get-dashboard.ts:20-29`). `null` → the page renders nothing (`:26`), because the `(app)` layout has already redirected to `/setup` (`src/app/(app)/layout.tsx:16-17`).
- Derived on the server: `decisionQueue(d)` (first 3 blocking decisions by `createdAt`, `src/lib/derive.ts:142-145`), `metricCards(d)` (`derive.ts:86-130`), `peopleById` (`:28`).
- `computeSchedule(ws)` (`@lrep/lib/schedule.mjs`, `:31-36`) → `ScheduleSummary` only when `applicable`; errors are swallowed ("the Schedule page shows the problem").
- No `notFound()`, no redirect from the page itself.

## 4. Elements

Order on the page (`status/page.tsx:40-66`). Each block below is wrapped in `SectionBoundary` where noted.

### 4.1 Hidden heading
`<h1 class="sr-only">Project dashboard: <project name></h1>` (`:40`).

### 4.2 StaleNotice (only when stale)
`role="status"` warning strip: "Data may be out of date: `<no analysis found | staleReason>`; last analysis `<relative time>`." (`src/components/dashboard/StaleNotice.tsx:10-22`). Shown when `engine.sync === 'error'` or `engine.staleReason` (`:12`).

### 4.3 GateAlertBanner (only when the gate is blocked)
`<section role="alert">` with a 4 px danger spine (`GateAlertBanner.tsx:5-31`):

| Element | Behaviour | Source |
|---|---|---|
| Icon tile | `gpp_maybe` filled, danger | `:12-14` |
| H2 | "`n` blocking unknown(s) require(s)…" (singular/plural rewrite of `gate.headline`) | `:17-19` |
| Badge | "Gate `n` blocked" (danger, solid) | `:20` |
| Detail | `gate.detail` | `:22` |
| Button links | "Review `n` blocking unknowns" (danger-solid) and "Open decisions" (secondary), both → `/unknowns-and-decisions` | `:26-27` |

### 4.4 NextStepBar (when `d.next` and its phase exist)
`src/components/dashboard/NextStepBar.tsx:10-31`.

| Element | Behaviour | Source |
|---|---|---|
| H2 eyebrow | "Next step · phase `n` `<title>`" | `:18` |
| Who badge | `next.who` (info) | `:19` |
| What | `next.what` + "(+`n` more on the same check)" | `:21` |
| CLI line | "CLI: `<code>`" when `next.cli` | `:22` |
| AgentStepButton | "Let the agent do the next step" (prompt `/next`, primary) — states in §4.12 | `:26` |
| Button link | "Open" → `next.href` (secondary, arrow icon) | `:27` |

### 4.5 ScheduleStrip (when the schedule applies)
`ScheduleStrip.tsx:7-18`: "Expected release sign-off:" + date and basis badge (info when `measured`, warning otherwise; "+ sign-off time not included"), or "not dated yet (`n` steps without a measured pace or a team estimate)"; "· target `<date>` · on target / `n` working days late/early"; link "Schedule →" to `/schedule` (a later screen).

### 4.6 ScopeHero — "Renewal scope"
`ScopeHero.tsx:33-79`.

| Element | Behaviour | Source |
|---|---|---|
| H2 | "System renewal scope" ("Project scope" in evolve mode) + "• repo: `<repo>`" | `:43-44` |
| Link | "Legacy architecture diagram" → `/legacy-analysis-results` | `:45` |
| Legacy stack card | label, badge, primary/secondary tech lists | `:6-18,48` |
| Arrow + badge | "Re-architect" ("Improve" in evolve) | `:49-52` |
| Target stack card | brand-container card | `:53` |
| Gauge 1 | "Screens in confirmed groups" / "Traced to routes" (or "Required gates passing" in evolve): ring + ratio + caption | `:58-60`; `RingGauge` |
| Gauge 2 | "Jobs renewed": "`d` / `t` jobs", "`n` in progress" | `:61` |
| Owner gate box | status dot (pulsing when blocked), "Blocked at Gate `n`" / "No blocking decision", phases complete or ship score; button link "Gates" → `/ci-cd-pipelines` (a later screen) | `:62-74` |

### 4.7 PhasePipeline — "Pipeline"
`PhasePipeline.tsx:66-89`. H2 "LREP 10-Phase Transformation Pipeline", badge "Phase `n` active", legend (Complete, In progress, At risk, Blocked, Locked) (`:70-81`). Grid of phase cards: 2 columns, 5 from a 640 px container, 10 from 1280 px (`:83-87`; container queries).

Phase card (`:19-64`): label "`NN`. `CODE`" (`derive.ts:147-148`), status mark (flag badge, check, lock, clock, pulsing dot) (`:10-17`), title, "`p`% Blocked/Locked", owner role, progress bar (`valueText` "`p`%, `<status>`"), footer link to the phase's page (`hrefFor(p.link.slug)`) with sr-only "for phase `n`, `<title>`" (`:45-55`); `aria-current="step"` on the active phase and a tooltip on locked phases (`:59-61`). The phases in the baseline are PARSE, DECISIONS, G1, TARGET, BUILD, PARITY, QUALITY, G3 (`lrep/lib/flow.mjs:48-151`).

### 4.8 MetricGrid — "Key metrics"
`MetricGrid.tsx:46-53`: 1 / 2 (md) / 4 (lg) columns of link cards (`:5-44`): eyebrow label, icon, big value, qualifier (badge or mono text), caption, optional (segmented) progress bar. Cards and their targets (`derive.ts:90-130`): Analyzed Files → `/legacy-analysis-results`; Discovered Jobs → `/business-jobs-explorer`; Screens & UX → `/legacy-analysis-results`; Unknowns & Decisions → `/unknowns-and-decisions` (critical emphasis when blocking); Renewal Workboard → `/business-jobs-explorer`; Automated Tests → `/ci-cd-pipelines`; Security Audit → `/security-compliance-audit`; Ship Readiness → `/ship-quality-report` (a later screen; muted emphasis, caption "GATE LOCKED • Sign-off required" when the gate is blocked) (`derive.ts:127-131`).

### 4.9 DecisionQueue — "Blocking decisions" (left column, lg: 7/12)
`DecisionQueue.tsx:41-67`. SectionHeader "Critical path: blocking decisions" (icon `emergency_home`, danger), description "Showing `n` of `m` blocking…" or "No blocking decisions…", action link "Manage all `n` unknowns" → `/unknowns-and-decisions` (`:45-52`). Up to 3 `DecisionCard`s (`:9-38`): id badge, "Blocking" badge, category badge, H3 title link → decision page (`decisionHref`), body (RichText), "Affects: …", "Pending: `<person (role)>`", primary button link "Resolve decision" (`aria-label="Resolve decision <id>"`). Empty: "`n` open, none blocking…" (neutral) or "All owner decisions are resolved or deferred." / "No owner decisions yet." (success) (`:55-64`).

### 4.10 TestTelemetry — "Test telemetry"
`TestTelemetry.tsx:5-51`. H2 "Automated tests & verification", description "Results of the latest lrep gate run, read from .lrep/gates/latest.json.", badge "CI run #`<id>`" (`:12-17`). Empty note when no suites ran (`:18`). Suite cards (1 / 3 columns): label, icon with label "Failing"/"All passing", "passed / total", "`n` failing • `x`% pass" or "`x`% pass rate", bar (`:19-35`). Traceability box: H3 "Screens in confirmed menu groups" / "Legacy codebase traceability coverage", percent, thick bar, counts and helper-scripts note (`:36-49`).

### 4.11 BusinessJobs and EvidenceList (right column, lg: 5/12)
- **BusinessJobs** (`BusinessJobs.tsx:40-59`): H2 "Business jobs renewal", description "One Epic job per confirmed menu group; status comes from each job file.", link "View all `n`" → `/business-jobs-explorer`. Job rows (`:13-38`): title, status badge (`badgeText`, `:7-11`), "Domain: …", note (link to a decision when it has one) or "`p`% • a/b tests green", progress bar. Footer: "Domain parity audit: c/t complete", "`x`% parity" (`:51-57`).
- **EvidenceList** (`EvidenceList.tsx:8-53`): H2 "Evidence & artifacts" (icon `inventory_2`), description "Analysis and gate files with their SHA-256…", right text "Pending sign-off" (warning, when the gate is blocked) or "`n` files". Rows: kind icon, file name, "SHA-256: `<short>`" + CopyButton (`aria-label="Copy SHA-256 of <file>"`, becomes "Copied" for 1.5 s, `CopyButton.tsx:5-19`) or a caption; button link "Download"/"Inspect" (`aria-label`) → `a.href`, a real download when it starts with `/api/` (`:41-43`). Optional full-width "Download full audit package (ZIP • `<size>`)" (`:47-51`).

### 4.12 AgentStepButton (in NextStepBar)
`src/components/agents/AgentStepButton.tsx:29-81`: reads the last run of `/next` (`GET /api/runs?latest=1`, shared 3 s cache, `:13-19`). States: idle "Let the agent do the next step"; busy "Starting…"; running "… : running — open" (opens `/runs/<id>`); after success, a click shows "Open last result" / "Run … again" / "Cancel" with "Done `<time>`. Running it again starts a new agent run…"; "Last run `<status>` `<time>`" link; agents off → disabled with "Agent runs are off · turn them on in Settings"; errors in `role="alert"`, with "Settings" or "Try anyway" (usage limit → `ignoreLimit:true`) (`:56-79`).

### 4.13 FooterActionBar
`FooterActionBar.tsx:6-21` (hidden when printing): "LREP Renewal Engine `v` • Commit #`c` • Last analysis sweep `<relative>`"; buttons "Export status report (PDF)" (`window.print()`, `PrintButton.tsx:7`) and "Go to owner decisions" → `/unknowns-and-decisions`.

## 5. States

| State | What the user sees | Source |
|---|---|---|
| Loaded | all blocks of §4 | `status/page.tsx:38-68` |
| Gate blocked | GateAlertBanner, "Blocked at Gate n", critical Unknowns card, "Pending sign-off" on evidence, "GATE LOCKED" ship caption | `GateAlertBanner.tsx:6`; `ScopeHero.tsx:66-69`; `derive.ts:104-108,126-128`; `EvidenceList.tsx:17-19` |
| Stale | StaleNotice strip | `StaleNotice.tsx:12-21` |
| Empty (fresh workspace) | no next step / no schedule; "No owner decisions yet."; "No test or build steps have run yet…"; Tests and Security cards show "—" with "No results yet" / "Not measured yet" | `DecisionQueue.tsx:62`; `TestTelemetry.tsx:18`; `derive.ts:113-123` |
| Section error | the failing section is replaced by "`<name>` couldn't load. Other sections are unaffected." + "Retry" (`location.reload()`) | `src/components/shell/SectionBoundary.tsx:7-23` |
| Loading | route skeleton at final geometry (scope, 10 phase tiles, 8 metric tiles, two columns) | `src/app/(app)/loading.tsx:4-21` |
| Page error | "This page couldn't load", digest, "Try again" | `src/app/(app)/error.tsx:5-14` |
| No workspace | the layout redirects to `/setup`; the page itself returns nothing | `layout.tsx:17`; `status/page.tsx:26` |
| Agent step running / agents off / error | see §4.12 | `AgentStepButton.tsx:56-79` |

## 6. API operations

| Method path | Contract file#operationId | Trigger (component:line) | matches x-screen? |
|---|---|---|---|
| GET /api/runs?latest=1 | agents-runs.json#runsList | `AgentStepButton.tsx:16` via `NextStepBar.tsx:26` | yes (x-screen names `NextStepBar.tsx:26`) |
| POST /api/runs | agents-runs.json#runsStart | `AgentStepButton.tsx:50` (`{kind:'agent',agent:'main',mode:'edit',prompt:'/next',ignoreLimit?}`) | yes (AgentStepButton callers) |
| GET /api/files?path= | platform.json#filesDownload | `EvidenceList.tsx:41` download links (hrefs built at `src/lib/server/workspace-adapter.ts:135`) | yes (x-screen names `status/page.tsx:61 → EvidenceList.tsx:41`) |

Shell-owned calls (not repeated here): `GET /api/activity`, `GET /api/runs?finished=`, and the HealthList POSTs of the top-bar status chip. The `scenario` query and the demo mock are demo-mode only; the page passes `scenario` on to `viewsDashboard`, which ignores it outside demo mode. Load calls (renewal-only, AMB-010): `GET /api/views/dashboard` (renewal-views.json#viewsDashboard) and `GET /api/views/schedule` (renewal-views.json#viewsSchedule), both on route entry (§7).

## 7. Rebuild notes (React 19 + Vite SPA, Spring Boot API)

- **Server component → load calls.** Everything on this page is server-rendered from `loadWorkspaceDashboard(ws)` plus `computeSchedule(ws)`:
  - **dashboard data** (project, engine, gate, next, phases, facts, metrics inputs, decisions, people, jobs, tests, artifacts, audit package, scope, ship readiness): `viewsDashboard` (`GET /api/views/dashboard`, renewal-only, AMB-010). There is no `/api/dashboard` in the baseline (`legacy-analysis 8-pages.md` "Status report"). The page forwards its own `?scenario=` (demo mode only; ignored otherwise). See §9 Q-SCREEN-STATUS-REPORT-1.
  - **schedule summary**: `viewsSchedule` (`GET /api/views/schedule`, renewal-only, AMB-010); `schedule` is `null` when not applicable, on error or in demo mode, and the strip is hidden (`GET /api/schedule` stays a later route). See §9 Q-SCREEN-STATUS-REPORT-2.
  - The `(app)` shell (sidebar nav, top bar) is built from the same dashboard (`layout.tsx:16,24-25`), so the shell on every screen also calls `viewsDashboard` (without `scenario`); a 409 from it is the redirect to `/setup`.
- **`decisionQueue` / `metricCards`** come already derived in the `viewsDashboard` response (fields `decisionQueue`, `metricCards`; `src/lib/derive.ts:82-145`). **`phaseVM` / `plainGateText`** (`src/lib/derive.ts`, `src/lib/gate-names.ts`) are pure functions; port them to the frontend unchanged so the numbers and captions stay identical. `scenario=section-error` only sets `simulateError` on Test telemetry (`status/page.tsx:55`), on the client.
- **SectionBoundary** (React error boundary) stays a React error boundary; "Retry" keeps `location.reload()`.
- **force-dynamic** → `Cache-Control: no-store` on the load call; no client cache.
- **AutoRefresh** in the layout (`layout.tsx:29`, `src/components/shell/AutoRefresh.tsx`) re-fetches the dashboard on the same rule the legacy shell uses.
- **`/project-dashboard`** direct visits: keep the `[slug]` placeholder behaviour (the Legacy coverage spec owns `[slug]`).
- **Container queries** (`@container`, `@[640px]`, `@[1280px]`, `PhasePipeline.tsx:83-84`) need `@tailwindcss/container-queries` (already in the legacy `tailwind.config.cjs:6`).
- **Print**: `print:hidden` on the footer stays; "Export status report (PDF)" stays `window.print()`.
- Links to later screens (`/schedule`, `/ci-cd-pipelines`, `/ship-quality-report`) stay as they are (what the user sees does not change).

## 8. Accessibility and responsive

- One `h1` (visually hidden, `:40`); each block has an `h2` via `aria-labelledby`; decision and job titles are `h3`.
- The gate banner is `role="alert"`, the stale strip `role="status"`; progress bars carry `aria-label` and `aria-valuetext` with the status word; ring gauges have a label; the active phase has `aria-current="step"`; locked/blocked phases add sr-only status text.
- Status is never colour only: every badge and caption has words (Blocked, Locked, `n` failing).
- **1280**: pipeline 10-up only when the container is ≥ 1280 px (with the 240 px sidebar it is 5×2 at a 1280 px window); metrics 4-up; two columns 7/5. **768**: metrics 2-up, pipeline 5-up, one column. **375**: everything stacks; pipeline 2-up; stack cards `min-w-[17.5rem]` (`ScopeHero.tsx:9`) fit within 327 px of content; button rows wrap.

## 9. Gaps and open questions

- **Q-SCREEN-STATUS-REPORT-1 (new) — no contract operation returns the dashboard.** `/status` (and the `(app)` shell: sidebar nav counts, top-bar project, blocking count, current step) render `loadWorkspaceDashboard(ws)` on the server (`status/page.tsx:25`; `layout.tsx:16`; `src/lib/data/get-dashboard.ts:23`). No route returns it, so none of the 86 contract operations does. The SPA cannot draw this screen or the shell without one. Options: (A) add one read-only `GET` that returns the `DashboardData` (a deliberate addition, listed as extra in the parity table); (B) render the first load on the Spring side. PM/Architect to decide. — **Answered (AMB-010, 2026-12-17)**: `viewsDashboard` (`GET /api/views/dashboard`) in `design/contracts/renewal-views.json`.
- **Q-SCREEN-STATUS-REPORT-2 (new) — no MVP contract operation returns the schedule summary.** `computeSchedule(ws)` is called on the server (`status/page.tsx:33`); the only route that returns it, `GET /api/schedule` (`src/app/api/schedule/route.ts:9`), is a later route with no MVP contract. Options: (A) include the summary in the load call of Q-SCREEN-STATUS-REPORT-1; (B) move a schedule GET to MVP; (C) hide the strip in the MVP (changes what the user sees; not recommended). — **Answered (AMB-010, 2026-12-17)**: `viewsSchedule` (`GET /api/views/schedule`) in `design/contracts/renewal-views.json`.
- `/schedule` and `/ci-cd-pipelines` are later screens linked from MVP blocks; links kept (see also Q-MVP-CALLS-LATER for the same pattern with routes).
