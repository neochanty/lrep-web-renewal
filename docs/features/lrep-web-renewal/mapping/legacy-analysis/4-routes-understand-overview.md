> Part of [legacy-analysis.md](../legacy-analysis.md) — §4 Routes, part B: understand (JOB-003), overview (JOB-001)
> Baseline: Worklyn reference `lrep-web` (commit `5e92767`), SHA-256 `64e9c36b31844f5e7b7fc6ec41bc0cdba0fd9f7a92754c4134920e525242d3c8` (CR-001). Cite `file:line` only; no flagged value (S1 exception AMB-009).
---

---

# 4. Routes in detail, part B — JOB-003 understand (10 files) · JOB-001 overview (5 files)

Reference root: lrep-web reference (read-only). All paths relative to it. Guard internals: see §guard (other fragment).
Common helpers used below (cited once):
- `checkRequest(req, mutating)` — src/lib/server/guard.ts:12; `requireWorkspace()` — guard.ts:28 (returns `{ws}` or `{error: NextResponse}`); `readBody(req)` — guard.ts:36.
- `whoAmI(ws)` — src/lib/server/who.ts:9: `LREP_USER` env, else Settings `userName` (src/lib/server/settings.ts:33), else `git -C <ws> config user.name` (who.ts:5, **spawns git**), else `'unknown'`.
- `person(ws)` — who.ts:14: `{by}` or `{error: 'Set your name in Settings first: LREP records who made each change.'}` (who.ts:16).
- `recordHistory` — lrep/lib/history.mjs:39 appends one JSON line to `.lrep/history.jsonl` (history.mjs:10); failures swallowed (history.mjs:44).
- `writeJson` — lrep/lib/fsutil.mjs:60: mkdir -p, write `<file>.<pid>.tmp`, rename (atomic replace).
- `requireRole(ws, name, roles, what)` — lrep/lib/team.mjs:50; throws `"<what> needs the role <roles> in the team roster; …"` (team.mjs:53).
- `loadMapAnalysis(ws)` — lrep/lib/workspace.mjs:171: reads `mapping/analysis/inventory.json` (null if absent, :173), `menu-groups.confirmed.json`, `renewal-scope.json`, `profile.json`, `menu-groups.json` (paths workspace.mjs:41-44, :174-179).
- `evidenceRoot(ws)` — workspace.mjs:739: evolve → ws; else masked copy `.lrep/legacy-safe` when protection on and built (sensitive.mjs:27, :255-257), else `<project.legacy || 'legacy'>` from `.lrep/project.json` (workspace.mjs:31, :742).
- Error pattern: every handler that wraps a call in `try/catch` returns `{ error: <Error.message> }` with the status stated per route; lib error texts listed where the lib is direct.

---

## JOB-003 understand

### `/api/legacy/asset` — `src/app/api/legacy/asset/route.ts`
- **Class / Epic / contract**: MVP · JOB-003 · understand.json
- **Segment config**: `export const dynamic = 'force-dynamic'` (:5)
- **Methods**: GET (:8)

**GET**
- Guard: `checkRequest(req, false)` (:9), `requireWorkspace()` (:10). Guard 4xx see §guard.
- Input (query): `from` (view-page path, string, truncated to 500 chars, default `''`), `ref` (href, string, truncated 500) (:11, :13).
- Calls: `legacyAsset(ws, from, ref)` (:13) → lrep/lib/screenrender.mjs:188. Uses `roots()` (screenrender.mjs:20-25: `text` = realpath(evidenceRoot), `orig` = original legacy folder unless evolve), `safeRel` (:28-31, rejects empty, `..`, and SECRET pattern `.env*`, `.pem/.key/.p12/.jks/.keystore/.prop/.properties` :13), `resolveRef` (:38-50, relative or web-root candidates, must stay inside root via realpath), `matchByName` fallback (:79-92, walks root up to depth 14 / 200 000 files, cached per root in-process :54-72), `rewriteCss` (:100-104).
- Files read: CSS from evidence root (masked copy when protected); images/fonts from original legacy folder (screenrender.mjs:183-184, :191-192). Allowed types only `ASSET_TYPES` (css, png, jpg/jpeg, gif, bmp, svg, webp, ico, woff, woff2, ttf, eot) (:14-17, :195-196). Size cap 5 000 000 bytes (:203). Symlink escape refused (:200-202). Nothing written.
- Commands spawned: none.
- Response 200: binary or text body (CSS rewritten so `url()` / `@import` point at `/api/legacy/asset?from=…&ref=…`, external URLs replaced by `none`/removed, screenrender.mjs:94-104, :204). Headers (:15): `content-type` = asset type, `x-content-type-options: nosniff`, `content-security-policy: default-src 'none'; style-src 'self' 'unsafe-inline'; img-src 'self' data:; font-src 'self' data:`, `cache-control: private, max-age=300`.
- Errors: 404 text/plain `not found` when lib returns null (:14) or throws (:16). Guard errors see §guard.
- Notes: in-process asset index cache never invalidated (screenrender.mjs:54); referenced by HTML from `/api/legacy/render`.

### `/api/legacy/file` — `src/app/api/legacy/file/route.ts`
- **Class / Epic / contract**: MVP · JOB-003 · understand.json
- **Segment config**: `dynamic = 'force-dynamic'` (:5)
- **Methods**: GET (:8)

**GET**
- Guard: `checkRequest(req, false)` (:9), `requireWorkspace()` (:10).
- Input (query): `file` (legacy-relative path, truncated 1000 chars, default `''`) (:11).
- Calls: `readLegacyFile(ws, rel)` (:11) → src/lib/server/screen.ts:4 → `readLegacy(ws, rel)` lrep/lib/show.mjs:22. Max 2000 lines (screen.ts:4, :7).
- Files read: `<evidenceRoot>/<file>` (show.mjs:26-30). Nothing written.
- Response 200 JSON: `{ file, lines: string[], total: number, truncated: boolean }` (screen.ts:7).
- Errors (all 400 JSON `{error}`, :12), texts from show.mjs:
  - `Not a path inside the legacy folder.` — empty, absolute, or contains `..` (:24); or realpath outside root (:28).
  - `LREP does not show secrets or credential/config files (.env, keys, .prop/.properties).` — SECRET match (:9, :25).
  - `<file> does not exist in the legacy folder.` (:27)
  - `<file> is larger than 1 MB.` (> 1 000 000 bytes, :29)
  - Any error from evidenceRoot/realpath (e.g. missing legacy folder) → 400 with its message [open: exact Node message].

### `/api/legacy/render` — `src/app/api/legacy/render/route.ts`
- **Class / Epic / contract**: MVP · JOB-003 · understand.json
- **Segment config**: `dynamic = 'force-dynamic'` (:5)
- **Methods**: GET (:12)

**GET**
- Guard: `checkRequest(req, false)` (:13), `requireWorkspace()` (:14).
- Input (query): `path` (screen path, truncated 500) (:17); `info` (any non-empty value → JSON mode) (:18).
- Calls: `renderLegacyScreen(ws, path)` (:17) → lrep/lib/screenrender.mjs:111. Looks up `inventory.uiRoutes[].path === path` (:112-113); picks first view file matching `.jsp/.jspf/.jspx/.html/.htm/.vm/.ftl/.tag` (:12, :116-117); expands includes (`<%@ include %>`, `<jsp:include>`, SSI) to depth 4 / 30 files (:125-132); strips comments, `<script>`, scriptlets, JSP expressions → `…`, `${}`/`#{}` → `…`, server tags, iframes/objects, `on*=` handlers, `action/formaction`, `href` → `#`, `<meta http-equiv>`, `<base>` (:138-163); marks empty grid/list containers (:165-166); rewrites stylesheet/image references to `/api/legacy/asset` (:168-176); injects `<meta charset>` head (:177-178).
- Files read: evidence root (masked copy when protected) view file + includes, each ≤ 1 000 000 bytes (:115, :123). Nothing written.
- Commands spawned: none.
- Response:
  - `?info=1` → 200 JSON `{ path, file, reason, includes: string[], dynamic: number, scripts: number, renderable: boolean }` (`html` removed) (:18; shape screenrender.mjs:109).
  - not renderable → **200** `text/html; charset=utf-8` small page `<p …>${reason}</p>` with CSP (:19). Reasons: `This screen is built by JavaScript components at runtime, so LREP cannot draw it from the source. Set the address of the running app (Live screen) to see it.` / `This screen has no view page (JSP/HTML) in the analysis, so …` (screenrender.mjs:119-120); `<view> cannot be read (missing or larger than 1 MB).` (:134).
  - renderable → 200 `text/html; charset=utf-8`, headers CSP, `x-content-type-options: nosniff`, `cache-control: no-store` (:20).
  - CSP (:9): built from request protocol + `Host` header: `default-src 'none'; style-src <origin> 'unsafe-inline'; img-src <origin> data:; font-src <origin> data:; form-action 'none'; base-uri 'none'; frame-ancestors <origin>`.
- Errors: 400 JSON `{error}` (:21), e.g. `No screen <path> in the analysis.` (screenrender.mjs:114); analysis null → same message (m null → u undefined).
- Notes: the reason page is not HTML-escaped (`${r.reason}` interpolated, :19) [open: reason contains path from analysis only, not from query — confirm]. Intended for a sandboxed iframe (comment :7-8).

### `/api/legacy/screen` — `src/app/api/legacy/screen/route.ts`
- **Class / Epic / contract**: MVP · JOB-003 · understand.json
- **Segment config**: `dynamic = 'force-dynamic'` (:5)
- **Methods**: GET (:8)

**GET**
- Guard: `checkRequest(req, false)` (:9), `requireWorkspace()` (:10).
- Input (query): `path` (truncated 500) (:11). Matches `x.path === path`, `/${path}`, or `/${path}.act` (show.mjs:61).
- Calls: `screenDetail(ws, path)` (:11) → src/lib/server/screen.ts:21 → `showScreen(ws, path)` lrep/lib/show.mjs:59.
- Files read: analysis via `loadMapAnalysis` (show.mjs:13). Nothing written.
- Response 200 JSON (show.mjs:72; type screen.ts:15-18): `{ kind: 'screen', path, component, guards[], declared:{file,line}, group:{id,title}|null, groupBy, files[] (≤12), actions[], tables[], opens[] }`; each action `{ id, found, file, line, handler, tables[], dbOps[], sql[{id,kind,type,file,line}], readOnly, guards[], calledAt[{file,line}], declared }` (show.mjs:65-70).
- Errors: **404** JSON `{error}` for every thrown error (:12): `No analysis yet: run lrep analyze.` (show.mjs:14), `No screen <path> in the analysis (lrep show group <id> lists them).` (show.mjs:62).

### `/api/legacy/search` — `src/app/api/legacy/search/route.ts`
- **Class / Epic / contract**: MVP · JOB-003 · understand.json
- **Segment config**: `dynamic = 'force-dynamic'` (:5)
- **Methods**: GET (:8)

**GET**
- Guard: `checkRequest(req, false)` (:9), `requireWorkspace()` (:10).
- Input (query): `q` (literal text, truncated 200, default `''`) (:11).
- Calls: `searchLegacy(ws, q)` (:12) → src/lib/server/legacysearch.ts:28 (limit 40).
- Files read: walks realpath(evidenceRoot) (:31); skips dotfiles, dirs `node_modules, dist, build, .next, target, out, coverage, vendor, .git, .idea, .vscode, bower_components` (:9, :21-23); only text extensions list (:10); excludes SECRET names (:12, :24); skips files > 1 000 000 bytes (:13, :36). Case-sensitive `includes` match (:40). Nothing written.
- Response 200 JSON: `{ hits: [{file, line, text (trimmed, ≤200 chars)}], truncated: boolean, files: number }` (:15, :41-46). `q.trim().length < 2` or root missing → `{hits:[], truncated:false, files:0}` (:30-31).
- Errors: none from the route (no try/catch; a read error inside the loop would surface as an unhandled 500 [open: readFileSync after statSync not guarded, :38]).
- Notes: synchronous full-tree walk per request, no cache.

### `/api/groups/confirm` — `src/app/api/groups/confirm/route.ts`
- **Class / Epic / contract**: MVP · JOB-003 · understand.json
- **Segment config**: none
- **Methods**: POST (:8)

**POST**
- Guard: `checkRequest(req, true)` (:9), `requireWorkspace()` (:10); comment: agents blocked from the file by the guard (:7) — see §guard.
- Identity: `person(ws)` → 400 `{error: 'Set your name in Settings first: LREP records who made each change.'}` (:11).
- Input (body, `readBody` :12): `groups` (array, required) of `{ id: string, title: string, screens: string[] }` — coerced with `String()`; non-array `screens` → `[]` (:14-16).
- Calls: `confirmGroups(ws, groups, by)` (:18) → lrep/lib/workspace.mjs:285; then `syncEpicJobs(ws)` (:19) → lrep/lib/epic.mjs:114.
- Files read: analysis (`loadMapAnalysis`), team roster (requireRole), decisions + jobs (epic.mjs:117-118).
- Files written: `mapping/analysis/menu-groups.confirmed.json` `{confirmedBy, confirmedAt, basedOn, groups[{id,title(≤80),screens}]}` (workspace.mjs:306-307); `.lrep/history.jsonl` `groups-confirmed` (:308); new Epic files `docs/renewal/jobs/<JOB-id>-<slug>.md` (frontmatter + measured block) and rewrites of existing Epic files when their measured block/links change (epic.mjs:119-141).
- Response 200 JSON: `{ ok: true, confirmedBy, groups: <count>, epics: { created: string[], refreshed: string[], orphaned: string[] } }` (:20; epic.mjs:145).
- Errors:
  - 400 `groups[] required` — body.groups not an array (:13).
  - 400 `{error: message}` for any thrown error (:21-23), including: role check `Confirming the menu groups needs the role Tech Lead or Team Lead …` (workspace.mjs:286, team.mjs:53); `No analysis yet. Run: lrep analyze` (:288); `The analysis found no screens, so LREP could not read this legacy yet (…). There is nothing to confirm.` (:291); `Confirm at least one menu group.` (:292); `group id "<id>" must be lowercase letters, digits and dashes` (regex `^[a-z0-9][a-z0-9-]{0,40}$`, :295); `group <id> needs a title` (:296); `group <id> has no screens` (:297); `unknown screen <sc>` (:299); `screen <sc> is in two groups` (:300); `every screen needs a group; missing: <≤5>` (:305); `Menu groups are not confirmed yet. …` (epic.mjs:116, only if write failed).
- Notes: two writes not transactional (confirm file written before Epic sync; Epic sync failure → 400 although confirmation persisted).

### `/api/scope` — `src/app/api/scope/route.ts`
- **Class / Epic / contract**: MVP · JOB-003 · understand.json
- **Segment config**: none
- **Methods**: GET (:8), POST (:18)

**GET** (preview, read-only)
- Guard: `checkRequest(req, false)` (:9), `requireWorkspace()` (:10).
- Input (query): `in` — comma-separated group ids, trimmed, empties dropped (:13).
- Calls: `loadMapAnalysis(ws)` (:11); `coexistenceFor(m, ids)` (:14) → lrep/lib/coexist.mjs:140 (builds a hypothetical `scopeView` and calls `coexistence()`, :141-145).
- Response 200 JSON: result of `coexistence(...)` [open: shape of `coexistence()` not traced in this fragment — at least `partial`, `sharedTables[{table,renewed,legacy,writtenByRenewed,writtenByLegacy}]`, `renewed`, `legacy` per coexist.mjs:96-118].
- Errors: 400 `Confirm the menu groups first.` — no confirmed groups (:12).

**POST**
- Guard: `checkRequest(req, true)` (:19), `requireWorkspace()` (:20); PM-only (comment :17, enforced by role check below).
- Input (body :21): `inScope` (array, required, items → String) (:22, :28); `reasons` (object id → reason string, optional) (:23-24); `note` (string, optional) (:28).
- Identity: `whoAmI(ws)`; `'unknown'` → 400 `Set your name in Settings first: the scope records who chose it.` (:25-26).
- Calls: `chooseRenewalScope(ws, inScope, reasons, by, note)` (:28) → coexist.mjs:85 → `setRenewalScope` (workspace.mjs:215), `raiseCoexistenceDecisions` (coexist.mjs:93), `syncEpicJobs` (epic.mjs:114).
- Files written: `mapping/analysis/renewal-scope.json` `{ $comment, decidedBy, decidedAt, basedOn, note(≤500), inScope[], outOfScope[{id, reason(≤300)}] }` (workspace.mjs:225-231); `.lrep/history.jsonl` `scope` (:232); up to 2 decision docs via `createDecision` (sources `scope:coexistence-data`, `scope:coexistence-access`) when scope is partial (coexist.mjs:101-132) [open: decision file path — createDecision not traced; expected `docs/renewal/decisions/`]; Epic job files as in `/api/groups/confirm`.
- Response 200 JSON: `{ ok: true, inScope: <count>, outOfScope: <count>, raised: string[] (decision ids), epics: string[] (created Epic ids) }` (:29).
- Errors: 400 `inScope[] required` (:22); 400 name missing (:26); 400 `{error}` for thrown errors (:30-32): `Confirm the menu groups first; the scope is chosen from the confirmed groups.` (workspace.mjs:217); `Set your name first: the scope records who chose it.` (:218); role `Choosing the renewal scope needs the role PM …` (:219); `No confirmed group "<id>".` (:222); `Choose at least one menu group to renew.` (:223).

### `/api/security` — `src/app/api/security/route.ts`
- **Class / Epic / contract**: MVP · JOB-003 · understand.json
- **Segment config**: `dynamic = 'force-dynamic'` (:6)
- **Methods**: GET (:8), POST (:15)

**GET**
- Guard: `checkRequest(req, false)` (:9), `requireWorkspace()` (:10).
- Calls: `readSecurity(ws)` lrep/lib/security.mjs:28; `securityProblems(ws)` security.mjs:198 (uses `codeHash` reviews.mjs:60, `leadState`, `loadJobs`).
- Files read: `docs/security/findings.json` (security.mjs:18, :29); jobs; analysis; new code files for hashing.
- Response 200 JSON: `{ findings: Finding[], audits: Audit[], leadDismissals: LeadDismissal[], problems: string[] }` (:11). Finding = `{id ('SEC-nnn'), group, severity, location, issue, evidence, fix, where ('legacy'|'new'), foundAt, run, status ('open'|'fixed'|'dismissed'), closedBy?, closedAt?, note?, lead?}` (security.mjs:21-24, :63-64).
- Errors: guard only.

**POST** (close a finding)
- Guard: `checkRequest(req, true)` (:16), `requireWorkspace()` (:17).
- Identity: `person(ws)` → 400 (:18).
- Input (body :19): `id` (string), `status` (`'fixed'` → fixed, anything else → `'dismissed'`), `note` (string, truncated 500) (:21).
- Calls: `closeFinding(ws, id, status, note, by)` security.mjs:86.
- Files written: `docs/security/findings.json` (full rewrite with `$comment`, security.mjs:34, :98); `.lrep/history.jsonl` `security-close` (:99).
- Response 200 JSON: same shape as GET (:22).
- Errors: **409** `{error}` for every thrown error (:23), texts: `Findings are closed by people, not agents.` (env `LREP_AGENT=1`, security.mjs:87); `Set your name first: closing a finding records who did it.` (:88); `status must be fixed or dismissed` (:89, unreachable from route); `Say where it is fixed (file:line, commit or REQ-ID) — at least 10 characters.` / `Say why it is dismissed — at least 10 characters.` (note < 10 chars after whitespace collapse, :91); role `Closing a security finding needs the role Security …` (only when a team roster exists, :92); `No finding <id>` (:95); `<id> is already <status> (by <closedBy>).` (:96).

### `/api/security/leads` — `src/app/api/security/leads/route.ts`
- **Class / Epic / contract**: MVP · JOB-003 · understand.json
- **Segment config**: `dynamic = 'force-dynamic'` (:6)
- **Methods**: GET (:9), POST (:17)

**GET**
- Guard: `checkRequest(req, false)` (:10), `requireWorkspace()` (:11).
- Input (query): `group` (string, default `''`; `_shared` = leads in files no group owns, security.mjs:109, :125) (:12).
- Calls: `leadState(ws, group)` security.mjs:149 → `groupLeads` (:120; uses `showRisks` from show.mjs; in-process cache keyed by `inventory.json` mtime, :111-124).
- Files read: `mapping/analysis/inventory.json` mtime, legacy files via showRisks, `docs/security/findings.json`.
- Response 200 JSON: `{ leads: Lead[] }` (:13); Lead = `{ id ('<rule>:<file>:<line>'), group, rule, severity, title, file, line, state: 'open'|'finding'|'dismissed', finding?, dismissal? }` (security.mjs:104-105, :141, :151-155). Unknown group / no analysis → `[]` (:121, :136).

**POST** (dismiss leads)
- Guard: `checkRequest(req, true)` (:18), `requireWorkspace()` (:19).
- Identity: `person(ws)` → 400 (:20).
- Input (body :21): `group` (string), `ids` (array → String, max 500), `note` (string, truncated 500) (:23-24).
- Calls: `dismissLeads(ws, group, ids, note, by)` security.mjs:171; then `leadState` (:25).
- Files written: `docs/security/findings.json` (`leadDismissals` appended `{lead, group, note, by, at}`, already-dismissed ids skipped, security.mjs:182-185); `.lrep/history.jsonl` `security-leads-dismissed` (:186).
- Response 200 JSON: `{ leads: Lead[] }` (:25).
- Errors: **409** `{error}` (:26): `Leads are dismissed by people, not agents: …` (LREP_AGENT=1, security.mjs:172); `Set your name first: dismissing a lead records who did it.` (:173); `Say why these leads are not holes in the new code — at least 10 characters.` (:175); role `Dismissing a security lead needs the role Security …` (team only, :176); `Not a lead of <group>: <≤3 ids>` / `No lead given.` (:179).

### `/api/protect` — `src/app/api/protect/route.ts`
- **Class / Epic / contract**: MVP · JOB-003 · understand.json
- **Segment config**: `dynamic = 'force-dynamic'` (:7)
- **Methods**: GET (:9), POST (:16)

**GET**
- Guard: `checkRequest(req, false)` (:10), `requireWorkspace()` (:11).
- Calls: `protectView(ws)` src/lib/server/protect.ts:5 → `readProtect` (sensitive.mjs:234), `outputFindings`, `protectProblems` (sensitive.mjs), `isEvolve(loadProject(ws))`.
- Files read: `.lrep/protect.json` (sensitive.mjs:28, :236; defaults `on: true`), `.lrep/project.json`, workspace work files scanned by `outputFindings` [open: outputFindings walk not traced; workFiles skip list sensitive.mjs:351-353].
- Response 200 JSON (protect.ts:8-13): `{ applies: boolean (not evolve), state: { on, builtAt, builtBy, files, copied, masked, byKind, left, leftFiles, hits (≤300), verify }, problems: string[], outputs: { blocking: {file,line,kind,cls}[] (cls≠'infra', ≤200), notes: number } }`. Findings are file:line:kind only (comment protect.ts:4).

**POST**
- Guard: `checkRequest(req, true)` (:17), `requireWorkspace()` (:18).
- Identity: `whoAmI(ws)` (:20) — not pre-checked; libs throw on `'unknown'`.
- Input (body :19): `action` ∈ `build` | `off` | `on`; `why` (string, used for `off`) (:22-24).
- Calls / effects:
  - `build` → `buildMaskedCopy(ws, by)` sensitive.mjs:287: reads every file of the original legacy, writes masked text copies to `.lrep/legacy-safe.tmp/`, re-scans, writes `README-LREP.txt`, deletes `.lrep/legacy-safe` and renames tmp to it (:291-322); writes `.lrep/protect.json` state (:323-328); history `legacy-protect` (:329). Long-running synchronous call (full legacy read).
  - `off` → `setProtection(ws, false, by, why)` sensitive.mjs:334: writes `.lrep/protect.json` `on:false` (:340); history `legacy-protect-setting` (:341).
  - `on` → `setProtection(ws, true, by, '')`.
- Response 200 JSON: `protectView(ws)` (same as GET) (:26).
- Errors: 400 `Unknown action.` (:25); 400 `{error}` for thrown errors (:27): `Set your name first: building the masked copy is recorded with who did it.` (sensitive.mjs:288); `No legacy folder to protect (evolve mode, or the legacy path does not exist).` (:290); `Set your name first.` (:335); `Say why agents may read the original legacy (who allowed it).` (:336); role `Letting agents read the original legacy needs the role Security …` (off + team, :338).
- Notes: `build` deletes/replaces a directory tree (rmSync recursive, sensitive.mjs:292, :321).

---

## JOB-001 overview

### `/api/start` — `src/app/api/start/route.ts`
- **Class / Epic / contract**: MVP · JOB-001 · overview.json
- **Segment config**: `dynamic = 'force-dynamic'` (:6)
- **Methods**: GET (:9), POST (:16)

**GET**
- Guard: `checkRequest(req, false)` (:10), `requireWorkspace()` (:11).
- Calls: `startView(ws)` lrep/lib/start.mjs:88 → `readAnswers` (:54), `suggestions` (:57-85; reads analysis, team, design, pieces, risks), `gatesOnce` (:38).
- Files read: `docs/planning/start.json` (start.mjs:34), `.lrep/project.json` (`gates`), analysis, team, design state, `docs/renewal/pieces.json`.
- Response 200 JSON: `{ once: boolean, rows: [{ n, id, q, decides, answer: {text,by,at}|null, suggestion: string|null }] (12), answered: number, total: 12 }` (start.mjs:18-31, :90-91).

**POST**
- Guard: `checkRequest(req, true)` (:17), `requireWorkspace()` (:18).
- Identity: `whoAmI(ws)` (:19), not pre-checked.
- Input (body :20): either `mode` (`'once'|'per-piece'`) (:22), or `answers` (object question-id → string) + `useSuggested` (boolean, `=== true`) (:23-25).
- Calls / effects:
  - `mode` present → `setGatesMode(ws, mode, by)` start.mjs:41: PM role; writes `.lrep/project.json` `gates` (only if changed, :45-48); history `gates-mode` (:49). Returns `startView` (:22).
  - else → `saveAnswers(ws, answers, by, {useSuggested})` start.mjs:105: text trimmed, `\r` removed, ≤4000 chars; empty text deletes the answer (:114-115); writes `docs/planning/start.json` `{ $comment, answers }` (:121) and regenerates `docs/planning/PROJECT-PROPOSAL.md` (:122, :128-132); history `start-answers` if changed (:123).
- Response 200 JSON: `startView` shape (:22, :25).
- Errors: 400 `{error}` (:26): `mode is once or per-piece` (start.mjs:42); `Set your name first.` (:43); role `Choosing how the renewal is gated needs the role PM …` (:44); `Set your name first: answers record who gave them.` (:106); `No question "<id>".` (:113).
- Notes: PROJECT-PROPOSAL.md fully rewritten on every answer save.

### `/api/next` — `src/app/api/next/route.ts`
- **Class / Epic / contract**: MVP · JOB-001 · overview.json
- **Segment config**: `dynamic = 'force-dynamic'` (:19)
- **Methods**: GET (:22), POST (:29)

**GET**
- Guard: `checkRequest(req, false)` (:23), `requireWorkspace()` (:24).
- Calls: `shownNextStep(ws, whoAmI(ws))` (:25) → src/lib/server/views.ts:5 → `remembered('next:<ws>:<by>', () => nextStep(ws, by))` src/lib/server/memo.ts:32 → `nextStep` lrep/lib/nextstep.mjs:194.
- Response 200 JSON: `{ piece: {id,title}|null, stages: [{key,title,done}], choices?: [{id,title}], next: { title, why, href, action: {kind, ...}, todo: string[] } }` (nextstep.mjs:196, :199, :212-227). Action kinds seen: `link`, `save-pieces`, `sign` (+`gate`,`roles`), `parity`, `agent` (+`prompt`), `gate` (nextstep.mjs:181-199, :237) [open: full action list across nextstep.mjs not enumerated].
- Notes (caching, memo.ts:1-13, :19-23): global in-process memo; value reused if same generation and < 120 s old; > 3 s old → returned and refreshed in background (400 ms after page, 50 ms between); invalidated by `workspaceChanged()` (memo.ts:29) [open: which guard/route calls workspaceChanged — §guard]; disabled with `LREP_MEMO=0` or under VITEST (:26).

**POST** (do the next step)
- Guard: `checkRequest(req, true)` (:30), `requireWorkspace()` (:31).
- Identity: `whoAmI`; `'unknown'` → 400 `Set your name in Settings first: every step records who did it.` (:32-33).
- Input (body :34): `kind` (switch) plus per-kind fields:

| kind | fields | call (route line → definition) | effects |
|---|---|---|---|
| `sign` | `gate` (`G1`/`G2` only), `hash?` string | `signGateAsAll(ws, gate, by, '', {hash})` (:37) → signoff.mjs:409 → `signGate` :381 | writes `docs/gates/approvals.json` (signoff.mjs:36, :398), kept content under `.lrep/signed/` (signed.mjs:13), history `gate-sign`; G2 may rewrite design docs (:386) and `.lrep/project.json` stack (:421-427) |
| `fill-drafts` | — | `fillDrafts(ws, by)` (:38) → designdrafts.mjs:163 | rewrites design docs sections [open: exact files `designPaths`] |
| `save-pieces` | — | `savePieces(ws, proposePieces(ws), by)` (:39) → pieces.mjs:80, :67 | writes `docs/renewal/pieces.json` (pieces.mjs:24); creates foundation Epic (comment :77) [open: rest of savePieces after :109] |
| `status` | `job`, `status` | `setJobStatus(ws, job, status, by)` (:40) → workspace.mjs:700; then `writeMenuManifest` pieces.mjs:247 if plan exists | rewrites Epic frontmatter `status/status_by/status_at` (workspace.mjs:713-716); history `job-status`; may run `git rev-parse/status` (workspace.mjs:672-677); writes `docs/design/menu.json` if changed (pieces.mjs:248-252) |
| `accept-review` | `review` (`'spec'` else code), `target`, `verdict` (`'changes-requested'` else accepted), `note` | `recordReview` (:41) → reviews.mjs:117 | appends `.lrep/reviews.jsonl` (reviews.mjs:23, :144-146); `.lrep/signed/` content; history `review` |
| `accept-contract` | `group` | `reviewContract(ws, group, by)` (:42) → contract.mjs:312 | Architect role; updates contract state / version [open: writes after contract.mjs:339] |
| `accept-screens` | `group` | `screensOverview` (:44) → screens.mjs:537; `acceptScreen` per draft/changed screen (:46) → screens.mjs:513 | [open: acceptance record file] |
| `compare` | `paths` (array → String, ≤40) | `compareScreen(ws, p, {by})` (:54) → screencompare.mjs:567 (async, launches a browser, :576) | screenshots under shot files (:578-579) [open: browser tool and paths] |
| `gate` | — | `startCommandRun(ws, 'gate')` (:60) → src/lib/server/runs.ts:436 | **spawns** `node <app lrep bin> gate --ws <ws>` (runs.ts:452); writes `.lrep/runs/cmd-*.json` + `.jsonl` (runs.ts:103-105, :449-450) |
| `pick` | `piece` | `startPiece(ws, piece, by)` (:61) → pieces.mjs:356 | rewrites `docs/renewal/pieces.json` order (:367-372), history `piece-started`, `docs/design/menu.json` |
| `parity` | — | `freshBackend(ws, readParity(ws).config.newBase)` (:62) → appserver.ts:137 (may SIGTERM and restart backend, polls `fetch(base)` up to 90×, :142-146); `runParity(ws,{by})` → parity.mjs:367 | [open: parity result files] |
| `accept-piece` | `piece`, `note` | `acceptPiece(ws, piece, by, note)` (:64) → pieces.mjs:291 | writes `docs/renewal/pieces.json` accepted[] (:299-301), history, `docs/design/menu.json`, `commitPiece` → git branch + commit (:307) [open: commitPiece git commands] |

- Response 200 JSON:
  - default after switch: `nextStep(ws, by)` (:70) — note **not** the memoized view.
  - `compare` with failures: `{ ...nextStep, compared: string[] }` each `"<path>: <n> difference(s)[ — <detail>]"` or `"<path>: <error>"` (:51-57).
  - `gate`: `{ ...nextStep, run: <run id> }` (:60).
  - `parity`: `{ ...nextStep, done: '[The new back-end was started again on the current code. ]Parity: <passed> passed, <failed> differ, <errors> could not run, <unverified> not set up, <excluded> excluded.' }` (:62).
  - `accept-piece`: `{ ...nextStep, done: '<id> accepted. It is kept on the branch <branch> (commit <7 chars>, <n> file(s) changed): push it or open a pull request from it. Your current branch is unchanged.' }` or `'<id> accepted.[ Not committed: <skipped>.]'` (:63-66).
- Errors:
  - 400 `Set your name in Settings first: every step records who did it.` (:33).
  - 400 `unknown step` — unrecognised `kind` (:68).
  - 400 `gate must be G1 or G2` (:37); 400 `No such menu group.` (accept-screens, :45).
  - **409** when thrown error is `ConflictError` (workspace.mjs:669), else 400, `{error: message}` (:71). ConflictError sources here: signGate hash mismatch `The documents of <gate> changed since you opened the page. Reload and look at what changed before signing.` (signoff.mjs:391); setJobStatus `from` mismatch (not reachable: route passes no `from`, :40). `RunConflictError` (`lrep gate is already running.`, runs.ts:440) is not a ConflictError → 400.
  - Lib messages (400) include: `Unknown gate <g>.`, `Set your name first: a signature records who signed.`, `<gate> still needs <roles>; <by> holds none of these roles.` / `<gate> is already signed.` (signoff.mjs:410-414), `<gate> is not ready to sign:\n- …` (:393), `Every piece is accepted: there is no piece to sign G1 or G2 for.` (:390); `status must be one of …`, `No job <id>`, scope/W2/W3/W5/W6 messages (workspace.mjs:687-707); `Not ready to accept:\n- …`, `Say what has to change.` etc. (reviews.mjs:119-136); `Draft the contract first.`, `Not traceable yet:…`, `The contract has no endpoints yet; there is nothing to review.` (contract.mjs:315-322); piece errors (pieces.mjs:81-109, :292-298, :357-366); `There is no design for this screen yet.` etc. (screens.mjs:514-525); compare messages (screencompare.mjs:569-574) are collected into `compared`, not thrown.
- Notes: long-running synchronous/async work inside one request (compare: browser per path, up to 40; parity: backend restart + HTTP polling up to ~90 s + test run); side effects across many files; `gate` returns immediately while child process continues.

### `/api/activity` — `src/app/api/activity/route.ts`
- **Class / Epic / contract**: MVP · JOB-001 · overview.json
- **Segment config**: `dynamic = 'force-dynamic'` (:7)
- **Methods**: GET (:10)

**GET**
- Guard: `checkRequest(req, false)` (:11), `requireWorkspace()` (:12).
- Calls: `liveWork(ws)` src/lib/server/activity.ts:43; `activeLimit(listRunMetas(ws))` src/lib/server/limits.ts:55, src/lib/server/runs.ts:130.
- Files read: `.lrep/runs/{run,cmd,cli}-*.json` (not `.snap.json`) (runs.ts:103, :131-137); `.lrep/runs/screen-queue.json` (src/lib/server/screens.ts:14-15); `.lrep/run-log.jsonl` (lrep/lib/runlog.mjs:8, :63-64; edit runs running < STALE_MS); analysis; jobs. Hostname via `os.hostname()` (activity.ts:43).
- Response 200 JSON: `{ items: LiveItem[], limit: UsageLimit|null, at: ISO string }` (:13). LiveItem = `{ runId, kind: 'agent'|'command'|'queued'|'teammate', doing, target, group, job, screen, mode, by, startedAt, continues, machine }` (activity.ts:18-36). UsageLimit = `{ message, kind: 'session'|'weekly'|'usage'|'credit'|'rate'|'model', resetsAt, resetsText, at, runId?, model? }` (limits.ts:10); active if latest ended agent run has a limit not yet reset (no reset time → 1 h), cleared by a later succeeded run (limits.ts:55-65).
- Errors: guard only.
- Notes: polled by the top bar (comment :9). `doing` derived from prompt regex table (activity.ts:8-16).

### `/api/changes` — `src/app/api/changes/route.ts`
- **Class / Epic / contract**: MVP · JOB-001 · overview.json
- **Segment config**: `dynamic = 'force-dynamic'` (:7)
- **Methods**: GET (:10)

**GET**
- Guard: `checkRequest(req, false)` (:11), `requireWorkspace()` (:12).
- Input (query): `kind` ∈ `gate|spec|code|contract`; `target` (string); `role` (string, for gate) (:14).
- Calls (:16-19):
  - `kind=gate` and `target` matches `^G[123]$` → `gateChanges(ws, target, role)` lrep/lib/signoff.mjs:374 (latest signature of that gate+role [+piece], then `changedSince` against `gateArtifacts`).
  - `kind=spec|code` and target → `reviewChanges(ws, kind, target)` lrep/lib/reviews.mjs:85 (latest accepted review).
  - `kind=contract` and target → `contractChanges(ws, target)` lrep/lib/contract.mjs:276.
- Files read: `docs/gates/approvals.json`, `.lrep/reviews.jsonl`, `.lrep/signed/` kept content, gate artifacts / Epic files / code files / `contracts/<group>.openapi.json` (contract.mjs:18, :284).
- Response 200 JSON: `{ changes: <per-file diff> | null }` (:21); `null` when no signature/acceptance or no kept content (signoff.mjs:371, reviews.mjs:84, contract.mjs:275) [open: `changedSince` diff shape].
- Errors: 400 `kind must be gate, spec, code or contract, with a target` (:20); 400 `{error}` for thrown errors (:22).

### `/api/my-work` — `src/app/api/my-work/route.ts`
- **Class / Epic / contract**: MVP · JOB-001 · overview.json
- **Segment config**: `dynamic = 'force-dynamic'` (:5)
- **Methods**: GET (:7)

**GET**
- Guard: `checkRequest(req, false)` (:8), `requireWorkspace()` (:9).
- Calls: `myWorkNow(ws)` src/lib/server/team.ts:47 → `whoAmI`, `listRunMetas` (runs.ts:130), `runCopy` (lrep/lib/worktree.mjs), `myWork(ws, me)` lrep/lib/mywork.mjs:20 (returns `[]` when name empty/unknown, :21-22).
- Files read: `.lrep/runs/*.json`; run copies; whatever `myWork` reads (team, jobs, decisions, reviews) [open: mywork.mjs body not traced].
- Response 200 JSON: `{ items: [...] }` (:10). Run items: `{ kind: 'run-review', id, title: '<step|agent run>[ · <target>]', what: '<n> changed file(s) did not come back from the run's copy: resolve them on the run page', href: '/runs/<id>', agent: null }` (team.ts:50-51), followed by `myWork` items [open: item shape].
- Errors: guard only.

---

## Counts
- Route files: 15 (JOB-003: 10, JOB-001: 5).
- Operations: JOB-003 understand = 14; JOB-001 overview = 7; total 21.
  - JOB-003: legacy/asset GET, legacy/file GET, legacy/render GET, legacy/screen GET, legacy/search GET, groups/confirm POST, scope GET+POST, security GET+POST, security/leads GET+POST, protect GET+POST → 9 GET + 5 POST = 14.
  - JOB-001: start GET+POST, next GET+POST, activity GET, changes GET, my-work GET → 5 GET + 2 POST = 7.
