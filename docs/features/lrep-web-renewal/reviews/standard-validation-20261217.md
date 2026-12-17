# Standard Validation Report — 2026-12-17

> **Skill**: `/coach:07-validate-standard` (coach `harness_version` 1.20.7), read-only. Nothing was fixed by this run (skill 07 §5); fixes go to `/coach:08-harness` or the owning task.
> **Target**: `lrep-web-renewal`, branch `worklyn/task-c06bf393` (base `f7f1a9f`, plus this task's `mapping/legacy-coverage.md`), before G2.
> **Run by**: QA / Reviewer agent, task "Close coverage, run 07, prepare the unsigned G2 record".

## Summary

| Item | Value |
|------|----|
| Mode | **Project** (`docs/`, project outputs, coach plugin installed; no `.claude-plugin/plugin.json` here) |
| Total | **82 / 100** |
| Verdict | **WARN** — **FAIL 0** |
| Blocking issues (FAIL) | **0** |
| Warnings (WARN) | **12**: 4 accepted by PM decision (C2, AMB-007, AMB-009, samePerson) + **8 not on the accepted list** (VS-STATE, VS-MIG ×4, VS-DRIFT-01, VS-G1-HASH, VS-ATTR-01) — see Findings |
| Notes | 7 |

## Layer 1 — machine check (§2.0), run for real

```
$ node "D:/Real Projects COOCON/harness-standards-lastest/scripts/validate-standard.js"
표준 준수 기계 검증 — project mode
FAIL 0건
WARN 5건
  ! [VS-STATE] docs/features/lrep-web-renewal/.harness-state.yaml   요건에 상태파일 없음
  ! [VS-MIG] docs/planning/       요건 폴더 밖 산출물 (미이관)
  ! [VS-MIG] docs/requirements/   요건 폴더 밖 산출물 (미이관)
  ! [VS-MIG] docs/design/         요건 폴더 밖 산출물 (미이관)
  ! [VS-MIG] docs/security/       요건 폴더 밖 산출물 (미이관)
기계 검증 통과 — 계층 1 근거로 FAIL 없음
exit code 0
```

- Run twice: before and after this task's files were added; same output both times.
- `check-catalog-consistency.sh` is Package mode only: **not applicable** here.
- Script WARNs are reported as they are; none is lowered.

Other layer-1 evidence collected in this run:

| Check | Command | Result |
|---|---|---|
| Legacy baseline hash | EGRESS-20261216-01 §5 method over the Worklyn reference (665 files; the Worklyn `.git` pointer file excluded) | `64e9c36b31844f5e7b7fc6ec41bc0cdba0fd9f7a92754c4134920e525242d3c8` — **identical** to the state file `legacy_baseline.sha256` |
| Route / page counts | `find src/app/api -name route.ts`; `find src/app -name page.tsx` | 77 / 37 — as recorded |
| Contract operations | script over `design/contracts/*.json` | 86 operations, 65 distinct route files |
| Legacy coverage | [`mapping/legacy-coverage.md`](../mapping/legacy-coverage.md) | **0 uncovered**; CR-001 open |
| Secret scan | `gitleaks dir .` (8.30.1, default rules and coach `hooks/gitleaks.toml`) | 2 hits, both **false positives** (NOTE VS-N-03) |
| CLAUDE.md ↔ AGENTS.md §2 | `diff` of the §2 blocks | identical |
| G1 bound hashes | `sha256sum` of the 16 files in `docs/gates/G1-2026-12-14.md` §1 | **16 / 16 changed** (WARN VS-G1-HASH) |

## Score

Layer 3 (AI self-assessment): a reference figure, not a blocking basis (§3.0).

| Dimension | Score | Basis |
|------|------|------|
| Completeness | 17 / 20 | All G2 inputs exist: ADR-001/002, DEV-PLAN, TEST-PLAN, architecture, threat model, risk register, sprint 1, 8 contracts (86 ops), 21 screen specs, parity 65/65, coverage 0 uncovered. 0/21 screens accepted; Q-SCREEN-LOAD unanswered |
| Traceability | 14 / 15 | REQ-IDs on every screen; `x-source`/`x-target`/`x-screen` on 86/86 operations; baseline hash re-verified. Four shell items were specified only in the coverage doc (coverage §4) |
| Security | 17 / 20 | `security` block complete (both switches declared); ADR-002; threat model; S1 exception on record. L1 hook not installed in this clone; L2 CI not yet written (planned S1-04) |
| Performance / automation | 7 / 10 | validator, gitleaks and hash run by script; no CI yet (docs phase) |
| Readability / docs | 12 / 15 | English throughout (AMB-007); CLAUDE.md/AGENTS.md §6 describe the superseded option D layout |
| Standard compliance | 7 / 10 | §5.3.1 migration (AMB-006) not done; G1 hashes stale |
| Test / verification | 8 / 10 | TEST-PLAN complete; parity tables at 0 differences; no code yet |
| **Total** | **82 / 100** | |

## Findings

| Grade | ID | Location | Finding | Recommended action |
|------|----|------|------|-----------|
| WARN | VS-STATE | `docs/features/lrep-web-renewal/.harness-state.yaml` | The feature folder exists (contracts, screens, mapping) but the state file is still at `docs/.harness-state.yaml` (option D). The state file's own header says the AMB-006 migration moves it (`docs/.harness-state.yaml:8-10`). **Not on the accepted WARN list.** | Run the AMB-006 migration (`/coach:08-harness` migrate): `git mv` the state file, rewrite `sources`, update the CLAUDE.md/AGENTS.md pointers. Note: moving the file **as it is** would turn into a **FAIL** (VS-SRC: the `legacy` key holds a quoted Windows path with spaces, and `renewal`/`legacy` are not standard stage names), so the `sources` block must be rewritten in the same commit |
| WARN | VS-MIG | `docs/planning/` | Flat output outside the feature folder; not declared in a feature-level `sources` (the root state file is not read as a feature state file). Same root cause. **Not accepted.** | Same migration |
| WARN | VS-MIG | `docs/requirements/` | Same | Same |
| WARN | VS-MIG | `docs/design/` | Same (ADR-001/002, DEV-PLAN, TEST-PLAN, architecture, threat model, risk register, sprint 1) | Same |
| WARN | VS-MIG | `docs/security/` | Same; `security` is not even in the option D `sources` block (`docs/.harness-state.yaml:143-148`) | Same |
| WARN | VS-DRIFT-01 | `CLAUDE.md:72-76`, `AGENTS.md:74-78` | §6 still says "There is **no** `docs/features/`" and "the state file is repo-level"; AMB-006 (FINAL 2026-12-16) superseded option D and `docs/features/lrep-web-renewal/` now holds 68+ files. **Not accepted.** | Update both files in the migration commit (§2 stays identical, STANDARD §5.12.2) |
| WARN | VS-G1-HASH | `docs/gates/G1-2026-12-14.md:14-29` | All 16 documents bound by the G1 signature have changed since 2026-12-14 (v1.1, English conversion AMB-007, AMB-001..009). By the record's own rule (`:10`, BR-051) G1 "no longer counts and must be signed again". **Not accepted.** | PM re-confirms G1 over the current hashes (already on the PM's list), after signing PROPOSAL v1.1 |
| WARN | VS-ATTR-01 | `docs/design/TEST-PLAN.md` | A skill-03 output with no §5.9 attribution (no skill or coach reference anywhere in the file; the other step-03 files carry it in their header). **Not accepted.** | Add a one-line attribution (skill 03, date) at the next TEST-PLAN revision; it changes the G2 hash, so do it before the PM signs |
| WARN (accepted) | VS-C2 | `docs/.harness-state.yaml:11-12`; questions-log C2 | The product copies its agent kit into each user workspace — §5.3.1 rule 4 exception | Accepted by the PM (C2 FINAL). No action |
| WARN (accepted) | VS-AMB-007 | all documents | Documents fully in English, headings included; coach templates use Korean headings (template-structure drift) | Accepted by the PM (AMB-007 FINAL). No action |
| WARN (accepted) | VS-AMB-009 | `docs/security/EGRESS-20261216-01.md` | S1 exception: agents read the unmasked legacy through the Worklyn reference (file:line only; gitleaks on) | Accepted by the PM (AMB-009, PM + InfoSec). No action |
| WARN (accepted) | VS-SAMEPERSON | G1 record §4; EGRESS-20261214-01/-20261216-01 §7; G2 signers | One person signs as PM, Architect / Tech Lead and InfoSec | Accepted by the PM. No action |
| NOTE | VS-N-01 | git hooks of this Worklyn clone | No L1 `pre-commit` (gitleaks) hook is installed in this clone (hooks are per clone and not versioned). STANDARD: "Skill 4 진입 전 L1 Hook 설치 의무" (`HARNESS-PROCESS-STANDARD.md:1235`). Docs-only phase, so not a FAIL now | PM confirms the hook on the `dev` working copy; install it in every clone before skill 04 |
| NOTE | VS-N-02 | `.github/workflows/` (absent) | L2 CI not written yet; planned as sprint 1 task S1-04 (`docs/design/sprint-1-tasks.md:19`), after G2. L3 prod gate: not applicable before G3 (`TEST-PLAN.md:73`) | None now; check at the first sprint 1 PR |
| NOTE | VS-N-03 | `docs/design/sprint-1-tasks.md:20`; `docs/design/threat-model.md:49` | gitleaks `generic-api-key` hits on two requirement IDs written side by side in a table cell (the API-002 and COMPAT-001 REQ-IDs): not secrets (false positive) | A person may add the two fingerprints to `.gitleaksignore`; no secret to rotate |
| NOTE | VS-N-04 | `docs/.harness-state.yaml:30-33` | `security.catalog_version`, `confirmed_by`, `confirmed_at` are null — by design, recorded when skill 05 first runs. Level `standard` matches profile `standard`; `regulated: false`; both switches declared, so no schema FAIL | None |
| NOTE | VS-N-05 | `docs/design/DEV-PLAN.md:3`, `TEST-PLAN.md:3` | Frontmatter says "signatures in docs/gates/approvals.json", which does not exist; G1 §4 explains that the markdown record stands in until the renewed LREP exists | Point it to the G2 record at the next revision |
| NOTE | VS-N-06 | `CLAUDE.md:30` | `활성 프로파일` is `[보류]` while the state file says `standard`; owner skill 08 has not run, so not a mismatch (§5.12) | 08 fills it |
| NOTE | VS-N-07 | questions-log | 3 CQ3 questions must be answered before G2 is signed: Q-SCREEN-LOAD, Q-MVP-CALLS-LATER, Q-BASELINE-FILTER (coverage §8). CR-001 open | PM |

Not found (checked): FAIL conditions of §3 — G1/G2/G3 all declared (`gates`), destructive-operation approval policy present (`CLAUDE.md` §5, STANDARD §5.11), no regulated-profile downgrade, `security` block complete, no CVSS finding (05 not run), no copied harness assets (`docs/templates/`, `docs/HARNESS-*.md`, root `skills/`/`agents/` absent), no old two-line footer in `CLAUDE.md`/`AGENTS.md`, both have `## 1. 하네스 정본 위치` and `## 2. 프로젝트 특이사항`.

## Gate Decision

- G1 entry: **N/A** (G1 approved 2026-12-14) — but see VS-G1-HASH: re-confirmation needed.
- G2 entry: **YES — no FAIL.** The G2 record is ready for the PM ([`reviews/gates/G2-draft.md`](gates/G2-draft.md)). The signing itself waits for people: 21 screens accepted (Legacy coverage after the CR-001 re-check), PROPOSAL v1.1 signed, G1 re-confirmed, EGRESS-20261216-01 signed, and the 3 CQ3 questions answered. The 8 unaccepted WARNs are recommended to be fixed before signing (the migration changes paths of hashed documents, so do it **before** the hashes are signed, or sign and re-sign).
- G3 entry: **N/A** (later cycle).

## Notes

- seed.yaml / bootstrap flow is not used.
- The task brief allowed only the C2, AMB-007, AMB-009 and samePerson WARNs. This run found 8 more. They are reported, not lowered; fixing them is outside a read-only 07 run.

---

*Evidence footer (STANDARD §5.9)*: `/coach:07-validate-standard` run 2026-12-17 by the QA / Reviewer agent; layer 1 = `validate-standard.js` (exit 0), gitleaks 8.30.1, baseline hash recomputation; canon `D:/Real Projects COOCON/harness-standards-lastest/skills/07-validate-standard/SKILL.md`. No person has accepted this report.
