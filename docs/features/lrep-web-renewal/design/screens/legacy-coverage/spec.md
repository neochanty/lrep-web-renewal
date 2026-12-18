# Legacy coverage — screen spec

> **CR-001 — read first.** Designed from the reference's `[slug]` rendering. Accepted by the PM on 2026-12-17 **while CR-001 is open**: it is re-checked against the newer `src/app/(app)/coverage/page.tsx` at **sprint 1 task 0**, and it goes **back to pending** if that re-check finds a difference. (CR-001 item 3; [questions-log CR-001](../../../../../requirements/questions-log.md); Q-BASELINE-FILTER; same root as **Q-SCREEN-EPICS-JOBS-2**.)

> **Slug**: `legacy-coverage` · **REQ-IDs**: REQ-F-COV-001, REQ-F-NAV-002
> **URL**: `/coverage` (also reached as `/coverage?group={id}`; the query is ignored in this baseline)
> **Status**: drafted · **Acceptance**: **accepted 2026-12-17 by the PM, conditional** — "PM confirms Yes (approval 4 + push choice)" (screens option A; planning chat; recorded by an agent from the PM's words). Condition: CR-001 open; re-checked at sprint 1 task 0; back to pending if the re-check finds a difference
> **Baseline**: Worklyn reference `lrep-web` commit `5e92767`, SHA-256 `64e9c36b31844f5e7b7fc6ec41bc0cdba0fd9f7a92754c4134920e525242d3c8` (CR-001). Cites `file:line` only (AMB-009). Paths are relative to the reference root.
> **Mock**: [mock.html](mock.html) (states: `loaded`, `function-coverage`, `loading`, `error`)

## 1. Purpose and persona

- **Purpose (requirement)**: list every legacy function of the part being renewed (actions/routes, SQL, external interfaces, client-side data, screens) and where each is accounted for, so nothing is dropped silently; G1 waits until each is specified or dropped by an answered owner decision that names it, G2 until each route is in a contract (REQ-F-COV-001; `README.md:34`; `lrep/lib/coverage.mjs:1-13`).
- **What the user sees in this baseline**: there is **no** `src/app/(app)/coverage/page.tsx`. `/coverage` is served by the generic placeholder `src/app/(app)/[slug]/page.tsx`, which shows the nav label and "This screen exists in the design demo only." (`[slug]/page.tsx:13-27`; legacy-analysis §8 "How (app)/[slug]/page.tsx serves screens"). This spec designs **that** rendering, and records the coverage data the legacy already computes elsewhere (§4.2) as context only. No coverage table is invented here.
- **Persona**: PM and Tech Lead checking whether G1/G2 can be signed (UC-001 step 10, UC-002 step 2). In this baseline they get the coverage facts from the Epic banner, the Menu groups work table, the gate preconditions and `lrep coverage` (§4.2), not from this page.

## 2. Menu position

| Item | Value | Source |
|---|---|---|
| Section | 2 **Processing** (stage number 2) | `src/lib/server/workspace-adapter.ts:177` |
| Part | **Decide & specify** (the part label sits on Owner decisions: `Decide & specify · done/total`) | `workspace-adapter.ts:160-163,182` |
| Label · order | **Legacy coverage**, 7th item of Processing (after Epics & jobs, before Screen designs). In evolve mode the label is **Function coverage** | `workspace-adapter.ts:183-185` (item at `:184`) |
| Icon | `checklist`; no adornment | `workspace-adapter.ts:184` |
| href | `/coverage` (`hrefFor` → `/<slug>`) | `src/lib/routes.ts:3` |
| Other entries (links into this URL) | Epic banner "See each function" → `/coverage?group={id}` | `src/app/(app)/business-jobs-explorer/[id]/page.tsx:38` |
| | Menu groups work table, "legacy functions" cell → `/coverage?group={id}` | `src/components/activity/GroupWorkTable.tsx:40`; rendered at `src/app/(app)/menu-groups/page.tsx:75` |
| | Gate to-do "Cover every legacy function in JOB-n" → **Open** `/coverage` | `lrep/lib/nextstep.mjs:60-61`; `src/components/design/GatesBoard.tsx:81` |

> The brief gave `workspace-adapter.ts:185`; the coverage item is at **`:184`** in this baseline (`:185` is Screen designs). This spec cites `:184`.

## 3. Route and data loading

### 3.1 `/coverage` — `src/app/(app)/[slug]/page.tsx` (28 lines)
- Server component, `dynamic = 'force-dynamic'` (:6). No `generateStaticParams`, no `revalidate`.
- `generateMetadata` (:8-11): `<title>` = nav label (**"Legacy coverage · LREP"** through the root template `src/app/layout.tsx:9-12`), or "Not found".
- Data: `getNavItem(slug)` (:15; `src/lib/data/get-dashboard.ts:52-60`) builds the **whole dashboard** (`tryGetDashboard()` → `loadWorkspaceDashboard(ws)`, `get-dashboard.ts:19-29`) only to find `{ section, item }` for the slug in `d.nav` (:55-58).
- `found` is null → `notFound()` (:16). For `/coverage` this is unreachable: the slug is always in the nav (`workspace-adapter.ts:184`), and with no workspace the `(app)` layout redirects to `/setup` first (`src/app/(app)/layout.tsx:16-17`).
- **No API calls. No searchParams** (`?group=` is ignored). No coverage data is loaded.
- Static folders (`/status`, `/team`, …) win over `[slug]` in Next.js routing, so `[slug]` serves only `coverage`, `build` (later) and a typed `/project-dashboard` (legacy-analysis §8).

## 4. Elements

### 4.1 Placeholder (what the user sees)

| Element | Behaviour | Source |
|---|---|---|
| Eyebrow = section label "**Processing**" | `section.label` from the nav | `[slug]/page.tsx:20`; `workspace-adapter.ts:177` |
| H1 = icon `checklist` (xl 24 px, brand tone) + "**Legacy coverage**" ("Function coverage" in evolve mode) | `item.icon`, `item.label` | `[slug]/page.tsx:21`; `src/components/ui/Icon.tsx:7` |
| Card (lg padding, max-w-2xl, mt-xl) | border-only surface | `[slug]/page.tsx:22`; `src/components/ui/Card.tsx:4-9` |
| Text "This screen exists in the design demo only." | static | `[slug]/page.tsx:23` |
| Button link **Back to dashboard** (secondary, icon `arrow_back`) | link to `/`, which redirects to `/start-here` | `[slug]/page.tsx:24`; `src/app/(app)/page.tsx:4` (`redirect('/start-here')`) |

There are no fields, filters, columns, dialogs or empty state on this page in the baseline.

### 4.2 Context only — coverage data the legacy already computes (not drawn on this page)

None of this is rendered by `/coverage` in the baseline. It is listed so the CR-001 re-check can compare the newer `coverage/page.tsx` against it, and so the target knows which data exists.

| Where | What it shows / computes | Source |
|---|---|---|
| `coverage(ws, only)` | Per confirmed group in scope: `{ id, title, epic {id,status}, rows[], summary }`. Not applicable → `{ applicable:false, reason:'Confirm the menu groups first.' }` | `lrep/lib/coverage.mjs:83-149`; types `lrep/lib/coverage.d.mts:1-12` |
| Unit (row key) | `kind` screen / route / sql / interface / store, `label`, `names`, `file`, `line`, `via` (route for SQL/IMO) — from the analysis only | `coverage.mjs:24,29-45` |
| Row cells | **spec** rule / dropped / missing / n/a; **contract** endpoint / missing / dropped / not drafted / n/a; **design** (screen design state, "accepted by …"); **code** cited / none / n/a; **parity** passed / excluded / not run / n/a | `coverage.mjs:25,112-133` |
| Summary counts | units, logic, specified, dropped, unspecified, routes, inContract, notInContract, screens, designed, parityPassed, parityExcluded | `coverage.mjs:138-145` |
| Dropped units | bullets under "## Not carried over" naming the unit and an **answered** DEC that names it; problems: no DEC, DEC missing, DEC not resolved, DEC does not name the unit | `coverage.mjs:52-66` |
| `lrep coverage [group]` (CLI markdown) | heading "Legacy coverage (renewal scope)", per group a summary line and table **Kind · Function · Legacy · Spec · Contract · Design · Code · Parity** | `coverage.mjs:171-183` |
| Epic detail banner | "Legacy coverage: {specified} of {logic} legacy functions specified[, n dropped by owner decision][, n still missing (G1 waits for them)]. See each function" (danger tone when unspecified > 0) | `src/app/(app)/business-jobs-explorer/[id]/page.tsx:30,36-40` |
| Menu groups work table | "{functions} legacy functions" + "spec a/b (n dropped) · API a/b · screens a/b · parity n" | `GroupWorkTable.tsx:39-43`; data `lrep/lib/progress.mjs:102` |
| Gate preconditions | G1: "… n legacy functions are neither in Behavior today nor dropped …"; G2: "The "…" contract misses n legacy routes …" | `coverage.mjs:152-168`; used at `lrep/lib/signoff.mjs:241,292` |
| Standard check | "Every legacy function in scope is specified, or dropped by an answered owner decision" PASS/FAIL with counts | `lrep/lib/harness.mjs:111-115` |

## 5. States

| State | What the user sees | Source |
|---|---|---|
| Loaded (default) | eyebrow "Processing", H1 "Legacy coverage", placeholder card, **Back to dashboard** | `[slug]/page.tsx:18-27` |
| Function coverage (evolve mode) | same, H1 "Function coverage", `<title>` "Function coverage · LREP" | `workspace-adapter.ts:184`; `[slug]/page.tsx:10,21` |
| Loading | route-level skeleton of `(app)/loading.tsx` | `src/app/(app)/loading.tsx:4-21` |
| Error | "This page couldn't load" + Reference + **Try again** (e.g. the dashboard build throws inside `getNavItem`) | `src/app/(app)/error.tsx:5-14`; `get-dashboard.ts:28` |
| No workspace | no view of its own: the `(app)` layout redirects to `/setup` | `src/app/(app)/layout.tsx:16-17` |
| Not found | not reachable for `/coverage` (slug always in the nav); `[slug]` shows "Page not found" only for slugs outside the nav | `[slug]/page.tsx:16`; `src/app/(app)/not-found.tsx:3-10` |

## 6. API operations

| Method path | Contract `file#operationId` | Trigger (component:line) | Matches x-screen? |
|---|---|---|---|
| — | — | the page makes **no** browser API call | — |

- There is **no** `/api/coverage` route in the baseline (77 route files; legacy-analysis §8, `legacy-analysis.md` REQ-F-COV-001 row). `coverage(ws, group)` is returned by `viewsCoverage` (`GET /api/views/coverage`, optional `?group=`, renewal-only, AMB-010), shaped exactly as `lrep/lib/coverage.mjs:83-149`. The baseline placeholder does not call it; it is there for the Epic banner and for this screen once the CR-001 re-check is done (§7.7).
- The label and icon come from the dashboard nav, which the shell needs anyway (**Q-SCREEN-STATUS-REPORT-1**). No new operation is needed for the placeholder itself.
- Shell-owned calls (not repeated): `GET /api/activity`, `GET /api/runs?finished=`, HealthList POSTs (legacy-analysis §8 conventions).

## 7. Rebuild notes (React 19 + Vite + Spring Boot; what the user sees stays the same)

1. **`[slug]` catch-all → explicit route.** The SPA router declares `/coverage` (and the later `/build`) as an explicit route that renders the same placeholder from the nav item already loaded by the shell (Q-SCREEN-STATUS-REPORT-1). It does not rebuild the whole dashboard per page as `getNavItem` does (`get-dashboard.ts:52-60`); what the user sees is the same.
2. **`generateMetadata`** → set `document.title` to "{nav label} · LREP" on route entry.
3. **`notFound()`** (`[slug]/page.tsx:16`) → unknown paths fall through to the SPA's "Page not found" view (`not-found.tsx` text). Typed `/project-dashboard` keeps its placeholder (status-report spec §3).
4. **force-dynamic** → no caching of the nav/dashboard read (`Cache-Control: no-store`).
5. **`(app)/loading.tsx` / `error.tsx`** → route-level Suspense fallback and error boundary with the same text and **Try again**.
6. **`?group=`** → accepted and ignored, as in the baseline. Links from the Epic banner, GroupWorkTable and gate to-dos keep their exact URLs.
7. **After the CR-001 re-check**: if the newer `coverage/page.tsx` renders the coverage matrix, this spec is redrawn from it, and its data comes from `viewsCoverage` (`GET /api/views/coverage[?group=]`, renewal-only, AMB-010; Q-SCREEN-LEGACY-COVERAGE-1; shared with Q-SCREEN-EPICS-JOBS-2). The operation carries a CR-001 `x-open-question`: the re-check confirms that the newer page reads this shape. Until then the renewal ships exactly the placeholder the baseline shows.

## 8. Accessibility and responsive

- One H1 (label with a decorative icon, `aria-hidden`); the eyebrow is a paragraph, as in the legacy.
- The button link has visible text; its icon is decorative.
- **Legacy a11y fixes**: none needed on this page.
- Contrast: tokens (`text-text-muted` and `text-text-secondary` ≥ 4.5:1 per `design/tokens.json`).
- **1280 / 768 / 375**: one column; the card is `max-w-2xl` and shrinks with the viewport; nothing has a fixed width, so there is no horizontal scroll.

## 9. Gaps and open questions

- **CR-001 item 3 (existing)** — the screen is designed from the `[slug]` placeholder. Re-check against the newer `src/app/(app)/coverage/page.tsx` in the PM's local lrep-web before acceptance. See also **Q-BASELINE-FILTER** (the copy dropped every folder named `coverage`, so item 3 is probably a copy loss).
- **Q-SCREEN-LEGACY-COVERAGE-1 (new)** — *no route and no contract operation returns the legacy coverage matrix.* `coverage(ws, only)` (`lrep/lib/coverage.mjs:83-149`) is computed server-side only (Epic banner, gate preconditions, Standard check, CLI). The baseline page does not use it, so the placeholder needs nothing; but REQ-F-COV-001 and the newer `coverage/page.tsx` (CR-001) will need a read operation. Same root as **Q-SCREEN-EPICS-JOBS-2**: one read operation (e.g. per group, or all groups in scope) could serve both. Options as in Q-SCREEN-LOAD (A renewal-only GET / B / C). Decide after the CR-001 re-check. — **Answered (AMB-010, 2026-12-17)**: `viewsCoverage` (`GET /api/views/coverage`) in `design/contracts/renewal-views.json`. The CR-001 re-check of the newer `coverage/page.tsx` still applies before acceptance.
- **REQ-F-COV-001 vs baseline**: the requirement describes a per-function view that this baseline does not show (`legacy-analysis.md` §REQ table, "Explained by CR-001 item 3"). Not a new question; recorded for the PM's acceptance.
