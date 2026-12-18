# Runs monitor — screen spec

> **Slug**: `runs-monitor` (nav slug `runs`) · **REQ-IDs**: REQ-F-RUN-002, REQ-F-RUN-004
> **URL**: `/runs` (list) and `/runs/{id}` (one run)
> **Status**: drafted · **Acceptance**: **accepted 2026-12-17 by the PM** — "PM confirms Yes (approval 4 + push choice)" (screens option A; planning chat; recorded by an agent from the PM's words)
> **Baseline**: Worklyn reference `lrep-web` commit `5e92767`, SHA-256 `64e9c36b31844f5e7b7fc6ec41bc0cdba0fd9f7a92754c4134920e525242d3c8` (CR-001). Cites `file:line` only (AMB-009). Paths are relative to the reference root.
> **Mock**: [mock.html](mock.html) (states: `loaded`, `by-group`, `by-group-empty`, `empty`, `list-loading`, `list-error`, `loading`, `error`, `detail`, `detail-running`, `detail-reviewed`, `detail-command`, `detail-copy`, `not-found`)

## 1. Purpose and persona

- **Purpose**: one live list of every run in the workspace — console agent conversations, terminal Claude Code sessions (through the ledger hook) and `lrep` commands — with status, cost, files changed and guardrail blocks, plus a per-menu-group view of agent work. The detail page shows one run's transcript and lets a **person** review the result (accept, or request changes that the agent continues), share a summary with the team, and resolve a run copy that could not merge back. The page says: "Every agent conversation, terminal Claude session and lrep command in this workspace, from the run ledger in `.lrep/runs/`." (`src/components/runs/RunsTable.tsx:70`).
- **Persona**: the Team Lead / developer who watches agent work and spend, and the reviewer who accepts an agent's result (REQ-F-RUN-004; the review records the person's name, `src/components/reviews/RunReview.tsx:29`).

## 2. Menu position

| Item | Value | Source |
|---|---|---|
| Section | **Agents & runs** (`tools: true`, no stage number; folded by default unless the current page is in it) | `src/lib/server/workspace-adapter.ts:199`; `src/components/shell/Sidebar.tsx:88-92` |
| Part | none | `workspace-adapter.ts:201` |
| Label · order | **Runs monitor**, 2nd item of Agents & runs (after Agent console, before Schedule) | `workspace-adapter.ts:200-202` |
| Icon | `monitoring` | `workspace-adapter.ts:201` |
| Adornment | `dot`, tone `info`, pulsing, while any run is running; none otherwise | `workspace-adapter.ts:201`; `src/components/shell/Sidebar.tsx:28-29` (screen readers get ", needs attention" from `adornmentText`, `:33,38`) |
| href | `/runs` (`hrefFor` → `/<slug>`); detail `/runs/{id}` | `src/lib/routes.ts:3` |
| Other entries | activity menu "All runs →" and per-run links (`src/components/activity/ActivityIndicator.tsx:72,87`); live chips (`src/components/activity/LiveChips.tsx:27`); usage-limit alert "Open the stopped run" (`src/components/activity/UsageLimitAlert.tsx:56`); AgentStepButton open/last-run links (`src/components/agents/AgentStepButton.tsx:45,74,77`); RunAllSteps (`RunAllSteps.tsx:28`); Epic page run list (`src/app/(app)/business-jobs-explorer/[id]/page.tsx:63`); Workflow StartAction (`src/components/journey/StartAction.tsx:25,28`); AskClaude "Full transcript" (`src/components/jobs/AskClaude.tsx:65`); ScreenWorkbench (`src/components/screens/ScreenWorkbench.tsx:206,217`) | as cited |

## 3. Route and data loading

### 3.1 List — `src/app/(app)/runs/page.tsx`
- Server component with **no** data loading; renders `<RunsTable />` (:5). `<title>` "Runs Monitor · LREP" (:4). No `dynamic` export (the `(app)` layout is force-dynamic, `src/app/(app)/layout.tsx:13`). No NoWorkspace check: without a workspace the layout redirects to `/setup` (`layout.tsx:17`); if the API still answers 409 the list shows its text as an error line.
- Client data (`RunsTable.tsx:49-53`): `GET /api/runs` and `GET /api/runs/by-group` at once and every 3 s. A by-group failure is ignored ("groups not confirmed yet", :51).
- Derived on the client: filter (:61), running count (:62), today's spend = sum of `costUsd` of runs started today (UTC date, :63), guardrail blocks = sum of `denials.length` (:79).

### 3.2 Detail — `src/app/(app)/runs/[id]/page.tsx`
- Server component, `dynamic = 'force-dynamic'` (:18); title "Run" (:19).
- `readMeta(ws, id)` (:24); no workspace or no meta → `notFound()` (:25) → `src/app/(app)/not-found.tsx`.
- Server data:
  - header: `meta.kind`, `program`, `command`, `source`, `parentId`, `id` (:29-35).
  - run copy: `runCopy(ws, id)` → `{dir, exists, merge}` when the run is not running (:36; `lrep/lib/worktree.mjs:86-88`).
  - for console agent runs only (:38-47): `epicOfTarget(ws, meta.target)` (`src/lib/server/reviews.ts:6-9`), `reviewOfRun(ws, id)` (`lrep/lib/reviews.mjs:158`), `computeState(ws).next` (`lrep/lib/workspace.mjs:400,526-528`), the artifact sentence (:42), the team run-log entry `readRunLog(ws)` (:43; `lrep/lib/runlog.mjs:26`), the last `result` event text cut to 2000 chars as the share draft (:44-45), and `agentsEnabled()` (:46).
- Client data: RunTranscript polls the run (`RunTranscript.tsx:47-63`). The transcript here gets **no** actions (no Approve/Allow buttons, :37).

## 4. Elements

### 4.1 List page (`RunsTable`, `RunsTable.tsx:65-130`)

| Element | Behaviour | Source |
|---|---|---|
| H1 "Runs monitor" + intro (§1) | static | `:69-70` |
| Button **Re-analyze legacy** (secondary, `refresh`) | `POST /api/runs` `{kind:'command', command:'analyze'}`, then opens `/runs/{new id}`; disabled while starting | `:73`, `:55-59` |
| Button **Run quality gate** (primary, `fact_check`) | same with `command:'gate'` | `:74`, `:55-59` |
| Four stat cards (list, label + big number) | "Running now", "Runs recorded" ("—" before load), "Agent spend today" ("$n.nn"), "Blocked by guardrails" | `:78-82` |
| Filter `role="tablist" aria-label="Filter runs"`: tabs **All**, **By menu group**, **Console agents**, **Terminal sessions**, **Commands** (`aria-selected`) | All = every run; Console agents = `source console` + `kind agent`; Terminal sessions = `source cli`; Commands = `kind command`; By menu group = §4.3 | `:84-90`, `:61` |
| Error line `role="alert"` (danger) | `GET /api/runs` or a command start failed | `:91` |
| Footer note (`info` icon) | "Terminal sessions appear through the workspace's ledger hook; their cost isn't reported by hooks, so it shows as —." | `:128` |

### 4.2 Runs table (`:94-126`, inside a card that scrolls horizontally)

| Column | Content | Source |
|---|---|---|
| Status | status dot (tone by status, pulses while running) + label (Running, Done, Failed, Stopped, Interrupted, Idle, Ended) | `:107`; `src/components/agents/types.ts:8-12` |
| What | link to `/runs/{id}`: command "`<program or lrep> <args>`", else the prompt, else "(no prompt recorded)"; under it "n action(s) needed approval" (warning) when there are denials | `:108-111` |
| Who / mode | badge "terminal" (cli), "command", "Claude" or "@agent"; mode badge `plan`/`edit` (edit = warning) | `:112-117` |
| Started | "dd Mon, HH:MM:SS" (en-GB), mono | `:118` |
| Duration (right) | `durationMs`, else `endedAt − startedAt`, as "ns" or "nm ns"; "—" when unknown | `:119`; `types.ts:14-18` |
| Cost (right) | "$n.nn" or "—" | `:120`; `types.ts:20` |
| Files (right) | `filesChanged.length` | `:121` |
| Loading row | "Loading…" before the first answer | `:103` |
| Empty row | "No runs yet. Start one from the Agent Console, or run Claude Code in the workspace terminal." | `:104` |

### 4.3 By menu group (`GroupTable`, `RunsTable.tsx:13-38`)

| Element | Content | Source |
|---|---|---|
| "Loading…" / "Menu groups are not confirmed yet." | no data yet / no groups | `:14-15` |
| Column Group | link title → `/build?group=<id>` + id (mono) | `:23` |
| Column Epic | Epic id + status badge (verified = success, discovered = neutral, else info; `_` shown as space), or "—" | `:24` |
| Column Agent work | "step ×n · …" or "—" | `:25` |
| Columns Runs / Cost / Blocked (right) | runs (+ " (n failed)" in danger), "$n.nn", blocked or "—" | `:26-28` |
| Column Last run | link "step · status label" → `/runs/{id}`, or "—" | `:29` |
| Column Waits on | text, "nothing: verified", or "—" | `:30` |
| Footer | "n agent runs name no group or Epic (see All)." | `:35` |

### 4.4 Detail page header (`[id]/page.tsx:27-35`)

| Element | Source |
|---|---|
| Breadcrumb nav "Runs monitor › {id}" (link back to `/runs`) | `:28-30` |
| H1: command → "`<program or lrep> <args>`"; CLI → "Terminal session"; else "Agent run" | `:32` |
| Badge source (`console` / `cli`, neutral) | `:33` |
| Button link **Open in console** (secondary, compact, `chat`) → `/console?thread=<parentId or id>` | console agent runs only, `:34` |

### 4.5 Run copy card (`src/components/agents/RunCopy.tsx`) — not running and the copy is kept with conflicts (`[id]/page.tsx:36`)

| Element | Source |
|---|---|
| H2 "Changes that could not come back"; text "This run built in its own copy of the workspace … n file(s) came back. These files were changed in the workspace too, differently, and git could not merge them:" + list of conflicting files (mono) | `RunCopy.tsx:23-25` |
| Instructions with the copy folder path (mono) | `:26` |
| **Bring the changes back again** (primary) / **Discard the copy** (secondary), both compact, disabled while busy | `:28-29` |
| Result: `role="status"` "The copy is removed." / "n file(s) still conflict." / "Everything came back (n file(s)); the copy is removed."; error `role="alert"` | `:17`, `:30` |

Action → `POST /api/runs/{id}/copy` `{action:'merge'|'discard'}` (`:16`), then `router.refresh()` (`:18`).

### 4.6 Transcript — RunTranscript (full, no actions)

Same component as on the Agent console ([agent-console §4.5](../agent-console/spec.md)): polling `GET /api/runs/{id}?after=n`, prompt bubble, text, tool cards, output/stderr notes, "Working…", summary bar with "n files changed" → DiffView (revert), usage-limit alert (`src/components/agents/RunTranscript.tsx:38-171`). Without actions there is no **Approve plan** and no **Allow…** button (`:139`, `:161` need `actions`). Command runs have no prompt event (only a `started` status, which is not drawn, and output lines; `src/lib/server/runs.ts:450,453`), so they show their output lines and "exit n · duration" (`:92-93`, `:106-107`, `:122`).

### 4.7 Share with the team (`src/components/agents/ShareRun.tsx`) — console agent run, logged in the run log, not running (`[id]/page.tsx:45`)

| Element | Behaviour | Source |
|---|---|---|
| H2 "Share with the team" + text "The team sees every run in the run log (who, what, files). Add a short summary … Check it first: no secrets or personal data (LREP refuses text that looks like a secret)." | static | `ShareRun.tsx:15-16` |
| Textarea (aria-label "Summary for the team"), 5 rows | pre-filled with the shared summary or the agent's last answer (≤ 2000 chars) | `:9`, `:17`; `[id]/page.tsx:45` |
| **Share summary** / **Share again** (secondary, compact, `send`) | disabled while busy or < 10 chars | `:19-23` |
| `role="status"` "Shared by {name} · {date} — the team sees it after you share your work (Team)."; error `role="alert"` | after sharing / API error | `:24-25` |

Share → `POST /api/runs/{id}/share` `{summary}` (`:21`).

### 4.8 Review of this run (`src/components/reviews/RunReview.tsx`) — console agent runs (`[id]/page.tsx:46`)

| Element | Shown when | Source |
|---|---|---|
| Icon `how_to_reg` + H2 "Review of this run" + step badge (info) + target (link to `/business-jobs-explorer/{id}` when it names an Epic, else mono text) + verdict badge "accepted by {name}" (success) / "changes requested by {name}" (warning) | always; badges when present | `RunReview.tsx:36-41` |
| "Files the agent changed: … / none." + " Accepting also accepts {the spec of JOB-n / the new code of …} as it is now." | always | `:42`; `[id]/page.tsx:42` |
| "Note: …" + link "follow-up run" | a review with a note | `:43` |
| "Review it when the run ends." | running | `:44` |
| Label + textarea "Review note (required to request changes)" (placeholder "What you checked, or exactly what the agent has to change") | done, no review yet | `:45-47` |
| **Accept the result** (primary, `how_to_reg`) | done, no review; disabled while busy | `:49` |
| **Request changes (the agent continues)** (secondary, `edit_note`) | disabled while busy, note blank, or agent runs off | `:50` |
| Error `role="alert"` (pre-wrap) | API error | `:53` |
| "Next step of the renewal ({who}): {what}" (link when it has one) | done and a next step exists | `:54-56` |

Send → `POST /api/reviews` `{run, verdict, note}` (`:29`); a follow-up run id → `router.push('/runs/{followUp}')`, else `router.refresh()` (`:30`).

## 5. States

| State | What the user sees | Source |
|---|---|---|
| Loaded (All) | header, stat cards, tabs, runs table, footer note | `RunsTable.tsx:65-130` |
| Filtered (Console agents / Terminal sessions / Commands) | same table, filtered rows; empty filter shows the empty row | `:61`, `:104` |
| By menu group | GroupTable in place of the runs table | `:93`, `:13-38` |
| By menu group, not confirmed | "Menu groups are not confirmed yet." | `:15` |
| Empty | "No runs yet. Start one from the Agent Console…"; cards show 0 and $0.00 | `:104`, `:79` |
| List loading | "Runs recorded —" and a "Loading…" row | `:79`, `:103` |
| List error | red alert line (API error text, e.g. the 409 no-workspace message) above the table | `:91`; `src/lib/server/guard.ts:30` |
| Starting a command | both header buttons disabled until the new run page opens | `:56-58`, `:73-74` |
| Loading (route) | `(app)/loading.tsx` skeleton | `src/app/(app)/loading.tsx:4-21` |
| Error (route) | "This page couldn't load" + **Try again** | `src/app/(app)/error.tsx:5-14` |
| Detail, agent run done, not reviewed | header with **Open in console**, transcript, share card, review form | `[id]/page.tsx:26-48` |
| Detail, running | live transcript; "Review it when the run ends."; no share card | `RunReview.tsx:44`; `[id]/page.tsx:45` |
| Detail, reviewed and shared | verdict badge, note + follow-up link; share status line; next step line | `RunReview.tsx:40-43,54-56`; `ShareRun.tsx:24` |
| Detail, command run | H1 "lrep gate" (etc.), output, "exit n · duration"; no review, no share | `[id]/page.tsx:32,38`; `RunTranscript.tsx:122` |
| Detail, run copy conflict | warning card with conflicts and two actions | `[id]/page.tsx:36`; `RunCopy.tsx:22-32` |
| Not found | "Page not found" + **Back to dashboard** | `[id]/page.tsx:25`; `src/app/(app)/not-found.tsx:3-10` |

## 6. API operations

| Method path | Contract `file#operationId` | Trigger (component:line) | Matches x-screen? |
|---|---|---|---|
| GET `/api/runs` | `agents-runs.json#runsList` | `RunsTable.tsx:50` (mount, every 3 s `:53`) | yes |
| GET `/api/runs/by-group` | `agents-runs.json#runsByGroup` | `RunsTable.tsx:51` (mount, every 3 s) | yes |
| POST `/api/runs` | `agents-runs.json#runsStart` | `RunsTable.tsx:57` (`{kind:'command', command:'analyze'|'gate'}`) | yes |
| GET `/api/runs/{id}?after=n` | `agents-runs.json#runGet` | `RunTranscript.tsx:53` via `runs/[id]/page.tsx:37` | yes |
| GET `/api/views/runs/{id}` | `renewal-views.json#viewsRun` (renewal-only, AMB-010) | detail page load (replaces the server data of `runs/[id]/page.tsx:36-46`) | yes |
| GET `/api/runs/{id}/diff` | `agents-runs.json#runDiff` | `DiffView.tsx:19` via `RunTranscript.tsx:130` | yes |
| POST `/api/runs/{id}/revert` | `agents-runs.json#runRevert` | `DiffView.tsx:23` | yes |
| POST `/api/runs/{id}/copy` | `agents-runs.json#runCopyAction` | `RunCopy.tsx:16` | yes |
| POST `/api/runs/{id}/share` | `agents-runs.json#runShare` | `ShareRun.tsx:21` | yes |
| POST `/api/reviews` | `agents-runs.json#reviewsRecord` | `RunReview.tsx:29` (`{run, verdict, note}`) | yes |

- All responses are JSON (`application/json`); nothing streams. Live output is polled with `?after=`; the rebuild keeps polling and the content type.
- `GET /api/reviews` (`reviewsGet`) takes `kind`/`target` for an Epic spec or group code; it does **not** return a run's review, so it is not used here; the run's review comes from `viewsRun` (`GET /api/views/runs/{id}`, renewal-only, AMB-010; Q-SCREEN-RUNS-MONITOR-1).
- No later route is called. The **Schedule** item (nav slug `schedule`, `GET /api/schedule`) is a separate, later screen and out of scope here.
- Shell-owned calls (not repeated): `GET /api/activity`, `GET /api/runs?finished=`, HealthList POSTs (legacy-analysis §8 conventions).

## 7. Rebuild notes (React 19 + Vite + Spring Boot; what the user sees stays the same)

1. **List**: already client-side (`RunsTable` is a client component and its page loads nothing), so the list needs no new operation. Keep the 3 s polling of both calls and the client-side filter, running count, spend and blocked sums exactly as `RunsTable.tsx:61-63,79`. Today's spend compares the UTC date (`toISOString().slice(0, 10)`, :63); keep that. The spend sum is a display of Claude spend in USD (see Q-W3-COSTSUM for the server-side sum); the SPA adds the same numbers and shows two decimals.
2. **Detail header** → `runGet` (`GET /api/runs/{id}`) returns `meta`; a 404 renders the same "Page not found" view (replaces `notFound()`, `[id]/page.tsx:25`). The share draft (last `result` event text, `:44`) can be taken from the same response's events, so it needs no new call.
3. **Detail server data not in `runGet`.** `viewsRun` (`GET /api/views/runs/{id}`, renewal-only, AMB-010) returns the review panel data as `runReview` (Epic link of the target, the run's review, the artifact sentence, the renewal next step, `agentsOn`) — Q-SCREEN-RUNS-MONITOR-1; the run-log data that decides whether the share card shows and what was shared, as `share` (only the shared summary, name and time, ADR-002) — Q-SCREEN-RUNS-MONITOR-2; and `copy` = `runCopy()` with whether the run copy folder still **exists** (`meta.copy` and `meta.merge` are in RunMeta, the on-disk check is not) — Q-SCREEN-RUNS-MONITOR-3. It answers 404 for an invalid id or a missing run, like `notFound()`.
4. **`router.refresh()`** after a copy action (`RunCopy.tsx:18`) and after an accept without follow-up (`RunReview.tsx:30`) → re-run the detail load calls (invalidate) so the card disappears and the verdict badge appears. **`router.push('/runs/{id}')`** after a command start (`RunsTable.tsx:57`) and after a change request with a follow-up run (`RunReview.tsx:30`) → `navigate('/runs/{id}')`.
5. **force-dynamic** on the detail page → no caching of its load calls (`Cache-Control: no-store`).
6. **`(app)/loading.tsx` / `error.tsx` / `not-found.tsx`** → route-level Suspense fallback, error boundary and not-found view with the same text.
7. **Links** keep their URLs: `/runs/{id}` (id not encoded, as `RunsTable.tsx:109`), `/build?group=<encoded id>` (`:23`; Build is a later screen — the link stays), `/console?thread=<id>`.

## 8. Accessibility and responsive

- One H1 per view: "Runs monitor" (`RunsTable.tsx:69`), the run title on the detail page (`[id]/page.tsx:32`). H2s on the detail cards (`RunCopy.tsx:23`, `ShareRun.tsx:15`, `RunReview.tsx:37`).
- Breadcrumb is `<nav aria-label="Breadcrumb">` (`[id]/page.tsx:28`). Table headers are `<th>`; status cells carry the word next to the dot, so status is not colour-only; denials carry words.
- **Fix in the rebuild (no visual change)**: the filter uses `role="tablist"`/`role="tab"` (`RunsTable.tsx:84-86`) with no `tabpanel`, no `aria-controls` and no arrow-key movement. Add `aria-controls` to each tab, `role="tabpanel"` with `aria-labelledby` on the table card, and roving `tabindex` + Left/Right keys (ARIA tabs pattern). Add `type="button"` to the tabs. The mock adds the roles and ids.
- **Fix (no visual change)**: the "Started" cell's time text and the stat card numbers are plain text, fine; the list `<ul>` of stat cards keeps its list semantics (`:78`).
- Inputs have names: review note `label for` (`RunReview.tsx:46`), share textarea `aria-label` (`ShareRun.tsx:17`). Errors `role="alert"`; results `role="status"`; transcript `aria-busy` while running.
- **1280**: stat cards in four columns (`lg:grid-cols-4`), full table. **768**: stat cards two columns; table scrolls inside its card (`overflow-x-auto`, `:94`, `:17`), the page does not. **375**: same; the header wraps under the title (`flex-wrap`, `:67`). **Fix (layout only, at 375 px)**: the tab row is `flex gap-xs` without wrapping (`:84`), and the five tab labels are wider than a 375 px screen, which would scroll the whole page (WCAG 1.4.10). The mock adds `flex-wrap` to the tab row and to the header buttons (`:72`); at 768 and 1280 nothing changes.
- Detail: one column, `max-w-5xl` (`[id]/page.tsx:27`); badge row and review buttons wrap (`flex-wrap`); diff and output `<pre>` scroll inside their boxes.

## 9. Gaps and open questions

- **Q-SCREEN-RUNS-MONITOR-1 (new) — no load operation for the run review panel.** `[id]/page.tsx:39-46` computes on the server the Epic of the run's target (`src/lib/server/reviews.ts:6-9`), the run's latest review (`lrep/lib/reviews.mjs:158`), the artifact sentence (`:42`), the renewal's next step (`computeState(ws).next`, `lrep/lib/workspace.mjs:400,526-528`) and `agentsEnabled()`. No contract operation returns a run's review (`reviewsGet` is kind/target only) or `computeState().next` (`nextGet` returns the piece guide's next step, `lrep/lib/nextstep.mjs`, a different value). `agentsEnabled` alone is available from `runsList`. Same options as Q-SCREEN-LOAD (A/B/C). — **Answered (AMB-010, 2026-12-17)**: `viewsRun` (`GET /api/views/runs/{id}`) in `design/contracts/renewal-views.json`.
- **Q-SCREEN-RUNS-MONITOR-2 (new) — no load operation for the run's team log entry.** `[id]/page.tsx:43-45` reads `.lrep/run-log.jsonl` (`readRunLog`, `lrep/lib/runlog.mjs:26`) to decide whether the share card shows and to pre-fill the shared summary, name and time. `runShare` returns the entry only after a share. No read operation returns it. — **Answered (AMB-010, 2026-12-17)**: `viewsRun` (`GET /api/views/runs/{id}`) in `design/contracts/renewal-views.json`.
- **Q-SCREEN-RUNS-MONITOR-3 (new, minor) — run copy "exists" flag.** `[id]/page.tsx:36` shows RunCopy only when `runCopy(ws,id).exists && merge.kept` (`lrep/lib/worktree.mjs:86-88`, `existsSync(dir)`). `runGet`'s RunMeta has `copy` and `merge` (`src/lib/server/runs.ts:81-83`) but not whether the folder still exists, and the state file `.lrep/runs/<id>.copy.json` is not returned. Could be answered together with item 1. — **Answered (AMB-010, 2026-12-17)**: `viewsRun` (`GET /api/views/runs/{id}`) in `design/contracts/renewal-views.json`.
- **Q-W3-COSTSUM** (existing): the by-group `costUsd` sum is a JS double; this screen only displays it with two decimals.
- **Q-W3-CANCELTREE** (existing) does not apply here: this screen has no Stop button (the console has it).
- **Q-SCREEN-AGENT-CONSOLE-3** (new, in the Agent console spec) is the only x-screen gap of the two screens; every operation called here names `runs/page.tsx` or `runs/[id]/page.tsx` in its `x-screen`.
- **Tabs pattern and 375 px tab row** (§8): recorded for skill 05; not a question.
