# Setup & settings — screen spec

> **Slug**: `setup-settings` · **REQ-IDs**: REQ-F-SETUP-004, REQ-F-SETUP-005 · **URL**: `/settings`
> **Status**: drafted · **Acceptance**: **accepted 2026-12-17 by the PM** — "PM confirms Yes (approval 4 + push choice)" (screens option A; planning chat; recorded by an agent from the PM's words)
> **Baseline**: Worklyn reference `lrep-web` commit `5e92767`, SHA-256 `64e9c36b31844f5e7b7fc6ec41bc0cdba0fd9f7a92754c4134920e525242d3c8` (CR-001). Cites `file:line` only (AMB-009); no flagged or secret-looking value is copied.
> All paths are relative to the reference root. Mock: [mock.html](mock.html).

## 1. Purpose and persona

- **Purpose**: one page for the per-machine settings (name, e-mail, agent runs, Claude Code sign-in, command, budget), the workspace in use, the team's model per agent step, where builds run, and every setup check (`src/app/(app)/settings/page.tsx:20-94`).
- **Persona**: any developer on their own machine (settings are per machine, `SettingsForm.tsx:18-21`). The model table is changed by the PM, Team Lead or Tech Lead (`ModelTable.tsx:22`; role check in the route, contract `modelsUpdate`).
- Page title (browser tab): `Settings · LREP` (`settings/page.tsx:15`; template `src/app/layout.tsx:9-12`). The heading reads **Settings**; the menu label is **Setup & settings**.

## 2. Menu position

| Item | Value | Source |
|---|---|---|
| Section | **Starting** (phase 1, numbered badge `1`, stage counter `done/total`) | `src/lib/server/workspace-adapter.ts:172` |
| Part | none | — |
| Label · order | **Setup & settings** · 1st of 3 in Starting (then Team & sharing, Projects) | `workspace-adapter.ts:173-175` |
| Icon | `settings` | `workspace-adapter.ts:173` |
| Adornment | none | `workspace-adapter.ts:173` |
| Href | `/settings` (`hrefFor`, slug ≠ `project-dashboard`) | `src/lib/routes.ts:1-3` |
| Other entry points | top-bar project name links to `/settings` (`src/components/shell/TopBar.tsx:35`); every health item's `href` is `/settings` (`src/lib/server/health.ts:51-61,132,152`) | |

## 3. Route and data loading

- Server component, `dynamic = 'force-dynamic'` (`settings/page.tsx:14`). It does **not** use `pageState()`; it renders with or without a workspace (`:21-23`), and hides the workspace-only parts (`:69`, `:76`, `:83`).
- Data read on the server:
  - `workspacePath()` (`:21`), `workspaceSource()` (`:49`) — from `@/lib/server/config` (`:10`).
  - `readSettings()` (`:22`), `settingsFile()` (`:66`) — `@/lib/server/settings` (`:12`).
  - `computeHealth(ws)` when a workspace is open (`:23`).
  - `authVarsPresent()` (`:26`): names of the Claude auth variables present on this server.
  - Env locks, presence only: `LREP_USER`, `LREP_ENABLE_AGENTS === '1'`, `LREP_CLAUDE_BIN`, `LREP_RUN_BUDGET_USD` (`:27`).
  - `readModels(ws)` + `s.unavailableModels` (`:72`); `canCopy(ws)` (`:79`).
- Essentials health filter: only the checks `trust`, `tool`, `format`, `app-build` (`:18`, `:30`).
- No redirect, no `notFound()`, no searchParams. The `(app)` layout redirects to `/setup` when no dashboard can be built (`src/app/(app)/layout.tsx:16-17`).

## 4. Elements

### 4.1 Header
| Element | Behaviour | Source |
|---|---|---|
| H1 "Settings" with `settings` icon (brand tone) | static | `settings/page.tsx:34` |
| Intro "The essentials come first; everything else is under Advanced." | static | `:35` |

### 4.2 Essentials (`h2` "Essentials", `:38-39`)

**4.2.1 "You and AI agents"** (`h3`, `:41-43`) → `SettingsForm part="essentials"` (`SettingsForm.tsx:13-16`, fields `userName`, `userEmail`, `agentsEnabled`).

| Field / control | Type, limits | Lock / help text | Source |
|---|---|---|---|
| **Your name** | text, `maxLength 80`; disabled when locked | lock note "set by LREP_USER for this server" (warning text); help "Recorded on decisions, deferrals and group confirmations. Empty = your git user.name." | `SettingsForm.tsx:42-46`, lock `:11` |
| **Your e-mail** | `type=email`, `maxLength 120` | help "For your commits (Workflow → Starting → Commit identity) and signed commits." | `:47-51` |
| **Allow AI agent runs from the Agent Console** | checkbox; disabled when `LREP_ENABLE_AGENTS=1` | lock note; help about Claude Code, workspace guard and Runs | `:52-58` |
| **Save** | primary; disabled until a shown field changed (`dirty`) or while busy; label "Saving…" while busy | posts only the shown keys; on success "Saved." (`role=status`, success) then `router.refresh()`; on error the message (`role=alert`, danger) | `:29-38`, `:80-83` |

**4.2.2 Workspace card** (`h3` "Workspace", `:46-53`)

| Element | Behaviour | Source |
|---|---|---|
| Workspace path (mono) or "none open" | static | `:48` |
| When the workspace is fixed by env: "Fixed by LREP_WORKSPACE for this server. Restart without it to switch workspaces here." (warning text) | replaces the link | `:49-50` |
| Otherwise link **Switch, open or start another →** to `/setup` (secondary look) | navigation | `:51` |
| Essentials `HealthList` (only `trust`, `tool`, `format`, `app-build`) | shown when ≥ 1 of them exists | `:52`, list §4.4 |

### 4.3 Advanced (`<details>`, closed by default, `:56-91`)

- Summary row: `expand_more` icon (rotates when open), `h2` "Advanced", hint "Claude Code sign-in and budget, model per step, parallel builds, all setup checks" (`:57-61`).

**4.3.1 Claude Code** (`h3`, `:63-67`) → `SettingsForm part="advanced"` (fields `claudeAuth`, `claudeBin`, `runBudgetUsd`, `SettingsForm.tsx:15`).

| Field / control | Type | Text | Source |
|---|---|---|---|
| **Claude Code sign-in** (fieldset/legend) | radio `subscription` | "Claude subscription (claude.ai login)" + help listing the auth variable names not passed (names only) | `SettingsForm.tsx:59-64` |
| | radio `environment` | "API key or gateway from the environment" + "Passes … to Claude Code." or "No ANTHROPIC_* variables are set in this server, so this behaves like the subscription login." | `:65-68` |
| **Claude Code command** | text, mono, placeholder `claude`, `spellCheck=false`, lock `LREP_CLAUDE_BIN` | | `:71-74` |
| **Budget per agent run (USD)** | text, `inputMode=decimal`, placeholder `5`, lock `LREP_RUN_BUDGET_USD`; empty is sent as `null` | | `:75-78`, `:32` |
| **Save** | as in 4.2.1 | | `:80-83` |
| "Saved in <settings file path>" | mono, muted | | `settings/page.tsx:66` |

The two fields sit in a 2-column grid from `md` (`SettingsForm.tsx:70`).

**4.3.2 Model per agent step** (`h3`, only with a workspace, `settings/page.tsx:69-74`) → `ModelTable`.

| Element | Behaviour | Source |
|---|---|---|
| Explanation paragraph (Harness standard model per kind of work; `.lrep/models.json`; "Last changed by …" or "These are the Harness Standard's models.") | static | `ModelTable.tsx:22` |
| Unavailable-models notice (warning, `role=status`) with **Try these models again** (secondary, `refresh`) | shown when this machine marked models unavailable; posts `{clearUnavailable:true}` and replaces the view | `:23-28` |
| Table, columns **Step · Model · Effort · Why · Harness Standard** (`min-w-[40rem]` in an `overflow-x-auto` box) | one row per step | `:29-48` |
| Model select (`aria-label "Model for <step>"`): haiku, sonnet, opus, account default, exact name… | "exact name…" shows a mono text input (`aria-label "Exact model name for <step>"`) | `:38-39`, aliases `:12` |
| Badge "not available here" (warning) | when the chosen model is in the unavailable list | `:40` |
| Effort select: low, medium, high, default | | `:43` |
| Why cell: reason, basis line, badge "team setting" (info) when not the default | | `:44` |
| **Save** (primary, `save`) | disabled unless a row changed; posts `{steps: rows}`; success "Saved. New runs use it; share it with the team (Team → Share my work)." / error text | `:50-53` |

**4.3.3 Builds side by side** (`h3`, only with a workspace, `settings/page.tsx:76-81`) → `IsolateBuilds`.

| Element | Behaviour | Source |
|---|---|---|
| Explanation; adds "This workspace is not a git repository with a commit yet…" when `canCopy` is false | static | `IsolateBuilds.tsx:19` |
| Radio group (legend sr-only "Build and test runs"): **When other runs are editing (recommended)** `auto`, **Always**, **Never**, each with a hint | saves **on change** (no Save button), posts `{isolateBuilds}`; "Saved for this machine." / error | `:7-11`, `:20-33` |

**4.3.4 Setup and progress** (card, only with a workspace, `settings/page.tsx:83-89`)
- `h3` "Setup and progress · {ok} of {total} done", help text, full `HealthList` (§4.4).

### 4.4 HealthList (shared, `src/components/setup/HealthList.tsx`)

Each item: state icon with an accessible label (Done / To do / Check / Problem / Running, `:14-16`, `:41`); label (a link when `href`, `:44`); pulsing dot when running (`:45`); detail in mono muted (`:47`); one action (`:19-33`):

| Action | Button | Call | After | Source |
|---|---|---|---|---|
| `analyze` | primary "Analyze" / "Re-analyze" (warn) | `POST /api/runs` `{kind:'command',command:'analyze'}` | go to `/runs/{id}` | `:26` |
| `git-init` | secondary "Start git history" | `POST /api/setup/git-init` `{}` | refresh | `:27` |
| `update-tool` | primary "Update" | `POST /api/setup/update-tool` `{}` | refresh | `:28` |
| `trust` | primary "Trust this workspace" | `POST /api/setup/trust` `{}` | refresh | `:29` |
| `hook-install` | secondary "Install pre-push hook" | `POST /api/setup/hook-install` `{}` | refresh | `:30` |
| `href` only, not ok | link "Open →" | — | navigate | `:31` |

Busy labels: "Starting…", "Working…", "Updating…", "Installing…". Errors show under the button (`role=alert`, `:33`). Items in state `ok` show no action unless `settings` (`:24`).

### 4.5 Dialogs
None. (No `window.confirm` on this page.)

## 5. States

| State | What the user sees | Source |
|---|---|---|
| Loaded, workspace open | all sections; Advanced closed | `settings/page.tsx:31-92` |
| **No workspace** | page still renders: Workspace shows "none open", no essentials health list, Advanced shows only "Claude Code"; no model table, builds or health card. (The `(app)` layout normally redirects to `/setup` first, `layout.tsx:17`.) | `:21-23`, `:48`, `:52`, `:69`, `:76`, `:83` |
| Workspace fixed by env | warning sentence instead of the Setup link | `:49-50` |
| Field locked by env | input disabled + "set by LREP_… for this server" | `SettingsForm.tsx:11,44,54,73,77` |
| Empty roster of checks | essentials list hidden when none of the 4 ids is present | `:52` |
| Loading | route skeleton (`aria-busy`, "Loading dashboard") | `src/app/(app)/loading.tsx:4-20` |
| Error (render) | "This page couldn't load", reference digest, **Try again** | `src/app/(app)/error.tsx:5-14` |
| Saving / save error | busy label, disabled button; inline status or alert | `SettingsForm.tsx:81-82`, `ModelTable.tsx:51-52`, `IsolateBuilds.tsx:33` |
| Models unavailable | warning box + Try again | `ModelTable.tsx:23-28` |
| Health action running / failed | busy label; inline alert | `HealthList.tsx:22-33` |

## 6. API operations

| Method path | Contract `file#operationId` | Trigger (component:line) | Matches `x-screen`? |
|---|---|---|---|
| `POST /api/settings` | `platform.json#settingsUpdate` | `SettingsForm.tsx:34` (both parts); `IsolateBuilds.tsx:26` | yes (`settings/page.tsx:43,65`; `:79`) |
| `POST /api/models` | `platform.json#modelsUpdate` | `ModelTable.tsx:26` (`clearUnavailable`), `:51` (`steps`) | yes |
| `POST /api/runs` | `agents-runs.json#runsStart` | `HealthList.tsx:26` (command `analyze`) | yes (HealthList listed under `runsStart`) |
| `POST /api/setup/git-init` | `starting.json#setupGitInit` | `HealthList.tsx:27` | yes (`settings/page.tsx:52,87`) |
| `POST /api/setup/update-tool` | `starting.json#setupUpdateTool` | `HealthList.tsx:28` | yes |
| `POST /api/setup/trust` | `starting.json#setupTrust` | `HealthList.tsx:29` | yes |
| `POST /api/setup/hook-install` | `starting.json#setupHookInstall` | `HealthList.tsx:30` | yes |

Shell-owned calls (not repeated here): `GET /api/activity`, `GET /api/runs?finished=`, and the same HealthList POSTs from the top-bar status chip.

## 7. Rebuild notes (Next.js → React 19 + Vite + Spring Boot; what the user sees does not change)

- **Server-rendered data → SPA load calls**:
  - `GET /api/settings` (`platform.json#settingsGet`) → `settings` (name, e-mail, agentsEnabled, claudeBin, runBudgetUsd, claudeAuth, isolateBuilds, unavailableModels, workspace) and `env` locks incl. `env.workspace` (= `workspaceSource()==='env'`).
  - `GET /api/models` (`platform.json#modelsGet`) → model rows + `unavailable` (only with a workspace; 409 means none).
  - `GET /api/health` (`platform.json#healthGet`) → full health; the client filters the 4 essential ids (`settings/page.tsx:18,30`).
  - `viewsSettings` (`GET /api/views/settings`, renewal-only, AMB-010) returns (a) `authVars`, the `authVarsPresent()` names only (`:26`), (b) `settingsFile`, the `settingsFile()` path (`:66`), (c) `canCopy`, `canCopy(ws)` (`:79`), (d) `workspace`, the effective workspace path, and `workspaceSource` (`'env'` when fixed by `LREP_WORKSPACE`; `settings.workspace` may differ; `:21,48`). See Q-SCREEN-SETTINGS-1.
- `router.refresh()` after a save or health action (`SettingsForm.tsx:35`, `HealthList.tsx:27-30`) → re-run the load calls above.
- `router.push('/runs/{id}')` (`HealthList.tsx:26`) → client router navigation.
- `force-dynamic` (`settings/page.tsx:14`) → no caching; the client already sends `cache: 'no-store'` (`src/lib/client-api.ts`).
- `<details>` stays native (keyboard and screen-reader support built in).
- `loading.tsx` / `error.tsx` become a route-level suspense skeleton and error boundary with the same text.

## 8. Accessibility and responsive

- One `h1`; `h2` Essentials / Advanced; `h3` per block (`settings/page.tsx:34-85`). Every input has a visible `<label>`; radios use `fieldset/legend`; the model selects use `aria-label`s (`ModelTable.tsx:38,39,43`).
- Save results use `role=status` / `role=alert`; health state icons carry a text label (not colour only, `HealthList.tsx:41`).
- Disabled-by-env inputs keep the reason as visible text next to the label.
- 1280: two-column Claude Code fields; 768: same (grid from `md`); 375: one column; the model table scrolls inside its own region (`overflow-x-auto`, mock adds `tabindex=0` + `aria-label` so keyboard users can scroll it). Health actions wrap under the text at 375 in the mock (legacy puts them at the end of the row).
- Contrast: tokens only (text-muted ≥ 4.5:1, `design/tokens.json` note on `text-muted`).

## 9. Gaps and open questions

- **Q-SCREEN-SETTINGS-1 (new, proposed)** — the Settings page server-renders four values no contract operation returns: the names from `authVarsPresent()` (`settings/page.tsx:26`, shown in `SettingsForm.tsx:63,67`), the settings file path `settingsFile()` (`:66`), `canCopy(ws)` (`:79`, `IsolateBuilds.tsx:19`), and the effective workspace path when fixed by `LREP_WORKSPACE` (`:21,48`). In the SPA these need a source. Options: (A) add read-only fields to `GET /api/settings` (a deliberate addition to the legacy JSON, listed in parity), or (B) a new `GET` for page view data. No field is guessed until the PM / Architect decides. — **Answered (AMB-010, 2026-12-17)**: `viewsSettings` (`GET /api/views/settings`) in `design/contracts/renewal-views.json`.
- The `analyze` health action and the HealthList POSTs depend on `lrep/bin` (x-open-question **CR-002**, D4; Q-BASELINE-FILTER answered by AMB-012) for their output text; the screen shows only success/error.
