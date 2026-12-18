# LREP renewal: Legacy Renewal Platform, rebuilt

> New to this project? Start with [ONBOARDING.md](ONBOARDING.md). Agents read [CLAUDE.md](CLAUDE.md) before they work on it.

The renewal of LREP (lrep-web, the local AI-assisted workspace for renewing legacy systems) onto a stack the team can run and maintain: a **Spring Boot 3** back-end (Java 21, Gradle Kotlin DSL, package `com.kosign.lrep`), a **React 19 + Vite** front-end and the **`lrep` Node CLI**. As in lrep-web, everything a project holds (scope, Epics, decisions, contracts, designs, signatures) lives as files in git: there is no database. The work follows the company harness standard, **coach v1.20** (steps 01–08, gates G1–G3), with this repository's documents in the §5.3.1 feature folder `docs/features/lrep-web-renewal/` (AMB-006, which replaced the option D folder exception; the product itself keeps lrep-web's output layout). lrep-web itself is the legacy: read-only input for the analysis and the reference for parity tests.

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

Target layout (AMB-006, coach §5.3.1), all under `docs/features/lrep-web-renewal/`:

```
.harness-state.yaml          coach state file (current step, profile, gates)
planning/                    step 01: project proposal, business requirements, start answers
requirements/                step 02: requirements spec, REQ-IDs, matrix, use cases, questions-log.md
requirements/epics/          Epic jobs JOB-001..008 (G1)
design/                      step 03: DEV-PLAN, TEST-PLAN, architecture, threat model, risk register, sprint 1
design/adr/                  ADR-001 (target stack), ADR-002 (security)
design/contracts/            OpenAPI 3.1 contracts (8 menu groups + renewal-views)
design/screens/              21 MVP screen designs (spec.md + mock.html)
mapping/                     legacy analysis, contract ↔ legacy parity, legacy coverage
security/                    AI egress records
reviews/                     standard checks (07); reviews/gates/ holds the G1 and G2 records
MIGRATION-PLAN.md            the remaining moves
```

**Status (2026-12-17)**: `design/contracts/`, `design/screens/`, `mapping/` and `reviews/` are in place. The other documents stay at their flat paths (`docs/planning/`, `docs/requirements/`, `docs/design/`, `docs/security/`, `docs/renewal/jobs/`, `docs/gates/`, `docs/.harness-state.yaml`): the move is **deferred to skill 08 (structure migration) after the build** (AMB-013), and until then these flat paths are the binding ones. Plan: [MIGRATION-PLAN.md](docs/features/lrep-web-renewal/MIGRATION-PLAN.md).

Created after G2 (design sign-off), not before:

```
backend/                     Spring Boot 3 (Java 21, Gradle Kotlin DSL, com.kosign.lrep)
frontend/                    React 19 + Vite
lrep/                        lrep Node CLI
design/                      design tokens
.github/workflows/           CI (L2): security-auditor, build, tests
```

## Next steps

Where things stand (2026-12-17): G1 signed 2026-12-14 and re-confirmed 2026-12-17; PROPOSAL v1.1, EGRESS-20261216-01 and all 21 screen designs approved by the PM on 2026-12-17 (approvals 1–4, quoted in the [questions-log](docs/requirements/questions-log.md)). The AMB-006 file migration is deferred to skill 08 after the build (AMB-013). The G2 record is final for signature.

2026-12-18: approvals 1–4 and the final G2 record were re-applied onto `dev` by file edits (they had stayed on unmerged task branches); S1-01, S1-02 and S1-05..07 (`backend/`, version pins) were merged into `dev` before the PM's G2 signature was on file (AMB-014).

1. **G2: the PM and the Architect sign** the [G2 record](docs/features/lrep-web-renewal/reviews/gates/G2-draft.md) after re-checking its hashes (and running `validate-standard.js` and `gitleaks` on `dev`). No agent signs it.
2. **The PM pushes `dev` to GitHub.** The GitHub repository must be **private**. Agents never push.
3. After G2: sprint 1 task 0, refresh the legacy reference and re-check CR-001 / CR-002, then `/coach:04-implement`.
4. After the build: skill 08 runs the structure migration ([MIGRATION-PLAN.md](docs/features/lrep-web-renewal/MIGRATION-PLAN.md)); then G1 §6 and the G2 hashes are redone over the new paths and re-signed.

More: [ONBOARDING.md](ONBOARDING.md) (steps, gates, roles, reporting) and [CLAUDE.md](CLAUDE.md).
