# Stack & plans — screen spec

> **Slug**: `stack-plans` · **REQ-IDs**: REQ-F-PLAN-001
> **URL**: `/design`
> **Status**: drafted · **Acceptance**: **accepted 2026-12-17 by the PM** — "PM confirms Yes (approval 4 + push choice)" (screens option A; planning chat; recorded by an agent from the PM's words)
> **Baseline**: Worklyn reference `lrep-web` commit `5e92767`, SHA-256 `64e9c36b31844f5e7b7fc6ec41bc0cdba0fd9f7a92754c4134920e525242d3c8` (CR-001). Cites `file:line` only (AMB-009). Paths are relative to the reference root.
> **Mock**: [mock.html](mock.html) (states: `loaded`, `chosen`, `editing`, `risk-register`, `empty`, `not-ready`, `confirm`, `post-error`, `loading`, `error`, `no-workspace`)

## 1. Purpose and persona

- **Purpose**: compare at least two candidate target stacks against facts measured from the legacy, let the Architect choose one (ADR-001), set the build order of the menu groups, and write the sections people own in the five design documents (ADR-001, DEV-PLAN, TEST-PLAN, architecture overview, risk register). The page text says so: "Choose the target stack (ADR-001) and write the development and test plans. PM and architect approve them in the Design sign-off (G2)." (`src/app/(app)/design/page.tsx:18`).
- **Persona**: the **Architect** (only the Architect may choose the stack: `requireRole(ws, by, ['Architect'], …)`, `lrep/lib/design.mjs:290`) and the **PM**, who both sign G2 (`lrep/lib/signoff.mjs:30`). Team members propose candidates, record assessments and write sections. LREP suggests but never scores or picks ("LREP does not score or pick", `src/components/design/DesignWorkbench.tsx:172`; "no AI decision on a stack, CQ3", `lrep/lib/stackbrief.mjs:186`).

## 2. Menu position

| Item | Value | Source |
|---|---|---|
| Section | 2 **Processing** (stage number 2) | `src/lib/server/workspace-adapter.ts:177` |
| Part | **Design** (the part label `Design · done/total` is drawn on Screen designs, the first item of the part) | `workspace-adapter.ts:160-163,185` |
| Label · order | **Stack & plans**, 10th item of Processing (9th in evolve mode, where "12 start questions" is hidden), 3rd of the Design part: after API contracts, before Target architecture | `workspace-adapter.ts:179,185-189` |
| Icon | `architecture` | `workspace-adapter.ts:187` |
| Adornment | none | `workspace-adapter.ts:187` |
| href | `/design` (`hrefFor` → `/<slug>`) | `src/lib/routes.ts:3` |
| Page eyebrow | "Design" | `src/app/(app)/design/page.tsx:16` |

## 3. Route and data loading

`src/app/(app)/design/page.tsx`
- Server component, `dynamic = 'force-dynamic'` (:8); `<title>` "Stack & plans · LREP" (:9; template `src/app/layout.tsx:9-12`).
- `pageState()` (:12); `null` → `<NoWorkspace />` (:13).
- Data: `designView(p.ws)` (:19; `src/lib/server/design.ts:17-42`), passed to the client component `DesignWorkbench` as `initial`. `designView` returns `ready` (menu groups confirmed, `design.ts:19`), `candidates` with `problems` and `assessed` (:36), `facts` (:22), `assessments`, `chosen`/`chosenBy`/`chosenAt` (:37), `briefs` (suggestions per cell and the decision brief, :31), `drafts` (:32), `proposal` (an agent's stack proposal, :33), `harnessMissing` (:35), `groups` in build order (:38), `risks` (:39), `docs` (five documents with sections and problems, :25-29) and `g2` (gate state + preconditions, :40).
- When groups are confirmed, `designView` **writes files** before it reads: it adds the Harness Standard candidates once and refreshes the measured blocks of the documents (`design.ts:21`).
- Every change goes through `POST /api/design`, which answers with a fresh `designView` that replaces the client state (`DesignWorkbench.tsx:119-124`; `src/app/api/design/route.ts:61`). No `router.refresh()`, no searchParams, no redirect, no `notFound()`.

## 4. Elements

### 4.1 Page header (`page.tsx`)

| Element | Behaviour | Source |
|---|---|---|
| Eyebrow "Design" | static | `page.tsx:16` |
| H1 "Target stack & plans" | static (note: the menu label and `<title>` say "Stack & plans") | `:17`, `:9` |
| AgentStepButton **Draft plans with agent** (primary, `smart_toy`) | prompt `/design-plan`, agent `main`, mode `edit` (defaults); see §4.10 | `:17`; `src/components/agents/AgentStepButton.tsx:29` |
| Intro | "Choose the target stack (ADR-001) and write the development and test plans. PM and architect approve them in the Design sign-off (G2)." | `:18` |

### 4.2 Not ready (`DesignWorkbench.tsx:129-131`)

When `ready` is false (menu groups not confirmed): one card "The stack decision starts from the analysis of confirmed menu groups." + link **Confirm the menu groups →** to `/menu-groups`. Nothing else of the workbench is drawn.

### 4.3 Error line and G2 card

| Element | Behaviour | Source |
|---|---|---|
| Error box `role="alert"` (danger surface, pre-line) | text of the last failed `POST /api/design` | `DesignWorkbench.tsx:135` |
| G2 card, left border success (approved) / warning (changed) / info (else); icon `approval` (success when approved, else info) | — | `:137-138` |
| Title "Design sign-off (G2) — signed / documents changed after signing / partly signed / not signed" | from `g2.state` (`approved`/`changed`/`partial`/`unsigned`, `lrep/lib/signoff.mjs:358`) | `:140` |
| Signature line: per role (PM, Architect) "{role}: {by} {at}" + " (outdated)" when not valid, or "—"; then " · N things to finish first" or " · ready to sign" | — | `:141`; roles `signoff.mjs:30,352-355` |
| Button link **Gates & signatures** (icon `draw`), secondary while preconditions remain, primary when ready | link to `/gates` | `:143` |
| Preconditions list (`data-testid="g2-todo"`), numbered | each `gatePreconditions(ws,'G2')` text (pre-line), plus " — {draft why}" when LREP has no draft text for that heading | `:144-154`; `design.ts:40` |
| Row button **Go to the stack choice** (ghost, `arrow_downward`) | precondition mentions stack/candidate/assess; scrolls to the Decision brief heading | `:150,155` |
| Row button **Open {document title}** (ghost, `edit`) | precondition names a document path; selects its tab and scrolls to "4 · Design documents" | `:147,156` |
| Last row "LREP has drafts for N empty sections; they become your text, read them before signing." + **Fill all with drafts** (primary, `edit_note`) | any draft has text; confirm dialog D1 → `POST /api/design {action:'use-drafts'}` | `:160-164` |

### 4.4 Section 1 · Candidate stacks (`DesignWorkbench.tsx:170-215`)

| Element | Behaviour | Source |
|---|---|---|
| H2 "1 · Candidate stacks" + note "At least two. LREP starts with the Harness Standard's candidates … LREP does not score or pick: you compare them against the facts below, and the Architect chooses." | static | `:172` |
| **Add the Harness Standard's candidates** (ghost, `add`) | only when `harnessMissing > 0` → `{action:'add-harness'}` | `:174`; `design.ts:35` |
| **Add candidate** (secondary, `add`) | hidden while the add form is open; opens the add form (§4.5) | `:175` |
| Candidate card (2 columns from `md`), green 2 px border when chosen | one per candidate | `:178-180` |
| · id circle (A, B, …) | candidate id letters (`lrep/lib/design.mjs:116`) | `:183` |
| · name (headline-sm) and line "suggested by the Harness Standard" or "proposed by {addedBy}" · {addedAt} · {assessed}/{facts} facts assessed | — | `:184` |
| · badge **chosen** (success) | chosen candidate | `:185` |
| · definition list Front-end / Back-end / Database / Hosting (value or "—") | `LAYER_LABEL`, `layers` | `:12,187` |
| · notes paragraph | when notes exist | `:188` |
| · **Choose this stack** (primary, compact, `check`) | not chosen; disabled while busy or when `problems` is not empty (title = problems) → `{action:'choose', candidate:id}` | `:191`; problems `design.mjs:279-286` |
| · **Clear choice** (ghost, compact) | chosen; confirm dialog D2 → `{action:'choose', candidate:null}` | `:190` |
| · **Use LREP's suggestions (n)** (secondary, compact, `done_all`; title "Record LREP's suggestion (with its reason) for every fact not assessed yet; …") | not chosen and n > 0 facts with a suggestion and no assessment → `{action:'use-briefs', candidate:id}` | `:192` |
| · **Edit** (ghost, `edit`) / **Remove** (ghost, `delete`) | not chosen; Edit opens the form in place (§4.5); Remove → confirm D3 → `{action:'remove-candidate', id}` | `:181,193` |
| · problems list (muted bullets) | not chosen and problems exist, e.g. "Compare at least two candidate stacks …", "Assess the chosen candidate against every measured fact (n not assessed: …)" | `:195`; `design.mjs:281,284` |
| Card "Proposed by an agent" (dashed, full width, `data-testid="stack-proposal"`) | a proposal exists with untaken candidates: "From `{file}` (the reasoning is in the .md beside it). Taking one adds it here with its assessments, under your name; …"; per row name · "n/m facts assessed" + **Take as candidate** (secondary, `add`) → `{action:'take-proposed', index}`; proposal problems in warning bullets | `:200-212` |
| Empty card "No candidates yet. Typical pairs: keep the legacy language and modernise, or move to the team's standard stack." | no candidates and the add form is closed | `:213` |

### 4.5 Candidate form (`CandidateForm`, `DesignWorkbench.tsx:31-48`)

Used to add (dashed card, submit **Add candidate** → `{action:'add-candidate', …fields}`, `:199`) and to edit (in the card, submit **Save** → `{action:'update-candidate', id, …fields}`, `:181`).

| Field | Placeholder | Source |
|---|---|---|
| Name (label "Name") | "e.g. Next.js + Spring Boot" | `:40` |
| Front-end / Back-end / Database / Hosting (labels) | "Next.js 16" / "Spring Boot 3.4" / "PostgreSQL 16" / "Docker on the current servers" | `:41` |
| Textarea "Notes (team skills, licences, constraints)", 2 rows | — | `:42-44` |
| **Cancel** (ghost; only when cancellable) · submit (primary, `save`), disabled while busy or the name is blank | — | `:45` |

Server-side checks shown in the error box: name required, unique, at least one layer (`design.mjs:112-114`).

### 4.6 Section 2 · Compare against what the legacy measures (`DesignWorkbench.tsx:217-236`)

| Element | Behaviour | Source |
|---|---|---|
| H2 "2 · Compare against what the legacy measures" + note "Each row is measured from the analysis (source on the right). Click a cell to record how the candidate handles it: fits, risk or gap (risk and gap need a reason)." | static | `:218-219` |
| Table (scrolls horizontally inside its card, min width 40 rem); header "Fact" + one column "{id} · {name}" per candidate | — | `:220-222` |
| Fact cell: area (label, uppercase muted), fact text, LREP's brief for the fact (when present), evidence (mono muted) | facts from `stackFacts` (`design.mjs:68-103`: Language, Legacy framework, Database, Size, frameworks, API, Scope, Data) | `:226` |
| Assessment cell (`AssessCell`, `:88-109`), closed: a button showing the fit badge (fits = success, risk = warning, gap = danger) + note, or "— assess"; title "{by} · {at}", or "Chosen stack: clear the choice to change it" when locked (chosen column) | click opens the editor | `:92-96`, `FIT_TONE :13` |
| Assessment cell, open: three toggle buttons **fits / risk / gap**, input (aria-label "Assessment note"; placeholder "note (optional)" for fits, else "what is the risk or gap?"), **Save** (primary) → `{action:'assess', fact, candidate, fit, note}`, **Clear** (only when assessed) → same with `fit:null`, **Cancel** | — | `:98-107`, `:227` |
| Suggestion under the cell (`Suggest`, `:52-60`, dashed, `data-testid="stack-suggestion"`): "Suggested:" (no assessment) or "LREP would say:" (assessment differs), fit badge, note, reason; **Use this** (ghost, `check`) only when not assessed and not locked → `{action:'use-briefs', candidate, facts:[fact]}` | shown when a suggestion exists and no assessment or a different one | `:228` |
| "no LREP rule: assess it yourself" (italic muted) | no suggestion and no assessment | `:229` |
| "Add candidates to fill the columns." | no candidates | `:234` |

### 4.7 Decision brief (`DecisionBrief`, `DesignWorkbench.tsx:62-86`; shown when `briefs` exist and there is at least one candidate, `:238`)

| Element | Source |
|---|---|
| H2 "Decision brief" (id `brief-h`, scroll target) + note (from `briefs.note`: "Suggestions from the measured facts and the Harness Standard. They are not assessments until a person uses or changes them; the Architect scores the ADR dimensions and chooses (no AI decision on a stack, CQ3).") | `:68-69`; `lrep/lib/stackbrief.mjs:186` |
| Table: header "ADR dimension (weight)" + "{id} · {name}" per candidate | `:71-72` |
| Row "Measured facts (your assessment, else the suggestion)": badges "n fits" / "n risk" / "n gap" / "n to assess" (when > 0); "n assessed differently from the suggestion"; **Use suggestions not assessed yet** (ghost, `done_all`; not on the chosen candidate) → confirm D4 → `{action:'use-briefs', candidate}` | `:74-78` |
| One row per dimension "{label} ({weight}%)" with each candidate's brief: Team skill 25 %, Ecosystem, Licence / cost, Performance, Security, Operations / monitoring 15 % each | `:79`; `stackbrief.mjs:177-182` |
| Footer "Score these in the ADR's Decision section (the Harness template: a difference under 10% goes to the PM). The Architect chooses with "Choose this stack" above." | `:83` |

### 4.8 Section 3 · Build order (`DesignWorkbench.tsx:240-251`)

H2 "3 · Build order" + note "One menu group at a time, first to last. It sets the order of DEV-PLAN and the parity cases in TEST-PLAN." Ordered list: position number, group title, group id (mono); **Up** / **Down** (ghost, `arrow_upward`/`arrow_downward`; Up disabled on the first, Down on the last, both while busy) → `{action:'order', order:[ids]}` (`:247`). Groups come from the confirmed menu groups sorted by the saved order (`design.ts:38`).

### 4.9 Section 4 · Design documents (`DesignWorkbench.tsx:253-272`)

| Element | Behaviour | Source |
|---|---|---|
| H2 "4 · Design documents" (id `docs-h`) + note "LREP keeps the measured part current (chosen: {name}). Write the sections marked required; …" | — | `:254-255` |
| Tab list: one tab per document — **ADR-001 Tech stack**, **DEV-PLAN**, **TEST-PLAN** (each with a mono "G2" mark), **Architecture overview**, **Risk register**; each shows a warning badge "n to write" or a green `check_circle` | `role="tablist"`/`role="tab"` + `aria-selected` | `:256-261`; titles `design.ts:14`; G2 docs `design.mjs:33` |
| Tool row: **Fill empty sections with drafts** (primary, `edit_note`; only when the doc has drafts with text) → confirm D5 → `{action:'use-drafts', doc}`; document path (mono); **.md** download (ghost, `download`) → `GET /api/files?path={rel}` | — | `:265` |
| Body: `DocSections` (§4.9.1); for the Risk register tab, `RiskRegister` (§4.9.2) then `DocSections` without the measured block and the Register heading | — | `:266-269` |

Document paths: `docs/design/adr/ADR-001-tech-stack.md`, `docs/design/DEV-PLAN.md`, `docs/design/TEST-PLAN.md`, `docs/design/architecture-overview.md`, `docs/design/risk-register.md` (`lrep/lib/design.mjs:30`). Required sections per document: ADR — Decision, Consequences, Verification; DEV-PLAN — Schedule, Team, Risks and mitigations; TEST-PLAN — Test environments, Coverage targets, Tools; overview — Components and responsibilities, Deployment, Integrations; risk register — Register (`design.mjs:42-48`).

#### 4.9.1 DocSections (`src/components/design/DocSections.tsx`)

| Element | Behaviour | Source |
|---|---|---|
| Measured block card (info left border): button with `lock` icon, "Refreshed by LREP" (overview: "Diagram and tables refreshed by LREP") "— change the inputs, not this text", expand/collapse; open by default; body = Markdown (mermaid diagrams drawn by `MermaidBlock`) | read-only | `DocSections.tsx:43-50`; label `DesignWorkbench.tsx:269`; `src/components/common/Markdown.tsx:24-27` |
| Section card (warning left border when required and empty): H3 heading or "Intro"; badge "required · not written" (warning) / "required" (success); **Write** (empty) / **Edit** (ghost, `edit`); **Delete** (ghost, `delete`; not on required sections) → confirm D6 → `{action:'section', doc, mtimeMs, op:'delete', id}` | — | `:54-76` |
| Body: Markdown, or the hint for the heading (italic muted, e.g. Decision: "Why this candidate: the deciding facts and trade-offs, in a few sentences.") or "Not written yet." | hints `DesignWorkbench.tsx:14-27` | `:77` |
| LREP draft box (dashed, `data-testid="section-draft"`): badge "LREP draft", reason, **Use this draft** (secondary, `edit`; opens the editor with the draft text), draft preview (max 14 rem, scrolls) | empty section with a draft | `:78-83` |
| Editor: heading input (aria-label "Heading"; disabled for required headings), hint, textarea (aria-label "{heading} text", mono, grows with the text), **Cancel** / **Save section** (primary, `save`) → `{action:'section', doc, mtimeMs, op:'update', id, text, heading?}` (an empty text saves the placeholder "_To be written by a person._") | — | `:57-66`, `:29`, `:10` |
| **Add a section here** (small text button between sections) → add card: input (aria-label "New section heading", placeholder "Section heading"), textarea (aria-label "New section text", placeholder "Markdown", 6 rows), **Cancel** / **Add section** (primary, `add`; disabled without a heading) → `{op:'add', after, heading, text}` | — | `:32-38,87-89`, `:30` |
| **Add a section** (ghost) | document has no person section yet | `:93` |

A save whose `mtimeMs` no longer matches the file is refused with 409 and the message "This document changed on disk since you opened it (an agent run or another editor). Reload to see the latest version; your text is still in the editor." in the error box (`src/lib/server/design.ts:49`; `route.ts:62`).

#### 4.9.2 RiskRegister (`src/components/design/RiskRegister.tsx`)

| Element | Behaviour | Source |
|---|---|---|
| Card "Risks LREP can see in the workspace" (`lock`, info border) "— from open decisions, the stack assessment, contracts, parity and the Epic citations" | — | `RiskRegister.tsx:41-42` |
| Measured rows: risk text, source (mono), badge "in register as RISK-nnn" (success) or **Add to register** (secondary, `add`) → `{action:'risk', key}`; empty "None found right now." | — | `:43-54` |
| Register card header: H3 "Register", badge "n risks · m with owner and mitigation" (success when ≥ 10 and all complete, else warning), "Harness Standard: at least 10", **Add a risk** (secondary, `add`) | — | `:58-63` |
| Row: id (mono), risk, "Mitigation: …" or "No mitigation yet" (warning text), " · Owner: …" or " · no owner" (warning text), source (mono); badges "L: {likelihood}", "I: {impact}" (low info, medium warning, high danger), status (closed success, else neutral); **Edit** (ghost) | — | `:67-81`, `LEVEL_TONE :10` |
| Row editor: textarea "Risk" (placeholder "What could go wrong, and what it would cause"), selects Likelihood / Impact (with "—") and Status (open, mitigating, accepted, closed), input "Owner", input "Mitigation" (placeholder "Mitigation: what you will do, and by when"), **Cancel** / **Save risk** (primary, `save`; disabled without risk text) → `{action:'risk', id?, risk, likelihood, impact, owner, mitigation, status}` | — | `:12-31`, `:64,69`; levels/statuses `design.mjs:542-543` |
| Empty "Empty. Add the measured risks above, then the ones only the team knows (people, schedule, vendors, compliance)." | no rows and the editor closed | `:65` |

### 4.10 AgentStepButton (header; `src/components/agents/AgentStepButton.tsx`)

Loads the last run per prompt from `GET /api/runs?latest=1` (shared 3 s cache, `:13-19,39-43`). States: idle **Draft plans with agent** (`:69`); "Starting…" (`:69`); running → "Draft plans with agent: running — open" opens the run (`:60-61`); after success, a click asks to confirm: **Open last result** / **Run draft plans with agent again** / **Cancel** + "Done {when}. Running it again starts a new agent run of the same task." (`:62-67,72`); last-run link "Last run {status} {when}" or "Done {when} · open" (`:73-78`); agents off → disabled + "Agent runs are off · turn them on in Settings" (`:69,71`); error `role="alert"` with a Settings link or **Try anyway** for a usage limit (`:79`). Starting posts `POST /api/runs` `{kind:'agent', agent:'main', mode:'edit', prompt:'/design-plan', ignoreLimit?}` (`:50`) and navigates to `/runs/{id}` (`:45,52`).

### 4.11 Dialogs (browser `window.confirm`)

| ID | Text | Source |
|---|---|---|
| D1 | "Fill every empty section of the design documents with LREP's drafts? They become your text: read and change them before signing G2." | `DesignWorkbench.tsx:163` |
| D2 | "Clear the choice? G2 signatures will no longer match." | `:190` |
| D3 | "Remove candidate {id}?" | `:193` |
| D4 | "Record LREP's suggestions as your assessments for every fact of {id} not assessed yet? Check them in the table above." | `:77` |
| D5 | "Fill the {n} empty sections of {title} with LREP's drafts? They become your text: read and change them before signing G2." | `:265` |
| D6 | "Delete the section "{heading}"?" | `DocSections.tsx:74` |

## 5. States

| State | What the user sees | Source |
|---|---|---|
| Loaded (not chosen) | header, G2 card with preconditions, candidates, facts table with assessments and suggestions, decision brief, build order, documents (ADR tab) | `DesignWorkbench.tsx:133-274` |
| Chosen | chosen card (green border, **chosen** badge, **Clear choice**, no Edit/Remove), its column locked, G2 card "partly signed" or "signed" | `:180,185,190,227`; `:140` |
| Editing | add/edit candidate form, open assessment cell, section editor | `:31-48,98-107`; `DocSections.tsx:57-66` |
| Risk register tab | measured risks + register | `DesignWorkbench.tsx:266-268`; `RiskRegister.tsx:40-89` |
| Empty (ready, no candidates) | "No candidates yet. …", facts table with only the Fact column + "Add candidates to fill the columns."; no decision brief | `:213,234,238` |
| Not ready | single card + "Confirm the menu groups →" | `:129-131` |
| Busy | every action button disabled while a POST runs | `:119-124` (`busy`) |
| Post error | red `role="alert"` box above the G2 card (400, 403, 409 stale edit) | `:135`; `route.ts:26,62` |
| Confirm | browser confirm D1–D6 | §4.11 |
| Loading | route-level skeleton of `(app)/loading.tsx` | `src/app/(app)/loading.tsx:4-21` |
| Error | "This page couldn't load" + Reference + **Try again** | `src/app/(app)/error.tsx:5-14` |
| No workspace | "No workspace is open" + **Open Setup** | `src/components/common/NoWorkspace.tsx:5-14`; `page.tsx:13` |

## 6. API operations

| Method path | Contract `file#operationId` | Trigger (component:line) | Matches x-screen? |
|---|---|---|---|
| GET `/api/design` | `design.json#designGet` | renewal load call (the legacy renders `designView` on the server, `page.tsx:19`) | operation exists and returns exactly `designView`; x-screen reads "none in baseline (server-rendered: design/page.tsx:19 …)" — this screen becomes the caller (Q-SCREEN-STACK-PLANS-1) |
| POST `/api/design` | `design.json#designUpdate` | `DesignWorkbench.tsx:121` (every action: add-candidate, take-proposed, add-harness, update-candidate, remove-candidate, assess, use-briefs, use-drafts, choose, risk, order, section) | yes |
| GET `/api/files?path=` | `platform.json#filesDownload` | `DesignWorkbench.tsx:265` (.md download link) | yes |
| GET `/api/runs?latest=1` | `agents-runs.json#runsList` | `AgentStepButton.tsx:16` via `design/page.tsx:17` | yes (`design/page.tsx:17` is named) |
| POST `/api/runs` | `agents-runs.json#runsStart` | `AgentStepButton.tsx:50` | yes (AgentStepButton callers) |

- `GatesBoard.tsx` and `PiecesPanel.tsx` in `src/components/design/` are **not** used by this page (they belong to Gates & signatures); their calls are not listed here.
- No later route is called from this screen.
- Shell-owned calls (not repeated): `GET /api/activity`, `GET /api/runs?finished=`, HealthList POSTs (legacy-analysis §8 conventions).

## 7. Rebuild notes (React 19 + Vite + Spring Boot; what the user sees stays the same)

1. **Server component → load call.** `designView` (`page.tsx:19`) becomes `GET /api/design` (`designGet`), which returns the same object (`route.ts:13-17`). No gap. Keep its side effect on GET (adds Harness candidates once, refreshes measured blocks, `design.ts:21`) as the contract says, and do not cache it (`Cache-Control: no-store`, from `force-dynamic`).
2. **No workspace**: `designGet` answers 409 "No workspace is open…" (`src/lib/server/guard.ts:30`); the SPA shows the `NoWorkspace` view for that 409, as `page.tsx:13` does.
3. **Client state**: `DesignWorkbench` already replaces its state with the POST response (`:121`); keep this (no refetch needed after a POST). The tab index, open editors and busy flag stay local.
4. **AgentStepButton**: module-level 3 s cache of `GET /api/runs?latest=1` → a shared query; `router.push('/runs/{id}')` → React Router navigation.
5. **`(app)/loading.tsx` / `error.tsx`** → route-level Suspense fallback and error boundary with the same text and **Try again**.
6. **`window.confirm`** D1–D6 → keep a confirm step with the same text; an accessible modal (`role="dialog"`, focus trap, Esc = Cancel) is allowed and shown in the mock (as on 12 start questions); the words and the OK/Cancel choice do not change.
7. **Scroll helpers** (`scrollIntoView` to `brief-h` / `docs-h`, `:155-156`) stay client-side as is.
8. **Mermaid** in the measured block of the architecture overview (`Markdown.tsx:26`) needs the same client-side renderer, loaded locally (127.0.0.1 only, no CDN).
9. **`next/link`** (`/menu-groups`, `/gates`, `/settings`, `/runs/{id}`) → React Router links; the `.md` link stays a plain `<a download>` to `/api/files` (`src/components/ui/Button.tsx` `ButtonLink` with `download`).

## 8. Accessibility and responsive

- One H1 ("Target stack & plans"); H2 per numbered section and the decision brief; H3 per document section and "Register" (`DesignWorkbench.tsx:68,172,218,241,254`; `DocSections.tsx:70`; `RiskRegister.tsx:59`). Markdown `#` renders as H2, so a document never adds an H1 (`Markdown.tsx:16-18`).
- Sections use `aria-labelledby` (`DesignWorkbench.tsx:67,170,217,240,253`). Errors use `role="alert"` (`:135`; `AgentStepButton.tsx:79`).
- Status is never colour-only: fit badges carry the words fits/risk/gap; required sections say "required · not written"; the G2 title states the state in words.
- **Fixes in the rebuild (no visual change)**:
  - The fit buttons in the open assessment cell show the selection only by border and weight (`DesignWorkbench.tsx:100`): add `aria-pressed` (WCAG 4.1.2). The mock does this.
  - The tabs have `role="tab"` + `aria-selected` but no `aria-controls`, no `tabpanel` and no arrow-key movement (`:256-262`): add them (WCAG 4.1.2, 2.1.1). The mock adds `aria-controls` and `role="tabpanel"`.
  - The measured-block toggle has no `aria-expanded` (`DocSections.tsx:45`): add it. The mock does this.
  - Risk-editor selects are named by their key (`aria-label="likelihood"`, `RiskRegister.tsx:15`) inside a visible label "Likelihood": drop the lowercase `aria-label` so the visible label is the name (WCAG 2.5.3). The mock does this.
  - The tables scroll inside their card (`overflow-x-auto`, `:70,220`); make the scroll container focusable with a label (`tabindex="0"`, `role="region"`, `aria-label`) so keyboard users can scroll it (WCAG 2.1.1), as `Markdown.tsx:29` already does for tables. The mock does this.
- Contrast: tokens (text-muted #5f6170 is ≥ 4.5:1 on every surface per the `design/tokens.json` note).
- **1280**: candidates in two columns (`md:grid-cols-2`, `:178`), max-w-6xl; tables fit. **768**: candidates still two columns; the facts and brief tables (min 40 rem) scroll inside their card. **375**: one column of candidate cards; header button wraps under the H1 (`page.tsx:17` `flex-wrap`); tables scroll inside the card; the G2 card text keeps `min-w-[16rem]` and wraps the button below; no page-level horizontal scroll.
- The candidate form's layer fields use `sm:grid-cols-2` (`DesignWorkbench.tsx:41`), but the preset defines no `sm` breakpoint (`design/tailwind.preset.cjs:4-9`; `_shared/tailwind-config.js` screens md/lg/xl/2xl), so the legacy shows one column at every width. The mock keeps one column.

## 9. Gaps and open questions

- **Q-SCREEN-STACK-PLANS-1 (new, minor) — `designGet` x-screen names no caller.** The first view is fully covered by `GET /api/design` (`designGet`, the same `designView` the page renders, `src/app/(app)/design/page.tsx:19`; `src/app/api/design/route.ts:16`), so there is **no load gap**. The contract's `x-screen` reads "none in baseline"; in the renewal this screen is its caller. Add "Stack & plans (renewal load call)" to `x-screen` at the next contract revision; no path, method, field or status changes. Same kind of item as Q-SCREEN-XSCREEN.
- **Q-W3-DESIGNWRITES** (existing): which files each `design` POST action writes is not yet traced; this spec does not depend on it.
- **H1 vs menu label** (not a question): the H1 reads "Target stack & plans" while the menu and `<title>` read "Stack & plans" (`page.tsx:9,17`; `workspace-adapter.ts:187`). Kept as in the legacy.
- **Accessible names and tab semantics** (§8): fixes without visual change, recorded for skill 05.
