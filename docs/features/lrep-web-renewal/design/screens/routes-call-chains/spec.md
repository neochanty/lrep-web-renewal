# Routes & call chains — screen spec

> **Slug**: `routes-call-chains` · **REQ-IDs**: REQ-F-LEGACY-001
> **URL**: `/legacy-analysis-results`
> **Status**: drafted · **Acceptance**: **accepted 2026-12-17 by the PM** — "PM confirms Yes (approval 4 + push choice)" (screens option A; planning chat; recorded by an agent from the PM's words)
> **Baseline**: Worklyn reference `lrep-web` commit `5e92767`, SHA-256 `64e9c36b31844f5e7b7fc6ec41bc0cdba0fd9f7a92754c4134920e525242d3c8` (CR-001). Cites `file:line` only (AMB-009). All paths are relative to the reference root.
> **Mock**: [mock.html](mock.html) (states: loaded, scan, empty, loading, error, no-workspace)

## 1. Purpose and persona

- **Purpose**: show everything the static analysis measured in the legacy (server routes, screens, tables, unresolved links), each with `file:line`, and let a person ask the legacy analyst to explain any route. It is the evidence base for groups, Epics and contracts.
- **Personas**: developer / legacy analyst and Tech Lead (read and trace the legacy); PM (counts at a glance).

## 2. Menu position

| Item | Value | Source |
|---|---|---|
| Section | 2 Processing | `src/lib/server/workspace-adapter.ts:177` |
| Part | Understand (part label shown above Menu groups & scope) | `workspace-adapter.ts:178` |
| Label | "Routes & call chains" | `workspace-adapter.ts:180` |
| Order | 3rd item of Processing (after Menu groups & scope and 12 start questions; 2nd in evolve mode, where 12 start questions is hidden) | `workspace-adapter.ts:178-180` |
| Icon | `alt_route` | `workspace-adapter.ts:180` |
| Adornment | count of scanned routes (`s.routes`) when an older `lrep scan` summary exists; otherwise none | `workspace-adapter.ts:180` |
| href | `/legacy-analysis-results` | `src/lib/routes.ts:1-3` |

## 3. Route and data loading

- Server component, `dynamic = 'force-dynamic'` (`src/app/(app)/legacy-analysis-results/page.tsx:13`), title "Routes & Call Chains" (`:12`).
- `pageState()` (`:16`); `null` → `<NoWorkspace />` (`:17`).
- Three paths, chosen in this order:
  1. **Analyze path** — `inventoryView(p.ws)` returns data (`lrep analyze` output wins over an older scan; `:19-43`). Also `legacyArchitecture(p.ws)` (`:22`) and evolve mode (`p.st.project.mode === 'evolve'`, `:23`).
  2. **No analysis** — neither inventory nor `p.st.analysis` (`:44-55`).
  3. **Scan fallback** — the older `lrep scan` result `p.st.analysis` (`:18,56-79`); risk counts per file (`:57-58`) and Epic per route from valid jobs (`:59-60`).
- No searchParams, no redirect, no `notFound()`.

## 4. Elements

### 4.1 Analyze path (`page.tsx:24-42`)

| Element | Behaviour | Source |
|---|---|---|
| Eyebrow "Understand", H1 "Routes, screens & tables" | H1 differs from the nav label; keep it | `page.tsx:26-27` |
| Intro | "What `lrep analyze` measured in `{legacy}` (or "this codebase" in evolve) on {date en-GB}, each with file:line." + scoped sentence + "Use **Explain**…" | `page.tsx:28` |
| Metric cards (6) | Server routes, Screens, Tables, Client calls matched ("n / m"), Routes called by screens, Unresolved links; value `—` when missing; grid 2 / 3 (md) / 6 (xl) | `page.tsx:29-33` |
| Legacy architecture card | icon, H2 "Legacy architecture today" (evolve: "Architecture of the codebase today"), badge "measured · {date}", warning badge "menu groups proposed, not confirmed"; explanation; Mermaid diagram (rendered client-side, no API); facts list label / value · source | `page.tsx:34`; `src/components/inventory/LegacyArchitecture.tsx:9-26` |
| Tabs (`role="tablist"`, "What the analysis found") | Server routes · Screens · Tables · Unresolved links, each with "{shown}" or "{shown} / {total}"; selected tab is `bg-action text-text-inverse` | `src/components/inventory/InventoryExplorer.tsx:35-41` |
| Filter | search icon, sr-only label "Filter", placeholder "Filter by path, file, table or group"; filters all four tabs | `InventoryExplorer.tsx:19-27,42-46` |
| Checkbox "Show the whole legacy (not only the renewal scope)" | only when a partial scope exists; default off; rows outside scope are muted when shown | `InventoryExplorer.tsx:18,47,55` |
| Routes table | Route (id + guards), Declared at (file:line), Tables, Data (badge: read-only success / writes warning / not proven read-only neutral), Called from (group titles, max 3 + "+n"), Explain (AgentStepButton `/trace-legacy {id}`, agent `legacy-analyst`, plan, ghost, compact) | `InventoryExplorer.tsx:52-64` |
| Screens table | Screen (path + guards), View file, Declared at, Server calls, Menu group | `InventoryExplorer.tsx:65-76` |
| Tables table | Table, First seen at, Routes, Used by groups, Columns the SQL names (`details` "{n} columns · {w} written" → nested table Column / Use / SQL / First at; or "none named") | `InventoryExplorer.tsx:77-93` |
| Unresolved table | Kind (warning badge), Where, What could not be resolved | `InventoryExplorer.tsx:94-101` |
| Row cap | first 300 rows; "Showing the first 300 of n; filter to narrow down." | `InventoryExplorer.tsx:9,104` |
| Limitations | `details` "What static analysis can't see ({n})" → list + "Read by: …" | `page.tsx:36-40` |

### 4.2 No analysis (`page.tsx:44-55`)

| Element | Behaviour | Source |
|---|---|---|
| H1 "Routes & call chains" | no eyebrow | `page.tsx:47` |
| Renew mode card | "No analysis yet. Analyze the legacy source from the Menu groups page…" + ButtonLink "Menu groups" (primary) → `/menu-groups` | `page.tsx:51` |
| Evolve mode card | "`lrep analyze` maps this codebase…" + RunCommandButton "Map the codebase" (`search`) → `POST /api/runs {kind:'command', command:'analyze'}` then `/runs/{id}` | `page.tsx:48-49`; `src/components/pages/RunCommandButton.tsx:14-19` |

### 4.3 Scan fallback (`page.tsx:61-79`)

| Element | Behaviour | Source |
|---|---|---|
| Eyebrow, H1 "Routes & call chains", intro | "Static analysis of `{legacy}` (scanned {date}, commit {7 chars})…" | `page.tsx:63-65` |
| Metric cards (6) | Routes, Controllers, SQL statements, Tables, Unused statements, Unresolved links | `page.tsx:66-70` |
| Filter | sr-only label "Filter routes", placeholder "Filter by path, class, statement or table (e.g. TB_ORDER)"; "{shown} of {all}" | `src/components/pages/RoutesExplorer.tsx:21-28` |
| Table | Route (expand button with `aria-expanded`, method badge GET info / ANY neutral / other warning, path), Handler (+ file:line), Response (view target or response kind), Tables (badges), Job (brand badge of the Epic, "{n} risk" danger badge), Actions (Explain, as above) | `RoutesExplorer.tsx:29-55` |
| Expanded call chain | ordered list: controller, each hop indented by layer with file:line and "→ tables", views; "No service/DAO calls found from this handler." | `RoutesExplorer.tsx:55-70` |
| Limitations | `details` with limitations, "Statements no route reaches: …", "JSP screens no controller returns: …" | `page.tsx:72-77` |

### 4.4 Shared widget: AgentStepButton ("Explain")

Reads `GET /api/runs?latest=1` once per page (3 s shared cache), so dozens of Explain buttons cost one request. Running → "Explain: running — open"; done before → confirm step ("Open last result" / "Run explain again" / "Cancel"); agents off → disabled + "Agent runs are off · turn them on in Settings"; start → `POST /api/runs {kind:'agent', agent:'legacy-analyst', mode:'plan', prompt:'/trace-legacy {id}'}` then `/runs/{id}` (`src/components/agents/AgentStepButton.tsx:14-19,46-80`).

## 5. States

| State | What the user sees | Source |
|---|---|---|
| Loaded (analyze) | §4.1 | `page.tsx:20-43` |
| Loaded (scan fallback) | §4.3 | `page.tsx:56-79` |
| Empty | §4.2 (renew or evolve card) | `page.tsx:44-55` |
| Filter with no match | tables render a header and no rows; tab count "0 / n" | `InventoryExplorer.tsx:38`; `RoutesExplorer.tsx:27` |
| Loading | `(app)` skeleton | `src/app/(app)/loading.tsx:4-21` |
| Error | `(app)` error boundary "This page couldn't load" + "Try again" | `src/app/(app)/error.tsx:5-14` |
| No workspace | NoWorkspace | `src/components/common/NoWorkspace.tsx:5-14` |
| Explain running / agents off / error | §4.4 | `AgentStepButton.tsx:61-79` |

## 6. API operations

| Method path | Contract file#operationId | Trigger (component:line) | matches x-screen? |
|---|---|---|---|
| GET /api/runs?latest=1 | `agents-runs.json#runsList` | `AgentStepButton.tsx:16` via `InventoryExplorer.tsx:61`, `RoutesExplorer.tsx:53` | yes — covered by "and others"; the two explorers are not named (Q-SCREEN-MENU-GROUPS-SCOPE-3) |
| POST /api/runs (agent) | `agents-runs.json#runsStart` | `AgentStepButton.tsx:50` (Explain) | yes ("pages listed under GET ?latest") |
| POST /api/runs (command analyze) | `agents-runs.json#runsStart` | `RunCommandButton.tsx:16` via `page.tsx:49` | yes (`legacy-analysis-results/page.tsx:49`) |
| GET /api/views/legacy-analysis (rebuild first view; renewal-only, no legacy route, AMB-010) | `renewal-views.json#viewsLegacyAnalysis` | page load | yes |

Shell-owned calls (`GET /api/activity`, `GET /api/runs?finished=`, the HealthList POSTs) come from the `(app)` layout and are not repeated here. The "Menu groups" button is a plain link (no API).

## 7. Rebuild notes (React 19 + Vite SPA, Spring Boot API; what the user sees does not change)

1. **Server-rendered page data → load call: `viewsLegacyAnalysis` (`GET /api/views/legacy-analysis`, renewal-only, AMB-010).** The page renders `inventoryView(p.ws)`, `legacyArchitecture(p.ws)` and the scan fallback `p.st.analysis` (+ jobs for the Job column, risks per file); the view returns all three paths with `mode` = analyze / scan / none. None of the 86 legacy operations returns them. `GET /api/files?path=.lrep/analysis/<x>.json` or `mapping/analysis/<x>.json` can download raw analysis JSON (`src/app/api/files/route.ts:7`), but that is a download (`content-disposition: attachment`), not the computed view (scoping, group titles, read-only proofs, counts). → Q-SCREEN-ROUTES-CALL-CHAINS-1.
2. **Mermaid** is loaded client-side with a dynamic `import('mermaid')` (`src/components/common/MermaidBlock.tsx:13`); keep it a lazy chunk in Vite.
3. **`router.push('/runs/{id}')`** → React Router navigation.
4. **`force-dynamic`** → the load call is `no-store`.
5. **Dates**: the page formats with `toLocaleString('en-GB')` on the server (`page.tsx:28,65`); the SPA formats in the browser with the same locale string so the text is the same.
6. **Row cap 300** stays client-side (`InventoryExplorer.tsx:9`).
7. **`(app)/loading.tsx` / `error.tsx`** → route Suspense skeleton + error boundary with the same text.

## 8. Accessibility and responsive

- One H1 per path; the architecture card heading is an H2 (`LegacyArchitecture.tsx:12`).
- Tabs: legacy uses `role="tab"` + `aria-selected` with no `aria-controls`/`tabpanel` and no arrow keys; the rebuild adds both (WCAG 4.1.2, 2.1.1) without changing the look.
- Tables: `<th scope="col">` in the rebuild (legacy omits `scope`); the scroll wrappers become focusable regions with an `aria-label`.
- The expand button in the scan table exposes `aria-expanded` (`RoutesExplorer.tsx:43`).
- Badges always carry text (read-only / writes / method), not colour alone.
- 1280: metric cards in one row of six. 768: three columns; tables scroll inside their card (`min-w-[52rem]`). 375: two metric columns; the filter goes full width (`w-full max-w-sm`); tab buttons wrap.

## 9. Gaps and open questions

- **Q-SCREEN-ROUTES-CALL-CHAINS-1** (new) — *no load operation for the Routes page.* The page is server-rendered from `inventoryView`, `legacyArchitecture` and `p.st.analysis` (`page.tsx:18-22`). No contract operation returns this view; `GET /api/files` serves only raw JSON downloads. Options: (A) add an MVP read operation (e.g. `GET /api/inventory`) as a deliberate addition listed in parity; (B) render this page as a Spring server view. Same family as Q-SCREEN-MENU-GROUPS-SCOPE-1. — **Answered (AMB-010, 2026-12-17)**: `viewsLegacyAnalysis` (`GET /api/views/legacy-analysis`) in `design/contracts/renewal-views.json`.
- **Q-SCREEN-MENU-GROUPS-SCOPE-3** (shared, minor) — `runsList` x-screen does not name `InventoryExplorer.tsx:61` / `RoutesExplorer.tsx:53`; the operation matches.
