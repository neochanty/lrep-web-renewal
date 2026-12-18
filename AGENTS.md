# AGENTS.md — lrep-web-renewal

> This is the **always-on context file for Codex** (and any AI tool that reads the AGENTS.md convention). Do not copy rule text into it.
> The **정본 (canonical source)** for rules and criteria is the vendor-neutral coach plugin — follow the locations below.
> (Claude Code reads `CLAUDE.md`, Cursor reads `.cursorrules`; both hold the same 포인터. Basis: HARNESS-PROCESS-STANDARD §5.8)
> This file and `CLAUDE.md` must be **the same 포인터** — never update only one of them (drift 방지).
> This repo uses the **coach plugin**: harness assets live under `${CLAUDE_PLUGIN_ROOT}` (the installed coach plugin directory) and are **not copied** into this repo (STANDARD §5.3.1 rule 4).

## 1. 하네스 정본 위치 (규칙 본문은 여기)
| 자산 | 위치 |
|------|------|
| 프로세스 표준 (master) | `${CLAUDE_PLUGIN_ROOT}/HARNESS-PROCESS-STANDARD.md` |
| 스킬 절차 (01~08) | `${CLAUDE_PLUGIN_ROOT}/skills/*/SKILL.md` |
| 에이전트 정의 | `${CLAUDE_PLUGIN_ROOT}/agents/*.md` |
| 보안 훅 (L1/L2/L3) | `${CLAUDE_PLUGIN_ROOT}/hooks/` |
| 적용 강도 프로파일 | `${CLAUDE_PLUGIN_ROOT}/catalog/profiles/{lightweight,standard,controlled}.yaml` |
| 보안 체크리스트 | `${CLAUDE_PLUGIN_ROOT}/catalog/security/checklist.yaml` |
| 산출물 템플릿 | `${CLAUDE_PLUGIN_ROOT}/templates/` |
| 변환·유틸 도구 | `${CLAUDE_PLUGIN_ROOT}/tools/` |
| 하네스 자산 경계 | 해당 없음 — `HARNESS-MANIFEST.md` was retired in v1.20.0 (the plugin owns all harness assets) |

## 2. 프로젝트 특이사항 (이 파일에서 프로젝트별로 채우는 유일한 부분)
- 도메인 / 목적: Bring LREP's renewal workflow in line with the company coach harness standard (G1–G3, the skills 01–06 order); the product keeps lrep-web's output layout, and this repository's documents follow §5.3.1 under `docs/features/lrep-web-renewal/` (AMB-006, supersedes option D; file migration deferred to 08 after the build, AMB-013).
- 기술 스택: Java 21 + Spring Boot 3.5 (Gradle Kotlin DSL, `com.kosign.lrep`) backend · React 19 + Vite + TypeScript + Tailwind 3.4 frontend · `lrep` Node CLI (Node ≥ 20.9) · no DB (files + git) · 127.0.0.1 only · GitHub Actions L2 — [ADR-001](docs/design/adr/ADR-001-tech-stack.md) (PM decision D; binding at G2)
- 활성 프로파일: [보류] — left for 08 (08 writes the state file `profile` value; do not fill in earlier)
- 규제·민감데이터: 상태파일 `docs/.harness-state.yaml` 의 `regulated` · `security.sensitive_data` 참조
- 보안수준: 상태파일 `docs/.harness-state.yaml` 의 `security` 블록 참조 (정본: `${CLAUDE_PLUGIN_ROOT}/catalog/security/checklist.yaml`)
- 규모 (scale): 상태파일 `docs/.harness-state.yaml` 의 `scale` 참조
- 프로파일 (profile): 상태파일 `docs/.harness-state.yaml` 의 `profile` 참조
- 현재 단계: 상태파일 `docs/.harness-state.yaml` 의 `current_step` · `steps` 참조
- 게이트 (G1~G3): 상태파일 `docs/.harness-state.yaml` 의 `gates` 참조 (approved + approver are recorded by a person only)
- 레거시/마이그레이션 원본 위치 (해당 시): lrep-web — `D:\Real Projects COOCON\irep-web\lrep-web` (read-only; never edit)

> Unknown values are written as `[보류]`, non-applicable ones as `해당 없음` — never leave a row blank.
> The `규제·민감데이터` · `보안수준` · scale / profile / 현재 단계 / 게이트 rows are **포인터**. Do not write values here (정본 is the state file — STANDARD §5.12.1).
> `기술 스택` is filled by `03` after ADR-001 is confirmed; `활성 프로파일` is filled by `08` from the state file `profile` (`lightweight` / `standard` / `controlled`).
> §2 must stay **identical** in `CLAUDE.md` and `AGENTS.md` (STANDARD §5.12.2).

## 3. coach 진행 리포트 (STANDARD §5.9 — 모든 응답에 남기는 단일 박스)
- Print the report box at the **very end of every response** — small talk and Q&A are no exception.
  Always fill all four lines (write "없음" when there is no value):
  ```
  ─────────────────────────────────────────────
  📌 coach 진행 리포트
  ─────────────────────────────────────────────
  🛡 적용: <스킬/STANDARD § — 판정·근거> 또는 "없음 — <턴 성격>"
  ✅ 완료: <수행한 작업>   ⏸ 대기: <사람 결재 — 없으면 "없음">   ➡ 다음: <다음 행동 1개>
  ─────────────────────────────────────────────
  ```
- Fill the 🛡 line with a citation only when ① a skill was run, or ② a qualifying rule changed the result.
  Test for ②: **"Would the result have been different without this rule?"** — mere awareness does not qualify.
- **Cite only skills/hooks that actually ran** (no false attribution). When in doubt, "없음" is correct.
- The evidence footer inside deliverable **files** is a separate format (§5.9).
- Qualifying rule list and details: 정본 `${CLAUDE_PLUGIN_ROOT}/HARNESS-PROCESS-STANDARD.md` §5.9.
- Codex has no `UserPromptSubmit` hook, so this file is the injection path — keep it current (§5.8 equivalent mechanism).

## 4. AI 핵심 자원 유지 (STANDARD §5.8)
- Keep `AGENTS.md` (this file) · `CLAUDE.md` · `README.md` · VCS history (git log) current.
- When a rule changes, change the **정본** (the coach plugin) and only update the 포인터 here (no copied rule text).

## 5. 금지·주의 (정본 요약 — 상세는 STANDARD)
- No plaintext secrets/PII in commits or logs (L1 gitleaks, §5.6).
- Destructive operations — production, DB, deletion, force-push (§5.11) — require a human approval gate (07 §3 immediate FAIL).
- DB access only through shared modules/contracts — no ad-hoc scripts; read-only by default; writes/DDL need approval (STANDARD §5.10).
- Money, interest rates and FX use exact decimal arithmetic (no `double`, §5.6).

## 6. 프로젝트 운영 (project section)

### How to work here
- Keep this file current (and `CLAUDE.md` in step): when you add a way to build, test or run the project, write it under Commands.
- Put design notes and specs under `docs/` and link them from Docs below.
- Make small, reviewable changes, and say what changed and why in your summary.

### 문서 구조 (AMB-006 — supersedes option D; migration deferred by AMB-013)
- PM decision **AMB-006** (2026-12-16): this repository's documents follow HARNESS-PROCESS-STANDARD §5.3.1 under `docs/features/lrep-web-renewal/` (planning, requirements with `epics/`, design with `adr/`, `contracts/`, `screens/`, mapping, security, reviews/gates, state file). The option D folder exception is withdrawn. The **product** keeps lrep-web's output layout in user workspaces, so `docs/planning/…`, `docs/gates/approvals.json` etc. inside contracts and screen specs are product paths, not links.
- **Migration status: partly done, rest DEFERRED to skill 08 after the build (AMB-013, PM 2026-12-17, "PM picks A").** Contracts, screens, mapping and reviews are already in the feature folder. The remaining flat documents (`docs/planning`, `docs/requirements`, `docs/design`, `docs/security`, `docs/renewal/jobs`, `docs/gates`, the state file `docs/.harness-state.yaml`) stay where they are: agent runs cannot move files, and moving them after G2 is signed would void G2 (BR-051). **Until 08 runs, the current paths below are the binding paths.** Do not move them in a normal task; the plan is [MIGRATION-PLAN.md](docs/features/lrep-web-renewal/MIGRATION-PLAN.md).
- Approved exception still in force: the product copies its agent kit into each user workspace (§5.3.1 rule 4; questions-log C2).

### Branches
- GitHub (neochanty/lrep-web-renewal) has two branches: `dev` (default) and `main`.
- `dev` is the default branch. All Worklyn goal/task branches merge into `dev`.
- `main` was created 2026-12-18 at the first commit `f43d919` and is protected. It only receives a `--no-ff` merge from `dev` after PM 짠티 (Neo Chanthy) approves: skill 07 has no FAIL, tests are green and the stage gate is signed.
- Never commit directly to `main`.

### Commands
- Backend build + tests (JDK 21): `cd backend; .\gradlew.bat build` (Windows) or `cd backend && ./gradlew build` (macOS). Includes ArchUnit rules and the workspace-store 95 % line-coverage gate (S1-07). Start scripts and the frontend commands follow in S1-03 / S1-11.

### Docs
- [docs/planning/PROJECT-PROPOSAL.md](docs/planning/PROJECT-PROPOSAL.md) — 기획서 (skill 01); §1–§12, appendices A–C (C = API inventory, 77 routes) and 결재 이력 filled; v1.0 approved 2026-12-14 (step D); **v1.1 approved 2026-12-17** with the line 14 fix (approval 1)
- [docs/planning/BUSINESS-REQUIREMENTS.md](docs/planning/BUSINESS-REQUIREMENTS.md) — 업무 요구사항 (skill 01)
- [docs/requirements/REQUIREMENTS-SPEC.md](docs/requirements/REQUIREMENTS-SPEC.md) — 요구사항 정의서 (skill 02): REQ-F/NF/C, use cases, matrix, Epics for G1
- [docs/planning/start.json](docs/planning/start.json) — 12문항 start answers
- [docs/requirements/questions-log.md](docs/requirements/questions-log.md) — questions log: AMB-001..013 (AMB-013 = migration deferred to 08), CR-001/CR-002, PM approvals 1–4 (2026-12-17); AMB-014 process note (2026-12-18: approvals and the G2 record re-applied onto `dev`; S1 merged before the G2 signature was on file)
- [docs/gates/G1-2026-12-14.md](docs/gates/G1-2026-12-14.md) — G1 record (signed 2026-12-14; **re-confirmed 2026-12-17**, §6, fresh SHA-256 of the 16 documents — approval 2)
- [docs/security/EGRESS-20261214-01.md](docs/security/EGRESS-20261214-01.md) — AI egress record (masked-copy rule, scan evidence)
- [docs/security/EGRESS-20261216-01.md](docs/security/EGRESS-20261216-01.md) — S1 exception AMB-009, legacy baseline, CR-001 / CR-002; **confirmed 2026-12-17 with both fixes** (approval 3)
- [docs/design/adr/ADR-001-tech-stack.md](docs/design/adr/ADR-001-tech-stack.md) — ADR-001 target stack (skill 03; G2)
- [docs/design/adr/ADR-002-security.md](docs/design/adr/ADR-002-security.md) — ADR-002 security, limited team-identity PII (skill 03; Proposed, final at G2)
- [docs/design/DEV-PLAN.md](docs/design/DEV-PLAN.md) — 개발계획서 (skill 03; G2)
- [docs/design/TEST-PLAN.md](docs/design/TEST-PLAN.md) — 테스트계획서 (skill 03; G2)
- [docs/design/architecture-overview.md](docs/design/architecture-overview.md) — architecture overview (living)
- [docs/design/threat-model.md](docs/design/threat-model.md) — threat model, STRIDE + attack surface
- [docs/design/risk-register.md](docs/design/risk-register.md) — risk register RISK-001..021 (living)
- [docs/features/lrep-web-renewal/mapping/legacy-analysis.md](docs/features/lrep-web-renewal/mapping/legacy-analysis.md) — full legacy analysis at the CR-001 baseline: 77 routes (86 MVP operations), 37 pages, lrep/lib, kit, CLI, Next.js behaviour, cross-check, CR-001; detail parts in `mapping/legacy-analysis/`
- [docs/features/lrep-web-renewal/design/contracts/](docs/features/lrep-web-renewal/design/contracts/) — OpenAPI 3.1 contracts, one per menu group, all 8 done (draft for G2): W2 `platform.json` (8 ops), `starting.json` (13), `understand.json` (14); W3 `overview.json` (7), `decide-specify.json` (12), `design.json` (17), `agents-runs.json` (13), `standard-check.json` (2); plus renewal-only `renewal-views.json` (23 read-only GETs under `/api/views/...`, AMB-010, no legacy route, not counted in the 86)
- [docs/features/lrep-web-renewal/mapping/contract-legacy-parity-summary.md](docs/features/lrep-web-renewal/mapping/contract-legacy-parity-summary.md) — combined contract ↔ legacy parity: 65/65 MVP route files, 86/86 operations, 0 differences
- [docs/features/lrep-web-renewal/mapping/contract-legacy-parity-w2.md](docs/features/lrep-web-renewal/mapping/contract-legacy-parity-w2.md) — W2 contract ↔ legacy parity: 28 route files, 35 operations, 0 missing, 0 extra
- [docs/features/lrep-web-renewal/mapping/contract-legacy-parity-w3.md](docs/features/lrep-web-renewal/mapping/contract-legacy-parity-w3.md) — W3 contract ↔ legacy parity: 37 route files, 51 operations, 0 missing, 0 extra
- [docs/design/sprint-1-tasks.md](docs/design/sprint-1-tasks.md) — sprint 1 task list (after G2)
- [docs/design/version-pins.md](docs/design/version-pins.md) — S1-01 version pins (`backend/gradle/libs.versions.toml`, `frontend/package.json`, `.nvmrc`) with evidence; RISK-014 found (Spring Boot 3.5 OSS support ended 2026-06-30), line decision open for the PM
- [docs/features/lrep-web-renewal/design/screens/README.md](docs/features/lrep-web-renewal/design/screens/README.md) — index of the 21 MVP screen designs; 21/21 drafted (spec.md + mock.html each, shared mock base in `_shared/`) and **accepted by the PM 2026-12-17** (approval 4, option A); Legacy coverage accepted while CR-001 is open, re-checked at sprint 1 task 0, back to pending on a difference; first-view loads served by `renewal-views.json` (AMB-010)
- [docs/features/lrep-web-renewal/mapping/legacy-coverage.md](docs/features/lrep-web-renewal/mapping/legacy-coverage.md) — legacy coverage (REQ-F-COV-001): 0 uncovered across 65 MVP routes (86 operations), 21 screens, 37 pages, shell and non-route functions; CR-001 open; baseline hash recomputed 2026-12-17, identical
- [docs/features/lrep-web-renewal/reviews/standard-validation-20261217-rerun.md](docs/features/lrep-web-renewal/reviews/standard-validation-20261217-rerun.md) — **current** 07 standard check (re-run 2026-12-17, amended for AMB-013): FAIL 0; WARN 9, all accepted (VS-STATE, VS-MIG ×4 and VS-DRIFT-01 under AMB-013); VS-G1-HASH and VS-ATTR-01 cleared
- [docs/features/lrep-web-renewal/reviews/standard-validation-20261217.md](docs/features/lrep-web-renewal/reviews/standard-validation-20261217.md) — first 07 run 2026-12-17 (superseded): FAIL 0, WARN 12
- [docs/features/lrep-web-renewal/reviews/gates/G2-draft.md](docs/features/lrep-web-renewal/reviews/gates/G2-draft.md) — G2 record, **signed 2026-12-18** by the PM + Architect (Neo Chanthy, samePerson WARN; §8, from the planning chat); finalised 2026-12-17, re-applied onto `dev` 2026-12-18 (AMB-014), 75/75 bound hashes re-checked before recording; step 04 in progress
- [docs/features/lrep-web-renewal/MIGRATION-PLAN.md](docs/features/lrep-web-renewal/MIGRATION-PLAN.md) — AMB-006 migration plan: the `git mv` list, link-fix rules (product paths stay); **deferred to skill 08 after the build** (AMB-013)
- [docs/.harness-state.yaml](docs/.harness-state.yaml) — 상태파일 (scale, profile, current step, gates)
- [README.md](README.md)
- [ONBOARDING.md](ONBOARDING.md)
