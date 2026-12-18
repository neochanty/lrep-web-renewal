# Questions log — lrep-web-renewal

> **Purpose**: the questions log of coach v1.20 skill 02 §1 [C]: `[UNKNOWN]` / `[AMBIGUOUS]` items and the PM's answers (HARNESS-PROCESS-STANDARD §5; CQ rules in §4.8).
> **Location**: this repository's documents follow §5.3.1 under `docs/features/lrep-web-renewal/` (AMB-006). This file stays at `docs/requirements/` until skill 08 runs the structure migration after the build (AMB-013); then it moves to `docs/features/lrep-web-renewal/requirements/` with `git mv`.
> **Status (2026-12-16)**: **all items are final.** A1–A5, C1–C5 and AMB-001..009 were confirmed by PM Neo Chanthy on 2026-12-16 (answer sets A–G). The PM answer sets D, E, F and G are recorded at the end. **2026-12-17**: AMB-010..012 answer Q-SCREEN-LOAD, Q-MVP-CALLS-LATER and Q-BASELINE-FILTER; CR-002 is raised (open until the reference refresh). PM approvals 1–4 are recorded. AMB-013 defers the AMB-006 file migration to skill 08 (after the build); until then the current paths are binding. **2026-12-18**: AMB-014 records that approvals 1–4 and the final G2 record were re-applied onto `dev`. Skill 02 outputs: [REQUIREMENTS-SPEC.md](REQUIREMENTS-SPEC.md), [requirements-matrix.csv](requirements-matrix.csv), [use-cases/](use-cases/).

## Pre-answered by the PM before skill 02 (2026-12-14)

### A. Ambiguous NFR items (CQ2 · `[AMBIGUOUS]` → PM answer)

**How A1–A5 map to skill 02**: skill 02 does not number A1–A5. It uses the "ambiguity mark" rule of §3 (`[AMBIGUOUS]` + at least two numeric candidates) and the standard NFR areas of §2. A1–A5 are mapped as follows, using the area names of 02 §2.

| Question | Skill 02 NFR area | REQ-ID prefix (assigned in 02) |
|----------|-------------------|--------------------------------|
| A1 Performance | Performance | `NFR-PERF-` |
| A2 Scalability | Scalability | `NFR-SCALE-` |
| A3 Usability | Usability | `NFR-USE-` |
| A4 Availability | Availability | `NFR-AVAIL-` |
| A5 Operations and retention | Operations (+ 02 §7 audit log `NFR-OPS-AUDIT`) | `NFR-OPS-` |
| Extra notes (per-run cost cap, loopback only, target OS) | Constraint / security / compatibility | `CONST-COST-`, `NFR-SEC-`, `NFR-COMPAT-` |

---

#### A1 — Performance ("fast") `[AMBIGUOUS→RESOLVED]` · **FINAL (2026-12-16)**

| Candidate | Content |
|-----------|---------|
| A | API P95 < 500 ms · page load P95 < 1 s |
| **B** | **API P95 < 1 s · page load P95 < 2 s** |
| C | No numeric target; judged by feel |

- **PM choice: B.** API P95 < 1 s, page load P95 < 2 s.
- **Measured on**: a production build, a developer laptop, the `examples/legacy-shop` workspace.
- **Verified by**: measurement.

#### A2 — Scalability ("analyse a large legacy") `[AMBIGUOUS→RESOLVED]` · **FINAL (2026-12-16)**

| Candidate | Content |
|-----------|---------|
| A | About 1,000 legacy files analysed in ≤ 5 minutes |
| **B** | **About 5,000 legacy files analysed in ≤ 10 minutes, with progress shown and the UI usable meanwhile** |
| C | About 20,000 legacy files or more; needs a background queue |

- **PM choice: B.** About 5,000 legacy files analysed in ≤ 10 minutes. Progress is shown and the UI stays usable during the analysis.
- **Verified by**: measurement (a synthetic or real 5,000-file legacy tree).

#### A3 — Usability ("easy to start") `[AMBIGUOUS→RESOLVED]` · **FINAL (2026-12-16)**

| Candidate | Content |
|-----------|---------|
| A | A new user creates a first workspace in ≤ 5 minutes (analysis excluded) |
| **B** | **A new user follows ONBOARDING, creates a first workspace and analyses it in ≤ 15 minutes** |
| C | ≤ 30 minutes with a facilitator present |

- **PM choice: B.** A new user, using only ONBOARDING, creates a first workspace and analyses it in ≤ 15 minutes.
- **Verified by**: review (a timed rehearsal by at least one new user).

#### A4 — Availability `[AMBIGUOUS→RESOLVED]` · **FINAL (2026-12-16)**

| Candidate | Content |
|-----------|---------|
| A | Business-hours SLA 99 % |
| B | SLA 99.9 % · RTO/RPO defined |
| **C** | **Not applicable — a local tool per machine, no SLA** |

- **PM choice: C. Not applicable.** The tool runs locally on each machine, so there is no SLA, RTO or RPO. Recovery is through the git backup in A5.
- **Verified by**: review (NFR-AVAIL recorded as "not applicable + reason").

#### A5 — Operations and log retention `[AMBIGUOUS→RESOLVED]` · **FINAL (2026-12-16)**

| Candidate | Content |
|-----------|---------|
| A | Backup at the user's discretion · logs kept 30 days |
| **B** | **Workspace backed up through git (pushed at least daily) · run logs kept in git for the life of the project · legal audit-log retention not applicable** |
| C | Central log collection · 1-year retention · audit-log integrity guaranteed |

- **PM choice: B.**
  - Backup: the workspace is backed up through git and pushed at least once a day.
  - Run logs: `.lrep/runs/*.jsonl` and `.lrep/history.jsonl` stay in git for the life of the project.
  - Legal audit-log retention (02 §7 `NFR-OPS-AUDIT`): **not applicable** (unregulated, `regulated: false`).
- **Verified by**: review (check that `.gitignore` does not exclude these logs) + the operations runbook.

#### Extra notes (confirmed by the PM at the same time; moved to REQs in 02)

- **Cost cap**: USD 5 per run (→ `CONST-COST-`).
- **Network**: listens only on `127.0.0.1`, loopback only (→ `NFR-SEC-`; state file `security.internet_facing: false`).
- **Supported OS**: Windows 11, macOS 14 or later (→ `NFR-COMPAT-`).

---

### C. Items that need human authority (CQ3 · PM decision D)

All five were decided by the PM within decision D. They are CQ3 items, so the AI never changes them on its own. **All five are final (2026-12-16).**

#### C1 — Which wins, lrep-web or coach v1.20 `CQ3` · decision D · **FINAL, revised by AMB-006**

- **Original decision (2026-12-14)**: lrep-web wins on structure, outputs, features and screen behaviour; coach v1.20 wins on process, gates, profiles and the security checklist; the only structural addition to lrep-web's folders is `docs/requirements/`.
- **Revised by AMB-006 (2026-12-16)**: lrep-web wins on **product behaviour and the outputs the product creates** in user workspaces. Coach v1.20 governs process, gates, profiles, the security checklist **and this repository's document structure**, which now follows §5.3.1 under `docs/features/lrep-web-renewal/`. The earlier option D folder exception for this repository is withdrawn.

#### C2 — Is the agent kit copied into each workspace `CQ3` · decision D · **FINAL**

- **Decision**: copying is **kept**. The renewed LREP also copies the agent kit into each workspace it creates.
- **Basis and approval**: an **approved exception** to HARNESS-PROCESS-STANDARD §5.3.1 rule 4. The matching 07 **WARN is accepted**.

#### C3 — The 12-question screen of skill 01 `CQ3` · decision D · **FINAL**

- **Decision**: the 12-question screen **stays as it is** (`lrep/lib/start.mjs:19-30`). The product saves the answers under `docs/planning/` in the user workspace.

#### C4 — What G1 approves `CQ3` · decision D · **FINAL**

- **Decision**: G1 approves the same as in lrep-web: the renewal scope and the Epics with REQ-IDs.
  - Basis: `lrep/lib/signoff.mjs:29` (G1 = scope + an Epic job per menu group), `lrep/lib/harness.mjs:108` (REQ-IDs in every Epic's acceptance criteria).

#### C5 — Which legacy routes need a keep/drop decision `CQ3` · decision D · **FINAL**

- **Decision**: routes behind non-MVP screens are **later**. Only the **65 MVP routes** need a keep/drop decision (64 on 2026-12-14; 65 after AMB-001 moved `protect` to MVP).

---

### Scale re-check (skill 02 §5.9)

- **Scale L re-confirmed.** No upward signal: L is the top grade. AMB-008 found limited PII (team identity only); it does not change scale or profile.
- Re-checked with the §5.9 table at the end of 02.

---

## Skill 02 questions (2026-12-14, final 2026-12-16)

#### AMB-001 — Unclassified routes `autopilot`, `protect` (BR-018) `[AMBIGUOUS→RESOLVED]` · **FINAL**

| Candidate | Content |
|-----------|---------|
| **A** | **`protect` MVP, `autopilot` later** |
| B | Both MVP |
| C | Both later |

- **PM choice: A** ("ok all", 2026-12-14). `protect` makes the masked copy that the AI egress approval depends on (`lrep/lib/sensitive.mjs:8`).
- **Effect**: routes 65 MVP + 12 later (was 64 / 11 / 2). With AMB-004: 65 MVP + 13 later = 78.

#### AMB-002 — Which menu groups the G1 Epics follow `[AMBIGUOUS→RESOLVED]` · **FINAL**

| Candidate | Content |
|-----------|---------|
| **A (recommended)** | **8 Epics by lrep-web's left-menu parts (REQUIREMENTS-SPEC §5.1)** — the same structure users see in lrep-web, usable at once |
| B | Run `lrep analyze` on the masked copy and adopt the proposed menu groups after Tech Lead review — closest to the lrep-web mechanism, but one more step |

- **PM choice: A** ("ok all", 2026-12-14). G1 Epics = E-01…E-08 of REQUIREMENTS-SPEC §5.1.

#### AMB-003 — Status of BUSINESS-REQUIREMENTS.md (DRAFT / PENDING) `[AMBIGUOUS→RESOLVED]` · **FINAL**

| Candidate | Content |
|-----------|---------|
| **A (recommended)** | **Record BR v1.0 as approved together with PROPOSAL v1.0** (an annex of the PROPOSAL, same content) |
| B | The PM reviews the BR separately |

- **PM choice: A** ("ok all", 2026-12-14). BUSINESS-REQUIREMENTS v1.0 recorded as approved with PROPOSAL v1.0.

#### AMB-004 — The new legacy route `build` `[AMBIGUOUS→RESOLVED]` · **FINAL (2026-12-16)**

- **Finding**: on 2026-12-16 the local legacy had a new `build` route and its own `build` and `coverage` pages (78 route files, 39 page files).
- **PM decision: `build` = later** (it sits behind the later Build screen).
- **Totals**: **78 = 65 MVP + 13 later.** No route is dropped.

#### AMB-005 — Where the API contracts go `[AMBIGUOUS→RESOLVED]` · **FINAL, superseded by AMB-006**

- **Decision (first answer)**: `contracts/` at the repository root.
- **Superseded by AMB-006**: contracts go in `docs/features/lrep-web-renewal/design/contracts/`.

#### AMB-006 — Repository document layout `[AMBIGUOUS→RESOLVED]` · `CQ3` · **FINAL (2026-12-16)**

- **PM decision**: this repository's documents follow coach §5.3.1 under `docs/features/lrep-web-renewal/` (planning, requirements with `epics/`, design with `adr/` and `contracts/`, mapping, reviews/gates, state file). The **product** keeps following the legacy (the outputs it creates in user workspaces are unchanged). Contracts go in `design/contracts/`.
- **Effect**: revises C1 and supersedes AMB-005. The migration is a separate PM-approved step (see "Migration approval" below).
- **Timing (2026-12-17, AMB-013)**: the file migration is deferred to skill 08 (structure migration), after the build; until then the current paths are binding.

#### AMB-007 — Document language `[AMBIGUOUS→RESOLVED]` · **FINAL (2026-12-16)**

- **PM decision**: documents are fully in English, **headings included**. The 07 template-structure WARN this causes (the coach templates use Korean headings) is **accepted**.

#### AMB-008 — Personal data in the product `[AMBIGUOUS→RESOLVED]` · **FINAL (2026-12-16)**

- **PM decision**: PII is limited to **team members' names and work e-mails** in the team roster and in git identities (`lrep/lib/identity.mjs:37,66`; `lrep/lib/piececommit.mjs:37`). There is **no customer data**.
- `regulated` stays **false**; the profile stays **standard**.
- State file: `security.sensitive_data: [team-identity]`; `toggle_off_reasons.pii` rewritten to match.
- Skill 01 §6 therefore requires **ADR-002 (security)** in step 03.

#### AMB-009 — How agents read the legacy (S1 exception) `[AMBIGUOUS→RESOLVED]` · `CQ3` · **FINAL (2026-12-16)**

| Candidate | Content |
|-----------|---------|
| A | Attach the masked copy `lrep-web-scan/.lrep/legacy-safe` + `protect.json` as the Worklyn reference (needs `lrep protect` first; the folder does not exist) |
| B | Copy the masked tree into a read-only folder in this repo after an EGRESS check |
| **C** | **Written S1 exception: agents read the original `lrep-web` through the Worklyn reference project** |

- **PM choice: C** — "Sign a written S1 exception" (PM Neo Chanthy, planning chat, 2026-12-16).
- **Basis**: the 2026-12-14 `lrep protect` scan (EGRESS-20261214-01 §3) found only fake test values: the DB password planted in `examples/legacy-shop`, made-up values in `lrep/test`, the AWS example key, and UI placeholders.
- **Conditions**: never copy a flagged or secret-looking value into the renewal; cite `file:line` only; gitleaks (L1) stays on; the legacy is read-only; work is tied to the legacy baseline (CR-001).
- **Signed** as PM and InfoSec by the same person — **samePerson WARN**, risk accepted by the PM.
- **Record**: [EGRESS-20261216-01](../security/EGRESS-20261216-01.md) (model Anthropic Claude via Claude Code; no data-residency requirement). It also discloses that the planning chat read a few original files from `D:` on 2026-12-16.
- **Effect**: closes **Q-CONTRACT-ACCESS** and **Q-SCREEN-ACCESS**.

## G2-prep answers (PM, planning chat, 2026-12-17)

Answered by PM Neo Chanthy on 2026-12-17. These are decisions, not gate approvals.

#### AMB-010 — Screen first-view data with no read operation (answers Q-SCREEN-LOAD) `[AMBIGUOUS→RESOLVED]` · `CQ3` · **FINAL (2026-12-17)**

| Candidate | Content |
|-----------|---------|
| **A** | **New renewal-only, read-only `GET` operations** |
| B | Extend existing GETs (changes legacy JSON shapes) |
| C | Serve first views from Spring as rendered data, no JSON API |

- **PM choice: A** — "A: New read-only GET endpoints" (PM Neo Chanthy, planning chat, 2026-12-17).
- **Decision as given**: for each of the 30 items in Q-SCREEN-LOAD, add renewal-only, read-only `GET` operations. They have **no legacy route**. Their response shape is taken from the legacy view function the page uses (cite `file:line`). They live in a separate contract file, `design/contracts/renewal-views.json`, and every operation carries `x-renewal-only: true`, `x-source` (the legacy page or view function `file:line`), `x-target` (Spring `controller.method` in `com.kosign.lrep`) and `x-screen`. Items that load the same data are grouped into one operation (for example the dashboard and nav counts). Paths go under `/api/views/...` so they never collide with legacy paths. Item 5 (team e-mails) must not return e-mails the page does not show (ADR-002). The 86 legacy operations and their JSON stay byte-identical. The parity summary gets a separate section, "renewal-only (no legacy route)", that is not counted as a difference.
- **Item 17** (Pieces panel data) needs no view endpoint: AMB-011 hides the panel.
- **Effect**: closes **Q-SCREEN-LOAD**. The contract file itself is written by a separate task of this goal.
- **Applied (2026-12-17)**: [`renewal-views.json`](../features/lrep-web-renewal/design/contracts/renewal-views.json) has 23 `GET` operations covering the 29 items other than 17 (map in its `info.x-items-map`). Every screen spec names its view operation, and no spec says "GAP" any more. Parity summary §5 lists the operations separately; legacy parity stays 65/65 route files and 86/86 operations, 0 differences.

#### AMB-011 — MVP screens that call later routes (answers Q-MVP-CALLS-LATER) `[AMBIGUOUS→RESOLVED]` · `CQ3` · **FINAL (2026-12-17)**

| Candidate | Content |
|-----------|---------|
| **A** | **Hide or disable the controls in the MVP; the routes stay later** |
| B | Move `preview`, `pieces`, `pieces/accept` to MVP (68 MVP routes) |

- **PM choice: A** — "A: Hide or disable them in the MVP" (PM Neo Chanthy, planning chat, 2026-12-17).
- **Decision as given**: the Compare popup (`GET`/`POST /api/preview`; `ComparePopup.tsx:90-91,98`) on Menu groups & scope and the Epic detail, and the Pieces panel (`POST /api/pieces`, `POST /api/pieces/accept`; `PiecesPanel.tsx:42,45,83`) on Gates & signatures, are hidden in the MVP. The routes stay later and the MVP stays at **65 route files**. Each affected screen spec gets a "Hidden in MVP (AMB-011)" note naming the control and when it returns. Item 17 of Q-SCREEN-LOAD is resolved by this hiding: no view endpoint for it.
- **Applied (2026-12-17)**: "Hidden in MVP (AMB-011)" notes in the specs and mocks of [Menu groups & scope](../features/lrep-web-renewal/design/screens/menu-groups-scope/spec.md), [Epics & jobs](../features/lrep-web-renewal/design/screens/epics-jobs/spec.md) (detail) and [Gates & signatures](../features/lrep-web-renewal/design/screens/gates-signatures/spec.md); the controls are not rendered. **Note for the PM**: in the baseline the Compare popup sits only on the Epic detail (`JobWorkbench.tsx:110`). On Menu groups & scope the `/api/preview` caller is the **Live screen tab** of the legacy screen preview (`ScreenPreview.tsx:58,68`), so that tab is the control hidden there. Same route, same intent; tell the Architect if a different control was meant.
- **Effect**: closes **Q-MVP-CALLS-LATER** and Q-SCREEN-GATES-SIGNATURES-1.

#### AMB-012 — The baseline copy lost folders named build, bin, coverage (answers Q-BASELINE-FILTER) `[AMBIGUOUS→RESOLVED]` · `CQ3` · **FINAL (2026-12-17)**

| Candidate | Content |
|-----------|---------|
| A | Refresh the Worklyn reference now, then run the CR-001 re-check |
| **B** | **Keep this baseline and raise CR-002 for D4 and D5** |

- **PM choice: B** — "B: Keep the baseline, raise CR-002" (PM Neo Chanthy, planning chat, 2026-12-17).
- **Decision as given**: the baseline stays as it is: Worklyn reference lrep-web `main` @ `5e92767`, hash `64e9c36b…d3c8`, 77 routes, 37 pages. The cause is most likely an ignore filter that dropped folders named `build`, `bin`, `dist`, `out`, `target` and `coverage`, so the CR-001 items are probably copy losses. **CR-002** covers D4 (`lrep/bin/lrep.mjs`, the CLI entry; 41 subcommands rebuilt from callers, 10 inferred; high impact) and D5 (`src/components/build/` NextStep and GateSteps; medium). Every contract operation and screen element that depends on D4 or D5 gets `x-open-question` "CR-002". **HARD CONDITION** in sprint-1-tasks and DEV-PLAN S1: before any sprint 1 work, the reference is refreshed without the folder filter, CR-001 and CR-002 are re-checked, and a new baseline hash is recorded. The build copies `lrep/` from the legacy and needs `lrep/bin`.
- **Effect**: closes **Q-BASELINE-FILTER**; raises **CR-002** (below); RISK-021 in the risk register.

#### AMB-013 — When to do the AMB-006 structure migration `[AMBIGUOUS→RESOLVED]` · `CQ3` · **FINAL (2026-12-17)**

| Candidate | Content |
|-----------|---------|
| **A** | **Defer the migration to skill 08 (structure migration), after the build** |
| B | A person runs the migration now, before G2 is signed, and the G1 §6 and G2 hashes are regenerated |

- **PM choice: A** — "PM picks A" (PM Neo Chanthy, planning chat, 2026-12-17).
- **Decision as given**: the AMB-006 migration of the flat documents (`docs/planning/`, `docs/requirements/`, `docs/design/`, `docs/security/`, `docs/renewal/`, `docs/gates/` and the state file `docs/.harness-state.yaml`) into `docs/features/lrep-web-renewal/` is **deferred to skill 08 (structure migration), after the build**. AMB-006 itself stays in force; only its timing changes. The move plan stays [MIGRATION-PLAN.md](../features/lrep-web-renewal/MIGRATION-PLAN.md).
- **Reason**: (1) Worklyn agent runs cannot move files (`git mv`, `mkdir`, `Move-Item` and `node` are refused; commit `2385ca3` and task 3ecb7f92 both hit this). (2) Moving the files after G2 is signed would change the paths and hashes of G2-bound documents, and by BR-051 that would void the G2 signature.
- **Binding paths**: until 08 runs, the **current paths are the binding paths** — for the G1 §6 re-confirmation, the G2 record, the state file and every link. 08 moves the files and then redoes the G1 and G2 hash tables over the new paths (a re-signature by the same signers, recorded as such).
- **Effect on 07**: VS-STATE, VS-MIG ×4 and VS-DRIFT-01 become **accepted WARNs** (cited as AMB-013) until 08 runs. They are not FAIL: the state file keeps its option D `sources` block until the same 08 commit rewrites it (moving it as it is would raise VS-SRC).

## G2-prep approvals 1–4 (PM, planning chat, 2026-12-17)

Recorded from the PM's own words in the planning chat; an agent only wrote them down. **These are not the G2 signature**: G2 waits for the PM + Architect signature in the G2 record.

| # | Approval | PM's words | Where it is recorded |
|---|----------|-----------|----------------------|
| 1 | PROJECT-PROPOSAL v1.1, with the line 14 fix (agents read the legacy only through the Worklyn reference under AMB-009; baseline 77 routes / 37 pages, CR-001) | "Approve v1.1, with the line 14 fix" | PROPOSAL approval history |
| 2 | G1 re-confirmed over the current hashes of its 16 documents | "Re-confirm G1" | G1 record §6 |
| 3 | EGRESS-20261216-01 confirmed with both fixes (§4 file list; §5 CR-002 and the sprint 1 task 0 condition) | "Confirm, with both fixes" | EGRESS-20261216-01 §6, §7 |
| 4 | All 21 screen designs accepted (screens option A); Legacy coverage accepted while CR-001 is open, re-checked at sprint 1 task 0, back to pending on a difference | "PM confirms Yes (approval 4 + push choice)" | screens README, each spec, G2 record §4 |

The "push choice" in approval 4: the PM pushes `dev` to GitHub themselves; the repository must be **private**. Agents never push.

#### AMB-014 — Approvals and the G2 record re-applied onto `dev` (process note) · **RECORDED (2026-12-18)**

- **What happened**: approvals 1–4 (commit `5ed053b`, branch `worklyn/task-3ecb7f92`) and the final G2 record with AMB-013 (commit `8edf4d8`, branch `worklyn/task-e9e9cf04`) stayed on unmerged task branches; `dev` kept the earlier, stale G2 draft.
- **Fix**: on **2026-12-18** both commits were re-applied onto `dev` by file edits (agent runs cannot merge): `8edf4d8` was built on the same base as `5ed053b` and contains all of it, so its content was taken, keeping the S1 lines `dev` had added since (CLAUDE.md / AGENTS.md Commands and Docs). The G2 record hash table was then recomputed over the files on `dev`.
- **Order of events**: S1-01, S1-02 and S1-05..07 (version pins, `backend/` skeleton and platform services) were merged into `dev` **after the PM's chat signature of G2 (2026-12-18) but before that signature was on file**. The G2 record stays **READY**, its §8 signature table empty and the state file G2 `approver: null`, until a person records the signature.
- **Not a decision**: an agent wrote this note; it approves nothing. The PM decides whether the S1 work stands as merged.

### Scale re-check result (skill 02 §5.9)

- 66 REQs (F 41 · NF 13 · C 12), no outside service, no DB, no regulatory requirement → **scale L kept**.

---

## PM answer sets D–G (2026-12-16)

Confirmed by PM Neo Chanthy on 2026-12-16. These are decisions, not gate approvals; gates are signed only by people in the gate records.

### Set D — Design (step 03)

- **Stack tie-break**: decided by decision D (ADR-001, Accepted 2026-12-14).
- **G2 signers**: PM + Architect (one person; samePerson WARN).
- **ADR-002 (security)** is required (AMB-008).
- **Sprint 1 task list**: confirmed at G2.
- **Test targets**: the harness defaults — 80 % line, 70 % branch coverage, E2E for the top 5 scenarios, load = 2 concurrent clients. TEST-PLAN adds: the parity layer runs against the frozen legacy baseline (RISK-019).

### Set E — Egress and security level

- **Egress region**: no data-residency requirement; the vendor's standard processing region is acceptable (internal, unregulated data).
- **Cross-validation at 05**: uses OpenAI Codex and needs its own egress record before any data is sent.
- **Security level**: confirmed by a person when skill 05 first runs.

### Set F — Deliverables (step 06)

- The seven skill 06 answers in the state file are confirmed, in English.
- The security audit includes ADR-002.
- The parity report is measured against the legacy baseline.

### Set G — Migration, profile and archiving

- **Migration approval**: the PM approved the document migration to the §5.3.1 layout (AMB-006) on 2026-12-16, including `git rm` of the empty `.gitkeep`-only folders (`docs/renewal`, `docs/reports`, root `mapping/`, root `reviews/`). The same is recorded in the migration note.
- **Profile**: `standard` confirmed; skill 08 fills the profile line of CLAUDE.md and AGENTS.md from the state file.
- **Archiving**: decided at the end of the project.

## Change requests

#### CR-001 — The legacy baseline is the Worklyn copy; the PM's local legacy is newer `[OPEN — re-check on refresh]`

- **PM decision (2026-12-16)**: "Use the Worklyn copy as the baseline now." The legacy baseline is the Worklyn reference project `lrep-web` **as it is**: **77** `src/app/api/**/route.ts` files and **37** `src/app/**/page.tsx` files.
- **Baseline**: 2026-12-16, 665 files, SHA-256 `64e9c36b31844f5e7b7fc6ec41bc0cdba0fd9f7a92754c4134920e525242d3c8`; full record in [EGRESS-20261216-01 §5](../security/EGRESS-20261216-01.md), the state file `legacy_baseline`, and RISK-019. Check on 2026-12-16: all **65** MVP route files of PROPOSAL appendix C (with `protect`) are present; of the 13 later routes, 12 are present and `build` is absent.
- **The 3 known differences** — `D:\Real Projects COOCON\irep-web\lrep-web` (78 routes, 39 pages) is newer:

  | # | File (in the local legacy, not in the baseline) | What it is | Effect on this phase |
  |---|------|-----------|-----------|
  | 1 | `src/app/api/build/route.ts` | Later route (AMB-004) | None — later routes are out of scope |
  | 2 | `src/app/(app)/build/page.tsx` | Later screen (Build) | None — later screens are out of scope |
  | 3 | `src/app/(app)/coverage/page.tsx` | The MVP **Legacy coverage** screen | In the baseline it is probably served by `src/app/(app)/[slug]/page.tsx`; the screen is designed from that and carries a CR-001 note |

- **Re-check rule**: when the Worklyn reference is refreshed, (1) recompute the baseline hash with the method in EGRESS-20261216-01 §5 and list every differing file; (2) re-check the 3 items above, the Legacy coverage screen design first; (3) any other difference is a new change request for the PM (CQ3); (4) re-stamp contracts and parity tables with the new hash only after the PM accepts the change.
- **Acceptance**: the **Legacy coverage** screen design carries a CR-001 note. **2026-12-17 (approval 4)**: the PM accepted it while CR-001 is open; it is re-checked at sprint 1 task 0 and goes back to pending if the re-check finds a difference. All other screens and contracts proceed on the baseline.
- **Closes**: Q-REFERENCE-STALE (the stale copy is now the chosen baseline, not a blocker).
- **Re-check note (2026-12-16, legacy analysis)**: the analysis found evidence that the 3 differences come from how the Worklyn copy was made, not from a newer legacy. See Q-BASELINE-FILTER below and [legacy-analysis §10](../features/lrep-web-renewal/mapping/legacy-analysis.md).
- **2026-12-17 (AMB-012)**: the baseline is kept; CR-001 is re-checked together with CR-002 as the HARD CONDITION before sprint 1 (sprint-1-tasks task 0).

#### CR-002 — Two more folders are missing from the baseline: D4 `lrep/bin/` and D5 `src/components/build/` `[OPEN — re-check on refresh; HARD CONDITION before sprint 1]`

- **PM decision (2026-12-17, AMB-012)**: "B: Keep the baseline, raise CR-002." The baseline stays Worklyn reference lrep-web `main` @ `5e92767`, SHA-256 `64e9c36b…d3c8`, 77 routes, 37 pages. Cause: most likely a copy filter that dropped every folder named `build`, `bin`, `dist`, `out`, `target` or `coverage` ([legacy-analysis §10.2](../features/lrep-web-renewal/mapping/legacy-analysis.md)).
- **The 2 differences**:

  | # | Missing from the baseline | What it is | Impact | Referenced by (baseline file:line) |
  |---|------|-----------|--------|------|
  | D4 | `lrep/bin/` — the `lrep` CLI entry `lrep/bin/lrep.mjs` | dispatch, argument parsing, `help`, and the writer of `.lrep/tool/**`, the `./.lrep/lrep` wrapper and the `.claude/` kit. The analysis rebuilt **41 subcommands from callers, 10 inferred** (legacy-analysis §7 B.5) | **High** — every route that runs `lrep` spawns it; REQ-F-API-002, REQ-F-SETUP-001/003 and the parity harness depend on it. The renewal build copies `lrep/` from the legacy (ADR-001) and needs `lrep/bin` | `package.json:22`; `src/lib/server/tool.ts:14,18,27`; `lrep/test/helpers.mjs:12` |
  | D5 | `src/components/build/` (at least `NextStep.tsx`, `GateSteps.tsx`) | the NextStep widget on the MVP "12 start questions" screen; GateSteps on the later CI/CD screen | **Medium** — NextStep's browser calls cannot be read; the page does not compile as copied | `src/app/(app)/renewal-start/page.tsx:6`; `src/app/(app)/ci-cd-pipelines/page.tsx:2` |

- **Marked with `x-open-question` "CR-002"** (2026-12-17; the list comes from legacy-analysis §3, §5, §6 and §7 B and was checked in the reference):
  - **D4, spawns `lrep/bin/lrep.mjs` directly**: `starting.json#setupCreate` (`init`, then `analyze`; `setup.ts:17,50,61,66`), `#setupJoin` (`init --update-tool`; `setup.ts:101`), `#setupHookInstall` (`hooks install`; `hook-install/route.ts:11`), `#setupUpdateTool` (`init --update-tool`; `tool.ts:40`); `agents-runs.json#runsStart` (command runs `gate|scan|analyze|check|status`, `status` inferred; `runs.ts:452`); `overview.json#nextDo` (kind `gate`; `next/route.ts:60`).
  - **D4, through an agent run** (`startAgentRun` calls `refreshToolIfStale`, which runs `lrep init <ws> --update-tool`; `runs.ts:280`, `tool.ts:51-54`): `agents-runs.json#runsStart` (agent branch), `#runQueueUpdate`, `#reviewsRecord` (follow-up run); `decide-specify.json#decisionAdviseAsk`, `#jobAsk`; `design.json#screensAction` (ask, design-group, redraw-all, pump), `#styleAction` (redesign).
  - **D4, compares against `lrep/bin`**: `platform.json#healthGet` (`toolStatus`, `health.ts:54`; `tool.ts:25-35`).
  - **D5**: `overview.json#nextGet` and `#nextDo`; the NextStep element of the [12 start questions](../features/lrep-web-renewal/design/screens/start-questions/spec.md) screen (spec §4.2 and mock).
  - Screen notes that name CR-002 for D4: [First-run Setup](../features/lrep-web-renewal/design/screens/first-run-setup/spec.md) §9 and [Setup & settings](../features/lrep-web-renewal/design/screens/setup-settings/spec.md).
  - The renewal-only view operations (AMB-010) are written by another task. Any of them that reads `toolStatus` or `journey` (both compare against `lrep/bin`) should carry CR-002 too.
- **Re-check rule (HARD CONDITION, before any sprint 1 work)**: (1) refresh the Worklyn reference with a copy made **without the folder filter**; (2) recompute the baseline hash with the method in EGRESS-20261216-01 §5, record it as the new baseline and list every differing file; (3) re-check CR-001 items 1–3 and CR-002 D4 and D5 (legacy-analysis §10.4): read `lrep/bin/lrep.mjs` and replace the `[inferred]` rows of §7 B.5; read `src/components/build/*` and add NextStep's calls to the "12 start questions" page; (4) update the affected contracts and screen specs, removing each CR-002 marker only when its behaviour is read; (5) any other difference is a new change request for the PM (CQ3); (6) re-stamp contracts and parity tables with the new hash only after the PM accepts the change. Recorded as task 0 in [sprint-1-tasks](../design/sprint-1-tasks.md) and in DEV-PLAN S1; risk RISK-021.
- **Closes**: Q-BASELINE-FILTER (answered by AMB-012).

#### Q-BASELINE-FILTER — the Worklyn copy is missing every folder named `build`, `bin` or `coverage` `[ANSWERED 2026-12-17 — AMB-012 (B), CR-002 raised]` · `CQ3`

- **Answer (PM, 2026-12-17)**: option **(B)** — keep this baseline and raise **CR-002** for D4 and D5 (see AMB-012 and CR-002 above). The record below is kept as raised.

- **Raised by**: Architect, task "Full legacy analysis of the reference (77 routes, 37 pages)", 2026-12-16. Details: [legacy-analysis §10](../features/lrep-web-renewal/mapping/legacy-analysis.md).
- **Finding**: the baseline has no folder named `build`, `bin`, `dist`, `out`, `target` or `coverage` anywhere. Its own test imports the missing build route (`src/app/api/__tests__/screens-legacy.routes.test.ts:29`), so that route existed at the baseline commit. CR-001 items 1–3 are therefore most likely copy losses, not newer legacy work (item 3, `coverage`, stays "probable": no test proves it).
- **Two new differences** (CR-001's re-check rule makes them a change request for the PM):
  - **D4** `lrep/bin/` (the CLI entry `lrep/bin/lrep.mjs`; `package.json:22`, `src/lib/server/tool.ts:14`): high impact. Every route that runs `lrep` spawns it. The analysis rebuilt 41 subcommands from callers (10 inferred).
  - **D5** `src/components/build/` (`NextStep`, `GateSteps`; `src/app/(app)/renewal-start/page.tsx:6`, `src/app/(app)/ci-cd-pipelines/page.tsx:2`): medium impact. The API calls of the NextStep widget on the MVP "12 start questions" screen cannot be read.
- **Options**: (A) refresh the Worklyn reference with a copy that keeps these folders, then run the CR-001 re-check (new hash; D4, D5 and CR-001 items 1–3 should resolve together); (B) keep this baseline and raise **CR-002** for D4 and D5, with `x-open-question` on every contract and screen that depends on them.
- **Until answered**: contracts and screens proceed on the current baseline, and anything that depends on D4 or D5 carries an open question.

#### Q-MVP-CALLS-LATER — MVP screens call 3 later routes `[ANSWERED 2026-12-17 — AMB-011 (A)]` · `CQ3`

- **Answer (PM, 2026-12-17)**: option **(A)** — hide the controls in the MVP; `preview`, `pieces` and `pieces/accept` stay later; MVP stays at 65 route files (see AMB-011). The record below is kept as raised.

- **Raised by**: Architect, legacy analysis, 2026-12-16 ([legacy-analysis §9.5](../features/lrep-web-renewal/mapping/legacy-analysis.md)).
- **Finding**: `GET`/`POST /api/preview` is called from Menu groups & scope and from the Epic detail page (`ComparePopup.tsx:90-91,98`). `POST /api/pieces` and `POST /api/pieces/accept` are called from Gates & signatures (`PiecesPanel.tsx:42,45,83`). All three routes are **later** (PROPOSAL appendix C, REQ-F-LATER-003).
- **Options**: (A) the MVP screen designs show these controls hidden or disabled, and the routes stay later (no contract); (B) move `preview`, `pieces` and `pieces/accept` to MVP (68 MVP routes; contracts and parity added).
- **Until answered**: the screen specs show the control with a note, and the contracts leave the three routes out.

#### Q-EPIC-MAP — REQUIREMENTS-SPEC §5.1 and DEV-PLAN §5 assign 4 route areas to different Epics `[OPEN — PM, optional]`

- **Finding**: `fs`/`files` (E-03 vs JOB-008), `team` (E-01 vs JOB-002), `reviews` (E-04 vs JOB-007) and `harness` (E-05/E-06 vs JOB-006). Same 65 routes; only the Epic label differs. The analysis and the contracts follow DEV-PLAN §5, with Files in JOB-008 ([legacy-analysis §9.2](../features/lrep-web-renewal/mapping/legacy-analysis.md)).
- **Ask**: align REQUIREMENTS-SPEC §5.1 at its next revision. This does not block contracts.

#### Q-W2-500 — the body of an unhandled 500 is not fixed by the legacy `[OPEN — Architect / QA, not blocking]`

- **Raised by**: Architect, task "Contracts W2", 2026-12-16 ([parity W2 §6](../features/lrep-web-renewal/mapping/contract-legacy-parity-w2.md); legacy-analysis OI-08).
- **Finding**: three W2 GETs can throw outside any try/catch and so return a Next.js framework 500: `files` (file removed between checks, `src/app/api/files/route.ts:16`), `health` (errors outside `computeHealthNow`'s local try blocks, `src/lib/server/health.ts:42-172`) and `legacy/search` (unreadable file, `src/lib/server/legacysearch.ts:38`). `legacy/file` returns 400 with the raw Node.js error message when the legacy root itself cannot be resolved (`lrep/lib/show.mjs:26`). The legacy fixes no body for the 500s, and the Node.js message text cannot be reproduced exactly in Java.
- **Proposal (not decided)**: Spring returns 500 in the same cases with `{ "error": "<message>" }`; the parity test compares status only for these 500s, and status plus the presence of `error` for the `legacy/file` root error. The other W3 routes with OI-08 behaviour follow the same answer.
- **Until answered**: the contracts list 500 with no body schema and an `x-open-question`.

#### Q-W2-WINPATH — Windows paths in `fs` and `files` `[OPEN — PM]` · `CQ3`

- **Raised by**: Architect, task "Contracts W2", 2026-12-16 (legacy-analysis OI-14; REQ-NF-COMPAT-001, TC-001-02).
- **Finding**: `LREP_FS_ROOTS` is split on `:` (`src/lib/server/fsbrowse.ts:14`), so a Windows drive path (`C:\…`) cannot be an extra root; every `allowedPath` caller (`fs`, `setup/suggest`, `setup/create`, `setup/open`, `setup/join`) is affected. `files` compares the `/`-normalised request path with `path.relative`, which returns `\` on Windows (`src/app/api/files/route.ts:12-14`), so nested allow-listed files may always give 404 there. The legacy's Windows behaviour is unverified.
- **Options**: (A) keep the legacy rule exactly (parity first) and record the Windows limits; (B) fix both for Windows in the renewal (`;` or the OS path separator for `LREP_FS_ROOTS`; separator-neutral comparison in `files`) — a deliberate difference that the parity table would then list.
- **Until answered**: the contracts keep the legacy rule (A) with an `x-open-question` on `fs` and `files`.

> **W3 contracts (2026-12-16)**: Q-W2-500 also covers these W3 operations: `start`, `next`, `activity`, `my-work`, `decisions/upcoming`, `jobs/check`, `runs`, `runs/{id}`, `runs/{id}/diff`, `runs/by-group` and `reviews` GET; `harness` GET and POST (raw message); `screens/reference` (bad escape). The ten questions below come from the W3 contracts ([parity W3 §6](../features/lrep-web-renewal/mapping/contract-legacy-parity-w3.md)). None of them changes a path, method, field, status or error text that the legacy fixes.

#### Q-W3-NEXTSTEP — the NextStep component is missing from the baseline `[OPEN — Architect / PM, not blocking]`

- **Raised by**: Architect, task "Contracts W3", 2026-12-16 (legacy-analysis D5).
- **Finding**: `src/app/(app)/renewal-start/page.tsx:6,21` imports `src/components/build/NextStep`, which is not in the baseline. The only citable caller of `POST /api/next` is `GatesBoard.tsx:49`, which posts the kinds accept-review, accept-contract, accept-screens, compare, gate, status, fill-drafts and sign. The kinds `pick`, `parity`, `save-pieces` and `accept-piece` have no baseline caller, and neither does a browser `GET /api/next`. The route and `nextstep.mjs` still fix the full shape, so no field is guessed.
- **Proposal (not decided)**: keep all 12 kinds in the contract, since the route accepts them. The "12 start questions" screen spec uses `GET /api/next` as its load call and carries a Rebuild note. Re-check on the CR-001 refresh.
- **Until answered**: `x-screen` names NextStep as missing, and `next` GET and POST carry an `x-open-question`.

#### Q-W3-UPCOMING-CALLER — no baseline screen uses `GET /api/decisions/upcoming` `[OPEN — PM / Architect, not blocking]`

- **Raised by**: Architect, task "Contracts W3", 2026-12-16.
- **Finding**: the route (`src/app/api/decisions/upcoming/route.ts:8`) is MVP, but nothing in `src/` calls it or `upcomingDecisions`; the only user is `lrep/test/upcoming-decisions.test.mjs:29`. legacy-analysis §9.5 said the Workflow page renders it on the server, and that is not the case. The missing NextStep (D5) may be the caller.
- **Options**: (A) keep the operation with no screen until D5 is resolved; (B) give it to a named MVP screen (e.g. Owner decisions) in that screen's spec.
- **Until answered**: `x-screen` reads "none in baseline", and the contract is unchanged.

#### Q-W3-MANIFEST — `jobs/{id}/status` writes a menu manifest to a file that is not traced `[OPEN — Architect, not blocking]`

- **Raised by**: Architect, task "Contracts W3", 2026-12-16 (legacy-analysis part 5, open item 6).
- **Finding**: when a piece plan exists, `src/app/api/jobs/[id]/status/route.ts:15` calls `writeMenuManifest` (`lrep/lib/pieces.mjs:247`). The file it writes has not been traced line by line. This is a side effect only: the response is the job doc.
- **Proposal**: trace it before S4 and record the path in the controller notes.
- **Until answered**: the operation carries an `x-open-question`.

#### Q-W3-CANCELTREE — cancelling a run kills only the direct child process `[OPEN — PM]`

- **Raised by**: Architect, task "Contracts W3", 2026-12-16 (legacy-analysis part 6, open items).
- **Finding**: `cancelRun` sends SIGTERM, then SIGKILL after 5 s, to the direct `claude`/`node` PID only. The spawn is not `detached`, so the process group is not killed (`src/lib/server/runs.ts:360,560-561`). Claude's tool sub-processes may outlive the cancel. On Windows only the single PID ends.
- **Options**: (A) keep the legacy behaviour: `Process#destroy`, then `destroyForcibly`, on the direct child; (B) kill the process tree (`ProcessHandle.descendants()`), a deliberate difference that the parity table would then list.
- **Until answered**: the contract keeps (A), and `runCancel` carries an `x-open-question`.

#### Q-W3-CMDNAME — `startCommandRun` accepts inherited JS property names `[OPEN — Architect / QA, not blocking]`

- **Raised by**: Architect, task "Contracts W3", 2026-12-16.
- **Finding**: the command name is checked with the JS `in` operator (`src/lib/server/runs.ts:438`). Names like `constructor` pass the check and then fail with a TypeError, giving 400 with the engine's message instead of `unknown command`.
- **Proposal (not decided)**: Spring accepts exactly `gate|scan|analyze|check|status` and returns 400 for everything else. The parity test compares only the status for these inputs.
- **Until answered**: `runsStart` lists 400 with an `x-open-question`.

#### Q-W3-COSTSUM — per-group `costUsd` is summed as a JS double `[OPEN — PM]`

- **Raised by**: Architect, task "Contracts W3", 2026-12-16 (STANDARD §5.6).
- **Finding**: `runs/by-group` adds each run's `costUsd` as an IEEE-754 double (`src/lib/server/run-summary.ts:34`). This is Claude spend in USD, a budget figure, not money movement. A BigDecimal sum can change the last digit in the JSON.
- **Options**: (A) keep the double for byte parity and record that §5.6 does not apply to spend figures (as with `runBudgetUsd`, OI-16); (B) sum in BigDecimal and compare `costUsd` within a tolerance.
- **Until answered**: the contract keeps the JSON number, with an `x-open-question` on `runsByGroup`.

#### Q-W3-REFDECODE — `screens/reference` decodes path segments twice `[OPEN — PM / skill 05]`

- **Raised by**: Architect, task "Contracts W3", 2026-12-16 (legacy-analysis part 5, open item 3).
- **Finding**: `src/app/api/screens/reference/[name]/[...path]/route.ts:23` calls `decodeURIComponent` on segments the framework has already decoded. `%2525` therefore ends up as `%`, and a bad escape after the first decoding throws outside any try/catch, giving a framework 500.
- **Options**: (A) copy the double decoding exactly; (B) decode once, a deliberate difference that the parity table would then list.
- **Until answered**: the contract keeps (A) and lists a 500 (Q-W2-500).

#### Q-W3-GROUPPROBE — `contracts/{group}` POST stats a path before the group id is checked `[OPEN — Architect / skill 05, not blocking]`

- **Raised by**: Architect, task "Contracts W3", 2026-12-16 (legacy-analysis part 5, open item 2).
- **Finding**: for save and responses, `src/app/api/contracts/[group]/route.ts:31-32` runs `statSync` on `contracts/<group>.openapi.json`, built from the unchecked `group`, before `lrep/lib/contract.mjs:131` validates the id. The probe only reads an mtime.
- **Proposal (not decided)**: keep the order, and let skill 05 decide whether Spring checks `^[a-z][a-z0-9-]{0,40}$` first. The response is the same either way.
- **Until answered**: the contract keeps the legacy order.

#### Q-W3-BODYSIZE — request size for `screens/style` reference-add `[OPEN — Architect, not blocking]`

- **Raised by**: Architect, task "Contracts W3", 2026-12-16.
- **Finding**: reference-add carries up to 300 files, as base64 or text, in one JSON body (`src/app/api/screens/style/route.ts:37`). `importReference` caps each file at 2 MB and the total at 15 MB (`lrep/lib/stylekit.mjs:229-230`). The route sets no explicit body limit.
- **Proposal (not decided)**: set Spring's request size limits so the same bodies are accepted (about 15 MB of files after base64), and test this in the parity run.
- **Until answered**: recorded on the operation; the fields are unchanged.

#### Q-W3-DESIGNWRITES — which files each `design` POST action writes `[OPEN — Architect, not blocking]`

- **Raised by**: Architect, task "Contracts W3", 2026-12-16 (legacy-analysis part 5, open item 6).
- **Finding**: the files written inside `lrep/lib/design.mjs`, `designdrafts.mjs` and `stackbrief.mjs` per action have not been traced line by line. The HTTP contract (request fields, response `designView`, status codes) does not depend on them.
- **Proposal**: trace them in S5 when the service layer is designed.
- **Until answered**: noted in the operation's `x-open-question`.

> **Screen designs 12–21 (2026-12-16)**: all 10 specs and mocks are drafted, acceptance pending PM; the index shows 21/21 drafted. All 65 `/api` rows match a contract operation. Items 16–30 below and six more `x-screen` callers in Q-SCREEN-XSCREEN are new, plus three non-blocking questions (Q-SCREEN-STANDARD-CHECK-1, Q-SCREEN-FIRST-RUN-SETUP-4, Q-SCREEN-FLOW-KEYBOARD) after Q-SCREEN-XSCREEN. Legacy coverage carries the CR-001 note (re-check against the newer `coverage/page.tsx` before the PM accepts it).

> **Screen designs 1–11 (2026-12-16)**: all 11 specs and mocks are drafted, acceptance pending PM ([screens index](../features/lrep-web-renewal/design/screens/README.md)). Every browser `/api` call in them matches a contract operation, except `/api/preview` (Q-MVP-CALLS-LATER). Q-W3-NEXTSTEP, Q-W3-UPCOMING-CALLER and Q-BASELINE-FILTER D5 are referenced, not changed. The two questions below are new.

#### Q-SCREEN-LOAD — server-rendered screen data with no contract read operation `[ANSWERED 2026-12-17 — AMB-010 (A)]` · `CQ3`

- **Answer (PM, 2026-12-17)**: option **(A)** — renewal-only, read-only `GET` operations under `/api/views/...` in `design/contracts/renewal-views.json` (see AMB-010). Item 17 needs none: AMB-011 hides the Pieces panel. The record below is kept as raised.

- **Raised by**: Frontend Developer, task "Screen designs 1–11", 2026-12-16.
- **Finding**: every legacy page is a server component (legacy-analysis §8). The browser never calls an API for the first view, and the 86 contract operations copy only the browser calls. The renewal is a React SPA backed by Spring (ADR-001), so each screen needs a read call for its first view. Many screens have one already: `settingsGet`, `modelsGet`, `healthGet`, `teamGet`, `myWorkGet`, `startGet`, `nextGet`, `securityGet`, `protectGet`, `securityLeadsGet`, `jobGet`, `reviewsGet` and `activityGet`. For the data below, **no contract operation returns it**. The detail is in each spec's §7 and §9.

  | # | ID in the spec | Screen | Data with no read operation (baseline source) |
  |---|----|--------|------|
  | 1 | Q-SCREEN-WORKFLOW-1 | Workflow | journey steps and the current step (`src/app/(app)/start-here/page.tsx:88`); also the top bar's step chip (`src/app/(app)/layout.tsx:20`) |
  | 2 | Q-SCREEN-STATUS-REPORT-1 | Status report, and the shell on every screen | dashboard data (`src/app/(app)/status/page.tsx:25`, `layout.tsx:16`): nav counts, project, blocking count, phases, metrics. The legacy has no `/api/dashboard` |
  | 3 | Q-SCREEN-STATUS-REPORT-2 | Status report | schedule strip (`status/page.tsx:33`); only the **later** `GET /api/schedule` returns it |
  | 4 | Q-SCREEN-MY-WORK-1 | My work | daily summary text and its cron line (`src/app/(app)/my-work/page.tsx:47-48`); `myWorkGet` returns only the items |
  | 5 | Q-SCREEN-MY-WORK-2 (not blocking) | My work | name and roles come only from `teamGet`, which also runs git checks (4 s timeouts) and returns member e-mails (ADR-002 PII) that this page does not show |
  | 6 | Q-SCREEN-SETTINGS-1 | Setup & settings | names of the auth variables that are present (`src/app/(app)/settings/page.tsx:26`), settings file path (`:66`), `canCopy` (`:79`), workspace path fixed by env (`:21,48`) |
  | 7 | Q-SCREEN-TEAM-1 | Team & sharing | agent spend card (`src/app/(app)/team/page.tsx:22`, `spend()`); `teamGet` has no spend, `runsByGroup` splits by group only (see also Q-W3-COSTSUM) |
  | 8 | Q-SCREEN-MENU-GROUPS-SCOPE-1 | Menu groups & scope | groups, inventory counts, frameworks, scope rows, work by group (`src/app/(app)/menu-groups/page.tsx:23,63,68`) |
  | 9 | Q-SCREEN-MENU-GROUPS-SCOPE-2 | Menu groups & scope (detail) | the measurement document `mapping/analysis/measure/{id}.md` (`src/app/(app)/menu-groups/[id]/page.tsx:18,23`); `GET /api/files` does not allow that path (`src/app/api/files/route.ts:7`) |
  | 10 | Q-SCREEN-ROUTES-CALL-CHAINS-1 | Routes & call chains | inventory view, legacy architecture, older scan result (`src/app/(app)/legacy-analysis-results/page.tsx:18-22`) |
  | 11 | Q-SCREEN-RISKS-SECURITY-1 | Risks & security | legacy pattern risks, the latest code-rules gate, npm audit counts, groups confirmed (`src/app/(app)/security-compliance-audit/page.tsx:47-59`) |
  | 12 | Q-SCREEN-OWNER-DECISIONS-1 | Owner decisions (list and detail) | decision list, out-of-scope decisions, one decision with its text, impact, suggested answer and answer check (`src/app/(app)/unknowns-and-decisions/page.tsx:14-36`, `[id]/page.tsx:17-37`) |
  | 13 | Q-SCREEN-EPICS-JOBS-1 | Epics & jobs (list) | the Epic list with progress, evidence, live work and the G2 state (`src/app/(app)/business-jobs-explorer/page.tsx:31-48,76-82`); there is no `GET /api/jobs` |
  | 14 | Q-SCREEN-EPICS-JOBS-2 | Epics & jobs (detail) | the legacy coverage banner (`business-jobs-explorer/[id]/page.tsx:30,36-40`); same root as the Legacy coverage screen (CR-001 item 3) |
  | 15 | Q-SCREEN-EPICS-JOBS-3 | Epics & jobs (detail) | the out-of-scope message (`[id]/page.tsx:29`) and "Agent runs on this Epic" with review verdicts (`[id]/page.tsx:55-72`) |
  | 16 | Q-SCREEN-LEGACY-COVERAGE-1 | Legacy coverage | the legacy coverage matrix `coverage(ws, group)` (`lrep/lib/coverage.mjs:83-149`). The baseline page is only the `[slug]` placeholder (`src/app/(app)/[slug]/page.tsx:13-27`), but REQ-F-COV-001 and the newer `coverage/page.tsx` (CR-001 item 3) need a read operation; same root as item 14 |
  | 17 | Q-SCREEN-GATES-SIGNATURES-1 | Gates & signatures | Pieces panel data `piecesOverview(p.ws)` and its show condition `loadMapAnalysis(p.ws)?.confirmed` (`src/app/(app)/gates/page.tsx:22`). `gatesGet` has neither; only the later `GET /api/pieces` (`src/app/api/pieces/route.ts:9-13`) returns it (Q-MVP-CALLS-LATER) |
  | 18 | Q-SCREEN-TARGET-ARCHITECTURE-1 | Target architecture | status of `docs/renewal/architecture.md` (missing / invalid / status / draft, via `loadArchitecture`) and its body without frontmatter (`src/app/(app)/target-architecture-draft/page.tsx:16,22,26`; `lrep/lib/workspace.mjs:358-364`). `filesDownload` serves only the raw file (Q-W2-WINPATH applies) |
  | 19 | Q-SCREEN-SCREEN-DESIGNS-1 | Screen designs (list) | modern-style card `screenStyle` → `{style, modernAvailable}` (`src/app/(app)/screens/page.tsx:52`; `lrep/lib/screens.mjs:645-655`); only inside the heavy `styleGet` |
  | 20 | Q-SCREEN-SCREEN-DESIGNS-2 | Screen designs (list) | queue resume on page load and its `{waiting, error}` (`screens/page.tsx:29-30,50`; `src/lib/server/screen-queue.ts:102-106`). Only POST `pump` returns it; until answered the spec posts `pump` when the page opens |
  | 21 | Q-SCREEN-SCREEN-DESIGNS-3 (minor) | Screen designs (list) | `parallelScreenRuns()` in the DesignGroupButton tooltip (`screens/page.tsx:79`; `screen-queue.ts:13`) |
  | 22 | Q-SCREEN-API-CONTRACTS-1 | API contracts (list) | contract list `contractList` in `workOrder` order (`src/app/(app)/contracts/page.tsx:19-20`; `src/lib/server/contracts.ts:37-43`) |
  | 23 | Q-SCREEN-API-CONTRACTS-2 (minor) | API contracts (detail) | out-of-scope card vs "Page not found" (`contracts/[group]/page.tsx:18-25`; `lrep/lib/workspace.mjs:267-271`); `contractGet` answers both with 404, told apart only by message text |
  | 24 | Q-SCREEN-AGENT-CONSOLE-1 | Agent console | Claude Code check (`bin`, `version`, `error`) for the "Agent runs are off" banner (`src/app/(app)/console/page.tsx:15-16`; `src/lib/server/claude-version.ts:7-21`); `healthGet` has the version only in free-text `detail` |
  | 25 | Q-SCREEN-AGENT-CONSOLE-2 | Agent console (also Epic detail) | workspace `project.mode === 'evolve'`, which picks the first suggestion card and the Edit-mode footer (`console/page.tsx:14`; `AgentConsole.tsx:152,216`) |
  | 26 | Q-SCREEN-RUNS-MONITOR-1 | Runs monitor (detail) | review panel data: target Epic, latest review, artifact sentence, `computeState().next`, agents-enabled flag (`src/app/(app)/runs/[id]/page.tsx:39-46`); `reviewsGet` looks up only by kind/target |
  | 27 | Q-SCREEN-RUNS-MONITOR-2 | Runs monitor (detail) | the run's team run-log entry, which decides the share card (`runs/[id]/page.tsx:43-45`; `lrep/lib/runlog.mjs:26`) |
  | 28 | Q-SCREEN-RUNS-MONITOR-3 (minor) | Runs monitor (detail) | whether the run's copy folder still exists (`runs/[id]/page.tsx:36`; `lrep/lib/worktree.mjs:86-88`); `runGet` already returns `copy` and `merge` |
  | 29 | Q-SCREEN-FIRST-RUN-SETUP-1 | First-run Setup | whether each recent workspace is still valid and whether a workspace is open (`src/app/setup/page.tsx:14,22`; `src/lib/server/config.ts:15,22-27`); `settingsGet` returns neither |
  | 30 | Q-SCREEN-FIRST-RUN-SETUP-2 | First-run Setup | default name: `LREP_USER`, then `settings.userName`, then `git config user.name` (`src/app/setup/page.tsx:22`; `src/lib/server/who.ts:4-6`); `settingsGet` has only `settings.userName` and a boolean (limited PII, ADR-002) |

- **Options**: (A) add read-only `GET` operations for these view models (new routes with no legacy route, so they are a deliberate addition that the parity table lists as "renewal-only, no legacy route", with the response shape taken from the legacy view function); (B) extend existing GETs where they fit (e.g. items 4, 6, 15 into `myWorkGet`, `settingsGet`, `jobGet`), which changes those legacy JSON shapes; (C) serve these first views from Spring as rendered data in the page shell, with no new JSON API.
- **Recommendation**: (A). It keeps all 86 legacy operations byte-identical and puts the additions in one visible list.
- **Until answered**: the specs keep what the user sees exactly as in the legacy. They name the load call where one exists and mark the others "GAP: no contract operation". The contracts are unchanged. The design must have an answer before G2 is signed, because without it these screens cannot be built.

#### Q-SCREEN-XSCREEN — `x-screen` lists miss a few nested callers `[CLOSED 2026-12-17 — callers added]`

- **Closed (Architect, task "Renewal-only read endpoints", 2026-12-17)**: every caller below was added to the `x-screen` lists of `runsList`, `runsStart`, `runDiff`, `runRevert` (agents-runs.json), `designGet`, `screensAction` (design.json), `activityGet` (overview.json) and `settingsGet` (platform.json). Only `x-screen` changed: no path, method, field, status or error text. The record below is kept as raised.

- **Raised by**: Frontend Developer, task "Screen designs 1–11", 2026-12-16.
- **Finding**: the operations are correct, but some callers found by the screen specs are not named in `x-screen`. `runDiff` and `runRevert` list only `runs/[id]`, but DecisionAdvisor's RunTranscript on the Owner decisions detail page also shows DiffView (Q-SCREEN-OWNER-DECISIONS-2). `runsList`/`runsStart` cover ScreenPreview, InventoryExplorer, RoutesExplorer and SecurityLeads only through "and others" (Q-SCREEN-MENU-GROUPS-SCOPE-3).
- **Added by "Screen designs 12–21"**:
  - Q-SCREEN-STACK-PLANS-1: `designGet` says "none in baseline"; Stack & plans (`src/app/(app)/design/page.tsx`) is its caller in the renewal.
  - Q-SCREEN-TARGET-ARCHITECTURE-2: `runsList`/`runsStart` cover `target-architecture-draft/page.tsx:25` only through "and others".
  - Q-SCREEN-SCREEN-DESIGNS-4: `screensAction` says `pump` has no baseline caller, but `BulkScreenActions.tsx:36` ("Start now") posts it.
  - Q-SCREEN-API-CONTRACTS-3: `activityGet` also feeds the API contracts list's live chips and auto-refresh (`src/app/api/activity/route.ts:13`); x-screen names only the TopBar.
  - Q-SCREEN-AGENT-CONSOLE-3: `runDiff`/`runRevert` should also name `console/page.tsx:16 → AgentConsole.tsx:169 → RunTranscript.tsx:130`.
  - Q-SCREEN-FIRST-RUN-SETUP-3: `settingsGet` does not list `src/app/setup/page.tsx:13`.
- **Proposal**: add these callers to `x-screen` at the next contract revision. No path, method, field or status changes.

#### Q-SCREEN-STANDARD-CHECK-1 — Standard check version and exceptions `[OPEN — PM, not blocking]`

- **Raised by**: Frontend Developer, task "Screen designs 12–21", 2026-12-16.
- **Finding**: REQ-F-STD-001 says the check runs against coach v1.20 and shows approved exceptions as WARN. The baseline checks a fixed list for harness version 1.5 and has no exception handling (`lrep/lib/harness.mjs:23,118`). The screen design follows the legacy.
- **Needed**: confirm whether REQ-F-STD-001 changes the legacy behaviour (a CR) or the requirement text follows the legacy.

#### Q-SCREEN-FIRST-RUN-SETUP-4 — no loading or error view outside the shell `[OPEN — PM, not blocking]`

- **Raised by**: Frontend Developer, task "Screen designs 12–21", 2026-12-16.
- **Finding**: `/setup` is outside `(app)`, and the baseline has no root `loading.tsx` or `error.tsx`, so a render error shows the Next.js built-in page. The mock draws neither.
- **Needed**: choose what the rebuild shows (proposal: reuse the `(app)` error and loading texts without the shell).

#### Q-SCREEN-FLOW-KEYBOARD — Flow map links need a mouse `[OPEN — PM, not blocking]`

- **Raised by**: Frontend Developer, task "Screen designs 12–21", 2026-12-16.
- **Finding**: on Screen designs › Flow (`/screens/flow`), drawing a link between screens works only by mouse drag, with no keyboard way (WCAG 2.1.1). "Follow the legacy exactly" and WCAG 2.1 AA conflict here.
- **Needed**: PM decision whether the rebuild adds a keyboard way (e.g. a "Link to…" select) with no visual change to the mouse path. Recorded for skill 05.

## Closed — contract and screen access (2026-12-16)

> **2026-12-16 — AMB-009 (S1 exception, PM Neo Chanthy, signed as PM and InfoSec; samePerson WARN)**: agents may read the original `lrep-web` through the Worklyn reference project, citing file:line only and never copying flagged or secret-looking values; gitleaks (L1) stays on. Per the PM, this **closes Q-CONTRACT-ACCESS and Q-SCREEN-ACCESS** below. **CR-001** makes the Worklyn copy the baseline, which closes **Q-REFERENCE-STALE**.

#### Q-REFERENCE-STALE — the Worklyn reference copy of lrep-web is out of date `[CLOSED 2026-12-16 by CR-001]`

- **Raised by**: Frontend Developer agent, task "Screen designs 1–11" (2026-12-16, after AMB-009). The W3 contracts task found the same thing the same day.
- **Check** (file search in the Worklyn reference project, read-only): `src/app/api/**/route.ts` = **77** (current legacy: 78); `src/app/api/build/route.ts` **missing**; `src/app/**/page.tsx` = **37** (current legacy: 39), so `(app)/build` and `(app)/coverage` are missing.
- **Re-checked** 2026-12-16 by task "Screen designs 12–21" (after AMB-009): unchanged. The reference copy's last commit is `5e92767` (2026-12-14 08:28 +0700); 77 routes, no `api/build`, 37 pages, no `(app)/build` or `(app)/coverage`. Screens 12–21 not drafted.
- **Effect**: the brief says to stop on a stale copy. 0 of 65 MVP route files contracted, no `design/contracts/` folder exists, so no screen API call can be matched to a contract operation. 0 of 21 screens drafted.
- **Needed from the PM**: (1) refresh the lrep-web reference project in Worklyn so it matches `D:\Real Projects COOCON\irep-web\lrep-web` (78 routes, 39 pages); (2) re-run the contract tasks (W2, W3), then the screen tasks (1–11, 12–21); (3) the location question in Q-SCREEN-ACCESS item (3) still stands.

#### Q-CONTRACT-ACCESS — agent sessions cannot read the masked legacy copy `[CLOSED 2026-12-16 by AMB-009]`

- **Raised by**: Architect agent, task "W3 contracts" (the same block stopped W2).
- **Problem**: every contract operation needs `x-source` as a masked-copy file:line, and every parity table needs `sourceSig` from `lrep-web-scan/.lrep/protect.json`. Worklyn agent sessions can open only the worktree and the reference folder. The reference folder is the **unmasked** `lrep-web`, which EGRESS rule S1 forbids reading. Opening `lrep-web-scan/.lrep/legacy-safe/` is refused.
- **Effect**: 0 of 65 MVP route files contracted (W2 0/28, W3 0/37). There are no parity tables and no G2 contract evidence yet.
- **Options for the PM**: (A) attach `lrep-web-scan/.lrep/legacy-safe` and `protect.json` as the Worklyn reference project in place of `lrep-web` (recommended); (B) copy the masked tree into a read-only folder in the renewal repo, after an EGRESS check that `verify.clean` is true; (C) give a written S1 exception to read `lrep-web` (not recommended).
- **Also open**: where the contracts go.
- **Answer (PM, 2026-12-16)**: option **(C)**, the written S1 exception — AMB-009, [EGRESS-20261216-01](../security/EGRESS-20261216-01.md). Agents read `lrep-web` through the Worklyn reference, cite `file:line` only, never copy flagged values; gitleaks L1 stays on. `x-source` cites the reference file:line, and parity tables are stamped with the legacy baseline hash (CR-001) in place of `sourceSig`. Contract location: `design/contracts/` (AMB-006).

#### Q-SCREEN-ACCESS — screen designs 1–11 blocked; the masked copy does not exist `[CLOSED 2026-12-16 by AMB-009; location item (3) still open]`

- **Raised by**: Frontend Developer agent, task "Screen designs 1–11 of 21" (2026-12-16).
- **New finding**: `D:\Real Projects COOCON\irep-web\` contains only `lrep-web`, `lrep-web-renewal` and `lrep-web-master.zip`. There is **no `lrep-web-scan` folder**, so there is no `.lrep/legacy-safe/` and no `protect.json`. Option A of Q-CONTRACT-ACCESS therefore needs a step first: someone must run `lrep protect` on the legacy so the masked copy exists and `verify.clean` is true.
- **Effect on screens**: every spec item needs a masked-copy `file:line`, and the mock needs the design tokens and Tailwind preset cited from the masked copy. Without the copy that would mean guessing, or reading the unmasked `lrep-web` (forbidden by S1). With 0 contract operations, no API call can be matched either. 0 of 11 screens designed. The index is in [docs/design/screens/README.md](../design/screens/README.md), with all 21 rows marked "acceptance: pending PM".
- **Screens 12–21 (same day, task "Screen designs 12–21 of 21")**: re-checked; nothing has changed. `lrep-web-scan` still does not exist, the only Worklyn reference is still the unmasked `lrep-web` (it has no `.lrep/legacy-safe/`), and the repository holds no contract file. Screens 12–21 are blocked for the same reasons, so the index shows **0/21 drafted**, not 21/21. Nothing is accepted.
- **Needed from the PM**: (1) create the masked copy (`lrep protect`) and attach `lrep-web-scan/.lrep/legacy-safe` + `protect.json` to the Worklyn project as a reference in place of `lrep-web`; (2) re-run the W2/W3 contract tasks, then this task; (3) confirm one location for `design/screens/` (current `docs/design/screens/`, or `docs/features/lrep-web-renewal/design/screens/` after the AMB-006 migration). The brief says `design/contracts/` under `docs/features/lrep-web-renewal/` (AMB-006). That folder doesn't exist yet, and CLAUDE.md option D says the repo has no `docs/features/`. The PM should confirm one location.
- **Answer (PM, 2026-12-16)**: items (1) and (2) are answered by the **S1 exception** (AMB-009, [EGRESS-20261216-01](../security/EGRESS-20261216-01.md)): no masked copy is needed; agents read the Worklyn reference directly, and the design tokens and Tailwind preset are cited from it (`design/tokens.json`, `design/tailwind.preset.cjs`). The baseline is the Worklyn copy (CR-001). Item (3), the folder location, is not part of this answer and stays with the AMB-006 migration.
