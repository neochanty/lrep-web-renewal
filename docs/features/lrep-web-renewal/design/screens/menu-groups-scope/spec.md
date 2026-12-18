# Menu groups & scope — screen spec

> **Slug**: `menu-groups-scope` · **REQ-IDs**: REQ-F-GROUP-001, REQ-F-SCOPE-001
> **URL**: `/menu-groups` (detail: `/menu-groups/{id}`, the measurement document)
> **Status**: drafted · **Acceptance**: **accepted 2026-12-17 by the PM** — "PM confirms Yes (approval 4 + push choice)" (screens option A; planning chat; recorded by an agent from the PM's words)
> **Baseline**: Worklyn reference `lrep-web` commit `5e92767`, SHA-256 `64e9c36b31844f5e7b7fc6ec41bc0cdba0fd9f7a92754c4134920e525242d3c8` (CR-001). Cites `file:line` only (AMB-009). All paths are relative to the reference root.
> **Mock**: [mock.html](mock.html) (states: loaded, empty, loading, error, no-workspace, preview, detail)

> **Hidden in MVP (AMB-011)** — the **Live screen** tab of the legacy screen preview dialog (ScreenPreview, `src/components/pages/ScreenPreview.tsx:86,105-118`) is **not rendered** in the MVP. It is the only part of this screen that reads and writes the later route `/api/preview` (`GET` at `ScreenPreview.tsx:58,62`; `POST` at `:68`). The MVP does not call `/api/preview` at all, and the dialog never switches to that tab on open (`:58`). The Screen, Source code and Actions tabs are unchanged. **Returns** with the later Preview service, when `GET`/`POST /api/preview` (REQ-F-LATER-003) are built in a later release; the route stays later and the MVP stays at 65 route files. Decision: PM, AMB-011 ([questions-log](../../../../../requirements/questions-log.md)). Note: the PM's quote names the Compare popup (`ComparePopup.tsx:90-91,98`) for this screen; in the baseline the Compare popup sits only on the Epic detail (`JobWorkbench.tsx:110`), and the `/api/preview` caller on this screen is the Live screen tab, so that is the control hidden here.

## 1. Purpose and persona

- **Purpose**: turn the analysis of the legacy into the renewal's unit of work. `lrep analyze` proposes menu groups (one group = one Epic, one branch, one sprint; `src/app/(app)/menu-groups/page.tsx:50`). People confirm, rename, split, merge or move screens, and choose which groups this renewal covers. The page also shows how far each group in scope has got.
- **Personas**:
  - **Tech Lead / Team Lead**: confirms the groups (step 1; `src/components/pages/GroupEditor.tsx:14-16,96`).
  - **PM**: chooses the renewal scope (step 2; `GroupEditor.tsx:97`, `src/components/pages/ScopePicker.tsx:16-19,131`). G1 signs it (`ScopePicker.tsx:60`).
  - **Developer / analyst**: previews a legacy screen, its source and its actions (`src/components/pages/ScreenPreview.tsx:41-44`).

## 2. Menu position

| Item | Value | Source |
|---|---|---|
| Section | 2 Processing (`id: 'processing'`, n 2) | `src/lib/server/workspace-adapter.ts:177` |
| Part | "Understand · d/t" (part label with the done/total steps of the part) | `workspace-adapter.ts:160-163,178` |
| Label | "Menu groups & scope" | `workspace-adapter.ts:178` |
| Order | 1st item of Processing (7th nav item overall, after Overview ×3 and Starting ×3) | `workspace-adapter.ts:167-178` |
| Icon | `account_tree` | `workspace-adapter.ts:178` |
| Adornment | dot: success when the groups are confirmed, warning when only proposed, none before analysis | `workspace-adapter.ts:178` |
| href | `/menu-groups` (`hrefFor` maps every slug except `project-dashboard` to `/<slug>`) | `src/lib/routes.ts:1-3` |

## 3. Route and data loading

- `/menu-groups`: server component, `dynamic = 'force-dynamic'` (`page.tsx:18`), title "Menu Groups" (`page.tsx:17`).
  - `pageState()` (`page.tsx:21`); `null` → `<NoWorkspace />` (`page.tsx:22`).
  - `loadMapAnalysis(p.ws)` (`page.tsx:23`). No `groups` → the "No analysis yet" card (`page.tsx:24-35`).
  - Builds `screens` (path → component, first guard, store count, API-call count, menu item; `page.tsx:38-39`), the proposed groups (`page.tsx:40`) and the editor's initial groups (confirmed ones when confirmed, `page.tsx:41-43`), and the top 10 frameworks (excluding declared-only, build and test; `page.tsx:44`).
  - When confirmed: `scopePage(p.ws)` → ScopePicker (`page.tsx:62-65`); `groupStatus(p.ws)` + `liveWork(p.ws)` → Work by group (`page.tsx:66-78`).
  - No searchParams, no redirect.
- `/menu-groups/{id}`: server component, `force-dynamic` (`src/app/(app)/menu-groups/[id]/page.tsx:12`), title "Measurement" (`:11`). `notFound()` when there is no workspace or `id` does not match `^[a-z0-9-]{1,41}$` (`:17`), or when `mapping/analysis/measure/{id}.md` is missing (`:18-19`). Reads the file with `readFileSync` (`:23`).
- The `(app)` layout redirects to `/setup` when there is no dashboard (`src/app/(app)/layout.tsx:17`).

## 4. Elements

### 4.1 Header (all paths)

| Element | Behaviour | Source |
|---|---|---|
| Eyebrow "Understand" | `text-label-sm uppercase text-text-muted` | `page.tsx:27,48` |
| H1 "Menu groups" | Note: the H1 is "Menu groups"; the nav label is "Menu groups & scope". Keep both as is. | `page.tsx:28,49` |
| Intro | "One group becomes one Epic, one branch and one sprint…" + measured date `g.at` (first 10 chars) + last two segments of the inventory root in mono | `page.tsx:50` |

### 4.2 No analysis yet (empty)

| Element | Behaviour | Source |
|---|---|---|
| Card text | "No analysis yet. `lrep analyze` reads the attached legacy source (read-only)…" | `page.tsx:29-30` |
| Button "Analyze the legacy source" (icon `search`, primary) | RunCommandButton: `POST /api/runs {kind:'command', command:'analyze'}`; label becomes "Starting…" and the button is disabled while busy; on success `router.push('/runs/{id}')`; on error an inline `role="alert"` message | `page.tsx:31`; `src/components/pages/RunCommandButton.tsx:14-19` |

### 4.3 Measurement summary card

| Element | Behaviour | Source |
|---|---|---|
| Counts | source files, screens, server routes, tables, data stores, unresolved (unresolved in `text-warning-text` when > 0) | `page.tsx:52-59` |
| Framework badges | up to 10 neutral badges, not uppercase | `page.tsx:44,60` |

### 4.4 Renewal scope (ScopePicker; only when the groups are confirmed and `scopePage` returns data)

| Element | Behaviour | Source |
|---|---|---|
| H2 "Renewal scope" + explanation | | `ScopePicker.tsx:59-60` |
| Status badge | success "Chosen by {by} on {date}" when decided and not dirty; else warning: "{n} new group(s) to decide" / "Changed, not saved" / "Not chosen yet" | `ScopePicker.tsx:62-64` |
| Button "Renew all" (compact, `done_all`) | ticks every group | `ScopePicker.tsx:68` |
| Button "Clear" (compact, `close`) | unticks every group | `ScopePicker.tsx:69` |
| Filter input "Find a group…" | sr-only label "Find a group"; filters by id + title, case-insensitive | `ScopePicker.tsx:70-72,42` |
| Totals | "{chosen} of {all} groups · {screens} screens · {decisions} open decisions" | `ScopePicker.tsx:43,73` |
| Table columns | Renew (checkbox, sr-only header; `aria-label "Renew {title}"`), Menu group (title + mono id + " · new, not decided"), Screens, Routes, Tables, Open decisions (right-aligned), Epic (link to `/business-jobs-explorer/{id}` + status), "If left on the legacy: why (optional)" (input only for unticked rows, `aria-label "Why {title} stays on the legacy"`, placeholder "e.g. not in this contract"). Unticked rows are muted. Min width 44rem, scrolls horizontally. | `ScopePicker.tsx:76-102` |
| Shared panel | When the scope is partial: debounced 250 ms `GET /api/scope?in=<ids>`; heading "Shared with the part that stays on the legacy (measured)"; "No table or legacy route found in common…" or a table (Table, Groups left on the legacy, Renewed part writes, Legacy part writes; first 30) + "… n more" + shared legacy routes (first 12) | `ScopePicker.tsx:34-38,104-123` |
| Note input | label "Note (who asked for this scope, contract or ticket)", maxLength 500 | `ScopePicker.tsx:125-129` |
| Button "Save renewal scope (PM)" (primary, `how_to_reg`) | disabled when busy, nothing chosen or not dirty; "Saving…"; `POST /api/scope {inScope, reasons, note}`; success `role="status"` "Created JOB-… · raised … for the owners…" or "Saved", then `router.refresh()`; error `role="alert"` (+ link to Settings when the message mentions the name) | `ScopePicker.tsx:45-53,130-135` |
| Hint | "Choose at least one group." when none chosen | `ScopePicker.tsx:132` |

### 4.5 Work by group (GroupWorkTable; only when confirmed and `groupStatus` has groups)

| Element | Behaviour | Source |
|---|---|---|
| H2 "Work by group" + intro | | `page.tsx:73-74` |
| AutoRefresh | `router.refresh()` every 5 s while any live work exists | `page.tsx:72`; `src/components/common/AutoRefresh.tsx:7-13` |
| Columns | #, Group (title + id), Epic (link + status + "{n} open decision(s)" link to `/unknowns-and-decisions`), Spec, Screens, Contract, Build (StageBadge links to the Epic, `/screens?group=`, `/contracts/{id}`, `/build?group=`), Legacy → new (link to `/coverage?group=`; functions + spec/API/screens/parity counts), Now (LiveChips) | `src/components/activity/GroupWorkTable.tsx:17-49` |
| Stage badge | tones: not-started/no-epic/n-a neutral, partial info, review warning, changes danger, done success; working → solid info "{text}…" | `src/components/activity/StageBadge.tsx:5-9` |
| Footnote | "Order: {basis}. Each status is read from the record that decides it…" | `GroupWorkTable.tsx:50` |

### 4.6 Groups and their screens (GroupEditor)

| Element | Behaviour | Source |
|---|---|---|
| H2 "Groups and their screens" + intro | | `page.tsx:79-80` |
| Confirm badge | success "Confirmed by {by} on {date}" / warning "Changed, not confirmed yet" / "Proposed by lrep analyze, not confirmed" | `GroupEditor.tsx:89-91` |
| Count badge | "Renew {n} of {total} screens · {left} stay on the legacy" (info when some are left out) | `GroupEditor.tsx:92` |
| Button "Add group" (`edit_note`) | adds "New group {n}" with id `new-group-{n}` | `GroupEditor.tsx:44-48,93` |
| Buttons "Renew all" / "Renew none" | tick or untick every screen | `GroupEditor.tsx:61,94-95` |
| Button "1. Confirm the groups" / "1. Groups confirmed" (`check_circle`) | primary when a regroup is pending; disabled when busy, nothing to confirm or any title empty; title "Tech Lead or Team Lead"; client error "Tick at least one screen to renew."; `POST /api/groups/confirm {groups}`; success "{n} groups confirmed. Next: the PM saves the renewal scope (step 2)." then refresh | `GroupEditor.tsx:64-73,96` |
| Button "2. Save the renewal scope" / "2. Scope saved" | primary when groups are confirmed and the scope changed; disabled until step 1 is done (title "Confirm the groups first", else "PM"); `POST /api/scope {inScope, reasons}`; success "Renewal scope saved: {n} of {m} groups renewed." | `GroupEditor.tsx:74-84,97` |
| Help text | "Tick what this renewal covers…" | `GroupEditor.tsx:99` |
| Reason input | shown when screens are left out; label "Why these stay on the legacy (optional)", maxLength 300 | `GroupEditor.tsx:100-106` |
| Messages | error `role="alert"`, success `role="status"` | `GroupEditor.tsx:107-108` |
| Group card (one per group, `section aria-label={title}`) | "Renew" checkbox (indeterminate when partly ticked; disabled when empty); group name input (sr-only label "Group name"); "{n} screens"; badge "Stays on the legacy"; "Split by menu entry ({n})" button (`alt_route`) when the group spans >1 menu item; link "Measurement document" → `/menu-groups/{proposedFrom}` | `GroupEditor.tsx:110-131` |
| Empty group | "Empty. Move screens here with the selector on any screen; empty groups are dropped on confirm." | `GroupEditor.tsx:132` |
| Screens table (scroll region, `aria-label "Screens in {title}"`, `tabIndex 0`) | columns Renew (checkbox, `aria-label "Renew {path}"`), Path (mono), Component (button with `visibility` icon → opens ScreenPreview), Guard, Stores, API calls, Group (select, sr-only label "Group for {path}", moves the screen). Left-out rows at 60 % opacity. | `GroupEditor.tsx:133-162` |
| Button "Re-analyze" (secondary, `refresh`) | RunCommandButton `analyze` | `page.tsx:83` |

### 4.7 Dialog: legacy screen preview (ScreenPreview)

Full-screen `role="dialog" aria-modal="true" aria-label="Screen {path}"`; Escape closes (`ScreenPreview.tsx:66,73`).

| Element | Behaviour | Source |
|---|---|---|
| Header | "LEGACY" tag, H2 component name, path (mono), group badge, guard badges | `ScreenPreview.tsx:74-79` |
| "Explain with agent" (AgentStepButton, `/trace-legacy {path}`, plan, compact, secondary) | see §4.9 | `ScreenPreview.tsx:81` |
| "Close" (`close`) | closes the dialog | `ScreenPreview.tsx:82` |
| Tabs (`role="tablist"`) | MVP: Screen · Source code ({n} files) · Actions ({n}); "Declared at file:line · in this group because: …". The legacy's Live screen tab is **hidden in MVP (AMB-011)** | `ScreenPreview.tsx:85-90` |
| Error bar | `role="alert"` danger strip | `ScreenPreview.tsx:91` |
| Tab Screen | info strip (drawn from file + includes, "Values the server fills in show as …", or the reason it cannot be drawn / "Drawing the screen…"); "Reload"; sandboxed iframe `GET /api/legacy/render?path=` (`sandbox=""`, no referrer) | `ScreenPreview.tsx:93-103` |
| Tab Live screen — **Hidden in MVP (AMB-011)**: not rendered; returns with the later `/api/preview` | Legacy behaviour, kept for the later release: "Legacy app address" input (placeholder `http://localhost:8080`) + "Save" (`POST /api/preview {legacyUrl}`, **later route**); reachable / not reachable dot; "Reload"; "Open in new tab"; hint when no address; warning when not answering; iframe of the legacy app | `ScreenPreview.tsx:105-118` |
| Tab Source code | file list nav ("Files of this screen"), "Opens screens" list, code viewer with line numbers (`GET /api/legacy/file?file=`), "Loading {file}…", error text, "Showing the first n of m lines." | `ScreenPreview.tsx:16-39,120-132` |
| Tab Actions | "This screen calls no server action…" when none; nav of actions (tables count, read-only); detail strip (read-only badge, DB ops, declared in, tables, SQL buttons, guards, "Called at" buttons that jump to the Source tab line); code viewer of the action or SQL with "Back to the action" | `ScreenPreview.tsx:134-161` |

### 4.8 Detail: measurement document `/menu-groups/{id}`

| Element | Behaviour | Source |
|---|---|---|
| Breadcrumb nav | link "Menu groups" → `/menu-groups`, chevron, id in mono | `[id]/page.tsx:22` |
| Article card | the markdown file rendered by `Markdown` | `[id]/page.tsx:23` |
| Footer | "mapping/analysis/measure/{id}.md · generated by lrep analyze, read-only for agents" | `[id]/page.tsx:24` |

### 4.9 Shared widget: AgentStepButton (in ScreenPreview)

On mount it reads `GET /api/runs?latest=1` (shared 3 s cache). States: running → "{label}: running — open"; succeeded → first click asks to confirm ("Open last result" / "Run … again" / "Cancel"); agents off → disabled + "Agent runs are off · turn them on in Settings"; error `role="alert"` with "Try anyway" on a usage-limit error. Start: `POST /api/runs {kind:'agent', agent, mode, prompt, ignoreLimit?}` then `router.push('/runs/{id}')` (`src/components/agents/AgentStepButton.tsx:14-19,46-80`).

## 5. States

| State | What the user sees | Source |
|---|---|---|
| Loaded (proposed) | header, summary, editor with warning badge "Proposed by lrep analyze, not confirmed"; no scope or work table | `page.tsx:47-84`, `GroupEditor.tsx:91` |
| Loaded (confirmed) | + Renewal scope card and Work by group table | `page.tsx:62-78` |
| Empty | "No analysis yet" card + "Analyze the legacy source" | `page.tsx:24-35` |
| Loading | the `(app)` loading skeleton (`aria-busy`) while the server renders | `src/app/(app)/loading.tsx:4-21` |
| Error | `(app)` error boundary: "This page couldn't load" + "Try again" | `src/app/(app)/error.tsx:5-14` |
| No workspace | NoWorkspace: "No workspace is open" + "Open Setup" | `src/components/common/NoWorkspace.tsx:5-14` |
| Busy | buttons disabled; "Starting…", "Saving…" | `RunCommandButton.tsx:18`, `ScopePicker.tsx:131` |
| Running | Work by group refreshes every 5 s; StageBadge solid info | `page.tsx:72`, `StageBadge.tsx:8` |
| Preview dialog | §4.7 | `GroupEditor.tsx:166` |
| Detail not found | `(app)` not-found: "Page not found" + "Back to dashboard" | `[id]/page.tsx:17,19`; `src/app/(app)/not-found.tsx:3-10` |

## 6. API operations

| Method path | Contract file#operationId | Trigger (component:line) | matches x-screen? |
|---|---|---|---|
| POST /api/runs | `agents-runs.json#runsStart` | `RunCommandButton.tsx:16` (page.tsx:31, :83); `AgentStepButton.tsx:50` (ScreenPreview.tsx:81) | yes (RunCommandButton lists `menu-groups/page.tsx:31,83`; AgentStepButton "pages listed under GET ?latest") |
| GET /api/runs?latest=1 | `agents-runs.json#runsList` | `AgentStepButton.tsx:16` (ScreenPreview.tsx:81) | yes — covered by "and others"; ScreenPreview is not named (see Q-SCREEN-MENU-GROUPS-SCOPE-3) |
| GET /api/scope?in= | `understand.json#scopePreview` | `ScopePicker.tsx:36` | yes |
| POST /api/scope | `understand.json#scopeChoose` | `ScopePicker.tsx:49`; `GroupEditor.tsx:80` | yes |
| POST /api/groups/confirm | `understand.json#groupsConfirm` | `GroupEditor.tsx:68` | yes |
| GET /api/legacy/screen?path= | `understand.json#legacyScreen` | `ScreenPreview.tsx:61` | yes |
| GET /api/legacy/render?info=1&path= | `understand.json#legacyRender` | `ScreenPreview.tsx:63` | yes |
| GET /api/legacy/render?path= (iframe) | `understand.json#legacyRender` | `ScreenPreview.tsx:101` | yes |
| GET /api/legacy/asset (from the rendered HTML) | `understand.json#legacyAsset` | indirect, via the render iframe | yes ("none in baseline… shown in ScreenPreview.tsx:101") |
| GET /api/legacy/file?file= | `understand.json#legacyFile` | `ScreenPreview.tsx:22` | yes |
| GET /api/preview | **none — later route; not called in the MVP (AMB-011)** | `ScreenPreview.tsx:58` | n/a — hidden in MVP (AMB-011) |
| POST /api/preview | **none — later route; not called in the MVP (AMB-011)** | `ScreenPreview.tsx:68` | n/a — hidden in MVP (AMB-011) |

Shell-owned calls (`GET /api/activity`, `GET /api/runs?finished=`, the HealthList POSTs) come from the `(app)` layout and are not repeated here.

The detail page `/menu-groups/{id}` makes no API call in the legacy (server `readFileSync`).

First-view load calls in the rebuild (renewal-only, no legacy route; AMB-010, `design/contracts/renewal-views.json`):

| Method path | Contract file#operationId | Trigger | matches x-screen? |
|---|---|---|---|
| GET /api/views/menu-groups | `renewal-views.json#viewsMenuGroups` | page load of `/menu-groups`; again after `router.refresh()` and every 5 s while live work exists | yes |
| GET /api/views/menu-groups/{id}/measure | `renewal-views.json#viewsMenuGroupMeasure` | page load of `/menu-groups/{id}` | yes |

## 7. Rebuild notes (React 19 + Vite SPA, Spring Boot API; what the user sees does not change)

1. **Server-rendered page data → load call: `viewsMenuGroups` (`GET /api/views/menu-groups`, renewal-only, AMB-010).** The page renders `loadMapAnalysis` (groups, inventory counts, profile frameworks, confirmed groups, scope), `scopePage` (ScopePicker rows and state), `groupStatus` + `liveWork` (Work by group); the view returns these as the page derives them. None of the 86 legacy operations returns them: `GET /api/scope` only returns the shared preview for a candidate scope; `GET /api/my-work`, `GET /api/health` do not carry them. → Q-SCREEN-MENU-GROUPS-SCOPE-1.
2. **Measurement document → load call: `viewsMenuGroupMeasure` (`GET /api/views/menu-groups/{id}/measure`, renewal-only, AMB-010).** `/menu-groups/{id}` reads `mapping/analysis/measure/{id}.md` on the server. `GET /api/files` does not allow that path (its allow-list has only `mapping/analysis/*.json`; `src/app/api/files/route.ts:7`). → Q-SCREEN-MENU-GROUPS-SCOPE-2.
3. **`router.refresh()`** after a confirm or scope save (`GroupEditor.tsx:71,82`, `ScopePicker.tsx:51`) → re-run the page load call (`viewsMenuGroups`). **AutoRefresh** (`page.tsx:72`) → poll the same load call every 5 s while live work exists.
4. **`router.push('/runs/{id}')`** → React Router navigation to the Runs detail route.
5. **`force-dynamic`** → the load call sends `Cache-Control: no-store`; the SPA never caches it.
6. **`notFound()`** on the detail page → the SPA shows the same "Page not found" view when the load call returns 404 or the id fails `^[a-z0-9-]{1,41}$` (check client-side too, same regex).
7. **`(app)/loading.tsx` / `error.tsx`** → a route-level Suspense skeleton and an error boundary with the same text.
8. **Later route `/api/preview`** (Live screen tab) → **hidden in MVP (AMB-011)**: the tab is not rendered, the dialog makes no `/api/preview` call on open (drop `loadPreview`, `ScreenPreview.tsx:58,62`) and never auto-switches to the live tab. No contract is added; the route stays later.
9. **`window` Escape listener** (`ScreenPreview.tsx:66`) → same behaviour in React; also move focus into the dialog on open and back to the Component button on close (the legacy does not; see §8).

## 8. Accessibility and responsive

- One H1 ("Menu groups"); H2 per section (Renewal scope, Work by group, Groups and their screens); group cards are labelled sections.
- Every input has a label (visible or sr-only, as in the legacy). Checkboxes carry `aria-label`s naming the group or path.
- Tables have `<th scope="col">`; wide tables sit in focusable scroll regions with an `aria-label` (as `GroupEditor.tsx:133`). The ScopePicker and GroupWorkTable wrappers get the same treatment in the rebuild (the legacy wrappers are not focusable).
- Status is never colour-only: every badge has text ("Confirmed by…", "Not chosen yet", stage labels).
- Dialog: `role="dialog"`, `aria-modal`, Escape closes; the rebuild adds focus trap + focus return (WCAG 2.4.3). Tabs use `role="tab"` + `aria-selected`; the rebuild adds `aria-controls`/`tabpanel` and arrow-key movement.
- Messages use `role="status"` / `role="alert"`.
- 1280: full layout. 768: sidebar fixed, tables scroll inside their cards. 375: sidebar is a drawer; the toolbar buttons wrap (`flex-wrap`); the scope filter and inputs drop their min widths to 100 % (the legacy `min-w-[12rem]`/`min-w-[16rem]`/`min-w-[18rem]` fit at 375 except the GroupEditor reason field, which the rebuild lets shrink to 100 %); the Source/Actions side navs of the dialog stack above the code below 768 px (legacy `w-72`/`w-80` fixed side panes).

## 9. Gaps and open questions

- **Q-MVP-CALLS-LATER** — **answered by AMB-011 (2026-12-17)**: `GET`/`POST /api/preview` from the Live screen tab (`ScreenPreview.tsx:58,68`). The tab is hidden in the MVP (see the note at the top); no contract; the route stays later.
- **Q-SCREEN-MENU-GROUPS-SCOPE-1** (new) — *no load operation for the Menu groups page.* The page is server-rendered from `loadMapAnalysis`, `scopePage`, `groupStatus` and `liveWork` (`page.tsx:23,63,68`). None of the 86 contract operations returns this data, so the SPA has no way to load the groups, inventory counts, frameworks, scope rows or work-by-group table. Options: (A) add an MVP read operation (e.g. `GET /api/menu-groups`) — a new route not in the legacy, listed in parity as a deliberate addition; (B) render the page from Spring as a server view. Needs the Architect/PM. — **Answered (AMB-010, 2026-12-17)**: `viewsMenuGroups` (`GET /api/views/menu-groups`) in `design/contracts/renewal-views.json`.
- **Q-SCREEN-MENU-GROUPS-SCOPE-2** (new) — *no load operation for the measurement document.* `/menu-groups/{id}` reads `mapping/analysis/measure/{id}.md` (`[id]/page.tsx:18-23`); `GET /api/files` does not allow this path (`src/app/api/files/route.ts:7`). Same options as -1 (new read operation, or widen the files allow-list — a deliberate difference). — **Answered (AMB-010, 2026-12-17)**: `viewsMenuGroupMeasure` (`GET /api/views/menu-groups/{id}/measure`) in `design/contracts/renewal-views.json`.
- **Q-SCREEN-MENU-GROUPS-SCOPE-3** (new, minor) — `agents-runs.json#runsList` x-screen names AgentStepButton pages "and others" but not `ScreenPreview.tsx:81` (nor `InventoryExplorer`/`RoutesExplorer`/`SecurityLeads`). The operation matches; only the x-screen list is incomplete. Proposal: add these callers at the next contract revision.
