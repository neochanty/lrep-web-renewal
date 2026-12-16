> Part of [legacy-analysis.md](../legacy-analysis.md) — §3 Routes, part A: guard, platform (JOB-008), starting (JOB-002)
> Baseline: Worklyn reference `lrep-web` (commit `5e92767`), SHA-256 `64e9c36b31844f5e7b7fc6ec41bc0cdba0fd9f7a92754c4134920e525242d3c8` (CR-001). Cite `file:line` only; no flagged value (S1 exception AMB-009).
---

---

# 3. Routes in detail, part A — guard, platform (JOB-008), starting (JOB-002)

Reference root: the Worklyn reference baseline (read-only). All paths relative to it. 18 route files, 21 operations.

## Guard — `src/lib/server/guard.ts`

Exports three functions. No route in this fragment uses any other guard.

### `checkRequest(req, mutating: boolean): NextResponse | null` (guard.ts:12-26)
- Loopback set: `localhost`, `127.0.0.1`, `::1` (guard.ts:5).
- Host check (always): `host` header (missing → `''`), strip trailing `:<digits>` port, then strip surrounding `[`/`]` (guard.ts:13-14). Not in the set → **403** `{ "error": "LREP only accepts requests on localhost." }` (guard.ts:15). Purpose: blocks DNS rebinding (guard.ts:8-10).
- When `mutating === true` (all POST handlers in this fragment):
  - Origin check: `origin` header must be present and `new URL(origin).host` must equal the raw `host` header (incl. port); URL parse error → not ok (guard.ts:17-19). Fail → **403** `{ "error": "Cross-origin request refused." }` (guard.ts:20).
  - Content type: `content-type` header must contain the substring `application/json` → else **415** `{ "error": "JSON body required." }` (guard.ts:21). Applies even to POST handlers that never read a body (git-init, hook-install, trust, update-tool).
  - Side effect: `workspaceChanged()` (guard.ts:23) → `memo.ts:29` increments the global view generation (`S.gen++`, `S.changedAt = now`), so every memoised view (e.g. `health:<ws>`) is recomputed on next request (memo.ts:32-45).
- GET (`mutating=false`): Host check only; no Origin or content-type check.
- Returns `null` when allowed (guard.ts:25).

### `requireWorkspace(): { ws } | { error: NextResponse }` (guard.ts:28-32)
- `workspacePath()` (config.ts:22-27): `process.env.LREP_WORKSPACE` else `readSettings().workspace` (settings file `~/.lrep/settings.json` or `$LREP_HOME/settings.json`, settings.ts:29); resolved to absolute; valid only if `<ws>/.lrep/project.json` exists (config.ts:15).
- None → **409** `{ "error": "No workspace is open. Open or create one on the Setup page (/setup)." }` (guard.ts:30).

### `readBody(req): Promise<Record<string, any>>` (guard.ts:36-40)
- `req.json()`; parse failure → `null` (guard.ts:37). Never errors.
- Calls `workspaceChanged()` again (guard.ts:38).
- Returns the object, or `{}` if body missing, not JSON, `null`, or an array (guard.ts:39). Field-level validation is each route's job.

Common order in routes: `checkRequest` → (`requireWorkspace`) → (`person`) → `readBody`. Errors below say "guard 403/415" (mutating) or "guard 403" (GET) and "ws 409" for `requireWorkspace`.

### Shared helper used by several routes — `person(ws)` (who.ts:14-17)
- `whoAmI(ws)` = `LREP_USER` env, else settings `userName`, else `git -C <ws> config user.name` (spawn, who.ts:4-6, 9-11), else `'unknown'`.
- `'unknown'` → `{ error: 'Set your name in Settings first: LREP records who made each change.' }`; routes map this to **400** `{ error }`.

---

## JOB-008 platform — `platform.json` (6 files, 8 operations)

### `/api/fs` — `src/app/api/fs/route.ts`
- **Class / Epic / contract**: MVP · JOB-008 · platform.json
- **Segment config**: `export const dynamic = 'force-dynamic'` (fs/route.ts:6)
- **Methods**: GET (fs/route.ts:9)

GET
- Guard: `checkRequest(req,false)` (fs/route.ts:10). No workspace required.
- Input: query `path` (string, optional; default `os.homedir()`) (fs/route.ts:11).
- Calls: `listFolder(p)` (fs/route.ts:12 → fsbrowse.ts:47-58) → `allowedPath` (fsbrowse.ts:19-24; absolute path, realpath, must be inside `fsRoots()` = home dir + absolute entries of `LREP_FS_ROOTS` split on `:` (fsbrowse.ts:13-16)) → `describeFolder` per entry (fsbrowse.ts:38-45).
- Files read: directory listing of `path` (names only, dirs only, excludes dot-names and `node_modules`, sorted case-insensitive, max 400) (fsbrowse.ts:11, 52-55); for each folder `existsSync` of code markers `package.json, pom.xml, build.gradle, build.gradle.kts, settings.gradle, composer.json, requirements.txt, pyproject.toml, go.mod, Cargo.toml, Gemfile, WEB-INF, .git` (fsbrowse.ts:10, 39) and `.lrep/project.json` (read to get `mode === 'evolve'`) (fsbrowse.ts:40-43). Writes: none.
- Commands: none.
- Response 200 JSON: `{ path, self: FolderInfo, parent: string|null, roots: string[], entries: FolderInfo[], truncated: boolean }` (fsbrowse.ts:57); `FolderInfo = { name, path, kind: 'workspace'|'code'|'folder', markers: string[], inPlace?: true }` (fsbrowse.ts:36, 44). `parent` is null at a root or outside allowed roots (fsbrowse.ts:56-57).
- Errors: guard 403. **400** `{ error: <message> }` for any thrown error (fs/route.ts:13): `That folder is outside the folders LREP may browse (your home folder).` (fsbrowse.ts:49, also for relative / non-existent path); `Not a folder.` (fsbrowse.ts:50); `This folder cannot be read (permission denied).` (fsbrowse.ts:53).
- Notes: `LREP_FS_ROOTS` uses `:` separator (fsbrowse.ts:14) — not Windows-safe [open: Windows drive paths]. Symlinks resolved via realpath before the root check.

### `/api/files` — `src/app/api/files/route.ts`
- **Class / Epic / contract**: MVP · JOB-008 · platform.json
- **Segment config**: none
- **Methods**: GET (files/route.ts:9)

GET
- Guard: `checkRequest(req,false)`, `requireWorkspace()` (files/route.ts:10-11).
- Input: query `path` (workspace-relative, required in effect) (files/route.ts:12). `normalize()`d, backslashes → `/`.
- Allow-list regexes (files/route.ts:7): `.lrep/analysis/<[\w-]+>.json`, `mapping/analysis/<[\w.-]+>.json`, `contracts/<[\w.-]+>.json`, `.lrep/gates/latest.json`, `docs/renewal/**.md`, `docs/design/**.md`, `docs/gates/approvals.json`, `parity/<[\w.-]+>.json`, `reviews/standard-validation-<digits>.md`, `docs/.harness-state.yaml`, `mapping/trace/requirements-trace.csv`, `docs/releases/<[\w.-]+>.md`.
- Checks (files/route.ts:13-17): `relative(ws, resolve(ws, rel)) === rel` (no traversal); matches an allow-list regex; file exists; not a symlink (`lstat`); `realpath` inside `realpath(ws) + sep`.
- Calls: node fs only. Files read: the requested file (files/route.ts:18). Writes: none. Commands: none.
- Response 200 binary body = raw file bytes (files/route.ts:18-20). Headers: `content-type` = `application/json` (.json) / `text/csv; charset=utf-8` (.csv) / `text/yaml; charset=utf-8` (.yaml) / `text/markdown; charset=utf-8` (else); `content-disposition: attachment; filename="<basename>"`; `x-content-type-options: nosniff` (files/route.ts:19).
- Errors: guard 403; ws 409; **404** `{ "error": "not available" }` for traversal, not allow-listed, missing (files/route.ts:14), or symlink / outside real workspace (files/route.ts:17).
- Notes: `realpathSync` can throw only if file disappears between checks (unhandled → 500) [open: race]. [open: on Windows `path.relative` returns `\` separators while `rel` was converted to `/`, so nested paths would fail the `relative(...) !== rel` check and return 404 — behaviour on Windows unverified.]

### `/api/settings` — `src/app/api/settings/route.ts`
- **Class / Epic / contract**: MVP · JOB-008 · platform.json
- **Segment config**: `export const dynamic = 'force-dynamic'` (settings/route.ts:5)
- **Methods**: GET (settings/route.ts:9), POST (settings/route.ts:15)
- Shared: `envOverrides()` = `{ workspace: !!LREP_WORKSPACE, userName: !!LREP_USER, agentsEnabled: LREP_ENABLE_AGENTS==='1', claudeBin: !!LREP_CLAUDE_BIN, runBudgetUsd: !!LREP_RUN_BUDGET_USD }` (booleans only, no values) (settings/route.ts:7).

GET
- Guard: `checkRequest(req,false)` (settings/route.ts:10). No workspace required.
- Calls: `readSettings()` (settings.ts:33-54): file `~/.lrep/settings.json` or `$LREP_HOME/settings.json` (settings.ts:29); mtime-keyed in-process cache (settings.ts:31, 37, 52); missing file → defaults (settings.ts:27, 35); unparsable → defaults.
- Response 200 JSON: `{ settings: Settings, env: envOverrides }` (settings/route.ts:11). `Settings` fields: `workspace, recent[{path,name,openedAt}] (max 10), userName, userEmail, agentsEnabled, claudeBin, runBudgetUsd, claudeAuth ('subscription'|'environment'), unavailableModels {[model]:{at,resolvedAs}}, isolateBuilds ('auto'|'always'|'never')` (settings.ts:10-25, 40-51).
- Errors: guard 403.
- Notes: response includes the user's name and e-mail from the settings file (PII field names `userName`, `userEmail`).

POST
- Guard: `checkRequest(req,true)` (settings/route.ts:16); `readBody` (settings/route.ts:17). No workspace required.
- Input (all optional; only keys present are patched) (settings/route.ts:19-26):
  - `userName` string → trimmed; `>80` chars → 400; empty → `null`.
  - `userEmail` string → trimmed; non-empty must be ≤120 and match `^[^\s@]+@[^\s@]+\.[^\s@]+$` else 400; empty → `null`.
  - `agentsEnabled` → `=== true`.
  - `claudeBin` string → trimmed; non-empty must match `^[\w./~@+-]+$` else 400; empty → `null`.
  - `runBudgetUsd` number|null|'' → `null`/`''` → `null`; else must be finite, `>0`, `<=100` else 400.
  - `isolateBuilds` must be `auto|always|never` else 400.
  - `claudeAuth` → `'environment'` if exactly that, else `'subscription'`.
  - `forgetRecent` string → removes that path from `recent`.
- Calls: `writeSettings(patch)` (settings.ts:56-65) merges with `readSettings()`; writes atomically via tmp `settings.json.<pid>.tmp` + rename; dir mode 0700, file mode 0600; clears cache.
- Files written: `~/.lrep/settings.json` (or `$LREP_HOME/settings.json`).
- Response 200 JSON: `{ settings: <merged Settings>, env: envOverrides }` (settings/route.ts:27).
- Errors: guard 403/415; **400** with messages (each checked in order of keys above, first failing key returns):
  - `Name is too long.` (settings/route.ts:19)
  - `Enter a valid e-mail address.` (settings/route.ts:20)
  - `Use a plain command name or path for the Claude Code CLI.` (settings/route.ts:22)
  - `Budget must be between 0 and 100 USD.` (settings/route.ts:23)
  - `isolateBuilds must be auto, always or never.` (settings/route.ts:24)
- Notes: unknown keys silently ignored. Env vars override settings at read time elsewhere (config.ts:22-35) but the route still saves the setting.

### `/api/models` — `src/app/api/models/route.ts`
- **Class / Epic / contract**: MVP · JOB-008 · platform.json
- **Segment config**: `export const dynamic = 'force-dynamic'` (models/route.ts:7)
- **Methods**: GET (models/route.ts:9), POST (models/route.ts:16)

GET
- Guard: `checkRequest(req,false)`, `requireWorkspace()` (models/route.ts:10-11).
- Calls: `readModels(ws)` (models/route.ts:12 → lrep/lib/models.mjs:44-56); `readSettings().unavailableModels` (settings.ts:33).
- Files read: `.lrep/models.json` (models.mjs:38, 45); settings file.
- Response 200 JSON: `{ steps: [{ id, label, why, basis, model, effort, isDefault, lrepDefault: { model, effort } }], updatedBy, updatedAt, unavailable: {[model]: {at, resolvedAs}} }` (models.mjs:47-55; models/route.ts:12). Step ids fixed: `next, analysis, decision-brief, raise-decision, spec, screens, contracts, plans, build, tests, review, parity, gate, security, other` (models.mjs:20-36). Saved values that fail validation fall back to defaults (models.mjs:50-51).
- Errors: guard 403; ws 409.

POST
- Guard: `checkRequest(req,true)`, `requireWorkspace()`, `person(ws)` (models/route.ts:17-19), then `readBody` (models/route.ts:20).
- Input: either `{ clearUnavailable: <truthy> }` or `{ steps: { [stepId]: { model, effort } } }` (models/route.ts:15, 22-23). `model` ∈ `haiku|sonnet|opus|default` or matches `^[a-z][a-z0-9.:\-\[\]]{2,80}$` (i); `effort` ∈ `low|medium|high|default` (models.mjs:10-11, 40-41). Unknown step ids ignored (models.mjs:64-65).
- Branch `clearUnavailable` (models/route.ts:22): `writeSettings({ unavailableModels: {} })`; no role check; response `{ ...readModels(ws), unavailable: {} }`.
- Branch save: `saveModels(ws, b.steps ?? {}, who.by)` (models.mjs:59-72): `by` must not be empty/`unknown`; `requireRole(ws, by, ['PM','Team Lead','Tech Lead'], ...)` (models.mjs:62; team.mjs:50-54, passes when no roster); validate each provided step; write `.lrep/models.json` `{ $comment, steps, updatedBy, updatedAt }` (models.mjs:69); append history event `{ type: 'models', steps: ['<id>: <model>/<effort>'], by }` to `.lrep/history.jsonl` (models.mjs:70; history.mjs:10, 39).
- Note: saving replaces the whole `steps` object with only the steps provided (models.mjs:63-69).
- Response 200 JSON: `{ ...readModels(ws), unavailable }` (models/route.ts:23).
- Errors: guard 403/415; ws 409; **400** `Set your name in Settings first: LREP records who made each change.` (models/route.ts:19; who.ts:16); **400** thrown messages (models/route.ts:24): `Set your name first: the model table records who changed it.` (models.mjs:60); role error `Changing the model per step needs the role PM or Team Lead or Tech Lead in the team roster; <name> does not have it|<name> is not in the roster (it is: <names>).` (team.mjs:53); `<label>: model must be haiku/sonnet/opus/default or an exact model name, and effort low/medium/high/default.` (models.mjs:66).

### `/api/health` — `src/app/api/health/route.ts`
- **Class / Epic / contract**: MVP · JOB-008 · platform.json
- **Segment config**: `export const dynamic = 'force-dynamic'` (health/route.ts:5)
- **Methods**: GET (health/route.ts:7)

GET
- Guard: `checkRequest(req,false)`, `requireWorkspace()` (health/route.ts:8-9).
- Calls: `computeHealth(ws)` (health/route.ts:10 → health.ts:40) = React `cache` + `remembered('health:<ws>')` memo (memo.ts:32-45: reused while generation unchanged and <120 s old; refreshed in background after 3 s) → `computeHealthNow` (health.ts:42-172). Uses `workspaceState`, `loadMapAnalysis`, `readSettings`, `toolStatus` (tool.ts:25-36, hashes `.lrep/tool/**` vs app `lrep/` and `kit/claude`), `schemaState`, `cloneSetup`, `protectProblems/readProtect`, `listRunMetas`, `gitHeadCommit`, `analyzerFingerprint`, `contractList`, `gateState` G1–G3, `gitUserName`, `gitBranch`, `prePushInstalled`, `claudeVersion`, `agentsEnabled`, `authVarsPresent`, `claudeAuthMode`, `workspaceTrusted` (reads `~/.claude.json` or `$CLAUDE_CONFIG_DIR/.claude.json`, claude-trust.ts:11-22), `journey(ws)`, `appBuildStale()` (health.ts:43-168).
- Files read: workspace state, `.lrep/**`, legacy source HEAD, `.git`, `~/.claude.json`, settings file (via callees). Writes: none.
- Commands spawned (via callees): `git` (user.name, branch, head commit), Claude Code version probe (`claudeVersion`) [open: exact command in src/lib/server/claude-version.ts not read in this slice].
- Response 200 JSON: `{ items: HealthItem[], ok: number, total: number, next: HealthItem|null }` (health.ts:27, 171). `HealthItem = { id, label, state: 'ok'|'todo'|'warn'|'error'|'running', detail, href?, action?: 'analyze'|'git-init'|'hook-install'|'update-tool'|'settings'|'trust' }` (health.ts:25-26). Item ids: `app-build, workspace, format, tool, clone, source, protect, analysis, groups, scope, decisions, epics, contracts, gates, identity, git, hook, agents, trust` (health.ts:51-153); `next` prefers app-build, then Starting-journey blocker (`id:'next'`), setup items, workflow next, then first error/running/todo/warn (health.ts:155-170).
- Errors: guard 403; ws 409. Exceptions in `computeHealthNow` outside its local try blocks → 500 (unhandled) [open].
- Notes: the `action` values map 1:1 to setup routes (`git-init`, `hook-install`, `update-tool`, `trust`) and to `analyze` run; memoisation must be reproduced or replaced (see guard side effect).

### `/api/agents` — `src/app/api/agents/route.ts`
- **Class / Epic / contract**: MVP · JOB-008 · platform.json
- **Segment config**: none
- **Methods**: GET (agents/route.ts:5)

GET
- Guard: `checkRequest(req,false)`, `requireWorkspace()` (agents/route.ts:6-7).
- Calls: `listAgentsAndSkills(ws)` (agents/route.ts:8 → harness.ts:18-35).
- Files read: `.claude/agents/*.md` and `.claude/skills/<dir>/SKILL.md` frontmatter (`---\n…\n---`, simple `key: value` lines, quotes stripped) (harness.ts:7-16, 19-33).
- Response 200 JSON: `{ agents: [{ name, description, readOnly }], skills: [{ name, description, userInvocable, argumentHint }] }` (harness.ts:25, 31, 34). `name` defaults to file/dir name; `readOnly` = file text matches `scope\.mjs" readonly`; skills with `user-invocable: false` are filtered out (harness.ts:31-32).
- Errors: guard 403; ws 409.

---

## JOB-002 starting — `starting.json` (12 files, 13 operations)

All `setup/*` handlers are POST, `checkRequest(req,true)` (guard 403/415). No `export const` segment config in any setup route except `setup/suggest` (GET).

### `/api/setup/create` — `src/app/api/setup/create/route.ts`
- **Class / Epic / contract**: MVP · JOB-002 · starting.json
- **Segment config**: none
- **Methods**: POST (create/route.ts:6)

POST
- Guard: `checkRequest(req,true)` (create/route.ts:7). No workspace required. If env `LREP_WORKSPACE` set → **409** (create/route.ts:8).
- Input (readBody, create/route.ts:9-11): `mode` (`'evolve'` → evolve, anything else → `'renew'`), `source` (string, absolute path), `workspace` (string, optional; target folder for renew), `name` (string, required), `userName` (string, optional).
- Calls: `createWorkspace` (setup.ts:40-68):
  - name trimmed, 1..80 (setup.ts:41-42); `source = allowedPath(source)` (setup.ts:43-44; fsbrowse.ts:19-24).
  - `userName` non-blank → `writeSettings({ userName: trimmed.slice(0,80) })` (setup.ts:45).
  - evolve: source must not already be a workspace; `ws = source`; spawn `lrep init <ws> --name <name> --mode evolve` (setup.ts:47-50).
  - renew: source must not be a workspace unless its project.json `mode==='evolve'` (setup.ts:38, 53); `target = allowedNewPath(workspace)` (fsbrowse.ts:27-34); target not inside source, source not inside target, target not a workspace, target empty (ignoring `.DS_Store`) (setup.ts:54-59); spawn `lrep init <ws> --name <name> --legacy <source>` (setup.ts:61).
  - `rememberWorkspace(ws, name)` (setup.ts:63; settings.ts:74-78) → settings `workspace=ws`, prepend to `recent` (max 10).
  - `trustWorkspace(ws)` errors swallowed (setup.ts:65; claude-trust.ts:24-41).
  - `startCommandRun(ws, 'analyze')` (setup.ts:66; runs.ts:436-455).
- Files written: workspace created by `lrep init` (`.lrep/project.json` etc.) [open: init output set — CLI entry `lrep/bin/lrep.mjs` not present in baseline]; settings file; `~/.claude.json` (+ one-time `~/.claude.json.lrep-backup`, tmp `.lrep-tmp` + rename) (claude-trust.ts:31, 37-39); `.lrep/runs/<id>.json` and `.lrep/runs/<id>.jsonl` (runs.ts:103-105, 449-450).
- Commands spawned: `node <app>/lrep/bin/lrep.mjs init …` synchronous, timeout 120 s, env `LREP_AGENT=''` (setup.ts:15-17; tool.ts:11-14); then async `node <app>/lrep/bin/lrep.mjs analyze --ws <ws>`, cwd ws, env `workspaceEnv()` + `LREP_RUN_ID` (runs.ts:452). Run id format `cmd-<yyyymmddhhmmss>-<6 hex>` (runs.ts:442).
- Response **201** JSON `{ ws, name, runId }` (create/route.ts:12).
- Errors: guard 403/415; **409** `The workspace is fixed by LREP_WORKSPACE for this server. Restart without it to create one here.` (create/route.ts:8); **400** `{ error }` for any thrown error (create/route.ts:13):
  - `Give the project a name (up to 80 characters).` (setup.ts:42)
  - `Choose an existing folder inside your home folder.` (setup.ts:44)
  - `This folder already is an LREP workspace. Open it instead.` (setup.ts:48)
  - `This folder is an LREP workspace, not a legacy codebase. Open it instead.` (setup.ts:53)
  - `Choose where the workspace goes (a folder inside your home folder).` (setup.ts:55)
  - `The workspace cannot be inside the legacy folder: the legacy stays read-only.` (setup.ts:56)
  - `Put the workspace beside the legacy folder, not around it.` (setup.ts:57)
  - `A workspace already exists there. Open it instead.` (setup.ts:58)
  - `That folder is not empty. Choose a new or empty folder for the workspace.` (setup.ts:59)
  - lrep init failure: stderr/stdout/message with leading `error:` removed, last 3 lines joined by space (setup.ts:18-21)
  - `lrep analyze is already running.` (RunConflictError, runs.ts:440) — still mapped to 400 here (not 409).
- Notes: long-running (sync init up to 120 s blocks the request); workspace is already created and remembered if the analyze start fails.

### `/api/setup/forget` — `src/app/api/setup/forget/route.ts`
- **Class / Epic / contract**: MVP · JOB-002 · starting.json
- **Segment config**: none
- **Methods**: POST (forget/route.ts:6)

POST
- Guard: `checkRequest(req,true)` (forget/route.ts:7). No workspace required.
- Input: `path` (string, required) (forget/route.ts:8-9).
- Calls: `forgetWorkspace(path)` (forget/route.ts:11 → settings.ts:68-71): if open workspace equals path → `workspace=null`; remove from `recent`. Exact string match, no normalisation.
- Files written: settings file. Folder itself never touched (forget/route.ts:5).
- Response 200 JSON `{ ok: true }` (forget/route.ts:12).
- Errors: guard 403/415; **400** `path is required` (forget/route.ts:10).
- Notes: does not check `LREP_WORKSPACE` (unlike open/create/join).

### `/api/setup/git` — `src/app/api/setup/git/route.ts`
- **Class / Epic / contract**: MVP · JOB-002 · starting.json
- **Segment config**: none
- **Methods**: POST (git/route.ts:12)

POST
- Guard: `checkRequest(req,true)`, `requireWorkspace()` (git/route.ts:13-14); `readBody` (git/route.ts:15).
- Input: `action` = `'identity'` | `'remote'`; `url` (string, for remote) (git/route.ts:7-11, 17-18).
- action `identity` (git/route.ts:17): name = `LREP_USER` || settings `userName` || `whoAmI(ws)`; email = settings `userEmail` ?? `''` → `setGitIdentity(ws, name, email)` (gitops.ts:51-57): name 1..80; email regex `^[^\s@]+@[^\s@]+\.[^\s@]+$`, ≤120; runs `git -C <ws> config --local user.name <n>` and `user.email <e>`; returns `gitIdentity(ws)` = `{ name, email }` read back via `git config` (gitops.ts:48-50).
- action `remote` (git/route.ts:18): `setRemote(ws, url)` (gitops.ts:38-45): `validRemote` (gitops.ts:29-35); `git remote set-url origin <url>` if origin exists else `git remote add origin <url>`; then `git fetch --quiet origin` (timeout 60 s). Returns `{ url: safeUrl(url), fetched: boolean, note: string|null }`; `note` = `Saved, but the repository could not be reached: <cleaned git stderr>` on fetch failure (gitops.ts:44).
- Commands: `git` via `spawnSync`, env `GIT_TERMINAL_PROMPT=0`, default timeout 8 s (gitops.ts:10-13). Error text scrubbed of `user:pass@` in URLs, `hint:` lines removed, last 8 lines (gitops.ts:17-19).
- Files written: `<ws>/.git/config` (via git).
- Response 200 JSON: identity → `{ name, email }`; remote → `{ url, fetched, note }`.
- Errors: guard 403/415; ws 409; **400** `action must be identity or remote` (git/route.ts:19); **400** thrown (git/route.ts:20):
  - `Set your name first (Settings).` (gitops.ts:53)
  - `Enter a valid e-mail address.` (gitops.ts:54)
  - git config failure: cleaned stderr (gitops.ts:55)
  - `Enter the repository address (no spaces).` (gitops.ts:31; empty, >400 chars, or whitespace)
  - `Do not put a password or token in the address: git asks your machine's credential manager (or uses your SSH key) instead, so no secret is stored in the workspace.` (gitops.ts:32)
  - `Use https://host/team/repo.git, git@host:team/repo.git, ssh://… or a folder path.` (gitops.ts:34; accepted forms gitops.ts:33)
  - `git remote failed` or cleaned stderr (gitops.ts:42)
- Notes: fetch failure is not an error (200 with `fetched:false`).

### `/api/setup/git-init` — `src/app/api/setup/git-init/route.ts`
- **Class / Epic / contract**: MVP · JOB-002 · starting.json
- **Segment config**: none
- **Methods**: POST (git-init/route.ts:6)

POST
- Guard: `checkRequest(req,true)`, `requireWorkspace()` (git-init/route.ts:7-8). Body not read (content-type JSON still required).
- Calls: `gitInitWorkspace(ws)` (git-init/route.ts:9 → setup.ts:71-80). If `<ws>/.git` exists → `{ already: true }`. Else: global `git config user.email`; if `gitUserName(ws)` and email both present no override, else `-c user.name=<whoAmI or 'LREP user'> -c user.email=<email or fallback local address>` (setup.ts:73-75); `git -C <ws> init -q`, `git -C <ws> add -A`, `git -C <ws> [-c …] commit -q -m "LREP workspace"` (setup.ts:76-78). Never pushes.
- Files written: `<ws>/.git/**` (new repo + first commit of all workspace files).
- Response 200 JSON `{ already: boolean }`.
- Errors: guard 403/415; ws 409; **400** `{ error: <first line of error message> }` (git-init/route.ts:10) — git execFileSync failure.
- Notes: synchronous, no timeout set on these git calls (setup.ts:76-78).

### `/api/setup/hook-install` — `src/app/api/setup/hook-install/route.ts`
- **Class / Epic / contract**: MVP · JOB-002 · starting.json
- **Segment config**: none
- **Methods**: POST (hook-install/route.ts:7)

POST
- Guard: `checkRequest(req,true)`, `requireWorkspace()` (hook-install/route.ts:8-9). Body not read.
- Commands: `execFileSync(node, [<app>/lrep/bin/lrep.mjs, 'hooks', 'install', '--ws', ws])`, utf8, timeout 30 s, stdin ignored (hook-install/route.ts:11; tool.ts:11-14). Installs the git pre-push hook that runs the required gates (hook-install/route.ts:6).
- Files written: `<ws>/.git/hooks/pre-push` [open: exact files written by `lrep hooks install` — CLI entry not in baseline].
- Response 200 JSON `{ output: <trimmed stdout> }` (hook-install/route.ts:12).
- Errors: guard 403/415; ws 409; **400** `{ error: <last line of trimmed stderr, or error message> }` (hook-install/route.ts:13).

### `/api/setup/join` — `src/app/api/setup/join/route.ts`
- **Class / Epic / contract**: MVP · JOB-002 · starting.json
- **Segment config**: none
- **Methods**: POST (join/route.ts:6)

POST
- Guard: `checkRequest(req,true)` (join/route.ts:7). No workspace required. `LREP_WORKSPACE` set → **409** (join/route.ts:8).
- Input: `url` (string, required), `target` (string, absolute path, required), `userName` (string, optional) (join/route.ts:10).
- Calls: `joinWorkspace` (setup.ts:88-108): `validRemote(url)` (gitops.ts:29-35); `allowedNewPath(target)` (fsbrowse.ts:27-34); target empty (ignoring `.DS_Store`); optional `writeSettings({ userName })`; `git clone --quiet <url> <target>` (timeout 300 s, `GIT_TERMINAL_PROMPT=0`) (setup.ts:95); target must contain `.lrep/project.json`; `updateTool(target)` (tool.ts:38-45: `node lrep.mjs init <target> --update-tool`, timeout 120 s, `LREP_AGENT=''`); `rememberWorkspace`; `trustWorkspace` (errors swallowed); `loadProject` + `resolveIn` for legacy path (setup.ts:105-106).
- Files written: cloned repo at target; `.lrep/tool/**` etc. via update-tool; settings file; `~/.claude.json`.
- Response **201** JSON `{ ws, name, legacyMissing: string|null }` (join/route.ts:10; setup.ts:107). `legacyMissing` = expected legacy absolute path when mode≠evolve and path does not exist.
- Errors: guard 403/415; **409** `The workspace is fixed by LREP_WORKSPACE for this server. Restart without it to switch here.` (join/route.ts:8); **400** thrown (join/route.ts:11):
  - validRemote messages (gitops.ts:31, 32, 34 — see setup/git)
  - `Choose where the clone goes (a new folder inside your home folder).` (setup.ts:91)
  - `That folder is not empty. Choose a new or empty folder.` (setup.ts:92)
  - `git clone failed: <last 3 non-empty stderr lines, credentials scrubbed>` (setup.ts:98)
  - `Cloned <safeUrl>, but it is not an LREP workspace (no .lrep/project.json). Ask the Team Lead for the renewal repository.` (setup.ts:100)
  - update-tool failure: last 2 stderr lines, `error:` prefix removed (tool.ts:43)
- Notes: long-running (clone up to 5 min, synchronous). Clone left on disk if later steps fail.

### `/api/setup/open` — `src/app/api/setup/open/route.ts`
- **Class / Epic / contract**: MVP · JOB-002 · starting.json
- **Segment config**: none
- **Methods**: POST (open/route.ts:6)

POST
- Guard: `checkRequest(req,true)` (open/route.ts:7). No workspace required. `LREP_WORKSPACE` set → **409** (open/route.ts:8).
- Input: `path` (string, absolute) (open/route.ts:10).
- Calls: `openWorkspace(path)` (setup.ts:27-33): `allowedPath`; `isWorkspace` (`.lrep/project.json`); `rememberWorkspace(ws, projectName(ws))` (`projectName` = `.lrep/project.json` `name` or ws path, setup.ts:24).
- Files read: `<ws>/.lrep/project.json`. Files written: settings file.
- Response 200 JSON `{ ws, name }` (setup.ts:32).
- Errors: guard 403/415; **409** `The workspace is fixed by LREP_WORKSPACE for this server. Restart without it to switch here.` (open/route.ts:8); **400** `Folder not found or outside your home folder.` (setup.ts:29); **400** `This folder is not an LREP workspace (no .lrep/project.json). Start a new renewal from its legacy folder instead.` (setup.ts:30).

### `/api/setup/suggest` — `src/app/api/setup/suggest/route.ts`
- **Class / Epic / contract**: MVP · JOB-002 · starting.json
- **Segment config**: `export const dynamic = 'force-dynamic'` (suggest/route.ts:7)
- **Methods**: GET (suggest/route.ts:10)

GET
- Guard: `checkRequest(req,false)` (suggest/route.ts:11). No workspace required.
- Input: query `source` (absolute path) (suggest/route.ts:12).
- Calls: `allowedPath` (fsbrowse.ts:19-24), `describeFolder` (fsbrowse.ts:38-45).
- Logic: `workspace` = sibling `<base>-renewal`, then `<base>-renewal-2` … up to `-49` while it exists (suggest/route.ts:14-16); `name` = basename with `-`/`_` runs → space, word initials upper-cased, + ` renewal` (suggest/route.ts:17).
- Files read: existence checks only, marker files of source. Writes: none.
- Response 200 JSON `{ source: FolderInfo, name, workspace }` (suggest/route.ts:18).
- Errors: guard 403; **400** `Folder not found or outside your home folder.` (suggest/route.ts:13).

### `/api/setup/tool` — `src/app/api/setup/tool/route.ts`
- **Class / Epic / contract**: MVP · JOB-002 · starting.json
- **Segment config**: none
- **Methods**: POST (tool/route.ts:7)

POST
- Guard: `checkRequest(req,true)`, `requireWorkspace()` (tool/route.ts:8-9); `readBody` (tool/route.ts:10).
- Input: `tool` = `'claude-login'` | `'claude-install'` (required) (tool/route.ts:11-12). No command text comes from the request (runs.ts:457-460).
- Calls: `forgetSignIn()` (gitops.ts:149; deletes cached `globalThis.__lrepAuth` sign-in status); `startToolRun(ws, tool)` (runs.ts:469-486): `workspaceChanged()`; conflict check against live runs with same program + args; writes run meta + `started` event; spawns child async.
  - `claude-login`: `<claudeBin()> auth login --claudeai`, env `claudeEnv({})` (runs.ts:464; claudeBin = `LREP_CLAUDE_BIN` || settings `claudeBin` || `claude`, config.ts:31; claudeEnv strips auth vars in subscription mode, config.ts:54-65).
  - `claude-install`: `npm` (`npm.cmd` on win32) `install -g @anthropic-ai/claude-code`, env `workspaceEnv()` (runs.ts:466).
  - spawn cwd ws, `shell:false`, env + `LREP_RUN_ID` (runs.ts:483); stdout lines → run events (runs.ts:484, 488-496); ENOENT messages `npm was not found on this machine: install Node.js (it includes npm), then try again.` / `Command not found: <bin>. Install Claude Code (Starting → Install Claude Code), or set its path in Settings.` recorded in run (runs.ts:499-503).
- Files written: `.lrep/runs/<id>.json`, `.lrep/runs/<id>.jsonl` (runs.ts:103-105, 481-482).
- Response **201** JSON `{ run: RunMeta }` (tool/route.ts:13). `RunMeta` fields: `id, source:'console', kind:'command', agent, mode, prompt, command (args), program, status:'running', startedAt, endedAt, sessionId, parentId, model, costUsd, durationMs, numTurns, filesChanged, tools, denials, exitCode, error, events` (runs.ts:476-480).
- Errors: guard 403/415; ws 409; **400** `tool must be claude-login or claude-install` (tool/route.ts:12); **409** `<program> <args> is already running.` (RunConflictError, runs.ts:473; tool/route.ts:14); **400** other thrown (e.g. `unknown setup step`, runs.ts:471).
- Notes: long-running background process; output observed via the runs API (JOB-007). Global install on the machine is a side effect.

### `/api/setup/trust` — `src/app/api/setup/trust/route.ts`
- **Class / Epic / contract**: MVP · JOB-002 · starting.json
- **Segment config**: none
- **Methods**: POST (trust/route.ts:6)

POST
- Guard: `checkRequest(req,true)`, `requireWorkspace()` (trust/route.ts:7-8). Body not read.
- Calls: `trustWorkspace(ws)` (trust/route.ts:9 → claude-trust.ts:24-41): if `projects[realpath(ws)|ws].hasTrustDialogAccepted` already true → `{ already: true }`; else parse `~/.claude.json` (or `$CLAUDE_CONFIG_DIR/.claude.json`, claude-trust.ts:11), one-time backup to `.claude.json.lrep-backup` if none, set `projects[realpath(ws)].hasTrustDialogAccepted = true` (other keys preserved), write tmp `.claude.json.lrep-tmp` + rename.
- Files written: Claude Code state file outside the workspace (+ backup).
- Response 200 JSON `{ already: boolean }`.
- Errors: guard 403/415; ws 409; **400** `<file> is not valid JSON; LREP will not change it. Open Claude Code once to repair it.` (claude-trust.ts:30); other fs errors 400 (trust/route.ts:10).
- Notes: file written with default mode (no explicit chmod) (claude-trust.ts:38).

### `/api/setup/update-tool` — `src/app/api/setup/update-tool/route.ts`
- **Class / Epic / contract**: MVP · JOB-002 · starting.json
- **Segment config**: none
- **Methods**: POST (update-tool/route.ts:7)

POST
- Guard: `checkRequest(req,true)`, `requireWorkspace()` (update-tool/route.ts:8-9). Body not read.
- Calls: `updateTool(ws)` (tool.ts:38-45) then `trustWorkspace(ws)` (update-tool/route.ts:11; claude-trust.ts:24-41; errors here are NOT swallowed → 400).
- Commands: `node <app>/lrep/bin/lrep.mjs init <ws> --update-tool`, sync, timeout 120 s, env `LREP_AGENT=''` (tool.ts:40).
- Files written: `<ws>/.lrep/tool/**` (copy of app `lrep/` + `kit/`) and harness files [open: exact set — CLI entry not in baseline]; `~/.claude.json`.
- Response 200 JSON `{ output: <trimmed stdout> }` (update-tool/route.ts:11).
- Errors: guard 403/415; ws 409; **400** `{ error }`: update failure = last 2 stderr lines, leading `error:` removed (tool.ts:43); trust failure message (claude-trust.ts:30).
- Notes: does not clear the `toolStatus` cache (`globalThis.__lrepTool`) — only `refreshToolIfStale` does (tool.ts:55); cache key uses size+mtime so it self-invalidates (tool.ts:29-32).

### `/api/team` — `src/app/api/team/route.ts`
- **Class / Epic / contract**: MVP · JOB-002 · starting.json
- **Segment config**: `export const dynamic = 'force-dynamic'` (team/route.ts:9)
- **Methods**: GET (team/route.ts:11), POST (team/route.ts:27)

GET
- Guard: `checkRequest(req,false)`, `requireWorkspace()` (team/route.ts:12-13).
- Calls: `teamView(ws)` (team/route.ts:14 → team.ts:34-44).
- Files read: `.lrep/team.json` (team.mjs:25, 30-34), Epic job files + decision files (frontmatter), map analysis, `.lrep/reviews.jsonl`, team run log, `.lrep/history.jsonl` (last 40), `.lrep/identity.json`, git.
- Commands: `git -C ws rev-parse --abbrev-ref HEAD`, `rev-parse … @{u}`, `rev-list --left-right --count HEAD...<upstream>`, `log -1 --format=%cI`, `status --porcelain -- docs .lrep contracts parity mapping .gitattributes` (timeout 4 s each) (team.ts:13, 16-25); `identityProblems` runs `git rev-parse`, `cat-file`, `log --format=%H%x09%G?%x09%GS%x09%ae …`, `show` (identity.mjs:51-96).
- Response 200 JSON (team.ts:43): `{ me, restore: {name, roles, at}|null, identity: { required, since, by, at, problems: [{kind:'identity', id, problem, fix}] }, team: { members: [{name, roles, email}], updatedBy, updatedAt }, roles: ['Team Lead','PM','Architect','Tech Lead','Developer','QA','Security','Operations','Owner'], missingRoles, left: [{kind, id, title, person, fix}], epics: [{id,title,group,status,owner,reviewer}], decisions: [{id,title,owner,blocking}], workload: [{name, owns[], reviews[], decisions[]}], sync: {git:false} | {git:true, branch, upstream, ahead, behind, lastUpstreamCommit, changed[]}, runs: [... , reviewed], activity: [...] }` (team.ts:16-44; team.mjs:24, 30-34, 97-107, 175-186, 197-214; identity.mjs:20-26). [open: field shapes of `missingRoles` (mywork.mjs), run log entries (runlog.mjs) and history entries (history.mjs) not read in this slice.]
- Errors: guard 403; ws 409.
- Notes: response includes member e-mails (PII field `email`).

POST
- Guard: `checkRequest(req,true)`, `requireWorkspace()`, `person(ws)` (team/route.ts:28-30); `readBody` (team/route.ts:31).
- Input: `action` (required) plus per action (team/route.ts:17-26, 33-40):
  - `roster`: `members` (array, first 100; non-array → `[]`) of `{ name, roles[], email? }`, `handOver` (`=== true`) → `saveTeam` (team.mjs:60-86).
  - `restore-me` → `restoreSelf(ws, by)` (team.mjs:110-120).
  - `assign`: `kind` (`epic`|`decision`), `id` (string), `field` (`owner`|`reviewer`), `person` (string or falsy → null) → `assign` (team.mjs:128-153).
  - `signed-commits`: `on` (`=== true`) → `setSignedCommits` (identity.mjs:32-41).
  - `share`: `message` (string, optional), `includeCode` (`=== true`) → `shareWork` (gitops.ts:75-108).
  - `pull` → `pullTeam` (gitops.ts:111-120).
  - `fetch` → `fetchUpstream` (team.ts:28-31).
- Files written:
  - roster / restore-me: `.lrep/team.json` `{ $comment, members, updatedBy, updatedAt }` (team.mjs:83, 117); history `{type:'team', members:['Name: Role/Role'], by, handOver?|restored?}` (team.mjs:84, 118).
  - assign: frontmatter key `owner`/`reviewer` in the Epic's job file, or `owner` (null → `'unassigned'`) in the decision file (team.mjs:144, 149); history `{type:'assign', kind, id, field, person, by}` (team.mjs:151).
  - signed-commits: `.lrep/identity.json` `{ $comment, required, since: HEAD sha|null, by, at }` (identity.mjs:38); history `{type:'identity-rule', required, since, by}` (identity.mjs:39).
  - share / pull: git index, commits, working tree (rebase), remote.
- Commands (git via spawnSync, `GIT_TERMINAL_PROMPT=0`, gitops.ts:10-13):
  - share: `git config user.name/user.email`; `remote get-url origin`; `rev-parse --abbrev-ref --symbolic-full-name @{u}`; `status --porcelain --untracked-files=all`; `add -- <paths>` (30 s); `commit -q -m <msg>` (120 s; on failure `reset -q`); `pull --rebase --autostash --quiet` (120 s; on conflict/rebase error `rebase --abort`); `push --quiet` or `push --quiet -u origin HEAD` (120 s) (gitops.ts:77-106). Record paths = `docs, .lrep, contracts, parity, mapping, .gitattributes, .gitignore, CLAUDE.md, .claude`; code = other changed files, included only with `includeCode` (gitops.ts:60-65, 82). Default message `lrep: <by> shares <n> LREP record(s)[ and <m> code file(s)]`, max 300 chars (gitops.ts:86).
  - pull: `pull --rebase --autostash --quiet`, `rebase --abort` on conflict (gitops.ts:111-120).
  - fetch: `git -C ws fetch --quiet` (30 s) (team.ts:28-31).
  - signed-commits: `git rev-parse HEAD` (identity.mjs:35).
- Response 200 JSON: `teamView(ws)` (team/route.ts:41); for `share`: `{ ...teamView(ws), share: { ok, steps: [{step:'identity'|'remote'|'commit'|'code'|'pull'|'push', ok, detail}], conflicts: string[] } }` (team/route.ts:37; gitops.ts:67, 75). Share step failures are returned with 200 and `share.ok=false` (gitops.ts:78, 80, 85, 89, 99-100, 105), messages:
  - `This clone has no commit name and e-mail yet: set them in Starting → Commit identity.` (gitops.ts:78)
  - `No shared repository yet: connect it in Starting → Shared repository.` (gitops.ts:80)
  - `nothing new to commit` (ok step) (gitops.ts:91); code-not-included note (gitops.ts:92)
  - `The team changed the same lines: <files>. Nothing was changed here (your commit is kept). Open those files, agree with whoever changed them (Team page → activity), then share again.` (gitops.ts:99)
  - `git commit failed` / `git pull failed` / `git push failed` or cleaned stderr (gitops.ts:89, 99, 105)
- Errors: guard 403/415; ws 409; **400** `Set your name in Settings first: LREP records who made each change.` (team/route.ts:30); **400** `git fetch failed (no remote, no network, or no credentials on this machine).` (team/route.ts:39); **400** `action must be roster, restore-me, assign, signed-commits, fetch, share or pull` (team/route.ts:40); **400** thrown (team/route.ts:42):
  - saveTeam: `Set your name first: the roster records who changed it.` (team.mjs:61); role error `Changing the team roster needs the role Team Lead …` (team.mjs:53, 63; only when a roster exists); `<name> is in the roster twice.` (team.mjs:68); `Unknown role <r>. Roles: <list>.` (team.mjs:71); `The team needs at least one Team Lead.` (team.mjs:75); `This roster takes the Team Lead role from you (<by>)|removes you (<by>): you could no longer change the roster or assign work; only <leads> could. Keep yourself as Team Lead, or tick "I hand the Team Lead role over" and save again.` (team.mjs:81).
  - restoreSelf: `Nothing to restore: ask a Team Lead to add you to the roster.` (team.mjs:112).
  - assign: `Set your name first: an assignment records who made it.` (team.mjs:129); role error `Assigning work needs the role Team Lead or PM or Tech Lead …` (team.mjs:130); `<person> is not in the team roster.` (team.mjs:132); `An Epic has an owner and a reviewer.` (team.mjs:134); `No Epic <id>` (team.mjs:136); `Owning <id> needs the role Developer or Tech Lead …` / `Reviewing <id> needs …` (team.mjs:137, 139); `<person> owns <id>; the reviewer must be someone else.` (team.mjs:141); `<person> reviews <id>; the owner must be someone else.` (team.mjs:143); `A decision has an owner.` (team.mjs:146); `No decision <id>` (team.mjs:148); `kind must be epic or decision` (team.mjs:150).
  - setSignedCommits: `Set your name first.` (identity.mjs:33); role error `Changing the signed-commit rule needs the role Team Lead …` (identity.mjs:34); `The workspace is not a git repository with a commit yet.` (identity.mjs:36); `Add each member's e-mail (the one their signing key or allowed-signers entry names) on the Team page first.` (identity.mjs:37).
  - pullTeam: `No shared branch yet: connect the shared repository and share once.` (gitops.ts:112); `The team changed the same lines as your local commits: <files>. Nothing was changed.` (gitops.ts:117); cleaned stderr or `git pull failed` (gitops.ts:117).
  - Role-error template (team.mjs:53): `<what> needs the role <r1 or r2…> in the team roster; <name> does not have it|<name> is not in the roster (it is: <names>).`; no roster → all role checks pass (team.mjs:43-44).
- Notes: share/pull/fetch are network + long-running (up to 120 s per git step, synchronous). Agents never push; these are person-only actions (gitops.ts:4-8). First roster: anyone may save and is added as Team Lead if absent (team.mjs:74).

---

## Operation counts
- JOB-008 platform (platform.json): 8 — fs GET, files GET, settings GET+POST, models GET+POST, health GET, agents GET.
- JOB-002 starting (starting.json): 13 — setup/create, forget, git, git-init, hook-install, join, open, tool, trust, update-tool POST (10); setup/suggest GET (1); team GET+POST (2).
- Total: 18 route files, 21 operations.

## Open items
1. `lrep/bin/lrep.mjs` (the CLI entry spawned by create, join, hook-install, update-tool, analyze runs; tool.ts:14) is not in the baseline — files written by `lrep init`, `init --update-tool`, `hooks install` and `analyze` cannot be traced here.
2. `/api/files` on Windows: `path.relative` returns `\` while `rel` is `/`-normalised (files/route.ts:12-14) — nested allowed paths may always 404 on Windows; unverified.
3. `/api/files`: `realpathSync` race if the file is removed between checks → unhandled 500 (files/route.ts:16).
4. `/api/health`: exceptions outside local try blocks in `computeHealthNow` → unhandled 500; `claudeVersion()` command (src/lib/server/claude-version.ts) not read in this slice.
5. `LREP_FS_ROOTS` is `:`-separated (fsbrowse.ts:14), conflicting with Windows drive letters.
6. `/api/team` GET: shapes of `missingRoles`, `runs` entries and `activity` entries (mywork.mjs, runlog.mjs, history.mjs) not read in this slice.
7. `/api/setup/create` maps `RunConflictError` to 400, whereas `/api/setup/tool` maps it to 409 (create/route.ts:13 vs tool/route.ts:14) — behaviour as-is; Spring parity choice needed.
