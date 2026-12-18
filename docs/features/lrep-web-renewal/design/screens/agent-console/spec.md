# Agent console — screen spec

> **Slug**: `agent-console` (nav slug `console`) · **REQ-IDs**: REQ-F-RUN-001, REQ-F-RUN-002, REQ-F-RUN-003
> **URL**: `/console`, with optional query `?thread=<run id>` (open one conversation) or `?prompt=<text>&agent=<name>&mode=plan|edit` (start with a pre-filled composer, built by `consoleHref`, `src/lib/server/page-data.ts:21-22`)
> **Status**: drafted · **Acceptance**: **accepted 2026-12-17 by the PM** — "PM confirms Yes (approval 4 + push choice)" (screens option A; planning chat; recorded by an agent from the PM's words)
> **Baseline**: Worklyn reference `lrep-web` commit `5e92767`, SHA-256 `64e9c36b31844f5e7b7fc6ec41bc0cdba0fd9f7a92754c4134920e525242d3c8` (CR-001). Cites `file:line` only (AMB-009). Paths are relative to the reference root.
> **Mock**: [mock.html](mock.html) (states: `new`, `prefilled`, `thread`, `running`, `diff-revert`, `agents-off`, `claude-missing`, `send-error`, `run-loading`, `loading`, `error`, `no-workspace`)

## 1. Purpose and persona

- **Purpose**: talk to Claude Code inside the open workspace with the team's agents, skills and guard hooks. A person starts in **Plan** mode (Claude reads and proposes), approves the plan, and only then lets the agent edit files; every run is logged, can be stopped, and its file changes can be reviewed and reverted. The page says so: "Runs Claude Code in this workspace with your team's agents, skills and guard hooks. Start in **Plan** mode: Claude reads and proposes, you approve, then it edits." (`src/components/agents/AgentConsole.tsx:149`).
- **Persona**: the developer or lead who drives agent work (spec writing, implementation, code review). Other screens send people here with a pre-filled prompt (Owner decisions "Raise a decision", the Epic page's plan link) and the run page sends them back with "Open in console" (§2).

## 2. Menu position

| Item | Value | Source |
|---|---|---|
| Section | **Agents & runs** (`tools: true`, no stage number; folded by default unless the current page is in it) | `src/lib/server/workspace-adapter.ts:199`; `src/components/shell/Sidebar.tsx:88-92` |
| Part | none | `workspace-adapter.ts:200` |
| Label · order | **Agent console**, 1st item of Agents & runs (before Runs monitor and Schedule) | `workspace-adapter.ts:200-202` |
| Icon | `smart_toy` | `workspace-adapter.ts:200` |
| Adornment | none | `workspace-adapter.ts:200` |
| href | `/console` (`hrefFor` → `/<slug>`) | `src/lib/routes.ts:3` |
| Other entries | "Raise a decision with an agent" → `/console?prompt=%2Fraise-decision+&agent=main&mode=edit` (`src/app/(app)/unknowns-and-decisions/page.tsx:45`); Epic page plan link `consoleHref('/implement-job <id>', 'main', 'plan')` (`src/app/(app)/business-jobs-explorer/[id]/page.tsx:53`); run page "Open in console" → `/console?thread=<parentId or id>` (`src/app/(app)/runs/[id]/page.tsx:34`); "Agent Console" link in AskClaude's agents-off note (`src/components/jobs/AskClaude.tsx:42`) | as cited |

## 3. Route and data loading

`src/app/(app)/console/page.tsx`

- Server component, `dynamic = 'force-dynamic'` (:10); `<title>` "Agent Console · LREP" (:9; template `src/app/layout.tsx:9-12`).
- `workspacePath()` unset → `<NoWorkspace />` (:13). (The `(app)` layout normally redirects to `/setup` first, `src/app/(app)/layout.tsx:17`.)
- Server data passed as props:
  - `evolve` = `pageState()?.st.project.mode === 'evolve'` (:14). It changes the first suggestion card (`AgentConsole.tsx:152`) and the Edit-mode footer text (`:216`).
  - `claude = { bin: claudeBin(), version, error }` from a real `claude --version` probe (:15-16; `src/lib/server/claude-version.ts:7-21`, 4 s timeout, cached 60 s; `src/lib/server/config.ts:31`). Used only by the "Agent runs are off" banner (`AgentConsole.tsx:29-51`).
- `AgentConsole` is wrapped in `<Suspense>` (:16) because it reads `useSearchParams()` (`AgentConsole.tsx:55`).
- Client data after mount (`AgentConsole.tsx:76-81`): `GET /api/agents` once (:77, errors ignored); `GET /api/runs` at once and every 3 s (:68-74,78-79); keeps only `source === 'console' && kind === 'agent'` runs (:71) and the `agentsEnabled` flag (:72).
- Query parameters read once on mount: `thread` (:59), `agent` (default `main`, :60), `mode` (`edit`/`plan`, else none, :62), `prompt` (:63).
- URL updates with `router.replace('/console?thread=<root>', { scroll: false })` after a start (:99), on picking a conversation (:127) and on **New** (`/console`, :121). No redirect, no `notFound`.

## 4. Elements

### 4.1 Layout (`AgentConsole.tsx:115-222`)

Full-height grid under the top bar (`h-[calc(100vh-var(--size-topbar))]`), two columns from `lg` (1280 px): Conversations 18 rem + Conversation; one column below `lg`, where the Conversations list is **hidden** (`hidden … lg:flex`, :116-118).

### 4.2 Conversations panel (`aside aria-label="Conversations"`, :118-140)

| Element | Behaviour | Source |
|---|---|---|
| H2 "Conversations" | static | `:120` |
| Button **New** (secondary, compact, `chat`) | clears the thread, URL → `/console` | `:121` |
| Empty text "No conversations yet." | no console agent runs | `:124` |
| Conversation row (button, `aria-current="true"` when open) | one per thread: runs grouped by `parentId` chain to their root, newest last activity first (`threads()`, :17-26). Click → open thread, mode back to the thread's own, URL `?thread=<id>` | `:125-138` |
| — status dot | tone and label of the last run (`runTone`/`runLabel`: Running, Done, Failed, Stopped, Interrupted, Idle, Ended); pulses while running; `role="img"` with the label | `:130`; `src/components/agents/types.ts:8-12`; `src/components/ui/StatusDot.tsx:6-14` |
| — first prompt (truncated, bold) | `t.runs[0].prompt` | `:131` |
| — meta line (mono) | "Claude" or "@agent" · "n turn(s)" · last start "dd Mon, HH:MM" (en-GB) | `:133-135` |

### 4.3 Conversation area (`section aria-label="Conversation"`, :143-177)

| Element | Shown when | Source |
|---|---|---|
| "Agent runs are off" banner (§4.6) | `agentsEnabled` false | `:145` |
| Start view: H1 "What should we work on?" + intro (§1) | no thread open | `:146-149` |
| Four suggestion cards (button): badge agent ("Claude" or "@agent", brand), badge "can edit" (warning) or "plan only" (neutral), prompt in mono. Click fills agent, mode and prompt only (nothing is sent) | no thread open | `:150-164` |
| — card 1 | renew: `@legacy-analyst` · plan · `/trace-legacy GET /customer/list`; evolve: `@code-analyst` · plan · `/trace-code how a user signs in, from the login form to the session` | `:152` |
| — cards 2-4 | `Claude` · edit · `/job-spec JOB-001`; `Claude` · plan · `/implement-job JOB-001`; `@reviewer` · plan · "Review the current changes against main and the job specs." | `:153-155` |
| Thread view: one RunTranscript (§4.5) per run of the thread, oldest first; auto-scroll to the end when a run is added | thread open | `:167-175`, `:90` |

### 4.4 Composer (`form`, :179-219)

| Element | Behaviour | Source |
|---|---|---|
| Error line `role="alert"` (danger) | last API error (start, stop, list) | `:181` |
| Select "Agent" (label wraps it): "Claude (main)" + "@name" per agent, " (read-only)" suffix | disabled inside a conversation, title "A conversation keeps its agent. Start a new one to switch." | `:183-189` |
| Mode `role="radiogroup" aria-label="Mode"`: radio buttons "Plan (read-only)" and "Edit files" (`aria-checked`) | Edit is disabled for a read-only agent; Edit selected shows warning tint. Default: the query `mode`, else the thread's last mode, else Plan (`:62,86`) | `:190-197` |
| Skill chips (first 7 skills): "/name", title = description | click sets the prompt to "/name " | `:198-202` |
| Textarea "Message" (sr-only label), 3 rows, resizable | placeholder "Ask about the legacy code, write a spec, implement a job… (Ctrl+Enter to send)" or, in a thread, "Reply in this conversation… (Ctrl+Enter to send)". Ctrl/Cmd+Enter sends | `:205-208` |
| Button **Send** (primary, `send`, submit) | disabled while busy, when runs are off, or when the prompt is blank | `:212` |
| Button **Stop** (destructive, `stop_circle`) replaces Send | a run of the open thread is running | `:209-210` |
| Footer note | Plan: "Plan mode: Claude reads and proposes; nothing is changed until you approve." Edit (renew): "Edit mode: Claude may change files in backend/, frontend/ and docs/. The legacy code, secrets, guardrails and decision outcomes stay protected by hooks." Edit (evolve): "Edit mode: Claude may change project files and docs/. Secrets, guardrails, gate config and decision outcomes stay protected by hooks." | `:215-217` |

Send → `POST /api/runs` `{agent, mode ('plan' forced for a read-only agent), prompt, parentId: last run of the thread or null}` (`:104-108`, `:92-102`); the prompt clears on success; the list reloads; URL → `?thread=<root>`. Stop → `POST /api/runs/{running id}/cancel` `{}` (`:110-113`).

### 4.5 RunTranscript (full, with actions) — `src/components/agents/RunTranscript.tsx`

Same component as on Owner decisions (see [owner-decisions §4.4](../owner-decisions/spec.md)), here **not compact** and with actions on the last run when runs are on (`AgentConsole.tsx:169-172`):

| Element | Behaviour | Source |
|---|---|---|
| Polling | `GET /api/runs/{id}?after=n`, every 1 s while running, 4 s while idle, stops otherwise | `RunTranscript.tsx:47-63` |
| "Loading run…" / error `role="alert"` | before the first answer / on error | `:65-66` |
| Prompt bubble (right): agent badge, mode badge ("can edit", "terminal", "plan only"), prompt text | `prompt` event | `:78-87` |
| Text block (Markdown); sub-agent text has a left rule | `text` event | `:88-89` |
| Tool card (button `aria-expanded`): tool icon, name, summary, sub-agent badge, then **blocked** (danger, guard/scope message), **error** (warning), a check, or a pulsing dot while waiting; opens the result preview | `tool_use` (+ its `tool_result`); full mode only | `:15-30`, `:90-91` |
| Output / stderr blocks; two stderr notes `role="note"`: "Claude Code is not using your subscription login…" and "Workspace not trusted yet…" with links to Settings | `output`, `stderr` events | `:92-105` |
| Granted note (`verified_user` + note) | `status: granted` | `:106-107` |
| "Working… n tool calls so far" with pulsing dot; `article aria-busy` | running | `:113-115`, `:74` |
| Summary bar: status badge (solid), "n turns · duration · $cost · model" (agent) or "exit n · duration" (command), error text (budget stop "Stopped at the per-run budget (LREP_RUN_BUDGET_USD).", "Stopped: Claude usage limit reached.", or raw), ghost button "**n files changed**" (`aria-expanded`) toggling DiffView | done | `:117-130` |
| Usage-limit alert `role="alert"`: "The Claude account ran out of usage. … agents work again from …" | `meta.limit` | `:132-137` |
| Denied commands box: "Claude needed approval for n command(s) and skipped them:", each `$ command`, "Cannot be allowed exactly: … Claude will be asked to use its file tools instead."; button **Allow these exact commands and continue** / **Allow the n exact commands and continue** / **Continue without them** (secondary, `verified_user`) | Bash denials and the `onAllow` action | `:139-159`; `src/lib/tool-rules.ts:35,42,53` |
| **Approve plan & let it edit** (primary, `play_arrow`) + note "Continues the same session with file edits allowed. Guard hooks still apply." | agent run, plan mode, succeeded, `onApprovePlan` action | `:161-166` |

Approve → `POST /api/runs` `{agent, mode:'edit', prompt: APPROVE_PROMPT, parentId}` (`AgentConsole.tsx:14,170`). Allow → `POST /api/runs` `{agent, mode, prompt: continuePrompt(rules, notAllowed), parentId, allowTools: rules}` (`:171`).

**DiffView** (`src/components/agents/DiffView.tsx`), opened from "n files changed": `GET /api/runs/{id}/diff` (:19); source line (snapshot or git, :33); **Revert this run** (secondary, `history`, snapshot only, :34) → confirm box `role="alert"`: "Put the n file(s) the agent wrote back as they were before the run? …", optional checkbox "Also revert the n file(s) that changed during the run but not through the agent's edit tools…", **Revert** (primary) / **Cancel** (ghost) (:36-46) → `POST /api/runs/{id}/revert` `{all}` (:23); result `role="status"` "Reverted n file(s). … Review the result and commit it, or ask the agent again." (:49-54); per-file rows (button `aria-expanded`, path, "not by the agent's edit tools" warning badge, status badge added/deleted/modified) with a coloured line diff and "… truncated" (:55-74); "Also edited by the run but not kept in its snapshot…" (:75); "Loading changes…" / "No file changes in this run." / error (:27-29).

### 4.6 "Agent runs are off" banner (`AgentsOff`, `AgentConsole.tsx:29-51`), `role="status"`

| Case | Content | Source |
|---|---|---|
| Claude Code found | "**Agent runs are off.** Claude Code `<version>` is installed on this machine. Turning runs on lets this console start it in the open workspace; the guard hooks still apply and every run is logged. You can still browse past runs." + **Turn on agent runs** (primary, `play_arrow`; "Turning on…" while busy) + link "Settings" | `:36-38`, `:42-48` |
| Claude Code not found | "**Agent runs are off.** Claude Code was not found (`<error>` or `"<bin>" not found`). Install it and log in, or set its command in Settings." + link "Settings"; no button | `:39`, `:48` |
| Error | `role="alert"` inline (danger) | `:40` |

Turn on → `POST /api/settings` `{agentsEnabled: true}` (`:44`), then the banner hides (`:145`).

## 5. States

| State | What the user sees | Source |
|---|---|---|
| New (default) | start view with four suggestions; composer empty; Plan selected | `AgentConsole.tsx:146-165` |
| Prefilled (`?prompt=&agent=&mode=`) | start view; composer holds the prompt, agent and mode from the URL; nothing is sent until **Send** | `:60-63` |
| Thread | transcripts of the conversation; agent select disabled; reply placeholder | `:167-175`, `:185`, `:206` |
| Running | "Working…" with live tool cards; **Stop** replaces Send | `RunTranscript.tsx:113-115`; `AgentConsole.tsx:209-210` |
| Plan done | summary bar + **Approve plan & let it edit** | `RunTranscript.tsx:161-166` |
| Commands denied | denied-commands box with **Allow…/Continue…** | `RunTranscript.tsx:139-159` |
| Files changed | "n files changed" → DiffView; revert confirm; revert result | `RunTranscript.tsx:124-130`; `DiffView.tsx:32-56` |
| Usage limit | warning alert in the summary bar | `RunTranscript.tsx:132-137` |
| Agents off (Claude found / not found) | banner; **Send** disabled; past conversations still open | `AgentConsole.tsx:29-51,145,212` |
| Send error | red alert line above the composer (e.g. 403 agents off, 409 conflict, 429 usage limit text from the API) | `AgentConsole.tsx:101,181`; `src/lib/client-api.ts:12` |
| No conversations | "No conversations yet." in the panel (≥ 1280 px) | `:124` |
| Run loading / run error | "Loading run…" / red alert in place of a transcript | `RunTranscript.tsx:65-66` |
| Loading (route) | `(app)/loading.tsx` skeleton | `src/app/(app)/loading.tsx:4-21` |
| Error (route) | "This page couldn't load" + Reference/"An unexpected error occurred." + **Try again** | `src/app/(app)/error.tsx:5-14` |
| No workspace | "No workspace is open" + **Open Setup** | `console/page.tsx:13`; `src/components/common/NoWorkspace.tsx:5-14` |

## 6. API operations

| Method path | Contract `file#operationId` | Trigger (component:line) | Matches x-screen? |
|---|---|---|---|
| GET `/api/views/console` | `renewal-views.json#viewsConsole` (renewal-only, AMB-010) | page load (replaces the server props, `console/page.tsx:14-16`) | yes |
| GET `/api/agents` | `platform.json#agentsList` | `AgentConsole.tsx:77` (mount) | yes |
| GET `/api/runs` | `agents-runs.json#runsList` | `AgentConsole.tsx:70` (mount, every 3 s `:78-79`, after a start `:96`) | yes |
| POST `/api/runs` | `agents-runs.json#runsStart` | `AgentConsole.tsx:95` via Send `:106`, Approve plan `:170`, Allow `:171` | yes |
| POST `/api/runs/{id}/cancel` | `agents-runs.json#runCancel` | `AgentConsole.tsx:112` (Stop) | yes |
| POST `/api/settings` | `platform.json#settingsUpdate` | `AgentConsole.tsx:44` (Turn on agent runs) | yes |
| GET `/api/runs/{id}?after=n` | `agents-runs.json#runGet` | `RunTranscript.tsx:53` via `AgentConsole.tsx:169` | yes |
| GET `/api/runs/{id}/diff` | `agents-runs.json#runDiff` | `DiffView.tsx:19` via `RunTranscript.tsx:130` | operation exists; x-screen names only `runs/[id]` — the console caller is missing (Q-SCREEN-AGENT-CONSOLE-3) |
| POST `/api/runs/{id}/revert` | `agents-runs.json#runRevert` | `DiffView.tsx:23` | as above |

- All responses are JSON (`application/json`); none streams. Live output is polled (`agents-runs.json` info: "No route here streams over HTTP"), so the rebuild keeps polling and the same content type.
- No later route is called from this screen.
- Shell-owned calls (not repeated): `GET /api/activity`, `GET /api/runs?finished=`, HealthList POSTs (legacy-analysis §8 conventions).

## 7. Rebuild notes (React 19 + Vite + Spring Boot; what the user sees stays the same)

1. **Server component → load data.** The page passes `evolve` and the Claude Code probe as props. `viewsConsole` (`GET /api/views/console`, renewal-only, AMB-010) returns the probe as structured data `claude = {bin, version, error}` (`healthGet`'s `agents` item has the version only inside its human `detail` text, `src/lib/server/health.ts:142-147`) — Q-SCREEN-AGENT-CONSOLE-1. The same `viewsConsole` returns `evolve` (the open workspace's `project.mode === 'evolve'`) — Q-SCREEN-AGENT-CONSOLE-2. The SPA uses it to choose the first suggestion card and the Edit footer text, and to fill the agents-off banner.
2. **No-workspace check** (`console/page.tsx:13`) → the SPA shows the same NoWorkspace view when `GET /api/runs` returns 409 (`src/lib/server/guard.ts:30`; `agents-runs.json#runsList` 409). This uses an existing operation, so it is not a gap.
3. **`useSearchParams` + `<Suspense>`** → React Router `useSearchParams`; read `thread`, `agent`, `mode`, `prompt` once on mount exactly as `AgentConsole.tsx:59-63`. Keep `consoleHref`'s encoding (`URLSearchParams`, so spaces become `+`; `page-data.ts:21-22`) so links from other screens stay identical.
4. **`router.replace(…, { scroll: false })`** → `navigate(url, { replace: true, preventScrollReset: true })`; the thread id stays in the URL so reload and back/forward behave the same.
5. **force-dynamic** and the 60 s probe cache → the probe call (`viewsConsole`, `GET /api/views/console`) is `Cache-Control: no-store`; the Spring side may keep the 60 s per-binary cache of `claude-version.ts:9-10` (legacy-analysis 8 open item 5 notes the probe runs on every render).
6. **Polling**: list every 3 s, transcript 1 s / 4 s, stay client-side timers as is; stop them on unmount.
7. **`(app)/loading.tsx` / `error.tsx`** → route-level Suspense fallback and error boundary with the same text and **Try again**.
8. **Scroll into view** at the end of a thread (`:90`) stays a client effect.

## 8. Accessibility and responsive

- **One H1** per view: "What should we work on?" in the start view (`:148`). **Fix in the rebuild (no visual change)**: the thread view has no H1 at all; add an `sr-only` H1 "Agent console" there (WCAG 1.3.1, 2.4.6). The mock does this.
- **Fix (no visual change)**: the skill chips sit in a `div aria-label="Skills"` with no role (`:198`), so the name is not exposed; add `role="group"`. The mode `role="radiogroup"` uses buttons with `role="radio"` (`:190-196`) — add arrow-key movement and a roving `tabindex` as the ARIA radio pattern needs. The mock adds `role="group"` and `tabindex` values.
- Labels: the agent select is wrapped by its label (`:183-188`); the textarea has an `sr-only` label "Message" (`:205`); conversation status dots carry `role="img"` + label (`StatusDot.tsx:9`), and the row text repeats the prompt, so status is not colour-only. Mode badges and status badges carry words.
- Errors `role="alert"` (`:181`, `RunTranscript.tsx:65`, `DiffView.tsx:48`); banner `role="status"` (`:34`); revert result `role="status"`; transcript `aria-busy` while running.
- Focus: Ctrl/Cmd+Enter sends; all actions are buttons.
- **1280**: two columns, Conversations 18 rem. **768** and **375**: one column; the Conversations panel is hidden as in the legacy (`:118`) — a thread is reached by its URL (from Runs monitor's "Open in console") or by starting one. Composer controls wrap (`flex-wrap`, `:182`, `:199`); textarea and Send stay on one row. Prompt bubbles keep `max-w-[85%]`; long commands in the denial box break (`break-all`, `RunTranscript.tsx:149`); diff `<pre>` scrolls inside its box.

## 9. Gaps and open questions

- **Q-SCREEN-AGENT-CONSOLE-1 (new) — no load operation for the Claude Code probe.** `console/page.tsx:15-16` passes `{bin, version, error}` from `claudeVersion()` (`src/lib/server/claude-version.ts:7-21`) and `claudeBin()` (`src/lib/server/config.ts:31`). `settingsGet` returns the saved `claudeBin` only; `healthGet` puts the version inside the `agents` item's free text (`health.ts:146-147`). The agents-off banner (`AgentConsole.tsx:36-39`) needs the three values. Same options as Q-SCREEN-LOAD (A/B/C). — **Answered (AMB-010, 2026-12-17)**: `viewsConsole` (`GET /api/views/console`) in `design/contracts/renewal-views.json`.
- **Q-SCREEN-AGENT-CONSOLE-2 (new) — no load operation for the workspace mode.** `console/page.tsx:14` reads `project.mode === 'evolve'` (`lrep/lib/workspace.mjs:60`). No operation returns the open workspace's project mode (only `fsList` marks evolve folders in a folder listing). It picks suggestion card 1 (`AgentConsole.tsx:152`) and the Edit footer (`:216`). The same flag is also read by the Epic detail page (`business-jobs-explorer/[id]/page.tsx:53`), so one answer can serve both. — **Answered (AMB-010, 2026-12-17)**: `viewsConsole` (`GET /api/views/console`) in `design/contracts/renewal-views.json`.
- **Q-SCREEN-AGENT-CONSOLE-3 (new, minor) — x-screen incomplete for run diff/revert.** `runDiff` and `runRevert` list only `runs/[id]`; the console's RunTranscript also renders DiffView (`AgentConsole.tsx:169` → `RunTranscript.tsx:130`). Add the console to their `x-screen` (same kind as Q-SCREEN-OWNER-DECISIONS-2 in Q-SCREEN-XSCREEN). The operations are correct.
- **Q-W3-CANCELTREE** (existing): Stop calls `runCancel`, which ends only the direct child process; this spec keeps the legacy behaviour.
- **Accessible names / H1** (§8): recorded for skill 05; not a question.
