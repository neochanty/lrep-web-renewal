# Contract ↔ legacy parity — W3 (overview, decide-specify, design, agents-runs, standard-check)

> **Baseline**: Worklyn reference project `lrep-web` (`main`, last commit `5e92767`, 2026-12-14 08:28 +0700), CR-001
> **Baseline SHA-256**: `64e9c36b31844f5e7b7fc6ec41bc0cdba0fd9f7a92754c4134920e525242d3c8` (665 files; method: [EGRESS-20261216-01 §5](../../../security/EGRESS-20261216-01.md))
> **Contracts**: [`overview.json`](../design/contracts/overview.json) · [`decide-specify.json`](../design/contracts/decide-specify.json) · [`design.json`](../design/contracts/design.json) · [`agents-runs.json`](../design/contracts/agents-runs.json) · [`standard-check.json`](../design/contracts/standard-check.json) (OpenAPI 3.1)
> **Checked**: 2026-12-16 by the Architect (task "Contracts W3"), read-only, under the S1 exception AMB-009 (file:line only; no flagged value copied)
> **Result**: **37 / 37 route files, 51 / 51 operations: 0 missing, 0 extra, 0 differences**
> **Combined W2 + W3**: [contract-legacy-parity-summary.md](contract-legacy-parity-summary.md): **65 / 65 route files, 86 / 86 operations, 0 differences**
> **Status**: draft for G2. Not accepted by anyone.

## 1. Summary

| Contract | Epic | Route files (legacy / contract) | Operations (legacy / contract) | GET / POST | Expected (brief) | Missing | Extra |
|---|---|---|---|---|---|---|---|
| `overview` | JOB-001 | 5 / 5 | 7 / 7 | 5 / 2 | 7 | 0 | 0 |
| `decide-specify` | JOB-004 | 11 / 11 | 12 / 12 | 3 / 9 | 12 | 0 | 0 |
| `design` | JOB-005 | 10 / 10 | 17 / 17 | 10 / 7 | 17 | 0 | 0 |
| `agents-runs` | JOB-007 | 10 / 10 | 13 / 13 | 6 / 7 | 13 | 0 | 0 |
| `standard-check` | JOB-006 | 1 / 1 | 2 / 2 | 1 / 1 | 2 | 0 | 0 |
| **W3 total** | | **37 / 37** | **51 / 51** | **25 / 26** | **51** | **0** | **0** |

Operation = one exported HTTP method handler in a `route.ts` (legacy-analysis §1).

## 2. How it was checked

1. **Legacy side, re-counted in this task.** A search for `^export (async )?function (GET|POST|PUT|PATCH|DELETE|HEAD|OPTIONS)` over `src/app/api/**/route.ts` in the reference found 77 route files. The 37 W3 files of the brief are all present, and their handlers are the 51 listed in §3, with the line numbers shown. No handler is exported another way: the same search for `export const GET =` / `export { … }` found nothing. Only GET and POST occur. Each of the 37 files was read in full, together with the library lines it calls.
2. **Contract side.** Each contract has one `paths` entry per route file and one operation per handler. All five files parse as JSON (PowerShell `ConvertFrom-Json`), and the paths and methods they list are those in §3. In each file, `operationId`, `x-source`, `x-target` and `x-screen` each occur once per operation, plus one `x-target` in `x-guard`: 22 / 37 / 52 / 40 / 7 occurrences = 3 × (7 / 12 / 17 / 13 / 2) + 1. Every `$ref` used was compared with the component names each file defines, and all of them resolve. A grep for secret-looking patterns (cloud keys, private keys, `password=`, tokens) found nothing (AMB-009).
3. **Shapes, codes and texts.** Request fields, response fields, status codes and error texts come from the route file and the library lines it calls. They are cited in `x-source` and on each example. Every guard status appears where the route calls `checkRequest` / `requireWorkspace`: 403 Host / 403 Origin / 415 / 409 workspace (§3, column "Statuses").
4. **Callers.** `x-screen` comes from a search in `src/` (tests excluded) for every `/api/<path>` string, template-literal forms included, followed up to the page that renders the component.
5. **Path variables.** `[id]`, `[group]` and `[name]` become `@PathVariable`. `[...path]` (`screens/reference`) becomes a catch-all, `/api/screens/reference/{name}/**`, with the rest of the path taken from the request and the legacy path checks kept. In OpenAPI it is written as `{path}` and described as multi-segment.
6. **Hash.** The baseline hash is the recorded value (state file `legacy_baseline`), not recomputed in this task, for the same reason as W2 §2.5. The route count still matches the record: 77 `route.ts`, including all 37 W3 files.

## 3. Operation table

`fd` = the line of `export const dynamic = 'force-dynamic'`; — = none (the handler reads the request, so the response is computed per request anyway). Controller packages are `com.kosign.lrep.api.<pkg>`. Every operation passes `LoopbackGuardFilter`; "WS" = `@RequiresWorkspace` (409).

### 3.1 `overview.json` (JOB-001)

| # | Route | Method | Handler (`x-source`) | fd | operationId | Controller (`x-target`) | Guard | Statuses | `x-screen` | Result |
|---|---|---|---|---|---|---|---|---|---|---|
| 36 | `/api/start` | GET | `start/route.ts:9` | :6 | `startGet` | `overview.StartController#get` | Host, WS | 200, 403, 409 | none (server-rendered: renewal-start/page.tsx:22) | match |
| 37 | `/api/start` | POST | `start/route.ts:16` | :6 | `startUpdate` | `overview.StartController#update` | Host, Origin, JSON, WS, whoAmI (library checks the name) | 200, 400, 403, 409, 415 | StartQuestions.tsx:22 (:25, :35, :40) | match |
| 38 | `/api/next` | GET | `next/route.ts:22` | :19 | `nextGet` | `overview.NextController#get` | Host, WS | 200, 403, 409 | none (server-rendered: renewal-start/page.tsx:21 → NextStep, missing D5) | match |
| 39 | `/api/next` | POST | `next/route.ts:29` | :19 | `nextDo` | `overview.NextController#doStep` | Host, Origin, JSON, WS, own name check | 200, 400, 403, 409, 415 | GatesBoard.tsx:49; NextStep (missing D5) | match |
| 40 | `/api/activity` | GET | `activity/route.ts:10` | :7 | `activityGet` | `overview.ActivityController#get` | Host, WS | 200, 403, 409 | layout.tsx:25 → TopBar.tsx:48 → ActivityIndicator.tsx:31 | match |
| 41 | `/api/changes` | GET | `changes/route.ts:10` | :7 | `changesGet` | `overview.ChangesController#get` | Host, WS | 200, 400, 403, 409 | ChangesSince.tsx:20 (from GatesBoard.tsx:99, ReviewPanel.tsx:50, ContractEditor.tsx:85) | match |
| 42 | `/api/my-work` | GET | `my-work/route.ts:7` | :5 | `myWorkGet` | `overview.MyWorkController#get` | Host, WS | 200, 403, 409 | none (server-rendered: my-work/page.tsx:23) | match |

### 3.2 `decide-specify.json` (JOB-004)

| # | Route | Method | Handler (`x-source`) | fd | operationId | Controller (`x-target`) | Guard | Statuses | `x-screen` | Result |
|---|---|---|---|---|---|---|---|---|---|---|
| 43 | `/api/decisions/{id}/advise` | GET | `decisions/[id]/advise/route.ts:10` | :7 | `decisionAdviseThreads` | `decide.DecisionsController#adviseThreads` | Host, WS, id regex | 200, 400, 403, 409 | DecisionWorkbench.tsx:29 → DecisionAdvisor.tsx:26 | match |
| 44 | `/api/decisions/{id}/advise` | POST | `decisions/[id]/advise/route.ts:19` | :7 | `decisionAdviseAsk` | `decide.DecisionsController#adviseAsk` | Host, Origin, JSON, WS, id regex, agents-on 403 | 200 (existing), 201, 400, 403, 409, 415 | DecisionAdvisor.tsx:40 | match |
| 45 | `/api/decisions/{id}/defer` | POST | `decisions/[id]/defer/route.ts:8` | — | `decisionDefer` | `decide.DecisionsController#defer` | Host, Origin, JSON, WS, id regex, whoAmI | 200, 400, 403, 404, 409, 415 | DecisionWorkbench.tsx:42 → ResolveDecisionForm.tsx:28 | match |
| 46 | `/api/decisions/{id}/reopen` | POST | `decisions/[id]/reopen/route.ts:7` | — | `decisionReopen` | `decide.DecisionsController#reopen` | Host, Origin, JSON, WS, id regex | 200, 400, 403, 409, 415 | unknowns-and-decisions/[id]/page.tsx:38 → ReopenDecision.tsx:19 | match |
| 47 | `/api/decisions/{id}/resolve` | POST | `decisions/[id]/resolve/route.ts:9` | — | `decisionResolve` | `decide.DecisionsController#resolve` | Host, Origin, JSON, WS, id regex, whoAmI | 200, 400, 403, 404, 409, 415 | DecisionWorkbench.tsx:42 → ResolveDecisionForm.tsx:28 | match |
| 48 | `/api/decisions/upcoming` | GET | `decisions/upcoming/route.ts:8` | :5 | `decisionsUpcoming` | `decide.DecisionsController#upcoming` | Host, WS | 200, 403, 409, 500 | none in baseline (no page renders it either; Q-W3-UPCOMING-CALLER) | match |
| 49 | `/api/jobs/{id}` | GET | `jobs/[id]/route.ts:7` | :5 | `jobGet` | `decide.JobsController#get` | Host, WS | 200, 403, 404, 409 | JobWorkbench.tsx:54,55 (first load server-rendered: page.tsx:27) | match |
| 50 | `/api/jobs/{id}/ask` | POST | `jobs/[id]/ask/route.ts:11` | — | `jobAsk` | `decide.JobsController#ask` | Host, Origin, JSON, WS, agents-on 403 | 201, 400, 403, 404, 409, 415 | JobWorkbench.tsx:87 / SectionCard.tsx:104 → AskClaude.tsx:56 | match |
| 51 | `/api/jobs/{id}/check` | POST | `jobs/[id]/check/route.ts:8` | — | `jobCheckEvidence` | `decide.JobsController#checkEvidence` | Host, Origin, JSON, WS | 200, 403, 409, 415, 500 | SectionCard.tsx:60; RuleBuilder.tsx:31 | match |
| 52 | `/api/jobs/{id}/reopen` | POST | `jobs/[id]/reopen/route.ts:7` | — | `jobReopen` | `decide.JobsController#reopen` | Host, Origin, JSON, WS, person | 200, 400, 403, 409, 415 | business-jobs-explorer/[id]/page.tsx:50 → ChangeRequest.tsx:22 | match |
| 53 | `/api/jobs/{id}/sections` | POST | `jobs/[id]/sections/route.ts:8` | — | `jobSectionEdit` | `decide.JobsController#editSection` | Host, Origin, JSON, WS, person | 200, 400, 403, 409, 415 | JobWorkbench.tsx:53 | match |
| 54 | `/api/jobs/{id}/status` | POST | `jobs/[id]/status/route.ts:9` | — | `jobSetStatus` | `decide.JobsController#setStatus` | Host, Origin, JSON, WS, person | 200, 400, 403, 409, 415 | JobWorkbench.tsx:56 | match |

### 3.3 `design.json` (JOB-005)

| # | Route | Method | Handler (`x-source`) | fd | operationId | Controller (`x-target`) | Guard | Statuses | `x-screen` | Result |
|---|---|---|---|---|---|---|---|---|---|---|
| 55 | `/api/design` | GET | `design/route.ts:13` | :11 | `designGet` | `design.DesignController#get` | Host, WS | 200, 403, 409 | none (server-rendered: design/page.tsx:19) | match |
| 56 | `/api/design` | POST | `design/route.ts:22` | :11 | `designUpdate` | `design.DesignController#update` | Host, Origin, JSON, WS, person (after body) | 200, 400, 403, 409, 415 | DesignWorkbench.tsx:121 | match |
| 57 | `/api/contracts/{group}` | GET | `contracts/[group]/route.ts:12` | :10 | `contractGet` | `design.ContractsController#get` | Host, WS | 200, 403, 404, 409 | none (server-rendered: contracts/[group]/page.tsx:25) | match |
| 58 | `/api/contracts/{group}` | POST | `contracts/[group]/route.ts:20` | :10 | `contractUpdate` | `design.ContractsController#update` | Host, Origin, JSON, WS, person (before body) | 200, 400, 403, 409, 415 | ContractEditor.tsx:59,62 | match |
| 59 | `/api/screens` | GET | `screens/route.ts:19` | :16 | `screensGet` | `design.ScreensController#get` | Host, WS | 200, 403, 404, 409 | ScreenWorkbench.tsx:45 (`?path=`); list: none (server-rendered: screens/page.tsx:31) | match |
| 60 | `/api/screens` | POST | `screens/route.ts:34` | :16 | `screensAction` | `design.ScreensController#action` | Host, Origin, JSON, WS, agents 403, whoAmI | 200, 201, 202, 400, 403, 409, 415 | BulkScreenActions.tsx:16; DesignGroupButton.tsx:20; ModernStyleButton.tsx:19; ScreenWorkbench.tsx:96 | match |
| 61 | `/api/screens/flows` | GET | `screens/flows/route.ts:9` | :6 | `flowsGet` | `design.FlowsController#get` | Host, WS | 200, 403, 409 | none (server-rendered: screens/flow/page.tsx:14) | match |
| 62 | `/api/screens/flows` | POST | `screens/flows/route.ts:16` | :6 | `flowsAction` | `design.FlowsController#action` | Host, Origin, JSON, WS, whoAmI (after `layout`) | 200, 400, 403, 409, 415 | FlowMap.tsx:103,119 | match |
| 63 | `/api/screens/reference/{name}/{path}` (`[...path]`) | GET | `screens/reference/[name]/[...path]/route.ts:17` | :6 | `styleReferenceFile` | `design.StyleReferenceController#file` | Host, WS | 200 (by type), 403, 404 (text), 409, 500 | StyleReferences.tsx:12 (used :25,28,33) | match |
| 64 | `/api/screens/render` | GET | `screens/render/route.ts:7` | :4 | `screenRender` | `design.ScreenRenderController#render` | Host, WS | 200 (HTML), 403, 404 (HTML), 409 | ScreenWorkbench.tsx:113; FlowMap.tsx:233 | match |
| 65 | `/api/screens/shot` | GET | `screens/shot/route.ts:9` | :6 | `screenShot` | `design.ScreenShotController#shot` | Host, WS | 200 (PNG), 403, 404 (text), 409 | ScreenWorkbench.tsx:152 | match |
| 66 | `/api/screens/style` | GET | `screens/style/route.ts:12` | :9 | `styleGet` | `design.StyleController#get` | Host, WS | 200, 403, 409 | StyleAssistant.tsx:26 (3 s poll); first load server-rendered (screens/style/page.tsx:19) | match |
| 67 | `/api/screens/style` | POST | `screens/style/route.ts:22` | :9 | `styleAction` | `design.StyleController#action` | Host, Origin, JSON, WS, whoAmI (in the library) | 200, 201, 400, 403, 409, 415 | StyleStudio.tsx:46; StyleAssistant.tsx:32; StyleReferences.tsx:65 | match |
| 68 | `/api/prototype` | GET | `prototype/route.ts:16` | :7 | `prototypeGet` | `design.PrototypeController#get` | Host, WS | 200 (JSON or HTML), 403, 409 | PrototypeWorkbench.tsx:43,85,87,91 | match |
| 69 | `/api/prototype` | POST | `prototype/route.ts:32` | :7 | `prototypeAction` | `design.PrototypeController#action` | Host, Origin, JSON, WS, whoAmI | 200, 400, 403, 409, 415 | PrototypeWorkbench.tsx:51 | match |
| 70 | `/api/gates` | GET | `gates/route.ts:10` | :8 | `gatesGet` | `design.GatesController#get` | Host, WS | 200, 403, 409 | GatesBoard.tsx:38; first load server-rendered (gates/page.tsx:21) | match |
| 71 | `/api/gates` | POST | `gates/route.ts:17` | :8 | `gatesSign` | `design.GatesController#sign` | Host, Origin, JSON, WS, whoAmI (after gate check) | 200, 400, 403, 409, 415 | GatesBoard.tsx:43 | match |

### 3.4 `agents-runs.json` (JOB-007)

| # | Route | Method | Handler (`x-source`) | fd | operationId | Controller (`x-target`) | Guard | Statuses | `x-screen` | Result |
|---|---|---|---|---|---|---|---|---|---|---|
| 72 | `/api/runs` | GET | `runs/route.ts:9` | :7 | `runsList` | `runs.RunsController#list` | Host, WS | 200 (3 shapes), 403, 409, 500 | RunsTable.tsx:50; AgentConsole.tsx:70; AgentStepButton.tsx:16 (`?latest`); RunNotices.tsx:29 (`?finished`) | match |
| 73 | `/api/runs` | POST | `runs/route.ts:26` | :7 | `runsStart` | `runs.RunsController#start` | Host, Origin, JSON, WS, agents-on (agent runs only) | 200 (existing), 201, 400, 403, 409, 415, 429 | AgentConsole.tsx:95; AgentStepButton.tsx:50; RunsTable.tsx:57; RunCommandButton.tsx:16; StartAction.tsx:57; HealthList.tsx:26 | match |
| 74 | `/api/runs/{id}` | GET | `runs/[id]/route.ts:7` | :5 | `runGet` | `runs.RunsController#get` | Host, WS | 200, 403, 404, 409, 500 | RunTranscript.tsx:53; AskClaude.tsx:26; ScreenWorkbench.tsx:54; SetupWizard.tsx:31 | match |
| 75 | `/api/runs/{id}/cancel` | POST | `runs/[id]/cancel/route.ts:5` | — | `runCancel` | `runs.RunsController#cancel` | Host, Origin, JSON, WS | 200, 403, 409, 415 | AgentConsole.tsx:112 | match |
| 76 | `/api/runs/{id}/copy` | POST | `runs/[id]/copy/route.ts:14` | :8 | `runCopyAction` | `runs.RunsController#copy` | Host, Origin, JSON, WS, person | 200, 400, 403, 404, 409, 415 | RunCopy.tsx:16 | match |
| 77 | `/api/runs/{id}/diff` | GET | `runs/[id]/diff/route.ts:8` | :6 | `runDiff` | `runs.RunsController#diff` | Host, WS | 200, 403, 404, 409, 500 | RunTranscript.tsx:130 → DiffView.tsx:19 | match |
| 78 | `/api/runs/{id}/revert` | POST | `runs/[id]/revert/route.ts:10` | :7 | `runRevert` | `runs.RunsController#revert` | Host, Origin, JSON, WS, person | 200, 400, 403, 404, 409, 415 | DiffView.tsx:23 | match |
| 79 | `/api/runs/{id}/share` | POST | `runs/[id]/share/route.ts:9` | :6 | `runShare` | `runs.RunsController#share` | Host, Origin, JSON, WS, person | 200, 400, 403, 409, 415 | runs/[id]/page.tsx:45 → ShareRun.tsx:21 | match |
| 80 | `/api/runs/by-group` | GET | `runs/by-group/route.ts:8` | :5 | `runsByGroup` | `runs.RunsController#byGroup` | Host, WS | 200, 403, 409, 500 | RunsTable.tsx:51 | match |
| 81 | `/api/runs/queue` | GET | `runs/queue/route.ts:10` | :6 | `runQueueGet` | `runs.RunQueueController#get` | Host, WS | 200, 403, 409 | my-work/page.tsx:30 → RunAllSteps.tsx:15 | match |
| 82 | `/api/runs/queue` | POST | `runs/queue/route.ts:17` | :6 | `runQueueUpdate` | `runs.RunQueueController#update` | Host, Origin, JSON, WS, agents-on (400) | 200, 400, 403, 409, 415 | RunAllSteps.tsx:17 | match |
| 83 | `/api/reviews` | GET | `reviews/route.ts:14` | :9 | `reviewsGet` | `runs.ReviewsController#get` | Host, WS | 200, 400, 403, 409, 500 | business-jobs-explorer/[id]/page.tsx:42,46,47 → ReviewPanel.tsx:36 | match |
| 84 | `/api/reviews` | POST | `reviews/route.ts:30` | :9 | `reviewsRecord` | `runs.ReviewsController#record` | Host, Origin, JSON, WS, whoAmI | 200, 400, 403, 409, 415 | ReviewPanel.tsx:34; runs/[id]/page.tsx:46 → RunReview.tsx:29 | match |

### 3.5 `standard-check.json` (JOB-006)

| # | Route | Method | Handler (`x-source`) | fd | operationId | Controller (`x-target`) | Guard | Statuses | `x-screen` | Result |
|---|---|---|---|---|---|---|---|---|---|---|
| 85 | `/api/harness` | GET | `harness/route.ts:7` | :5 | `harnessChecks` | `standard.HarnessController#checks` | Host, WS | 200, 403, 409, 500 | none (server-rendered: harness/page.tsx:18) | match |
| 86 | `/api/harness` | POST | `harness/route.ts:14` | :5 | `harnessWrite` | `standard.HarnessController#write` | Host, Origin, JSON, WS | 200, 400, 403, 409, 415 | harness/page.tsx:18 → StandardCheck.tsx:23 | match |

## 4. Legacy behaviour kept as it is (not differences)

The contracts follow the legacy exactly, including its inconsistencies (legacy-analysis §11).

| Item | Where | Kept as |
|---|---|---|
| Library errors → 409 for everything | `decisions/defer` (`defer/route.ts:20`), `decisions/resolve` (`resolve/route.ts:30`), `runs/copy` (`copy/route.ts:28`), `runs/revert` (`revert/route.ts:20`), `runs/share` (`share/route.ts:16`) | 409 |
| Library errors → 400 for everything | `decisions/reopen`, `jobs/reopen` (also no-name and not-found), `screens/style` (also "Claude is redesigning…" and RunConflictError, `style/route.ts:45`), `runs/queue`, `harness` POST | 400 |
| `ConflictError` / `RunConflictError` split | `next` POST: ConflictError → 409, RunConflictError → 400 (`next/route.ts:71`); `runs` and `reviews` POST: RunConflictError → 409, everything else → 400; `gates` POST: ConflictError → 409 | as in each route |
| Several "no name" texts | `next` POST (`next/route.ts:33`), `defer`/`resolve` (`defer:19`, `resolve:29`), `reviews` POST (`reviews/route.ts:35`), `decisionassist.mjs:96`, `start.mjs:43,106`, and `person()` (`who.ts:16`) in jobs/*, `copy`, `revert`, `share`, `design`, `contracts` | each text as in the legacy |
| When the name is checked | `contracts` POST before the body; `design` POST after it; `flows` `layout` needs no name; `start`/`style` leave it to the library; `gates` after the gate check | as in each route |
| Duplicate run | `decisions/advise` and `runs` POST answer 200 `{…, existing:true}`; `jobs/ask` lets `RunDuplicateError` become 400 (`ask:36`) | as in the legacy |
| Agents switched off | 403 in `runs` POST (`runs/route.ts:35`), `decisions/advise` POST (`advise:24`), `jobs/ask` (`ask:14`), `screens` POST; **400** in `runs/queue` POST (`queue/route.ts:22`); different texts | as in each route |
| Usage limit | `runs` POST → 429 `{error, limit}` (`runs/route.ts:46`) | 429 |
| `runs` POST body | `req.json()`: unparsable body or non-object → 400 `invalid body`, arrays pass (`runs/route.ts:29-30`); every other POST uses `readBody` (bad body → `{}`) | as in the legacy |
| POSTs that read no body | `runs/cancel`, `jobs/check`, `harness` POST still need Origin and `Content-Type: application/json` (`guard.ts:21`) | 415 kept |
| `jobs/[id]/check` ignores `[id]` | the handler takes only `req` (`check/route.ts:8`) | path variable declared, unused |
| `jobs/[id]/*` ids | no regex; exact frontmatter match (`jobdoc.ts:15`); `decisions/[id]/*` do check a regex | as in the legacy |
| `sections` without `mtimeMs` | `Number(undefined)` → NaN → always a stale edit, 409 (`jobdoc.ts:77`) | 409 |
| `copy` default | any `action` other than `discard`, a missing one included, merges (`copy/route.ts:24-25`) | merge |
| `cancel` | only runs live in this server process; otherwise 409 `run is not active` (`runs.ts:555-558`) | as in the legacy |
| Run output | polled through `GET /api/runs/{id}?after=` (JS `Number()`, non-finite → -1); no SSE or streamed body | JSON polling |
| `runs` GET `?finished` | can add one synthetic `kind:'autopilot'` entry from `.lrep/runs/autopilot.json` (`runs/route.ts:17-19`) | kept |
| Revert refusals | inside a 200 `{restored, refused[]}` (`snapshots.mjs:208-235`) | 200 |
| GETs that write files | `design` GET (`design.ts:21`), `gates` GET (`gates.ts:18`) | as in the legacy |
| 201 / 202 | `screens` ask → 201, signin → 202 fire-and-forget (`screens/route.ts:78,94-95`); `style` redesign → 201 | as in the legacy |
| `screens` `compare` | `result` is the verdict string `pass`/`warn`/`fail`, not an object (`screens/route.ts:88`); this corrects the analysis wording | string |
| Two error shapes in `contracts` POST | `{error, edited}` (`:40`) and plain `{error}` | both |
| `contracts` GET | every error → 404, "invalid group id" included (`:16`) | 404 |
| Plain-text / HTML 404s | `shot` `not found`, `reference` `Not found` (text/plain); `render` HTML "No design yet." page with the security headers | as in the legacy |
| `start` POST | `mode` branch selected when `b.mode !== undefined` (a JSON `null` → 400); `PROJECT-PROPOSAL.md` rewritten on every call (`start.mjs:122`) | as in the legacy |
| `next` POST | compare failures collected in `compared` with 200; long work (`compare`, `parity`) runs inside the request; `gate` returns while the child keeps running; `nextStep` recomputed after the step | as in the legacy (Spring request timeout must allow it) |
| `next` GET memo | `next:<ws>:<by>`, reused ≤ 120 s, background refresh after 3 s (`memo.ts:21-22,32`) | reproduced |
| `changes` bad target | outside `^G[123]$` or empty → 400, one text (`changes/route.ts:20`) | 400 |
| `harness` | number of checks varies; ids `C01…` by position (`harness.mjs:98,124-138,185-210`); GET `files: null` | as in the legacy |
| Spend sums | `runs/by-group` `costUsd` summed as a JS double (`run-summary.ts:34`) | JSON number (Q-W3-COSTSUM) |

## 5. Callers: GETs with no browser call

The caller search (as W2 §5) found these W3 GET operations whose data the page computes on the server. The React (Vite) pages cannot do that, so these GETs become the page's load call. This is a Rebuild note for the screen specs, not a contract difference.

| Operation | Page that renders the data on the server |
|---|---|
| `GET /api/start` | `renewal-start/page.tsx:22` (`startView`) |
| `GET /api/next` | `renewal-start/page.tsx:21` (`shownNextStep` → `NextStep`, missing D5) |
| `GET /api/my-work` | `my-work/page.tsx:23` (`myWorkNow`) |
| `GET /api/design` | `design/page.tsx:19` (`designView`) |
| `GET /api/contracts/{group}` | `contracts/[group]/page.tsx:25` (`contractView`) |
| `GET /api/screens` (list, no `?path=`) | `screens/page.tsx:31`; `screens/view/page.tsx:27` (`screensList`) |
| `GET /api/screens/flows` | `screens/flow/page.tsx:14` (`flowView` + `asIsFlows`) |
| `GET /api/harness` | `harness/page.tsx:18` (`standardChecks`) |

These GETs also have a server-rendered first load: `jobs/{id}`, `screens/style`, `gates` and `reviews`. Each also has a browser caller, listed in §3.

**Correction to legacy-analysis §9.5:** `GET /api/decisions/upcoming` is not rendered by the Workflow page or by any page. Nothing in `src/` calls the route or `upcomingDecisions`; the only user is `lrep/test/upcoming-decisions.test.mjs:29`. Logged as Q-W3-UPCOMING-CALLER.

## 6. Open questions carried by the contracts

Logged in [questions-log](../../../requirements/questions-log.md). None of them changes a path, method, field, status or error text that the legacy fixes.

| ID | Operations | Question |
|---|---|---|
| Q-W2-500 (existing) | `start`, `next`, `activity`, `my-work`, `decisions/upcoming`, `jobs/check`, `runs`, `runs/{id}`, `runs/{id}/diff`, `runs/by-group`, `reviews` GET, `harness` GET + POST (raw message), `screens/reference` | Framework 500 / raw Node.js message: what the Java body is, and how parity compares it |
| Q-BASELINE-FILTER (existing) | `screens` POST compare/signin | playwright-core / Chromium are outside the baseline; failure texts kept |
| Q-W3-NEXTSTEP | `next` GET, POST | `src/components/build/NextStep` (D5) missing; 4 of 12 POST kinds have no baseline caller |
| Q-W3-UPCOMING-CALLER | `decisions/upcoming` GET | no screen uses it; which MVP screen should |
| Q-W3-MANIFEST | `jobs/{id}/status` POST | the file `writeMenuManifest` writes is not traced |
| Q-W3-CANCELTREE | `runs/{id}/cancel` POST | only the direct child is killed; keep it or kill the process tree |
| Q-W3-CMDNAME | `runs` POST | the JS `in` check accepts inherited property names |
| Q-W3-COSTSUM | `runs/by-group` GET | `costUsd` summed as a double vs §5.6 BigDecimal |
| Q-W3-REFDECODE | `screens/reference` GET | path segments decoded twice |
| Q-W3-GROUPPROBE | `contracts/{group}` POST | mtime probe before the group id check |
| Q-W3-BODYSIZE | `screens/style` POST | Spring request size for reference-add (≈15 MB of files) |
| Q-W3-DESIGNWRITES | `design` POST | files written per action not traced line by line |

## 7. Re-check on refresh

When the reference is refreshed (CR-001 re-check rule), recompute the hash and re-run §2 steps 1–4 on the 37 files. Re-stamp this table only after the PM accepts the change. None of the three CR-001 files (`api/build`, `(app)/build`, `(app)/coverage`) is a W3 route. `(app)/coverage` (the MVP Legacy coverage screen, JOB-004) is not in the baseline, so its API calls are unknown. Check after the refresh whether it calls W3 routes, and add any caller to `x-screen`. The missing `NextStep` component (D5) should be checked at the same time (Q-W3-NEXTSTEP).

---

*Evidence footer (STANDARD §5.9)*: produced by the task "Contracts W3: remaining 37 route files + 65/65 summary", 2026-12-16, by the Architect agent; source: Worklyn reference `lrep-web` at baseline `64e9c36b…d3c8` (hash recorded, not recomputed, §2.6); S1 exception AMB-009 conditions applied; no person has accepted this document.
