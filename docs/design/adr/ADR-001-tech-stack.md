---
doc: ADR-001
approval: gate G2 — signatures in docs/gates/approvals.json
status: Accepted (PM decision D, 2026-12-14) — binding once G2 is signed
---

# ADR-001: Target technology stack — lrep-web-renewal

| 항목 | 값 |
|------|----|
| 상태 | Accepted — PM decision D (2026-12-14), confirmed by the G2 signatures (PM + Architect) |
| 작성 | architect agent (skill 03), 2026-12-14 |
| 결정자 | PM 짠티 (Neo Chanthy); Architect 짠티 (Neo Chanthy) — one person in both roles, `samePerson` WARN (REQ-F-GATE-003) |
| 입력 | PROJECT-PROPOSAL §8, §11, 부록 C; REQUIREMENTS-SPEC REQ-C-TECH-001, REQ-NF-*; questions-log C1–C5 |
| 질의 기준 | Stack choice is CQ3 (human authority, STANDARD §4.8). The AI scores; the person decides. |

## Context (measured from the legacy)

What the target stack must handle, read from the masked copy of lrep-web (`.lrep/legacy-safe/`, EGRESS-20261214-01):

| ID | Area | Fact | Evidence |
|----|------|------|----------|
| F-01 | Runtime | lrep-web is one Next.js app: React pages and API routes in the same process | `package.json:11,13,15,31` |
| F-02 | Bind | Dev and production servers bind to 127.0.0.1 only | `package.json:11,15` |
| F-03 | Node floor | Node ≥ 20.9 | `package.json:6-8` |
| F-04 | API | 77 route files `src/app/api/**/route.ts`: 65 MVP (64 + `protect`), 12 later (AMB-001) | PROPOSAL 부록 C, REQ-F-API-001, REQ-F-LATER-003 |
| F-05 | CLI | `lrep` is a zero-dependency Node `.mjs` CLI, started by the app | `package.json:22`, `README.md:9` |
| F-06 | Agent runs | Claude Code CLI run as a child process with stream-json output and a per-run budget | `src/lib/server/claude-stream.ts:3`, `src/lib/server/config.ts:12` |
| F-07 | Browser | Chromium driven through `playwright-core` 1.63.0 (CDP) | `package.json:32`, `lrep/lib/screencompare.mjs:503-519` |
| F-08 | Frontend libs | React 19.3, react-markdown 10, remark-gfm 4, mermaid 11, Tailwind 3.4.19, Material Symbols, Inter + JetBrains Mono fonts | `package.json:26-36,47` |
| F-09 | Checks | ESLint, `tsc --noEmit`, Vitest | `package.json:16-18` |
| F-10 | Storage | No database: JSON, JSONL and Markdown files shared through git | `README.md:31` |
| F-11 | OS | Mac-first today; Windows needs path quoting | `README.md:15`, RISK-003 |

## Considered alternatives

Three candidates, scored on the six weighted dimensions of skill 03 §2 (scores 1–5; the architect agent proposes them and the Architect confirms them by signing G2).

| 후보 | Backend | Frontend | CLI | Storage | Hosting |
|------|---------|----------|-----|---------|---------|
| **A** | Java 21 + Spring Boot 3.5 (Spring Web, REST + JSON), Gradle Kotlin DSL, `com.kosign.lrep` | React 19 + Vite + TypeScript + Tailwind 3.4 (lrep-web `design/tokens.json`, `design/tailwind.preset.cjs`) | `lrep` Node `.mjs` kept, called through `ProcessBuilder` | Files + git | Spring Boot serves the built React files on 127.0.0.1 |
| **B** | Keep Next.js 16 API routes (TypeScript) | Next.js 16 + React 19 (the legacy stack) | `lrep` kept, called in-process | Files + git | `next start -H 127.0.0.1` |
| **C** | Node (TypeScript) HTTP server, e.g. Fastify | React 19 + Vite + Tailwind 3.4 | `lrep` kept, imported or spawned | Files + git | Node serves the built React files on 127.0.0.1 |

| 차원 | 가중치 | A | B | C | 근거 |
|------|-------|---|---|---|------|
| 팀 숙련도 | 25% | 5 | 3 | 3 | PM input (decision D): the team builds in Java / Spring Boot; Next.js API routes and Node servers are less familiar |
| 생태계 / 커뮤니티 | 15% | 5 | 4 | 4 | Spring and React are both very large ecosystems; Next.js and Fastify are large but narrower |
| 라이선스 / 비용 | 15% | 5 | 5 | 5 | Apache-2.0 / MIT throughout; no cost |
| 성능 (NFR 대비) | 15% | 4 | 4 | 4 | All meet API P95 < 1 s and page P95 < 2 s on a laptop (REQ-NF-PERF-001/002); JVM start and memory are higher for A |
| 보안 (취약점 이력) | 15% | 4 | 3 | 4 | Spring has a mature CVE process and OWASP Dependency Check support; Next.js had a critical middleware authorization bypass in 2025 (CVE-2025-29927) |
| 운영 / 모니터링 | 15% | 4 | 4 | 4 | A: Actuator and one jar, but JDK and Node both needed on every machine; B and C: one runtime |
| **가중 합계** | 100% | **4.55** | **3.75** | **3.90** | |

- Runner-up C is **14%** below A (0.65 / 4.55). The 10% tie-break rule does not apply.
- Without the team-skill dimension, A leads by 0.20 (4.40 vs 4.20), which is still ahead but close. The choice rests on team skill, so it is recorded as a PM decision (CQ3).
- B keeps the most legacy code and has the lowest parity risk (RISK-012). It is rejected because PM decision D removes Next.js from the target (PROPOSAL §11; REQ-C-TECH-001).

## Choice

**Candidate A.** This is PM decision D (2026-12-14), recorded in questions-log and REQ-C-TECH-001.

## Stack (ADR-001)

| Layer | Choice | Version policy |
|-------|--------|---------------|
| frontend | React 19 + Vite + TypeScript + Tailwind 3.4; react-markdown, remark-gfm, mermaid, Material Symbols, Inter, JetBrains Mono (as lrep-web `package.json:26-36`) | Same major lines as lrep-web; exact versions pinned in `frontend/package-lock.json` |
| backend | Java 21 (LTS) + Spring Boot 3.5 (Spring Web, Jackson, Validation, Actuator); Gradle Kotlin DSL; base package `com.kosign.lrep` | Major/minor fixed here; patch versions in `backend/gradle/libs.versions.toml` |
| database | None. Files (JSON, JSONL, Markdown + YAML frontmatter) shared through git | — |
| hosting | Local process on each developer machine, bound to 127.0.0.1; Spring Boot serves the built React files; the Vite dev server is used during development | — |
| CLI | `lrep` Node `.mjs`, zero dependencies, carried over from lrep-web `lrep/`; Node ≥ 20.9; `playwright-core` 1.63.0 | Pinned exactly as in lrep-web `package.json:32` |
| CI | GitHub Actions L2 on every PR to `dev`: build, tests, coach security-auditor, gitleaks | Workflow files written in sprint 1 |
| checks | Frontend and CLI: Vitest, ESLint, `tsc`. Backend: JUnit 5, Spring Boot Test, ArchUnit, Checkstyle, SpotBugs, OWASP Dependency Check. L1: gitleaks | — |

## Decision

1. The renewal uses candidate A: a Spring Boot 3.5 / Java 21 backend, a React 19 + Vite + TypeScript + Tailwind 3.4 frontend, and the `lrep` Node CLI kept as it is. There is no Next.js and no database.
2. Each of the 65 MVP API routes becomes one Spring REST controller method with the same path under `/api/`, the same method and the same JSON shape. Each has an OpenAPI contract and a parity test against lrep-web (REQ-F-API-001).
3. The backend never reimplements `lrep` logic. It calls `lrep`, `claude`, `git` and Chromium as child processes through `ProcessBuilder`, always as an argument list and never through a shell (REQ-F-API-002..004).
4. The server binds to `127.0.0.1` only. It accepts only a loopback `Host` header, and accepts writes only as same-origin `application/json` (REQ-NF-SEC-001), as lrep-web does.
5. Code comments are in English first, then one Korean line, plus `// source: lrep-web file:line`. This is an approved change of order to coach STANDARD §5.3 (PROPOSAL §11).
6. Repository layout: `backend/`, `frontend/`, `lrep/`, `design/`, `docs/`, `mapping/`, `reviews/`, `.github/workflows/`. Code folders are created in sprint 1, after G2.
7. Skill 03 §8 finance ADRs (ADR-002..009) are not required: `regulated: false`, no DB, no PII and no external channel (state file `security`). Security mitigations are mapped to REQ-NF-SEC in `threat-model.md`.

## Consequences

- **Good:** the team works in its strongest stack. Spring gives mature security, testing (ArchUnit, Spring Boot Test) and dependency scanning. The React page code and the design tokens of lrep-web can be reused almost as they are, because the frontend stays React 19 + Tailwind 3.4.
- **Cost:** every API route is rewritten from TypeScript to Java. This is RISK-012, mitigated by one contract and one parity test per route. Library code under `src/lib/server/` that is not in `lrep/` must be ported too.
- **Cost:** every machine needs both JDK 21 and Node ≥ 20.9 (RISK-015). ONBOARDING must still let a new user create a first workspace within 15 minutes (REQ-NF-USE-001).
- **Cost:** JVM start time and memory are higher than for the Node process today. This is accepted for a local tool, but measured against REQ-NF-PERF-001/002.
- **Watch:** Spring Boot 3.5 open-source support ends before or during the build (RISK-014). Check the spring.io support table before sprint 1 and record any move to a newer line as a new ADR.
- **Neutral:** the legacy lrep-web keeps running until G3 (REQ-C-OPS-001). It is the parity reference.

## Verification

| 검증 | 방법 | 시점 |
|------|------|------|
| Stack builds on both OSes | GitHub Actions matrix on `windows-latest` and `macos-14`: `gradlew build`, `npm ci && npm run build`, `npm test` | Sprint 1 (S1-04) |
| Loopback only | Integration test: the server refuses a non-loopback `Host`, a cross-origin write and a non-JSON write (REQ-NF-SEC-001) | Sprint 1 (S1-06) |
| No shell in process calls | ArchUnit rule: only `com.kosign.lrep.process` may use `ProcessBuilder`, and `Runtime.exec` is banned. Test with a path containing spaces (REQ-NF-COMPAT-001) | Sprint 1 (S1-05) |
| Route parity | One parity case per MVP route against lrep-web (TEST-PLAN §Parity) | Each build sprint; all 65 before G3 |
| Performance | API P95 < 1 s and page P95 < 2 s on the `examples/legacy-shop` workspace (TEST-PLAN §Performance) | Last build sprint |
| AI context row | `기술 스택` row in CLAUDE.md and AGENTS.md §2 matches this ADR, identically (STANDARD §5.12) | Skill 03 (this change) |

---
> 근거: coach v1.20 `skills/03-draft-dev-plan/SKILL.md` §2; lrep-web `lrep/lib/design.mjs:42-48` (sections); PROPOSAL §11; REQ-C-TECH-001.
