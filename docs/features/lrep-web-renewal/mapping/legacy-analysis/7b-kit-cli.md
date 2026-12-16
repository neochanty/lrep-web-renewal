> Part of [legacy-analysis.md](../legacy-analysis.md) — §7 B kit hooks, agents, skills and the lrep CLI
> Baseline: Worklyn reference `lrep-web` (commit `5e92767`), SHA-256 `64e9c36b31844f5e7b7fc6ec41bc0cdba0fd9f7a92754c4134920e525242d3c8` (CR-001). Cite `file:line` only; no flagged value (S1 exception AMB-009).
---

## B. kit hooks and the lrep CLI

### B.1 `kit/claude/settings.json`

#### Hook registrations

| # | Event | Matcher | Command | Timeout (s) | Evidence |
|---|---|---|---|---|---|
| 1 | `SessionStart` | (none) | `node "${CLAUDE_PROJECT_DIR}/.claude/hooks/session-context.mjs"` | 20 | kit/claude/settings.json:97-103 |
| 2 | `PreToolUse` | `Bash\|Edit\|Write\|MultiEdit\|NotebookEdit\|Read\|Grep\|Glob\|WebFetch\|WebSearch` | `node "${CLAUDE_PROJECT_DIR}/.claude/hooks/guard.mjs"` | 10 | kit/claude/settings.json:108-115 |
| 3 | `UserPromptSubmit` | (none) | `node "${CLAUDE_PROJECT_DIR}/.claude/hooks/ledger.mjs"` | 10 | kit/claude/settings.json:120-126 |
| 4 | `PostToolUse` | `*` | `node "${CLAUDE_PROJECT_DIR}/.claude/hooks/ledger.mjs"` | 10 | kit/claude/settings.json:131-138 |
| 5 | `Stop` | (none) | `node "${CLAUDE_PROJECT_DIR}/.claude/hooks/ledger.mjs"` | 10 | kit/claude/settings.json:143-149 |
| 6 | `SubagentStop` | (none) | `node "${CLAUDE_PROJECT_DIR}/.claude/hooks/ledger.mjs"` | 10 | kit/claude/settings.json:154-160 |
| 7 | `SessionEnd` | (none) | `node "${CLAUDE_PROJECT_DIR}/.claude/hooks/ledger.mjs"` | 10 | kit/claude/settings.json:165-171 |

`scope.mjs` is **not** registered in settings.json. It is registered per agent in agent frontmatter as a `PreToolUse` hook with matcher `Bash|Edit|Write|MultiEdit|NotebookEdit` and a mode argument:

| Agent file | Scope mode | Evidence |
|---|---|---|
| kit/claude/agents/contract-writer.md | `contracts-only` | kit/claude/agents/contract-writer.md:6-11 |
| kit/claude/agents/decision-advisor.md | `readonly` | kit/claude/agents/decision-advisor.md:7-12 |
| kit/claude/agents/legacy-analyst.md | `readonly` | kit/claude/agents/legacy-analyst.md:7-12 |
| kit/claude/agents/parity-tester.md | `parity-only` | kit/claude/agents/parity-tester.md:7-12 |
| kit/claude/agents/reviewer.md | `readonly` | kit/claude/agents/reviewer.md:7-12 |
| kit/claude/agents/screen-designer.md | `screens-only` | kit/claude/agents/screen-designer.md:6-11 |
| kit/claude/agents/security-auditor.md | `audit` | kit/claude/agents/security-auditor.md:7-12 |
| kit/claude/agents/spec-writer.md | `docs-only` | kit/claude/agents/spec-writer.md:6-11 |
| kit/evolve/agents/code-analyst.md | `readonly` | kit/evolve/agents/code-analyst.md:6-11 |
| kit/evolve/agents/reviewer.md | `readonly` | kit/evolve/agents/reviewer.md:6-11 |
| kit/evolve/agents/security-auditor.md | `audit` | kit/evolve/agents/security-auditor.md:6-11 |
| kit/evolve/agents/spec-writer.md | `docs-only` | kit/evolve/agents/spec-writer.md:5-10 |

No scope hook in kit/claude/agents/implementer.md, kit/claude/agents/test-engineer.md, kit/evolve/agents/implementer.md or kit/evolve/agents/test-engineer.md (Grep `scope\.mjs` across `kit/**/*.md`). The `style-only` mode exists in the rules (kit/claude/hooks/_scope-rules.mjs:8, :20) but no kit agent declares it; the dashboard can still pass it via `LREP_AGENT_SCOPE` (`src/lib/server/runs.ts:360,430`).

#### `permissions` block (kit/claude/settings.json:2-92)

- `allow` (kit/claude/settings.json:3-75):
  - `./.lrep/lrep` forms: `analyze`, `show *`, `epics`, `design`, `design *`, `gates`, `harness`, `build`, `build *`, `app-check *`, `parity`, `parity *`, `contract`, `contract *`, `status`, `status *`, `check`, `check *`, `gate *`, `job status *`, `job new *`, `decision new *`, `scope`, `scope *`, `pieces`, `pieces *`, `start`, `spend`, `spend *`, `security`, `security leads *`, `security finding *`, `security audited *`, `schedule`, `schedule *`, `team`, `mywork`, `mywork *`, `coverage`, `coverage *`, `screens`, `screens *`, `screen *`, `sensitive check`, `sensitive check *` (kit/claude/settings.json:4-21, :34-58, :64-65).
  - git read commands: `git status|diff|log|show *` (:22-25).
  - npm/npx: `npm run lint *`, `npm run test *`, `npm test`, `npm test *`, `npm audit`, `npm audit *`, `npx vitest *`, `npx tsc *` (:26-33), and `npm install`, `npm install *`, `npm ci`, `npm run *` (:71-74).
  - search: `ls`, `ls *`, `grep *`, `rg *`, `find *` (:59-63).
  - Java/Node: `java -version`, `mvn -v`, `node --version`, `mvn *`, `./mvnw *` (:66-70).
- `deny` (kit/claude/settings.json:76-91):
  - `npm audit fix --force*` and `npm audit * --force*` (:77-78).
  - `Read` of `./.env`, `./.env.*`, `./**/.env`, `./**/.env.*`, `./**/*.pem`, `./**/*.key` (:79-84).
  - `git push *` (:85) and `sudo *` (:86).
  - `WebFetch` and `WebSearch` (:87-88).
  - `Edit` and `Write` of `./.lrep/legacy-safe/**` (:89-90).

#### `env` block

- `LREP_AGENT: "1"` (kit/claude/settings.json:93-95).

### B.2 Hook scripts (`kit/claude/hooks/*.mjs`)

All hooks exit **0**; blocking is done with a JSON `permissionDecision: "deny"` on stdout, never exit code 2. Errors fail open and are logged.

#### `_common.mjs` — shared helpers, not a hook

- `readInput()` reads all stdin and `JSON.parse`s it; empty → `{}` (kit/claude/hooks/_common.mjs:5-9).
- `real(p)` resolves a symlink-free absolute path, also for files not yet existing (kit/claude/hooks/_common.mjs:16-26).
- `projectDir(input)`: env `CLAUDE_PROJECT_DIR`, then stdin `cwd`, then `process.cwd()` (kit/claude/hooks/_common.mjs:28-30).
- `loadProject(ws)` reads `.lrep/project.json` or returns null (kit/claude/hooks/_common.mjs:32-36).
- `inside(dir, p)` (:39-42), `abs(ws, p)` (:44-46) path helpers.
- `logError(ws, where, err)` appends to `.lrep/runs/hook-errors.log` (kit/claude/hooks/_common.mjs:48-54).

#### `_scope-rules.mjs` — pure scope rules (imported by guard.mjs and scope.mjs)

- Modes: `readonly`, `audit`, `docs-only`, `contracts-only`, `parity-only`, `screens-only`, `style-only` (kit/claude/hooks/_scope-rules.mjs:2-8, :20).
- `scopeFor(ws, input)` (:26-36): env `LREP_AGENT_SCOPE` if a valid mode; else stdin `agent_type` → `.claude/agents/<agent_type>.md` → `scope.mjs <mode>` text in that file.
- `splitCommand` splits on unquoted `&&`, `||`, `;`, `|`, newlines (:44-53).
- `checkScope(mode, tool, ti, ws)` reads `tool_input.command`, `file_path`, `notebook_path`, `edits[].file_path`.
- Bash, in order:
  - `>` redirection to a file → `Output redirection to files is not allowed for this agent.` (:59-60).
  - `$(`, backtick or `<(` outside single quotes → `Command or process substitution is not allowed for this agent.` (:62-63).
  - A workspace-absolute lrep path is first rewritten to `./.lrep/lrep` (:66).
  - Each part must match `INSPECT` (:13) or the mode's own lrep pattern (:15-19, :67-72); else `This agent may only run inspection commands (git diff/log/show/status, grep, find, ls, lrep status/check/show/build/coverage/pieces/scope/screens/security leads, and its own lrep commands). Blocked: <part>` (:73).
- Edit / Write / MultiEdit / NotebookEdit:
  - `readonly`, `parity-only`, `audit` → `This agent is read-only. Report findings instead of editing.` (:78).
  - env `LREP_WRITE_ONLY` (newline-separated allow list) → `This run may only write … (attempted: …). Other files may be changed by another run at the same time.` (:81-84).
  - `contracts-only`: only `contracts/<group>.openapi.json` (:85).
  - `style-only`: only `docs/design/screens/_base.css` and `_samples/{public,system,common,popup,general,list}.html` (:86).
  - `screens-only`: only `docs/design/screens/<group>/<screen>.html` (:87).
  - `docs-only`: only under `docs/renewal/` → `This agent may only write under docs/renewal/ (attempted: …).` (:88).

#### `guard.mjs` — global `PreToolUse` guard

- **Input (stdin JSON):** `tool_name`, `tool_input` (`command`, `file_path`, `notebook_path`, `path`, `edits`, `content`, `new_string`, `file_text`, `new_source`), `session_id`, `cwd`, `agent_type` (via scopeFor) (kit/claude/hooks/guard.mjs:206-212, :276, :287-297).
- **Env read:** `CLAUDE_PROJECT_DIR` (:294; _common.mjs:29), `LREP_RUN_ID` (:276, :303, :318), `LREP_AGENT_SCOPE` and `LREP_WRITE_ONLY` (through _scope-rules).
- **Files read:** `.lrep/project.json` (`legacy`, `mode`; legacy rules off when `mode === 'evolve'`) (:292-295); `.lrep/protect.json` (`on`, default on) (:43-45); `.lrep/runs/edit-<runId>.lock` (:239-245); `.lrep/runs/<run>.json` (:232).
- **Decision mechanism:** `deny()` appends `{t, session, runId, tool, input, reason}` to `.lrep/runs/blocked.jsonl` (:272-277), prints `{"hookSpecificOutput":{"hookEventName":"PreToolUse","permissionDecision":"deny","permissionDecisionReason":"[lrep guard] <reason>"}}` and exits 0 (:278-279). Errors: logged to `.lrep/runs/hook-errors.log`, exit 0 (fail open) (:335-339).
- **Order of checks in `main()`:**
  1. Bash with `LREP_RUN_ID` set → `steerBash` (:303; messages :251-270), e.g. `Run it without "cd …": commands already run in the workspace. …` (:257); `Chained commands ("cd <dir> && …") wait for a person's approval and stop the run. …` (:258); `Use the relative form, which is approved: ./.lrep/lrep…` (:260); `Run ./.lrep/lrep commands on their own, without pipes or chains …` (:261); `Run ./.lrep/lrep commands without redirecting their output to a file …` (:262); `Write the file with the Write tool: …` for `mkdir` (:263); `Change files with the Edit or Write tool …` for `sed -i` / inline scripts (:264); `Run the search on its own, without pipes, chains or redirects …` (:266); `Use grep -E or grep -F (approved): …` (:267); `Read files with the Read tool …` for cat/head/tail/less/more/wc/awk/`sed -n` (:268).
  2. Scope check; refusal text `(<scope> agent) <reason>` (:304-307).
  3. Bash → `checkBash` (:91-145):
     - recursive force delete → `Recursive force delete is blocked. Use the build tool clean target (./mvnw clean, rm of a single file), or ask the developer.` (:94)
     - `git push` → `Pushing is a human step in this team. Stop after committing locally and report what is ready.` (:95)
     - `git reset --hard`, `clean -f`, `checkout -- .`, `restore --source` → `This git command discards work. Use git stash or ask the developer.` (:96)
     - `--no-verify` → `Skipping git hooks (--no-verify) bypasses the quality gate.` (:97)
     - curl/wget piped into a shell → `Piping downloaded scripts into a shell is blocked.` (:98)
     - `sudo is not allowed for agents.` (:99); `chmod 777 is not allowed.` (:100)
     - npm/yarn/pnpm publish, mvn deploy, docker push, kubectl apply/delete/rollout, helm install/upgrade/uninstall → `Publishing and deploying are human steps. Prepare the change and report.` (:101)
     - destructive SQL via mysql/psql/sqlplus/sqlcmd/mariadb → `Destructive SQL against a database is blocked. Write a Flyway migration and tests instead.` (:102)
     - `lrep decision resolve|defer` → `Owner decisions are resolved by people. Leave the decision open and report what is needed.` (:103)
     - `lrep security close|dismiss` → `Security findings are closed, and leads dismissed, by people (Risks & Security page, Epic page). Report what you found or fixed.` (:104)
     - setting/unsetting/`env -u` of `LREP_*` → `LREP_* settings are set by LREP for the run; agents cannot change them.` (:106)
     - any mention of `.lrep/runs` → `The run records in .lrep/runs/ are kept by LREP (snapshots, transcripts); agents do not read or change them.` (:108)
     - reading secret files with cat/grep etc. → `Reading secret files is blocked.` (:109); `printenv`/`env` dump → `Dumping the environment can expose secrets.` (:110)
     - search commands (`checkSearch`, :55-88): must stay inside the workspace; no `.lrep/runs` or secret files; `find may only list files for an agent (no -delete, -exec, -fprint…). …` (:60)
     - writes to people-owned files in `PEOPLE_FILES` (:116) → `That file records what people decided or what LREP measured (scope, signatures, release, plan, history, contract reviews, screen acceptances, gate config). Agents cannot change it; report what is needed.` (:117-121)
     - network (`checkNetwork`, :22-40): curl/wget/http/xh/aria2c to non-localhost → `<tool> may only reach this machine (localhost) from an agent: data must not leave it. Ask a person to fetch what you need.` (:27); upload flags → `Uploading files with curl is blocked for agents.` (:28); nc/ssh/scp/ftp/mail etc. (:31); git clone/fetch/pull/remote add (:32); inline-script network calls (:33); `Invoke-WebRequest` (:34); `/dev/tcp` (:35); dig/nslookup (:36)
     - write to `.lrep/legacy-safe` → `The masked copy of the legacy (.lrep/legacy-safe/) is built by LREP; agents only read it.` (:125-128)
     - data protection on and the original legacy named → `Data protection: agents read the legacy only through its masked copy (.lrep/legacy-safe/, …). Use that path, or ./.lrep/lrep show.` (:129-133)
     - a write that touches the legacy → `The legacy source (<rel>) is read-only evidence. Read it; write findings to docs/renewal/ and new code to backend/ or frontend/.` (:134-143)
     - `lrep security finding|audited` outside `audit` scope → `Only the security-auditor records security findings and audits (run /security-audit <group>). Report what you found instead.` (:312)
  4. Edit / Write / MultiEdit / NotebookEdit → `checkPath` (:148-194), one message each for: legacy path (:151); secret file (:152); `.lrep/runs/` (:153); `.lrep/legacy-safe` (:154); `.lrep/protect.json` (:155); generated `.lrep/(analysis|gates|runs|tool)/` (:156); `.lrep/identity.json` (:157); `docs/security/findings.json` (:158); `.lrep/signed/` (:159); `.lrep/team.json`, `.lrep/run-log.jsonl` (:160); `.lrep/models.json` (:161); `.lrep/reviews.jsonl` (:162); `.lrep/history.jsonl` (:163); `docs/plan/plan.lrep.json` (:164); `menu-groups.confirmed.json` (:165); `docs/renewal/pieces.json` (:166); `renewal-scope.json` (:167); measured `mapping/analysis/*` (:168); `.claude/hooks/`, `.claude/settings(.local).json`, `.lrep/gates.json` → `Guardrail and gate config (<rel>) is changed by people in a reviewed PR, not by agents.` (:169); `screens.lrep.json` (:170); `docs/gates/release.json` (:171); `docs/gates/approvals.json` (:172); `design.lrep.json`, `contracts/*.lrep.json` (:173); `docs/design/menu-links.json` (:174); `.lrep/screen-compare/` (:175); `parity/` (:176); measured block of design docs (:177-180); DEC frontmatter fields / answered decisions (:181-186); JOB `status|group|source` or measured block → `Job status moves only through \`./.lrep/lrep job status <JOB-id> <status>\`, …` (:187-192). Then, with `LREP_RUN_ID`, `claimFile` (:318-319, :219-236) writes `.lrep/runs/claims/<sha1(rel)>.json` and appends `.lrep/runs/claims.jsonl`; a live claim by another run → `<rel> is being changed by another agent run right now (<run>…). Two runs never change one file at once. …` (:233).
  5. Read / Grep / Glob (:321-331): secret file → `Secret files are off limits (<rel>).` (:325); `.lrep/runs` (:326); `checkRead` data-protection refusals (:197-204); Grep/Glob with no path while the legacy is inside the workspace (:329-330).
  6. WebFetch / WebSearch: always → `Web tools are off for agents: data from this workspace must not leave the machine, and pages can carry instructions. Ask a person for what you need.` (:332-333).
- **Files written:** `.lrep/runs/blocked.jsonl` (:276); `.lrep/runs/claims/*.json`, `.lrep/runs/claims.jsonl` (:223-235); `.lrep/runs/hook-errors.log` (_common.mjs:52).

#### `ledger.mjs` — activity ledger for terminal (CLI) sessions

- Registered for `UserPromptSubmit`, `PostToolUse`, `Stop`, `SubagentStop`, `SessionEnd` (kit/claude/settings.json:120-171).
- Exits 0 immediately when env `LREP_RUN_ID` is set (console runs record their own stream) (kit/claude/hooks/ledger.mjs:3, :10), or when `.lrep/project.json` is missing (:15).
- Stdin fields (:18-50): `session_id`, `agent_type`, `permission_mode`, `hook_event_name`; `prompt` (truncated 2000); `tool_name`, `tool_input` (`command` truncated 500, `file_path`, `path`, `pattern`, `notebook_path`); `last_assistant_message` (truncated 2000).
- Writes: appends one event line to `.lrep/runs/cli-<session_id[0..36]>.jsonl`; atomically rewrites summary `.lrep/runs/cli-<session>.json` (tmp + rename) with `id`, `source:'cli'`, `agent`, `mode`, `prompt`, `status`, `startedAt`, `endedAt`, per-tool counts, `filesChanged`, `blocked`, `costUsd`, `lastAt` (:16-24, :51-55). `Stop` → `idle` + `endedAt`; `SessionEnd` → `ended` (:44-50).
- No deny; always exit 0; errors to `hook-errors.log` (:56-57).

#### `scope.mjs` — per-agent scope hook

- Mode from `argv[2]`; unknown/missing → `readonly` (kit/claude/hooks/scope.mjs:7).
- Stdin: `tool_name`, `tool_input`, `cwd` (via projectDir) (:9-12).
- Refusal: `{"hookSpecificOutput":{"hookEventName":"PreToolUse","permissionDecision":"deny","permissionDecisionReason":"[lrep scope:<mode>] <reason>"}}` (:13-15). Always exit 0; errors logged under `scope` (:16-17). Writes nothing else.

#### `session-context.mjs` — `SessionStart` context

- Stdin optional; only `cwd` (via projectDir) (kit/claude/hooks/session-context.mjs:10-12). Silent exit 0 unless `.lrep/tool/lib/workspace.mjs` exists in the workspace (:13-14); imports `computeState` from it (:16-17).
- Prints to stdout (added to Claude's context): project name and active phase of 10 (:19-20); per-phase status (:21); evolve note or "No legacy analysis yet" hint (:22-23); next step (:24); renewal scope (:25-26); blocking owner decisions (:27-30); jobs with status (:31-32); latest gate (:33); invalid docs (:34).
- No deny; always exit 0; errors logged under `session-context` (:36-37).

### B.3 Agents and skills (frontmatter)

Agents (`kit/claude/agents/`, 10 files):
- `contract-writer` — completes one group's `contracts/<group>.openapi.json` with cited `x-lrep-source`; writes only the contract (kit/claude/agents/contract-writer.md:2-4).
- `decision-advisor` — explains an owner decision; read-only, never decides (kit/claude/agents/decision-advisor.md:2-5).
- `implementer` — builds one menu group (Epic) test-first against contract and REQ-IDs, then runs the gate (kit/claude/agents/implementer.md:2-4).
- `legacy-analyst` — explains legacy screens, routes, rules, SQL, tables with file:line; read-only (kit/claude/agents/legacy-analyst.md:2-5).
- `parity-tester` — makes a group's parity cases runnable, runs parity, explains differences; read-only (kit/claude/agents/parity-tester.md:2-5).
- `reviewer` — reviews a diff against Epic, contract, legacy evidence and security; read-only (kit/claude/agents/reviewer.md:2-5).
- `screen-designer` — draws/changes one screen's HTML mockup in `docs/design/screens/`; never accepts it (kit/claude/agents/screen-designer.md:2-4).
- `security-auditor` — audits legacy and new code, confirms or dismisses leads; read-only (kit/claude/agents/security-auditor.md:2-5).
- `spec-writer` — moves an Epic JOB from discovered to specified; writes only under `docs/renewal/` (kit/claude/agents/spec-writer.md:2-4).
- `test-engineer` — writes/fixes tests per REQ-ID, API and E2E; diagnoses gate failures (kit/claude/agents/test-engineer.md:2-4).

Skills (`kit/claude/skills/*/SKILL.md`, 21 files):
- `contract` — draft/complete one group's API contract after G1 (kit/claude/skills/contract/SKILL.md:2-4).
- `decision-brief` — explain one DEC-xxx to its owner (kit/claude/skills/decision-brief/SKILL.md:2-4).
- `design-plan` — prepare G2 design from measured facts, leaving choices to people (kit/claude/skills/design-plan/SKILL.md:2-3).
- `gate` — run the quality gate and diagnose failures (kit/claude/skills/gate/SKILL.md:2-4).
- `implement-job` — build one Epic in the ADR-001 stack, move it to implemented (kit/claude/skills/implement-job/SKILL.md:2-4).
- `job-spec` — specify one Epic, move it to specified (kit/claude/skills/job-spec/SKILL.md:2-4).
- `legacy-jex` — background on reading JEX legacy; `user-invocable: false` (kit/claude/skills/legacy-jex/SKILL.md:2-4).
- `legacy-js` — background on React SPA / Node / Drizzle legacy; `user-invocable: false` (kit/claude/skills/legacy-js/SKILL.md:2-4).
- `legacy-spring` — background on Spring MVC / JSP / iBatis-MyBatis legacy; `user-invocable: false` (kit/claude/skills/legacy-spring/SKILL.md:2-4).
- `next` — do the next agent-doable step (kit/claude/skills/next/SKILL.md:2-3).
- `parity` — run parity for one built group (kit/claude/skills/parity/SKILL.md:2-4).
- `raise-decision` — record an unclear rule as an owner decision (kit/claude/skills/raise-decision/SKILL.md:2-4).
- `renewal-rules` — evidence rules for every agent; `user-invocable: false` (kit/claude/skills/renewal-rules/SKILL.md:2-4).
- `review-change` — review one group's new code, save under `docs/renewal/reviews/` (kit/claude/skills/review-change/SKILL.md:2-4).
- `screen-design` — draw/change screen mockups (kit/claude/skills/screen-design/SKILL.md:2-4).
- `security-audit` — audit one group and record findings (kit/claude/skills/security-audit/SKILL.md:2-4).
- `ship-check` — release readiness report; `disable-model-invocation: true` (kit/claude/skills/ship-check/SKILL.md:2-4).
- `style-design` — redesign `_base.css` and the six samples (kit/claude/skills/style-design/SKILL.md:2-4).
- `target-stack` — conventions and scaffolding for the ADR-001 stack; `user-invocable: false` (kit/claude/skills/target-stack/SKILL.md:2-4).
- `trace-legacy` — trace screen to SQL with file:line; `context: fork`, `agent: legacy-analyst` (kit/claude/skills/trace-legacy/SKILL.md:2-6).
- `write-tests` — write one group's missing tests (kit/claude/skills/write-tests/SKILL.md:2-4).

Count mismatch in docs: README.md:10 says "8 agents, 16 skills", HANDOFF.md:23 says "9 agents, 19 skills"; the snapshot holds 10 agents and 21 skills under `kit/claude/`.

### B.4 `kit/evolve/**` and `kit/templates/**`

`kit/evolve/` (installed in evolve mode):
- `agents/code-analyst.md` — explains the current codebase with file:line; `readonly` scope (kit/evolve/agents/code-analyst.md:2-11).
- `agents/implementer.md` — implements a specified job test-first and runs the gate (kit/evolve/agents/implementer.md:2-4).
- `agents/reviewer.md` — reviews a diff against the job spec; `readonly` scope (kit/evolve/agents/reviewer.md:2-11).
- `agents/security-auditor.md` — security audit; `audit` scope (kit/evolve/agents/security-auditor.md:2-11).
- `agents/spec-writer.md` — turns a job into a spec in `docs/renewal/jobs`; `docs-only` scope (kit/evolve/agents/spec-writer.md:2-10).
- `agents/test-engineer.md` — writes and fixes tests (kit/evolve/agents/test-engineer.md:2-4).
- `skills/job-spec/SKILL.md` — spec one job, move it to specified (kit/evolve/skills/job-spec/SKILL.md:2-4).
- `skills/trace-code/SKILL.md` — UI-to-data trace; `context: fork`, `agent: code-analyst` (kit/evolve/skills/trace-code/SKILL.md:2-6).

`kit/templates/`:
- `CLAUDE.md` — renew-mode team CLAUDE.md with `{{LEGACY}}` placeholder: flow steps 1-7, team rules (:14-17), non-negotiables (:19-27), evidence rules (:29-33), command list (:35-36) (kit/templates/CLAUDE.md:1-12).
- `CLAUDE-evolve.md` — evolve-mode `## LREP workflow ({{NAME}})` block (kit/templates/CLAUDE-evolve.md:1-26).
- `architecture.md` — target-architecture template, frontmatter `status: draft`, default stack lines (:11-15), boundaries, cross-cutting decisions, gates (kit/templates/architecture.md:1-28).
- `architecture-evolve.md` — architecture notes with `{{STACK}}` and `{{APPS}}` (kit/templates/architecture-evolve.md:1-23).
- `screens-base.css` — shared mockup style "v2 (modern)" with CSS variables, no network use (kit/templates/screens-base.css:1-8).
- `screens-base-v1.css` — earlier shared mockup style (kit/templates/screens-base-v1.css:1-8).
- `screens-patterns.html` — reference page of screen patterns for the screen-designer (kit/templates/screens-patterns.html:5-8).
- `samples/common.html` "Sample · Common layout" (kit/templates/samples/common.html:3); `samples/general.html` "Sample · General screen" (kit/templates/samples/general.html:3); `samples/list.html` "Sample · List screen" (kit/templates/samples/list.html:3); `samples/popup.html` "Sample · Popup screen" (kit/templates/samples/popup.html:3); `samples/public.html` "Sample · Public screen" (kit/templates/samples/public.html:3); `samples/system.html` "Sample · System screen" (kit/templates/samples/system.html:3).

### B.5 The `lrep` CLI

**[open: CLI entry `lrep/bin/lrep.mjs` absent from baseline]** — `package.json:22` defines `"lrep": "node lrep/bin/lrep.mjs"`; Glob `**/bin/**` and `**/lrep.mjs` return nothing; still referenced by `lrep/test/helpers.mjs:12` (`BIN`), `src/lib/server/tool.ts:14` (`appLrepBin()`), README.md:81, HANDOFF.md:22. The subcommand list below is reconstructed from callers; argument parsing, dispatch and `help` output are not available.

**Node requirement:** `"engines": { "node": ">=20.9" }` (package.json:6-7), enforced for dev/build/start by `scripts/require-deps.mjs:5-9`; HANDOFF.md:35 agrees; README.md:9 says "Node ≥ 20".

#### How the CLI is invoked

- **Dashboard** always runs the app's own copy: `appLrepRoot() = <cwd>/lrep`, `appLrepBin() = lrep/bin/lrep.mjs` (src/lib/server/tool.ts:11-14).
  - `startCommandRun` spawns `process.execPath [appLrepBin(), ...cmd, '--ws', ws]` with `LREP_RUN_ID=<id>` (src/lib/server/runs.ts:452); fixed set `gate` (opt. `--only a,b`), `scan --seed-jobs`, `analyze`, `check`, `status` (src/lib/server/runs.ts:433-443).
  - Setup runs the CLI with `LREP_AGENT: ''` (src/lib/server/setup.ts:15-17): `init <ws> --name <n> --mode evolve` (src/lib/server/setup.ts:50), `init <ws> --name <n> --legacy <src>` (src/lib/server/setup.ts:61).
  - `updateTool`: `init <ws> --update-tool` (src/lib/server/tool.ts:40).
  - hook-install route: `hooks install --ws <ws>` (src/app/api/setup/hook-install/route.ts:11).
- **Tests:** `makeWorkspace` runs `node BIN init <ws> --name … --legacy legacy` (lrep/test/helpers.mjs:19); `lrep(ws, ...args)` spawns the workspace copy `<ws>/.lrep/tool/bin/lrep.mjs` with `LREP_AGENT: ''` (lrep/test/helpers.mjs:23-26).
- **Agents and hooks** call the wrapper `./.lrep/lrep <cmd>` (kit/claude/settings.json:4-65; guard steering kit/claude/hooks/guard.mjs:253, :260).

#### Workspace copy and wrapper

- `.lrep/tool/` holds a copy "for agents, hooks and terminal use" (src/lib/server/tool.ts:6-9), compared file by file with the app's `bin/lrep.mjs`, `lib/*.mjs`, `kit/claude/**` (src/lib/server/tool.ts:12-18, :25-35); refreshed by `lrep init <ws> --update-tool` (src/lib/server/tool.ts:38-41); `refreshToolIfStale` appends a `tool-updated` event to `.lrep/history.jsonl` (src/lib/server/tool.ts:51-57).
- Tests show the copy includes `.lrep/tool/kit/claude/hooks/guard.mjs` (lrep/test/evolve.test.mjs:83) and that `.lrep/tool/bin/lrep.mjs` equals the app's after refresh (src/app/api/__tests__/team-runs-setup.routes.test.ts:545).
- [open: installer of `.lrep/tool/**`, the `./.lrep/lrep` wrapper and the `.claude/` kit install — no writer in `lrep/lib` or `src/lib/server`; it is in the absent CLI entry.]
- Indirect evidence of the wrapper: the pre-commit hook written by `installPreCommit` tests `[ -x ./.lrep/lrep ]` and runs `./.lrep/lrep sensitive check --staged` (lrep/lib/sensitive.mjs:417, :423).
- Other references to the copy: git merge driver `node .lrep/tool/bin/lrep.mjs merge-json %O %A %B %P` (lrep/lib/jsonmerge.mjs:95); digest cron line `node .lrep/tool/bin/lrep.mjs digest … --post` (lrep/lib/digest.mjs:89); SessionStart imports `.lrep/tool/lib/workspace.mjs` (kit/claude/hooks/session-context.mjs:13).

#### Subcommands (41 top-level, reconstructed)

"[inferred]" = matched only by export name; no dispatch code confirms it.

| Subcommand | Args / flags seen | Evidence | Implementing lrep/lib module (by export) |
|---|---|---|---|
| `init` | `<ws> --name <n> --legacy <dir>`; `--mode evolve`; `--update-tool` | lrep/test/helpers.mjs:19; src/lib/server/setup.ts:50; lrep/test/spring.test.mjs:214 | [open: in absent bin]; evolve gate detection `detectGates` (lrep/lib/evolve.mjs:66) [inferred] |
| `analyze` | `--ws <ws>` | lrep/test/analyze.test.mjs:33; lrep/test/legacy-arch.test.mjs:13; kit/claude/settings.json:4 | `analyzeWorkspace` (lrep/lib/analyze.mjs:34) |
| `scan` | `--seed-jobs` | lrep/test/workspace.test.mjs:27; src/lib/server/runs.ts:434 | `scanLegacy` (lrep/lib/scan.mjs:28); `seedJobs` (lrep/lib/workspace.mjs:638) |
| `status` | `--brief`, `--json` | lrep/test/scope.test.mjs:71; kit/claude/skills/next/SKILL.md:7; kit/claude/hooks/_scope-rules.mjs:13 | `computeState` (lrep/lib/workspace.mjs:400) [inferred] |
| `check` | (none) | lrep/test/workspace.test.mjs:56; lrep/test/contract.test.mjs:90; kit/claude/settings.json:17 | [open]; candidates `checkEvidence` (lrep/lib/evidence.mjs:49), `checkContracts` (lrep/lib/contract.mjs:430) |
| `show` | `group\|screen\|route\|table\|sql <id>`; `risks [--group <id>]`; `--ws` | lrep/test/spring.test.mjs:143; kit/claude/agents/legacy-analyst.md:22; kit/claude/agents/security-auditor.md:18 | `showGroup`, `showScreen`, `showRoute`, `showTable`, `showSql`, `showRisks` (lrep/lib/show.mjs:110, :59, :76, :88, :101, :144) |
| `epics` | (none) | lrep/test/epic.test.mjs:109; kit/claude/settings.json:6 | `syncEpicJobs` (lrep/lib/epic.mjs:114) [inferred] |
| `design` | `facts`, `proposal` | lrep/test/stack-proposal.test.mjs:34, :51; kit/claude/skills/design-plan/SKILL.md:27-28 | `stackFacts` (lrep/lib/design.mjs:68); `readStackProposal` (lrep/lib/design.mjs:183) |
| `gates` | (none) | lrep/test/design.test.mjs:124; kit/claude/settings.json:8 | [open]; candidate `gateState` (lrep/lib/signoff.mjs:343) |
| `gate` | `--only a,b`; `--only code-rules`; `--required-only` (pre-push) | lrep/test/build.test.mjs:150; kit/claude/agents/security-auditor.md:22; lrep/lib/flow.mjs:142 | `runGate` (lrep/lib/gate.mjs:150) |
| `harness` | (none) | kit/claude/settings.json:9 | `standardChecks` / `writeHarness` (lrep/lib/harness.mjs:96, :249) [inferred] |
| `build` | `[<group>]`; `foundation`; `--prompt` | lrep/test/pieces.test.mjs:91-92; kit/claude/agents/implementer.md:12 | `groupBuild`, `buildOverview`, `foundationPrompt`, `implementPrompt` (lrep/lib/build.mjs:24, :200, :222, :251) |
| `app-check` | `backend "GET /api/v1/health" "POST … {json}"` | kit/claude/skills/target-stack/SKILL.md:22; kit/claude/settings.json:11 | `appCheck` (lrep/lib/appcheck.mjs:60) |
| `parity` | `--group <g>`; `cases --group <g>`; `probe <case-id>`; `case <case-id> --param --query --body` | kit/claude/agents/parity-tester.md:20, :25, :28, :30 | `runParity` (lrep/lib/parity.mjs:367); `probeLegacy` (lrep/lib/parity.mjs:286); `cases`/`case` [open] |
| `contract` | `[<group>]` | lrep/test/contract.test.mjs:89; kit/claude/agents/contract-writer.md:20 | `contractFor` (lrep/lib/contract.mjs:130) |
| `job` | `new --title "…"`; `status <JOB-id> <status>` | lrep/test/evolve.test.mjs:106; lrep/test/workspace.test.mjs:38; kit/claude/agents/implementer.md:54 | `createJob` (lrep/lib/workspace.mjs:623); `setJobStatus` (lrep/lib/workspace.mjs:700) |
| `decision` | `new --title … [--blocking] --affects --options --recommend --why`; `resolve <id> --summary`; `defer` | kit/claude/agents/spec-writer.md:53; lrep/test/workspace.test.mjs:73; kit/claude/hooks/guard.mjs:103 | `createDecision`, `resolveDecision`, `deferDecision` (lrep/lib/workspace.mjs:595, :759, :845) |
| `scope` | `--json` | lrep/test/scope.test.mjs:67; kit/claude/hooks/_scope-rules.mjs:13 | `scopePage` (lrep/lib/coexist.mjs:152) [inferred] |
| `pieces` | (none) / `*` | kit/claude/settings.json:37-38; kit/templates/CLAUDE.md:11 | `piecesOverview`, `piecesMarkdown` (lrep/lib/pieces.mjs:313, :330) |
| `start` | (none) | lrep/test/startguide.test.mjs:47; kit/claude/settings.json:39 | `startGuide` (lrep/lib/startguide.mjs:21) |
| `spend` | (none) / `*` | lrep/test/pieces.test.mjs:210; kit/claude/settings.json:40-41 | `spend`, `spendMarkdown` (lrep/lib/spend.mjs:32, :74) |
| `security` | `leads <group\|_shared>`; `finding --group/--lead --severity --where --issue --evidence --fix`; `audited <group>`; `dismiss <group> <ids> --note`; `close` | kit/claude/skills/security-audit/SKILL.md:11-28; lrep/test/securityleads.test.mjs:66; kit/claude/hooks/guard.mjs:104 | `groupLeads`, `addFinding`, `recordAudit`, `dismissLeads`, `closeFinding` (lrep/lib/security.mjs:120, :40, :71, :171, :86) |
| `schedule` | (none) / `*` | lrep/test/schedule.test.mjs:119; kit/templates/CLAUDE.md:33 | `scheduleReport` (lrep/lib/schedule.mjs:411) [inferred] |
| `team` | (none) | kit/claude/settings.json:47; kit/templates/CLAUDE.md:16 | `readTeam` (lrep/lib/team.mjs:30) [inferred] |
| `mywork` | `--as <name>` | kit/templates/CLAUDE.md:16; kit/claude/settings.json:48 | `myWork` (lrep/lib/mywork.mjs:20) |
| `coverage` | `[<group>]`; `--all` | lrep/test/coverage.test.mjs:68; lrep/test/pieces.test.mjs:90 | `coverage`, `coverageMarkdown` (lrep/lib/coverage.mjs:83, :171) |
| `screens` | (none); `compare <path>\|--all --base <url>`; `skip`; `login` | lrep/test/screencompare.test.mjs:229; lrep/lib/build.mjs:243, :267 | `screensOverview` (lrep/lib/screens.mjs:537); `compareScreen` (lrep/lib/screencompare.mjs:567); `skipComparison` (lrep/lib/screencompare.mjs:354); `login` [open] |
| `screen` | `<path> [--check]` | lrep/test/screens.test.mjs:174; kit/claude/skills/implement-job/SKILL.md:47; src/lib/tool-rules.test.ts:7 | `screenMarkdown`, `checkDesign` (lrep/lib/screens.mjs:682, :325) |
| `sensitive` | `scan`; `check [--staged]` | lrep/test/sensitive.test.mjs:73, :126; lrep/lib/sensitive.mjs:423 | `scanFolder` (lrep/lib/sensitive.mjs:213); `outputFindings` (lrep/lib/sensitive.mjs:386) [inferred] |
| `protect` | (none) | lrep/test/sensitive.test.mjs:146; kit/claude/hooks/guard.mjs:154 | `buildMaskedCopy`, `setProtection` (lrep/lib/sensitive.mjs:287, :334) [inferred] |
| `batch` | (none) | lrep/test/batch.test.mjs:79; kit/claude/agents/spec-writer.md:27 | `batchMarkdown` (lrep/lib/batch.mjs:163) [inferred] |
| `prototype` | (none) | lrep/test/prototype.test.mjs:68 | `prototypeHtml` (lrep/lib/prototype.mjs:100) [inferred] |
| `inventory` | `<root> --out <dir>` | lrep/test/measure.test.mjs:90 | `inventoryCodebase`, `inventoryMarkdown` (lrep/lib/inventory.mjs:50, :419) |
| `profile` | `<root> --out <dir>` | lrep/test/profile.test.mjs:71, :74; HANDOFF.md:72 | `profileCodebase`, `profileMarkdown` (lrep/lib/profile.mjs:134, :350) |
| `jex-probe` | `<legacy>` | HANDOFF.md:72; lrep/lib/workspace.mjs:291 | `jexProbe` (lrep/lib/jex.mjs:633) |
| `migrate` | (none) | lrep/test/schema.test.mjs:40; README.md:72; docs/OPERATING_MODEL.md:102 | `migrate` (lrep/lib/schema.mjs:60) |
| `hooks` | `install --ws <ws>` | src/app/api/setup/hook-install/route.ts:11; lrep/lib/workspace.mjs:369-370 | [open]; lib only checks the pre-push marker (lrep/lib/workspace.mjs:369-370); pre-commit writer is `installPreCommit` (lrep/lib/sensitive.mjs:417) |
| `digest` | `--as "<name>" [--post]` | README.md:70; lrep/lib/digest.mjs:89; docs/OPERATING_MODEL.md:100 | `digest`, `digestSchedule` (lrep/lib/digest.mjs:34, :85) |
| `merge-json` | `%O %A %B %P` (git merge driver) | lrep/lib/jsonmerge.mjs:95 | `mergeJsonFiles` (lrep/lib/jsonmerge.mjs:78) |
| `renumber` | `<file>` | lrep/lib/integrity.mjs:28 | `renumberDoc` (lrep/lib/workspace.mjs:571) |
| `help` | (none) | HANDOFF.md:43 | [open] |

Global flags seen: `--ws <ws>` (src/lib/server/runs.ts:452; lrep/test/spring.test.mjs:143) and `--json` (kit/claude/hooks/_scope-rules.mjs:13; kit/claude/hooks/guard.mjs:261).

#### Environment variables the CLI and lib honour

- `LREP_AGENT` — `"1"` for agent sessions (kit/claude/settings.json:94) and console agent runs (src/lib/server/runs.ts:360); cleared (`''`) by the dashboard and tests (src/lib/server/setup.ts:17; lrep/test/helpers.mjs:24). With `=1` lib refuses people-only actions: closing findings (lrep/lib/security.mjs:87), dismissing leads (lrep/lib/security.mjs:172), skipping screen comparison (lrep/lib/screencompare.mjs:356), keeping differences (lrep/lib/screencompare.mjs:334), sharing a run summary (lrep/lib/runlog.mjs:43); records `by: 'agent'` (lrep/lib/workspace.mjs:614, :712; lrep/lib/gate.mjs:216). docs/OPERATING_MODEL.md:156: the "`lrep` CLI refuses with `LREP_AGENT=1`".
- `LREP_AGENT_SCOPE` — with `LREP_AGENT=1`, only `audit` may record findings and audits (lrep/lib/security.mjs:43, :73).
- `LREP_RUN_ID` — stored on findings, audits and history (lrep/lib/security.mjs:64-66, :76-78); set by the dashboard for every run (src/lib/server/runs.ts:360,452,483).
- `LREP_USER` — actor name when `analyze` rebuilds the masked copy (lrep/lib/analyze.mjs:38); README.md:53: the name recorded on decisions.
- `LREP_NOTIFY_WEBHOOK` — https webhook for `digest --post`; must be https and is never stored (lrep/lib/digest.mjs:62-64).
- `LREP_HOME` — base folder for screen-compare sign-in state, default `~/.lrep` (lrep/lib/screencompare.mjs:386); also the settings folder (src/lib/server/settings.ts:29).
- `LREP_WEB_DIR` — where to find playwright-core (lrep/lib/screencompare.mjs:496); set by the dashboard (src/lib/server/config.ts:59).
- `LREP_BROWSER` — Chromium executable for comparisons (lrep/lib/screencompare.mjs:505, :524); `PLAYWRIGHT_BROWSERS_PATH` read for the browser lookup (lrep/lib/screencompare.mjs:507).
- Hooks only: `LREP_WRITE_ONLY` (kit/claude/hooks/_scope-rules.mjs:81), `CLAUDE_PROJECT_DIR` (kit/claude/hooks/_common.mjs:29).

