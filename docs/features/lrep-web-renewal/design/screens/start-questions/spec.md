# 12 start questions — screen spec

> **Slug**: `start-questions` · **REQ-IDs**: REQ-F-START-001, REQ-F-NAV-002 · **URL**: `/renewal-start`
> **Status**: drafted (partly open: the NextStep block, see §9) · **Acceptance**: **accepted 2026-12-17 by the PM** — "PM confirms Yes (approval 4 + push choice)" (screens option A; planning chat; recorded by an agent from the PM's words); the NextStep block keeps its CR-002 open question
> **Baseline**: Worklyn reference `lrep-web` commit `5e92767`, SHA-256 `64e9c36b31844f5e7b7fc6ec41bc0cdba0fd9f7a92754c4134920e525242d3c8` (CR-001). Cites `file:line` only (AMB-009); no flagged or secret-looking value is copied.
> All paths are relative to the reference root. Mock: [mock.html](mock.html).

## 1. Purpose and persona

- **Purpose**: answer the 12 start questions (LREP suggests most answers from the analysis), choose how the renewal is gated (G1/G2 once, or per piece), and see the one next step (`src/app/(app)/renewal-start/page.tsx:13-24`; `src/components/start/StartQuestions.tsx:13`).
- **Personas**: the PM, Team Lead or any named person answers questions (answers are recorded under their name, `StartQuestions.tsx:40`); only the **PM** switches the gates mode (`:35` confirm text; role check in the route, contract `overview.json#startUpdate`).
- Page title: `12 start questions · LREP` (`renewal-start/page.tsx:11`). Eyebrow "Understand", heading **Start: 12 questions, then build** (`:18-19`).

## 2. Menu position

| Item | Value | Source |
|---|---|---|
| Section | **Processing** (phase 2) | `src/lib/server/workspace-adapter.ts:177` |
| Part | **Understand** (part label "Understand · done/total" is shown above the first item of the part, Menu groups & scope) | `:178`, part label `:160-163` |
| Label · order | **12 start questions** · 2nd item of Processing (after Menu groups & scope, before Routes & call chains) | `:178-180` |
| Visibility | only when the project mode is **not** `evolve` | `:179` |
| Icon | `description` | `:179` |
| Adornment | none | `:179` |
| Href | `/renewal-start` | `src/lib/routes.ts:1-3` |

## 3. Route and data loading

- Server component, `dynamic = 'force-dynamic'` (`renewal-start/page.tsx:10`).
- `pageState()` (`:14`); `null` → `<NoWorkspace />` (`:15`).
- `shownNextStep(p.ws, whoAmI(p.ws))` → `NextStep initial` (`:21`; `@/lib/server/views`, `@/lib/server/who`).
- `startView(p.ws)` → `StartQuestions initial` (`:22`; `@lrep/lib/start.mjs`). Shape: `{ once, rows[{n,id,q,decides,answer{text,by,at}|null,suggestion|null}], answered, total }` (`StartQuestions.tsx:9-10`).
- No redirect, `notFound()` or searchParams. Max width `max-w-5xl` (`:17`).
- The 12 questions and what each decides (fixed list): goal/Vision, why/Value, users/Users, scenarios/What comes first, screens/UI scope, interfaces/Interfaces, nfr/Non-functional baseline, constraints/Scope limits, kpi/Success measure, risks/Known risks, stack/Input to ADR-001, approval/Gate signers (`lrep/lib/start.mjs:19-30`).

## 4. Elements

### 4.1 Header (`renewal-start/page.tsx:18-20`)
Eyebrow "Understand"; `h1` "Start: 12 questions, then build"; intro "Answer the 12 questions (LREP suggests most answers from the analysis), sign the Scope sign-off (G1) and the Design sign-off (G2) once, then build sign-in, the menu, and one menu at a time."

### 4.2 Next step (`NextStep`, `renewal-start/page.tsx:21`) — x-open-question: **CR-002**
- **x-open-question: CR-002** (D5, AMB-012). `src/components/build/NextStep` is not in the baseline (also Q-W3-NEXTSTEP). Its markup, text and actions cannot be cited. It is designed after the reference is refreshed without the folder filter and CR-002 is re-checked (sprint-1-tasks task 0; DEV-PLAN S1 hard condition).
- What is fixed: it receives `shownNextStep(ws, whoAmI(ws))` (`:21`), the same data `GET /api/next` returns (`overview.json#nextGet`); any action it takes would go through `POST /api/next` (`overview.json#nextDo`, kinds fixed by the route).
- The mock draws a placeholder box with this note only. It is not designed until the component is available (CR-001 re-check).

### 4.3 Gates mode card (`StartQuestions.tsx:29-37`)

| Element | Behaviour | Source |
|---|---|---|
| Card; 2 px warning border when mode is per piece | | `:29` |
| Title "Gates once (the Harness way)" / "Gates per piece" | by `once` | `:32` |
| Explanation (two texts, by mode) | | `:33` |
| **Switch to gates per piece** (ghost) when once; **Use gates once** (primary) when per piece | opens a confirm dialog (§4.6); on OK `POST /api/start {mode:'per-piece'|'once'}` | `:35` |

### 4.4 Progress row (`StartQuestions.tsx:38-41`)
- "N/12 answered" (headline-sm).
- **Use the N suggestions** (secondary, `done_all`) when open questions have a suggestion; confirm dialog (§4.6), then `POST /api/start {answers:{}, useSuggested:true}`.
- Error line (`role=alert`, danger, pre-line) after a failed POST (`:42`).

### 4.5 Question list (`<ol>`, one card per question, `StartQuestions.tsx:43-77`)

| Element | Behaviour | Source |
|---|---|---|
| Card; 4 px warning left border when not answered | | `:47` |
| Number circle (mono) | `n` | `:49` |
| Question text (headline-sm) | `q` | `:50` |
| "decides" text (muted) | e.g. "Vision" | `:51` |
| Badge: **held** (warning) when the answer is the held marker; `<by> · <at>` (success) when answered; **not answered** (warning) | | `:52`, held marker `:11` |
| Answer (Markdown), or "Held: not known yet, decided later." | when answered | `:64` |
| Suggestion box (dashed border): badge **LREP suggests** (info) + Markdown | when not answered and a suggestion exists | `:65` |
| "Only people know this one." (italic, muted) | no answer, no suggestion | `:66` |
| **Use this** (secondary, `check`) | not answered + suggestion; saves the suggestion | `:68` |
| **Write** / **Change** (ghost, `edit`) | opens the editor prefilled with the answer (not the held marker) or the suggestion | `:69` |
| **Hold** (ghost; tooltip "Not known yet: decide it later") | unless already held; saves the held marker | `:70` |
| Editor: textarea (`aria-label` = question; rows grow with text, min 3) | | `:56` |
| Editor **Cancel** (ghost) · **Save answer** (primary, `save`; disabled when busy or blank) | Save → `POST /api/start {answers:{<id>: text}}`, closes the editor on success | `:57-60`, `:25` |

All POSTs disable the buttons while busy (`:20-24`), replace the data with the response, then `router.refresh()` (`:22`).

### 4.6 Dialogs (browser `window.confirm`)

| Dialog | Text | Source |
|---|---|---|
| Switch to per piece | "Go back to G1 and G2 per piece?" | `StartQuestions.tsx:35` |
| Use gates once | "Sign G1 and G2 once for the whole renewal (after the 12 questions)? Each menu is then checked when it starts. Only the PM can change this." | `:35` |
| Use suggestions | "Save LREP's suggestion as the answer to the N open questions that have one? They are recorded under your name; read and change them before G1." | `:40` |

## 5. States

| State | What the user sees | Source |
|---|---|---|
| Loaded | header, NextStep, gates card, progress, 12 cards | `renewal-start/page.tsx:16-24` |
| Empty (nothing answered) | "0/12 answered", every card warning-bordered with suggestion or "Only people know this one." | `StartQuestions.tsx:47,65-66` |
| All answered | no "Use the N suggestions" button | `:40` |
| Editing a question | textarea + Cancel/Save | `:54-61` |
| Busy | buttons disabled | `:20-24` |
| POST error | red alert line under the progress row (e.g. a name is needed, PM role needed) | `:42` |
| Per-piece mode | warning-bordered gates card, primary **Use gates once** | `:29,35` |
| No workspace | `NoWorkspace` card with **Open Setup** | `renewal-start/page.tsx:15`; `src/components/common/NoWorkspace.tsx:5-14` |
| Loading | route skeleton | `src/app/(app)/loading.tsx:4-20` |
| Error (render) | "This page couldn't load" + **Try again** | `src/app/(app)/error.tsx:5-14` |
| Not in nav (evolve mode) | the page is not in the menu; direct URL still renders (no guard in the page) | `workspace-adapter.ts:179`; `renewal-start/page.tsx:13-24` |

## 6. API operations

| Method path | Contract `file#operationId` | Trigger (component:line) | Matches `x-screen`? |
|---|---|---|---|
| `POST /api/start` (`answers`, `useSuggested`, `mode`) | `overview.json#startUpdate` | `StartQuestions.tsx:22` via `:25` (save), `:35` (mode), `:40` (suggestions), `:59,68,70` | yes (`StartQuestions.tsx:22,25,35,40,59,68,70`) |
| `POST /api/next` (NextStep actions) | `overview.json#nextDo` | NextStep — **component missing**, no line | listed in `x-screen` as missing (Q-W3-NEXTSTEP); x-open-question **CR-002** |
| `GET /api/next` (NextStep load, §7) | `overview.json#nextGet` | server render `renewal-start/page.tsx:21` | `x-screen` "none in baseline"; x-open-question **CR-002** |

Shell-owned calls (not repeated): `GET /api/activity`, `GET /api/runs?finished=`, top-bar HealthList POSTs.

## 7. Rebuild notes (Next.js → React 19 + Vite + Spring Boot; what the user sees does not change)

- **Server-rendered data → SPA load calls**:
  - `startView(p.ws)` → `GET /api/start` (`overview.json#startGet`; `x-screen` already names this page's server render).
  - `shownNextStep(ws, whoAmI(ws))` → `GET /api/next` (`overview.json#nextGet`).
- `router.refresh()` after each POST (`StartQuestions.tsx:22`) → re-run `GET /api/start` and `GET /api/next` (the sidebar part counter also changes).
- `window.confirm` (`:35,40`) → keep a confirm step with the same text; an accessible modal (`role=dialog`, focus trap, Esc = Cancel) is allowed and shown in the mock; the words and the OK/Cancel choice do not change.
- Markdown rendering of answers and suggestions (`src/components/common/Markdown.tsx`) → the same renderer in the SPA (no raw HTML).
- The held marker value (`StartQuestions.tsx:11`) is a data value and must be kept byte-for-byte; the UI shows "held".
- `force-dynamic` → no cache. `NoWorkspace` → shown when `GET /api/start` answers 409.

## 8. Accessibility and responsive

- One `h1`; the gates card title is an `h2` and each question text an `h3` in the mock (the legacy uses styled `div`/`span`, `StartQuestions.tsx:32,50`); same look. Question cards stay an ordered list; the number circle is decorative and the heading carries "Question N:" for screen readers.
- Confirm dialogs in the mock have no added title: the legacy confirm text is the dialog's accessible name.
- Textarea labelled by the question (`aria-label`, `:56`); badges carry words (held / not answered / who · when), not colour only; borders add emphasis only.
- Errors `role=alert`. Confirm dialogs in the mock: `role=dialog`, `aria-modal`, labelled by the confirm text, OK/Cancel buttons.
- 1280 and 768: card header in one row; 375: number + question wrap, "decides" and badge drop to the next line (flex-wrap, as the legacy `:48`). No page scroll.

## 9. Gaps and open questions

- **CR-002 (D5) / Q-W3-NEXTSTEP** — the NextStep block (`renewal-start/page.tsx:6,21`) cannot be designed: the component is missing from the baseline. Q-BASELINE-FILTER was answered by AMB-012 (keep the baseline, raise CR-002), so this element carries x-open-question CR-002. Load data is covered by `GET /api/next`; its actions by `POST /api/next` (both carry CR-002 in the contract). The screen stays partly open until the reference refresh and the CR-002 re-check (sprint-1-tasks task 0).
- **Q-W3-UPCOMING-CALLER (existing)** — `GET /api/decisions/upcoming` may be called by NextStep; not shown here until D5 is resolved.
- No new gap: every citable call matches a contract operation.
