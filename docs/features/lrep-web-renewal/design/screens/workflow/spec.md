# Workflow — screen spec

> - **Slug**: `workflow` · **REQ-IDs**: REQ-F-NAV-001, REQ-F-OVW-001
> - **URL**: `/start-here` (also the target of `/`, which redirects here: `src/app/(app)/page.tsx:4`)
> - **Status**: drafted · **Acceptance**: **accepted 2026-12-17 by the PM** — "PM confirms Yes (approval 4 + push choice)" (screens option A; planning chat; recorded by an agent from the PM's words)
> - **Baseline**: Worklyn reference `lrep-web` commit `5e92767`, SHA-256 `64e9c36b31844f5e7b7fc6ec41bc0cdba0fd9f7a92754c4134920e525242d3c8` (CR-001). This spec cites `file:line` only (AMB-009).
> - **Mock**: [mock.html](mock.html) · shared tokens/preset/shell: [../_shared/](../_shared/)

## 1. Purpose and persona

The home page of a workspace. It shows the whole renewal as three phases (Starting, Processing, Final), where the work is now, the one next step, and every step with its state, owner and a button or link to do it (`src/app/(app)/start-here/page.tsx:81-84,104`).

- **Primary persona**: any team member opening LREP (developer, Tech Lead, PM). New developers use the Starting phase buttons to set up their machine without a terminal (`src/components/journey/StartAction.tsx:12-15`).
- **Secondary**: the PM checking overall progress ("N of M steps done").

## 2. Menu position

| Item | Value | Source |
|---|---|---|
| Section | Overview (`id: 'pinned'`, plain: no section header, always open) | `src/lib/server/workspace-adapter.ts:167`; `src/components/shell/Sidebar.tsx:89,130` |
| Part | none | — |
| Label / order | **Workflow**, item 1 of 3 in Overview, first item of the whole menu | `workspace-adapter.ts:168` |
| Icon | `task_alt` | `workspace-adapter.ts:168` |
| Adornment | info dot while a Processing/Final step is "now" (`nowStep`) | `workspace-adapter.ts:164,168`; dot render `Sidebar.tsx:28-29` |
| Href | `/start-here` (`hrefFor` maps every slug except `project-dashboard` to `/<slug>`) | `src/lib/routes.ts:1-3` |
| Page title | `Workflow · LREP` | `start-here/page.tsx:17`; template `src/app/layout.tsx:9-12` |

The top bar's current-step chip (`src/components/shell/TopBar.tsx:41`, `CurrentStepChip.tsx`) links back to steps on this page (`src/lib/server/journey.ts:163` → `/start-here#starting`).

## 3. Route and data loading

- Server component, `dynamic = 'force-dynamic'` (`start-here/page.tsx:18`).
- `pageState()` (`:86`); `null` → `<NoWorkspace />` (`:87`).
- `journey(p.ws)` → three `JourneyPhase` (`:88`; type `src/lib/server/journey.ts:43`, phases built at `journey.ts:146-148`).
- `liveWork(p.ws)` → running work items (`:89`, `src/lib/server/activity.ts`).
- Current phase / next step selection (`:91-95`): the phase with a `now`/`running` step in Processing, else Final when Processing is done, else Starting while not done, else the phase in state `now`, else Final. `next` = its `now`/`running` step, else the first `open`/`ready` step.
- `setupLeft` = Starting steps not `done` and not `optional` (`:95`).
- `readSettings()` (`:96`); name = `LREP_USER` env ‖ `settings.userName` ‖ `whoAmI(ws)` (`:97`); e-mail from `settings.userEmail` (`:144,157`).
- Totals `done`/`total` across phases (`:98`).
- No searchParams, no `notFound()`, no redirect. In-page anchors `#starting`, `#processing`, `#final` (`:110,149`).
- The `(app)` layout redirects to `/setup` when there is no dashboard (first run) (`src/app/(app)/layout.tsx:16-17`).

## 4. Elements

### 4.1 Header

| Element | Behaviour | Source |
|---|---|---|
| Eyebrow "Overview" | static label | `start-here/page.tsx:102` |
| H1 "Workflow" | page heading | `:103` |
| Intro text | "Three phases, in order. Every step is read from the workspace…" | `:104` |

### 4.2 Phase cards (ordered list, `aria-label="Phases"`)

One card per phase, 1 column below 768 px, 3 columns from 768 px (`md:grid-cols-3`) (`:107`).

| Element | Behaviour | Source |
|---|---|---|
| Card link | anchor to `#<phase id>`; border brand when `now`, success-border when `done`, border otherwise | `:110-111` |
| Number circle | check icon when done; filled brand when now; outlined otherwise | `:113-116` |
| Title | Starting / Processing / Final | `:117`; titles `journey.ts:146-148` |
| Count `done/total` | mono | `:118` |
| Summary | phase summary sentence | `:120`; `journey.ts:146-148` |
| Progress bar | `round(done/total*100)`, label "`<title>` progress" (role progressbar) | `:121`; `src/components/ui/ProgressBar.tsx:27-34` |
| State caption | "done" / "now" / "after the phase before" | `:122` |

### 4.3 Totals line

| Element | Behaviour | Source |
|---|---|---|
| "N of M steps done" | tabular numbers | `:128` |
| "Running now:" + LiveChips | only when `live.length > 0`; first 4 items, with target | `:129`; `src/components/activity/LiveChips.tsx:16-31` |
| LiveChip | text `<doing> <target> · <since> · <by> on <machine> (change request)`; solid action chip = own run (links `/runs/<id>`), dashed = teammate run (links `/team`), tint = queued screen (links `/screens/view?path=`) | `LiveChips.tsx:21-28` |

### 4.4 Setup-left warning

Shown when the current phase is not Starting and Starting has required steps left: `role="status"` warning box "Starting has N setup step(s) left (…). The work goes on meanwhile; finish them in 1. Starting." with a link to `#starting` (`:132-136`).

### 4.5 "Your next step" card

Shown when `next` exists (`:137-146`). Card with a 4 px brand left border.

| Element | Behaviour | Source |
|---|---|---|
| Eyebrow | "`<phase>` · your next step · `<who>`" | `:139` |
| H2 | step title (`plainGateText`) | `:140`; `src/lib/gate-names.ts` |
| Why | step reason | `:141` |
| How list | ordered list when present | `:142` |
| Detail | mono detail line | `:143` |
| Action | Starting: the step's `StartAction` (§4.7); otherwise primary ButtonLink to `next.href`, label `next.where` ‖ "Go there", arrow icon | `:144` |

### 4.6 Phase sections (one per phase)

`<section id=<phase>>` with a `<details>` open when it is the current phase, or for Processing/Final when in state `now` (`:148-150`).

| Element | Behaviour | Source |
|---|---|---|
| Summary row | expand icon (rotates when open), H2 "`n`. `title`", Badge "done · d/t" / "now · d/t" / "later · d/t" | `:151-154` |
| "Delivery & proof →" link | Final only, to `/delivery` (a later screen) | `:155` |
| Step list | ordered list in a card | `:157`; `Steps` `:39-78` |
| Part sub-heading | when the step's part changes: "PART · d/t" (aria-hidden) | `:44-48` |
| Step row | highlighted (`bg-action-tint/40`) when `now` | `:49` |
| Step marker | check when done, step number otherwise; brand when now | `:50-53` |
| Step title link | to `s.href` | `:56` |
| State badge | done (success) · do this now (brand, solid) · can start / to do / running (info) · waits / optional (neutral) | `:20-23,57` |
| Who | "· `<who>`" | `:58` |
| Why / Proof | Final phase prefixes "Proof:" | `:60` |
| Detail | mono | `:61` |
| Waits for | when state `waiting` | `:62` |
| Problems | up to 6, warning text list, not when done | `:63` |
| How (details) | open when `now`; ordered list | `:64-69` |
| Row action | Starting: `StartAction`; others: link "`where` ‖ Open →" | `:71-73` |

Starting step ids and titles (all from `journey.ts`): profile "Your name and e-mail" (`:57`), claude "Claude Code on this machine" (`:62`), signin "Signed in to Claude" (`:69`), agents "Agent runs switched on" (`:71`), trust "Claude Code may work in this workspace" (`:74`), git "Workspace history (git)" (`:79`), git-identity "Commit identity on this clone" (`:83`), remote "Shared repository (the team's central copy)" (`:86`), tool "LREP set up in this workspace" (`:91`), team "Team and roles" (optional, `:96`), protect "Data protection on" (`:102`), analyze "Legacy analyzed" / "Codebase analyzed" (`:108`).

### 4.7 StartAction (per Starting step)

`src/components/journey/StartAction.tsx`. Renders nothing when the step is done (except `profile`) (`:27`). A running step shows the link "Running — open its output →" to `/runs/<runId>` (`:28`).

| `step.action` | Control | Call | Source |
|---|---|---|---|
| `profile` | Button "Set" (primary) or "Change" (ghost, when done) opens an inline form: "Your name" (required, max 80), "Your e-mail" (email, required, max 120), "Save" | `POST /api/settings {userName,userEmail}` | `:32-39` |
| `claude-install` | "Install Claude Code" ("Starting…" while busy) | `POST /api/setup/tool {tool:'claude-install'}` → push `/runs/<id>` | `:25,41` |
| `claude-login` | "Sign in to Claude" | `POST /api/setup/tool {tool:'claude-login'}` → push `/runs/<id>` | `:25,42` |
| `agents-on` | "Switch on" | `POST /api/settings {agentsEnabled:true}` | `:43` |
| `trust` | "Trust this workspace" | `POST /api/setup/trust` | `:44` |
| `git-init` | "Start git history" | `POST /api/setup/git-init` | `:45` |
| `git-identity` | "Use my name and e-mail"; disabled without name or e-mail, tooltip "Set your e-mail first (step above)" | `POST /api/setup/git {action:'identity'}` | `:46` |
| `remote` | "Connect" opens a form: "Shared repository address" (required, min width 22rem), submit "Connect" ("Checking…") | `POST /api/setup/git {action:'remote',url}`; a returned `note` shows in warning text | `:47-54,63` |
| `update-tool` | "Set up" ("Setting up…") | `POST /api/setup/update-tool` | `:55` |
| `protect` | "Switch on" when detail is `off`, else "Rebuild the masked copy" ("Masking…") | `POST /api/protect {action:'on'}` (only when off) then `{action:'build'}` | `:56` |
| `analyze` | "Analyze" | `POST /api/runs {kind:'command',command:'analyze'}` → push `/runs/<id>` | `:57` |
| other | link "Open →" to `step.href` | — | `:58` |

Every action disables the button while busy, then refreshes the page data (`router.refresh()`), and shows the error text in `role="alert"` danger text (`:23,64`).

### 4.8 Glossary

`<details>` "Words used in LREP" with a 2-column definition list from 640 px (`:161-171`); 10 terms (`:26-37`). The term "Masked copy" (`:35`) is shown as the legacy has it.

## 5. States

| State | What the user sees | Source |
|---|---|---|
| Loaded | header, phase cards, totals, optional warning, next-step card, three phase sections, glossary | `start-here/page.tsx:99-173` |
| Running | LiveChips beside the totals; the page refreshes every 5 s while live work or a Starting step is running | `:101,129`; `src/components/common/AutoRefresh.tsx:7-13` |
| All done (empty "next") | no next-step card (`next` is null); phases show "done" | `:94,137` |
| Loading | route-level skeleton of the `(app)` group (dashboard-shaped) | `src/app/(app)/loading.tsx:4-21` |
| Error | "This page couldn't load", reference digest, "Try again" | `src/app/(app)/error.tsx:5-14` |
| Action error | inline danger text under the step button (`role="alert"`) | `StartAction.tsx:64` |
| No workspace | `NoWorkspace`: "No workspace is open" + "Open Setup" link (normally the layout already redirects to `/setup`) | `:87`; `src/components/common/NoWorkspace.tsx:5-13`; `layout.tsx:17` |
| Busy | the clicked button is disabled; labels "Starting…", "Checking…", "Setting up…", "Masking…" | `StartAction.tsx:41-57` |

## 6. API operations

| Method path | Contract file#operationId | Trigger (component:line) | matches x-screen? |
|---|---|---|---|
| POST /api/setup/tool | starting.json#setupTool | `StartAction.tsx:25` (claude-install, claude-login) | yes |
| POST /api/settings | platform.json#settingsUpdate | `StartAction.tsx:34` (profile), `:43` (agents-on) | yes |
| POST /api/setup/trust | starting.json#setupTrust | `StartAction.tsx:44` | yes |
| POST /api/setup/git-init | starting.json#setupGitInit | `StartAction.tsx:45` | yes |
| POST /api/setup/git | starting.json#setupGit | `StartAction.tsx:46` (identity), `:49` (remote) | yes |
| POST /api/setup/update-tool | starting.json#setupUpdateTool | `StartAction.tsx:55` | yes |
| POST /api/protect | understand.json#protectAction | `StartAction.tsx:56` (on, build) | yes |
| POST /api/runs | agents-runs.json#runsStart | `StartAction.tsx:57` (command analyze) | yes |

Shell-owned calls (not repeated here): `GET /api/activity`, `GET /api/runs?finished=`, and the HealthList POSTs of the top-bar status chip.

## 7. Rebuild notes (React 19 + Vite SPA, Spring Boot API)

- **Server component → load calls.** The SPA must fetch what the page computes on the server:
  - settings (name, e-mail): `GET /api/settings` (platform.json#settingsGet).
  - live work for the chips and the 5 s refresh decision: `GET /api/activity` (overview.json#activityGet, `items` = `liveWork(ws)`).
  - **journey(ws)** (three phases, steps, states, how/why/problems, runIds), the derived current phase / next step / totals, and the env name fallback `LREP_USER`/`whoAmI`: `viewsJourney` (`GET /api/views/journey`, renewal-only, AMB-010). Its `currentStep` field also feeds the top bar's step chip on every screen (`layout.tsx:20`). See §9 Q-SCREEN-WORKFLOW-1.
- **AutoRefresh** (`router.refresh()` every 5 s while active) → re-fetch the load calls on a 5 s interval while `activity.items` is non-empty or a Starting step is `running`; stop otherwise.
- **router.refresh() after each StartAction** → re-fetch the load calls after the POST resolves.
- **router.push('/runs/<id>')** → React Router navigation to the Runs monitor detail.
- **`/` redirect** → the SPA route `/` redirects to `/start-here`; "no workspace → /setup" becomes a client redirect when the load call returns 409 `NoWorkspace`.
- **force-dynamic** → every load call is `Cache-Control: no-store`; no client cache across navigations.
- **`<details>` open state** is server-decided on each render; keep the same rule (`:150`) and don't persist it.
- `plainGateText` (`src/lib/gate-names.ts`) runs on the client over the API strings; port it to the frontend unchanged.
- `/delivery` (Final phase link) is a later screen; keep the link (what the user sees does not change).

## 8. Accessibility and responsive

- One `h1`; phase sections use `h2`, step rows have no headings (as legacy). The next-step card uses `h2`.
- Phase cards are links in an ordered list with `aria-label="Phases"`; progress bars carry `aria-label` + `aria-valuetext`.
- State badges carry text ("do this now", "waits"), not colour only.
- Part sub-headings are `aria-hidden` in the legacy (`:45`); the rebuild keeps that, since the part is also in the step data. 
- Inline forms: every input has an `aria-label` (`StartAction.tsx:35-36,50`); errors are `role="alert"`; the setup-left box is `role="status"`.
- `<details>`/`<summary>` give native keyboard expand/collapse.
- **1280**: 3 phase cards in a row, `max-w-5xl` column. **768**: 3 cards still (md). **375**: 1 card per row; step rows wrap (`flex-wrap`), the action moves under the text; the remote URL input's `min-w-[22rem]` (`StartAction.tsx:50`) is capped at the row width in the rebuild (`max-w-full`) so there is no page scroll (WCAG 1.4.10). The glossary is 1 column below 640 px.

## 9. Gaps and open questions

- **Q-SCREEN-WORKFLOW-1 (new) — no contract operation returns the journey.** The Workflow page renders `journey(ws)` on the server (`start-here/page.tsx:88`; `src/lib/server/journey.ts:146-148`), and the top bar uses `currentStep(journey(ws))` (`layout.tsx:20`). None of the 86 contract operations returns this data (`GET /api/next` returns the next step of the piece being built, a different view; `GET /api/settings` and `GET /api/activity` cover only the name and live work). An SPA cannot draw this screen without a load call. Options: (A) add a read-only `GET` that returns `journey(ws)` (a deliberate addition, listed in the parity table as extra); (B) serve the page's initial data from the Spring app in another way (e.g. server-side render of the first load). PM/Architect to decide. — **Answered (AMB-010, 2026-12-17)**: `viewsJourney` (`GET /api/views/journey`) in `design/contracts/renewal-views.json`.
- The glossary term "Masked copy" says agents never read the original; that is legacy text and is kept as is (AMB-009 is a project decision, not UI text).
