# Contract ↔ legacy parity — W2 (platform, starting, understand)

> **Baseline**: Worklyn reference project `lrep-web` (`main`, last commit `5e92767`, 2026-12-14 08:28 +0700), CR-001
> **Baseline SHA-256**: `64e9c36b31844f5e7b7fc6ec41bc0cdba0fd9f7a92754c4134920e525242d3c8` (665 files; method: [EGRESS-20261216-01 §5](../../../security/EGRESS-20261216-01.md))
> **Contracts**: [`design/contracts/platform.json`](../design/contracts/platform.json) · [`starting.json`](../design/contracts/starting.json) · [`understand.json`](../design/contracts/understand.json) (OpenAPI 3.1)
> **Checked**: 2026-12-16 by the Architect (task "Contracts W2"), read-only, under the S1 exception AMB-009 (file:line only; no flagged value copied)
> **Result**: **28 / 28 route files, 35 / 35 operations — 0 missing, 0 extra, 0 differences**
> **Status**: draft for G2. Not accepted by anyone.

## 1. Summary

| Contract | Epic | Route files (legacy / contract) | Operations (legacy / contract) | Expected (DEV-PLAN §6.1) | Missing | Extra |
|---|---|---|---|---|---|---|
| `platform` | JOB-008 | 6 / 6 | 8 / 8 | 8 | 0 | 0 |
| `starting` | JOB-002 | 12 / 12 | 13 / 13 | 13 | 0 | 0 |
| `understand` | JOB-003 | 10 / 10 | 14 / 14 | 14 | 0 | 0 |
| **W2 total** | | **28 / 28** | **35 / 35** | **35** | **0** | **0** |

Operation = one exported HTTP method handler in a `route.ts` (legacy-analysis §1). GET 17 + POST 18 = 35.

## 2. How it was checked

1. **Legacy side, re-counted in this task.** File search on the reference: `src/app/api/{fs,files,settings,models,health,agents,setup,team,legacy,groups,scope,security,protect}/**/route.ts` gives exactly the 28 files of the brief. A search for `^export (async )?function (GET|POST|PUT|PATCH|DELETE|HEAD|OPTIONS)` in them gives the 35 handlers in §3 with their lines. A search for `export const GET =` / `export { … }` style exports found none, so no handler is exported another way. All 28 files were read in full.
2. **Contract side.** Each contract has one `paths` entry per route file and one operation per handler (search for the operation keys: 8 / 13 / 14). Every operation has `x-source`, `x-target` and `x-screen` (35 / 35 each). The first `x-source` entry of every operation starts at the handler line in §3 (checked one by one). Every `$ref` resolves to a component in the same file. All three files parse as JSON.
3. **Shapes, codes and texts.** For each operation the request fields, response fields, status codes and error texts were taken from the route file and the library lines it calls (cited in `x-source` and on each example). Every guard status (403 Host / 403 Origin / 415 / 409 workspace) appears where the route calls `checkRequest` / `requireWorkspace` (§3, column "Statuses").
4. **Callers.** `x-screen` comes from a search for every `/api/<path>` string in `src/` (tests excluded), followed up to the page that renders the component.
5. **Hash.** The baseline hash is the recorded value (state file `legacy_baseline`). It was **not recomputed** here: this session could not run shell or Node commands on the reference without approval. Route and page counts still match the record (77 `route.ts`; the 28 W2 files all present).

## 3. Operation table

`fd` = line of `export const dynamic = 'force-dynamic'` (— = none; the handler reads the request, so it is computed per request anyway). Controller package `com.kosign.lrep.api.<group>`. Every operation passes `LoopbackGuardFilter`; "WS" = `@RequiresWorkspace` (409).

### 3.1 `platform.json` (JOB-008)

| # | Route | Method | Handler (`x-source`) | fd | operationId | Controller (`x-target`) | Guard | Statuses | `x-screen` | Result |
|---|---|---|---|---|---|---|---|---|---|---|
| 1 | `/api/fs` | GET | `fs/route.ts:9` | :6 | `fsList` | `platform.FsController#list` | Host | 200, 400, 403 | SetupWizard → FolderPicker.tsx:23; StyleReferences → FolderPicker | match |
| 2 | `/api/files` | GET | `files/route.ts:9` | — | `filesDownload` | `platform.FilesController#download` | Host, WS | 200 (binary), 403, 404, 409, 500 | 6 download links (EvidenceList, JobWorkbench, ContractEditor, DesignWorkbench, StandardCheck, ship-quality-report) | match |
| 3 | `/api/settings` | GET | `settings/route.ts:9` | :5 | `settingsGet` | `platform.SettingsController#get` | Host | 200, 403 | none (server-rendered) | match |
| 4 | `/api/settings` | POST | `settings/route.ts:15` | :5 | `settingsUpdate` | `platform.SettingsController#update` | Host, Origin, JSON | 200, 400, 403, 415 | SettingsForm.tsx:34, IsolateBuilds.tsx:26, StartAction.tsx:34,43, AgentConsole.tsx:44, SetupWizard.tsx:95 | match |
| 5 | `/api/models` | GET | `models/route.ts:9` | :7 | `modelsGet` | `platform.ModelsController#get` | Host, WS | 200, 403, 409 | none (server-rendered) | match |
| 6 | `/api/models` | POST | `models/route.ts:16` | :7 | `modelsUpdate` | `platform.ModelsController#update` | Host, Origin, JSON, WS, person | 200, 400, 403, 409, 415 | ModelTable.tsx:26,51 | match |
| 7 | `/api/health` | GET | `health/route.ts:7` | :5 | `healthGet` | `platform.HealthController#get` | Host, WS | 200, 403, 409, 500 | none (server-rendered) | match |
| 8 | `/api/agents` | GET | `agents/route.ts:5` | — | `agentsList` | `platform.AgentsController#list` | Host, WS | 200, 403, 409 | AgentConsole.tsx:77 | match |

### 3.2 `starting.json` (JOB-002)

| # | Route | Method | Handler (`x-source`) | fd | operationId | Controller (`x-target`) | Guard | Statuses | `x-screen` | Result |
|---|---|---|---|---|---|---|---|---|---|---|
| 9 | `/api/setup/create` | POST | `setup/create/route.ts:6` | — | `setupCreate` | `starting.SetupController#create` | Host, Origin, JSON, fixed-ws 409 | 201, 400, 403, 409, 415 | SetupWizard.tsx:101 | match |
| 10 | `/api/setup/forget` | POST | `setup/forget/route.ts:6` | — | `setupForget` | `starting.SetupController#forget` | Host, Origin, JSON | 200, 400, 403, 415 | ProjectsTable.tsx:22 (later screen) | match |
| 11 | `/api/setup/git` | POST | `setup/git/route.ts:12` | — | `setupGit` | `starting.SetupController#git` | Host, Origin, JSON, WS | 200, 400, 403, 409, 415 | StartAction.tsx:46,49 | match |
| 12 | `/api/setup/git-init` | POST | `setup/git-init/route.ts:6` | — | `setupGitInit` | `starting.SetupController#gitInit` | Host, Origin, JSON, WS | 200, 400, 403, 409, 415 | StartAction.tsx:45; HealthList.tsx:27 | match |
| 13 | `/api/setup/hook-install` | POST | `setup/hook-install/route.ts:7` | — | `setupHookInstall` | `starting.SetupController#hookInstall` | Host, Origin, JSON, WS | 200, 400, 403, 409, 415 | HealthList.tsx:30 | match |
| 14 | `/api/setup/join` | POST | `setup/join/route.ts:6` | — | `setupJoin` | `starting.SetupController#join` | Host, Origin, JSON, fixed-ws 409 | 201, 400, 403, 409, 415 | SetupWizard.tsx:83 | match |
| 15 | `/api/setup/open` | POST | `setup/open/route.ts:6` | — | `setupOpen` | `starting.SetupController#open` | Host, Origin, JSON, fixed-ws 409 | 200, 400, 403, 409, 415 | SetupWizard.tsx:95; ProjectsTable.tsx:17 | match |
| 16 | `/api/setup/suggest` | GET | `setup/suggest/route.ts:10` | :7 | `setupSuggest` | `starting.SetupController#suggest` | Host | 200, 400, 403 | SetupWizard.tsx:90 | match |
| 17 | `/api/setup/tool` | POST | `setup/tool/route.ts:7` | — | `setupTool` | `starting.SetupController#tool` | Host, Origin, JSON, WS | 201, 400, 403, 409, 415 | StartAction.tsx:25 | match |
| 18 | `/api/setup/trust` | POST | `setup/trust/route.ts:6` | — | `setupTrust` | `starting.SetupController#trust` | Host, Origin, JSON, WS | 200, 400, 403, 409, 415 | StartAction.tsx:44; HealthList.tsx:29 | match |
| 19 | `/api/setup/update-tool` | POST | `setup/update-tool/route.ts:7` | — | `setupUpdateTool` | `starting.SetupController#updateTool` | Host, Origin, JSON, WS | 200, 400, 403, 409, 415 | StartAction.tsx:55; HealthList.tsx:28 | match |
| 20 | `/api/team` | GET | `team/route.ts:11` | :9 | `teamGet` | `starting.TeamController#get` | Host, WS | 200, 403, 409 | none (server-rendered) | match |
| 21 | `/api/team` | POST | `team/route.ts:27` | :9 | `teamUpdate` | `starting.TeamController#update` | Host, Origin, JSON, WS, person | 200, 400, 403, 409, 415 | TeamBoard.tsx:29 | match |

### 3.3 `understand.json` (JOB-003)

| # | Route | Method | Handler (`x-source`) | fd | operationId | Controller (`x-target`) | Guard | Statuses | `x-screen` | Result |
|---|---|---|---|---|---|---|---|---|---|---|
| 22 | `/api/legacy/asset` | GET | `legacy/asset/route.ts:8` | :5 | `legacyAsset` | `understand.LegacyController#asset` | Host, WS | 200 (by type), 403, 404 (text/plain), 409 | none directly (HTML of `legacy/render` points at it) | match |
| 23 | `/api/legacy/file` | GET | `legacy/file/route.ts:8` | :5 | `legacyFile` | `understand.LegacyController#file` | Host, WS | 200, 400, 403, 409 | ScreenPreview.tsx:22 | match |
| 24 | `/api/legacy/render` | GET | `legacy/render/route.ts:12` | :5 | `legacyRender` | `understand.LegacyController#render` | Host, WS | 200 (JSON or HTML), 400, 403, 409 | ScreenPreview.tsx:63,101; ScreenWorkbench.tsx:81 | match |
| 25 | `/api/legacy/screen` | GET | `legacy/screen/route.ts:8` | :5 | `legacyScreen` | `understand.LegacyController#screen` | Host, WS | 200, 403, 404, 409 | ScreenPreview.tsx:61 | match |
| 26 | `/api/legacy/search` | GET | `legacy/search/route.ts:8` | :5 | `legacySearch` | `understand.LegacyController#search` | Host, WS | 200, 403, 409, 500 | RuleBuilder.tsx:39 | match |
| 27 | `/api/groups/confirm` | POST | `groups/confirm/route.ts:8` | — | `groupsConfirm` | `understand.GroupsController#confirm` | Host, Origin, JSON, WS, person | 200, 400, 403, 409, 415 | GroupEditor.tsx:68 | match |
| 28 | `/api/scope` | GET | `scope/route.ts:8` | — | `scopePreview` | `understand.ScopeController#preview` | Host, WS | 200, 400, 403, 409 | ScopePicker.tsx:36 | match |
| 29 | `/api/scope` | POST | `scope/route.ts:18` | — | `scopeChoose` | `understand.ScopeController#choose` | Host, Origin, JSON, WS, whoAmI | 200, 400, 403, 409, 415 | ScopePicker.tsx:49; GroupEditor.tsx:80 | match |
| 30 | `/api/security` | GET | `security/route.ts:8` | :6 | `securityGet` | `understand.SecurityController#get` | Host, WS | 200, 403, 409 | none (server-rendered) | match |
| 31 | `/api/security` | POST | `security/route.ts:15` | :6 | `securityCloseFinding` | `understand.SecurityController#closeFinding` | Host, Origin, JSON, WS, person | 200, 400, 403, 409, 415 | FindingsBoard.tsx:21 | match |
| 32 | `/api/security/leads` | GET | `security/leads/route.ts:9` | :6 | `securityLeadsGet` | `understand.SecurityController#leads` | Host, WS | 200, 403, 409 | none (server-rendered) | match |
| 33 | `/api/security/leads` | POST | `security/leads/route.ts:17` | :6 | `securityLeadsDismiss` | `understand.SecurityController#dismissLeads` | Host, Origin, JSON, WS, person | 200, 400, 403, 409, 415 | SecurityLeads.tsx:70 | match |
| 34 | `/api/protect` | GET | `protect/route.ts:9` | :7 | `protectGet` | `understand.ProtectController#get` | Host, WS | 200, 403, 409 | none (server-rendered) | match |
| 35 | `/api/protect` | POST | `protect/route.ts:16` | :7 | `protectAction` | `understand.ProtectController#action` | Host, Origin, JSON, WS | 200, 400, 403, 409, 415 | DataProtection.tsx:30; StartAction.tsx:56 | match |

## 4. Legacy behaviour kept as it is (not differences)

The contracts follow the legacy exactly, including its inconsistencies (legacy-analysis §11). In W2 these are:

| Item | Where | Kept as |
|---|---|---|
| "already running" | `setup/create` → 400 (`create/route.ts:13`); `setup/tool` → 409 (`tool/route.ts:14`) | 400 / 409 (OI-05) |
| Library errors | `security` and `security/leads` POST → **409** for every thrown error (`security/route.ts:23`, `leads/route.ts:26`); `scope`, `groups/confirm`, `protect` → 400 | as in the legacy |
| `legacy/screen` errors | **404** JSON for every thrown error (`screen/route.ts:12`); `legacy/file` and `legacy/render` use 400 | as in the legacy |
| Plain-text 404 | `legacy/asset` → `text/plain` `not found` (`asset/route.ts:14,16`) | text/plain (OI-09) |
| POSTs that read no body | `git-init`, `hook-install`, `trust`, `update-tool` still need `Content-Type: application/json` (`guard.ts:21`) | 415 kept |
| Name check order | `models` POST and `team` POST check the name **before** reading the body; `scope` POST after `inScope`; `protect` POST not at all (library throws) | as in each route |
| `update-tool` trust errors | not swallowed (→ 400), while `create`/`join` swallow them (`setup.ts:65,104`) | as in the legacy |
| `legacy/render` reason page | `reason` not HTML-escaped (`render/route.ts:19`, OI-19) | kept; skill 05 to rule on it |
| `forget` | no `LREP_WORKSPACE` check, exact-string match | as in the legacy |

## 5. Callers: more server-rendered GETs than §9.5 listed

legacy-analysis §9.5 named `health` as the only W2 route with no browser caller. The caller search in this task found **six more W2 GET operations with no browser call** in the baseline. Their pages compute the same data on the server:

| Operation | Page that renders the data on the server |
|---|---|
| `GET /api/settings` | `settings/page.tsx:22` (`readSettings`), `start-here/page.tsx:96` |
| `GET /api/models` | `settings/page.tsx:72` (`readModels`) |
| `GET /api/team` | `team/page.tsx:21` (`teamView`) |
| `GET /api/security` | `security-compliance-audit/page.tsx:74` (`readSecurity`, `securityProblems`) |
| `GET /api/security/leads` | `security-compliance-audit/page.tsx:59` (`leadState`); `business-jobs-explorer/[id]/page.tsx:52` |
| `GET /api/protect` | `security-compliance-audit/page.tsx:68` (`protectView`) |

Their `x-screen` reads `none in baseline (server-rendered: <page file:line>)`. Effect on the rebuild: the React (Vite) pages cannot compute on a server, so these GETs are what the React pages will call to load the same data. The routes and their JSON stay the same; screen specs should cite these operations as the page's load call (Rebuild note). This is not a contract difference.

## 6. Open questions carried by the contracts

Logged in [questions-log](../../../requirements/questions-log.md). None changes a path, method, field, status or error text that the legacy fixes.

| ID | Operations | Question |
|---|---|---|
| Q-W2-500 | `files` GET, `health` GET, `legacy/search` GET, (`legacy/file` root errors) | Unhandled exceptions become Next.js 500s whose body the legacy does not fix; what the Java 500 body is, and how the parity test compares it |
| Q-W2-WINPATH | `fs` GET, `files` GET (and every `allowedPath` caller) | `LREP_FS_ROOTS` is split on `:` and `files` compares `/` with `path.relative`'s `\` on Windows: keep the legacy behaviour or fix it for Windows |
| Q-BASELINE-FILTER (D4, existing) | `setup/create`, `setup/join`, `setup/hook-install`, `setup/update-tool` | `lrep/bin/lrep.mjs` is not in the baseline: the CLI's stdout (`output`) and files it writes are opaque in the contract |

## 7. Re-check on refresh

When the reference is refreshed (CR-001 re-check rule): recompute the hash, re-run §2 steps 1–4 on the 28 files, and re-stamp this table only after the PM accepts the change. None of the three CR-001 files (`api/build`, `(app)/build`, `(app)/coverage`) is a W2 route or a W2 caller.

---

*Evidence footer (STANDARD §5.9)*: produced by the task "Contracts W2: platform, starting, understand", 2026-12-16, by the Architect agent; source: Worklyn reference `lrep-web` at baseline `64e9c36b…d3c8` (hash recorded, not recomputed in this task, §2.5); S1 exception AMB-009 conditions applied; no person has accepted this document.
