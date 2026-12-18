# My work — screen spec

> - **Slug**: `my-work` · **REQ-IDs**: REQ-F-OVW-003
> - **URL**: `/my-work`
> - **Status**: drafted · **Acceptance**: **accepted 2026-12-17 by the PM** — "PM confirms Yes (approval 4 + push choice)" (screens option A; planning chat; recorded by an agent from the PM's words)
> - **Baseline**: Worklyn reference `lrep-web` commit `5e92767`, SHA-256 `64e9c36b31844f5e7b7fc6ec41bc0cdba0fd9f7a92754c4134920e525242d3c8` (CR-001). This spec cites `file:line` only (AMB-009).
> - **Mock**: [mock.html](mock.html) · shared tokens/preset/shell: [../_shared/](../_shared/)

## 1. Purpose and persona

Everything waiting for the person at this machine now — Epics they own, reviews, decisions, signatures, runs to review, contract and screen reviews, integrity and security items — computed from the same checks the gates use, with agent steps started from here, one by one or all side by side (`src/app/(app)/my-work/page.tsx:18`; `src/components/agents/RunAllSteps.tsx:10`).

- **Persona**: any team member (developer, reviewer, PM, Owner) starting their day. A daily summary for the last 24 hours and how to send it each morning are included (`my-work/page.tsx:43-56`).

## 2. Menu position

| Item | Value | Source |
|---|---|---|
| Section | Overview (`pinned`, plain, always open) | `src/lib/server/workspace-adapter.ts:167` |
| Label / order | **My work**, item 3 of 3 in Overview | `workspace-adapter.ts:170` |
| Icon | `checklist` | `workspace-adapter.ts:170` |
| Adornment | none | `workspace-adapter.ts:170` |
| Href | `/my-work` | `src/lib/routes.ts:1-3` |
| Page title | `My work · LREP` | `my-work/page.tsx:14` |
| Other entry | top-bar bell "My work, `n` waiting" with an unread count badge | `src/components/shell/TopBar.tsx:56-67` |

## 3. Route and data loading

- Server component, `dynamic = 'force-dynamic'` (`my-work/page.tsx:13`).
- `pageState()` (`:20`); `null` → `<NoWorkspace />` (`:21`).
- `whoAmI(p.ws)` → `me` (`:22`; `'unknown'` when no name is set).
- `myWorkNow(p.ws)` → `items: WorkItem[]` (`:23`; `src/lib/server/team.ts:47-53`; `WorkItem` at `lrep/lib/mywork.mjs:16`).
- `memberOf(p.ws, me)` and `hasTeam(p.ws)` (`:24,29`; `@lrep/lib/team.mjs`).
- Daily summary, only when `me !== 'unknown'`: `digest(p.ws, {me, sinceIso: sinceOf('24h')}).text` (`:47`) and `digestSchedule(p.ws, {me})` → `{steps, cron}` (`:48`) (`@lrep/lib/digest.mjs`).
- No searchParams, no redirect, no `notFound()`.

## 4. Elements

### 4.1 Header

| Element | Behaviour | Source |
|---|---|---|
| Eyebrow "Overview" | static | `my-work/page.tsx:27` |
| H1 "My work" | page heading | `:28` |
| Status sentence | three cases: (a) no name: "Set your name in **Settings** to see your work." (link `/settings`); (b) a roster exists and I'm not in it: "`<me>` is not in the team roster. Ask the Team Lead to add you (**Team**)." (link `/team`); (c) otherwise "`<me>` · `<roles>`: `n` item(s) waiting for you" or "nothing is waiting for you right now" | `:29` |

### 4.2 RunAllSteps (run every agent step side by side)

`src/components/agents/RunAllSteps.tsx:11-35`; `prompts` = distinct non-null `item.agent` values (`my-work/page.tsx:30`). Hidden when there are no prompts and nothing running or waiting (`:18`).

| Element | Behaviour | Source |
|---|---|---|
| Primary button | "Run all `n` agent step(s) side by side" (play icon); disabled while busy or with no prompts; posts `{prompts}` | `RunAllSteps.tsx:22` |
| Hint | "`atOnce` at a time; the rest start as runs end. Two runs never change the same file at once." (default 3) | `:23` |
| Ghost button | "Stop the waiting `n`" when the queue has waiting items; posts `{clear:true}` | `:24` |
| Queue list | "running · `<prompt>`" (link `/runs/<run>`, success text) and "waiting · `<prompt>`" (muted) | `:26-31` |
| Per-prompt errors | `role="alert"` list "`<prompt>`: `<error>`" | `:32` |
| Request error | `role="alert"` paragraph | `:33` |
| Polling | `GET /api/runs/queue` on mount and every 5 s | `:15-16` |

### 4.3 Work item list

One card per item (`my-work/page.tsx:31-42`):

| Element | Behaviour | Source |
|---|---|---|
| Kind badge | text from `KIND` (My Epic, Spec review, Code review, Decision, Signature, Run to review, Contract review, Screen designs, Integrity, Security finding, Reassign); tone danger for integrity/reassign, warning for reviews and signatures, info otherwise | `:16,35` |
| Id link | mono, to `item.href` | `:36` |
| Title — what | "`title` — `what`" | `:37` |
| Agent button | "Run with agent" (secondary, compact) when `item.agent`; AgentStepButton states (§4.5) | `:38` |

### 4.4 Daily summary (details, collapsed by default)

Only when `me !== 'unknown'` (`:43-56`).

| Element | Behaviour | Source |
|---|---|---|
| Summary | "Daily summary (last 24 hours)" | `:45` |
| Help text | explains `./.lrep/lrep digest --as "<me>"` and `--post` to the webhook named in `LREP_NOTIFY_WEBHOOK` (environment only; the value is never shown) | `:46` |
| Digest | `<pre tabindex=0 aria-label="Daily summary">`, max height 24rem, scrolls | `:47` |
| "Send it every working morning" | ordered list of steps | `:50-51` |
| Cron line | `<pre tabindex=0 aria-label="Cron line">` | `:52` |

### 4.5 AgentStepButton (per item)

`src/components/agents/AgentStepButton.tsx:29-81`, here with `label="Run with agent"`, `variant="secondary"`, `size="compact"`. Reads the item's last run from `GET /api/runs?latest=1` (shared 3 s cache, `:13-19`). States: idle; "Starting…"; running "Run with agent: running — open" (opens `/runs/<id>`); after a success, "Open last result" / "Run run with agent again" / "Cancel" with "Done `<time>`. Running it again starts a new agent run of the same task."; "Last run `<status>` `<time>`" link; agents off → disabled + "Agent runs are off · turn them on in Settings"; error `role="alert"` with "Settings" / "Try anyway" links (`:56-79`).

## 5. States

| State | What the user sees | Source |
|---|---|---|
| Loaded | header sentence, RunAllSteps bar, item cards, daily summary | `my-work/page.tsx:25-58` |
| Empty | "`<me>` · `<roles>`: nothing is waiting for you right now."; no RunAllSteps bar (unless the queue still runs); no cards; summary still shown | `:29`; `RunAllSteps.tsx:18` |
| No name set | "Set your name in Settings to see your work."; no summary | `:29,43` |
| Not in roster | "`<me>` is not in the team roster. Ask the Team Lead to add you (Team)." | `:29` |
| Queue running | running/waiting list under the bar; "Stop the waiting `n`" | `RunAllSteps.tsx:24-31` |
| Loading | route-level skeleton of the `(app)` group | `src/app/(app)/loading.tsx:4-21` |
| Error | "This page couldn't load" + "Try again"; action errors inline (`role="alert"`) | `src/app/(app)/error.tsx:5-14`; `RunAllSteps.tsx:32-33` |
| No workspace | `NoWorkspace` card with "Open Setup" | `:21`; `src/components/common/NoWorkspace.tsx:5-13` |

## 6. API operations

| Method path | Contract file#operationId | Trigger (component:line) | matches x-screen? |
|---|---|---|---|
| GET /api/runs/queue | agents-runs.json#runQueueGet | `RunAllSteps.tsx:15` (mount + every 5 s) | yes |
| POST /api/runs/queue | agents-runs.json#runQueueUpdate | `RunAllSteps.tsx:17` (`{prompts}` or `{clear:true}`) | yes |
| GET /api/runs?latest=1 | agents-runs.json#runsList | `AgentStepButton.tsx:16` via `my-work/page.tsx:38` | yes |
| POST /api/runs | agents-runs.json#runsStart | `AgentStepButton.tsx:50` (`{kind:'agent',agent:'main',mode:'edit',prompt:<item.agent>,ignoreLimit?}`) | yes (AgentStepButton callers) |

Shell-owned calls (not repeated here): `GET /api/activity`, `GET /api/runs?finished=`, and the HealthList POSTs of the top-bar status chip.

## 7. Rebuild notes (React 19 + Vite SPA, Spring Boot API)

- **Server component → load calls.**
  - work items: `GET /api/my-work` (overview.json#myWorkGet) returns `{items}` = `myWorkNow(ws)`, the same function the page calls (`team.ts:47-53`).
  - `me`, roster membership and roles (`whoAmI`, `memberOf`, `hasTeam`): `viewsMe` (`GET /api/views/me`, renewal-only, AMB-010) returns `me`, `member` (`{roles}` or `null`) and `hasTeam` only: no e-mails, no other members, no git checks (ADR-002). `GET /api/team` (starting.json#teamGet) is no longer needed on this page. See §9 Q-SCREEN-MY-WORK-2.
  - **daily summary** (`digest(...).text`) and **send schedule** (`digestSchedule(...)` steps and cron line): `viewsMyWork` (`GET /api/views/my-work`, renewal-only, AMB-010); both fields are `null` when `me` is `unknown` (the block is hidden). See §9 Q-SCREEN-MY-WORK-1.
- **force-dynamic** → load calls use `Cache-Control: no-store`.
- RunAllSteps is already a client component with its own 5 s polling; port it unchanged.
- AgentStepButton's module-level 3 s cache of `GET /api/runs?latest=1` (one request for many buttons) is kept as a shared query in the SPA; `router.push('/runs/<id>')` → React Router navigation.
- `LREP_NOTIFY_WEBHOOK` is named in help text only; no value is sent to the browser (keep it that way).

## 8. Accessibility and responsive

- One `h1`; item cards are list items in a `<ul>`; the kind is a text badge (colour is not the only signal).
- `<pre>` blocks are focusable (`tabIndex=0`) with `aria-label`, so keyboard users can scroll them (`:47,52`).
- Errors use `role="alert"`; the queue list uses words ("running", "waiting").
- **1280 / 768**: centred `max-w-5xl` column; cards in one row each (`flex-wrap`). **375**: card content wraps; the rebuild gives the "title — what" text a 12rem flex-basis (`basis-48`) so it moves to its own line instead of a one-word-wide column (the legacy `min-w-0 flex-1` at `:37` squeezes it); nothing else changes; the "Run with agent" button drops to its own line; the RunAllSteps button text may wrap inside (the legacy `whitespace-nowrap` + `truncate` on Button content keeps it on one line with an ellipsis, `src/components/ui/Button.tsx:33,43`); `<pre>` wraps (`whitespace-pre-wrap`) so there is no page scroll.

## 9. Gaps and open questions

- **Q-SCREEN-MY-WORK-1 (new) — no contract operation returns the daily summary.** The page renders `digest(ws, {me, sinceIso})` and `digestSchedule(ws, {me})` on the server (`my-work/page.tsx:47-48`, `@lrep/lib/digest.mjs`). No route returns them (`GET /api/my-work` returns only `items`), so no contract operation does. Options: (A) add a read-only `GET` for the digest text and schedule (a deliberate addition, listed as extra in parity); (B) extend the my-work load in another way decided by the Architect; (C) drop the summary from the MVP screen (changes what the user sees; not recommended). — **Answered (AMB-010, 2026-12-17)**: `viewsMyWork` (`GET /api/views/my-work`) in `design/contracts/renewal-views.json`. Its cron line names `.lrep/tool/bin/lrep.mjs` (`digest.mjs:89`), so the operation carries an `x-open-question` for CR-002.
- **Q-SCREEN-MY-WORK-2 (new, not blocking) — `me` and roster need `GET /api/team`.** Using teamGet only to get `me` and the roster pulls git sync checks (4 s timeouts) and member e-mails (ADR-002 PII) into a page that shows neither. Options: (A) accept teamGet as the load call; (B) carry `me`/roles in the dashboard/shell load of Q-SCREEN-STATUS-REPORT-1. Architect to decide. — **Answered (AMB-010, 2026-12-17)**: `viewsMe` (`GET /api/views/me`) in `design/contracts/renewal-views.json`.
