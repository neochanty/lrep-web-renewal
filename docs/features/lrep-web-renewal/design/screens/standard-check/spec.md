# Standard check — screen spec

> **Slug**: `standard-check` · **REQ-IDs**: REQ-F-STD-001
> **URL**: `/harness`
> **Status**: drafted · **Acceptance**: **accepted 2026-12-17 by the PM** — "PM confirms Yes (approval 4 + push choice)" (screens option A; planning chat; recorded by an agent from the PM's words)
> **Baseline**: Worklyn reference `lrep-web` commit `5e92767`, SHA-256 `64e9c36b31844f5e7b7fc6ec41bc0cdba0fd9f7a92754c4134920e525242d3c8` (CR-001). Cites `file:line` only (AMB-009). Paths are relative to the reference root.
> **Mock**: [mock.html](mock.html) (states: `loaded`, `writing`, `written`, `write-error`, `no-workspace`, `loading`, `error`)

## 1. Purpose and persona

- **Purpose**: show, computed now from the workspace files, whether the renewal meets the Harness Standard, one line per check with PASS / WARN / FAIL and the file it looked at; and let a person write the dated record for the audit: the validation report, the state file and the traceability matrix. The page text says so: "Does this renewal meet the Harness Standard? Each check names the file it looked at. The state file and the traceability matrix (REQ-ID → Epic → legacy lines → API → parity → new code) are written next to the report." (`src/app/(app)/harness/page.tsx:17`).
- **Persona**: the PM and the Tech Lead before a gate or a release; an auditor who reads the written report. The page decides nothing: the state file is derived only, and gate approvals come from signatures people made (`lrep/lib/harness.mjs:214,239-240`).
- Page title (browser tab): `Standard check · LREP` (`harness/page.tsx:8`; template `src/app/layout.tsx:10`).

## 2. Menu position

| Item | Value | Source |
|---|---|---|
| Section | 3 **Final** (stage number 3, stage counter `done/total` from the Workflow phases) | `src/lib/server/workspace-adapter.ts:193`; `stageOf` `:155-158` |
| Part | none | `workspace-adapter.ts:197` |
| Label · order | **Standard check**, 4th and last item of Final (after Delivery & proof, Quality gates, Ship readiness & release) | `workspace-adapter.ts:194-197` |
| Icon | `rule` | `workspace-adapter.ts:197` |
| Adornment | none | `workspace-adapter.ts:197` |
| href | `/harness` (`hrefFor` → `/<slug>`) | `src/lib/routes.ts:3` |
| Page eyebrow | "Final" | `harness/page.tsx:15` |
| Renewal index label | the screens index lists this screen under the section label "Standard check" (REQUIREMENTS-SPEC E-06 "3 Final · Standard check"). The legacy menu puts it in **3 Final**, last item, as above; the shell draws it there | `docs/features/lrep-web-renewal/design/screens/README.md` row 18 (renewal repo) |
| Other entries | none found in `src/` (no other link to `/harness`) | grep of `src/` for `/harness` |

## 3. Route and data loading

- Server component, `dynamic = 'force-dynamic'` (`harness/page.tsx:7`).
- `pageState()` (`:11`; `src/lib/server/page-data.ts:8-12`); `null` → `<NoWorkspace />` (`:12`).
- Data: `standardChecks(p.ws)` (`:18`; `lrep/lib/harness.mjs:96-212`), passed as `initial = { checks, files: null }` to the client component `StandardCheck` (`:18`).
- Client data: none on mount. After **Write report…**, the component replaces its whole view with the POST result (`src/components/harness/StandardCheck.tsx:23`).
- No searchParams, no redirect, no `notFound()`. The `(app)` layout redirects to `/setup` when no dashboard can be built (`src/app/(app)/layout.tsx:16-17`).

### 3.1 The checks (what each line means)

Each check is `{ id, area, check, result, detail, where }` (`harness.mjs:27`; `StandardCheck.tsx:7`). Ids are `C01`, `C02`… in the order they are added (`harness.mjs:98`). The areas are shown in order of first appearance (`StandardCheck.tsx:17`), which gives **Requirements, Traceability, Design, Gates, Implementation, Quality, Security, Delivery** (`harness.mjs:105-208`).

| Area | Check text (shortened) | Result rule | `where` | Source |
|---|---|---|---|---|
| Requirements | Menu groups confirmed by a person | PASS / FAIL | `mapping/analysis/menu-groups.confirmed.json` | `harness.mjs:105` |
| Requirements | Renewal scope chosen by the PM | PASS / FAIL | `mapping/analysis/renewal-scope.json` | `:106` |
| Requirements | Every Epic has REQ-IDs in its acceptance criteria | PASS / FAIL | `docs/renewal/jobs/` | `:107-108` |
| Traceability | Every legacy function in scope is specified, or dropped by an answered owner decision | PASS / FAIL | `lrep coverage` | `:115` |
| Design | Every screen in scope has a design a person accepted | PASS / FAIL; WARN when G2 was signed before screen designs | `docs/design/screens/` | `:118` |
| Traceability | Every legacy route in scope is an endpoint of its contract | PASS / FAIL | `contracts/` | `:119` |
| Traceability | Every written legacy rule cites file:line that holds the named code | PASS / FAIL | `docs/renewal/jobs/` | `:121` |
| Gates | G1 / G2 / G3 `<title>` signed by `<roles>` (per piece for G1/G2 with a piece plan) | PASS; WARN for one person in several roles, or G3 unsigned; FAIL otherwise | `docs/gates/approvals.json` | `:124-138`; titles and roles `lrep/lib/signoff.mjs:29-31` |
| Design | ADR-001 compares ≥ 2 candidate stacks and records the choice | PASS / FAIL | `docs/design/adr/ADR-001-tech-stack.md` | `:142` |
| Design | ADR-001, DEV-PLAN and TEST-PLAN: the sections people write are written | PASS / FAIL | `docs/design/` | `:144` |
| Design | Architecture overview with diagram, sections written | PASS / WARN | `docs/design/architecture-overview.md` | `:146` |
| Design | Risk register: ≥ 10 risks, each with an owner and a mitigation | PASS / WARN | `docs/design/risk-register.md` | `:149` |
| Design | API contract per menu group reviewed by the architect | PASS / FAIL | `contracts/` | `:154-155` |
| Implementation | New code carries `// source:` comments | PASS / WARN | backend/frontend folders | `:160` |
| Implementation | New code names the requirement it implements (`// req: REQ-…`) | PASS / WARN | `mapping/trace/requirements-trace.csv` | `:161` |
| Implementation | Conventional Commits (last 50) | PASS / WARN | `.git` | `:165` |
| Quality | Latest quality-gate run passed | PASS / FAIL | `.lrep/gates/latest.json` | `:169` |
| Security | Secret scan is a required gate step (L2) | PASS / FAIL | `.lrep/gates.json` | `:172` |
| Security | L1 pre-commit secret scan (gitleaks) installed | PASS / WARN | `.git/hooks/pre-commit` | `:175` |
| Delivery | Pre-push hook runs the required gates | PASS / WARN | `.git/hooks/pre-push` | `:176` |
| Quality | Parity: every contract endpoint run against legacy and new, none differing | PASS / WARN / FAIL | `parity/latest.json` | `:182-183` |
| Quality | Built screens look like their accepted designs (only when screen designs apply) | PASS / WARN / FAIL | `.lrep/screen-compare` | `:185-192`; `lrep/lib/screencompare.mjs:24` |
| Design | Common design (shared style and app frame) accepted by a person (only when screen designs apply) | PASS / FAIL | "Screens → Common design & mockup prototype" | `:194-196` |
| Design | Every menu entry opens its screen, confirmed by a developer (only when menu links exist) | PASS / WARN / FAIL | `docs/design/menu-links.json` | `:197-201` |
| Traceability | Every legacy batch job is carried over in an Epic or dropped by an owner decision (only when batch jobs exist) | PASS / FAIL | `lrep batch` | `:204-209` |

The screen shows these as data; it does not compute them. The list is for reading the mock, not a contract.

## 4. Elements

### 4.1 Page header (`harness/page.tsx`)

| Element | Behaviour | Source |
|---|---|---|
| Eyebrow "Final" | static | `harness/page.tsx:15` |
| H1 "Standard check" | static | `:16` |
| Intro (text in §1) | static, `max-w-3xl` | `:17` |

### 4.2 Summary card (`StandardCheck.tsx`)

| Element | Behaviour | Source |
|---|---|---|
| Badge "**n** pass" (success, soft, not uppercase) | count of PASS | `StandardCheck.tsx:16,21` |
| Badge "**n** warn" (warning) | count of WARN | `:21` |
| Badge "**n** fail" (danger) | count of FAIL | `:21` |
| Note "Computed now from the workspace files. Write the report to keep a dated record for the audit." | static | `:22` |
| Button **Write report, state file and trace matrix** (primary, icon `fact_check`) | `POST /api/harness` `{}`; disabled while busy (the label does not change); on success the whole view (`checks`, `files`, `rows`) is replaced by the response; on error the message is shown (§4.3) | `:23` |

### 4.3 Error line

| Element | Shown when | Source |
|---|---|---|
| `<p role="alert">` with the API error text (danger box) | the POST failed: 400 with the raw message from `writeHarness`, 409 "No workspace is open. Open or create one on the Setup page (/setup).", 403 from the request guard | `StandardCheck.tsx:25`; `src/app/api/harness/route.ts:15-19`; `src/lib/server/guard.ts:30` |

### 4.4 "Written" card (after a successful write)

| Element | Behaviour | Source |
|---|---|---|
| Icon `task_alt` (success) + "Written:" | `files` is not null | `StandardCheck.tsx:26-28` |
| One download link per written file (ghost, compact, icon `download`), label = the relative path: `docs/.harness-state.yaml`, `mapping/trace/requirements-trace.csv`, `reviews/standard-validation-<YYYYMMDD>.md` | plain `<a download>` to `/api/files?path=<encoded path>` (a browser download, not a fetch) | `:29`; `src/components/ui/Button.tsx:59-66` (download branch); paths `harness.mjs:252,263` |
| "(**n** traceability rows)" (muted) | `rows` present | `StandardCheck.tsx:30`; `harness.mjs:263` |

### 4.5 One card per area

| Element | Behaviour | Source |
|---|---|---|
| Card as `<section aria-label="<area>">`, no padding | one per area, order of first appearance | `StandardCheck.tsx:33-34` |
| H2 = area name | static | `:35` |
| List of checks (`divide-y`) | the checks of this area in id order | `:36-37` |

**Check row** (`StandardCheck.tsx:38-42`):

| Field | Behaviour | Source |
|---|---|---|
| Result icon: `check_circle` (success) PASS, `warning` (warning) WARN, `error` (danger) FAIL | decorative in the legacy (`aria-hidden`); see §8 | `:9-10,39`; `src/components/ui/Icon.tsx:24` |
| Check text (body) | `c.check` | `:40` |
| Detail (secondary, small) | `c.detail` | `:40` |
| Where (mono, muted, `max-w-[16rem]`, truncated, full text in `title`) | `c.where` | `:41` |

### 4.6 Dialogs

None. The write has no confirmation (`StandardCheck.tsx:23`).

## 5. States

| State | What the user sees | Source |
|---|---|---|
| Loaded | header, summary card with the three counts and the button, one card per area | `harness/page.tsx:14-19`; `StandardCheck.tsx:19-47` |
| Writing | button disabled (opacity 50 %, same label) until the POST returns | `StandardCheck.tsx:23`; `Button.tsx:33` |
| Written | summary counts and the check list refreshed from the POST result; "Written:" card with three download links and the row count | `StandardCheck.tsx:23,26-32` |
| Write error | red alert box under the summary card; the previous list stays | `StandardCheck.tsx:25` |
| Empty | not reachable: `standardChecks` always adds the unconditional checks (23 of them, `harness.mjs:105-183`). With zero checks the counts would read 0 and no area card would show | `StandardCheck.tsx:16-17,33` |
| Loading | route-level skeleton of `(app)/loading.tsx` ("Loading dashboard") | `src/app/(app)/loading.tsx:4-21` |
| Error | "This page couldn't load" + Reference or "An unexpected error occurred." + **Try again** (e.g. `standardChecks` throws while rendering; same root as the GET 500 in Q-W2-500) | `src/app/(app)/error.tsx:5-14` |
| No workspace | "No workspace is open" + **Open Setup** (→ `/setup`) | `src/components/common/NoWorkspace.tsx:5-14`; `harness/page.tsx:12` |

## 6. API operations

| Method path | Contract `file#operationId` | Trigger (component:line) | Matches x-screen? |
|---|---|---|---|
| POST `/api/harness` | `standard-check.json#harnessWrite` | `StandardCheck.tsx:23` (button) | yes |
| GET `/api/files?path=…` | `platform.json#filesDownload` | `StandardCheck.tsx:29` (download link, browser navigation) | yes (`harness/page.tsx:18 → StandardCheck.tsx:29`) |

- **Load call for the first view (rebuild)**: GET `/api/harness` → `standard-check.json#harnessChecks` returns exactly `{ checks: standardChecks(ws), files: null }` (`src/app/api/harness/route.ts:9-12`), the same object the page passes as `initial` (`harness/page.tsx:18`). Its `x-screen` already reads "none in baseline (server-rendered: src/app/(app)/harness/page.tsx:18 …)". **No gap** for this screen.
- No later routes are called.
- Shell-owned calls (not repeated): `GET /api/activity`, `GET /api/runs?finished=`, HealthList POSTs (legacy-analysis §8 conventions).

## 7. Rebuild notes (React 19 + Vite + Spring Boot; what the user sees stays the same)

1. **Server component → load call.** `standardChecks(p.ws)` (`harness/page.tsx:18`) becomes `GET /api/harness` (`harnessChecks`) on route entry. 409 "No workspace is open…" (`guard.ts:30`) maps to the **No workspace** view, the same one `pageState() === null` gives today (`harness/page.tsx:12`).
2. **Client state is the response.** After the POST, replace the whole view model with the `harnessWrite` response (`{ checks, rows, files }`, `harness.mjs:263`), as `setV` does (`StandardCheck.tsx:23`). No `router.refresh()` is used here, so none is needed.
3. **force-dynamic** (`harness/page.tsx:7`) → `Cache-Control: no-store` on the GET; the client already fetches with `cache: 'no-store'` (`src/lib/client-api.ts:9`).
4. **`(app)/loading.tsx` / `error.tsx`** → route-level Suspense fallback and error boundary with the same text and **Try again**.
5. **Downloads** stay plain `<a href="/api/files?path=…" download>` (`Button.tsx:59-66`); the path is `encodeURIComponent`-encoded (`StandardCheck.tsx:29`). Spring serves the same allow-listed paths (`src/app/api/files/route.ts:7`, which already allows the three written files). Windows path handling in `files` is open (Q-W2-WINPATH).
6. **Long-running write**: `writeHarness` runs `git log` and walks the new code (`harness.mjs:163,38`); the POST is synchronous in the legacy. Keep it synchronous (the button stays disabled until it returns).

## 8. Accessibility and responsive

- One H1; one H2 per area card (`harness/page.tsx:16`; `StandardCheck.tsx:35`); each area card is a `section` with an accessible name (`:34`).
- **Fix in the rebuild (no visual change)**: the result icon is the only carrier of PASS / WARN / FAIL on each row, and the legacy `Icon` without `label` is `aria-hidden` (`StandardCheck.tsx:39`; `Icon.tsx:24`), so a screen reader hears no result (WCAG 1.1.1, 1.3.1). Give the icon `label` "Pass" / "Warn" / "Fail" (`role="img"`). The shape also differs per result (check, triangle, circle-error), so the result is not colour-only for sighted users. The mock does this.
- **Fix in the rebuild (no visual change)**: the truncated `where` path is readable only through `title` (`StandardCheck.tsx:41`), which keyboard and touch users cannot reach. Keep the visible truncation and put the full path in an sr-only span (or `aria-label` on the `code`). The mock adds the sr-only text.
- The error uses `role="alert"` (`StandardCheck.tsx:25`). The rebuild should also announce success: the mock gives the "Written:" card `role="status"` (no visual change).
- Badges carry text ("13 pass"), not colour alone.
- Contrast: tokens only (text-muted #5f6170 ≥ 4.5:1 on every surface, `design/tokens.json` note).
- **1280**: content `max-w-5xl`; summary card in one row (badges, note, button). **768**: summary wraps (`flex-wrap`, `StandardCheck.tsx:20`); rows as at 1280. **375**: the long button text would overflow (the legacy `Button` is `whitespace-nowrap` with no max width, `Button.tsx:33`); the mock adds `max-w-full` so the label truncates inside the card. The `where` path moves under the detail text below 1280 px (`lg`; the preset has no `sm` breakpoint, `design/tailwind.preset.cjs:4-9`). The legacy keeps it at the right of the row at every width; next to the 240 px sidebar a 16 rem column leaves ~180 px for the text at 768 and almost nothing at 375. No other change.

## 9. Gaps and open questions

- **No Q-SCREEN-LOAD gap**: `harnessChecks` returns the first-view data unchanged (§6).
- **Q-SCREEN-STANDARD-CHECK-1 (new, not blocking) — REQ-F-STD-001 wording vs the baseline.** REQ-F-STD-001 says the check validates against "coach v1.20" and that "approved exceptions show as WARN, not FAIL". The baseline checks a fixed list for harness version `1.5` (`lrep/lib/harness.mjs:23,241`) and has no notion of an approved exception: the only built-in WARN downgrade is "G2 was signed before screen designs" (`:118`). This repo's own approved exception (option D, structure, §5.3.1) would therefore not appear as WARN in a parity rebuild. The screen design is the same either way; the question is whether the renewal adds checks/exception handling (a deliberate difference from the legacy) or keeps the legacy list. PM / Architect to decide before S4.
- **Q-W2-500** (existing): `harness` GET and POST can return a framework 500 / raw message; the screen shows the text in the alert (§4.3) or the route error view.
- **Q-EPIC-MAP** (existing): `harness` sits under E-05/E-06 vs JOB-006; no effect on the screen.
- **Q-W2-WINPATH** (existing): affects the download links on Windows (`files`).
