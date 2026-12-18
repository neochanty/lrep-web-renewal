# Target architecture — screen spec

> **Slug**: `target-architecture` · **REQ-IDs**: REQ-F-ARCH-001
> **URL**: `/target-architecture-draft`
> **Status**: drafted · **Acceptance**: **accepted 2026-12-17 by the PM** — "PM confirms Yes (approval 4 + push choice)" (screens option A; planning chat; recorded by an agent from the PM's words)
> **Baseline**: Worklyn reference `lrep-web` commit `5e92767`, SHA-256 `64e9c36b31844f5e7b7fc6ec41bc0cdba0fd9f7a92754c4134920e525242d3c8` (CR-001). Cites `file:line` only (AMB-009). Paths are relative to the reference root.
> **Mock**: [mock.html](mock.html) (states: `loaded`, `approved`, `invalid`, `missing`, `agent-running`, `agents-off`, `loading`, `error`, `no-workspace`)

## 1. Purpose and persona

- **Purpose**: show the target architecture document `docs/renewal/architecture.md` and its approval status, and let a person ask an agent (read-only plan mode) to review it against the job specs and open decisions. The page does not edit the document: "The owner approves it by setting `status: approved` in a reviewed PR." (`src/app/(app)/target-architecture-draft/page.tsx:24`).
- **Persona**: the **Tech Lead**, owner of the TARGET phase (`lrep/lib/workspace.mjs:455`; template frontmatter `owner: Tech Lead`, `kit/templates/architecture.md:3`), and the Architect and reviewers who read it before the build.

## 2. Menu position

| Item | Value | Source |
|---|---|---|
| Section | 2 **Processing** (stage number 2) | `src/lib/server/workspace-adapter.ts:177` |
| Part | **Design** (the part label `Design · done/total` is drawn on Screen designs, the first item of the part) | `workspace-adapter.ts:160-163,185` |
| Label · order | **Target architecture**, 11th item of Processing (10th in evolve mode, where "12 start questions" is hidden), 4th of the Design part: after Stack & plans, before Gates & signatures | `workspace-adapter.ts:179,185-189` |
| Icon | `layers` | `workspace-adapter.ts:188` |
| Adornment | none | `workspace-adapter.ts:188` |
| href | `/target-architecture-draft` (`hrefFor` → `/<slug>`) | `src/lib/routes.ts:3` |
| Other entries | the Workflow/Status phase "Target architecture" links here with the label "Arch spec", "Arch spec (draft)" | `lrep/lib/workspace.mjs:455-457` |
| Page eyebrow | "Design" | `page.tsx:19` |

## 3. Route and data loading

`src/app/(app)/target-architecture-draft/page.tsx`
- Server component, `dynamic = 'force-dynamic'` (:11); `<title>` "Target Architecture · LREP" (:10; template `src/app/layout.tsx:9-12`).
- `pageState()` (:14); `null` → `<NoWorkspace />` (:15).
- Data:
  - file path `paths(p.ws).architecture` = `<ws>/docs/renewal/architecture.md` (:16; `lrep/lib/workspace.mjs:39`);
  - status `p.st.arch?.status` (:22), from `loadArchitecture(ws)` in `computeState` (`workspace.mjs:358-364,406,529`): `null` when the file does not exist (badge "missing"), `invalid` when the frontmatter has errors, else the frontmatter `status` or `draft`;
  - body `docBody(f)` = the file without its frontmatter (:26; `src/lib/server/page-data.ts:14-16`), only when `existsSync(f)`.
- No client data except AgentStepButton's last-run lookup. No searchParams, no redirect, no `notFound()`.

## 4. Elements

| Element | Behaviour | Source |
|---|---|---|
| Eyebrow "Design" | static | `page.tsx:19` |
| H1 "Target architecture" | static | `:21` |
| Status badge (soft, not uppercase) | text = status (`approved`, `draft`, `invalid`, any other frontmatter value) or `missing`; tone success when `approved`, else warning | `:22` |
| Intro | "docs/renewal/architecture.md. The owner approves it by setting `status: approved` in a reviewed PR." (`status: approved` in mono) | `:24` |
| AgentStepButton **Review with an agent** (secondary, `smart_toy`) | prompt "Review docs/renewal/architecture.md against the job specs and open decisions. List gaps and propose concrete text for each section.", agent `main`, mode `plan`; states as below | `:25` |
| Document card (padding lg) | the Markdown body (`#` → H2, `##` → H3, lists, code, tables in a focusable scroll region, mermaid diagrams) | `:26`; `src/components/common/Markdown.tsx:10-41` |
| Empty text "No architecture.md yet." (muted) inside the card | the file does not exist | `:26` |

**AgentStepButton** (`src/components/agents/AgentStepButton.tsx`): loads the last run per prompt from `GET /api/runs?latest=1` (shared 3 s cache, `:13-19,39-43`). States: idle **Review with an agent** (`:69`); "Starting…" (`:69`); running → "Review with an agent: running — open" opens the run (`:60-61`); after success, a click asks to confirm: **Open last result** / **Run review with an agent again** / **Cancel** + "Done {when}. Running it again starts a new agent run of the same task." (`:62-67,72`); last-run link "Last run {status} {when}" or "Done {when} · open" (`:73-78`); agents off → disabled (title "Agent runs are off on this machine (Settings → AI agents)") + "Agent runs are off · turn them on in Settings" (`:69,71`); error `role="alert"` with a Settings link or **Try anyway** for a usage limit (`:79`). Starting posts `POST /api/runs` `{kind:'agent', agent:'main', mode:'plan', prompt, ignoreLimit?}` (`:50`) and navigates to `/runs/{id}` (`:45,52`).

No dialogs, filters, columns or forms on this page.

## 5. States

| State | What the user sees | Source |
|---|---|---|
| Loaded (draft) | warning badge `draft`, intro, review button, document | `page.tsx:18-27` |
| Approved | success badge `approved`; same document | `:22` |
| Invalid | warning badge `invalid` (frontmatter errors); the body is still rendered | `:22`; `workspace.mjs:363` |
| Missing | warning badge `missing`; card "No architecture.md yet." | `:22,26` |
| Agent running | "Review with an agent: running — open" | `AgentStepButton.tsx:60-61` |
| Agents off | disabled button + "Agent runs are off · turn them on in Settings" | `AgentStepButton.tsx:69,71` |
| Loading | route-level skeleton of `(app)/loading.tsx` | `src/app/(app)/loading.tsx:4-21` |
| Error | "This page couldn't load" + Reference + **Try again** | `src/app/(app)/error.tsx:5-14` |
| No workspace | "No workspace is open" + **Open Setup** | `src/components/common/NoWorkspace.tsx:5-14`; `page.tsx:15` |

## 6. API operations

| Method path | Contract `file#operationId` | Trigger (component:line) | Matches x-screen? |
|---|---|---|---|
| GET `/api/runs?latest=1` | `agents-runs.json#runsList` | `AgentStepButton.tsx:16` via `target-architecture-draft/page.tsx:25` | operation exists; x-screen covers this page only through "and others" (Q-SCREEN-TARGET-ARCHITECTURE-2) |
| POST `/api/runs` | `agents-runs.json#runsStart` | `AgentStepButton.tsx:50` (`mode:'plan'`) | yes by reference ("the pages listed under GET ?latest"), which itself says "and others" (Q-SCREEN-TARGET-ARCHITECTURE-2) |

- The page itself makes **no** API call: status and body are server-rendered (§3). The SPA load call is `viewsArchitecture` (`GET /api/views/architecture`, renewal-only, AMB-010; §7.1, Q-SCREEN-TARGET-ARCHITECTURE-1).
- No later route is called from this screen.
- Shell-owned calls (not repeated): `GET /api/activity`, `GET /api/runs?finished=`, HealthList POSTs (legacy-analysis §8 conventions).

## 7. Rebuild notes (React 19 + Vite + Spring Boot; what the user sees stays the same)

1. **Server component → load call.** `viewsArchitecture` (`GET /api/views/architecture`, renewal-only, AMB-010) returns the architecture status (`loadArchitecture`: `status` null = missing / invalid / frontmatter status / draft) together with the document body without its frontmatter (`body`, null when the file does not exist) (`page.tsx:16,22,26`). The alternatives it replaces: `GET /api/design` (`designGet`) covers `docs/design/architecture-overview.md` (a different file). `GET /api/files?path=docs/renewal/architecture.md` (`filesDownload`) is allowed by the files allow-list (`src/app/api/files/route.ts:7`, pattern `docs/renewal/*.md`) and would return the raw file as an attachment, but then the browser must parse the frontmatter exactly as `parseFrontmatter` does to tell `invalid` from `draft`, the 404 "not available" stands for "missing", and on Windows the nested path may always give 404 (Q-W2-WINPATH). The status alone is also in no workspace-state read operation (the dashboard has none, Q-SCREEN-STATUS-REPORT-1). See Q-SCREEN-TARGET-ARCHITECTURE-1.
2. **force-dynamic** → no caching of the load call (`Cache-Control: no-store`); the file can change by a git pull at any time.
3. **No workspace**: the load call answers 409 (as every `requireWorkspace` route, `src/lib/server/guard.ts:30`); the SPA shows the `NoWorkspace` view, as `page.tsx:15` does.
4. **`existsSync` / `docBody`** run on the server (Spring reads the file); the browser never gets a file path outside the workspace.
5. **Markdown**: keep react-markdown + remark-gfm with the same element map and no raw HTML (`Markdown.tsx:6-9`); mermaid is rendered client-side from a local bundle (127.0.0.1 only).
6. **AgentStepButton**: shared query for `GET /api/runs?latest=1` (3 s); `router.push('/runs/{id}')` → React Router navigation.
7. **`(app)/loading.tsx` / `error.tsx`** → route-level Suspense fallback and error boundary with the same text and **Try again**.

## 8. Accessibility and responsive

- One H1 ("Target architecture"); the document's own `#` heading renders as H2 and `##` as H3 (`Markdown.tsx:16-18`), so the outline stays valid.
- The status badge carries the word (approved / draft / invalid / missing); never colour-only.
- Markdown tables are wrapped in a focusable region with `aria-label="Table"` (`Markdown.tsx:29`); task-list checkboxes have "Done"/"Not done" names (`Markdown.tsx:30`).
- AgentStepButton errors use `role="alert"` (`AgentStepButton.tsx:79`).
- **Fix in the rebuild (no visual change)**: the disabled agent button explains itself only through `title` (`AgentStepButton.tsx:69`), which keyboard and touch users do not get; the visible line "Agent runs are off · turn them on in Settings" (`:71`) is the explanation, so link it with `aria-describedby`. The mock does this.
- Contrast: tokens (text-muted #5f6170 is ≥ 4.5:1 on every surface per the `design/tokens.json` note).
- **1280**: single column, max-w-5xl (`page.tsx:18`). **768**: same column; title row wraps the badge under the H1 when needed (`flex-wrap`, `:20`). **375**: same; long code spans and `pre` blocks scroll inside the card (`Markdown.tsx:27`); no page-level horizontal scroll.

## 9. Gaps and open questions

- **Q-SCREEN-TARGET-ARCHITECTURE-1 (new) — no load operation for the architecture document and its status.** The page reads `docs/renewal/architecture.md` on the server: status via `loadArchitecture` (`src/app/(app)/target-architecture-draft/page.tsx:22`; `lrep/lib/workspace.mjs:358-364`) and the body via `docBody` (`page.tsx:16,26`; `src/lib/server/page-data.ts:14-16`). None of the 86 contract operations returns them together. `GET /api/files` can serve the raw file (allow-list `src/app/api/files/route.ts:7`), but the status must then be derived in the browser with a frontmatter parser equal to `lrep/lib/frontmatter.mjs`, and the Windows nested-path issue (Q-W2-WINPATH) applies. Options: same as Q-SCREEN-LOAD (A) a renewal-only read operation returning `{status, errors, body | null}`; (B) the SPA uses `filesDownload` and parses the frontmatter itself (no contract change, but duplicates `parseFrontmatter` in TypeScript and inherits the `content-disposition: attachment` header); (C) serve the first view from Spring. — **Answered (AMB-010, 2026-12-17)**: `viewsArchitecture` (`GET /api/views/architecture`) in `design/contracts/renewal-views.json`.
- **Q-SCREEN-TARGET-ARCHITECTURE-2 (new, minor) — x-screen names this page only through "and others".** `runsList` lists AgentStepButton pages "… JobWorkbench.tsx:80-82 and others"; `runsStart` refers to that list. `target-architecture-draft/page.tsx:25` is not named. Add it at the next contract revision; the operations are correct. Same kind of item as Q-SCREEN-XSCREEN.
- **Accessible description** (§8): the disabled-button explanation; recorded for skill 05.
