> Part of [legacy-analysis.md](../legacy-analysis.md) — §5 Routes, part C: decide-specify (JOB-004), design (JOB-005)
> Baseline: Worklyn reference `lrep-web` (commit `5e92767`), SHA-256 `64e9c36b31844f5e7b7fc6ec41bc0cdba0fd9f7a92754c4134920e525242d3c8` (CR-001). Cite `file:line` only; no flagged value (S1 exception AMB-009).
---

---

# 5. Routes in detail, part C — JOB-004 decide-specify (11 files) · JOB-005 design (10 files)

Reference root: `C:\Users\ksg-usr\.worklyn\worker\references\dadeda939f05` (read-only). All paths below are relative to it.

## Common conventions in this slice (apply to every entry unless stated)

- **Guard**: `checkRequest(req, mutating)` (`src/lib/server/guard.ts:12`) then `requireWorkspace()` (`src/lib/server/guard.ts:28`). GET handlers pass `mutating=false`; POST handlers pass `true`. Guard errors: see §guard (403 non-loopback host, 403 cross-origin, 415 non-JSON, 409 no workspace). Body via `readBody(req)` (`src/lib/server/guard.ts:36`) — returns `{}` for missing / non-JSON / non-object bodies, so no 400 is produced for a malformed body.
- **Dynamic params**: Next 15 style — the handler's second argument is `{ params: Promise<{...}> }` and every route `await`s it. No route uses `generateStaticParams`. Validation is per-route (stated below).
- **Error shape**: JSON `{ "error": string }` unless stated. Default content type of `NextResponse.json` is `application/json`.
- **Who-acts helpers**: `whoAmI(ws)` (`src/lib/server/who.ts:9`) = env `LREP_USER` → Settings `userName` → `git config user.name` (spawns `git -C <ws> config user.name`, `src/lib/server/who.ts:5`) → `'unknown'`. `person(ws)` (`src/lib/server/who.ts:14`) returns `{ error: 'Set your name in Settings first: LREP records who made each change.' }` when unknown (`src/lib/server/who.ts:16`).
- **History**: `recordHistory(ws, event)` (`lrep/lib/history.mjs:39`) appends one JSON line to `.lrep/history.jsonl` (`lrep/lib/history.mjs:10`, `:43`); write failures are swallowed (`lrep/lib/history.mjs:44`).
- **Team roles**: `requireRole` (`lrep/lib/team.mjs:50`) throws a plain `Error` "`<what>` needs the role `<roles>` in the team roster; …" (`lrep/lib/team.mjs:53`); the HTTP status it becomes depends on the route's catch.
- **Agent runs**: `startAgentRun` (`src/lib/server/runs.ts:267`) spawns the Claude CLI (`spawn(claudeBin(), …)`, `src/lib/server/runs.ts:360`) with env `LREP_RUN_ID`, `LREP_AGENT=1`, `LREP_AGENT_SCOPE`, optional `LREP_WRITE_ONLY`; it throws `RunConflictError` (`src/lib/server/runs.ts:171`; e.g. `:292`, `:300`), `RunDuplicateError` (`src/lib/server/runs.ts:177`, message "This step is already running (<id>).", thrown at `:282`) or `Error` (`:269`–`:298`). Run storage is under `.lrep/runs` (`lrep/lib/workspace.mjs:35`) — details in the runs fragment.
- `agentsEnabled()` (`src/lib/server/config.ts:30`) = env `LREP_ENABLE_AGENTS === '1'` or Settings `agentsEnabled`.

Workspace paths used below (`lrep/lib/workspace.mjs:28-45`): decisions `docs/renewal/decisions/` (`:38`), jobs `docs/renewal/jobs/` (`:37`), project `.lrep/project.json` (`:31`).

---

## JOB-004 decide-specify (contract `decide-specify.json`) — 11 route files, 12 operations

### `/api/decisions/[id]/advise` — `src/app/api/decisions/[id]/advise/route.ts`
- **Class / Epic / contract**: MVP · JOB-004 · decide-specify.json
- **Segment config**: `export const dynamic = 'force-dynamic'` (`:7`)
- **Methods**: GET (`:10`), POST (`:19`)

**GET** — the advisor conversations about one decision
- Guard: `checkRequest(req, false)` `:11`; `requireWorkspace()` `:12`.
- Input: path `id` from `await params` `:13`; validated `/^DEC-\d{3,}$/` `:14`.
- Calls: `advisorThreads(ws, id)` `:15` (def `src/lib/server/decision-advice.ts:6`; filters run metas with `agent === 'decision-advisor'` and prompt starting `/decision-brief <id>` — `decision-advice.ts:3`, `:10`); `agentsEnabled()` `:15`.
- Files read: run metadata via `listRunMetas` (`decision-advice.ts:7`). Written: none.
- Response 200 JSON `{ threads: [{ root: <runId>, runs: [{ id, status, prompt, startedAt }] }], agentsEnabled: boolean }` `:15`. Threads sorted newest root first; runs oldest first (`decision-advice.ts:13-14`).
- Errors: 400 `invalid id` `:14`; guard (§guard).

**POST** — ask the read-only advisor (new explanation or follow-up)
- Guard: `checkRequest(req, true)` `:20`; `requireWorkspace()` `:21`.
- Input: path `id` `:22` (same regex `:23`); body `question` (string, optional; non-string → `''`) and `parentId` (string, optional; non-string → `null`) `:27`.
- Calls: `askAdvisor(ws, id, {question, parentId})` `:27` (def `decision-advice.ts:18`): question whitespace-collapsed, max 2000 chars (`:19`); with `parentId` continues the thread via `startAgentRun({agent:'decision-advisor', mode:'plan', prompt:q, parentId:last.id})` (`:26`), else `startAgentRun({agent:'decision-advisor', mode:'plan', prompt:'/decision-brief <id>[ — q]'})` (`:28`).
- Commands spawned: Claude CLI via `startAgentRun` (`runs.ts:360`).
- Response: 201 `{ runId }` `:28`; 200 `{ runId, existing: true }` when an identical run is already going (`RunDuplicateError`) `:30`.
- Errors: 400 `invalid id` `:23`; 403 `Agent runs are off. Turn them on in Settings (AI agents).` `:24`; 409 for `RunConflictError` `:31`; 400 for any other error `:31`, including `That conversation is not about this decision.` (`decision-advice.ts:22`), `Write your question.` (`:23`), `The advisor is still answering. Wait for it, then ask.` (`:25`), and `startAgentRun` errors (e.g. `prompt is empty`, `unknown agent: decision-advisor`, `parent run has no session to continue` — `runs.ts:269`, `:271`, `:293`).
- Notes: agent mode `plan` (read-only); long-running work continues after the response.

### `/api/decisions/[id]/defer` — `src/app/api/decisions/[id]/defer/route.ts`
- **Class / Epic / contract**: MVP · JOB-004 · decide-specify.json
- **Segment config**: none
- **Methods**: POST (`:8`)
- Guard: `checkRequest(req, true)` `:9`; `requireWorkspace()` `:10`.
- Input: path `id` `:11` (regex `/^DEC-\d{3,}$/` `:14`); body `reason` (string, trimmed, required ≥10 chars) `:13`, `:15`; `expect` (string, optional — status the person saw) `:20`; `consulted` (array of run ids, optional) `:20`.
- Order of checks: id regex `:14` → reason length `:15` → decision exists `:16-17` → name set `:18-19` → `deferDecision` `:20`. Note: body is read before the id check (`:12`).
- Calls: `loadDecisions(ws)` `:16` (def `lrep/lib/workspace.mjs:124`); `whoAmI(ws)` `:18`; `validConsulted(ws, id, body.consulted)` `:20` (def `decision-advice.ts:32`; keeps only ids of succeeded advisor runs for this decision, dedup, max 20 — `:34-35`); `deferDecision(ws, id, reason(collapsed whitespace, max 500), who, {expect?, consulted})` `:20` (def `lrep/lib/workspace.mjs:845`).
- Files written: the decision file `docs/renewal/decisions/<file>` — frontmatter `status: deferred`, `resolved: <date>`, `decision: "Deferred: <reason>"`, `resolved_by`, optional `consulted`; replaces/appends `## Decision` section (`workspace.mjs:853-862`); history event `{type:'decision', id, to:'deferred', by, outcome, consulted?}` (`workspace.mjs:863`).
- Response 200 `{ ok: true, id, deferredBy: <who> }` `:21`.
- Errors: 400 `invalid id` `:14`; 400 `Say why and until when it is deferred (at least 10 characters).` `:15`; 404 `not found` `:17`; 400 `Set your name in Settings first: a decision records who made it.` `:19`; **409 for any error thrown by `deferDecision`** `:20`, including `No decision <id>` (`workspace.mjs:847`), the `ConflictError` "<id> is <status> now …; it was <expect> when you opened it. Reload and read it first." (`:848`), `requireRole` role error when a team exists and the caller is not the owner (`:850`), `<id> is already resolved.` (`:852`).

### `/api/decisions/[id]/reopen` — `src/app/api/decisions/[id]/reopen/route.ts`
- **Class / Epic / contract**: MVP · JOB-004 · decide-specify.json
- **Segment config**: none
- **Methods**: POST (`:7`)
- Guard: `checkRequest(req, true)` `:8`; `requireWorkspace()` `:9`.
- Input: path `id` `:10` (regex `/^DEC-\d{3,}$/` `:11`); body `why` (string) `:13`.
- Calls: `reopenDecision(ws, id, whoAmI(ws), String(b.why ?? ''))` `:13` (def `lrep/lib/decisionassist.mjs:95`).
- Files written: decision file — frontmatter `status: open`; `## Decision` replaced by "_Reopened by <by>: <why ≤300> (earlier answer: <≤200>)_" (`decisionassist.mjs:102-105`); history `{type:'decision', id, to:'open', by, why}` (`:106`).
- Response 200 `{ ok: true }` `:13`.
- Errors: 400 `invalid id` `:11`; **400 for every thrown error** `:14`: `Set your name first.` (`decisionassist.mjs:96`), `Say why it is answered again (at least 10 characters).` (`:97`), `No decision <id>` (`:99`), `<id> is open already.` (`:100`), `requireRole` error (`:101`).
- Notes: unlike defer/resolve, no-name and not-found are 400 (thrown), not 404.

### `/api/decisions/[id]/resolve` — `src/app/api/decisions/[id]/resolve/route.ts`
- **Class / Epic / contract**: MVP · JOB-004 · decide-specify.json
- **Segment config**: none
- **Methods**: POST (`:9`)
- Guard: `checkRequest(req, true)` `:10`; `requireWorkspace()` `:11`.
- Input: path `id` `:12` (regex `:14`); body `summary` (string, trimmed) `:16`; `accept` (`'suggestion'` to accept the suggested answer) `:17`; `understood` (must be boolean `true`) `:25`; `expect` (string, optional) `:30`; `consulted` (array, optional) `:30`.
- Logic: if `accept === 'suggestion'`: load decision `:18`, take `suggestedAnswer(d)` only when `status === 'open'` `:19` (def `lrep/lib/decisionassist.mjs:56`), summary = `suggestionSummary(s)` `:21` (def `decisionassist.mjs:77`: "Option N: <text> — Why: <why> (the suggested answer, accepted)", max 500).
- Calls: `loadDecisions` `:18`, `:26`; `whoAmI` `:28`; `validConsulted` `:30`; `resolveDecision(ws, id, summary(collapsed, max 500), who, {expect?, consulted})` `:30` (def `lrep/lib/workspace.mjs:759`).
- Files written: decision file — frontmatter `status: resolved`, `resolved: <date>`, `decision: <summary>`, `resolved_by`, optional `consulted`; `## Decision` section "<summary>\n\n_Resolved <date> by <by>._" (`workspace.mjs:767-779`); history `{type:'decision', id, to:'resolved', by, outcome, consulted?}` (`:780`).
- Response 200 `{ ok: true, id, resolvedBy: <who> }` `:31`.
- Errors (in order): 400 `invalid id` `:14`; 409 `<id> has no suggested answer to accept (or it is answered already). Answer it on its page.` `:20`; 400 `Write the decision in a sentence (at least 10 characters).` `:23`; 400 `Read what this decision affects and tick "I understand what this decision changes" first.` `:25`; 404 `not found` `:27`; 400 `Set your name in Settings first: a decision records who made it.` `:29`; **409 for any error thrown by `resolveDecision`** `:30` (`No decision <id>` `workspace.mjs:761`; ConflictError `:762`; role error `:764`; `<id> is already resolved.` `:766`).
- Notes: comment states agents cannot reach this (CLI hooks block it) `:8` — the route itself has no agent check.

### `/api/decisions/upcoming` — `src/app/api/decisions/upcoming/route.ts`
- **Class / Epic / contract**: MVP · JOB-004 · decide-specify.json
- **Segment config**: `export const dynamic = 'force-dynamic'` (`:5`)
- **Methods**: GET (`:8`)
- Guard: `checkRequest(req, false)` `:9`; `requireWorkspace()` `:10`.
- Input: none.
- Calls: `upcomingDecisions(ws)` `:11` (def `lrep/lib/upcoming.mjs:12`).
- Response 200 `{ decisions: UpcomingDecision[] }` `:11`; item shape `{ id, title, blocking, category, file, piece, now, options: string[], suggestion: {option,text,why,from}|null, waits: string[] }` (`lrep/lib/upcoming.d.mts:2`).
- Errors: guard only (no try/catch; an exception becomes a framework 500).

### `/api/jobs/[id]` — `src/app/api/jobs/[id]/route.ts`
- **Class / Epic / contract**: MVP · JOB-004 · decide-specify.json
- **Segment config**: `export const dynamic = 'force-dynamic'` (`:5`)
- **Methods**: GET (`:7`)
- Guard: `checkRequest(req, false)` `:8`; `requireWorkspace()` `:9`.
- Input: path `id` via `(await params).id` `:10` — **no format validation in the route**; lookup is by exact `data.id` match (`src/lib/server/jobdoc.ts:15`).
- Calls: `loadJobDoc(ws, id)` `:10` (def `src/lib/server/jobdoc.ts:50`).
- Files read: job file in `docs/renewal/jobs/`, decisions, legacy files cited by "Behavior today" via `citedCode` (`jobdoc.ts:29`; reads from `evidenceRoot(ws)` = legacy folder or masked copy, `lrep/lib/workspace.mjs:739-743`; skips absolute/`..` paths, `.env`/`.pem`/`.key`/`.p12`/`.jks`, files >2 MB, max 60 snippets, lines truncated to 400 chars — `jobdoc.ts:22-23`, `:36-43`).
- Response 200 JSON `{ data, errors, file, mtimeMs, sections: [{..., required}], evidence, decisions: [{id,title,status}], code: CodeSnippet[], screens, readiness: string[] }` (`jobdoc.ts:55-66`). `mtimeMs` is the optimistic-concurrency token used by `/sections`.
- Errors: 404 with thrown message for any error `:11` (e.g. `No job <id>` `jobdoc.ts:16`); guard.

### `/api/jobs/[id]/ask` — `src/app/api/jobs/[id]/ask/route.ts`
- **Class / Epic / contract**: MVP · JOB-004 · decide-specify.json
- **Segment config**: none
- **Methods**: POST (`:11`)
- Guard: `checkRequest(req, true)` `:12`; `requireWorkspace()` `:13`.
- Input: path `id` `:15` (no format check); body `instruction` (string, trimmed, max 4000, required) `:17-18`; `section` (section id, optional) `:21`.
- Logic: loads job doc `:20`; if `section` given it must exist and not be `locked` `:21-22`; builds an edit prompt naming the file, the instruction, the scope, the rules for "Behavior today" citations and REQ-IDs `REQ-F-<GROUP>-001`, and an instruction to run `./.lrep/lrep check` `:23-32`.
- Calls: `loadJobDoc` `:20`; `startAgentRun(ws, { agent: 'main', mode: 'edit', prompt })` `:34`.
- Commands spawned: Claude CLI (edit mode) via `runs.ts:360`; the prompt tells the agent to run `./.lrep/lrep decision new` and `./.lrep/lrep check` `:30-31`.
- Response 201 `{ runId }` `:35`.
- Errors: 403 `Agent runs are off. Turn them on in Settings or the Agent Console.` `:14` (checked before params/body); 400 `Write what Claude should do.` `:18`; 404 with `loadJobDoc` message `:20`; 400 `That section cannot be edited.` `:22`; 409 `RunConflictError` / 400 other `:36`.
- Notes: `RunDuplicateError` is not special-cased here → 400 with "This step is already running (<id>)." `:36`.

### `/api/jobs/[id]/check` — `src/app/api/jobs/[id]/check/route.ts`
- **Class / Epic / contract**: MVP · JOB-004 · decide-specify.json
- **Segment config**: none
- **Methods**: POST (`:8`)
- Guard: `checkRequest(req, true)` `:9`; `requireWorkspace()` `:10`.
- Input: **the `[id]` path param is not read** (handler signature takes only `req`, `:8`); body `text` (string, max 200 000 chars) `:12`.
- Calls: wraps text as `## Behavior today\n\n<text>\n` `:12`; `checkEvidence(evidenceRoot(ws), body)` `:13` (defs `lrep/lib/evidence.mjs:49`, `lrep/lib/workspace.mjs:739`); `citedCode(ws, body)` `:14` (def `jobdoc.ts:29`).
- Files read: legacy files cited (read-only). Written: none (live check, nothing saved — comment `:7`).
- Response 200 `{ ruleResults, citations, code }` `:14`.
- Errors: guard only; no try/catch (exceptions → framework 500).
- Notes: POST used for a read-only computation (needs Origin + JSON content type).

### `/api/jobs/[id]/reopen` — `src/app/api/jobs/[id]/reopen/route.ts`
- **Class / Epic / contract**: MVP · JOB-004 · decide-specify.json
- **Segment config**: none
- **Methods**: POST (`:7`)
- Guard: `checkRequest(req, true)` `:8`; `requireWorkspace()` `:9`; `person(ws)` `:10`.
- Input: path `id` `:12` (no format check); body `reason` (string, max 1000) `:12`.
- Calls: `reopenJob(ws, id, reason, who.by)` `:12` (def `lrep/lib/lifecycle.mjs:95`).
- Files written: job file — appends to `## Change requests` "- <date> by <by> (was <from>): <why>", frontmatter `status: specified`, `status_by`, `status_at` (`lifecycle.mjs:106-114`); history `job-status` and `job-reopen` events (`:115-116`).
- Response 200 `{ id, from, to: 'specified' }` (`lifecycle.mjs:117`, returned at route `:12`).
- Errors: 400 `Set your name in Settings first: LREP records who made each change.` `:10`; **400 for every thrown error** `:13`: `Set your name first: a change request records who asked for it.` (`lifecycle.mjs:96`), role error requiring PM / Team Lead / Tech Lead (`:97`), `Say what has to change and why (at least 10 characters).` (`:99`), `No job <id>` (`:101`), out-of-scope message (`:103`), `<id> is <from>: a change request reopens work that was built (in progress, implemented or verified). Edit the spec instead.` (`:105`).

### `/api/jobs/[id]/sections` — `src/app/api/jobs/[id]/sections/route.ts`
- **Class / Epic / contract**: MVP · JOB-004 · decide-specify.json
- **Segment config**: none
- **Methods**: POST (`:8`)
- Guard: `checkRequest(req, true)` `:9`; `requireWorkspace()` `:10`; `person(ws)` `:11`.
- Input: path `id` `:19`; body `op` ∈ `update|add|delete` `:13-18`; `mtimeMs` (number, required for concurrency) `:19`;
  - `update`: `id` (section id), `text` (max 200 000), `heading` (optional) `:15`;
  - `add`: `after` (section id or null), `heading`, `text` (max 200 000) `:16`;
  - `delete`: `id` `:17`.
- Calls: `saveJobSection(ws, id, Number(b.mtimeMs), edit)` `:19` (def `jobdoc.ts:75`): refuses if `|file mtime − mtimeMs| > 1` (`jobdoc.ts:77`); rewrites body via `editSections` keeping frontmatter and required sections `Behavior today`, `Acceptance criteria`, `Tests`, `Design` (`jobdoc.ts:10`, `:78-80`); then `recordHistory({type:'edit', what:'epic section <op>', target:id, detail: heading|null, by})` `:19`.
- Files written: job file `docs/renewal/jobs/<file>` (`jobdoc.ts:80`); `.lrep/history.jsonl`.
- Response 200 = full `loadJobDoc` view (as GET `/api/jobs/[id]`) (`jobdoc.ts:81`).
- Errors: 400 person error `:11`; 400 `op must be update, add or delete` `:18`; 409 `StaleEditError` "This job changed on disk since you opened it (an agent run or another editor). Reload to see the latest version; your text is still in the editor." (`jobdoc.ts:77`, mapped `:20`); 400 any other (`No job <id>`, `editSections` errors such as locked/required sections) `:20`.

### `/api/jobs/[id]/status` — `src/app/api/jobs/[id]/status/route.ts`
- **Class / Epic / contract**: MVP · JOB-004 · decide-specify.json
- **Segment config**: none
- **Methods**: POST (`:9`)
- Guard: `checkRequest(req, true)` `:10`; `requireWorkspace()` `:11`; `person(ws)` `:12`.
- Input: path `id` `:14`; body `status` (string; one of `JOB_STATUSES`) `:15`; `from` (string, optional — status the person saw) `:15`.
- Calls: `setJobStatus(ws, id, status, who.by, {from?})` `:15` (def `lrep/lib/workspace.mjs:700`); then if `readPieces(ws)` (def `lrep/lib/pieces.mjs:28`) → `writeMenuManifest(ws)` (def `lrep/lib/pieces.mjs:247`) `:15`; returns `loadJobDoc(ws, id)` `:15`.
- Files written: job file frontmatter `status`, `status_by`, `status_at` (`workspace.mjs:713-716`); history `job-status` event with `commit`/`branch`/`uncommitted` for `implemented`/`verified` (`workspace.mjs:719`); menu manifest when a piece plan exists [open: target path of `writeMenuManifest` not traced — see pieces fragment].
- Commands spawned: `git -C <ws> rev-parse HEAD`, `rev-parse --abbrev-ref HEAD`, `status --porcelain` when the new status is `implemented` or `verified` (`workspace.mjs:672-676`).
- Response 200 = `loadJobDoc` view `:15`.
- Errors: 400 person `:12`; **409 `ConflictError`** "<id> changed from <from> to <status> … since you opened it. Reload and look again." (`workspace.mjs:704`, mapped `:16`); 400 other `:16`: `status must be one of …` (`workspace.mjs:701`), `No job <id>` (`:703`), out-of-scope (`:707`), W2/W3/W5/W6 readiness messages from `jobStatusProblems` (`workspace.mjs:684-696`).

---

## JOB-005 design (contract `design.json`) — 10 route files, 17 operations

### `/api/contracts/[group]` — `src/app/api/contracts/[group]/route.ts`
- **Class / Epic / contract**: MVP · JOB-005 · design.json
- **Segment config**: `export const dynamic = 'force-dynamic'` (`:10`)
- **Methods**: GET (`:12`), POST (`:20`)
- Param validation: the route does not validate `group`; `contractFor` (`lrep/lib/contract.mjs:130`) enforces `GROUP_ID = /^[a-z][a-z0-9-]{0,40}$/` (`contract.mjs:21`, `:131`), requires confirmed groups (`:133`) and a confirmed group of that id (`:135`).
- Files: `contracts/<group>.openapi.json` (`contract.mjs:20`), state `contracts/<group>.lrep.json` (`contract.mjs:19`).

**GET**
- Guard: `checkRequest(req, false)` `:13`; `requireWorkspace()` `:14`.
- Input: path `group` `:15`.
- Calls: `contractView(ws, group)` `:15` (def `src/lib/server/contracts.ts:7`).
- Response 200 `{ group: {id,title,screens}, file, exists, editedByPerson, reviewValid, state, invalidJson, ops: [{method,path,summary,source,decision,guards,tables,body:[{name,type,required}],responses:[{status,description,schema}],unmeasured}], problems, reqs, candidates: [{id,file,line,tables,included,includable,waitingOn}], dataDecisions, json, mtimeMs }` (`contracts.ts:26-34`). `json` = file on disk or the generated draft text; `mtimeMs` = 0 when not drafted (`contracts.ts:33`).
- Errors: 404 with thrown message `:16` (`invalid group id`, `Menu groups are not confirmed yet.`, `No confirmed group "<group>".` / out-of-scope — `contract.mjs:131-135`).

**POST** — `action` ∈ `draft | include | exclude | review | save | responses`
- Guard: `checkRequest(req, true)` `:21`; `requireWorkspace()` `:22`; `person(ws)` `:23`.
- Input: path `group` `:24`; body:
  - `draft`: `force` (boolean) `:27` → `writeContract(ws, group, {force})` (def `contract.mjs:288`; writes openapi + state files `:292-294`).
  - `include` / `exclude`: `route` (legacy route id) `:28` → `setIncluded(ws, group, route, on)` (def `contract.mjs:299`; writes state `:307`, then re-drafts `:308`).
  - `review` `:29` → `reviewContract(ws, group, who.by)` (def `contract.mjs:312`; requires role `Architect` `:313`).
  - `save`: `mtimeMs` (number), `text` (max 2 000 000) `:33-34` → `saveContractText` (def `contract.mjs:444`; must parse and contain `openapi` string + `paths` object `:447-448`; writes pretty JSON `:450`).
  - `responses`: `mtimeMs`, `method`, `path`, `rows` (array, max 20; each `status`, `description` max 500, `schema` max 100 000) `:35` → `setResponses` (def `contract.mjs:459`; writes `:479`).
- Concurrency (save/responses only): route stats `contracts/<group>.openapi.json` `:31-32` (0 if absent) and refuses when `mtimeMs` is not finite or differs by >1 `:33`.
- History: for every action except `review`: `{type:'edit', what:'contract <action>', target: group, detail: route | "<method> <path>" | null, by}` `:38` (review records its own history inside `reviewContract`).
- Response 200 = `contractView(ws, group)` `:39`.
- Errors: 400 person `:23`; 409 `The contract changed on disk since you opened it (an agent run or another editor). Reload; your text is still in the editor.` `:33`; 400 `action must be draft, include, exclude, review, save or responses` `:37`; caught errors `:40` → JSON `{ error, edited: boolean }` with **409 when `ContractEditedError`** (`contract.mjs:290` "<file> was edited by a person since LREP drafted it; regenerating would replace those edits.", `:304`) else 400 (e.g. `contract.mjs:302`, `:303`, `:315`, `:317`, `:321`, `:322`, `:447`, `:448`, `:461`, `:464`, `:465`, `:469`, `:470`, `:472`, `:475`, role error `:313`).
- Notes: for `save`/`responses` the route builds the file path from the unvalidated `group` and calls `statSync` on it (`:31-32`) before `contractFor` validates the id (read-only mtime probe). [open: whether Spring should validate `group` before this probe — behaviour as-is only.]

### `/api/design` — `src/app/api/design/route.ts`
- **Class / Epic / contract**: MVP · JOB-005 · design.json
- **Segment config**: `export const dynamic = 'force-dynamic'` (`:11`)
- **Methods**: GET (`:13`), POST (`:22`)
- Files (`lrep/lib/design.mjs:22-28`): `docs/design/design.lrep.json` (state), `docs/design/adr/ADR-001-tech-stack.md`, `docs/design/DEV-PLAN.md`, `docs/design/TEST-PLAN.md`, `docs/design/architecture-overview.md`, `docs/design/risk-register.md`.

**GET**
- Guard: `checkRequest(req, false)` `:14`; `requireWorkspace()` `:15`.
- Calls: `designView(ws)` `:16` (def `src/lib/server/design.ts:17`).
- **Side effect on GET**: when groups are confirmed, `ensureHarnessCandidates(ws)` and `writeDesignDocs(ws)` run (`design.ts:21`) — refreshes measured blocks of the design docs (writes files).
- Response 200 `{ briefs, drafts, ready, facts, layers, fits, proposal, harnessMissing, candidates: [{..., problems, assessed}], assessments, chosen, chosenBy, chosenAt, groups: [{id,title}], risks: {measured, register, levels, statuses}|null, docs: [{key, g2, title, rel, mtimeMs, required, sections, problems}], g2: {...gateState, preconditions} }` (`design.ts:30-41`). Doc keys `adr | devPlan | testPlan | archOverview | riskRegister` (`design.ts:14`).
- Errors: guard only (no try/catch).

**POST** — `action` switch `:30-59`
- Guard: `checkRequest(req, true)` `:23`; `requireWorkspace()` `:24`; `person(ws)` `:26` (after `readBody` `:25`).
- Input: helper `str(v, max=600)` truncates `:19`. Candidate `fields` = `name`(80), `frontend`, `backend`, `database`, `hosting`, `notes` (600 each) `:28`.
  - `add-candidate` → `addCandidate(ws, fields, by)` `:31` (def `design.mjs:109`)
  - `take-proposed`: `index` (number) → `takeProposedCandidate` `:32` (def `design.mjs:217`)
  - `add-harness` → `addHarnessCandidates` `:33` (def `design.mjs:167`)
  - `update-candidate`: `id` (4) + only the field keys present in the body `:35` → `updateCandidate` (def `design.mjs:242`)
  - `remove-candidate`: `id` → `removeCandidate` `:36` (def `design.mjs:253`)
  - `assess`: `fact`(200), `candidate`(4), `fit`(10)/`note`(300) or `fit: null` to clear `:37` → `assess` (def `design.mjs:263`)
  - `use-briefs`: `candidate`, `facts` (array of strings ≤200, or null) `:38` → `takeBriefs` (def `lrep/lib/stackbrief.mjs:207`)
  - `use-drafts`: `doc` (one of DOC_KEYS, optional) `:39` → `fillDrafts` (def `lrep/lib/designdrafts.mjs:163`)
  - `choose`: `candidate` (string or `null` to clear) `:40` → `chooseCandidate` (def `design.mjs:289`)
  - `risk`: any of `id, key, risk, likelihood, impact, owner, mitigation, status` (≤400 each) `:41-46` → `saveRisk` (def `design.mjs:583`)
  - `order`: `order` (array of group ids ≤60) `:47` → `setOrder` (def `design.mjs:304`)
  - `section`: `doc` ∈ DOC_KEYS `:49`, `op` update/add/delete with `id`(120), `text`(200 000), `heading`(120), `after`(120) `:50-54`, `mtimeMs` `:55` → `saveDesignSection(ws, doc, mtimeMs, edit)` (def `design.ts:46`; stale check `design.ts:49`; writes the doc file `design.ts:51`).
- History: unless `action === 'choose'` with a non-null candidate, records `{type:'edit', what:'design <action>[ <doc>]', target: id|candidate|fact|"proposed #<index+1>" (≤200) or null, detail: 'stack choice cleared' for choose else null, by}` `:60`.
- Files written: `docs/design/design.lrep.json` and/or the five design docs (via lrep/lib/design.mjs, designdrafts.mjs, stackbrief.mjs) [open: per-function file writes inside design.mjs/designdrafts.mjs/stackbrief.mjs not traced line by line].
- Response 200 = `designView(ws)` `:61`.
- Errors: 400 person `:26`; 400 `unknown document` (section `:49`; use-drafts throws `:39` → caught 400); 400 `op must be update, add or delete` `:54`; 400 `unknown action` `:58`; **409 `StaleEditError`** "This document changed on disk since you opened it (an agent run or another editor). Reload to see the latest version; your text is still in the editor." (`design.ts:49`, mapped `:62`); 400 any other thrown error `:62`.

### `/api/screens` — `src/app/api/screens/route.ts`
- **Class / Epic / contract**: MVP · JOB-005 · design.json
- **Segment config**: `export const dynamic = 'force-dynamic'` (`:16`)
- **Methods**: GET (`:19`), POST (`:34`)
- Files: designs `docs/design/screens/<group>/<screenId>.html` (`lrep/lib/screens.mjs:75`, `:90`), versions `docs/design/screens/<group>/.versions/` (`screens.mjs:594`), state `docs/design/screens/screens.lrep.json` (`screens.mjs:76`), queue `.lrep/runs/screen-queue.json` (`src/lib/server/screen-queue.ts:16`), comparison results/shots `.lrep/screen-compare/<group>/<screenId>.{json,design.png,built.png}` (`lrep/lib/screencompare.mjs:24`, `:259-260`), mapping review `docs/design/screens/mapping-review.json` (`lrep/lib/screenmap.mjs:14`).

**GET** — `?path=` one screen's workbench; else the list
- Guard: `checkRequest(req, false)` `:20`; `requireWorkspace()` `:21`.
- Input: query `path` (optional) `:22`.
- Calls: with path `screenWork(ws, path)` + `agentsEnabled()` `:24` (def `src/lib/server/screens.ts:76`); without `screensList(ws)` `:24` (def `screens.ts:34`).
- Response 200: list = `{ groups: [{id,title,epic,screens:[{path,file,state,acceptedBy,acceptedAt,work,run}]}], counts:{none,draft,accepted,changed}, total, scoped, confirmed, signedBefore, drawing, waiting }` (`screens.ts:26-31`, `:57`); one screen = `{ mapping, path, group:{id,title}, check, state, acceptance, versions, runs, legacyUrl, running, built, agentsEnabled }` (`screens.ts:60-73`, `:88-99`).
- Errors: 404 with thrown message `:25` (e.g. "<path> belongs to "<title>", which is outside the renewal scope: it stays on the legacy and gets no design." / "<path> is not a screen of a confirmed menu group." `screens.ts:81`).

**POST** — action dispatch (order matters)
- Guard: `checkRequest(req, true)` `:35`; `requireWorkspace()` `:36`.
- Group-level actions (no `path` needed):
  - `design-group` / `clear-queue`: `group` `:44`. design-group: 403 if agents off `:40`; 409 with joined `styleProblems(ws)` lines if the style is not settled `:42` (def `lrep/lib/stylekit.mjs:66`); `designGroup(ws, group)` (def `screen-queue.ts:65`) → 200 `{ started: string[], queued, running, skipped }`; clear-queue → `clearGroupQueue` (def `screen-queue.ts:89`) → 200 `{ removed: n }` `:45`; errors 400 `:46` (`Not a menu group in the renewal scope.` `screen-queue.ts:69`; `Every screen of this group has a design. Change one on its own page.` `:72`; first start error `:84`).
  - `redraw-all`: `groups` (array, optional) `:52`; 403 agents off `:50`; 409 style problems `:51`; `redrawAll` (def `screen-queue.ts:122`) → 200 `{ started, queued, skipped }`; 400 `:53` (`Every screen with a design is being drawn or waiting already.` / `No screen has a design yet: use Design with agent on each group.` `screen-queue.ts:132`).
  - `pump` → 200 `resumeScreenQueue(ws)` `{ started, error, waiting }` `:55` (def `screen-queue.ts:102`; never throws).
  - `clear-all` → clears every group's queue, 200 `{ removed: n }` `:56`.
  - `accept-all` → 200 `acceptAllPassing(ws, whoAmI(ws))` `{ accepted: string[], failed: [{path, why}] }` `:58` (def `lrep/lib/screens.mjs:497`; type `screens.d.mts:18`); 400 `:59`.
  - `use-modern-style` → 200 `switchToModernScreenStyle(ws, <cwd>/kit/templates, who)` `{ kept, acceptancesToRenew }` `:63` (def `screens.mjs:662`; type `screens.d.mts:29`); 400 `:64`.
- Screen-level actions: body `path` `:66`; `groupOfScreen(ws, path)` `:67` (def `screens.ts:108`) must be non-null else 400 `Not a screen of a menu group in the renewal scope.` `:68`; then 409 `The agent is changing this screen now (run <id>). Wait until it finishes.` when `runningFor` finds a running run `:70-71` (def `screens.ts:103`).
  - `ask`: 403 agents off `:74`; `instruction` (collapsed, max 2000) `:75`; 400 `Write what should change on this screen.` when empty and a design exists `:76`; `startScreenRun(ws, group, path, request?)` `:77` (def `screen-queue.ts:24`; keeps current design as a version, starts `startAgentRun({agent:'main', mode:'edit', prompt:'/screen-design <path>[ — request]', writeOnly:[design file], scope:'screens-only'})` `screen-queue.ts:28-31`) → **201** `{ runId, kept }` `:78`.
  - Then name required: 400 `Set your name in Settings first: LREP records who accepted or restored a design.` `:80-81`.
  - `compare`: optional `base` (app URL) and `route` (new route) saved to `.lrep/project.json` `preview` via `writePreview` `:85-86` (def `src/lib/server/preview.ts:29`; URL must be http/https `preview.ts:24-25`; screen paths must start with `/` `preview.ts:37`); **awaits** `compareScreen(ws, path, {by})` `:87` (def `lrep/lib/screencompare.mjs:567`) → 200 `{ ok: true, result }` `:88`.
  - `skip`: `reason` → 200 `skipComparison(...)` `:90` (def `screencompare.mjs:354`).
  - `keep`: `reason` → 200 `keepDifferences(...)` `:91` (def `screencompare.mjs:332`).
  - `signin`: `base` (optional; else `appUrl(ws)` def `screencompare.mjs:165`, else `about:blank`) — **fire-and-forget** `signIn(...)` (def `screencompare.mjs:691`), errors swallowed `:94`; → **202** `{ ok: true }` `:95`.
  - `accept`: `note` → 200 `{ ok: true, ...acceptScreen(ws, path, by, note) }` = `{ ok, state, acceptance }` `:97` (def `screens.mjs:513`; type `screens.d.mts:17`).
  - `map-review`: `ids` (`'*'` or array) or `id`; `verdict` ∈ `ok|flag` else null; `note` → 200 `reviewMapping(...)` `:98-101` (def `lrep/lib/screenmap.mjs:87`).
  - `restore`: `version` → 200 `{ ok: true, ...restoreVersion(ws, group, path, version, by) }` `:103` (def `screens.mjs:618`).
  - otherwise 400 `Unknown action.` `:104`.
- Errors (screen-level catch `:105-106`): 409 for `RunConflictError`, else 400 with message (e.g. `compareScreen`: "<path> is not a screen in the renewal scope." `screencompare.mjs:569`, "The design of <path> is not accepted: there is nothing to build to yet." `:570`, "Where does the new app run? …" `:574`, playwright-core missing `:500`, "No browser could be started …" `:524`, "The built page did not open (<url>): is the app running? …" `:600`; `keepDifferences`/`skipComparison` messages `screencompare.mjs:333-343`, `:355-362`; `startScreenRun` style problem `screen-queue.ts:27`).
- Commands spawned: Claude CLI (ask/design-group/redraw-all, via `runs.ts:360`); Chromium via playwright-core — headless for `compare` (`screencompare.mjs:519-524`, `:576`), **headed (visible window) for `signin`** (`screencompare.mjs:692`); `git config user.name` via `whoAmI`.
- Files written: screen design versions, `screens.lrep.json`, `.lrep/runs/screen-queue.json` (`screen-queue.ts:18-21`), `.lrep/project.json` preview block (`preview.ts:41`), comparison result + PNGs under `.lrep/screen-compare/` (`screencompare.mjs:583`, `:620`, `:648`), sign-in storage state **outside the workspace** at `${LREP_HOME|~/.lrep}/compare-signin/<sha256(ws)[0..12]>[-group].json` (`screencompare.mjs:386`, `:696-700`), mapping review file, `.lrep/history.jsonl`.
- Notes: `compare` holds the request open for the whole browser comparison; `signin` returns immediately while a browser window stays open until the person closes it (`screencompare.mjs:703`). Queue pumping also continues on run completion (`screen-queue.ts:96`).

### `/api/screens/flows` — `src/app/api/screens/flows/route.ts`
- **Class / Epic / contract**: MVP · JOB-005 · design.json
- **Segment config**: `export const dynamic = 'force-dynamic'` (`:6`)
- **Methods**: GET (`:9`), POST (`:16`)
- File: `docs/design/screens/flows.json` (`lrep/lib/flows.mjs:18`).

**GET**
- Guard: `checkRequest(req, false)` `:10`; `requireWorkspace()` `:11`.
- Calls: `flowView(ws)` (def `flows.mjs:86`), `asIsFlows(ws)` (def `flows.mjs:295`) `:12`.
- Response 200 `{ ...FlowView, asis: AsIsFlow[] }` `:12` (types `lrep/lib/flows.d.mts:7`, `:13`).
- Errors: guard only.

**POST** — `action` ∈ `layout | link | unlink | asis`
- Guard: `checkRequest(req, true)` `:17`; `requireWorkspace()` `:18`.
- Input:
  - `layout`: `layout` object `{ [path]: {x, y} }` `:21` → `saveFlowLayout` (def `flows.mjs:150`; non-finite entries ignored, rounded `:152`) → 200 `{ layout }`. **No name required** (checked before `whoAmI` `:22`).
  - `link`: `from`, `el` (optional), `to` `:23` → `addFlowLink` (def `flows.mjs:120`) → 200 `{ ...FlowView, asis }`.
  - `unlink`: `id` `:24` → `removeFlowLink` (def `flows.mjs:138`) → 200 `{ ...FlowView, asis }`.
  - `asis` `:26` → `applyAsIs(ws, by)` (def `flows.mjs:350`) → 200 `{ ...view, asis, result: { added, waiting, kept } }`.
- Files written: `flows.json`; history `flow-link` / `flow-unlink` (`flows.mjs:133`, `:145`).
- Errors: 400 `action is link, unlink, asis or layout` `:27`; 400 any thrown `:28` (e.g. `Both screens must be screens of the renewal.` `flows.mjs:124`, `A screen cannot open itself.` `:125`, "<path>: accept its design first; flows link accepted designs." `:126`, "\"<el>\" is not a marked element of <from>." `:128`, `No such link.` `:142`, and the name check done by `person(ws, by)` inside flows.mjs `:121`, `:139`).

### `/api/screens/render` — `src/app/api/screens/render/route.ts`
- **Class / Epic / contract**: MVP · JOB-005 · design.json
- **Segment config**: `export const dynamic = 'force-dynamic'` (`:4`)
- **Methods**: GET (`:7`)
- Guard: `checkRequest(req, false)` `:8`; `requireWorkspace()` `:9`.
- Input: query `path` (default `''`), `version` (optional) `:10-11`.
- Calls: `renderDesign(ws, path, version)` `:11` (def `src/lib/server/screens.ts:125`): null unless `path` belongs to a scoped group (`screens.ts:126-127`); `version` must match `^<screenId>\.YYYY-MM-DDTHH-MM-SS-mmmZ\.html$` (`isVersionOf`, `lrep/lib/screens.mjs:596`; `screens.ts:130`); reads the design or `.versions/<version>` file and `docs/design/screens/_base.css` (`screens.ts:128-136`; `screens.mjs:77`); injects `<meta charset>`, viewport, `<style data-lrep-base>` with the base CSS (escaping `</style`) into `<head>` and appends an inline helper script before `</body>` (`screens.ts:115-120`, `:137-139`).
- Response: **text/html** (not JSON). 200 `content-type: text/html; charset=utf-8` `:14`. Headers on both 200 and 404 `:12`: `content-security-policy: <PREVIEW_CSP>` (`screens.ts:122`: `default-src 'none'; style-src 'unsafe-inline'; img-src data:; font-src data:; script-src 'unsafe-inline'; form-action 'none'; base-uri 'none'; sandbox allow-scripts`), `x-content-type-options: nosniff`, `cache-control: no-store`, `referrer-policy: no-referrer`.
- Errors: **404 HTML** body `<!doctype html><p style="font:14px system-ui;color:#6b7280;padding:24px">No design yet.</p>` when `renderDesign` returns null `:13`; guard errors are JSON.
- Notes: helper script posts `{lrep:'picked', id, text}` to the parent via `postMessage` and listens for `{lrep:'highlight'|'notes'}` (`screens.ts:115-120`) — part of the iframe contract.

### `/api/screens/shot` — `src/app/api/screens/shot/route.ts`
- **Class / Epic / contract**: MVP · JOB-005 · design.json
- **Segment config**: `export const dynamic = 'force-dynamic'` (`:6`)
- **Methods**: GET (`:9`)
- Guard: `checkRequest(req, false)` `:10`; `requireWorkspace()` `:11`.
- Input: query `path` (default `''`), `which` ∈ `design | built` `:13`.
- Calls: `groupOfScreen(ws, path)` `:14` (def `screens.ts:108`); `shotFiles(ws, group, path)[which]` `:16` (def `lrep/lib/screencompare.mjs:260` → `.lrep/screen-compare/<group>/<screenId>.<which>.png`).
- Response: **binary** 200, whole file read into memory (`readFileSync`) `:18`; headers `content-type: image/png`, `cache-control: no-store`, `x-content-type-options: nosniff` `:18`.
- Errors: 404 plain text body `not found` (no content type set) when group unknown or `which` invalid `:15`, or file missing `:17`.

### `/api/screens/style` — `src/app/api/screens/style/route.ts`
- **Class / Epic / contract**: MVP · JOB-005 · design.json
- **Segment config**: `export const dynamic = 'force-dynamic'` (`:9`)
- **Methods**: GET (`:12`), POST (`:22`)
- Files (`lrep/lib/stylekit.mjs:27-28`, `:170-171`): `docs/design/screens/style.json`, `docs/design/screens/_samples/<type>.html`, `_samples/.versions/<name>/`, `docs/design/screens/_reference/<name>/`, base CSS `docs/design/screens/_base.css`; app templates `<cwd>/kit/templates` (`src/lib/server/stylekit.ts:9`).

**GET**
- Guard: `checkRequest(req, false)` `:13`; `requireWorkspace()` `:14`.
- Calls: `styleView(ws)` `:15` (def `src/lib/server/stylekit.ts:12`).
- Response 200 `{ state, accepted, base, theme, chosen, presets: [{id,label,note,theme}], types: [{..., screens}], samples: {[typeId]: html}, agentsOn, runs: [{id,status,startedAt,endedAt,by,request,reference,error,answer≤1500}], versions (≤15), references }` (`stylekit.ts:21-31`).

**POST** — `action` ∈ `apply | accept | type | redesign | restore | reference-add | reference-remove`
- Guard: `checkRequest(req, true)` `:23`; `requireWorkspace()` `:24`. `whoAmI` `:25` (no route-level name check; lrep functions check).
- Input / calls:
  - `apply`: `theme` → `applyStyle(ws, theme, by, kitTemplates())` `:28` (def `stylekit.mjs:80`; writes base CSS and `style.json` `:92`, `:94`).
  - `accept` → `acceptSamples(ws, by)` `:29` (def `stylekit.mjs:100`; writes `style.json` `:110`).
  - `type`: `path`, `type` (string or null) → `setPageType` `:30` (def `stylekit.mjs:135`; writes `style.json` `:142`).
  - `redesign`: `request`, `reference` (optional) → `startStyleRun(ws, request, reference, by)` `:31` (def `src/lib/server/style-run.ts:12`; keeps a style version, then `startAgentRun({agent:'main', mode:'edit', prompt: stylePrompt(...), writeOnly: styleWriteOnly(), scope:'style-only'})` `style-run.ts:20-21`) → **201** `{ ...styleView, runId }`.
  - `restore`: `version` → `restoreStyleVersion` `:32` (def `stylekit.mjs:195`; copies `_base.css` and samples back `:200-201`).
  - `reference-add`: `from` (local path; resolved by `allowedPath` def `src/lib/server/fsbrowse.ts:19`) and/or `files` (array ≤300 of `{path, base64}` or `{path, text}`), `name` (optional), `note` (optional) `:33-41` → `importReference` (def `stylekit.mjs:219`; writes files under `_reference/<name>/` and `reference.lrep.json` `:259-260`) → 200 `{ ...styleView, added }` `:40`.
  - `reference-remove`: `name` → `removeReference` `:42` (def `stylekit.mjs:274`).
- Response 200 = `styleView(ws)` `:44` (except redesign 201, reference-add with `added`).
- Errors: 400 `That path is not found, or it is outside the folders LREP may read (your home folder).` `:36`; 400 `Choose a folder or file, or add files from your computer.` `:38`; 400 `action is apply, accept, type, redesign, restore, reference-add or reference-remove` `:43`; 400 for every thrown error `:45` (note: **no 409 mapping here**, including `startStyleRun`'s `Claude is redesigning the style now (run <id>). Wait until it finishes.` `style-run.ts:19` and `RunConflictError`), e.g. `Agent runs are off. Turn them on in Settings (AI agents).` (`style-run.ts:13`), `Set your name in Settings first: LREP records who asked for the redesign.` (`:14`), `Write what should change (or choose a reference to follow).` (`:16`), `That reference is not in the workspace any more.` (`:17`), stylekit messages (`stylekit.mjs:81-82`, `:101-106`, `:136-137`, `:196-198`, `:220-221`, `:237`, `:254`, `:275-277`) including agent refusals when env `LREP_AGENT === '1'`.
- Commands spawned: Claude CLI for `redesign` (`runs.ts:360`).
- Notes: `reference-add` reads arbitrary local files/folders under the allowed browse roots; uploaded files arrive as base64 or text inside the JSON body.

### `/api/screens/reference/[name]/[...path]` — `src/app/api/screens/reference/[name]/[...path]/route.ts`
- **Class / Epic / contract**: MVP · JOB-005 · design.json
- **Segment config**: `export const dynamic = 'force-dynamic'` (`:6`)
- **Methods**: GET (`:17`)
- Guard: `checkRequest(req, false)` `:18`; `requireWorkspace()` `:19`.
- Input: path params `name` (string) and catch-all `path` (string[]) from `(await ctx.params) ?? {}` `:20`. Validation `:21`: `name` must match `/^[a-z0-9-]+$/`; `path` must be a non-empty array.
- Path resolution: `root = <referenceDir(ws)>/<name>` `:22` (`referenceDir` = `docs/design/screens/_reference`, `lrep/lib/stylekit.mjs:171`); file = `join(root, ...path.map(decodeURIComponent))` `:23` (each segment is URI-decoded again by the route); `realpathSync` `:25`; refused unless root exists, the real path stays inside `realpathSync(root)` (`relative(...)` not starting with `..`), it is a regular file, and it is not `reference.lrep.json` `:26`.
- Content type by extension `:8-11`, `:27`: `.html/.htm` text/html, `.css` text/css, `.svg` image/svg+xml, `.png` image/png, `.jpg/.jpeg` image/jpeg, `.gif` image/gif, `.webp` image/webp, `.json` application/json; anything else `text/plain; charset=utf-8`. `text/*` types get `; charset=utf-8` appended `:28`.
- Response: **binary/text file body** 200 (`readFileSync`, whole file) `:28`; headers `content-security-policy: script-src 'none'; connect-src 'none'; form-action 'none'`, `x-content-type-options: nosniff`, `cache-control: no-store` `:28`.
- Errors: **404 plain text `Not found`** for invalid params `:21`, unresolvable path `:25`, outside root / not a file / the metadata file `:26`.
- Notes: [open: Next already decodes catch-all segments; the extra `decodeURIComponent` means a segment containing `%25xx` is decoded twice, and a malformed `%` sequence throws (→ framework 500). Spring must decide whether to mirror this.]

### `/api/prototype` — `src/app/api/prototype/route.ts`
- **Class / Epic / contract**: MVP · JOB-005 · design.json
- **Segment config**: `export const dynamic = 'force-dynamic'` (`:7`)
- **Methods**: GET (`:16`), POST (`:32`)

**GET** — `?view=html | download`, else JSON
- Guard: `checkRequest(req, false)` `:17`; `requireWorkspace()` `:18`.
- Input: query `view` `:19`.
- `view=html` / `view=download`: `prototypeHtml(ws, {mode: 'lrep' | 'export'})` `:21` (def `lrep/lib/prototype.mjs:100`; read-only — builds one self-contained HTML page with accepted designs, base CSS, links, flows embedded as JSON in `<script type="application/json" id="proto-data">`, `prototype.mjs:115-133`). Response **text/html** 200, headers `content-type: text/html; charset=utf-8`, `cache-control: no-store`, `x-content-type-options: nosniff`, `referrer-policy: no-referrer` `:22`; plus for `html` the CSP `:23` (`default-src 'none'; style-src 'unsafe-inline'; img-src data:; font-src data:; script-src 'unsafe-inline'; frame-src 'self' about: blob: data:; form-action 'none'; base-uri 'none'; sandbox allow-scripts` `:10`); for `download` `content-disposition: attachment; filename="mockup-prototype.html"` `:24`.
- Otherwise 200 JSON `{ links: menuLinks(ws), common: commonDesign(ws), screens: [{id,title,screens}] }` excluding the `_foundation` group `:27-28` (defs `prototype.mjs:33`, `lrep/lib/screens.mjs:412`, `:42`, `:28`).
- Errors: guard only.

**POST** — `action` ∈ `confirm | accept-common`
- Guard: `checkRequest(req, true)` `:33`; `requireWorkspace()` `:34`.
- Input: `confirm`: `entry`, `screen` `:39`; `accept-common`: `note` `:40`.
- Calls: `whoAmI` `:36`; `confirmMenuLink(ws, entry, screen, by)` (def `prototype.mjs:74`; writes `docs/design/menu-links.json` `prototype.mjs:21`, `:82-85`; history `menu-link` `:86`) → 200 the confirmed link entry; `acceptCommonDesign(ws, by, note)` (def `screens.mjs:455`) → 200 CommonDesign.
- Errors: 400 `Set your name in Settings first: LREP records who confirmed or accepted.` `:37`; 400 `Unknown action.` `:41`; 400 any thrown `:42` (e.g. `prototype.mjs:75-81`: agent refusal, not in roster, role Developer/Tech Lead/Team Lead/Architect, `No menu entry "<id>" in docs/design/menu.json.`, legacy entry, not in scope).

### `/api/gates` — `src/app/api/gates/route.ts`
- **Class / Epic / contract**: MVP · JOB-005 · design.json
- **Segment config**: `export const dynamic = 'force-dynamic'` (`:8`)
- **Methods**: GET (`:10`), POST (`:17`)
- File: `docs/gates/approvals.json` (`lrep/lib/signoff.mjs:36`).

**GET**
- Guard: `checkRequest(req, false)` `:11`; `requireWorkspace()` `:12`.
- Calls: `gatesView(ws)` `:13` (def `src/lib/server/gates.ts:17`). **Side effect on GET**: `writeDesignDocs(ws)` when groups are confirmed (`gates.ts:18`).
- Response 200 `{ me, next: 'G1'|'G2'|'G3'|null, gates: [{ ...gateState, approves?, mine: string[], preconditions, artifacts: string[], links: [{label, href}], todo: [{text,title,href,action}], holders: {[role]: string[]} }] }` (`gates.ts:21-28`).

**POST** — sign one role (or all roles the person holds)
- Guard: `checkRequest(req, true)` `:18`; `requireWorkspace()` `:19`.
- Input: `gate` must be an own key of `GATES` (`G1|G2|G3`, `signoff.mjs:28-32`) `:21`; `role` (string, or `'*'` = every open role the person holds) `:26-27`; `note` (max 300) `:26-27`; `hash` (string, optional — gate hash the person saw) `:24`.
- Calls: `whoAmI` `:22`; `signGateAsAll` (def `signoff.mjs:409`) or `signGate` (def `signoff.mjs:381`).
- Files written: `docs/gates/approvals.json` (signatures with gate, role, by, date, hash, note, kept content, piece) (`signoff.mjs:394-398`); history `gate-sign` (`:399`); for G2 refreshes design docs (`:386`); when G2 becomes approved, writes `stack.target` into `.lrep/project.json` (`signoff.mjs:400`, `:421-427`).
- Response 200 = `gatesView(ws)` `:26`, `:27`.
- Errors: 400 `gate must be G1, G2 or G3` `:21`; 400 `Set your name in Settings first: a signature records who signed.` `:23`; **409 `ConflictError`** "The documents of <gate> changed since you opened the page. Reload and look at what changed before signing." (`signoff.mjs:391`, mapped `:28`); 400 other `:28`: "<gate> is signed by <roles>." (`:383`), role error (`:385`), `Every piece is accepted: there is no piece to sign G1 or G2 for.` (`:390`), "<gate> is not ready to sign:\n- …" (`:393`), "<gate> still needs <roles>; <by> holds none of these roles." / "<gate> is already signed." (`:414`).

---

## §guard (reference only)
`checkRequest` `src/lib/server/guard.ts:12-26` · `requireWorkspace` `:28-32` · `readBody` `:36-40` — described in the guard fragment.

## Operation counts
- JOB-004 decide-specify: 11 files, **12 operations** (advise GET+POST; defer, reopen, resolve POST; upcoming GET; jobs/[id] GET; ask, check, reopen, sections, status POST).
- JOB-005 design: 10 files, **17 operations** (contracts/[group] GET+POST; design GET+POST; screens GET+POST; screens/flows GET+POST; screens/render GET; screens/shot GET; screens/style GET+POST; screens/reference/[name]/[...path] GET; prototype GET+POST; gates GET+POST).
- Total: 21 files, 29 operations.

## Open items
1. `/api/jobs/[id]/check` ignores its `[id]` param (`src/app/api/jobs/[id]/check/route.ts:8`).
2. `/api/contracts/[group]` POST `save`/`responses` stats a path built from the unvalidated `group` before `contractFor` validates it (`route.ts:31-32` vs `lrep/lib/contract.mjs:131`).
3. `/api/screens/reference/[name]/[...path]` double-decodes segments (`route.ts:23`); a malformed escape throws outside any try/catch.
4. GET side effects: `/api/design` GET and `/api/gates` GET write design docs (`src/lib/server/design.ts:21`, `src/lib/server/gates.ts:18`).
5. Status-code inconsistencies to preserve or decide on: defer/resolve map all lrep errors to 409, decisions/reopen and jobs/reopen to 400; `screens/style` never returns 409 (even for a running style run); `jobs/[id]/ask` does not special-case `RunDuplicateError` while `decisions/[id]/advise` returns 200 `{existing:true}`.
6. Not traced line by line: file writes inside `lrep/lib/design.mjs` / `designdrafts.mjs` / `stackbrief.mjs` per action, and the target of `writeMenuManifest` (`lrep/lib/pieces.mjs:247`).
7. `screens` POST `signin` opens a visible browser window and keeps a session file outside the workspace (`lrep/lib/screencompare.mjs:386`, `:692`) — a desktop-only behaviour for a 127.0.0.1 server.
