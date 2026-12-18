# Gates & signatures — screen spec

> **Slug**: `gates-signatures` · **REQ-IDs**: REQ-F-GATE-001, REQ-F-GATE-002, REQ-F-GATE-003
> **URL**: `/gates`
> **Status**: drafted · **Acceptance**: **accepted 2026-12-17 by the PM** — "PM confirms Yes (approval 4 + push choice)" (screens option A; planning chat; recorded by an agent from the PM's words)
> **Baseline**: Worklyn reference `lrep-web` commit `5e92767`, SHA-256 `64e9c36b31844f5e7b7fc6ec41bc0cdba0fd9f7a92754c4134920e525242d3c8` (CR-001). Cites `file:line` only (AMB-009). Paths are relative to the reference root.
> **Mock**: [mock.html](mock.html) (states: `loaded`, `ready-to-sign`, `confirm`, `sign-error`, `changed`, `not-role-holder`, `no-name`, `all-signed`, `pieces-current`, `loading`, `error`, `no-workspace`)
> **Hidden in MVP (AMB-011)** — the **Pieces panel** (`src/components/design/PiecesPanel.tsx`, rendered at `src/app/(app)/gates/page.tsx:22`) is **not rendered** in the MVP. It writes through the later routes `POST /api/pieces` (`PiecesPanel.tsx:42,45`) and `POST /api/pieces/accept` (`PiecesPanel.tsx:42,83`), and its data comes only from the later `GET /api/pieces`. The MVP calls none of them, and no view endpoint is added for the panel's data (Q-SCREEN-LOAD item 17 is resolved by this hiding). The gate cards are unchanged: a piece plan saved outside the MVP still shows in the gate names that `gatesGet` returns. **Returns** with the later Build piece-by-piece feature, when `/api/pieces` and `/api/pieces/accept` (REQ-F-LATER-003) are built in a later release; the routes stay later and the MVP stays at 65 route files. Decision: PM, AMB-011 ([questions-log](../../../../../requirements/questions-log.md)).
> **Human only**: a **person** signs. The mock shows the signing UI exactly as the legacy; no agent signs, accepts or approves anything (REQ-F-GATE-002 "LREP never signs", `lrep/lib/signoff.mjs:4`).

## 1. Purpose and persona

- **Purpose**: the three human approvals G1–G3, each as three steps: finish what the gate needs (each item with the button that does it), check what you approve, sign. The page text: "Three approvals only people give: finish what each needs, check it, sign. If a signed document changes, that sign-off is signed again." (`src/app/(app)/gates/page.tsx:20`; `src/components/design/GatesBoard.tsx:27-30`).
- **Signing rules shown here** (REQ-F-GATE-001…003): G1 by **PM**; G2 by **PM + Architect**; G3 by **PM + Security + Operations** (`lrep/lib/signoff.mjs:28-32`). Each signature records name, date and a hash ("fingerprint") of exactly the approved documents; when any changes, the signature no longer counts (`signoff.mjs:1-4,343-367`). One person holding several roles can sign them in one click (`role '*'`, `signoff.mjs:404-417`); the `samePerson` flag (`signoff.mjs:366`) is returned but **not drawn on this page** (it is shown as WARN in the Standard check, REQ-F-GATE-003).
- **Persona**: the role holders (PM, Architect, Security, Operations) named in the team roster. Others see whom to ask.

## 2. Menu position

| Item | Value | Source |
|---|---|---|
| Section | 2 **Processing** (stage number 2) | `src/lib/server/workspace-adapter.ts:177` |
| Part | **Design** (the part label sits on Screen designs: `Design · done/total`) | `workspace-adapter.ts:160-163,185` |
| Label · order | **Gates & signatures**, 12th item of Processing (after Target architecture, before Build) | `workspace-adapter.ts:188-190` (item at `:189`) |
| Icon | `approval`; no adornment | `workspace-adapter.ts:189` |
| href | `/gates` (`hrefFor` → `/<slug>`) | `src/lib/routes.ts:3` |
| Other entries | My work "Signature" items link here (`src/app/(app)/my-work/page.tsx:31-42`; see my-work spec) | — |

## 3. Route and data loading — `src/app/(app)/gates/page.tsx`

- Server component, `dynamic = 'force-dynamic'` (:10); `<title>` "Gates & signatures · LREP" (:11; template `src/app/layout.tsx:9-12`).
- `pageState()` (:14); `null` → `<NoWorkspace />` (:15).
- `gatesView(p.ws)` (:21; `src/lib/server/gates.ts:17-29`) → `GatesBoard initial`. Per gate: `gateState` (`signoff.mjs:343-367`: `hash`, `roles[{role, signature, valid}]`, `state`, `samePerson`, `piece`), `approves` (once-mode text `gates.ts:21`), `mine` (roles still open that I hold), `preconditions` (`signoff.mjs:192`), `artifacts`, `links` (`gates.ts:10-14,21`), `todo` (each precondition resolved to `{title, href, action}`, `gates.ts:23`; `lrep/lib/nextstep.mjs:35-115`), `holders` (roster names per role, `gates.ts:25`); plus `me` (`whoAmI`, `src/lib/server/who.ts:9-11`) and `next` (first gate not approved, `gates.ts:27`).
- **Side effect on load**: `writeDesignDocs(ws)` when the menu groups are confirmed (`gates.ts:18`).
- `loadMapAnalysis(p.ws)?.confirmed` (:22) → only then `PiecesPanel initial={piecesOverview(p.ws)}` (:22; `lrep/lib/pieces.mjs`). **Hidden in MVP (AMB-011)**: the MVP loads neither.
- No searchParams, no redirect.

## 4. Elements

### 4.1 Page (`gates/page.tsx`)

| Element | Behaviour | Source |
|---|---|---|
| Eyebrow "Design" | static | `page.tsx:18` |
| H1 "Gates & signatures" | static | `:19` |
| Intro | "Three approvals only people give: finish what each needs, check it, sign. If a signed document changes, that sign-off is signed again." | `:20` |
| GatesBoard | §4.2–4.5 | `:21` |
| PiecesPanel — **Hidden in MVP (AMB-011)**: not rendered | legacy: §4.7; only when the menu groups are confirmed. Returns with the later `/api/pieces` | `:22` |

### 4.2 Board messages (`GatesBoard.tsx`)

| Element | Shown when | Source |
|---|---|---|
| Warning box "Set your name in **Settings** first: a signature records who signed." (link `/settings`) | `me === 'unknown'` | `:55` |
| Error box `role="alert"`, multi-line (`whitespace-pre-line`) with the API error text | a sign or to-do action failed | `:56`; texts e.g. `src/app/api/gates/route.ts:21,23,28`, `signoff.mjs:383-393,411-414` |

### 4.3 Gate card header (one per G1, G2, G3) — `GatesBoard.tsx:57-70`

Card `section` with left border: success (signed), warning (changed), brand (gate to sign next), else neutral (`:63`). The whole header is a toggle button (`aria-expanded`); the open gate starts as `next` (`:34,64`).

| Field | Content | Source |
|---|---|---|
| H2 gate name | "Scope sign-off (G1)", "Design sign-off (G2)", "Release sign-off (G3)" (+ " · {piece id} {piece title}" with a piece plan) | `:65`; `src/lib/gate-names.ts:2-4` |
| Badge state (soft, not uppercase) | **signed** (success) · **partly signed** (info) · **changed since signing — sign again** (warning) · **not signed** (neutral) | `:13,66` |
| Badge **sign this next** (info) | `gate === next` | `:67` |
| Summary (muted, right) | "PM: ✓ {name} · Architect: —" per role; + " · n to finish" when not ready and not signed | `:68` |
| Chevron `expand_less` / `expand_more` | open / closed | `:69` |

### 4.4 Open gate — three steps (`GatesBoard.tsx:71-114`, `Step` `:18-25`)

Each step: a numbered circle (green "✓" when done, brand number otherwise), a title and its content.

| Step | Element | Shown when | Source |
|---|---|---|---|
| 1 | Title "Everything it needs is done" + "LREP checked every item." | no preconditions | `:73-74` |
| 1 | Title "Finish what it needs (n)" + list of to-dos: bold title + muted text (gate names rewritten by `plainGateText`) or the plain text | preconditions exist | `:73-78`; `gate-names.ts:6-18` |
| 1 | per to-do: **Do it with agent** (AgentStepButton, compact) | action kind `agent` | `:79`; `src/components/agents/AgentStepButton.tsx:58-80` |
| 1 | per to-do: primary compact button with `ACTION_LABEL`: Accept · Accept the contract · Accept the designs · Compare now · Run the quality gate · Record it · Fill with drafts · Sign (else "Do it"); disabled while busy | action kind not `agent`/`link` | `:16,80` |
| 1 | per to-do: **Open** (ghost compact, `open_in_new`) → the page that resolves it (e.g. `/coverage`, `/design`, `/screens?group=…`) | `href` set | `:81`; `nextstep.mjs:35-115` |
| 2 | Title "Check what you approve" + "{approves}." | always | `:87-88`; `signoff.mjs:29-31`; once-mode `gates.ts:21` |
| 2 | Links "{label} →": G1 Epic jobs, Owner decisions (+ 12 start questions in once mode); G2 Stack & plans, API contracts, Screen designs; G3 Quality gates, Parity | always | `:89`; `gates.ts:10-14,21` |
| 2 | Disclosure "n files covered by the signature (fingerprint {hash})" → mono file list | artifacts > 0 | `:90` |
| 3 | Title "Sign" or "Signed" | — | `:92` |
| 3 | Role rows: role (bold, w-24) + signed: icon `how_to_reg` (success) or `history` (warning) "{by} · {date}" [+ " — the documents changed since; sign again"]; unsigned: "not signed · can sign: {names}" or "nobody in the team roster has this role" | always | `:93-101` |
| 3 | **What changed** (ChangesSince, ghost compact, `difference`) | signature exists but not valid | `:99`; §4.6 |
| 3 | "The Sign button appears when step 1 is done." | not approved, not ready | `:104` |
| 3 | Text input "note (optional)" (`aria-label` "{gate name} note", w-56) + **Sign as {roles joined " + "}** (primary, `draw`; disabled while busy or `me === 'unknown'`) | not approved, ready, I hold an open role | `:105-109` |
| 3 | "You ({me}) hold none of the roles still to sign. Ask {role}: {names or 'nobody yet (add the role on Team & sharing)'}; …" | not approved, ready, I hold none | `:110` |
| 3 | "Still to sign after you: {role} ({names or 'nobody yet'}), …" | not approved, ready, I hold one and others remain | `:112` |

### 4.5 Sign confirmation (dialog) — `GatesBoard.tsx:39-45`

- Native `window.confirm`: "Sign {gate name} as {roles}, as {me}?\n\nYou approve: {approves}.\nYour name, today's date and a fingerprint of the approved documents are recorded." (`:41`). Several held roles → role `'*'` and the roles joined with " and " (`:40,108`).
- **OK** → `POST /api/gates` `{gate, role, note, hash}` (`:43`); success replaces the view with the response, clears the note and calls `router.refresh()`. **Cancel** → nothing.
- Errors: 400 "gate must be G1, G2 or G3" (`gates/route.ts:21`), 400 "Set your name in Settings first: a signature records who signed." (`:23`), 409 "The documents of {gate} changed since you opened the page. Reload and look at what changed before signing." (`signoff.mjs:391`; `route.ts:28`), 400 "{gate} is not ready to sign:\n- …" (`signoff.mjs:393`), role errors (`signoff.mjs:383,385,414`). Shown in the §4.2 error box.

### 4.6 What changed (`src/components/reviews/ChangesSince.tsx`)

Toggle button (`aria-expanded`) loads `GET /api/changes?kind=gate&target={gate}&role={role}` on first open (`:17-22,25`). Then: error `role="alert"` (`:28`); "Loading…" (`:29`); `null` → "The approved content was not kept (it was approved before LREP kept a copy). Only the fact that it changed is known; the next approval keeps a copy." (`:30`); empty → "Nothing changed in the approved text." (`:31`); per file: path (mono), badge added/modified/deleted, unified diff with green/red lines (first 1500 lines, max-h 24rem, scroll) (`:32-41`).

### 4.7 Pieces panel (`src/components/design/PiecesPanel.tsx`) — only when the menu groups are confirmed — **Hidden in MVP (AMB-011)**

**Not rendered in the MVP**; the table records the legacy behaviour for the later release that brings back `/api/pieces` and `/api/pieces/accept`.

| Element | Behaviour | Source |
|---|---|---|
| H2 "Pieces" + text "Build the renewal one piece at a time. Piece 1 is the foundation: …" | static | `:52-53` |
| Status line "Decided by {name} on {date}." or "Proposed by LREP from the work order; nothing is decided until the PM saves it. Without a plan, every gate covers the whole scope at once." | `planned` | `:54` |
| **Build piece by piece** / **Save the new order** (primary, `check_circle`) | order changed or not planned → `POST /api/pieces` (**later route**) | `:45,56` |
| Error `role="alert"` | API error | `:58` |
| Row: id (`P{n}` or accepted id), title, badge "accepted by {by} {at}" (success) · "working on it" (info) · state (neutral), Epic links "{JOB} {status}" → `/business-jobs-explorer/{id}` | per piece | `:60-66` |
| Row controls **↑** / **↓** (aria-label "Move {title} up/down"), **Join above** (title "Build together with the piece above") — client-side reorder/merge | not accepted, not foundation | `:30-39,67-73` |
| Current piece: problems list, or "Built, tested and verified: test it yourself, then accept it."; input "What you tested (optional)" (sr-only label "Note", max 300) + **Accept {id}** (primary; disabled with problems) → `POST /api/pieces/accept` (**later route**) | current piece, order unchanged | `:75-86` |
| "G1 and G2 below are for **{id}**." (the text says "below"; the panel is rendered after the board) | current piece | `:90`; `page.tsx:21-22` |

## 5. States

| State | What the user sees | Source |
|---|---|---|
| Loaded | heading, three gate cards; the `next` gate open with its three steps (the legacy's pieces panel is hidden in MVP, AMB-011) | `page.tsx:16-24`; `GatesBoard.tsx:34,53-119` |
| Not ready | step 1 lists to-dos; step 3 "The Sign button appears when step 1 is done." | `:73-86,104` |
| Ready to sign | step 1 done; note input + **Sign as …**; "Still to sign after you" when others remain | `:105-112` |
| Confirm | native confirm with the gate, roles, name and what is approved | `:41` |
| Busy | sign and to-do buttons disabled while a request runs | `:35,80,108` |
| Sign error | red `role="alert"` box with the API text (409 when the documents changed) | `:44,56` |
| Changed | card border warning, badge "changed since signing — sign again", role row with `history` icon and **What changed** | `:13,63,97-99` |
| Partly signed | badge "partly signed"; summary shows one ✓ | `:13,68` |
| Not a role holder | "You (…) hold none of the roles still to sign. Ask …" | `:110` |
| No name | warning box; step 3 reads "You (unknown) hold none of the roles still to sign. Ask …", because `mine` is matched by name and `unknown` holds no role (`gates.ts:21`; `who.ts:10`). The **Sign** button's `me === 'unknown'` guard (`:108`) is a second safety the user does not normally see | `:55,108,110` |
| All signed | every card green "signed", none "sign this next", all collapsed (`next` null) | `gates.ts:27`; `GatesBoard.tsx:34,63` |
| Pieces: current piece — **later release** (hidden in MVP, AMB-011) | legacy: piece row "working on it" with problems or verified text, note + **Accept P2**; the mock state shows only the hide note | `PiecesPanel.tsx:75-86` |
| Loading | route-level skeleton of `(app)/loading.tsx` | `src/app/(app)/loading.tsx:4-21` |
| Error | "This page couldn't load" + Reference + **Try again** | `src/app/(app)/error.tsx:5-14` |
| No workspace | "No workspace is open" + **Open Setup** | `src/components/common/NoWorkspace.tsx:5-14`; `page.tsx:15` |

## 6. API operations

| Method path | Contract `file#operationId` | Trigger (component:line) | Matches x-screen? |
|---|---|---|---|
| GET `/api/gates` | `design.json#gatesGet` | `GatesBoard.tsx:38` (reload after a to-do action) | yes (also names the server-rendered first view) |
| POST `/api/gates` | `design.json#gatesSign` | `GatesBoard.tsx:43` (after the confirm) | yes |
| POST `/api/next` | `overview.json#nextDo` | `GatesBoard.tsx:46-49` (to-do action button) | yes |
| GET `/api/changes?kind=gate&target=&role=` | `overview.json#changesGet` | `ChangesSince.tsx:20` via `GatesBoard.tsx:99` | yes |
| GET `/api/runs?latest=1` | `agents-runs.json#runsList` | `AgentStepButton.tsx:16` via `GatesBoard.tsx:79` | yes (names `GatesBoard.tsx:79`) |
| POST `/api/runs` | `agents-runs.json#runsStart` | `AgentStepButton.tsx:50` via `GatesBoard.tsx:79` | yes ("rendered on the pages listed under GET ?latest") |

- **Later routes (no MVP contract; not invented)**: `POST /api/pieces` (`PiecesPanel.tsx:42,45`) and `POST /api/pieces/accept` (`PiecesPanel.tsx:42,83`). The later `GET /api/pieces` (`src/app/api/pieces/route.ts:9-13`) returns `piecesOverview` but is not called by the page. **Not called in the MVP**: the Pieces panel is hidden (AMB-011, answers Q-MVP-CALLS-LATER).
- AgentStepButton opens a run with a client navigation to `/runs/{id}` (`AgentStepButton.tsx:45`); no extra call.
- Shell-owned calls (not repeated): `GET /api/activity`, `GET /api/runs?finished=`, HealthList POSTs (legacy-analysis §8 conventions).

## 7. Rebuild notes (React 19 + Vite + Spring Boot; what the user sees stays the same)

1. **Server component → load call.** The board's first view is `gatesView(p.ws)` (`page.tsx:21`), exactly what `GET /api/gates` returns (`gates/route.ts:13`). The SPA loads the board with **`gatesGet`**; no gap. Keep its side effect (`writeDesignDocs`, `gates.ts:18`; contract `gatesGet` description).
2. **Pieces panel — Hidden in MVP (AMB-011)**: do not render it and load nothing for it. Its data (`piecesOverview`) and its visibility condition (`loadMapAnalysis(ws)?.confirmed`, `page.tsx:22`) come back with the later `GET /api/pieces`; no view endpoint is added (Q-SCREEN-GATES-SIGNATURES-1 / Q-SCREEN-LOAD item 17 resolved by the hiding).
3. **`router.refresh()`** after a signature or to-do action (`GatesBoard.tsx:43,49`) → re-run the screen's load calls and invalidate the shell's dashboard read, so the sidebar, top bar and My work counts update as in the legacy.
4. **`window.confirm`** (`GatesBoard.tsx:41`) → keep the native confirm with the same text (the user sees the same dialog). If a styled dialog is ever used, it must be `role="alertdialog"` with the same text and OK/Cancel; the mock draws the text in such a box only to show it.
5. **force-dynamic** → `Cache-Control: no-store` on `gatesGet`.
6. **`NoWorkspace` / `(app)/loading.tsx` / `error.tsx`** → same views as a route-level fallback and error boundary.
7. **Links** (`next/link`) → React Router links with the same hrefs (`gates.ts:10-14`; to-do hrefs from `nextstep.mjs`).
8. **Optimistic concurrency**: keep sending the `hash` the person saw (`GatesBoard.tsx:43`); the 409 text tells them to reload (`signoff.mjs:391`). The SPA does not reload by itself, as in the legacy.

## 8. Accessibility and responsive

- One H1; one H2 per gate card and for "Pieces" (`GatesBoard.tsx:65`; `PiecesPanel.tsx:52`). Cards are `section` with `aria-labelledby` (`GatesBoard.tsx:63`; `PiecesPanel.tsx:49`).
- **Fix in the rebuild (no visual change)**: the legacy puts the `h2` **inside** the toggle `button` (`GatesBoard.tsx:64-65`). A heading is not allowed in a button, and the button role hides it from the headings list. The rebuild uses `<h2><button aria-expanded aria-controls>…</button></h2>` with the same look; the mock does this. `aria-controls` points to the steps list.
- **Fix (no visual change)**: the step circles show "✓" or a number only (`:21`); the rebuild adds visually hidden "done" / "step n" text. The mock does this.
- The state is never colour-only: every badge has text; the role rows say "the documents changed since; sign again"; the left border colour repeats the badge.
- Errors `role="alert"` (`GatesBoard.tsx:56`; `ChangesSince.tsx:28`; `PiecesPanel.tsx:58`). The note input has an `aria-label` (`:107`); the pieces note has an sr-only label (`PiecesPanel.tsx:81`); ↑/↓ have `aria-label`s (`:69-70`).
- **1280**: max-w-5xl single column; header summary sits right (`ml-auto`). **768**: same; the header wraps (`flex-wrap`). **375**: the summary wraps under the name; to-do rows wrap their buttons under the text; the legacy `min-w-[14rem]` to-do text (224 px) and `w-56` note (224 px) fit, but the pieces note `min-w-[16rem]` (`PiecesPanel.tsx:82`) would overflow a 375 px card, so the mock uses `min-w-0 sm:min-w-[16rem]`; diff blocks scroll inside their own box.

## 9. Gaps and open questions

- **Q-SCREEN-GATES-SIGNATURES-1** — **resolved by AMB-011 (2026-12-17)**: the panel is hidden in the MVP, so no view endpoint is needed (Q-SCREEN-LOAD item 17). Original finding: *no contract operation returns the pieces panel data or when to show it.* `piecesOverview(p.ws)` and `loadMapAnalysis(p.ws)?.confirmed` are server-rendered (`src/app/(app)/gates/page.tsx:22`). `gatesGet` has neither. The later `GET /api/pieces` (`src/app/api/pieces/route.ts:9-13`) returns `piecesOverview`, and its POSTs are later too. Depends on **Q-MVP-CALLS-LATER**: (A) the panel stays hidden/disabled in the MVP; (B) move `pieces` to MVP, and add the "groups confirmed" flag to a read operation.
- **Q-MVP-CALLS-LATER** — **answered by AMB-011 (2026-12-17)**: `POST /api/pieces` and `POST /api/pieces/accept` from this screen. The Pieces panel is hidden in the MVP (see the note at the top); the routes stay later.
- **Q-W3-NEXTSTEP** (existing): `GatesBoard.tsx:49` is the only baseline caller of `POST /api/next`; this spec uses it as the contract describes.
- **`samePerson`** (REQ-F-GATE-003): returned by `gatesGet` (`signoff.mjs:366`) but not drawn here; the WARN is on the Standard check screen. Not a question; recorded so nobody adds it here.
- **x-screen**: all six operations name this caller; no x-screen gap.
- **Accessible names / heading in button** (§8): legacy markup; the rebuild fixes it without visual change. Recorded for skill 05.
