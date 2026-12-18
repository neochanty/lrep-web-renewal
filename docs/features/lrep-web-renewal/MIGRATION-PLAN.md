# AMB-006 migration plan — flat docs into `docs/features/lrep-web-renewal/`

> **Status**: **DEFERRED to skill 08 (structure migration), after the build** — AMB-013, PM 2026-12-17: "PM picks A". The migration itself was approved by the PM on 2026-12-16 (questions-log set G, "Migration approval", AMB-006); AMB-013 changes only **when** it runs.
> **Why deferred**: (1) Worklyn agent runs cannot move files. The agent sandbox refuses every shell write (`git mv`, `mkdir`, `Move-Item`, `node`), and the edit tools cannot rename or delete; task "Finish the §5.3.1 migration + TEST-PLAN attribution" (commit `2385ca3`) and task "Record PM approvals 1–4 …" both hit this. (2) Moving the files after G2 is signed would change the paths and hashes of G2-bound documents, and by BR-051 that would void the G2 signature.
> **Binding paths until then**: the **current** flat paths are binding — for the G1 §6 re-confirmation, the G2 record, the state file and every link.
> **Who runs it**: skill 08 [D] (structure migration), by a person or an agent run that is allowed to run `git mv` / `git rm`. Docs only. Never `--no-verify`; gitleaks stays on.
> **Order**: after the build, in one commit. Then redo the G1 re-confirmation hashes (G1 §6) and the G2 record hashes over the new paths (the same signers re-sign; recorded as a re-signature), and run 07 again.

## 1. Moves (`git mv`, from the repository root)

`F = docs/features/lrep-web-renewal`

| From | To |
|------|----|
| `docs/.harness-state.yaml` | `F/.harness-state.yaml` |
| `docs/planning/PROJECT-PROPOSAL.md`, `BUSINESS-REQUIREMENTS.md`, `start.json` | `F/planning/` |
| `docs/requirements/REQUIREMENTS-SPEC.md`, `questions-log.md`, `requirements-matrix.csv` | `F/requirements/` |
| `docs/requirements/use-cases/UC-001.md` … `UC-003.md` | `F/requirements/use-cases/` |
| `docs/renewal/jobs/JOB-001-overview.md` … `JOB-008-platform.md` | `F/requirements/epics/` (AMB-006: "requirements with `epics/`") |
| `docs/design/DEV-PLAN.md`, `TEST-PLAN.md`, `architecture-overview.md`, `risk-register.md`, `threat-model.md`, `sprint-1-tasks.md` | `F/design/` |
| `docs/design/adr/ADR-001-tech-stack.md`, `ADR-002-security.md` | `F/design/adr/` |
| `docs/security/EGRESS-20261214-01.md`, `EGRESS-20261216-01.md` | `F/security/` |
| `docs/gates/G1-2026-12-14.md` | `F/reviews/gates/G1-2026-12-14.md` |

Then `git rm` the `.gitkeep`-only folders (PM approved, set G): `docs/planning/.gitkeep`, `docs/requirements/.gitkeep`, `docs/renewal/.gitkeep`, `docs/reports/.gitkeep`, `docs/security/.gitkeep`, `docs/design/adr/.gitkeep`, `mapping/trace/.gitkeep`, `reviews/.gitkeep`.

After this, `docs/` holds only `features/`.

Files added after this plan was written (code, sprint outputs) are placed by 08 under the same rules; list them in the 08 run.

## 2. Link fixes

1. **Relative Markdown links** in every file: resolve each link against the file's old location, map the target through §1 and rewrite it relative to the file's new location. This applies both to moved files and to files that link to moved files (the screens, mapping and reviews files under `F/` link to `../../../../requirements/questions-log.md` and similar).
2. **Repository-path text** (`docs/design/DEV-PLAN.md` and similar) — rewrite **only** where it means this repository:
   - `CLAUDE.md`, `AGENTS.md` (Docs list and §6; keep §2 identical in both), `README.md`, `ONBOARDING.md`;
   - the state file (`record:`, `report:`, `egress_record:`, `steps` notes may stay as history);
   - the moved planning, requirements, design and security documents;
   - the `info` block of the 9 contracts: `"changeRequest": "CR-001 (docs/security/EGRESS-20261216-01.md §5)"` (line 12 of each) and `renewal-views.json:15` `x-decision` (`docs/requirements/questions-log.md`).
3. **Do not rewrite product paths.** The contracts, screen specs and mocks, and `mapping/legacy-analysis/**` use paths such as `docs/planning/start.json`, `docs/planning/PROJECT-PROPOSAL.md`, `docs/.harness-state.yaml`, `docs/renewal/jobs/`, `docs/design/adr/ADR-001-tech-stack.md`, `docs/gates/approvals.json` to describe what **the product writes in a user workspace** (C1 as revised by AMB-006: the product keeps the lrep-web layout). They look the same as this repository's old paths but are not links. Changing them would change product behaviour in the contracts.
4. **Historical records keep their old paths**: G1 §1 (the table signed on 2026-12-14), G1 §6 and the G2 record as signed (add a new hash table; do not edit the signed one), the 2026-12-17 standard-validation reports, and "moved from" notes.

## 3. State file

In the same commit as the move:

- remove the option D comment and the `sources` block, or replace it with the standard stage names and paths under `F/` only (`planning`, `requirements`, `design`, `security`, `reviews`). Moving the file as it is would turn the VS-STATE WARN into a **FAIL** (VS-SRC: the `legacy` key holds a quoted Windows path with spaces, and `renewal` / `legacy` are not standard stage names);
- rewrite `gates.G1.record`, `gates.G2.record` (if moved), `last_audit.report`, `legacy_baseline.egress_record` to the new paths;
- remove the AMB-013 deferral comments.

## 4. After the move

1. Check: `git grep -n "](.*\.md" -- docs` finds no broken relative link; `git ls-files docs | grep -v "^docs/features/"` is empty.
2. Redo G1 §6 and the G2 hash table over the new paths; the PM (and the Architect for G2) re-sign.
3. Run `/coach:07-validate-standard`; VS-MIG ×4, VS-STATE and VS-DRIFT-01 should clear, and the AMB-013 acceptance of them ends.
4. Update `CLAUDE.md` / `AGENTS.md` §6 "문서 구조" text and the Docs lists.

---

*Evidence footer (STANDARD §5.9)*: written 2026-12-17 by the Architect agent, task "Record PM approvals 1–4, apply the fixes, re-run 07, regenerate the G2 record"; status and order revised 2026-12-17 by task "Record AMB-013 (migration deferred to 08) and finalise the G2 record for signature"; basis questions-log AMB-006, set G and AMB-013; skill 08 [D] (structure migration) is the owning procedure. Nothing was moved by either task.
