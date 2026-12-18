# Standard Validation Report — 2026-12-17 (re-run)

> **Skill**: `/coach:07-validate-standard` (coach `harness_version` 1.20.7), read-only for the judgement. Fixes were made **before** this run by the same task, not by 07 (skill 07 §5).
> **Target**: `lrep-web-renewal`, branch `worklyn/task-3ecb7f92` (base `dc6c34a`) plus this task's changes: PM approvals 1–4 recorded, G1 §6, EGRESS-20261216-01 §4/§5, 21 screen acceptances, CLAUDE.md/AGENTS.md/README, MIGRATION-PLAN.md.
> **Run by**: Architect agent, task "Record PM approvals 1–4, apply the fixes, re-run 07, regenerate the G2 record".
> **Supersedes**: [standard-validation-20261217.md](standard-validation-20261217.md) (first run, same day). That report stays as history.
> **Amended 2026-12-17 (AMB-013)** by task "Record AMB-013 (migration deferred to 08) and finalise the G2 record for signature": the PM deferred the AMB-006 file migration to skill 08 after the build ("PM picks A"). VS-STATE, VS-MIG ×4 and VS-DRIFT-01 move to the **accepted WARN list**, citing AMB-013. No finding was re-judged and no WARN was lowered to PASS; only the acceptance column changed. The same task re-checked VS-G1-HASH and VS-ATTR-01 (still cleared, see below). The judgement itself was not re-run.

## Summary

| Item | Value |
|------|----|
| Mode | **Project** (`docs/`, project outputs, coach plugin installed; no `.claude-plugin/plugin.json` here) |
| Total | **85 / 100** (layer 3, reference only) |
| Verdict | **WARN** — **FAIL 0** |
| Blocking issues (FAIL) | **0** |
| Warnings (WARN) | **9, all accepted**: 4 by earlier PM decisions (C2, AMB-007, AMB-009, samePerson) + **5 by AMB-013** (VS-STATE, VS-MIG ×4: the AMB-006 file moves are deferred to skill 08) |
| Cleared since the first run | **VS-G1-HASH**, **VS-ATTR-01**, **VS-DRIFT-01** (VS-DRIFT-01 is also on the AMB-013 accepted list in case the CLAUDE.md/AGENTS.md layout text drifts from the flat paths again before 08) |
| Open, not accepted | **none** |
| Notes | 8 |

## Layer 1 — machine check (§2.0)

**`validate-standard.js` was NOT run in this session.** The script sits at `D:/Real Projects COOCON/harness-standards-lastest/scripts/validate-standard.js`, outside the directories this agent session may open, and the session also refuses `node`. Per skill 07 §2.0 this is stated, not hidden: the verdict below rests on the checks listed here and on reading the files, not on the script. **A person should run the script on `dev` before signing G2.** Expected output, from the first run and the files as they stand: FAIL 0; WARN VS-STATE and VS-MIG ×4 unchanged, because no file moved (accepted under AMB-013).

Checks that did run in this session:

| Check | Command | Result |
|---|---|---|
| G1 bound hashes | `tr -d '\r' < <file> \| sha256sum` for the 16 files of G1 §1 (method checked: equals `git show HEAD:<file> \| sha256sum` on an unchanged file) | 16 fresh hashes recorded in G1 §6; **14 / 16 changed** since 2026-12-14 (the first run said 16 / 16; `EGRESS-20261214-01.md` and `JOB-002-starting.md` still match). PM re-confirmed: "Re-confirm G1" |
| CLAUDE.md ↔ AGENTS.md §2 | `sed -n` of each §2 block, CR stripped, `sha256sum` | identical (`3115d1fa…612d` both) |
| Contract operations | count of `"operationId"` in `design/contracts/*.json` | 86 legacy (8 + 13 + 14 + 7 + 12 + 17 + 13 + 2) + 23 renewal-only (`renewal-views.json`) = 109 |
| Contracts, mapping, design docs unchanged by this task | `git diff --stat HEAD -- design/contracts mapping docs/design` | no change (parity 65/65, 86/86, 0 differences stands) |
| Screen acceptance | search of `design/screens/**/*.md` for "pending PM" | 0 left; 21 / 21 specs carry the 2026-12-17 acceptance line |
| TEST-PLAN attribution | read `docs/design/TEST-PLAN.md:8` | present ("Skill: `03-draft-dev-plan` … STANDARD §5.9 attribution"), added by commit `2385ca3` |
| Secret scan | `gitleaks dir .` | **not run**: the session refuses it. This task added no value from the legacy and no secret (only `file:line`, SHA-256 hashes and quoted PM words). See NOTE VS-N-01 |
| Legacy baseline hash | EGRESS-20261216-01 §5 method | **not re-run** (the session refuses the pipeline). The first run recomputed it today: identical (`64e9c36b…d3c8`). The reference is read-only and was not touched |

**AMB-013 amendment — re-checks (2026-12-17)**:

| Check | Command | Result |
|---|---|---|
| VS-G1-HASH still cleared | `tr -d '\r' < <file> \| sha256sum` for the 16 documents of G1 §6 | all 16 equal the G1 §6 values (16 / 16 match) |
| VS-ATTR-01 still cleared | read `docs/design/TEST-PLAN.md:8` | attribution line present |
| Screen acceptance | search of `design/screens/**/spec.md` for "pending PM" | 0; 21 / 21 accepted 2026-12-17 (Legacy coverage conditional on CR-001) |

## Score

| Dimension | Score | Basis |
|------|------|------|
| Completeness | 19 / 20 | All G2 inputs exist and the 21 screens are accepted; PROPOSAL v1.1 approved; EGRESS-20261216-01 confirmed; Q-SCREEN-LOAD, Q-MVP-CALLS-LATER, Q-BASELINE-FILTER answered (AMB-010..012). CR-001/CR-002 open by decision |
| Traceability | 14 / 15 | REQ-IDs on every screen; `x-source`/`x-target`/`x-screen` on 86/86 + 23 view operations; EGRESS §4 now lists every pre-AMB-009 read as `file:line` |
| Security | 17 / 20 | `security` block complete; ADR-002; threat model; S1 exception confirmed with its conditions. gitleaks not run in this session; L1 hook not installed in this clone; L2 CI planned (S1-04) |
| Performance / automation | 6 / 10 | validator and gitleaks could not run here; hashes by `sha256sum` |
| Readability / docs | 14 / 15 | CLAUDE.md/AGENTS.md §6 and README now describe AMB-006 and the real state of the migration |
| Standard compliance | 7 / 10 | §5.3.1 migration pending (VS-MIG, VS-STATE); deferred to 08 by AMB-013 |
| Test / verification | 8 / 10 | TEST-PLAN complete; parity 0 differences; no code yet |
| **Total** | **85 / 100** | |

## Findings

| Grade | ID | Location | Finding | Recommended action |
|------|----|------|------|-----------|
| WARN (accepted, AMB-013) | VS-STATE | `docs/.harness-state.yaml` | Still repo-level; `docs/features/lrep-web-renewal/.harness-state.yaml` does not exist. Accepted by the PM until skill 08 runs the structure migration after the build (AMB-013, "PM picks A"). | 08 runs [MIGRATION-PLAN.md](../MIGRATION-PLAN.md) §1 and §3 (rewrite `sources` in the same commit, or it becomes FAIL VS-SRC). No action before then |
| WARN (accepted, AMB-013) | VS-MIG | `docs/planning/` | Flat output outside the feature folder. Accepted until 08 (AMB-013). | 08: MIGRATION-PLAN §1 |
| WARN (accepted, AMB-013) | VS-MIG | `docs/requirements/` | Same. Accepted until 08 (AMB-013). | Same |
| WARN (accepted, AMB-013) | VS-MIG | `docs/design/` | Same. Accepted until 08 (AMB-013). | Same |
| WARN (accepted, AMB-013) | VS-MIG | `docs/security/` | Same. Accepted until 08 (AMB-013). | Same |
| WARN (accepted, AMB-013) | VS-DRIFT-01 | `CLAUDE.md`, `AGENTS.md` §6; `README.md` | Cleared in this run (the text describes AMB-006 and the true migration status). Listed as accepted under AMB-013 because, until 08 runs, the documented target layout and the real flat paths differ by decision; the text says so. | Keep §6 and the Docs lists pointing at the current (binding) paths until 08 |
| CLEARED | VS-G1-HASH | `docs/gates/G1-2026-12-14.md` §6 | PM re-confirmed G1 over fresh LF hashes of the 16 documents at their current paths: "Re-confirm G1". Re-checked by the AMB-013 task: 16 / 16 still equal. | None now. 08 redoes §6 after the migration moves these files |
| CLEARED | VS-ATTR-01 | `docs/design/TEST-PLAN.md:8` | §5.9 attribution present (commit `2385ca3`). | None |
| WARN (accepted) | VS-C2 | state file header; questions-log C2 | Kit copied into each workspace (§5.3.1 rule 4 exception) | Accepted by the PM. No action |
| WARN (accepted) | VS-AMB-007 | all documents | English headings; coach templates use Korean headings | Accepted by the PM. No action |
| WARN (accepted) | VS-AMB-009 | `docs/security/EGRESS-20261216-01.md` | S1 exception: agents read the unmasked legacy through the Worklyn reference | Accepted by the PM + InfoSec; confirmed again 2026-12-17 ("Confirm, with both fixes"). No action |
| WARN (accepted) | VS-SAMEPERSON | G1 §4/§6; EGRESS §7; G2 signers | One person signs as PM, Architect and InfoSec | Accepted by the PM. No action |
| NOTE | VS-N-01 | git hooks of this clone; this session | No L1 `pre-commit` gitleaks hook in this Worklyn clone, and this session could not run `gitleaks`. STANDARD: L1 hook required before skill 04 | **Before the PM pushes `dev`: run `gitleaks dir .` (or `gitleaks git`) on `dev`**; install the L1 hook in every clone before skill 04. Never `--no-verify` |
| NOTE | VS-N-02 | `.github/workflows/` (absent) | L2 CI planned as sprint 1 task S1-04; L3 not applicable before G3 | Check at the first sprint 1 PR |
| NOTE | VS-N-03 | `docs/design/sprint-1-tasks.md:20`; `docs/design/threat-model.md:49` | Two known gitleaks false positives (REQ-IDs side by side) | A person may add the fingerprints to `.gitleaksignore` |
| NOTE | VS-N-04 | state file `security` | `catalog_version`, `confirmed_by`, `confirmed_at` null until 05 runs; no schema FAIL | None |
| NOTE | VS-N-05 | `docs/design/DEV-PLAN.md:3`, `TEST-PLAN.md:3` | Frontmatter points to `docs/gates/approvals.json` (the product's record, absent here) | Point it to the G2 record at the next revision (changes the G2 hash — do it together with the 08 migration) |
| NOTE | VS-N-06 | `CLAUDE.md:24` | `활성 프로파일` `[보류]` until skill 08 runs | 08 fills it |
| NOTE | VS-N-07 | migration timing | The migration changes paths and link text of G1- and G2-bound documents, so it changes their hashes. **AMB-013**: it runs in 08 after the build, so G2 is signed over the current paths and re-signed by the same signers over the new hash table after 08 | 08 |
| NOTE | VS-N-08 | `docs/renewal/jobs/`, `docs/gates/` | Also flat (Epics JOB-001..008, the G1 record). The script reports only the standard folder names; they are in MIGRATION-PLAN §1 | Same migration (08) |

Not found (checked by reading): FAIL conditions of §3 — G1/G2/G3 declared in `gates`; destructive-operation approval policy present (`CLAUDE.md` §5); `regulated: false`, so no regulated downgrade; `security` block complete (both switches declared, non-null); no CVSS finding (05 not run); no copied harness assets; no old two-line footer in CLAUDE.md/AGENTS.md; both have `## 1. 하네스 정본 위치` and `## 2. 프로젝트 특이사항`.

### Why VS-MIG and VS-STATE are not fixed (AMB-013)

The first version of this re-run was asked to finish the AMB-006 migration. This agent session refuses every shell write: `git mv`, `mkdir`, `Move-Item`, `node` ("requires approval"; no person approves in a Worklyn run), and the file-edit tools cannot rename or delete. Copying files without deleting the originals would leave two state files and two copies of every gate-bound document, which is worse than the WARN. The earlier task "Finish the §5.3.1 migration" hit the same wall (commit `2385ca3` changed only TEST-PLAN). The PM then chose **AMB-013 option A** ("PM picks A"): defer the migration to skill 08 after the build, because agent runs cannot move files and moving the files after signing would void G2 (BR-051). Until 08 runs, the current paths are the binding paths. The exact moves and link rules are in [MIGRATION-PLAN.md](../MIGRATION-PLAN.md).

## Gate Decision

- G1 entry: **N/A** (approved 2026-12-14; **re-confirmed 2026-12-17**, G1 §6).
- G2 entry: **YES — FAIL 0, no unaccepted WARN.** The G2 record ([`reviews/gates/G2-draft.md`](gates/G2-draft.md)) is final for signature and every precondition is met (approvals 1–4; AMB-013 for the migration). Signing is for the PM and the Architect only. **Recommended before signing**: re-check the hashes and run `validate-standard.js` and `gitleaks` on `dev`.
- G3 entry: **N/A** (later cycle).

## Notes

- seed.yaml / bootstrap flow is not used.
- No WARN was lowered. The 5 WARNs that were open are now accepted by the PM's AMB-013 decision, cited per finding.

---

*Evidence footer (STANDARD §5.9)*: `/coach:07-validate-standard` re-run 2026-12-17 by the Architect agent; layer 1 script **not run** (outside the session's allowed directories); checks run: `sha256sum` (G1 hashes, §2 diff), `git diff`, operation counts; canon `D:/Real Projects COOCON/harness-standards-lastest/skills/07-validate-standard/SKILL.md`. Amended 2026-12-17 (AMB-013 acceptance list; VS-G1-HASH / VS-ATTR-01 re-checked). No person has accepted this report.
