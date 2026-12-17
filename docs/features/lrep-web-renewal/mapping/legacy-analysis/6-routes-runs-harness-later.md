> Part of [legacy-analysis.md](../legacy-analysis.md) — §6 Routes, part D: agents-runs (JOB-007), standard-check (JOB-006), later routes
> Baseline: Worklyn reference `lrep-web` (commit `5e92767`), SHA-256 `64e9c36b31844f5e7b7fc6ec41bc0cdba0fd9f7a92754c4134920e525242d3c8` (CR-001). Cite `file:line` only; no flagged value (S1 exception AMB-009).
---

---

# 6. Routes in detail, part D — agents-runs (JOB-007), standard-check (JOB-006), later (12)

Reference root: `C:\Users\ksg-usr\.worklyn\worker\references\dadeda939f05` (read-only). All paths below are relative to it.
Route files covered: **23** (JOB-007: 10 · JOB-006: 1 · later: 12).

Guard abbreviations (body described in §guard by another fragment):
- `CR(false)` = `checkRequest(req, false)` `src/lib/server/guard.ts:12` (loopback Host only; 403).
- `CR(true)` = `checkRequest(req, true)` `src/lib/server/guard.ts:12` (loopback Host 403, same-origin Origin 403, `content-type` contains `application/json` else 415; calls `workspaceChanged()`).
- `RW` = `requireWorkspace()` `src/lib/server/guard.ts:28` (409 when no workspace).
- `RB` = `readBody(req)` `src/lib/server/guard.ts:36` (body → `{}` when missing / not JSON / not an object; never throws).
- `person(ws)` `src/lib/server/who.ts:14` → 400 `Set your name in Settings first: LREP records who made each change.` when `whoAmI` is `unknown`.
- `whoAmI(ws)` `src/lib/server/who.ts:9` = env `LREP_USER` → Settings `userName` → `git config user.name` (`who.ts:5`) → `'unknown'`.
- "guard 403/415/409" below = errors from CR/RW only, by reference.

All responses are `application/json` via `NextResponse.json` unless stated. No route in this slice streams over HTTP (no SSE, no chunked/NDJSON HTTP body): run progress is **polled** (see `/api/runs/[id]`).

---

## Cross-cutting: run engine (`src/lib/server/runs.ts`) — what Spring must reproduce

- **Storage** (`runs.ts:103-105`): `.lrep/runs/<id>.json` (RunMeta, written atomically via `<f>.<pid>.tmp` + rename, `runs.ts:108-113`) and `.lrep/runs/<id>.jsonl` (one `StoredEvent {seq,t,ev}` per line, appended, `runs.ts:165-169`). Id must match `^[\w-]{1,80}$` (`runs.ts:106`) or the run is treated as absent.
- **RunMeta fields** (`runs.ts:50-95`): `id, source('console'|'cli'), kind('agent'|'command'), agent, mode('plan'|'edit'|null), prompt, command, program?, status, startedAt, endedAt, sessionId, parentId, step?, target?, by?, model, costUsd, durationMs, numTurns, filesChanged[], snapshot?, limit?, retriedAs?, copy?, merge?{merged,conflicts,kept}, writeOnly?, scope?, tools{name:count}, denials[{tool,input}], exitCode, error, answer?, events`.
- **Status values** (`runs.ts:48`): `running|succeeded|failed|cancelled|interrupted|idle|ended`. Derived on read (`runs.ts:118-128`): console run `running` with no live process → `interrupted`; CLI run `running` silent > 1 h (`CLI_SILENT_MS`, `runs.ts:116`) → `interrupted` with `endedAt` = last activity.
- **Listing** (`runs.ts:130-138`): files matching `^(run|cmd|cli)-` and `.json` but not `.snap.json`; defaults `source:'cli'`, `kind:'agent'`; sorted by `startedAt` desc.
- **Events read** (`runs.ts:141-154`): lines with index `> after`; lines without `ev` are CLI hook ledger lines converted by `cliLineToEvent` (`runs.ts:158-163`: `UserPromptSubmit`→prompt, `PostToolUse`→tool_use, `Stop`/`SubagentStop`→text, else status). Unparseable lines skipped.
- **Event types** (`src/lib/server/claude-stream.ts:6-15`): `init, text, tool_use, tool_result, result, output, stderr, status, prompt`.
- **Claude stream parsing**: Claude stdout is NDJSON (`--output-format stream-json --verbose`); buffered and split on `\n` (`runs.ts:491-496`), each line → `parseStreamLine` (`claude-stream.ts:37-68`): non-JSON line → `stderr` event (clipped 600); `system/init` → init; `assistant` content blocks → text / tool_use (summary clipped 300, `claude-stream.ts:23-35`); `user` tool_result blocks → tool_result (preview 800); `result` → result (`total_cost_usd`, `duration_ms`, `num_turns`, `result`, `permission_denials`). Others ignored.
- **Agent run start** `startAgentRun` (`runs.ts:267-412`), validations in order: empty prompt → `prompt is empty` (269); agent ≠ main must match `^[a-z][\w-]{0,40}$` → `invalid agent name` (270), and `.claude/agents/<agent>.md` must exist → `unknown agent: <agent>` (271); every `allowTools` entry must pass `isNarrowToolRule` → `only exact commands can be allowed from the console; not allowed: …` (272-273); `protectProblems(ws)` first problem thrown (276); `refreshToolIfStale` when no live running run (280); duplicate (same agent+mode+trimmed prompt running, no parentId) → `RunDuplicateError` (282, 198-201); writeOnly validation → `writeOnly must list workspace files` (286) / `a run bounded to files needs a scope the guard enforces` (291); edit mode file-bound conflict → `RunConflictError` `Another run (<id>) is changing <file> now. Wait until it finishes.` (292, 241-248); parentId without parent sessionId → `parent run has no session to continue` (293); edit mode `workProblem(ws,target,by)` (298) and team run-log conflict `runConflict` → `RunConflictError` (300; message `lrep/lib/runlog.mjs:74`); usage limit active → `RunLimitError` (316-320; message `runs.ts:174`) unless `ignoreLimit`.
- **Id** `run-<yyyyMMddHHmmss>-<6 hex>` (`runs.ts:304`); command runs `cmd-…` (`runs.ts:442`).
- **Claude command** (`runs.ts:305-326`): `<claudeBin> -p <prompt> --output-format stream-json --verbose --permission-mode (plan|acceptEdits) --max-budget-usd <runBudgetUsd()>` [+ `--agent <a>`] [+ `--model <m>` from `modelFor`, `lrep/lib/models.mjs`] [+ `--effort <e>`] [+ `--add-dir <legacyDir>` (`runs.ts:419-422`, omitted when protect is on / evolve mode)] [+ `--resume <parent sessionId>`] [+ `--allowedTools …`]. Spawn `runs.ts:360`: `shell:false`, stdin ignored, cwd = run copy or ws, env `claudeEnv({LREP_RUN_ID, LREP_AGENT:'1', LREP_AGENT_SCOPE, LREP_WRITE_ONLY?})` (`src/lib/server/config.ts:54`). `claudeBin` `config.ts:31`, `runBudgetUsd` `config.ts:32`.
- **Edit-mode side effects at start**: snapshot before (`snapshotBefore`, `lrep/lib/snapshots.mjs:94`; `.lrep/runs/<id>.snap.json` + `.lrep/runs/objects/`, `snapshots.mjs:29-31`) (`runs.ts:337`); lock file `.lrep/runs/edit-<id>.lock` `{id,pid,host,at,writeOnly}` (`runs.ts:219,339`); team run log line `status:'running'` to `.lrep/run-log.jsonl` when target set (`runs.ts:341`, `runlog.mjs:8,17-23`); history `work-start` (`runs.ts:346`, `.lrep/history.jsonl` `lrep/lib/history.mjs:10`). Optional isolated git worktree copy for `build`/`tests` steps (`runs.ts:353-359`, `lrep/lib/worktree.mjs:58-83`: `git worktree add --detach <dir> HEAD`, copies uncommitted files, symlinks `.lrep/tool`, `.lrep/legacy-safe`, `node_modules`; state `.lrep/runs/<id>.copy.json`; dir `../.<wsname>.<runId>` `worktree.mjs:33`).
- **Per-line meta updates** (`runs.ts:361-389`): init → sessionId/model; tool_use → `tools[name]++`, `filesChanged` (Edit/Write/MultiEdit/NotebookEdit, `claude-stream.ts:71-76`); result → cost/duration/turns/denials/answer(4000)/status; usage-limit detection; `model_unavailable`; `stopped_unfinished: …` on "Background tasks still running" stderr. Meta rewritten after every line.
- **Model fallback** (`runs.ts:391-410`): on `model_unavailable`, records `unavailableModels` in Settings and restarts the same input with `noModel:true, ignoreLimit:true`; sets `retriedAs`.
- **Finish** (`runs.ts:488-546`): stderr kept (last 20 000 → 4000 tail as one `stderr` event); `exitCode`; status `cancelled` if in cancelled set, else `succeeded` (exit 0) / `failed`; `ENOENT` → `Command not found: …` / npm message (`runs.ts:501`); removes lock files; merges worktree copy back (`worktree.mjs:96-142`, 3-way `git merge-file -p`; conflicts keep the copy); `snapshotAfter` (`runs.ts:533`); `missingOutput` (`runs.ts:537`); team run log final line (`runs.ts:540`); final `status` event; finish hooks (run queue `run-queue.ts:62`, autopilot registered by import `src/app/api/runs/route.ts:4`).
- **Cancel** `cancelRun` (`runs.ts:555-563`): only runs live in **this server process** (`live` map on `globalThis`, `runs.ts:99-101`); adds id to `cancelled`, `child.kill('SIGTERM')`, then `SIGKILL` after 5 s if still live (timer `unref`). Returns false (→ 409) if not live or meta missing. No process-group kill (spawn not `detached`, `runs.ts:360`). [open: whether Claude's own child processes (tools, subagents) die with it is not handled in code; on Windows Node maps kill to process termination of the single PID only.]
- **Command runs** `startCommandRun` (`runs.ts:436-455`): names `gate|scan|analyze|check|status` → args (`runs.ts:434`); `gate` + `only` → `--only a,b` (ids filtered `^[\w-]+$`, `runs.ts:439`); same command already live → `RunConflictError` `lrep <name> is already running.` (`runs.ts:440`); unknown → `unknown command` (`runs.ts:438`). Spawn `node <appLrepBin> <cmd…> --ws <ws>` (`runs.ts:452`; `appLrepBin` `src/lib/server/tool.ts:14`), each stdout line → `output` event.

---

## JOB-007 agents-runs

### `/api/runs` — `src/app/api/runs/route.ts`
- **Class / Epic / contract**: MVP · JOB-007 · agents-runs.json
- **Segment config**: `dynamic = 'force-dynamic'` (`:7`)
- **Methods**: GET (`:9`), POST (`:26`)

**GET**
- Guard: CR(false) `:10`, RW `:11`.
- Input: query `finished` (ISO time) `:15`, `latest` (any truthy) `:22`.
- Calls: `readAutopilot` `:17` (def `src/lib/server/autopilot.ts:21`, reads `.lrep/runs/autopilot.json` `autopilot.ts:19`); `finishedSince` `:20` (`runs.ts:182`); `latestRunsByPrompt` `:22` (`runs.ts:204`); `listRunMetas` `:23` (`runs.ts:130`); `agentsEnabled` `:22,23` (`src/lib/server/config.ts:30`: env `LREP_ENABLE_AGENTS=1` or Settings).
- Files read: `.lrep/runs/*.json`, `.lrep/runs/autopilot.json`.
- Response 200:
  - `?finished=` → `{ finished: FinishedRun[], now: ISO }` (`:20`). `FinishedRun {id,label,status,endedAt,kind,error}` (`runs.ts:180`); up to 10, newest first, excludes `running` and runs with `retriedAs` (`runs.ts:186-189`); invalid date → `[]` (`runs.ts:184`). If autopilot stopped after `since`, a synthetic first entry `{id:'autopilot-<ms>', kind:'autopilot', status:'needs-you'|'ended', endedAt, error:null, label:'Auto-pilot stopped: <reason>'}` (`:19`).
  - `?latest=` → `{ latest: { [trimmedPrompt]: {id,status,mode,startedAt,endedAt} }, agentsEnabled }` (`:22`; top-level agent runs only, `runs.ts:207`).
  - else → `{ runs: RunMeta[] (max 200), agentsEnabled }` (`:23`).
- Errors: guard 403/409 only.

**POST**
- Guard: CR(true) `:27`, RW `:28`. Body parsed with `req.json()` directly (not RB) `:29`.
- Input body: `kind` (`'command'` selects command run) `:32`; command: `command` (CommandName) `:33`, `only` (string[]) `:33`; agent: `prompt` (string, truncated 20 000) `:36`, `agent` (default `'main'`) `:38`, `mode` (`'edit'` else `'plan'`) `:38`, `parentId` (string|null) `:39`, `allowTools` (string[]) `:40`, `ignoreLimit` (boolean) `:41`.
- Calls: `startCommandRun` `:33` (`runs.ts:436`); `startAgentRun` `:37` (`runs.ts:267`); `agentsEnabled` `:35`.
- Commands spawned: `node lrep.mjs <cmd> --ws <ws>` (command runs) or `claude -p …` (agent runs) — see cross-cutting.
- Files written: see cross-cutting (`.lrep/runs/<id>.json|.jsonl`, lock, snapshot, run-log, history).
- Response: 201 `{ run: RunMeta }` (`:33`, `:43`); 200 `{ run: RunMeta, existing: true }` on duplicate (`:45`).
- Errors:
  - 400 `invalid body` — body missing/not an object (`:30`).
  - 403 `Agent runs are disabled. Turn them on in Settings (AI agents).` — agent run while agents off (`:35`). Command runs are **not** subject to this check.
  - 429 `{ error: <RunLimitError message>, limit: UsageLimit }` (`:46`; message `runs.ts:174`).
  - 409 `{ error }` for `RunConflictError` (`:47`), e.g. `lrep <name> is already running.`, `Another run (<id>) is changing <file> now. Wait until it finishes.`, team run-log conflict text.
  - 400 `{ error }` any other thrown message (`:47`): `unknown command`, `prompt is empty`, `invalid agent name`, `unknown agent: <a>`, `only exact commands can be allowed…`, protect problem text, `writeOnly must list workspace files`, `a run bounded to files needs a scope the guard enforces`, `parent run has no session to continue`, `workProblem` text.
- Notes: returns immediately after spawn (long-running child continues in the server process). Importing `autopilot` registers the autopilot run-finished hook (`:4`).

### `/api/runs/[id]` — `src/app/api/runs/[id]/route.ts`
- **Class / Epic / contract**: MVP · JOB-007 · agents-runs.json
- **Segment config**: `dynamic = 'force-dynamic'` (`:5`)
- **Methods**: GET (`:7`)
- Guard: CR(false) `:8`, RW `:9`.
- Input: path `id` `:10`; query `after` (number, default -1; non-finite → -1) `:13-14`.
- Calls: `readMeta` `:11` (`runs.ts:118`); `readEvents` `:14` (`runs.ts:141`).
- Files read: `.lrep/runs/<id>.json`, `.lrep/runs/<id>.jsonl`.
- Response 200: `{ meta: RunMeta, events: StoredEvent[] }` (`:14`), events with line index > `after`.
- Errors: 404 `not found` — invalid id or no meta (`:12`); guard 403/409.
- Notes: this is the **polling** endpoint for live run output (client passes the last seen `seq`). For console runs `seq` equals line index (`runs.ts:166`); CLI-ledger lines get `seq = i` (`runs.ts:150`).

### `/api/runs/[id]/cancel` — `src/app/api/runs/[id]/cancel/route.ts`
- **Class / Epic / contract**: MVP · JOB-007 · agents-runs.json
- **Segment config**: none
- **Methods**: POST (`:5`)
- Guard: CR(true) `:6`, RW `:7`. No `person()` check; body not read.
- Input: path `id` `:8`.
- Calls: `cancelRun` `:9` (`runs.ts:555`).
- Commands: SIGTERM to the child, SIGKILL after 5 s (`runs.ts:560-561`).
- Response: 200 `{ ok: true }` (`:9`).
- Errors: 409 `run is not active` — not live in this process or no meta (`:9`); guard 403/415/409.
- Notes: final status `cancelled` is written asynchronously on child `close` (`runs.ts:510`), not by this request.

### `/api/runs/[id]/copy` — `src/app/api/runs/[id]/copy/route.ts`
- **Class / Epic / contract**: MVP · JOB-007 · agents-runs.json
- **Segment config**: `dynamic = 'force-dynamic'` (`:8`)
- **Methods**: POST (`:14`)
- Guard: CR(true) `:15`, RW `:16`, `person` `:17`.
- Input: path `id` `:18`; body (RB `:22`) `action`: `'discard'` → discard; **anything else (incl. missing) → merge** (`:24-25`).
- Calls: `readMeta` `:19`; `runCopy` `:20` (`lrep/lib/worktree.mjs:86`); `isLive` `:21` (`runs.ts:565`); `removeRunCopy` `:24` (`worktree.mjs:145`); `mergeRunCopy` `:25` (`worktree.mjs:96`); `recordHistory` `:24,26` (`lrep/lib/history.mjs:39`).
- Git commands: discard → `git worktree remove --force <dir>`, `git worktree prune` (`worktree.mjs:153,155`); merge → `git merge-file -p ours base theirs` per conflicting text file (`worktree.mjs:123`), `git hash-object` for gate files (`worktree.mjs:52,134`); on full success the copy is removed (`worktree.mjs:140`).
- Files read/written: `.lrep/runs/<id>.copy.json` (state; `removedAt` / `merge` written, `worktree.mjs:139,156`); workspace files merged back; appended lines to `.lrep/history.jsonl`, `.lrep/run-log.jsonl`, `.lrep/reviews.jsonl` (`worktree.mjs:24,130-133`); `.lrep/gates/latest.json|full.json` copied (`worktree.mjs:25,134`); `.lrep/runs/claims.jsonl` (`worktree.mjs:137`); history `run-copy-discarded` / `run-copy-merged {merged,conflicts}` counts (`:24,26`).
- Response 200: discard `{ removed: true }` (`:24`); merge `{ merged: string[], conflicts: string[], logs: number, kept: boolean, dir: string }` (`:27`, `worktree.mjs:141`).
- Errors: 400 person error (`:17`); 404 `This run has no copy.` — no meta or copy dir missing (`:20`); 409 `The run is still running.` (`:21`); 409 `{ error }` any thrown (`:28`), e.g. `<id> has no copy.`, `The copy of <id> is gone (<dir>).` (`worktree.mjs:98,100`); guard 403/415/409.

### `/api/runs/[id]/diff` — `src/app/api/runs/[id]/diff/route.ts`
- **Class / Epic / contract**: MVP · JOB-007 · agents-runs.json
- **Segment config**: `dynamic = 'force-dynamic'` (`:6`)
- **Methods**: GET (`:8`)
- Guard: CR(false) `:9`, RW `:10`.
- Input: path `id` `:11`.
- Calls: `readMeta` `:12`; `runDiff` `:15` (`src/lib/server/diff.ts:50`, uses `runChanges` `lrep/lib/snapshots.mjs:146`, `objectText` `snapshots.mjs:160`, `lineDiff` `snapshots.mjs:167`); `diffFiles` `:16,19` (`diff.ts:21`).
- Git commands (diffFiles): `git -C <dir> rev-parse --show-toplevel` (`diff.ts:14`), `git ls-files --error-unmatch` (`diff.ts:32`), `git diff HEAD -- <file>` (`diff.ts:33`); `execFileSync`, maxBuffer 4 MiB, errors → null (`diff.ts:8-10`).
- Files read: `.lrep/runs/<id>.json`, `.lrep/runs/<id>.snap.json`, `.lrep/runs/objects/<sha1>`, workspace files.
- Response 200:
  - run ended and has snapshot → `{ source: 'snapshot', files: FileDiff[], extra: FileDiff[] }` (`:19`); `extra` = `filesChanged` not in snapshot, diffed against git.
  - otherwise → `{ source: 'git', files: FileDiff[], extra: [] }` (`:16`).
  - `FileDiff {path, status:'modified'|'added'|'deleted'|'unknown', diff, truncated, by?:'agent'|'other'}` (`diff.ts:18`). Limits: 50 files (git path, `diff.ts:22`), 1000 (snapshot, `diff.ts:53`), diff text 60 000 chars (`diff.ts:6`), file > 2 000 000 bytes → `(file too large to show)` (`diff.ts:37`); missing object → `(file too large to keep a copy)` (`diff.ts:56`); path outside ws → status `unknown`, diff `outside workspace` (`diff.ts:25`). LCS line diff falls back to full -/+ blocks when lines product > 4 000 000 (`snapshots.mjs:170`), 3 lines context (`snapshots.mjs:183-185`).
- Errors: 404 `not found` (`:13`); guard 403/409.

### `/api/runs/[id]/revert` — `src/app/api/runs/[id]/revert/route.ts`
- **Class / Epic / contract**: MVP · JOB-007 · agents-runs.json
- **Segment config**: `dynamic = 'force-dynamic'` (`:7`)
- **Methods**: POST (`:10`)
- Guard: CR(true) `:11`, RW `:12`, `person` `:13`.
- Input: path `id` `:14`; body (RB `:18`) `all` (boolean, only `true` counts) `:19`.
- Calls: `readMeta` `:15`; `isLive` `:17`; `revertRun(ws,id,by,{all})` `:19` (`lrep/lib/snapshots.mjs:195`).
- Git commands: none (restores from `.lrep/runs/objects/`; not git).
- Files written: workspace files restored or deleted (`snapshots.mjs:227-233`); history `run-revert {run, restored(count), refused(paths), all?, by}` (`snapshots.mjs:234`).
- Response 200: `{ restored: string[], refused: {path, why}[] }` (`snapshots.mjs:235`). Refusal reasons (per file, still 200): `changed during the run, not by the agent's edit tools …` (`:211`), `not a work file a run may change` (`:215`, excludes `.git/.claude/.lrep`, people records `snapshots.mjs:27`, secret files `snapshots.mjs:23-24`), `a person changed it through LREP during the run` (`:216`), `changed after the run` (`:219`), `its earlier version was not kept (too large or missing)` (`:223`), `could not be written: <msg>` (`:232`).
- Errors: 400 person error (`:13`); 404 `not found` (`:16`); 409 `The run is still running. Stop it first.` (`:17`); 409 `{ error }` thrown by `revertRun` (`:20`): `Set your name first: a revert records who undid the run.` (`snapshots.mjs:196`), `<by> is not in the roster (Team page).` (`:197`), `<id> was already undone.` (`:198`), `workProblem` text (`:201`), `This run has no before/after snapshot (…)` (`:203`); guard 403/415/409.
- Notes: all checks run before any write (`snapshots.mjs:226`).

### `/api/runs/[id]/share` — `src/app/api/runs/[id]/share/route.ts`
- **Class / Epic / contract**: MVP · JOB-007 · agents-runs.json
- **Segment config**: `dynamic = 'force-dynamic'` (`:6`)
- **Methods**: POST (`:9`)
- Guard: CR(true) `:10`, RW `:11`, `person` `:12`.
- Input: path `id` `:13`; body (RB `:14`) `summary` (string) `:15`.
- Calls: `shareRunSummary(ws,id,summary,by)` `:15` (`lrep/lib/runlog.mjs:42`), secret scan `textRisks` (`runlog.mjs:47`, `lrep/lib/rules.mjs`).
- Git commands: **none** — "share" only appends a line to `.lrep/run-log.jsonl` (`runlog.mjs:52`), which the team shares through git separately (`runlog.mjs:1-3`).
- Response 200: `{ entry: RunLogEntry }` (`:15`) — `{id,by,agent,mode,step,target,prompt(≤300),status,startedAt,endedAt,costUsd,files,machine,parentId,summary,sharedBy,sharedAt,model?}` (`runlog.mjs:11-13`).
- Errors: 400 person error (`:12`); 409 `{ error }` (`:16`): `A person shares a run summary, after reading it.` (env `LREP_AGENT=1`, `runlog.mjs:43`), `Set your name first: a shared summary says who shared it.` (`:44`), `Write the summary (at least 10 characters).` (`:46`; text trimmed, `\r` removed, max 2000), `The summary contains what looks like a secret (<title>). Remove it before sharing.` (`:48`), `<id> is not in the team run log (only finished agent runs started from LREP are).` (`:50`), `The run is still running.` (`:51`); guard 403/415/409.
- Notes: does not call `readMeta`/`isLive`; status is taken from the team run log.

### `/api/runs/by-group` — `src/app/api/runs/by-group/route.ts`
- **Class / Epic / contract**: MVP · JOB-007 · agents-runs.json
- **Segment config**: `dynamic = 'force-dynamic'` (`:5`)
- **Methods**: GET (`:8`)
- Guard: CR(false) `:9`, RW `:10`.
- Input: none.
- Calls: `runsByGroup` `:11` (`src/lib/server/run-summary.ts:14`; uses `loadMapAnalysis`, `loadJobs`, `nextStatusProblems` from `lrep/lib/workspace.mjs`, `listRunMetas`).
- Files read: `mapping/analysis/*` (confirmed groups), `docs/renewal/jobs/*`, `.lrep/runs/*.json` [open: exact analysis file names are inside `loadMapAnalysis`, not read here].
- Response 200: `{ groups: GroupRuns[], unassigned: number }` (`run-summary.ts:38`); `GroupRuns {id,title,epic:{id,status}|null,waitsOn,runs,costUsd,blocked,failed,last:{id,at,status,step}|null,steps:{[label]:n}}` (`run-summary.ts:11`). Step labels from regex table (`run-summary.ts:5-10`), fallback `Other`. Run → group via `JOB-\d+` in prompt or group id token (`run-summary.ts:29-30`).
- Errors: guard 403/409.
- Notes: `costUsd` summed as JS floating-point (`run-summary.ts:34`).

### `/api/runs/queue` — `src/app/api/runs/queue/route.ts`
- **Class / Epic / contract**: MVP · JOB-007 · agents-runs.json
- **Segment config**: `dynamic = 'force-dynamic'` (`:6`)
- **Methods**: GET (`:10`), POST (`:17`)
- Shared view (`:8`): `{ waiting: {prompt,at}[], running: {prompt,run}[] (queue entries whose run meta status is running), errors: {prompt,error}[], atOnce: number }`. `atOnce` = `parallelRuns()` = clamp(1..10, floor(env `LREP_PARALLEL_RUNS`) || 3) (`src/lib/server/run-queue.ts:10`).
- Queue file: `.lrep/runs/step-queue.json` (`run-queue.ts:13`), `{waiting, started(last 50), errors(last 20)}` (`run-queue.ts:12,41`).

**GET** — Guard CR(false) `:11`, RW `:12`. Calls `readRunQueue` (`run-queue.ts:15`), `queueRunning` (`run-queue.ts:24`). Response 200 view. Errors: guard only.

**POST**
- Guard: CR(true) `:18`, RW `:19`.
- Input: body (RB `:20`) `clear` (truthy) `:21`; `prompts` (string[]) `:23`.
- Calls: `clearRunQueue` `:21` (`run-queue.ts:59`, empties `waiting` only); `runAll` `:23` (`run-queue.ts:47`): keeps unique trimmed prompts matching `^\/[\w-]+(\s|$)` (skill commands only), skips ones already waiting/running, resets `errors`, then `pumpRunQueue` (`run-queue.ts:27-44`) starts `startAgentRun({agent:'main', mode:'edit', prompt})` while running < atOnce; duplicate → recorded as started; conflict/limit → stays waiting; other error → `errors[]`.
- Commands: Claude agent runs (edit mode) per started prompt.
- Response 200 view (`:21`, `:23`).
- Errors: 400 `Agent runs are off (Settings → You and AI agents).` (`:22`; checked after `clear`); 400 `{ error }` (`:24`) e.g. `No agent steps to run.` (`run-queue.ts:49`); guard 403/415/409.
- Notes: queue continues server-side — a run-finished hook pumps the queue when any run ends (`run-queue.ts:62`). Status code for agents-off here is **400** (vs 403 in `/api/runs` POST).

### `/api/reviews` — `src/app/api/reviews/route.ts`
- **Class / Epic / contract**: MVP · JOB-007 · agents-runs.json
- **Segment config**: `dynamic = 'force-dynamic'` (`:9`)
- **Methods**: GET (`:14`), POST (`:30`)

**GET**
- Guard: CR(false) `:15`, RW `:16`.
- Input: query `kind` (`spec|code`, set `:11`), `target` (required) `:18`.
- Calls: `reviewView` `:20` (`src/lib/server/reviews.ts:19`; `reviewState`, `acceptProblems`, `codeFiles` from `lrep/lib/reviews.mjs`).
- Files read: `.lrep/reviews.jsonl` (`lrep/lib/reviews.mjs:23`), Epic/spec/code files.
- Response 200: `{ kind, target, state, last, problems: string[], files: [] | codeFiles }` (`reviews.ts:21`).
- Errors: 400 `kind (spec|code) and target required` (`:19`); guard 403/409.

**POST**
- Guard: CR(true) `:31`, RW `:32`; `whoAmI` `:34`.
- Input: body (RB `:33`): `verdict` (`accepted`|`changes-requested`) `:36`; `note` (string, ≤2000) `:38`; either `run` (string) `:40` or `kind` (`spec|code`) + `target` `:41`.
- Calls: `reviewRun(ws, run, verdict, note, by, agentsEnabled())` `:40` (`reviews.ts:37-58`); `startAgentRun` `:46` (edit mode, prompt `/job-spec <target> — review by <by>, changes requested: <note>` or `/implement-job …`); `recordReview` `:48` (`lrep/lib/reviews.mjs:117`).
- Commands: Claude agent run when changes requested and agents enabled (`:46`; `reviews.ts:53` continues the run's session with `parentId`).
- Files written: `.lrep/reviews.jsonl` append (`reviews.mjs:144-146`); `.lrep/history.jsonl` `review` (`reviews.mjs:147`); accepted spec/code content kept via `keepSigned` (`reviews.mjs:140`).
- Response 200: run review → `{ review, artifact: Review|null, followUp: string|null }` (`reviews.ts:47,57`); kind/target → `{ review, followUp }` (`:49`). `Review {at,kind,target,verdict,hash,content?,by,note,run,followUp}` (`reviews.mjs:143`).
- Errors: 400 `Set your name in Settings first: a review records who reviewed.` (`:35`); 400 `verdict must be accepted or changes-requested` (`:37`); 400 `run, or kind (spec|code) and target, required` (`:42`); 400 `Say what has to change.` (`:45`); 409 for `RunConflictError`, else 400 `{ error }` (`:51`) incl. `Unknown agent run.` (`reviews.ts:39`), `The run is still working; review it when it ends.` (`reviews.ts:40`), `Agent runs are off: turn them on in Settings to send the change request to the agent.` (`reviews.ts:52`), `Not ready to accept:\n- …` (`reviews.mjs:136`), role errors from `requireRole` (`reviews.mjs:126-128`), `<by> owns <id>; another developer reviews and accepts its code.` (`reviews.mjs:130`), `<by> is not in the team roster.` (`reviews.mjs:131`), and all `startAgentRun` messages; guard 403/415/409.
- Notes: in the kind/target path with agents off, changes-requested is recorded without a follow-up run (`:46`).

---

## JOB-006 standard-check

### `/api/harness` — `src/app/api/harness/route.ts`
- **Class / Epic / contract**: MVP · JOB-006 · standard-check.json
- **Segment config**: `dynamic = 'force-dynamic'` (`:5`)
- **Methods**: GET (`:7`), POST (`:14`)

**GET**
- Guard: CR(false) `:8`, RW `:9`.
- Calls: `standardChecks(ws)` `:10` (`lrep/lib/harness.mjs:96`; 26 `add({area…})` call sites, ids `C01…` `harness.mjs:98`).
- Response 200: `{ checks: Check[], files: null }` (`:10`); `Check {id, area, check, result:'PASS'|'WARN'|'FAIL', detail, where}` (`harness.mjs:98,105`).
- Errors: guard 403/409. [open: exceptions thrown inside `standardChecks` are not caught by the route → framework 500.]

**POST**
- Guard: CR(true) `:15`, RW `:16`. Body not read.
- Calls: `writeHarness(ws)` `:17` (`harness.mjs:249-264`).
- Files written: `docs/.harness-state.yaml`, `mapping/trace/requirements-trace.csv` (header `req_id,epic,menu_group,status,legacy_citations,api_endpoints,parity,new_code`), `reviews/standard-validation-<yyyyMMdd>.md` (`harness.mjs:252-262`).
- Response 200: `{ checks: Check[], rows: number, files: { state, trace, report } }` (workspace-relative paths, `harness.mjs:263`).
- Errors: 400 `{ error }` any thrown (`:18`); guard 403/415/409.

---

## Later routes (Epic "— (later, REQ-F-LATER-003)")

### `/api/pieces` — `src/app/api/pieces/route.ts`
- **Class**: later · — · — | **Segment**: `dynamic='force-dynamic'` (`:6`) | **Methods**: GET `:9`, POST `:16`
- GET: CR(false) `:10`, RW `:11`; `piecesOverview` `:12` (`lrep/lib/pieces.mjs`); 200 overview object. Errors guard only.
- POST: CR(true) `:17`, RW `:18`, RB `:19`; body `pieces` (array, required) `:20`; `savePieces(ws, pieces, whoAmI)` `:21`; 200 `piecesOverview`. Errors: 400 `pieces[] required` (`:20`); 400 `{ error }` thrown (`:22`); guard. Note: `whoAmI` may be `unknown` (not rejected in route).

### `/api/pieces/accept` — `src/app/api/pieces/accept/route.ts`
- **Class**: later | **Segment**: `dynamic='force-dynamic'` (`:6`) | **Methods**: POST `:9`
- CR(true) `:10`, RW `:11`, RB `:12`; body `piece` (string), `note` (string) `:13`; `acceptPiece(ws, piece, whoAmI, note)` `:13`; 200 `piecesOverview`. Errors: 400 `{ error }` thrown (`:14`); guard.

### `/api/pieces/start` — `src/app/api/pieces/start/route.ts`
- **Class**: later | **Segment**: `dynamic='force-dynamic'` (`:7`) | **Methods**: GET `:10`, POST `:17`
- GET: CR(false) `:11`, RW `:12`; `renewalSteps(ws)` `:13` (`lrep/lib/build.mjs`); 200 object.
- POST: CR(true) `:18`, RW `:19`, RB `:20`; body `piece` (string) `:21`; `startPiece(ws, piece, whoAmI)` `:21` (`lrep/lib/pieces.mjs`); 200 `renewalSteps`. Errors: 400 `{ error }` (`:22`); guard.

### `/api/gate-steps` — `src/app/api/gate-steps/route.ts`
- **Class**: later | **Segment**: `dynamic='force-dynamic'` (`:11`) | **Methods**: GET `:22`, POST `:29`
- View (`:13-20`): reads `.lrep/gates.json` `steps` (`:14-15`), `loadProject` (`lrep/lib/workspace.mjs`), `suggestGates` / `gateMismatches` (`lrep/lib/evolve.mjs`); returns `{ current: {id,label,required}[], suggested: {id,label,required}[], mismatches, same: boolean }` (`:19`).
- GET: CR(false) `:23`, RW `:24`; 200 view. [open: malformed `.lrep/gates.json` → `JSON.parse` throws uncaught → 500.]
- POST: CR(true) `:30`, RW `:31`, `person` `:32`; body not read; writes `.lrep/gates.json` = suggested config + `$comment` `… Applied by <by> on <yyyy-mm-dd>.` (`:36`, `writeJson` `lrep/lib/fsutil.mjs`); history `edit` `quality gate steps` (`:35`); 200 view. Errors: 400 person error (`:32`); guard. No try/catch.

### `/api/parity` — `src/app/api/parity/route.ts`
- **Class**: later | **Segment**: `dynamic='force-dynamic'` (`:9`), `maxDuration = 600` (`:10`) | **Methods**: GET `:12`, POST `:19`
- GET: CR(false) `:13`, RW `:14`; `parityView` `:15` (`src/lib/server/parity.ts:5`); 200.
- POST: CR(true) `:20`, RW `:21`, `person` `:22`, RB `:23`; body `action`:
  - `config` → `setParityConfig` with optional `legacyBase`, `newBase`, `testEnvironments` (bool), `signIn` (`'accounts'`|null), `loginPath`, `auth.{legacy,new}` (`:25`).
  - `case` → `updateCase(ws, id, {params, query, body, ignore, note, enabled})` (`:26`); history detail includes `ignoreWhy` (≤300) (`:29`).
  - `run` → `freshBackend(ws, newBase)` (`src/lib/server/appserver.ts:137`; may SIGTERM and restart the backend dev process, waits up to 90×1 s, `appserver.ts:142,146`) then `await runParity(ws,{by})` (`lrep/lib/parity.mjs:367`) — sends real HTTP requests to both configured bases (`:18`).
  - history `edit` `parity <action>` for config/case (`:29`).
  - 200 `parityView`. Errors: 400 person (`:22`); 400 `action must be config, case or run` (`:28`); 400 `{ error }` thrown (`:31`); guard.
- Notes: long-running synchronous request (up to 600 s).

### `/api/delivery` — `src/app/api/delivery/route.ts`
- **Class**: later | **Segment**: `dynamic='force-dynamic'` (`:8`) | **Methods**: GET `:11`, POST `:22`
- GET: CR(false) `:12`, RW `:13`; query `format=md` → **`text/markdown; charset=utf-8`** body `proofReport(ws)` with `content-disposition: attachment; filename="delivery-proof[-<version>].md"` (`:14-16`); else 200 JSON `deliveryInfo(ws)` (`:18`) (`lrep/lib/delivery.mjs`).
- POST: CR(true) `:23`, RW `:24`, `person` `:25`, RB `:26`; body `action` must be `tag` (`:28`); `requireRole(ws, by, ['Operations','PM','Team Lead'], 'Tagging the release')` (`:29`, `lrep/lib/team.mjs`); `tagRelease(ws, version, commit)` (`:32`, `src/lib/server/gitops.ts:155-167`).
  - Git: `rev-parse --verify <commit>^{commit}`, `rev-parse --verify refs/tags/<tag>^{commit}`, `tag -a <tag> <commit> -m "Release <tag>"`, `push --quiet origin refs/tags/<tag>` (timeout 120 s) (`gitops.ts:159-165`).
  - 200 `{ tag, pushed: boolean, note: string|null }` (`gitops.ts:164,166`).
  - Errors: 400 person (`:25`); 400 `action must be tag` (`:28`); 400 `No release matches the current approval: record the release first (Ship readiness).` (`:31`); 400 `{ error }` (`:33`): role error, `Not a release version.`, `The release has no commit recorded.`, `Commit <c> is not in this clone: get the team's work first.`, `Tag <tag> already names another commit.`, git tag stderr (`gitops.ts:157-163`); guard.

### `/api/release` — `src/app/api/release/route.ts`
- **Class**: later | **Segment**: none | **Methods**: POST `:7`
- CR(true) `:8`, RW `:9`, RB `:10`, `whoAmI` `:11`; body `version`, `notes` (strings) `:13`; `recordRelease(ws, {version, notes}, by)` (`lrep/lib/signoff.mjs`); 200 `{ ok: true, release }` (`:13`).
- Errors: 400 `Set your name in Settings first: a release records who released it.` (`:12`); 400 `{ error }` (`:14`); guard. Note: LREP never deploys (`:6`).

### `/api/app` — `src/app/api/app/route.ts`
- **Class**: later | **Segment**: `dynamic='force-dynamic'` (`:8`) | **Methods**: GET `:22`, POST `:29`
- accounts view (`:11-19`): `{ all: user|null, groups: {id,title,user,from,signedIn}[] }` — never a password (`:10`).
- GET: CR(false) `:23`, RW `:24`; 200 `{ ...appStatus(ws), signedIn, demoPassword: boolean, accounts }` (`:25`; `appStatus` `src/lib/server/appserver.ts:55`, sides report `log: .lrep/runs/app-<side>.log` `appserver.ts:57`).
- POST: CR(true) `:30`, RW `:31`, RB `:32`; body `action`:
  - `start` → `startApp(ws)` (`:34`; `appserver.ts:79`, spawns each side's dev command detached in `backend/`/`frontend/`, stdout/stderr to `.lrep/runs/app-<side>.log`, writes `.lrep/runs/app-started.json`, pids `.lrep/runs/app-pids.json`, `appserver.ts:61,89-99`).
  - `stop` → `stopApp(ws)` (`:35`; process-group SIGTERM `appserver.ts:115`).
  - `signin` → body `group` (string, `*`/empty = all), `user`, `password` (`:40-41`); `signInWithForm` (`:42`, `lrep/lib/screencompare.mjs:664`, headless Chromium via Playwright `screencompare.mjs:523`); `saveAccount` (`:43`); 200 `{ ...appStatus, signedIn, at, accounts }` (`:44`).
  - Errors: 400 `action is start, stop or signin` (`:46`); 400 `{ error }` (`:47`); guard.
- Notes: a password from the body is stored by `saveAccount` only when it is not the demo password (`:36-37`) [open: storage location inside `screencompare.mjs`].

### `/api/legacy-run` — `src/app/api/legacy-run/route.ts`
- **Class**: later | **Segment**: `dynamic='force-dynamic'` (`:5`) | **Methods**: GET `:8`, POST `:14`
- GET: CR(false) `:9`, RW `:10`; 200 `legacyStatus(ws)` (`src/lib/server/legacyserver.ts:37`; includes `log: '.lrep/runs/legacy-run.log'`, `blanked`, `db`, `legacyserver.ts:43`).
- POST: CR(true) `:15`, RW `:16`, RB `:17`; `action`: `start` → `await startLegacy(ws)` (`:19`; `legacyserver.ts:61`, spawns build/start commands, detached, probes URL up to ~1 min, `legacyserver.ts:52,86-95`; state `.lrep/runs/legacy-run.json` `legacyserver.ts:20`); `stop` → `stopLegacy` (`:20`; group SIGTERM `legacyserver.ts:113`). 200 status object.
- Errors: 400 `action is start or stop` (`:21`); 400 `{ error }` (`:22`) e.g. `<cmd> took longer than <n>s`, `<cmd> failed (exit <code>); see .lrep/runs/legacy-run.log`, `the legacy did not answer within a minute; see .lrep/runs/legacy-run.log` (`legacyserver.ts:54-55,95`); guard.

### `/api/preview` — `src/app/api/preview/route.ts`
- **Class**: later | **Segment**: `dynamic='force-dynamic'` (`:5`) | **Methods**: GET `:8`, POST `:16`
- GET: CR(false) `:9`, RW `:10`; `readPreview` `:11` (`src/lib/server/preview.ts:14`, from `.lrep/project.json` `preview`, `preview.ts:12`); `probe` both URLs in parallel `:12` (`preview.ts:46`; `fetch` GET, `redirect:'manual'`, 2.5 s timeout, `preview.ts:49`); 200 `{ ...cfg, status: { legacy: {url,ok,detail}, new: {url,ok,detail} } }` (`:13`).
- POST: CR(true) `:17`, RW `:18`, RB `:19`; body `legacyUrl`, `newUrl`, `path.{legacy,new}` (`:22-24`); `writePreview` (`:25`, `preview.ts:29`, writes `.lrep/project.json`); 200 same shape. Errors: 400 `{ error }` (`:28`); guard.

### `/api/schedule` — `src/app/api/schedule/route.ts`
- **Class**: later | **Segment**: `dynamic='force-dynamic'` (`:6`) | **Methods**: GET `:9`, POST `:17`
- GET: CR(false) `:10`, RW `:11`; `computeSchedule`, `scheduleReport` (`lrep/lib/schedule.mjs`) `:12-13`; 200 `{ schedule, report }`.
- POST: CR(true) `:18`, RW `:19`, RB `:20`, `whoAmI` `:21`; `action`:
  - `plan` → `savePlan(ws, {workdays:number[]?, holidays:string[], estimates:object, targets:object}, by)` (`:25-30`); 200 `{ schedule, report }` (`:36`).
  - `snapshot` → `snapshotSchedule(ws, by)` (`:32`; report kept in `docs/reports/` per `:16`); 200 `{ ok: true, file, report }` (`:33`).
  - Errors: 400 `Set your name in Settings first: the plan records who set it.` (`:22`); 400 `action must be plan or snapshot` (`:34`); 400 `{ error }` (`:38`); guard.

### `/api/autopilot` — `src/app/api/autopilot/route.ts`
- **Class**: later | **Segment**: `dynamic='force-dynamic'` (`:7`) | **Methods**: GET `:10`, POST `:16`
- GET: CR(false) `:11`, RW `:12`; 200 `readAutopilot(ws)` (`src/lib/server/autopilot.ts:21`): `{ on, by, piece, startedAt, steps: {at,title,kind,run?,result?}[], stopped: {at,reason,needsYou}|null, max: 15 }` (`autopilot.ts:14-17`).
- POST: CR(true) `:17`, RW `:18`, `whoAmI` `:19`, RB `:21`; body `on` (only `true` turns on) `:22-23`; `setAutopilot(ws, on, by)` (`autopilot.ts:41`): writes `.lrep/runs/autopilot.json` (atomic tmp+rename, `autopilot.ts:25-30`), history `autopilot-started`/`autopilot-stopped` (`autopilot.ts:31-37,50`); when turned on schedules `autopilotStep` asynchronously (`autopilot.ts:51`), which may start agent/command runs. 200 AutoState.
- Errors: 400 `Set your name in Settings first: the steps auto-pilot takes are recorded in your name.` (`:20`); 403 `Agent runs are disabled. Turn them on in Settings (AI agents).` when `on:true` and agents off (`:22`); guard. No try/catch.

---

## Operation counts
| Group | Route files | Methods |
|---|---|---|
| JOB-007 agents-runs | 10 | 13 (runs GET/POST, runs/[id] GET, cancel POST, copy POST, diff GET, revert POST, share POST, by-group GET, queue GET/POST, reviews GET/POST) |
| JOB-006 standard-check | 1 | 2 (harness GET/POST) |
| later | 12 | 22 |
| **Total** | **23** | **37** |

## Open items
- [open: cancel kills only the direct `claude` PID (SIGTERM, SIGKILL after 5 s); no process-tree/group kill — Claude's tool subprocesses may survive (`runs.ts:360,560-561`). Spring needs an explicit decision.]
- [open: cancel/isLive work only for runs owned by the same server process (`globalThis` map, `runs.ts:99-101`); runs started by another LREP process return 409 `run is not active`.]
- [open: `/api/harness` GET and `/api/gate-steps` GET/POST, `/api/autopilot` POST have no try/catch — library exceptions become framework 500s.]
- [open: agents-off status differs: 403 in `/api/runs` POST and `/api/autopilot` POST, 400 in `/api/runs/queue` POST.]
- [open: `/api/runs/[id]/copy` treats any `action` other than `discard` (including missing) as merge.]
- [open: `costUsd` aggregated as floating point in `run-summary.ts:34` (USD spend; not money-at-rest, but §5.6 decimal rule may apply).]
- [open: `/api/runs/by-group` — exact analysis files read by `loadMapAnalysis` not traced in this fragment.]
- [open: `/api/app` signin — where `saveAccount` stores a non-demo password (`lrep/lib/screencompare.mjs`) not traced.]
