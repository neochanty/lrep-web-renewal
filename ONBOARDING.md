# lrep-web-renewal for team members: start here

This project rebuilds LREP on Spring Boot 3 (Java 21) + React 19/Vite + the `lrep` Node CLI, with all project data as files in git (no database). The work follows the company harness standard **coach v1.20**: numbered steps run by agents in Claude Code, and three gates where people sign. You never have to work out what comes next: `docs/.harness-state.yaml` records the current step, and coach recommends the next action when a Claude Code session starts.

## 1. Install (once, about 15 minutes)

Follow [README.md → Setup](README.md#setup): JDK 21, Node ≥ 20.9, git, Claude Code with the Claude Team account, then the coach plugin and the local gitleaks pre-commit hook. Quote every path that has a space in it (`"D:\Real Projects COOCON\..."`).

## 2. The work, in order

Steps run as coach skills (`/coach:<step>`) in Claude Code, inside this project folder.

| Step | Skill | Needs | Produces | Who |
|---|---|---|---|---|
| **01** Plan | `/coach:01-plan-project` | the request, lrep-web (read-only) | `docs/planning/` project proposal, `docs/.harness-state.yaml` | PM with the agent |
| **02** Requirements | `/coach:02-define-requirements` | the accepted 01 proposal, `docs/requirements/questions-log.md` | `docs/requirements/` requirements spec with REQ-IDs, `mapping/trace/requirements-trace.csv` | PM, Tech Lead |
| *G1 Analysis* | | | | PM signs |
| **03** Dev plan | `/coach:03-draft-dev-plan` | requirements spec, signed G1 | `docs/design/` DEV-PLAN, TEST-PLAN, API contracts, `docs/design/adr/` ADR-001 | Architect |
| *G2 Design* | | | | PM + Architect sign |
| **04** Implement | `/coach:04-implement` | DEV-PLAN, signed G2 | `backend/`, `frontend/`, `lrep/`, tests, sprint logs; `.github/workflows/` | Developers |
| **05** Quality review | `/coach:05-quality-review` | the code | `reviews/` code review, cross-validation, `docs/security/` security audit, parity report | QA, Security |
| *G3 Release* | | | | PM + Security + Operations sign |
| **06** Deliverables | `/coach:06-finalize-deliverables` | every output, signed G3 | final deliverables (summary, runbook, architecture) | PM, Tech Lead |
| **07** Standard check | `/coach:07-validate-standard` | the project root | `reviews/` standard-compliance report | Tech Lead, before each gate and at the end |
| **08** Profile & state | `/coach:08-harness` | the 07 report | fixes applied, profile and `docs/.harness-state.yaml` checked, archive at the end | Tech Lead, any time |

01→06 are the path; 07 and 08 run alongside it (07 before each gate, 08 to apply 07's fixes and keep the profile and state file right). At the end: 06 → 07 final check → 08 archive.

## 3. Gates and who signs

| Gate | Before | Approves | Signers |
|---|---|---|---|
| **G1 Analysis** | 02 → 03 | The renewal scope and the Epic jobs with their REQ-IDs. The Tech Lead first accepts every Epic spec. The InfoSec AI egress approval must be on file. | PM |
| **G2 Design** | 03 → 04 | ADR-001, DEV-PLAN, TEST-PLAN, the API contracts and the accepted screen designs | PM + Architect |
| **G3 Release** | 05 → 06 | The latest full quality gate, the latest parity run and the security findings (each audited and closed) | PM + Security + Operations |

This is the same as lrep-web: the gate definitions are in `lrep/lib/signoff.mjs:29-31`, and the rule that the Tech Lead accepts each Epic spec before G1 is in `lrep/lib/signoff.mjs:222-234`. **A signature is bound to a hash of the documents it approves.** If any of them is edited after signing, the gate turns **`changed`** (lrep-web `lrep/lib/signoff.mjs:2`, `:358`) and has to be signed again.

## 4. Roles and team

Roles follow lrep-web's `docs/OPERATING_MODEL.md` §7 (`docs/OPERATING_MODEL.md:193-200`: Developer, Tech lead, Owner, QA), extended with the coach gate roles.

| Role | People | Does |
|---|---|---|
| PM | 1: 짠티 (Neo Chanthy) | Scope, reviews the drafts, signs G1, G2, G3, reports |
| Tech Lead / Architect | 1 | Accepts Epic specs, ADR-001 and the design documents, signs G2, runs 07/08 |
| Developers | 2 | Run 04 with the agents, own the code and the PRs |
| QA | part-time, at gates | Test plan, parity tests, QA report (05) |
| InfoSec / Security | part-time, at gates | AI egress approval (before G1), security audit, signs G3 |
| Operations | at G3 | Runbook and deployment, signs G3 |

## 5. Reporting rhythm

| When | To | What |
|---|---|---|
| Every week | PM | LREP Status report (Markdown) |
| Every 2 weeks | Management | Short summary |
| At each gate | The requester | Schedule report, kept in `docs/reports/` |

## 6. CI: GitHub Actions (L2), planned

- Repository: `neochanty/lrep-web-renewal`.
- Every pull request runs the **security-auditor** (from coach `hooks/ci-security-auditor.yml`), the **build** and the **tests**.
- The workflow files under `.github/workflows/` are written **after G2**, once the stack is signed.
- **L1** stays local: the gitleaks pre-commit hook on each machine (see README).

## 7. How lrep-web is used

- **Analysis input, read-only.** lrep-web (`D:\Real Projects COOCON\irep-web\lrep-web`) is read, never edited. Claims about it cite `file:line`.
- **Traceability.** `mapping/trace/requirements-trace.csv` traces each legacy behaviour and each of the 64 MVP routes to its REQ-ID, the new code and its test.
- **Parity.** The new app is tested against lrep-web: the same requests to both, with every difference either fixed or accepted by a decision.
- **lrep-web keeps running until G3.** The team keeps using it until the renewal is signed off for release.

## 8. MVP A scope

- **21 MVP screens.**
- **77 API routes** in lrep-web = **64 MVP** + **11 later** + **2 still to classify**.

## 9. When something looks wrong

- Run `/coach:07-validate-standard` to see what is missing against the standard, then `/coach:08-harness` to fix it.
- A gate shows `changed`: a signed document was edited. Review the change and sign again.
- More: [README.md](README.md) and [CLAUDE.md](CLAUDE.md).
