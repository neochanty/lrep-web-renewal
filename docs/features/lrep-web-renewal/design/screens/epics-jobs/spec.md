# Epics & jobs — screen spec

> **Slug**: `epics-jobs` · **REQ-IDs**: REQ-F-JOB-001, REQ-F-JOB-002
> **URL**: `/business-jobs-explorer` (list) and `/business-jobs-explorer/{id}` (Epic workbench)
> **Status**: drafted · **Acceptance**: **accepted 2026-12-17 by the PM** — "PM confirms Yes (approval 4 + push choice)" (screens option A; planning chat; recorded by an agent from the PM's words)
> **Baseline**: Worklyn reference `lrep-web` commit `5e92767`, SHA-256 `64e9c36b31844f5e7b7fc6ec41bc0cdba0fd9f7a92754c4134920e525242d3c8` (CR-001). This spec cites `file:line` only (AMB-009). All paths are relative to the reference root.
> **Mock**: [mock.html](mock.html) — mock states `loaded`, `empty`, `no-workspace`, `detail`, `detail-edit`, `detail-rule`, `detail-ask`, `detail-compare` (`detail-compare` shows only the hide note: the dialog is not rendered in the MVP).

> **Hidden in MVP (AMB-011)** — on the Epic detail, the **Compare popup** (`src/components/jobs/ComparePopup.tsx`, which calls the later route `GET /api/preview` at `:90-91` and `POST /api/preview` at `:98`) is **not rendered**, and neither is its only entry point, the "Screens of this job" card whose chip buttons open it (`src/components/jobs/JobWorkbench.tsx:99-110`). The MVP does not call `/api/preview`. **Returns** with the later Preview service, when `GET`/`POST /api/preview` (REQ-F-LATER-003) are built in a later release; the route stays later and the MVP stays at 65 route files. Decision: PM, AMB-011 ([questions-log](../../../../../requirements/questions-log.md)).

## 1. Purpose and persona

- **Purpose**: one Epic (job) per confirmed menu group. The list shows each Epic's status (discovered → specified → in progress → implemented → verified), what blocks it, evidence counts, stage badges and live agent work, with one-click agent steps (`src/app/(app)/business-jobs-explorer/page.tsx:50-115`). The detail page is the Epic workbench: the legacy today (OLD, read-only) beside the renewal spec (NEW, edited section by section, by hand or by asking Claude), plus the spec review for G1, change requests, raising a decision and security leads (`src/app/(app)/business-jobs-explorer/[id]/page.tsx:22-74`, `src/components/jobs/JobWorkbench.tsx:16`).
- **Personas**: Epic owner / developer (writes the spec, runs agents); Tech Lead (spec review, `[id]/page.tsx:42`); Security person (dismisses leads, `SecurityLeads.tsx:72`); PM (reads status and blockers).

## 2. Menu position

| Item | Value | Source |
|---|---|---|
| Section | Processing (phase 2) | `src/lib/server/workspace-adapter.ts:177` |
| Part | Decide & specify (label shows `Decide & specify · done/total`) | `workspace-adapter.ts:160-163,182` (part starts at Owner decisions) |
| Label | **Epics & jobs** | `workspace-adapter.ts:183` |
| Order | 2nd item of the part; 6th item of Processing (after Menu groups & scope, 12 start questions, Routes & call chains, Risks & security, Owner decisions; before Legacy coverage) | `workspace-adapter.ts:178-184` |
| Icon | `view_kanban` | `workspace-adapter.ts:183` |
| Adornment | count = number of valid jobs (`validJobs.length`) | `workspace-adapter.ts:183` |
| Href | `/business-jobs-explorer` (`hrefFor` maps only `project-dashboard` specially) | `src/lib/routes.ts:1-3` |
| Page title | list `Renewal Jobs`, detail `Job` (template `%s · LREP`) | `business-jobs-explorer/page.tsx:16`, `[id]/page.tsx:20`, `src/app/layout.tsx:9-12` |

## 3. Route and data loading

**List** — server component, `dynamic = 'force-dynamic'` (`page.tsx:17`).
- `pageState()` → `<NoWorkspace />` when null (`page.tsx:31-32`).
- `evolve = st.project.mode === 'evolve'` (`:34`); G2 signed via `gateState(ws,'G2')` (`:35`); blocking decisions map (`:36`).
- Order: in-scope jobs sorted by `groupStatus(ws)` rank (people's build order, else the legacy menu), then out-of-scope jobs last (`:37-43`).
- Live work `liveWork(ws)` / `liveIndex` per job and group (`:45-46`); open decision ids (`:47`); screens per confirmed group from `loadMapAnalysis` (`:48`); per job `jobEvidence(ws,j)` (`:80`) and `JOB_PROGRESS` (`:103`; values 0/25/50/85/100, `lrep/lib/workspace.mjs:25`).
- No searchParams, no redirect.

**Detail** — server component, `dynamic = 'force-dynamic'` (`[id]/page.tsx:19`).
- `notFound()` when there is no workspace or no job with that id (`:26`).
- `loadJobDoc(ws,id)` (`:27`); `outOfScopeMessage(loadMapAnalysis(ws), group)` (`:29`); `coverage(ws, group).groups[0]` when in scope (`:30`).
- `reviewView(ws,'spec'|'code',id)` (`:42,46,47`); `leadState(ws, group)` (`:52`); `gateState(ws,'G2')` → `buildOpen` (`:53`); `consoleHref('/implement-job <id>','main','plan')` (`:53`); `runsOfEpic(ws,id,group)` (`:55`); `agentsEnabled()` (`:42,51,52,53`).

## 4. Elements

### 4.1 List page header and empty state

| Element | Behaviour | Source |
|---|---|---|
| Eyebrow "Decide & specify" | label-sm uppercase, muted | `page.tsx:51` |
| H1 "Renewal jobs" ("Jobs" in evolve mode) | | `page.tsx:52` |
| Intro text | "One Epic per menu group, moving discovered → … → verified. Its doc in `docs/renewal/jobs/` is the source of truth." | `page.tsx:53` |
| Empty card | "No jobs yet. Confirm the menu groups and LREP creates one Epic job per group…" + primary link **Menu groups** → `/menu-groups` | `page.tsx:54` |
| Order note | "Order of the work: {basis}. A blue chip is an agent working on that job now…" (only when groups exist) | `page.tsx:56` |
| Footer note | info icon + "A job becomes specified only when its decisions are answered or deferred, every rule cites the legacy … REQ-IDs." | `page.tsx:114` |

### 4.2 List row (one Card per job, `<ul>` list)

| Element | Behaviour | Source |
|---|---|---|
| Invalid job file | inset-danger card: `<file>: <errors>` in mono danger text | `page.tsx:59-61` |
| Out-of-scope row | inset card: id, title link (secondary colour), badge **Outside the renewal scope · stays on the legacy** linking `/menu-groups#scope`; no agent steps | `page.tsx:63-75` |
| Order `#n` | tabular label, tooltip = basis | `page.tsx:88` |
| Job id | mono, muted | `page.tsx:89` |
| Title | link → `/business-jobs-explorer/{id}` | `page.tsx:90` |
| Status badge | tones: discovered neutral, specified/in progress info, implemented warning, verified success; `_` shown as space | `page.tsx:19,91` |
| **Blocked by DEC-x** | solid danger badge, link → `/unknowns-and-decisions/{id}` (job decisions that block + blocking decisions that list the job in `affects`) | `page.tsx:76,92` |
| **Waits on DEC-x** | warning badge, link to the decision (open, non-blocking; only when nothing blocks) | `page.tsx:79,93` |
| Evidence problems | danger badge "n evidence problem(s)" | `page.tsx:94` |
| Meta line | `Epic · n screens · ` (when grouped) + `n routes · tables (or "no tables")` + ` · n rules, n citations` | `page.tsx:96` |
| Stage badges | "Spec / Screens / Contract / Build" each with `StageBadge` (neutral not started, info partial, warning review, danger changes, success done; solid info "<working>…" while an agent works) | `page.tsx:97-99`, `src/components/activity/StageBadge.tsx:5-9` |
| Live chips | per running/queued/teammate item: "<doing> <target> · 4m · by"; link → `/runs/{id}` (or `/team` for a teammate, dashed border) | `page.tsx:100`, `src/components/activity/LiveChips.tsx:16-31` |
| Progress bar | `role="progressbar"`, label "<id> progress", value from JOB_PROGRESS, success tone when verified | `page.tsx:103`, `src/components/ui/ProgressBar.tsx:26-34` |
| **Trace** button | AgentStepButton, ghost, icon `account_tree`, mode plan, prompt `/trace-legacy <first route or title>` (`/trace-code <title>` in evolve) | `page.tsx:106` |
| Next-step button | AgentStepButton by status: discovered **Write spec** (`/job-spec id`, edit); specified / in progress **Build with agent** (`/implement-job id`, needs G2); implemented **Run parity with agent** (`/parity group`, needs G2; evolve: **Review with agent**, plan); verified none. Hidden until G2 is signed for needsG2 steps. Secondary variant when blocked and not discovered, else primary. | `page.tsx:20-28,78,107` |

**AgentStepButton** (used on both pages; `src/components/agents/AgentStepButton.tsx`): loads the last run per prompt from `GET /api/runs?latest=1` (shared 3 s cache, `:13-19,39-43`). States: idle label (`:69`); "Starting…" (`:69`); running → "<label>: running — open" opens the run (`:60-61`); after success, a click asks to confirm: **Open last result** / **Run <label> again** / **Cancel** + "Done <when>. Running it again starts a new agent run…" (`:62-67,72`); last-run link "Last run <status> <when>" or "Done <when> · open" (`:73-78`); agents off → disabled + "Agent runs are off · turn them on in Settings" (`:69,71`); error `role="alert"` with Settings link or **Try anyway** for a usage limit (`:79`). Starting posts `POST /api/runs` `{kind:'agent',agent,mode,prompt,ignoreLimit?}` (`:50`) and navigates to `/runs/{id}` (`:45,52`).

### 4.3 Detail page — banners above the workbench

| Element | Shown when | Behaviour | Source |
|---|---|---|---|
| Owner / Reviewer line | grouped job with owner or reviewer | "Owner **x** (drives its agents) · Reviewer **y** · Team" link → `/team` | `[id]/page.tsx:33-35` |
| Legacy coverage banner | grouped, in scope | "Legacy coverage: S of L legacy functions specified[, D dropped by owner decision][, U still missing (G1 waits for them)]." + link **See each function** → `/coverage?group=<group>`; danger styling when U > 0 | `[id]/page.tsx:36-40` |
| Spec review panel | grouped, in scope, not discovered, not evolve | ReviewPanel "Spec review (needed for the Scope sign-off, G1)", who "The Tech Lead" | `[id]/page.tsx:41-43` |
| Spec + code review panels | evolve mode, ungrouped job, not discovered | "Spec review (needed before building)"; code review "(needed for verified)" when implemented/verified | `[id]/page.tsx:44-49` |
| Change request | status in_progress / implemented / verified, in scope | ChangeRequest | `[id]/page.tsx:50` |
| Raise a decision | in scope | RaiseDecision | `[id]/page.tsx:51` |
| Security leads | grouped, in scope, ≥ 1 lead | SecurityLeads | `[id]/page.tsx:52` |
| Agent runs on this Epic | ≥ 1 run | card list: run id link → `/runs/{id}`, step badge, "<started> · <status> · n files", review badge (accepted by x / changes requested by x / not reviewed) | `[id]/page.tsx:54-72` |

**ReviewPanel** (`src/components/reviews/ReviewPanel.tsx`): icon `how_to_reg`, h2 title, state badge (not reviewed yet / accepted / changed since accepted — review again / changes requested, `:15-17,45-47`); last verdict line "… by x · date — note" (`:48`); when changed: ChangesSince "What changed since it was accepted" (`:50`); explanation text (`:51`); "Code reviewed:" file list (`:52`); "LREP's checks must pass before it can be accepted:" problem list (`:53-55`); textarea **Review note (required to request changes)** (`:57-58`); **Accept** (disabled while busy or problems exist, `:60`); **Request changes (agent applies them)** (suffix only when agents are on; disabled without a note, `:61`); follow-up "The agent is applying the changes: follow the run" (`:64`); error `role="alert"` (`:65`). Actions: `POST /api/reviews` then `GET /api/reviews?kind=&target=` then a page refresh (`:34-37`).

**ChangesSince** (`src/components/reviews/ChangesSince.tsx`): ghost toggle button with `aria-expanded` (`:25`); loads on first open `GET /api/changes?kind=&target=[&role=]` (`:20`); "Loading…" (`:29`); not kept note (`:30`); "Nothing changed in the approved text." (`:31`); per file path + badge added/modified/deleted and a coloured diff (max 1500 lines) (`:32-41`); error alert (`:28`).

**ChangeRequest** (`src/components/reviews/ChangeRequest.tsx`): collapsed secondary button **Change request…** (`:15`); open: label "What has to change, and why …", textarea `#cr-reason`, explanation, **Reopen for this change** (disabled below 10 characters) and **Cancel** (`:17-24`); posts `POST /api/jobs/{id}/reopen {reason}` then refreshes (`:22`); error alert (`:25`).

**RaiseDecision** (`src/components/reviews/RaiseDecision.tsx`): ghost compact **Raise a decision about this Epic** (`:15`); open: label "What is unclear?…", input, AgentStepButton **Raise it with agent** (prompt `/raise-decision <id> <text>`, disabled when agents are off or text < 10 chars), **Cancel** (`:17-23`); agents-off note (`:24`).

**SecurityLeads** (`src/components/security/SecurityLeads.tsx`): h2 "Security leads in the legacy code", badge "n of N open" / "all N addressed" (`:36-37`); AgentStepButton **Audit with the agent** `/security-audit <group>` (disabled when agents off, `:38`); explanation (`:40`); one `<details>` per rule (labels from RULES map, open when only one rule), summary "rule label · RULE_ID · count · n open / addressed" (`:9-13,42-48`); "Select the n open" checkbox (`:49`); per lead: checkbox (open only, `aria-label="Select <id>"`), `file:line`, title, finding badge or "dismissed by x: note" (`:50-59`); footer when any open: reason input (aria-label "Why the selected leads are not holes in the new code"), **Dismiss n selected (Security)** (needs a selection and ≥ 10 chars) and a status/alert message (`:65-74`). Posts `POST /api/security/leads {group, ids, note}` (`:70`).

### 4.4 Detail page — JobWorkbench header and readiness

| Element | Behaviour | Source |
|---|---|---|
| Breadcrumb nav | "Renewal jobs" link → list, chevron, job id | `JobWorkbench.tsx:68` |
| H1 title + status badge + Epic badge | status neutral when discovered else info; brand badge "Epic · <group>" | `JobWorkbench.tsx:69-73` |
| File line | `<file> · <status> by <who> on <date>` | `JobWorkbench.tsx:74` |
| Out-of-scope note | `role="note"` with the message | `JobWorkbench.tsx:75` |
| **API contract** link | secondary, → `/contracts/<group>` | `JobWorkbench.tsx:78` |
| **Ask Claude about this job** | opens AskClaude for the whole job | `JobWorkbench.tsx:79,87` |
| **Write spec with agent** / **Update spec with agent** | AgentStepButton `/job-spec id`; discovered (primary) or specified (secondary); in scope | `JobWorkbench.tsx:80` |
| **Build with agent** | `/implement-job <group>`; specified/in progress; in scope; build open (G2 signed or evolve) | `JobWorkbench.tsx:81` |
| **Run parity with agent** | `/parity <group>`; implemented; in scope; build open | `JobWorkbench.tsx:82` |
| **Plan in console** | ghost link → `/console?…` plan URL; not when discovered | `JobWorkbench.tsx:83`, `[id]/page.tsx:53` |
| **.md** download | ghost link → `GET /api/files?path=<file>` with `download` | `JobWorkbench.tsx:84` |
| Readiness card | left border success/warning; text "This job is <status>." / "Ready to be specified." / "Before it can be specified (n)" + reason list; decision badges `DEC-x · status` (warning open, success otherwise) linking to the decision | `JobWorkbench.tsx:89-94` |
| **Mark as specified** | primary, discovered only, disabled until ready | `JobWorkbench.tsx:95` |
| **Back to discovered** | secondary, specified only | `JobWorkbench.tsx:96` |
| Screens of this job — **Hidden in MVP (AMB-011)**: card not rendered | legacy: chip buttons per screen (mono + `difference` icon) open ComparePopup; hint text. Returns with the later `/api/preview` | `JobWorkbench.tsx:99-109` |
| Error alert | `role="alert"`; **Reload** button when the message says "changed on disk" | `JobWorkbench.tsx:112` |
| Flash | `role="status"` success text ("Saved …", "Status: …", "Reloaded from disk.") | `JobWorkbench.tsx:113` |
| Unsaved guard | browser "leave page?" prompt while any section is dirty or a new section is open | `JobWorkbench.tsx:28-35` |

### 4.5 OLD column — "Legacy today · read-only"

Two columns from `xl` (5fr / 7fr), stacked below (`JobWorkbench.tsx:115`).
- Header: `OLD` chip, h2 "Legacy today", "· read-only" (`:117-121`).
- No measured scope card: "No measured scope in this job…" (`:122`).
- Measured section cards: lock icon + "Measured from the legacy · refreshed by lrep analyze", markdown body, scroll at 36 rem (`:123-128`).
- "Code cited by the rules (n)" card; empty hint (`:129-131`); one figure per snippet with id `code-r<rule>`: caption "Rule n" + `file:line` ref, numbered lines, cited lines highlighted (warning surface) (`:133-142`).

### 4.6 NEW column — "Renewal spec"

- Header: `NEW` chip, h2 "Renewal spec", "· n rules · n citations · n REQ-IDs" (`JobWorkbench.tsx:149-153`).
- One **SectionCard** per written section (`:154-159`), and between them **Add section here** (`:169-171`) which opens an inline card: heading input (aria-label "New section heading", max 80), Markdown textarea, **Add section** (disabled without a heading; "Adding…"), **Cancel** (`:160-168`). Delete asks `window.confirm('Delete the section "<heading>"?')` (`:158`).

**SectionCard** (`src/components/jobs/SectionCard.tsx`): left border action (editing) / success (changed) / brand (`:67`).
- View: h3 heading ("Introduction" for the preamble) (`:64,71`); **required** badge (`:72`); **changed by you|Claude · show/hide changes** toggles a line diff (`:73,102`, DiffView `:30-40`); **Edit**, **Add rule** (Behavior today only), **Ask Claude**, **Delete** (optional sections) — all disabled while a new section is open (`:74-79`).
- Body: "Not written yet — <hint>" italic (`:97-98`, hints `src/components/jobs/types.ts:13-18`); Behavior today shows the rule list with error/warning/check icons, messages and **Code ←** anchor to `#code-r<n>` (`:12-28,99`); other sections markdown (`:100`).
- Edit: heading input for optional sections (`:69-70`); hint (`:84`); **Write / Preview** tabs (`role="tablist"`, `:85-87`); textarea auto-sized 8–30 rows (`:90`); for Behavior today a live check "Checked against the legacy as you type · p/n rules pass" via `POST /api/jobs/{id}/check` debounced 500 ms (`:57-62,91`); **Save** ("Saving…") and **Cancel** (confirm "Discard your changes?" when changed) (`:92-95`). Save posts `POST /api/jobs/{id}/sections {op:'update',id,text,heading,mtimeMs}` (`JobWorkbench.tsx:53,157`).

**RuleBuilder** (`src/components/jobs/RuleBuilder.tsx`, opened by Add rule, `SectionCard.tsx:103`): heading "Add a rule" (`:45`); **What a user can do today** (`:46-47`); **Code that does it** (Enter searches) + **Find in legacy** ("Searching…", needs ≥ 2 chars) → `GET /api/legacy/search?q=` (`:36-40,48-52`); hit list buttons `file:line text`, "Not found in n legacy files…", "First 40 matches shown…" (`:53-65`); **Legacy file** and **Line** (digits only) (`:66-71`); composed rule preview checked by `POST /api/jobs/{id}/check` after 350 ms, with error/warning messages or "Found in the legacy at that line." (`:23-34,72-78`); **Add rule** (disabled with errors) and **Cancel** (`:79-82`).

**AskClaude** (`src/components/jobs/AskClaude.tsx`; whole job `JobWorkbench.tsx:87`, one section `SectionCard.tsx:104`): agents off → warning card "Agent runs are off. Turn them on in Settings or the Agent Console…" + **Close** (`:40-44`); else title "Ask Claude · <section>", textarea with placeholder, explanation, **Ask Claude** (disabled when empty) → `POST /api/jobs/{id}/ask {section, instruction}` (`:48-60`); running: pulsing dot "Claude is working…", **Full transcript** link → `/runs/{id}`, last 8 log lines; done "Done. Changes are highlighted below." or "Run <status>"; **Close** (`:61-69`); polling `GET /api/runs/{id}?after=n` every 1.2 s (`:21-38`), then `GET /api/jobs/{id}` to show Claude's changes (`JobWorkbench.tsx:55`); error alert (`:70`).

### 4.7 Dialog — Compare screen (ComparePopup) — **Hidden in MVP (AMB-011)**

**Not rendered in the MVP**; the description below records the legacy behaviour for the later release that brings back `/api/preview`.

`src/components/jobs/ComparePopup.tsx`: full-screen `role="dialog" aria-modal="true"` "Compare old and new screen", Escape closes (`:92,105`).
- Header: h2 "Compare screen", **Screen** select, **Viewport** radiogroup Desktop 1280 / Tablet 820 / Mobile 390, **Check apps**, **Close** (`:10,106-116`).
- Path bar: **Old path**, **New path** inputs, **Remember new path**, badge "new path saved", ":params" warning, error alert (`:117-126`).
- Two panes OLD "Legacy app" / NEW "Renewed app": reachability dot, address, **Reload**, **Open in new tab**, **Change address**; address form "Where the legacy/renewed app runs" + guidance + **Save** / **Cancel**; "not answering" warning; framed page scaled to fit with "<w>px · n%" (`:14-78,127-132`); "Checking both apps…" while loading (`:131`).
- **Later route**: it reads and writes `/api/preview` (`:90-91,98`), which is not an MVP route and has no contract. Per AMB-011 the dialog and its entry card are hidden in the MVP; see §9.

## 5. States

| State | What the user sees | Source |
|---|---|---|
| Loaded (list) | rows as §4.2 | `page.tsx:57-113` |
| Empty (list) | "No jobs yet…" card + **Menu groups** | `page.tsx:54` |
| Loading | server-rendered: no skeleton in the legacy; client widgets show "Starting…", "Saving…", "Adding…", "Searching…", "Loading…", "Checking both apps…", "Claude is working…" | see §4 |
| Live work | blue chips, solid "<working>…" stage badges; page refreshes every 5 s while any live item exists | `page.tsx:55,97-101`, `AutoRefresh.tsx:7-13` |
| Error (list row) | invalid job file card | `page.tsx:59-61` |
| Error (actions) | `role="alert"` messages in each widget; conflict "changed on disk" + **Reload** | `JobWorkbench.tsx:112` |
| No workspace | NoWorkspace: H1 "No workspace is open", text, **Open Setup** → `/setup` (list); detail → 404 | `page.tsx:32`, `src/components/common/NoWorkspace.tsx:5-14`, `[id]/page.tsx:26` |
| Not found | unknown job id → Next.js 404 | `[id]/page.tsx:26` |
| Out of scope | list: inset row with scope badge; detail: note, no agent steps, no review/change/decision/leads | `page.tsx:63-75`, `[id]/page.tsx:41-52`, `JobWorkbench.tsx:75,80-82` |
| Before G2 | list hides Build / parity steps; detail hides Build / parity buttons | `page.tsx:77-78`, `[id]/page.tsx:53`, `JobWorkbench.tsx:81-82` |
| Agents off | step buttons disabled with Settings link; AskClaude warning card; RaiseDecision note; Audit disabled | `AgentStepButton.tsx:69-71`, `AskClaude.tsx:40-44`, `RaiseDecision.tsx:21,24`, `SecurityLeads.tsx:38` |
| Running step | "<label>: running — open" | `AgentStepButton.tsx:60-61` |
| Dirty edit | leave-page prompt; other sections' buttons disabled while adding | `JobWorkbench.tsx:28-35`, `SectionCard.tsx:75-78` |

## 6. API operations

Shell-owned calls (`GET /api/activity`, `GET /api/runs?finished=`, the HealthList POSTs) are made by the `(app)` layout on every page and are not repeated here.

| Method path | Contract#operationId | Trigger (component:line) | Matches x-screen? |
|---|---|---|---|
| GET `/api/runs?latest=1` | agents-runs.json#runsList | `AgentStepButton.tsx:16` (list `page.tsx:106-107`; detail `JobWorkbench.tsx:80-82`, `RaiseDecision.tsx:21`, `SecurityLeads.tsx:38`) | yes |
| POST `/api/runs` | agents-runs.json#runsStart | `AgentStepButton.tsx:50` | yes |
| GET `/api/runs/{id}?after=` | agents-runs.json#runGet | `AskClaude.tsx:26` | yes |
| GET `/api/reviews?kind=&target=` | agents-runs.json#reviewsGet | `ReviewPanel.tsx:36` | yes |
| POST `/api/reviews` | agents-runs.json#reviewsRecord | `ReviewPanel.tsx:34` | yes |
| GET `/api/changes?kind=&target=` | overview.json#changesGet | `ChangesSince.tsx:20` (via `ReviewPanel.tsx:50`) | yes |
| POST `/api/jobs/{id}/reopen` | decide-specify.json#jobReopen | `ChangeRequest.tsx:22` | yes |
| POST `/api/security/leads` | understand.json#securityLeadsDismiss | `SecurityLeads.tsx:70` | yes |
| GET `/api/jobs/{id}` | decide-specify.json#jobGet | `JobWorkbench.tsx:54` (Reload), `:55` (after Claude) | yes |
| POST `/api/jobs/{id}/sections` | decide-specify.json#jobSectionEdit | `JobWorkbench.tsx:53` (update/add/delete, `:157-158,165`) | yes |
| POST `/api/jobs/{id}/status` | decide-specify.json#jobSetStatus | `JobWorkbench.tsx:56` | yes |
| GET `/api/files?path=` | platform.json#filesDownload | `JobWorkbench.tsx:84` (download link) | yes |
| POST `/api/jobs/{id}/ask` | decide-specify.json#jobAsk | `AskClaude.tsx:56` | yes |
| POST `/api/jobs/{id}/check` | decide-specify.json#jobCheckEvidence | `SectionCard.tsx:60`, `RuleBuilder.tsx:31` | yes |
| GET `/api/legacy/search?q=` | understand.json#legacySearch | `RuleBuilder.tsx:39` | yes |
| GET `/api/preview` | **none — later route; not called in the MVP (AMB-011)** | `ComparePopup.tsx:90-91` | n/a — hidden in MVP (AMB-011) |
| POST `/api/preview` | **none — later route; not called in the MVP (AMB-011)** | `ComparePopup.tsx:98` | n/a — hidden in MVP (AMB-011) |

15 contract operations; the 2 `/api/preview` calls are not made in the MVP because the Compare popup is hidden (AMB-011). The route stays later, with no MVP contract.

## 7. Rebuild notes (React 19 + Vite + Spring Boot; same user-visible result)

- **Server components → load calls.** The SPA must fetch what the Next.js pages compute on the server:
  - Detail job doc (`[id]/page.tsx:27`) → `GET /api/jobs/{id}` (jobGet). Its `data` carries owner/reviewer/group/status (JobData, `additionalProperties`), so the owner line and the `notFound` case (404 "No job <id>") come from it.
  - Spec/code review initial (`[id]/page.tsx:42,46,47`) → `GET /api/reviews?kind=spec|code&target=<id>` (reviewsGet).
  - Security leads initial (`[id]/page.tsx:52`) → `GET /api/security/leads?group=` (securityLeadsGet).
  - `agentsEnabled()` → `GET /api/runs?latest=1` returns `agentsEnabled` (already fetched by AgentStepButton); G2 state (`buildOpen`) → `GET /api/gates` (gatesGet) or `GET /api/design` (designGet, which carries the G2 state).
  - List page data (jobs with errors, out-of-scope set, blocking/open decisions, work order and stage badges from `groupStatus`, live work per job, screens per group, `jobEvidence`) — `page.tsx:31-48,76-82` → `viewsJobs` (`GET /api/views/jobs`, renewal-only, AMB-010). It returns the rows in page order with a typed `kind` (`invalid` / `outOfScope` / `job`) and the derived `blockers`, `waiting`, `next`, `groupStatus`, `now` and `liveCount` (AutoRefresh). The SPA builds the Trace prompt from `routes` and `title` (`page.tsx:106`). See Q-SCREEN-EPICS-JOBS-1.
  - Coverage banner (`coverage(ws, group)`, `[id]/page.tsx:30`) → `viewsCoverage` (`GET /api/views/coverage?group=<group>`, renewal-only, AMB-010), called only when the job is grouped and `outOfScope` is null; the banner uses `groups[0].summary`. See Q-SCREEN-EPICS-JOBS-2.
  - Out-of-scope message (`[id]/page.tsx:29`) and the "Agent runs on this Epic" list (`runsOfEpic`, `[id]/page.tsx:55`) → `viewsJob` (`GET /api/views/jobs/{id}`, renewal-only, AMB-010): `outOfScope` (message or null) and `runs` (id, step, status, startedAt, filesChanged, review verdict and by). See Q-SCREEN-EPICS-JOBS-3.
- **`router.refresh()`** (ReviewPanel `:37`, ChangeRequest `:22`, AutoRefresh) → re-run the page's load queries (e.g. TanStack Query invalidation). **AutoRefresh** (`page.tsx:55`): poll the list query every 5 s only while live items exist.
- **`router.push('/runs/{id}')`** (AgentStepButton `:45`) → React Router `navigate`.
- **`notFound()`** (`[id]/page.tsx:26`) → render the app's 404 view when jobGet returns 404 or there is no workspace (409 NoWorkspace).
- **force-dynamic** → no HTTP caching of the load calls (`Cache-Control: no-store`); keep AgentStepButton's 3 s in-memory share of `?latest=1` (`AgentStepButton.tsx:12-19`).
- **`window.confirm`** (delete section, discard edit) and **`beforeunload`** stay as browser dialogs; the SPA adds the same prompt on in-app navigation (React Router blocker) so leaving a dirty section behaves as a full page leave did.
- **`consoleHref`** (server helper) → build the same `/console?…` URL on the client.
- **Later route**: ComparePopup depends on `/api/preview` (later). **Hidden in MVP (AMB-011)**: do not render the "Screens of this job" card or the dialog, and make no `/api/preview` call. Both return with the later Preview service.

## 8. Accessibility and responsive

- One H1 per view (list: "Renewal jobs"; detail: job title; NoWorkspace: "No workspace is open"); h2 for OLD/NEW, review, leads, runs; h3 per section card.
- Breadcrumb `<nav aria-label="Breadcrumb">`; list is a `<ul>`; progress bars have `role="progressbar"` with label and value text; status is text in badges (never colour only); "Blocked by", "Waits on" are words.
- Every input has a visible label or `aria-label` (review note, change reason, decision question, lead reason, section heading/text, rule fields, compare paths/select); tabs use `role="tablist"/"tab"` with `aria-selected`; toggles use `aria-expanded`; errors `role="alert"`, results `role="status"`.
- Compare dialog (later release; hidden in MVP, AMB-011): `role="dialog" aria-modal="true"`, labelled, Escape closes, focus moves into it and returns to the chip; viewport choice is a `radiogroup`.
- Focus ring: `:focus-visible` 2 px action outline (`src/styles/globals.css:29-33`). Contrast via tokens (text-muted ≥ 4.5:1, `design/tokens.json` note on `text-muted`).
- **1280**: sidebar + one column; workbench columns stack (two columns from `xl` 1536 as in the legacy). **768**: same, actions wrap. **375**: sidebar drawer; row actions wrap under the text; the legacy's `min-w-[16rem]`/`min-w-[20rem]` (lead reason input, `SecurityLeads.tsx:67`) become `min-w-0` below `md` so nothing scrolls horizontally; code snippets and diffs scroll inside their own box.

## 9. Gaps and open questions

- **Q-MVP-CALLS-LATER** — **answered by AMB-011 (2026-12-17)**: ComparePopup calls `GET`/`POST /api/preview` (later). The popup and its entry card are hidden in the MVP (see the note at the top); no contract; the route stays later.
- **Q-W3-MANIFEST** (existing): `POST /api/jobs/{id}/status` side effect (menu manifest) — no visible change on this screen.
- **Q-SCREEN-EPICS-JOBS-1 (new)** — *No contract operation returns the Epics list.* The list page is server-rendered from `pageState().st.jobs`, `outOfScopeJobs`, `blocking`, `decisions`, `groupStatus(ws)`, `liveWork(ws)`, `loadMapAnalysis(ws)` and `jobEvidence(ws,j)` (`src/app/(app)/business-jobs-explorer/page.tsx:31-48,76-82`). None of the 86 operations returns this list (there is no `GET /api/jobs`); `GET /api/runs/by-group` gives only agent work per group. The SPA cannot draw the list without a new read operation (e.g. `GET /api/jobs` returning the same derived rows), which would be an addition to the 65-route parity set. Needs a PM/Architect decision. — **Answered (AMB-010, 2026-12-17)**: `viewsJobs` (`GET /api/views/jobs`) in `design/contracts/renewal-views.json`.
- **Q-SCREEN-EPICS-JOBS-2 (new)** — *No contract operation returns the per-group legacy coverage summary.* The Epic page banner uses `coverage(ws, group).groups[0].summary` (`[id]/page.tsx:30,36-40`) server-side; there is no coverage route in the baseline (same root as the Legacy coverage screen, CR-001 item 3). Options: a read operation shared with the Legacy coverage screen, or hide the banner. — **Answered (AMB-010, 2026-12-17)**: `viewsCoverage` (`GET /api/views/coverage?group=`) in `design/contracts/renewal-views.json`.
- **Q-SCREEN-EPICS-JOBS-3 (new)** — *Out-of-scope message and "Agent runs on this Epic" have no load operation.* `outOfScopeMessage(loadMapAnalysis(ws), group)` (`[id]/page.tsx:29`) and `runsOfEpic(ws,id,group)` with review verdicts (`[id]/page.tsx:55-72`) are server-only. `GET /api/runs` lists runs but not the Epic matching or review verdict; `GET /api/runs/by-group` is per group, not per run. Options: extend `jobGet` with `outOfScope` and `runs` (a contract change), or add a read operation. — **Answered (AMB-010, 2026-12-17)**: `viewsJob` (`GET /api/views/jobs/{id}`) in `design/contracts/renewal-views.json`.
