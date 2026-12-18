# Team & sharing — screen spec

> **Slug**: `team-sharing` · **REQ-IDs**: REQ-F-TEAM-001 · **URL**: `/team`
> **Status**: drafted · **Acceptance**: **accepted 2026-12-17 by the PM** — "PM confirms Yes (approval 4 + push choice)" (screens option A; planning chat; recorded by an agent from the PM's words)
> **Baseline**: Worklyn reference `lrep-web` commit `5e92767`, SHA-256 `64e9c36b31844f5e7b7fc6ec41bc0cdba0fd9f7a92754c4134920e525242d3c8` (CR-001). Cites `file:line` only (AMB-009); no flagged or secret-looking value is copied.
> All paths are relative to the reference root. Mock: [mock.html](mock.html). Personal data on this screen (member names and e-mails, run authors) is the limited team-identity PII of ADR-002 (AMB-008); the mock uses invented names only.

## 1. Purpose and persona

- **Purpose**: the team shares one renewal through the workspace's git repository: roster and bound roles, who owns and reviews each Epic, who owns each decision, the load per person, git sync and one-click sharing, signed-commit enforcement, recent agent runs, history, and agent spend (`src/app/(app)/team/page.tsx:12-24`; `src/components/team/TeamBoard.tsx:14-17`).
- **Personas**: the **Team Lead** keeps the roster and signed-commit rule (`TeamBoard.tsx:34,91,104`); **Team Lead, PM or Tech Lead** assign owners and reviewers (`:33`, `:37`); every developer shares their work and reads the board.
- Page title: `Team · LREP` (`team/page.tsx:10`). Eyebrow "Overview", heading **Team** (`:18-19`); the menu label is **Team & sharing**.

## 2. Menu position

| Item | Value | Source |
|---|---|---|
| Section | **Starting** (phase 1) | `src/lib/server/workspace-adapter.ts:172` |
| Part | none | — |
| Label · order | **Team & sharing** · 2nd of 3 in Starting (after Setup & settings, before Projects) | `workspace-adapter.ts:173-175` |
| Icon | `hub` | `:174` |
| Adornment | none | `:174` |
| Href | `/team` | `src/lib/routes.ts:1-3` |
| Other entry points | top-bar avatar links to `/team` (`src/components/shell/TopBar.tsx:70`) | |

Note: the page eyebrow says "Overview" (`team/page.tsx:18`) while the menu puts it under Starting. Kept as the legacy shows it.

## 3. Route and data loading

- Server component, `dynamic = 'force-dynamic'` (`team/page.tsx:9`).
- `pageState()` (`:14`); `null` → `<NoWorkspace />` (`:15`).
- `teamView(p.ws)` → `TeamBoard initial` (`:21`; `@/lib/server/team`, `:5`).
- `spend(p.ws)` → `SpendCard` (`:22`; `@lrep/lib/spend.mjs`, `:7`).
- No redirect, `notFound()` or searchParams. Layout max width `max-w-7xl` (`:17`).

## 4. Elements

### 4.1 Header (`team/page.tsx:18-20`)
Eyebrow "Overview" (label-sm, uppercase, muted), `h1` "Team", intro paragraph about the Team Lead, owners, reviewers, My work and git.

### 4.2 Error banner
`role=alert`, danger box with the last POST error text, pre-wrapped (`TeamBoard.tsx:48`).

### 4.3 Shared through git (card, `TeamBoard.tsx:51-82`)

| Element | Behaviour | Source |
|---|---|---|
| `hub` icon + `h2` "Shared through git" | | `:53-54` |
| Badge `<branch> ↔ <upstream>` or `<branch> (no upstream)` (neutral) | when git | `:56` |
| Badge "N commits from the team to pull" (warning) | when behind > 0 | `:57` |
| Badge "N of your commits to push" (info) | when ahead > 0 | `:58` |
| Badge "N LREP records not committed" (warning) | when changed files | `:59` |
| **Check for team updates** (secondary, `refresh`) | when an upstream exists; `POST {action:'fetch'}` | `:60` |
| Badge "not a git repository: nothing is shared" (warning) | when not git; replaces all above | `:61` |
| Explanation paragraph | static | `:63` |
| **Share my work** box (muted inset) | only when git | `:64-81` |
| · Commit message input (`aria-label "Commit message"`, `maxLength 300`, placeholder "What you did (optional), e.g. JOB-012 spec written") | | `:69` |
| · Checkbox **Include my code changes** (changes the help text: "… LREP records and code") | | `:67`, `:70` |
| · **Share my work** (primary, `send`; "Sharing…") | `POST {action:'share', message?, includeCode}`; clears the message on success | `:71` |
| · **Get the team's work only** (secondary, `download`) | when upstream and behind; `POST {action:'pull'}` | `:72` |
| · Result list (`<ol>`): per step ✓/✗ icon, step name, detail | `role=status` when ok, `role=alert` and danger text when not | `:74-78` |
| · Uncommitted file list (mono, first 12, "+N more") | when changed | `:79` |

### 4.4 Who really did it: signed commits (card, only when git and a roster exists, `TeamBoard.tsx:85-96`)

| Element | Behaviour | Source |
|---|---|---|
| `verified_user` icon + `h2` | | `:88-89` |
| Badge "required since commit <7 chars> (<by>)" (success, or warning when problems) / "not required" (neutral) | | `:90` |
| **Require signed commits** / **Stop requiring** (secondary) | Team Lead only; `POST {action:'signed-commits', on}` | `:91` |
| Explanation | static | `:93` |
| Problem list (warning): `<id>` problem — fix | when problems | `:94` |

### 4.5 Team roster (card, `TeamBoard.tsx:99-164`)

| Element | Behaviour | Source |
|---|---|---|
| `folder_supervised` icon + `h2` "Team" + count "N members · kept by X" or "no roster yet: LREP works for one person; add the team to share the work" | | `:101-103` |
| **Edit roster** / **Create the roster** (secondary, `edit`) | Team Lead (or anyone when no roster); opens edit mode | `:104` |
| Not-in-roster alert (warning, `role=alert`): with restore info "Your roster change of <date> removed you (…)" + **Put me back as Team Lead/member** (primary, `how_to_reg`, `POST {action:'restore-me'}`), otherwise "You (…) are not in the roster. Ask a Team Lead (…) to add you…" | when roster exists and I am not in it | `:106-113` |
| Missing roles line (warning text) "No one has the role … yet" | when `missingRoles` | `:114` |
| Left-behind alert (danger, `role=alert`): "Held by people who are not in the roster (…): N items to reassign", list `<id> title — owner/reviewer/decision owner/still running: person. fix`, help | when `left` | `:115-123` |
| View mode list: name (+ "(you)"), role badges (Team Lead = brand, others neutral) | | `:124-132` |
| **Edit mode** per member: fieldset (legend sr-only "Member N"), **Name** input, "you" badge, **Remove** (ghost, `delete`), one checkbox per role from `roles` | | `:134-149` |
| **Add member** (secondary, `add`; new row Developer) · **Save roster** (primary, `save`; `POST {action:'roster', members, handOver}`; disabled while busy or when I drop myself as Team Lead without hand-over) · **Cancel** (ghost) | | `:150-154` |
| Hand-over warning (`role=alert`) + checkbox "I hand the Team Lead role over to …" | when the edited roster leaves me out as Team Lead | `:155-160` |
| Bound-roles note | static | `:161` |

### 4.6 Who works on what (card, `TeamBoard.tsx:167-217`)

| Element | Behaviour | Source |
|---|---|---|
| `h2` + explanation | | `:169-170` |
| Why-not-assign notice (`role=status`, warning) | when a roster exists and I cannot assign | `:38-40`, `:171` |
| Table (`min-w-[44rem]`, horizontal scroll) columns **Epic · Status · Owner · Reviewer** | | `:173-175` |
| Epic cell: id link to `/business-jobs-explorer/<id>` (mono, action colour) + title | | `:179` |
| Status badge: discovered neutral, specified info, in progress warning, implemented info, verified success | | `:12`, `:180` |
| Owner / Reviewer: select (`aria-label "owner of <id>"`) with "— nobody —" + Developers/Tech Leads, `POST {action:'assign', kind:'epic', id, field, person}` on change; read-only text "—" otherwise | | `:181-190` |
| Empty row "No Epics in the renewal scope yet." | | `:193` |
| **Open decisions** (`h3`): id link to `/unknowns-and-decisions/<id>`, title, "blocking" danger badge, owner select ("— unassigned —" + all members; `POST {action:'assign', kind:'decision', field:'owner'}`) or text "unassigned" | when decisions exist | `:197-216` |

### 4.7 Load per person (card, `TeamBoard.tsx:220-231`)
Per person with work: name, "owns N open Epics (M verified) · reviews N · decisions N", one status badge per owned Epic.

### 4.8 Activity (two cards side by side from `lg`, `TeamBoard.tsx:234-258`)
- **Agent runs of the team**: scrollable list (`tabIndex=0`, `aria-label`, `max-h-96`): by, step/agent, target, status, start time, machine; badge reviewed / not reviewed for edit runs; `<details>` "Summary shared by …" (`:236-246`). Empty: "No agent run recorded yet." (`:245`).
- **What happened (history)**: scrollable list: by (or LREP), type, detail fields joined with " · ", time (`:249-256`). No empty text in the legacy.

### 4.9 Agent spend (card, `src/components/team/SpendCard.tsx:29-46`)
- `h2` "Agent spend"; total `$x.xx` over N finished runs (M with a reported cost) · from the team run log (`:32-35`).
- Empty: "No finished agent run yet." (`:36`).
- Five small tables (no header row) **Per piece · Per agent step · Per model · Per Epic · Per person**: label, runs, USD; first 8 rows, then "+N more (lrep spend)" (`:8-26`, `:37-43`). Grid 1 / 2 (`md`) / 3 (`xl`) columns.

### 4.10 Dialogs
None (no `window.confirm`).

## 5. States

| State | What the user sees | Source |
|---|---|---|
| Loaded (git, roster) | all cards | `TeamBoard.tsx:46-259` |
| No roster | "no roster yet…", **Create the roster**; no signed-commit card; assignments read-only ("—") | `:85`, `:103-104`, `:183` |
| Not a git repository | warning badge, no Share box, no signed-commit card | `:61`, `:64`, `:85` |
| Edit roster | inline editor | `:134-162` |
| Busy | buttons disabled, "Sharing…" | `:29-30`, `:71` |
| Share failed | result list in danger text, `role=alert` | `:75` |
| POST error | alert banner at the top | `:48` |
| No workspace | `NoWorkspace`: "No workspace is open", **Open Setup** link | `team/page.tsx:15`; `src/components/common/NoWorkspace.tsx:5-14` |
| Empty data | "No Epics in the renewal scope yet.", "No agent run recorded yet.", "No finished agent run yet." | `TeamBoard.tsx:193,245`; `SpendCard.tsx:36` |
| Loading | route skeleton | `src/app/(app)/loading.tsx:4-20` |
| Error (render) | "This page couldn't load" + **Try again** | `src/app/(app)/error.tsx:5-14` |

## 6. API operations

| Method path | Contract `file#operationId` | Trigger (component:line) | Matches `x-screen`? |
|---|---|---|---|
| `POST /api/team` (actions `fetch`, `share`, `pull`, `signed-commits`, `restore-me`, `roster`, `assign`) | `starting.json#teamUpdate` | `TeamBoard.tsx:29` (via `post` at `:60,71,72,91,110,152,184,207`) | yes (`team/page.tsx:21 → TeamBoard.tsx:29`) |

Shell-owned calls (not repeated): `GET /api/activity`, `GET /api/runs?finished=`, top-bar HealthList POSTs.

## 7. Rebuild notes (Next.js → React 19 + Vite + Spring Boot; what the user sees does not change)

- **Server-rendered data → SPA load calls**:
  - `teamView(p.ws)` → `GET /api/team` (`starting.json#teamGet`, same `TeamView` shape that `POST /api/team` returns).
  - `spend(p.ws)` → `viewsSpend` (`GET /api/views/spend`, renewal-only, AMB-010) returns the spend summary (`team/page.tsx:22`; shape `SpendCard.tsx:4`), with every row list whole so the card can show the first 8 and "+N more". `GET /api/runs/by-group` returns per-group spend only, not per piece/step/model/Epic/person. See Q-SCREEN-TEAM-1.
- No `router.refresh()` here: every POST returns the full `TeamView` and replaces the state (`TeamBoard.tsx:29`). The SpendCard does not refresh after a POST in the legacy; keep that.
- `NoWorkspace` → the SPA shows the same card when `GET /api/team` answers 409 (no workspace).
- Dates use the browser locale (`toLocaleString`, `TeamBoard.tsx:109,240,254`); keep that.
- `force-dynamic` → no cache.

## 8. Accessibility and responsive

- One `h1`; `h2` per card; `h3` "Open decisions". Every select has an `aria-label`; the commit message input has `aria-label`; roster editor rows are `fieldset`s with sr-only legends.
- Status is never colour-only: badges carry words ("blocking", "not reviewed", "N commits to pull"); share step results have ✓/✗ icons plus text and `role=status/alert`.
- Scrollable lists and the assignments table are focusable regions with names (`TeamBoard.tsx:237,250`; mock adds the same to the table wrapper).
- 1280: activity in two columns (`lg`), spend in three (`xl` at ≥1536 in the preset; two at 1280). 768: one column for activity, two for spend. 375: everything stacks; the commit message input keeps `min-w-[18rem]` in the legacy (`:69`) — the mock lets it shrink to the container (`min-w-0`, full width) so 375 has no page scroll; same content.

## 9. Gaps and open questions

- **Q-SCREEN-TEAM-1 (new, proposed)** — the Team page server-renders `spend(p.ws)` (`team/page.tsx:22`; `@lrep/lib/spend.mjs`), the agent spend per piece, step, model, Epic and person, and no contract operation returns it (`teamGet`'s `TeamView` has no spend; `runsByGroup` is per menu group only). The SPA needs a source: (A) add `spend` to `GET /api/team` (a deliberate addition, listed in parity), or (B) a new read-only `GET` (e.g. under starting or agents-runs). Also note `usd` totals are JS doubles summed from Claude-reported costs (same class as Q-W3-COSTSUM). — **Answered (AMB-010, 2026-12-17)**: `viewsSpend` (`GET /api/views/spend`) in `design/contracts/renewal-views.json`. Its `x-target.notes` asks for BigDecimal sums rounded to cents.
- The `share`, `pull` and `fetch` actions run git; their step texts come from the server and are shown as-is.
