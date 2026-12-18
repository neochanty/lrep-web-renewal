# API contracts — screen spec

> **Slug**: `api-contracts` · **REQ-IDs**: REQ-F-CONTRACT-001
> **URL**: `/contracts` (list) and `/contracts/{group}` (one group's contract)
> **Status**: drafted · **Acceptance**: **accepted 2026-12-17 by the PM** — "PM confirms Yes (approval 4 + push choice)" (screens option A; planning chat; recorded by an agent from the PM's words)
> **Baseline**: Worklyn reference `lrep-web` commit `5e92767`, SHA-256 `64e9c36b31844f5e7b7fc6ec41bc0cdba0fd9f7a92754c4134920e525242d3c8` (CR-001). Cites `file:line` only (AMB-009). Paths are relative to the reference root.
> **Mock**: [mock.html](mock.html) (states: `loaded`, `empty`, `no-workspace`, `loading`, `error`, `detail`, `detail-edit`, `detail-not-drafted`, `out-of-scope`, `not-found`)

## 1. Purpose and persona

- **Purpose**: one agreed API per confirmed menu group, each endpoint traced to the legacy route it replaces; the architect approves it before the build. The page says so: "One agreed API per menu group, each endpoint traced to the legacy route it replaces. The architect approves it before the build." (`src/app/(app)/contracts/page.tsx:27`; doc comments `:15`, `src/components/contracts/ContractEditor.tsx:49`).
- **Persona**: the **Architect**, who reviews and approves each contract (`ContractEditor.tsx:89` "Approve as architect"); the Tech Lead / developer who drafts it with the contract-writer agent, writes the measured responses and edits the OpenAPI text (`ContractEditor.tsx:88,132,165`). Agents draft; a person approves (the review records the person's name, `ContractEditor.tsx:82`).

## 2. Menu position

| Item | Value | Source |
|---|---|---|
| Section | 2 **Processing** (stage number 2) | `src/lib/server/workspace-adapter.ts:177` |
| Part | **Design** (second item of the part that "Screen designs" opens; the part label is drawn above Screen designs) | `workspace-adapter.ts:160-163,185-186` |
| Label · order | **API contracts**, 9th item of Processing (after Screen designs, before Stack & plans) | `workspace-adapter.ts:178-191` |
| Icon | `data_object`; no adornment | `workspace-adapter.ts:186` |
| href | `/contracts` (`hrefFor` → `/<slug>`) | `src/lib/routes.ts:3` |
| Active state on detail | stays active on `/contracts/{group}` (`pathname.startsWith(href + '/')`) | `src/components/shell/Sidebar.tsx:80` |

## 3. Route and data loading

### 3.1 List — `src/app/(app)/contracts/page.tsx`
- Server component, `dynamic = 'force-dynamic'` (:12); `<title>` "API contracts · LREP" (:13; template `src/app/layout.tsx:9-12`).
- `pageState()` (:17), which may be `null`: the page then renders an **empty list** (there is no NoWorkspace branch, :19-21).
- Data: `contractList(p.ws)` (:20; `src/lib/server/contracts.ts:37-43`: per confirmed group id, title, screens, exists, endpoints, candidates, problems, reviewValid, reviewedBy, edited, waitingOn; a group whose view throws gets `problems: 1` and an `error`, `:41`), sorted by `workOrder(p.ws)` group position, then original order (:19-20; `lrep/lib/progress.mjs`); `liveWork(p.ws)` and `liveIndex(...).group` (:21-22; `src/lib/server/activity.ts:43-90`).
- No searchParams, no redirect, no API call except AgentStepButton's.

### 3.2 Detail — `src/app/(app)/contracts/[group]/page.tsx`
- Server component, `dynamic = 'force-dynamic'` (:11); title "API contract" (:12).
- No workspace → `notFound()` (:15-16), which renders `src/app/(app)/not-found.tsx`.
- Out-of-scope or undecided group → a card with `outOfScopeMessage(loadMapAnalysis(ws), group)` and "Renewal scope →" (:18-24; message `lrep/lib/workspace.mjs:267-271`).
- `contractView(p.ws, group)` (:25; `src/lib/server/contracts.ts:7-35`); any throw → `notFound()` (:25) (invalid id, groups not confirmed, unknown group: `lrep/lib/contract.mjs:131-135`).
- Renders an AgentStepButton and `ContractEditor initial={v}` (:27-32).

## 4. Elements

### 4.1 List page (`contracts/page.tsx`)

| Element | Behaviour | Source |
|---|---|---|
| Eyebrow "Design" | static | `page.tsx:25` |
| H1 "API contracts" | static | `:26` |
| Intro | text of §1 | `:27` |
| Card "Confirm the menu groups first; each confirmed group gets its contract here." + link "Menu groups →" `/menu-groups` | list is empty (groups not confirmed, or no workspace) | `:28` |
| AutoRefresh every 5 s (server refresh) | any live work in the workspace (`liveItems.length > 0`) | `:29`; `src/components/common/AutoRefresh.tsx:7-13` |
| One row per contract, in work order | — | `:30-50` |

**Row** (`:32-48`):

| Field / control | Shown when | Source |
|---|---|---|
| Card link → `/contracts/{id}` (border turns brand on hover) | always | `:33` |
| Icon `data_object` (brand) | always | `:34` |
| Title | always | `:36` |
| Mono line "{id} · n screens · n endpoints · n candidate routes" | always | `:37` |
| Badge "not drafted" (neutral) / "edited" (info) / "draft" (neutral) | by `exists` / `edited` | `:40` |
| Badge "waits on DEC-…, …" (warning) | open data decisions | `:41` |
| Badge "n untraced" (danger) | `problems > 0` (also 1 when the view failed, `contracts.ts:41`) | `:42` |
| Badge "reviewed by {name}" (success) | review valid | `:43` |
| LiveChips: running agent work on this group whose "doing" matches `/contract/i` ("Drafting the contract · 4m · Sample Lead"), linked to `/runs/{id}`; a teammate's run is dashed and links to `/team` | live work exists | `:46`; `src/components/activity/LiveChips.tsx:16-31`; doing text `activity.ts:11` |
| **AgentStepButton** prompt `/contract {id}`, label "Complete with agent" (drafted) or "Draft with agent", secondary | always | `:47`; §4.4 |

### 4.2 Detail page (`contracts/[group]/page.tsx`)

| Element | Source |
|---|---|
| **AgentStepButton** "Complete contract with agent" (primary), prompt `/contract {group}`, right-aligned above the editor | `[group]/page.tsx:28-30` |
| ContractEditor (§4.3) | `:31` |
| Out-of-scope card: message, e.g. `Menu group "Billing" (billing) is outside the renewal scope (…); it stays on the legacy. Only the PM changes the scope, on the Menu groups page.`, link "Renewal scope →" `/menu-groups#scope` | `:20-24`; `workspace.mjs:270` |

### 4.3 ContractEditor (`src/components/contracts/ContractEditor.tsx`)

Header (`:75-92`):

| Element | Behaviour | Source |
|---|---|---|
| Breadcrumb nav "API contracts › {group id}" (link back to the list) | — | `:77` |
| H1 "{group title} API" | — | `:78` |
| Mono line "{file} · n screens · n endpoints" | — | `:79` |
| Badge "not drafted yet" (neutral) / "edited by a person" (info) / "draft from the legacy" (neutral) | — | `:81` |
| Badge "reviewed by {name} on {date}" (success) or "review by {name} no longer matches the file" (warning) | a review exists | `:82` |
| Badge "version {v}" (+ " (last review)" when the review is stale) and the version reason text | a version is recorded | `:83` |
| **ChangesSince** "What changed since the review" | review exists and no longer matches | `:85`; §4.5 |
| **Regenerate from legacy** (secondary, `refresh`) / **Draft from legacy** (primary) → POST `draft`; if the file was edited by a person, the 409 message is shown in `window.confirm("…\n\nReplace the file with a fresh draft from the legacy?")` and, on OK, re-posted with `force: true` | — | `:88`, `:57-66` |
| **Approve as architect** (primary, `verified`) / **Reviewed** → POST `review`; disabled while busy, not drafted, untraced problems, uncovered requirements, no endpoints, or already reviewed | — | `:89`, `:67-71` |
| **.json** download link (ghost, `download`) → `/api/files?path={file}` | drafted | `:90` |
| Error box `role="alert"` (danger, pre-line) | API error | `:93` |

Warnings (`:95-117`):

| Block | Shown when | Source |
|---|---|---|
| Card (warning border) "Where this group's data lives is not decided yet. Until DEC-… is/are answered, legacy server routes that touch its tables stay candidates and cannot be added." (decision ids link to `/unknowns-and-decisions/{id}`) | open data decisions | `:95-100` |
| Warning line "n endpoint(s) has/have no responses yet. LREP cannot measure what a handler returns; write them from the legacy code before the Design sign-off (G2)." | drafted and unmeasured ops | `:101` |
| Card "Requirements of the spec without an endpoint (n)" + explanation (recorded vs not yet recorded) + mono list | requirement problems | `:102-110` |
| Card (danger border) "Not traceable to the legacy (n)" + mono list + "Each operation needs `x-lrep-source.route` (a legacy route) or `x-lrep-decision` (an answered decision)." | trace problems | `:111-117` |

**Endpoints of the new API** (section, `aria-labelledby`, `:119-140`):

| Field / control | Shown when | Source |
|---|---|---|
| H2 "Endpoints of the new API" | always | `:120` |
| Empty text "None yet." / "Not drafted." + "An endpoint comes from a legacy route that a screen of this group calls, or from a candidate below that a person adds once the data decision is answered." | no ops | `:121` |
| Method badge (GET, POST, PUT, PATCH, DELETE; text always shown) + path (mono) + summary | per op | `:125`; `:20-21` |
| "Legacy: {file}:{line}" or decision link or "none" (danger) · "{why}" | per op | `:127` |
| "Guards: {guard…}" or "—" | per op | `:128` |
| "Request body: name?: type …" or "—" | per op | `:129` |
| "Responses:" badge "not written yet" (warning) or "**status** description (schema)" list | per op | `:130-131` |
| **Write responses** / **Edit** (ghost, `edit`) → opens the ResponsesEditor under the op | drafted, not already editing | `:132`, `:135` |

**ResponsesEditor** (`:23-47`): note "Write what the legacy handler returns: read its code (the legacy source above), then one row per status. The JSON Schema is optional." (`:28`); per row: input `aria-label="Status"` (placeholder 200), input `aria-label="Description"`, textarea `aria-label="JSON Schema"` (optional), **Remove** (ghost, `delete`, disabled for the last row) (`:29-38`); **Add status** (ghost, `add`), **Cancel** (ghost), **Save responses** (primary, `save`) → POST `responses {method, path, rows, mtimeMs}` (`:39-44`; `:135`). A "Not measured" default row is replaced by an empty 200 row (`:24`).

**Legacy routes that touch this group's data (n)** (section, `:142-160`): "None." (`:144`); per candidate: method badge, path, "tables · file:line" (`:149-151`); **Remove** (ghost) → POST `exclude {route}` when included, else **Add to contract** (secondary, `add`; disabled with title "Waits on DEC-…" when not includable) → POST `include {route}` (`:152-154`).

**OpenAPI document** (`:162-175`): **Show / Hide the OpenAPI document** (ghost, `expand_more/less`) (`:164`); **Edit the document** (ghost, `edit`) when drafted (`:165`); read-only `pre` (max 32rem, scroll) (`:167`); editor: note "Rename operations, add error responses or paging. Keep `x-lrep-source` on every operation (or `x-lrep-decision` with an answered decision). Once you save, Regenerate asks before replacing your edits." (`:170`), textarea `aria-label="OpenAPI JSON"` (32rem) (`:171`), **Save document** (primary, `save`) → POST `save {text, mtimeMs}`, **Cancel** (`:172`).

Every POST replaces the whole view with the response (`setV`, `:59`); a stale `mtimeMs` gives 409 and its message in the error box (contract `contractUpdate` description).

### 4.4 AgentStepButton (`src/components/agents/AgentStepButton.tsx`)

| State | What is shown | Source |
|---|---|---|
| Idle | button with label; title = prompt; "Starting…" while busy | `:68-69` |
| Agents off | button disabled, title "Agent runs are off on this machine (Settings → AI agents)", note "Agent runs are off · turn them on in Settings" | `:69,71` |
| Running | "{label}: running — open" (`pending` icon) → `/runs/{id}` | `:60-61` |
| Done before | first click asks: **Open last result** (secondary, `history`), **Run {label} again** (primary), **Cancel** (ghost) + "Done {date}. Running it again starts a new agent run of the same task." | `:62-67,72` |
| Last run link | "Last run {status} {date}" or "Done {date} · open" → `/runs/{id}` | `:73-78` |
| Error `role="alert"` | message; "· Settings" link when it names Settings; "· Try anyway" when it is a usage limit (re-posts with `ignoreLimit`) | `:79` |

Starting a run posts `POST /api/runs {kind:'agent', agent:'main', mode:'edit', prompt}` and opens `/runs/{id}` (`:46-54`). The last run per prompt comes from one shared `GET /api/runs?latest=1`, cached 3 s (`:12-19`).

### 4.5 ChangesSince (`src/components/reviews/ChangesSince.tsx`)
**What changed since the review** (ghost compact, `difference`, `aria-expanded`) loads on first open (`:17-22,25`); "Loading…" (`:29`); "The approved content was not kept (it was approved before LREP kept a copy). …" (`:30`); "Nothing changed in the approved text." (`:31`); per file: path, badge added/modified/deleted (with text), diff lines with +/− and colour (`:32-41`); error `role="alert"` (`:28`).

## 5. States

| State | What the user sees | Source |
|---|---|---|
| Loaded (list) | heading, rows in work order with badges, live chips and agent buttons | `page.tsx:24-52` |
| Empty (list) | heading + "Confirm the menu groups first; …" card; no rows | `:28` |
| No workspace (list) | the same empty card (no NoWorkspace branch, `:17-21`). In practice the `(app)` layout redirects to `/setup` first when there is no workspace (`src/app/(app)/layout.tsx:16-17`) | `page.tsx:19-21,28` |
| Agent working (list) | live chip on the row, button "…: running — open", page refreshes every 5 s | `:29,46`; `AgentStepButton.tsx:60-61` |
| Loading | route-level skeleton of `(app)/loading.tsx` | `src/app/(app)/loading.tsx:4-21` |
| Error | "This page couldn't load" + Reference + **Try again** | `src/app/(app)/error.tsx:5-14` |
| Detail — drafted | header, badges, warnings when present, endpoints, candidates, OpenAPI disclosure | `ContractEditor.tsx:73-177` |
| Detail — not drafted | badge "not drafted yet", **Draft from legacy** primary, **Approve** disabled, no .json link, endpoints "Not drafted. …" | `:81,88-90,121` |
| Detail — editing | ResponsesEditor under an op, or the JSON editor; ChangesSince open | `:135,168-174`; `ChangesSince.tsx:26-43` |
| Detail — reviewed | success badge "reviewed by …", **Reviewed** disabled | `:82,89` |
| Detail — action error | red box `role="alert"` (e.g. 409 stale file) | `:93` |
| Out of scope (detail) | message card + "Renewal scope →" | `[group]/page.tsx:20-24` |
| Not found (detail) | "Page not found" + **Back to dashboard** (no workspace, invalid or unknown group, groups not confirmed) | `[group]/page.tsx:16,25`; `src/app/(app)/not-found.tsx:3-10` |

## 6. API operations

| Method path | Contract `file#operationId` | Trigger (component:line) | Matches x-screen? |
|---|---|---|---|
| POST `/api/contracts/{group}` | `design.json#contractUpdate` | `ContractEditor.tsx:59` (draft, review, include, exclude, responses, save), `:62` (draft again with `force:true`) | yes |
| GET `/api/changes?kind=contract&target={group}` | `overview.json#changesGet` | `ChangesSince.tsx:20` via `ContractEditor.tsx:85` | yes |
| GET `/api/files?path={file}` | `platform.json#filesDownload` | `ContractEditor.tsx:90` (download link) | yes |
| GET `/api/runs?latest=1` | `agents-runs.json#runsList` | `AgentStepButton.tsx:16` via `contracts/page.tsx:47` and `[group]/page.tsx:29` | yes |
| POST `/api/runs` | `agents-runs.json#runsStart` | `AgentStepButton.tsx:50` (same two pages) | yes ("rendered on the pages listed under GET ?latest") |

Load calls for the SPA (no browser call in the baseline; the legacy renders this data on the server, §7.1):

| Method path | Contract `file#operationId` | Used for | Matches x-screen? |
|---|---|---|---|
| GET `/api/contracts/{group}` | `design.json#contractGet` | first view of the detail (`contractView`); 404 with the error message for an invalid, unknown or out-of-scope group | yes ("none in baseline (server-rendered: contracts/[group]/page.tsx:25 …)") |
| GET `/api/views/contracts` | `renewal-views.json#viewsContracts` (renewal-only, AMB-010) | list rows (`contractList` + work order, `page.tsx:19-20`), including the error row (`contracts.ts:41`) | yes (Q-SCREEN-API-CONTRACTS-1) |
| GET `/api/views/contracts/{group}` | `renewal-views.json#viewsContractScope` (renewal-only, AMB-010) | detail: typed `outOfScope` + `message` for the out-of-scope card (`[group]/page.tsx:18-24`); when `outOfScope` is false, `contractGet` loads the editor and its 404 means "Page not found" | yes (Q-SCREEN-API-CONTRACTS-2) |
| GET `/api/activity` | `overview.json#activityGet` | live chips and the AutoRefresh condition: its `items` are `liveWork(ws)` (`src/app/api/activity/route.ts:13`), the same list the page indexes by group (`page.tsx:21-22`) | operation exists; x-screen names only the TopBar caller (Q-SCREEN-API-CONTRACTS-3) |

- `GET /api/activity` is already polled by the shell every 5 s (`ActivityIndicator.tsx:31,33`). The list reuses that query; it adds no second poll.
- Run links (`/runs/{id}`) and decision links are navigation.
- No later route is called from these pages.
- Shell-owned calls (not repeated): `GET /api/activity`, `GET /api/runs?finished=`, HealthList POSTs (legacy-analysis §8 conventions).

## 7. Rebuild notes (React 19 + Vite + Spring Boot; what the user sees stays the same)

1. **Server components → load calls.** The detail loads with `contractGet`. The contract list (`contractList` with `workOrder` order, `contracts/page.tsx:19-20`; `contracts.ts:37-43`) comes from `viewsContracts` (`GET /api/views/contracts`, renewal-only, AMB-010), already in work order and with the error row (`contracts.ts:41`). See Q-SCREEN-API-CONTRACTS-1.
2. **Out of scope vs not found** (`[group]/page.tsx:18-25`): the legacy shows a message card for an out-of-scope or undecided group and "Page not found" for everything else. `contractGet` returns 404 with `{error}` for both (`contract.mjs:135`). The SPA first calls `viewsContractScope` (`GET /api/views/contracts/{group}`, renewal-only, AMB-010): `outOfScope: true` → the card with `message`; `outOfScope: false` → `contractGet`, whose 404 shows the not-found view. No message text is parsed (Q-SCREEN-API-CONTRACTS-2).
3. **`notFound()`** (`[group]/page.tsx:16,25`) → the SPA's "Page not found" view on 404 or no workspace (legacy-analysis C.2.11).
4. **No `router.refresh()`** in ContractEditor: each POST returns the whole view and replaces it (`ContractEditor.tsx:59`). AgentStepButton navigates to `/runs/{id}` after starting (`AgentStepButton.tsx:45,52`) → `navigate()`.
5. **AutoRefresh** (`page.tsx:29`) → refetch interval (5 s) on the list query while `activity.items.length > 0`, the same condition.
6. **force-dynamic** → `Cache-Control: no-store` on the load calls; `(app)/loading.tsx` / `error.tsx` → route Suspense fallback and error boundary with the same text and **Try again**.
7. **`window.confirm`** for "edited by a person" (`ContractEditor.tsx:62`) keeps the same text (409 message + "Replace the file with a fresh draft from the legacy?").
8. **Method badge colours**: GET uses `bg-action-surface` (`ContractEditor.tsx:20`), which is not a token in the preset (`design/tailwind.preset.cjs`), so the legacy GET badge has no fill, only `text-action-hover`. The mock keeps that look; adding a fill would be a visible change.
9. **Download**: `ButtonLink … download` renders a plain anchor to `/api/files?path=` (`src/components/ui/Button.tsx:58-64`) — same in the SPA (no client routing).
10. **List ordering** is done on the server in the legacy (`page.tsx:19-20`). `viewsContracts` returns the rows already in work order (Q-SCREEN-API-CONTRACTS-1, AMB-010).

## 8. Accessibility and responsive

- One H1 per view: "API contracts", "{group} API", "Page not found" (`page.tsx:26`; `ContractEditor.tsx:78`; `not-found.tsx`). The out-of-scope card has no heading in the legacy (`[group]/page.tsx:20-24`); the mock adds a visually hidden H1 "API contract" (the page title) so the view keeps one H1 — no visual change.
- Breadcrumb is `<nav aria-label="Breadcrumb">` (`ContractEditor.tsx:77`); endpoints and candidates are `section` elements with `aria-labelledby` (`:119,142`).
- ResponsesEditor and JSON editor fields have `aria-label` (`:31,33,34,171`); ChangesSince has `aria-expanded` (`ChangesSince.tsx:25`).
- Status is never colour-only: method badges show the method, badges carry text ("n untraced", "reviewed by …", "not written yet"), diff lines keep their `+`/`-` prefix.
- Errors use `role="alert"` (`ContractEditor.tsx:93`; `AgentStepButton.tsx:79`; `ChangesSince.tsx:28`).
- **Fix in the rebuild (no visual change)**: the list row wraps a whole Card in a link, and the title is a plain `div` (`page.tsx:33-36`), so the list has no headings to jump between. Keep the link and its full text (an `aria-label` would hide the badges from screen readers), and give the title `role="heading" aria-level="2"`. The mock does this. The breadcrumb chevron is decorative (`aria-hidden`).
- Contrast: tokens (text-muted #5f6170 is ≥ 4.5:1 on every surface per `design/tokens.json` note).
- **1280**: list max-w-6xl; detail max-w-6xl, op details in two columns from `md` (`ContractEditor.tsx:126`). **768**: same with wrapping rows. **375**: rows wrap (`flex-wrap`); the row link has `min-w-[20rem]` (`page.tsx:33`), which fits the 327 px content box at 375 px; the inner `min-w-[14rem]` (`:35`) fits too. The op detail indent `pl-[4.5rem]` (`ContractEditor.tsx:126,135`) leaves 255 px at 375 px; the mock drops the indent below `md` (`md:pl-[4.5rem]`) so long paths and schemas do not push the page sideways. Long mono paths break (`break-all`); the `pre` blocks scroll inside themselves. Badges are `whitespace-nowrap` (`src/components/ui/Badge.tsx:21`); the longest header badge ("review by {name} no longer matches the file", `ContractEditor.tsx:82`) is wider than 343 px, so the mock lets badge text wrap below `md` (the preset has no `sm` breakpoint).

## 9. Gaps and open questions

- **Q-SCREEN-API-CONTRACTS-1 (new) — no load operation for the contract list.** The list is computed on the server: `contractList(p.ws)` sorted by `workOrder(p.ws)` (`src/app/(app)/contracts/page.tsx:19-20`; `src/lib/server/contracts.ts:37-43`). No contract operation returns it; `contractGet` returns one group only. Same options as Q-SCREEN-LOAD (A/B/C). Needs a PM/Architect answer before S4. — **Answered (AMB-010, 2026-12-17)**: `viewsContracts` (`GET /api/views/contracts`) in `design/contracts/renewal-views.json`.
- **Q-SCREEN-API-CONTRACTS-2 (new, minor) — out-of-scope card vs not found.** The legacy page tells the two cases apart before calling `contractView` (`[group]/page.tsx:18-25`; `lrep/lib/workspace.mjs:267-271`). `contractGet` answers both with 404 and a message (`lrep/lib/contract.mjs:135`), so the SPA can only tell them apart by the message text (§7.2). Options: (A) keep matching the text (no contract change); (B) add a machine-readable reason (e.g. `outOfScope: true`) to the 404 body, a renewal-only addition the parity table would list. — **Answered (AMB-010, 2026-12-17)**: `viewsContractScope` (`GET /api/views/contracts/{group}`) in `design/contracts/renewal-views.json`. It is a separate read with a typed `outOfScope` field; `contractGet`'s 404 body is unchanged.
- **Q-SCREEN-API-CONTRACTS-3 (new, minor, x-screen) — `activityGet` feeds the list's live chips.** The list shows live work per group and refreshes while any exists (`page.tsx:21-22,29,46`); in the SPA this comes from `GET /api/activity` (`src/app/api/activity/route.ts:13`). Add this screen to `activityGet`'s x-screen; the operation is correct. Belongs with Q-SCREEN-XSCREEN.
- **Q-SCREEN-LOAD** (existing): this screen adds item Q-SCREEN-API-CONTRACTS-1 to that list.
