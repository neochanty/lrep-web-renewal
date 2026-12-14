# LREP renewal: Legacy Renewal Platform, rebuilt

> New to this project? Start with [ONBOARDING.md](ONBOARDING.md). Agents read [CLAUDE.md](CLAUDE.md) before they work on it.

The renewal of LREP (lrep-web, the local AI-assisted workspace for renewing legacy systems) onto a stack the team can run and maintain: a **Spring Boot 3** back-end (Java 21, Gradle Kotlin DSL, package `com.kosign.lrep`), a **React 19 + Vite** front-end and the **`lrep` Node CLI**. As in lrep-web, everything a project holds (scope, Epics, decisions, contracts, designs, signatures) lives as files in git: there is no database. The work follows the company harness standard, **coach v1.20** (steps 01–08, gates G1–G3), while keeping lrep-web's folder structure (option D). lrep-web itself is the legacy: read-only input for the analysis and the reference for parity tests.

| Part | What it is | Where (after G2) |
|---|---|---|
| Back-end | Spring Boot 3, Java 21, Gradle Kotlin DSL, `com.kosign.lrep`; reads and writes the workspace files | `backend/` |
| Front-end | React 19 + Vite: dashboard, workflow, decisions, contracts, screen designs, gates, schedule | `frontend/` |
| `lrep` CLI | Node CLI: analyze, gates, sign-off, parity, schedule | `lrep/` |

## Setup

### Local paths

| What | Path |
|---|---|
| Legacy lrep-web (**read-only**) | `D:\Real Projects COOCON\irep-web\lrep-web` |
| This project | `D:\Real Projects COOCON\irep-web\lrep-web-renewal` |
| Harness standard (coach), registered as a plugin marketplace | `D:\Real Projects COOCON\harness-standards-lastest` |
| Per-user LREP settings | `C:\Users\<user>\.lrep\settings.json`, or `%LREP_HOME%\settings.json` when `LREP_HOME` is set |
| Claude Code trust for the workspace | `C:\Users\<user>\.claude.json` |

The project folder follows lrep-web's `<legacy>-renewal` rule: a renewal workspace is the sibling folder of the legacy named `<legacy>-renewal` (`-renewal-2`, `-renewal-3`… when taken), see lrep-web `src/app/api/setup/suggest/route.ts:15-16`. The settings location is lrep-web's `src/lib/server/settings.ts:7` ("Stored in ~/.lrep/settings.json (or $LREP_HOME/settings.json)").

**Always quote paths with spaces** (`"D:\Real Projects COOCON\..."`): every path above sits under `Real Projects COOCON`.

### Prerequisites

- JDK 21
- Node ≥ 20.9
- git
- [Claude Code](https://code.claude.com) logged in with your Claude Team account (`claude` on PATH)

### Install coach (once per machine)

In Claude Code:

```text
/plugin marketplace add "D:/Real Projects COOCON/harness-standards-lastest"
#   or, from the company git server:
/plugin marketplace add http://scm.coocon.co.kr/dataPlatform/harness-standards.git
/plugin install coach
```

coach is a pure plugin: skills, agents, templates and hooks are read from the plugin; only the outputs (`docs/**`) are written to this project.

### Secret scan before each commit (L1, once per machine)

Install coach's gitleaks pre-commit hook (`hooks/pre-commit-gitleaks.sh` in the harness standard) into your clone's `.git/hooks/pre-commit`. It is local to your machine and **not committed**; every developer installs it once.

```bash
cd "D:/Real Projects COOCON/irep-web/lrep-web-renewal"
cp "D:/Real Projects COOCON/harness-standards-lastest/hooks/pre-commit-gitleaks.sh" .git/hooks/pre-commit
chmod +x .git/hooks/pre-commit
```

## Branches

- `dev` is the default branch. All work (Worklyn goals and tasks) merges into `dev`.
- `main` only gets a `--no-ff` merge from `dev` after the PM (짠티) confirms that skill 07 has no FAIL, tests are green and the stage gate is signed.
- Never commit directly to `main`.

## Repository layout

```
docs/planning/               step 01: project proposal (renewal plan)
docs/requirements/           step 02: requirements spec, REQ-IDs, questions-log.md   (the only folder added to lrep-web's structure)
docs/design/                 step 03: DEV-PLAN, TEST-PLAN, API contracts
docs/design/adr/             ADR-001 (target stack) and later ADRs
docs/renewal/                renewal scope, Epics, legacy analysis notes
docs/reports/                status and schedule reports
docs/security/               AI egress approval, AI disclosure, security audits
docs/.harness-state.yaml     coach state file (current step, profile, gates)
mapping/trace/               requirements-trace.csv: legacy behaviour/route → REQ-ID → code → test
reviews/                     code reviews, cross-validation, standard checks (07)
```

Created after G2 (design sign-off), not before:

```
backend/                     Spring Boot 3 (Java 21, Gradle Kotlin DSL, com.kosign.lrep)
frontend/                    React 19 + Vite
lrep/                        lrep Node CLI
design/                      design tokens
.github/workflows/           CI (L2): security-auditor, build, tests
```

## Next steps

1. **Step D: the PM reviews the step 01 drafts** (project proposal and the documents beside it under `docs/`).
2. Then run **`/coach:02-define-requirements`**. The answers already known are pre-filled in `docs/requirements/questions-log.md`.
3. **InfoSec approval of AI egress** (`docs/security/`) must be on file before G1 can be signed.

More: [ONBOARDING.md](ONBOARDING.md) (steps, gates, roles, reporting) and [CLAUDE.md](CLAUDE.md).
