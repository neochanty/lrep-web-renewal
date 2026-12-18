# Owner decisions — screen spec

> **Slug**: `owner-decisions` · **REQ-IDs**: REQ-F-DEC-001, REQ-C-HUMAN-001
> **URL**: `/unknowns-and-decisions` (list) and `/unknowns-and-decisions/{id}` (one decision)
> **Status**: drafted · **Acceptance**: **accepted 2026-12-17 by the PM** — "PM confirms Yes (approval 4 + push choice)" (screens option A; planning chat; recorded by an agent from the PM's words)
> **Baseline**: Worklyn reference `lrep-web` commit `5e92767`, SHA-256 `64e9c36b31844f5e7b7fc6ec41bc0cdba0fd9f7a92754c4134920e525242d3c8` (CR-001). Cites `file:line` only (AMB-009). Paths are relative to the reference root.
> **Mock**: [mock.html](mock.html) (states: `loaded`, `empty`, `no-workspace`, `loading`, `error`, `detail`, `detail-advising`, `detail-resolved`, `not-found`)

## 1. Purpose and persona

- **Purpose**: list every open question that agents raised instead of guessing, and let a **person** record the answer with understanding (pick an option, give the reason, confirm the impact), optionally after asking a read-only advisor. The page text says so: "Only people answer; a blocking question pauses the Epics it affects" (`src/app/(app)/unknowns-and-decisions/page.tsx:44`).
- **Persona**: the decision owner (PM, business owner, security lead) named in the decision's `owner` field. Developers and agents read the result; they do not decide (REQ-C-HUMAN-001; the advisor "never decides; you do", `src/components/pages/DecisionAdvisor.tsx:49`).

## 2. Menu position

| Item | Value | Source |
|---|---|---|
| Section | 2 **Processing** (stage number 2) | `src/lib/server/workspace-adapter.ts:177` |
| Part | **Decide & specify** (part label shows `Decide & specify · done/total`) | `workspace-adapter.ts:160-163,182` |
| Label · order | **Owner decisions**, 5th item of Processing (after Risks & security, before Epics & jobs) | `workspace-adapter.ts:178-183` |
| Icon | `verified_user`; icon tone `danger` while any decision is blocking | `workspace-adapter.ts:182` |
| Adornment | `alert-count` = number of blocking decisions, drawn as "N blocking" (red solid) | `workspace-adapter.ts:165,182`; `src/components/shell/Sidebar.tsx:26-27` |
| href | `/unknowns-and-decisions` (`hrefFor` → `/<slug>`) | `src/lib/routes.ts:3` |
| Other entries | Top bar "N Blocking Unknowns" chip links here when blocking > 0 | `src/components/shell/TopBar.tsx:50-55` |

## 3. Route and data loading

### 3.1 List — `src/app/(app)/unknowns-and-decisions/page.tsx`
- Server component, `dynamic = 'force-dynamic'` (:9); `<title>` "Owner Decisions · LREP" (:8; template `src/app/layout.tsx:9-12`).
- `pageState()` (:12); `null` → `<NoWorkspace />` (:13).
- Data: `p.st.decisions` (:14), split into **outside** (ids in `p.st.outOfScopeDecisions`, :16), **open** (:18) and **resolved/other** (:19). `answerProblem(d)` per row (:30,36; `lrep/lib/decisionassist.mjs:84-93`). `consoleHref('/raise-decision ', 'main', 'edit')` (:45; `src/lib/server/page-data.ts:21-22`).
- No API calls, no searchParams, no redirect.

### 3.2 Detail — `src/app/(app)/unknowns-and-decisions/[id]/page.tsx`
- Server component, `dynamic = 'force-dynamic'` (:11); title "Decision" (:12).
- Looks up `p.st.decisions` by `decodeURIComponent(id)` (:17); no workspace or no decision → `notFound()` (:18), which renders `src/app/(app)/not-found.tsx`.
- Server data: `decisionImpact(ws,id)` (:20; `decisionassist.mjs:26-48`: options, jobs, groups, affects, effect text), `answerProblem` (:21), `suggestedAnswer` only while open (:37; `decisionassist.mjs:56-75`), `docBody(dec.file)` rendered as Markdown (:36), file path `rel(ws, file)` (:35).
- Client data: the advisor loads its threads after mount (`DecisionAdvisor.tsx:24-32`).

## 4. Elements

### 4.1 List page (`page.tsx`)

| Element | Behaviour | Source |
|---|---|---|
| Eyebrow "Decide & specify" | static | `page.tsx:42` |
| H1 "Owner decisions" | static | `:43` |
| Intro | "Where the legacy is unclear or should change, agents ask instead of guessing. Only people answer; a blocking question pauses the Epics it affects." | `:44` |
| Button link "Raise a decision with an agent" (secondary, icon `edit_note`) | **link** to `/console?prompt=%2Fraise-decision+&agent=main&mode=edit`: opens the Agent console with the prompt pre-filled. No API call from this page | `:45`; `page-data.ts:21-22` |
| H2 "Open (n)" + list | open, in-scope decisions; empty text "Nothing waiting for an owner." | `:46-47` |
| H2 "Resolved (n)" + list | only when n > 0 (resolved, deferred, superseded) | `:48` |
| Disclosure "Outside the renewal scope (n)" | `<details>`, closed by default; note text with link "Renewal scope" → `/menu-groups#scope`; rows as below | `:49-55` |

**Row (card) — same for all three lists** (`:20-39`):

| Field / control | Shown when | Source |
|---|---|---|
| Decision id (mono, muted) | always | `:25` |
| Title, link to `/unknowns-and-decisions/{id}` | always | `:26` |
| Badge **Blocking** (danger, solid) | `blocking` and status open | `:27` |
| Badge category (neutral; default `business`) | always | `:28` |
| Badge status (+ " by {resolved_by}"); success, neutral for `superseded` | status ≠ open | `:29` |
| Badge **answer unclear** (warning, solid) | `answerProblem(d)` is not null | `:30` |
| Line "Owner: {owner}" (open) or the recorded decision text (closed) · "affects {list or —}" | always | `:32` |
| Parse errors: `{file}: {errors}` in danger mono | the decision file has errors | `:33` |
| Button link **Understand & decide** (primary, `gavel`) | status open | `:35` |
| Button link **Answer again** (secondary, `edit_note`) | `answerProblem(d)` | `:36` |

### 4.2 Detail page header (`[id]/page.tsx`)

| Element | Source |
|---|---|
| Breadcrumb nav "Owner decisions › {id}" (link back to the list) | `[id]/page.tsx:24` |
| Badges: id (danger soft), Blocking (open + blocking), category, CQ tag (`d.cq`, info), status (resolved = success, superseded = neutral, else warning), answer unclear | `:25-32` |
| H1 = decision title | `:33` |

### 4.3 Decision workbench (`src/components/pages/DecisionWorkbench.tsx`)
Two columns from `lg` (left 2/3, right 1/3), one column below (`:26`).

| Block | Content | Source |
|---|---|---|
| Card "Decision document" (aria-label) | the decision markdown | `:28`; `[id]/page.tsx:36` |
| Card advisor | §4.4 | `:29` |
| Card "What this decision affects" (H2) | effect sentence (danger text when blocking, `decisionassist.mjs:43-45`); **Epics** list: id link → `/business-jobs-explorer/{id}`, title, status badge, "waits on it" badge; **Menu groups** line (" (stays on the legacy)" when out of scope); **Screens and routes** (first 12, "+n"); **Owner**, **Raised** | `:32-39` |
| Card aside, H2 "Record the decision" (open) or "Decision" (closed) | open → §4.5 form; closed → outcome box (decision text; "Resolved/Deferred/Superseded {date} by {name} · advisor consulted (n)") | `:40-42`; `[id]/page.tsx:39-44` |
| Answer-unclear box | warning box with the `answerProblem` text + §4.6 reopen control | `:43`; `decisionassist.mjs:92` |
| File path | mono, muted (`decisions/…md`) | `:44` |

### 4.4 Advisor (`src/components/pages/DecisionAdvisor.tsx`)

| Element | Behaviour | Source |
|---|---|---|
| H2 "Not sure? Ask before you decide" + note "The advisor reads the (masked) legacy and explains. It never decides; you do." | static | `:46-50` |
| Warning "Agent runs are off: turn them on in Settings to use the advisor." | `agentsEnabled` false | `:51` |
| Intro box (no thread yet): text, button **Explain this decision** (primary, `smart_toy`; "Starting…" while busy), text input "…or ask your own question (any language)" | first visit | `:52-60` |
| Thread: one RunTranscript (compact) per run | thread exists | `:61-63` |
| Follow-up form: input (placeholder "Ask a follow-up…" or "The advisor is answering…" while running), **Ask** (secondary, `send`; disabled while running/busy/empty/off), **New brief** (ghost) | thread exists | `:64-68` |
| Error line `role="alert"` | API error text | `:71` |

Ask: `POST /api/decisions/{id}/advise` with `{question}` or `{question, parentId}` for a follow-up (`:40`); then reload threads (`:41`). Finished (`succeeded`) runs are passed up as "consulted" (`:29`; `DecisionWorkbench.tsx:18-19`).

**RunTranscript (compact)** (`src/components/agents/RunTranscript.tsx`): polls `GET /api/runs/{id}?after=n` every 1 s while running, 4 s while idle (:51-61). Shows the prompt bubble with agent and mode badges (:78-86), text as Markdown (:88), no tool cards in compact mode (:90), "Working… n tool calls so far" with a pulsing dot (:113-115), and when done a summary bar: status badge, "turns · duration · cost · model" (:120-121), error text (:123), "**n files changed**" toggle that opens DiffView (:124-130), usage-limit alert (:132-137), and the final answer as Markdown (:167). "Loading run…" / error (:65-66).
**DiffView** (`src/components/agents/DiffView.tsx`), only if the run changed files: loads `GET /api/runs/{id}/diff` (:19); "Revert this run" (:34) → inline confirm box `role="alert"` with optional "Also revert…" checkbox, **Revert** / **Cancel** (:36-46) → `POST /api/runs/{id}/revert` `{all}` (:23); result `role="status"` (:49-54); per-file expandable diff with status badges (:55-74). The advisor runs read-only, so this normally shows nothing.

### 4.5 Record-the-decision form (`src/components/pages/ResolveDecisionForm.tsx`) — the human decision (REQ-C-HUMAN-001)

| Element | Behaviour | Source |
|---|---|---|
| Suggestion box: "Suggested (keeps today's behaviour)" or "Suggested by the agent that raised it: **Option n: text** — why"; button **Use the suggestion** fills choice and reason, the person still submits | open + suggestion exists (none for security when no agent recommendation) | `:36-41`; `decisionassist.mjs:56-75` |
| Fieldset legend "1. Your choice": radio per option "**Option n.** text", plus "Another answer" (or "Your answer" when there are no options) | — | `:42-53` |
| Textarea "What will be done, concretely (who, what changes)" | "Another answer" chosen; ≥ 10 chars | `:54`, `:24` |
| Textarea "2. Why (the reason, or who asked for it)" | ≥ 10 chars | `:56-59`, `:24` |
| Checkbox "3. I understand what this decision changes: {impact lines}" or "3. I read the context and understand what I am deciding." | required | `:60-71` |
| Warning "You have not asked the advisor about this decision…" | no consulted runs | `:72` |
| Preview "Will be recorded as: *Option n: … — Why: …*" | answer + reason present | `:73` |
| Error `role="alert"` | API error | `:74` |
| **Record decision** (primary, `gavel`, submit) | enabled when choice, reason, understood are valid | `:76`, `:24` |
| **Defer with this reason** (secondary, `schedule`; title "Uses the reason above; say until when") | enabled when reason ≥ 10 and understood | `:77` |
| Footer "Recorded with your name [and the n advisor answer(s) you read]. A deferral needs the reason and until when. Agents read the decision at their next session start." | — | `:79` |

Record → `POST /api/decisions/{id}/resolve` `{summary, understood, consulted, expect:'open'}`; Defer → `POST /api/decisions/{id}/defer` `{reason, understood, consulted, expect:'open'}` (`:28`); then `router.refresh()` (`:29`).

### 4.6 Answer again (`src/components/pages/ReopenDecision.tsx`)
Input "Why answer it again" + **Answer again** (secondary, compact; enabled at ≥ 10 chars) → `POST /api/decisions/{id}/reopen` `{why}` → refresh; error `role="alert"` (`:15-21`). Shown only inside the answer-unclear box (`[id]/page.tsx:38`).

## 5. States

| State | What the user sees | Source |
|---|---|---|
| Loaded (list) | heading, Raise link, Open list, Resolved list, Outside disclosure | `page.tsx:40-56` |
| Empty (list) | "Open (0)" + "Nothing waiting for an owner."; Resolved and Outside hidden when 0 | `:47-49` |
| Loading | route-level skeleton of `(app)/loading.tsx` (generic dashboard geometry) | `src/app/(app)/loading.tsx:4-21` |
| Error | "This page couldn't load" + Reference + **Try again** | `src/app/(app)/error.tsx:5-14` |
| No workspace | "No workspace is open" + **Open Setup** (list only; detail → not found) | `src/components/common/NoWorkspace.tsx:5-14`; `page.tsx:13` |
| Not found (detail) | "Page not found" + **Back to dashboard** | `[id]/page.tsx:18`; `src/app/(app)/not-found.tsx:3-10` |
| Detail open, no advisor thread | intro box + form | `DecisionAdvisor.tsx:52-60` |
| Advisor running | transcript with "Working…", follow-up input disabled with "The advisor is answering…" | `RunTranscript.tsx:113-115`; `DecisionAdvisor.tsx:36,65-67` |
| Advisor loading / error | "Loading run…" / red alert text | `RunTranscript.tsx:65-66`; `DecisionAdvisor.tsx:71` |
| Agents off | warning line; Ask/New brief disabled; POST would return 403 | `DecisionAdvisor.tsx:51,66-67`; `src/app/api/decisions/[id]/advise/route.ts:24` |
| Form disabled | Record disabled until all three steps valid; both buttons disabled while busy | `ResolveDecisionForm.tsx:24,76-77` |
| Detail resolved / deferred / superseded | outcome box (green) in place of the form; status badge | `DecisionWorkbench.tsx:42`; `[id]/page.tsx:39-44` |
| Answer unclear | warning badge on list and detail; warning box with reopen control | `page.tsx:30,36`; `DecisionWorkbench.tsx:43` |

## 6. API operations

| Method path | Contract `file#operationId` | Trigger (component:line) | Matches x-screen? |
|---|---|---|---|
| GET `/api/decisions/{id}/advise` | `decide-specify.json#decisionAdviseThreads` | `DecisionAdvisor.tsx:26` (mount, after ask) | yes |
| POST `/api/decisions/{id}/advise` | `decide-specify.json#decisionAdviseAsk` | `DecisionAdvisor.tsx:40` | yes |
| POST `/api/decisions/{id}/resolve` | `decide-specify.json#decisionResolve` | `ResolveDecisionForm.tsx:28` | yes |
| POST `/api/decisions/{id}/defer` | `decide-specify.json#decisionDefer` | `ResolveDecisionForm.tsx:28` | yes |
| POST `/api/decisions/{id}/reopen` | `decide-specify.json#decisionReopen` | `ReopenDecision.tsx:19` | yes |
| GET `/api/runs/{id}?after=n` | `agents-runs.json#runGet` | `RunTranscript.tsx:53` via `DecisionAdvisor.tsx:63` | yes |
| GET `/api/runs/{id}/diff` | `agents-runs.json#runDiff` | `DiffView.tsx:19` via `RunTranscript.tsx:130` | operation exists; x-screen names only `runs/[id]` — this screen's path is missing (Q-SCREEN-OWNER-DECISIONS-2) |
| POST `/api/runs/{id}/revert` | `agents-runs.json#runRevert` | `DiffView.tsx:23` | as above |
| GET `/api/views/decisions` (rebuild first view; renewal-only, no legacy route, AMB-010) | `renewal-views.json#viewsDecisions` | list page load | yes |
| GET `/api/views/decisions/{id}` (rebuild first view; renewal-only, no legacy route, AMB-010) | `renewal-views.json#viewsDecision` | detail page load; again after resolve / defer / reopen (`router.refresh()`) | yes |

- In the legacy the list page makes **no** API call; "Raise a decision" is a link to `/console`. The rebuild loads it with `viewsDecisions` (row above).
- `GET /api/decisions/upcoming` (`decide-specify.json#decisionsUpcoming`) is **not** called by this screen in the baseline; see **Q-W3-UPCOMING-CALLER**. No caller is added here.
- Shell-owned calls (not repeated): `GET /api/activity`, `GET /api/runs?finished=`, HealthList POSTs (legacy-analysis §8 conventions).

## 7. Rebuild notes (React 19 + Vite + Spring Boot; what the user sees stays the same)

1. **Server components → load calls.** The list (`p.st.decisions`, out-of-scope set, `answerProblem`) and the detail header/workbench data (`decisionImpact`, `suggestedAnswer`, `answerProblem`, the markdown body, the file path) are server-rendered. Load calls: `viewsDecisions` (`GET /api/views/decisions`, renewal-only, AMB-010) returns the list split into open / resolved / outside; `viewsDecision` (`GET /api/views/decisions/{id}`, renewal-only, AMB-010) returns one decision with impact, suggestion, answer check, body and file path. `decisionsUpcoming` returns only upcoming decisions and is not a substitute. See Q-SCREEN-OWNER-DECISIONS-1.
2. **`router.refresh()`** after resolve/defer/reopen (`ResolveDecisionForm.tsx:29`, `ReopenDecision.tsx:19`) → re-run the screen's load call (TanStack-style invalidate) so the form turns into the outcome box and the badges update.
3. **`notFound()`** (`[id]/page.tsx:18`) → the SPA shows the same "Page not found" view when the load call returns 404 or no workspace.
4. **force-dynamic** → no caching of the load call (`Cache-Control: no-store`).
5. **`(app)/loading.tsx` / `error.tsx`** → route-level Suspense fallback and error boundary with the same text and **Try again**.
6. **Links** (`next/link`) → React Router links; `/console?prompt=…` keeps the same query (`page-data.ts:21-22`); the id in the detail link is not URL-encoded in the list (`page.tsx:26,35`) though the detail decodes it (`[id]/page.tsx:17`) — keep the same URLs.
7. **Polling**: RunTranscript's 1 s / 4 s timer stays client-side as is.
8. **`<details>`** for "Outside the renewal scope" stays native.

## 8. Accessibility and responsive

- One H1 per view; H2 for Open/Resolved, advisor, affects and decision cards (`page.tsx:46,48`; `DecisionWorkbench.tsx:33,41`; `DecisionAdvisor.tsx:48`).
- Breadcrumb is `<nav aria-label="Breadcrumb">` (`[id]/page.tsx:24`); decision cards are `section`/`aside` with `aria-labelledby` (`DecisionWorkbench.tsx:32,40`).
- **Fix in the rebuild (no visual change)**: the advisor text inputs have only a placeholder (`DecisionAdvisor.tsx:57,65`), the reopen input too (`ReopenDecision.tsx:16`), and the "other answer" textarea (`ResolveDecisionForm.tsx:54`). WCAG 1.3.1/4.1.2 need an accessible name: add `aria-label` with the same words. The mock does this.
- Status is never colour-only: every badge carries text (Blocking, status, answer unclear); the red sidebar count reads "N blocking".
- Errors use `role="alert"`; revert result `role="status"`; the transcript is `aria-busy` while running (`RunTranscript.tsx:74`).
- Contrast: tokens (text-muted #5f6170 is ≥ 4.5:1 on every surface per `design/tokens.json` note).
- **1280**: two columns (2/3 + 1/3), max-w-6xl. **768**: one column, cards stacked; row card wraps its buttons under the text (`flex-wrap`, `page.tsx:22`). **375**: same one column; badge rows wrap; inputs drop their 18rem minimum (the legacy `min-w-[18rem]` on `DecisionAdvisor.tsx:57,65` would overflow a 375 px card — the mock uses `min-w-0 sm:min-w-[18rem]`).

## 9. Gaps and open questions

- **Q-SCREEN-OWNER-DECISIONS-1 (new) — no load operation for decisions.** The list and detail data are computed on the server (`page.tsx:14-19`, `[id]/page.tsx:17-21,36-37`). None of the 86 contract operations returns the decision list, a decision's markdown body, `decisionImpact`, `suggestedAnswer` or `answerProblem`. The SPA cannot render this screen from the contracts alone. Options: (A) add read operations (e.g. a list and a one-decision view) as a documented renewal-only addition outside the legacy parity set; (B) serve the data some other agreed way. Needs a PM/Architect answer before S4. — **Answered (AMB-010, 2026-12-17)**: `viewsDecisions` (`GET /api/views/decisions`) and `viewsDecision` (`GET /api/views/decisions/{id}`) in `design/contracts/renewal-views.json`.
- **Q-SCREEN-OWNER-DECISIONS-2 (new, minor) — x-screen incomplete for run diff/revert.** `runDiff` and `runRevert` list only `runs/[id]`, but the advisor's RunTranscript also renders DiffView (`DecisionAdvisor.tsx:63` → `RunTranscript.tsx:130`). Add this screen (and the console) to their `x-screen`; the operations themselves are correct.
- **Q-W3-UPCOMING-CALLER** (existing): `GET /api/decisions/upcoming` has no baseline caller; this spec adds none.
- **Accessible names** (§8): placeholder-only inputs in the legacy; the rebuild adds labels without visual change. Not a question, recorded for skill 05.
