# First-run Setup — screen spec

> **Slug**: `first-run-setup` · **REQ-IDs**: REQ-F-SETUP-001, REQ-F-SETUP-002, REQ-F-SETUP-003
> **URL**: `/setup` (outside the `(app)` shell)
> **Status**: drafted · **Acceptance**: **accepted 2026-12-17 by the PM** — "PM confirms Yes (approval 4 + push choice)" (screens option A; planning chat; recorded by an agent from the PM's words)
> **Baseline**: Worklyn reference `lrep-web` commit `5e92767`, SHA-256 `64e9c36b31844f5e7b7fc6ec41bc0cdba0fd9f7a92754c4134920e525242d3c8` (CR-001). Cites `file:line` only (AMB-009). Paths are relative to the reference root. Legacy placeholders that look like a real person's name or a company host (`SetupWizard.tsx:115,154,157`) are **not** copied; the mock uses `example.test` / sample values.
> **Mock**: [mock.html](mock.html) (states: `renew`, `renew-picked`, `evolve-picked`, `create-error`, `picker-empty`, `open`, `join`, `join-legacy-missing`, `analyzing`, `analyzed`, `analyze-failed`, `env-locked`). The mock does **not** load `_shared/shell.js`, because this page has no app shell (§2); it carries its own "Mock state" switcher, marked "not part of the screen", written from the same code paths as `shell.js` (`stateBar`, `setState`).

## 1. Purpose and persona

- **Purpose**: first run and workspace switching "without commands" (`src/app/setup/page.tsx:11`): the person enters their name, chooses what to do (renew a legacy project, open a workspace, join the team's renewal, or improve a codebase in place), picks a folder in a folder browser, and LREP creates the workspace beside the legacy, opens it and starts the analysis with visible progress (REQ-F-SETUP-001, -002). The page text says so: "Choose a folder on this machine. LREP creates the workspace, analyzes the code and opens the dashboard: no commands to type." (`setup/page.tsx:20`).
- **Persona**: a developer or Team Lead on their own machine, the first time they start LREP or when they switch workspaces (from Settings, `src/app/(app)/settings/page.tsx:51`). A team member who joins uses **Join the team's renewal**.
- Page title (browser tab): `Set up · LREP` (`setup/page.tsx:9`; template `src/app/layout.tsx:10`).

## 2. Menu position

| Item | Value | Source |
|---|---|---|
| Section · label · order | **none**: `/setup` is not a menu item. It is not in the nav list | `src/lib/server/workspace-adapter.ts:166-204` (no `setup` slug) |
| Shell | **no app shell**: the page sits directly under the root layout (`src/app/layout.tsx:16-21`, only `<html><body>`), outside the `(app)` route group, so there is no Sidebar, TopBar, skip link, AutoRefresh or RunNotices (those come from `src/app/(app)/layout.tsx:22-31`). The page draws its own `<main id="main" class="min-h-screen bg-canvas">` | `src/app/setup/page.tsx:16` |
| Index section | the renewal index lists it under **1 Starting** (REQUIREMENTS-SPEC E-02 "Setup page"); the nav item of that section is Setup & settings (`/settings`), a different screen | screens README row 21 (renewal repo); `workspace-adapter.ts:172-173` |
| Entry: automatic | every `(app)` page redirects here when no dashboard can be built ("first run, or the saved workspace is gone") | `src/app/(app)/layout.tsx:16-17` |
| Entry: NoWorkspace | **Open Setup** button → `/setup` | `src/components/common/NoWorkspace.tsx:11` |
| Entry: Settings | "Switch, open or start another →" → `/setup` | `src/app/(app)/settings/page.tsx:51` |
| Exits | `/` (→ redirect to `/start-here`, `src/app/(app)/page.tsx:4`), `/start-here`, `/menu-groups`, `/runs/{id}` (§4) | `SetupWizard.tsx:61-63,83,95,107,162,200` |

## 3. Route and data loading

- Server component, `dynamic = 'force-dynamic'` (`setup/page.tsx:8`). No `pageState()`; the page renders with or without a workspace.
- Data read on the server (`setup/page.tsx:13-14,22`):
  - `readSettings()` (`:13`; `src/lib/server/settings.ts:33-54`) → `recent` (max 10, `settings.ts:42`) and `userName`.
  - `recent[].valid = isWorkspace(r.path)` (`:14`; `src/lib/server/config.ts:15`: the folder holds `.lrep/project.json`).
  - `defaultName = LREP_USER || settings.userName || gitUserName() || ''` (`:22`; `src/lib/server/who.ts:4-6`).
  - `envLocked = !!LREP_WORKSPACE` (`:22`).
  - `hasWorkspace = !!workspacePath()` (`:22`; `config.ts:22-27`: the env or saved path, resolved, and still a workspace).
- Client state: `SetupWizard` (`src/components/setup/SetupWizard.tsx:69-203`). Initial mode is **Open a workspace** when any recent workspace is valid, else **Renew a legacy project** (`:71`).
- No searchParams, no redirect, no `notFound()`.
- **No `loading.tsx` or `error.tsx` applies**: `src/app/(app)/loading.tsx` and `error.tsx` cover only the `(app)` group, and `src/app/` has no root `loading.tsx`, `error.tsx` or `global-error.tsx` (directory listing of `src/app/`: `(app)`, `api`, `layout.tsx`, `setup`). A render error therefore shows the Next.js built-in error page, not an LREP design (§9, Q-SCREEN-FIRST-RUN-SETUP-4).

## 4. Elements

### 4.1 Header (`setup/page.tsx`)

| Element | Behaviour | Source |
|---|---|---|
| Container `max-w-4xl`, `space-y-lg`, `p-margin` on canvas | static | `setup/page.tsx:16-17` |
| H1 "Set up LREP" with icon `folder_supervised` (xl, brand) | static | `:19` |
| Intro (text in §1) | static | `:20` |

### 4.2 Your name card (`SetupWizard.tsx`)

| Field | Type, limits | Text | Source |
|---|---|---|---|
| **Your name** (visible `<label for="setup-name">`, uppercase label style) | text, `maxLength 80`, prefilled with `defaultName` | placeholder "e.g. <a person's name>" in the legacy (not copied; mock: "e.g. Sample Lead"); help "Recorded on every decision and approval you make. Change it later in Settings." | `SetupWizard.tsx:113-118` |

The name is sent with **create** and **join**, and saved with `POST /api/settings` after **open** when it changed (`:83,95,101`).

### 4.3 Mode choice (radio group)

`role="radiogroup"`, `aria-label="What do you want to do?"`; four cards as `button role="radio" aria-checked`; 1 column, 2 from `md`, 4 from `xl` (1536 px). Picking one resets the chosen folder and the error (`SetupWizard.tsx:120-128`). Selected card: brand border + ring; others: border, hover muted (`:123`).

| Card title | Text | Source |
|---|---|---|
| **Renew a legacy project** (`renew`) | "Pick the old codebase. LREP creates a workspace beside it and analyzes it; the legacy folder is never changed." | `SetupWizard.tsx:14` |
| **Open a workspace** (`open`) | "Continue a renewal that already has an LREP workspace on this machine." | `:15` |
| **Join the team's renewal** (`join`) | "Get the team's workspace from the shared repository onto this machine, set up and ready." | `:16` |
| **Improve a codebase in place** (`evolve`) | "Add LREP to an existing repository (adds .lrep/ and .claude/ to it) and work on it directly." | `:17` |

### 4.4 Folder picker (`src/components/setup/FolderPicker.tsx`) — used by renew, evolve and open

| Element | Behaviour | Source |
|---|---|---|
| **Up** (ghost, compact, icon `arrow_back`, `aria-label="Up one folder"`) | go to the parent; disabled at a root or while loading | `FolderPicker.tsx:42` |
| Path input (mono, `aria-label="Folder path"`, no spell check) + **Go** (secondary, submit) | load the typed path (form submit) | `:41,43-45` |
| Breadcrumb `nav aria-label="Folder path"`: root name, then each segment as a button, `chevron_right` between | jump to that folder | `:37,47-54` |
| Error line `role="alert"` (danger text) | `/api/fs` failed: "That folder is outside the folders LREP may browse (your home folder).", "Not a folder.", "This folder cannot be read (permission denied)." | `:55`; contract `platform.json#fsList` 400 examples |
| Current folder row: icon `folder_code` (brand), name, kind badge, **select** button (primary, compact; label from the mode) | select is disabled unless the folder fits the mode (`fits`) | `:56-65`, `:36` |
| Kind badge | "LREP workspace" (brand) for a workspace; the first 3 markers joined by " · " (neutral, mono) for a codebase; none for a plain folder | `:10-12` |
| Sub-folder list (`max-h-[22rem]`, scrolls; `aria-busy` while loading) | each row: a button to open the folder (icon `folder_supervised` / `folder_code` / muted folder, name, kind badge) and, when it fits and is not a plain folder, a link-style select button | `:66-77` |
| Empty | "No sub-folders here." | `:67` |
| Truncated | "Only the first 400 folders are shown. Type a path above." | `:78` |

Select labels and `want` per mode: renew → "Use as legacy", `want="code"`; evolve → "Use this codebase", `want="code"`; open → "Open", `want="workspace"` (`SetupWizard.tsx:145,168`). `fits`: `workspace` wants a workspace; `code` takes anything that is not a workspace, or an in-place workspace (`FolderPicker.tsx:36`).

### 4.5 Renew / evolve, before a folder is picked

Folder picker only (`SetupWizard.tsx:168`). Selecting calls `GET /api/setup/suggest?source=…` and fills the project name (renew: the suggested "<Folder Name> renewal"; evolve: the folder name) and the workspace folder (`:88-92`; `src/app/api/setup/suggest/route.ts:10-18`).

### 4.6 Renew / evolve, folder picked (card)

| Element | Shown when | Source |
|---|---|---|
| Label "Legacy codebase (read-only)" (renew) or "Codebase" (evolve) + path (mono, truncated) | always | `SetupWizard.tsx:174-175` |
| "Found: <markers>" (muted) | markers exist | `:176` |
| **Change** (ghost, compact) | always; clears the folder | `:178` |
| **Project name** (label, text, `maxLength 80`) | always | `:181-184` |
| **Workspace folder (created, beside the legacy)** (label, mono, no spell check) | renew only | `:185-190` |
| Note "LREP adds `.lrep/` and `.claude/` to this repository and reads its package.json scripts to set up the quality gates." | evolve only | `:192` |
| **Create workspace and analyze** (renew) / **Add LREP and analyze** (evolve) (primary, standard, icon `play_arrow`; "Creating…" while busy) | disabled while busy, with an empty name, or (renew) an empty workspace folder | `:193-195` |

Create → `POST /api/setup/create` `{mode, source, workspace, name, userName}` (`:101`); 201 `{ws, name, runId}` (`src/app/api/setup/create/route.ts:12`) → the progress view (§4.9).

### 4.7 Open a workspace

| Element | Behaviour | Source |
|---|---|---|
| Card, H2 "Recent workspaces" (label style) | only when `recent` is not empty | `SetupWizard.tsx:132-134` |
| Row: name (bold, truncated), path (mono, muted, truncated) | one per recent entry | `:136-138` |
| **Open** (primary, compact; disabled while busy) or badge **Not found** (warning) | valid vs. not a workspace any more | `:139` |
| Folder picker (`want="workspace"`, select "Open") | always | `:145` |

Open → `POST /api/setup/open` `{path}`, then `POST /api/settings` `{userName}` when the name was changed, then go to `/` and refresh (`:93-97`). On error the busy state ends and the alert shows (`:96`).

### 4.8 Join the team's renewal (card)

| Element | Behaviour | Source |
|---|---|---|
| H2 "The team's shared repository" (label style) | static | `SetupWizard.tsx:151` |
| Text "The Team Lead gives you its address. Git signs in with this machine's credential manager or SSH key, so no password goes here. LREP clones it, sets itself up in it (merge of LREP records, the commit check for secrets) and opens it; the rest of Starting follows on the Workflow page." | static | `:152` |
| **Address** (label wraps the input; mono) | placeholder: a git SSH address on a company host in the legacy (not copied; mock `git@git.example.test:team/sample-shop-renewal.git`) | `:153-155` |
| **New folder on this machine (full path)** (mono) | placeholder: a home-folder path in the legacy (mock `/work/sample-shop-renewal`) | `:156-158` |
| **Join** (primary, standard, icon `download`; "Cloning and setting up…" while busy) | disabled while busy or either field empty | `:159` |
| Status box `role="status"` (warning): "Joined <name>. The legacy code is not in the repository (it holds secrets and personal data): put it at `<path>`, the place this workspace expects it, then continue with Starting." (link → `/start-here`) | the response has `legacyMissing` | `:160-164` |

Join → `POST /api/setup/join` `{url, target, userName}`; without `legacyMissing` → go to `/start-here` and refresh (`:81-86`).

### 4.9 Analysis progress (`AnalyzeProgress`, replaces the wizard after create)

| Element | Behaviour | Source |
|---|---|---|
| Ordered steps: 1 "Workspace "<name>" created and opened" (done); 2 "Analyze the legacy: stack, screens, routes, tables, data stores" (running → pulsing info dot; succeeded → done; any other end → error); 3 "Confirm the menu groups (your next step)" (always waiting, muted) | icons `check_circle` (success) / `error` (danger) / `pending` (neutral) | `SetupWizard.tsx:42-56` |
| Log (mono, `max-h-48`, scrolls): the last 12 `output`/`stderr` lines of the run | while there are lines | `:32,57` |
| Error `role="alert"` (danger text) | `meta.error` when the run ended, or the poll failed | `:34-35,58` |
| **Confirm menu groups →** (primary, link to `/menu-groups`, no prefetch) | run succeeded | `:61` |
| **Open dashboard** (secondary-style link to `/`) | always | `:62` |
| **Full log** (link to `/runs/{runId}`) | always | `:63` |

Polling: `GET /api/runs/{runId}?after=<last seq>` every 800 ms until the status is not `running` (`:27-40`).

### 4.10 Other elements

| Element | Shown when | Source |
|---|---|---|
| Workspace fixed by env card: "This server was started with `LREP_WORKSPACE`, which fixes the workspace. Restart it without that variable to choose or create workspaces here." + link "Back to the dashboard" (→ `/`) | `envLocked`; replaces the whole wizard (header stays) | `SetupWizard.tsx:106-108` |
| Wizard error `role="alert"` (danger box) | any wizard call failed (suggest, open, create, join); text from the API, e.g. "That folder is not empty. Choose a new or empty folder for the workspace." | `:199`; `src/lib/server/setup.ts:27-30,42-59,89-100` |
| Link "Back to the current workspace" (→ `/`) | `hasWorkspace` | `:200` |

### 4.11 Dialogs

None (no `window.confirm`, no modal).

## 5. States

| State (mock) | What the user sees | Source |
|---|---|---|
| `renew` — first run (default when no valid recent workspace) | name card, mode cards (Renew selected), folder picker "Use as legacy" | `SetupWizard.tsx:71,113-128,168` |
| `renew-picked` | source card with project name and workspace folder; **Create workspace and analyze** | `:170-197` |
| `evolve-picked` | "Codebase" card, project name only, evolve note, **Add LREP and analyze** | `:174,185,192,194` |
| `create-error` | as renew-picked + red alert under the cards | `:102,199` |
| `picker-empty` | folder picker with "No sub-folders here." | `FolderPicker.tsx:67` |
| `open` (default when a valid recent workspace exists) | Recent workspaces (Open / Not found), picker "Open", "Back to the current workspace" when one is open | `SetupWizard.tsx:71,130-147,200` |
| `join` | shared-repository card with two fields and **Join** | `:149-159` |
| `join-legacy-missing` | warning status box with the expected legacy path | `:160-164` |
| `analyzing` | progress steps, step 2 running, log lines, Open dashboard / Full log | `:23-66` |
| `analyzed` | step 2 done, **Confirm menu groups** shown | `:41,61` |
| `analyze-failed` | step 2 error icon, red error text | `:34,44,58` |
| `env-locked` | header + the fixed-workspace card only | `:106-108` |
| Busy (not a separate mock state) | busy labels "Creating…", "Cloning and setting up…"; buttons disabled | `:159,194`; `FolderPicker.tsx:42,45` |
| Loading | **none designed**: server render, no `loading.tsx` outside `(app)` (§3); the picker list sets `aria-busy` while it loads | `FolderPicker.tsx:66` |
| Page error | **none designed**: Next.js built-in error page (§3, §9) | — |

## 6. API operations

| Method path | Contract `file#operationId` | Trigger (component:line) | Matches x-screen? |
|---|---|---|---|
| GET `/api/fs?path=…` | `platform.json#fsList` | `FolderPicker.tsx:23` (mount `:32`, navigate `:26`) via `SetupWizard.tsx:145,168` | yes |
| GET `/api/setup/suggest?source=…` | `starting.json#setupSuggest` | `SetupWizard.tsx:90` | yes |
| POST `/api/setup/create` | `starting.json#setupCreate` | `SetupWizard.tsx:101` | yes |
| GET `/api/runs/{id}?after=n` | `agents-runs.json#runGet` | `SetupWizard.tsx:31` (AnalyzeProgress, every 800 ms) | yes (`src/app/setup/page.tsx:22 → SetupWizard.tsx:31`) |
| POST `/api/setup/open` | `starting.json#setupOpen` | `SetupWizard.tsx:95` | yes |
| POST `/api/settings` | `platform.json#settingsUpdate` | `SetupWizard.tsx:95` (`{userName}` after open) | yes |
| POST `/api/setup/join` | `starting.json#setupJoin` | `SetupWizard.tsx:83` | yes |

- **Load call for the first view (rebuild)**: GET `/api/views/setup` → `renewal-views.json#viewsSetup` (renewal-only, AMB-010) gives every `SetupWizard` prop: `recent` with `valid`, `hasWorkspace`, `envLocked` and `defaultName` (the one resolved name string, ADR-002). It needs no workspace. GET `/api/settings` (`platform.json#settingsGet`) is no longer needed for the first view; it still gives `settings.recent` (path, name, openedAt), `settings.userName`, `settings.workspace` and `env.workspace` but not validity or the full name chain (§9 Q-SCREEN-FIRST-RUN-SETUP-1, -2). Its `x-screen` does not name this page (Q-SCREEN-FIRST-RUN-SETUP-3).
- No later routes are called. `setup/forget` is not called here (only by the later Projects screen, legacy-analysis §9.5 "Later screen calling MVP routes").
- **No shell-owned calls**: the page has no shell, so `GET /api/activity`, `GET /api/runs?finished=` and the HealthList POSTs are **not** made on this page (`src/app/(app)/layout.tsx:29-30` is not in the tree).

## 7. Rebuild notes (React 19 + Vite + Spring Boot; what the user sees stays the same)

1. **Outside the shell.** The SPA router needs a top-level `/setup` route that does not render the app shell (no Sidebar/TopBar/AutoRefresh/RunNotices), with its own `<main id="main">` on the canvas background, as `setup/page.tsx:16` does.
2. **The `(app)` layout's `redirect('/setup')`** (`src/app/(app)/layout.tsx:16-17`) → a route guard on the shell: when the shell's dashboard load says there is no workspace (and not demo mode), navigate to `/setup` with history *replace*. The shell's dashboard load is `viewsDashboard` (`GET /api/views/dashboard`, renewal-only, AMB-010, answers **Q-SCREEN-STATUS-REPORT-1**): a 409 `NoWorkspace` from it means "no dashboard" → redirect here. In demo mode it answers 200 without a workspace, so there is no redirect.
3. **Server data → load call.** `viewsSetup` (`GET /api/views/setup`, renewal-only, AMB-010) on route entry returns (a) `recent[].valid` (`setup/page.tsx:14`) and `hasWorkspace` (`:22`, `workspacePath()` checks the folder still holds `.lrep/project.json`; `settings.workspace` alone can be stale) → Q-SCREEN-FIRST-RUN-SETUP-1; (b) `defaultName`, the resolved string of the chain `LREP_USER` → `settings.userName` → `git config user.name` → `''` (`:22`; `who.ts:4-6`), without saying which source gave it (ADR-002) → Q-SCREEN-FIRST-RUN-SETUP-2; and `envLocked`. The initial mode (`SetupWizard.tsx:71`) depends on (a).
4. **`router.push('/')` + `router.refresh()`** after open (`SetupWizard.tsx:95`) and **`router.push('/start-here')` + refresh** after join (`:83`) → client navigation, then the shell re-runs its load calls (it was never mounted on `/setup`, so a fresh mount is enough). `/` keeps redirecting to `/start-here` (`src/app/(app)/page.tsx:4`).
5. **`<Link prefetch={false}>`** in the progress view (`SetupWizard.tsx:60-63`) → plain router links; an SPA does not prefetch server views, so the "stale view" reason for `prefetch={false}` disappears; nothing to copy.
6. **force-dynamic** (`setup/page.tsx:8`) → `Cache-Control: no-store` on `viewsSetup`; the client already uses `cache: 'no-store'` (`src/lib/client-api.ts:9`).
7. **No loading/error boundary in the legacy** → the SPA must render something while `viewsSetup` loads and if it fails. Keeping "what the user sees" means no skeleton (the legacy shows the page only when the server render ends). Proposal pending Q-SCREEN-FIRST-RUN-SETUP-4.
8. **Polling** (800 ms, `SetupWizard.tsx:36`) stays client-side; stop on unmount (`:39`).
9. **Paths**: the picker builds breadcrumbs by splitting on `/` (`FolderPicker.tsx:37`), and the server splits `LREP_FS_ROOTS` on `:`; Windows behaviour is **Q-W2-WINPATH**.

## 8. Accessibility and responsive

- One H1 ("Set up LREP", `setup/page.tsx:19`) in every state; card headings are H2 (`SetupWizard.tsx:134,151`).
- **No skip link** in the legacy here (the shell's skip link is in `(app)/layout.tsx:23`). With no navigation before `<main>`, WCAG 2.4.1 is met by the `main` landmark; the mock adds none.
- Every input has an accessible name: "Your name" (`<label for>`, `:114`), Project name / Workspace folder / Address / New folder (wrapping labels, `:153,156,181,186`), picker path (`aria-label`, `FolderPicker.tsx:43`).
- **Fixes in the rebuild (no visual change)**:
  - The mode cards use `role="radio"` on buttons but have no arrow-key handling or roving `tabindex` (`SetupWizard.tsx:120-127`), so each card is a separate Tab stop and arrows do nothing (ARIA radio group pattern, WCAG 2.1.1/4.1.2). Add arrow keys and a roving tabindex. Selection is shown by ring and border width as well as colour (`:123`).
  - The picker's path input and the breadcrumb nav have the **same** accessible name "Folder path" (`FolderPicker.tsx:43,47`). Name the nav "Folder breadcrumb" (screen-reader text only). The mock does this.
  - The progress step icons and the running dot are `aria-hidden` (`SetupWizard.tsx:52`; `src/components/ui/StatusDot.tsx:9`), so the step state is not announced. Add sr-only state words ("done", "running", "failed", "waiting") and `aria-live="polite"` on the step list. The mock adds the sr-only words.
- Errors use `role="alert"` (`SetupWizard.tsx:58,199`; `FolderPicker.tsx:55`); the joined notice `role="status"` (`:161`).
- Contrast: tokens only. The step-2 error text uses `text-danger` (`:58`), which the token note lists as ≥ 4.5:1 on surface.
- **1280**: container `max-w-4xl` (896 px); mode cards in 2 columns (4 only from 1536 px, `xl`). **768**: 2 columns; the picked-folder fields in 2 columns (`md:grid-cols-2`, `:180`). **375**: one column everywhere. The recent row keeps name/path truncated with the Open button at the right (`:137-139`); the picker's current-folder row truncates the name; the path form keeps Up / input / Go on one line (`min-w-0 flex-1` input, `FolderPicker.tsx:44`). In the mock, the picker's current-folder select button gets `shrink-0` so it never squeezes below its label (legacy relies on the default; no visual change at 1280/768).

## 9. Gaps and open questions

- **Q-SCREEN-FIRST-RUN-SETUP-1 (new) — no read operation for workspace validity.** The page marks each recent workspace valid or **Not found** with `isWorkspace(path)` (`setup/page.tsx:14`; `config.ts:15`), chooses the first mode from it (`SetupWizard.tsx:71`), and shows "Back to the current workspace" when `workspacePath()` resolves to a real workspace (`setup/page.tsx:22`; `config.ts:22-27`). `settingsGet` returns the recent list and `settings.workspace` without either check, and the `RecentWorkspace` schema has no `valid`. Options as in Q-SCREEN-LOAD: (A) a renewal-only read operation for the Setup view; (B) add `valid` / an effective-workspace field to `settingsGet` (changes the legacy JSON). — **Answered (AMB-010, 2026-12-17)**: `viewsSetup` (`GET /api/views/setup`) in `design/contracts/renewal-views.json`.
- **Q-SCREEN-FIRST-RUN-SETUP-2 (new) — no read operation for the default name.** The name field is prefilled with `LREP_USER || settings.userName || git user.name` (`setup/page.tsx:22`; `who.ts:4-6`). `settingsGet` returns `settings.userName` and only a boolean `env.userName`, never the `LREP_USER` value or the git name. The name is limited team-identity PII (ADR-002, AMB-008), so the answer should keep it on 127.0.0.1 and out of logs. Same options as -1. — **Answered (AMB-010, 2026-12-17)**: `viewsSetup` (`GET /api/views/setup`) in `design/contracts/renewal-views.json`.
- **Q-SCREEN-FIRST-RUN-SETUP-3 (new, minor) — `x-screen` of `settingsGet` misses this page.** It lists only `settings/page.tsx:22` and `start-here/page.tsx:96` as server-rendered readers; `setup/page.tsx:13` also reads the settings. Add it at the next contract revision (belongs with Q-SCREEN-XSCREEN).
- **Q-SCREEN-FIRST-RUN-SETUP-4 (new, not blocking) — no loading or error design outside the shell.** `src/app/` has no root `loading.tsx`, `error.tsx` or `global-error.tsx`, so `/setup` has no designed loading view and a render error shows the Next.js built-in error page (§3). The SPA has to show something during and after a failed `settingsGet`. Options: (A) reuse the `(app)/error.tsx` look ("This page couldn't load" + **Try again**) without the shell and no skeleton (a small, visible addition); (B) show a plain text error only. PM to choose; the mock draws neither.
- **x-open-question CR-002 (D4)** (Q-BASELINE-FILTER answered by AMB-012; the create and join operations carry CR-002 in `starting.json`): `lrep init` / `lrep analyze`, which create the workspace and copy the kit (REQ-F-SETUP-003), live in the missing `lrep/bin/`. The screen only shows the run's output lines and status, so its design does not depend on it.
- **Q-W2-WINPATH** (existing): `fs`, `setup/suggest`, `setup/create`, `setup/open`, `setup/join` use `allowedPath`; Windows roots and breadcrumbs are affected.
- **Q-SCREEN-STATUS-REPORT-1** (existing): the shell's dashboard load decides the redirect to `/setup` (§7.2). — **Answered (AMB-010, 2026-12-17)**: `viewsDashboard` (`GET /api/views/dashboard`) in `design/contracts/renewal-views.json`.
