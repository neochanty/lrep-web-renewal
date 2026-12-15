---
doc: TEST-PLAN
approval: gate G2 — signatures in docs/gates/approvals.json
---

# Test plan — lrep-web-renewal

> **버전**: 1.0
> **작성일**: 2026-12-14
> **선행**: [REQUIREMENTS-SPEC.md](../requirements/REQUIREMENTS-SPEC.md), [DEV-PLAN.md](DEV-PLAN.md), [ADR-001](adr/ADR-001-tech-stack.md)
> **상태**: DRAFT. It becomes APPROVED (G2) when the PM and the Architect sign.

---

## 1. 테스트 전략

Pyramid: unit about 70%, integration about 25%, E2E about 5%. On top of the pyramid, a **parity** layer compares every MVP route with the running lrep-web (RISK-012).

| 유형 | 도구 | 책임 | 빈도 |
|------|------|------|------|
| 단위 (backend) | JUnit 5, Mockito, AssertJ | backend-developer | Every commit |
| 단위 (frontend, CLI) | Vitest, Testing Library | frontend-developer | Every commit |
| 통합 (backend) | `@SpringBootTest` + MockMvc; process gateway against the real `lrep`, `git` and a stub `claude` | backend-developer + qa-engineer | Every PR |
| 아키텍처 | ArchUnit (layering; `ProcessBuilder` only in `com.kosign.lrep.process`; no `Runtime.exec`) | code-reviewer | Every PR |
| E2E | Playwright test runner on Chromium and Edge | qa-engineer | Every sprint |
| 접근성 | axe-core inside the E2E run, WCAG 2.1 AA | frontend-developer, then QA | Every PR |
| Parity | LREP parity: one case per contract endpoint, run with `lrep parity` (`lrep/lib/parity.mjs:1-4`) | qa-engineer | Every sprint, for the routes built |
| 성능 / 부하 | k6 (API), Playwright timings (pages) | qa-engineer | S3 and S7 |
| 보안 | gitleaks (L1), coach security-auditor, SpotBugs + FindSecBugs, OWASP Dependency Check, npm audit (L2) | security-auditor | Every PR |

External dependencies in integration tests: `claude` is replaced by a stub that replays recorded stream-json events, so no AI call and no cost happens in CI. `git` and `lrep` are real. Chromium is real in E2E only.

## Coverage targets

| 지표 | 목표 | 도구 |
|------|------|------|
| 라인 커버리지 | ≥ 80% (backend, frontend, CLI) | JaCoCo; Vitest v8 coverage |
| 브랜치 커버리지 | ≥ 70% | JaCoCo; Vitest v8 coverage |
| 핵심 클래스 (process gateway, loopback filter, signature hashing, path checks) | ≥ 95% line | JaCoCo |
| Parity | 65 / 65 MVP routes (REQ-F-API-001) | `lrep parity` report |
| Requirements | Every Must REQ-ID has at least one passing test of the kind named in REQUIREMENTS-SPEC "검증" | `mapping/trace/requirements-trace.csv` |

CI fails a PR when line or branch coverage drops below the target.

## 3. 7 차원 자체 평가

Dimensions and weights as the coach template: 완성도 20, 추적성 15, 보안 20, 성능 10, 가독성 15, 표준 준수 10, 테스트 커버리지 10. Threshold **90 / 100** (REQ-NF-SEC-004). Below 90: fix the weakest dimension and regenerate, up to 5 times; after that, escalate to the PM.

## 4. 교차 검증

| 항목 | 내용 |
|------|------|
| 시점 | Skill 05, once (profile `standard`) |
| 도구 | OpenAI Codex (another vendor) |
| 전제 | Redaction scan with 0 findings, plus a new egress approval EGRESS-…-02 (PM + InfoSec) |
| 산출물 | `reviews/cross-validation-1.md` |
| 차단 임계 | CVSS v3.1 ≥ 7.0 |

## 5. 보안 테스트

| 단계 | 도구 | 시점 |
|------|------|------|
| L1 | gitleaks, pre-commit; LREP's own re-scan of what the team writes before a commit and before a gate (REQ-NF-SEC-003) | Every commit |
| L2 | coach security-auditor, SpotBugs + FindSecBugs, OWASP Dependency Check, npm audit, SBOM (CycloneDX) and OSS licences | Every PR (GitHub Actions) |
| L3 | prod-gate checklist | 해당 없음 for G2; before G3 release |

### OWASP Top 10

| ID | 항목 | 이 시스템에서 | 검증 방법 |
|----|------|--------------|---------|
| A01 | Broken Access Control | Loopback-only bind, loopback `Host`, same-origin JSON writes; path parameters stay inside the workspace | Integration tests TM-001, TM-002, TM-008 |
| A02 | Cryptographic Failures | SHA-256 signature hashes only; no stored secrets | Unit tests (REQ-F-GATE-002) |
| A03 | Injection | Process arguments as a list, never through a shell; paths with spaces | ArchUnit + integration (TM-003) |
| A04 | Insecure Design | Threat model (STRIDE) | Review at G2 |
| A05 | Security Misconfiguration | Bound address, Actuator endpoints limited to `health`, no stack traces in responses | Integration tests |
| A06 | Vulnerable Components | Dependency Check, npm audit, SBOM | L2 every PR |
| A07 | Identification & Auth | 해당 없음: single local user, no login (internet_facing false); identity is the settings name and the roster | Residual risk TM-R1 |
| A08 | Software & Data Integrity | Hash-bound signatures; append-only run ledger; lockfiles | Unit + integration (REQ-F-GATE-002, REQ-F-RUN-004) |
| A09 | Logging & Monitoring | Run ledger, history, blocked actions (REQ-F-RUN-004) | Integration tests |
| A10 | SSRF | No outbound HTTP from the backend in MVP; the parity client targets localhost only (later) | Static check: no HTTP client outside the `parity` package |

## 6. 성능 / 부하 테스트

Conditions as REQ-NF-PERF: production build, developer laptop, `examples/legacy-shop` workspace. LREP is a single-user local tool, so "2× load" means **2 concurrent clients** running the scripted session.

| 시나리오 | 부하 | 기간 | 합격 기준 |
|---------|------|------|---------|
| API browse (all read routes of the 21 screens) | 2 concurrent clients | 10 min | P95 < 1 s; 0 errors (REQ-NF-PERF-001) |
| Page load (21 MVP screens) | 2 concurrent browsers | 10 rounds | P95 < 2 s (REQ-NF-PERF-002) |
| Analysis of a 5,000-file legacy | 1 run, UI used during it | Until done | ≤ 10 min; progress shown; UI P95 < 1 s during the run (REQ-NF-SCALE-001) |

## 7. Parity 테스트

| 항목 | 내용 |
|------|------|
| 정의 | The same request to lrep-web and to the renewal returns the same status and the same JSON body, except fields listed as ignored, as LREP's parity does (`lrep/lib/design.mjs:371`, `lrep/lib/parity.mjs:1-4`) |
| 비교 | JSON compared after canonical key order. Ignored fields (timestamps, run ids, absolute paths) are listed per endpoint in its contract and reviewed by a person |
| 도구 | `lrep parity` against two local servers on two loopback ports: lrep-web (`next start -H 127.0.0.1`) and the renewal |
| 데이터 | A fresh copy of the `examples/legacy-shop` workspace for each run; the two servers never write to the same copy |
| 케이스 수 | At least 1 per contract endpoint (65), plus one error case for each write route |
| 합격 기준 | 100%, or a difference accepted by a recorded owner decision |

### E2E TOP 5

| # | Scenario | REQ |
|---|----------|-----|
| E2E-1 | First run: Setup, create a workspace beside the legacy, analyse with progress, see the menu | REQ-F-SETUP-001..002, REQ-F-NAV-001 |
| E2E-2 | Protect: build the masked copy and see a clean scan report (file, line, kind only) | REQ-F-SEC-001..002 |
| E2E-3 | Confirm menu groups, choose the scope, answer an owner decision | REQ-F-GROUP-001, REQ-F-SCOPE-001, REQ-F-DEC-001 |
| E2E-4 | Agent run with a stub CLI: start from the console, watch the live stream, see cost, accept the review | REQ-F-RUN-001..003 |
| E2E-5 | Gates: sign G1 by role; edit a signed document and see the signature turn `changed`; see the `samePerson` WARN | REQ-F-GATE-001..003 |

## Test environments

| 환경 | 용도 | 데이터 |
|------|------|--------|
| local (Windows 11) | Developer PC; path with spaces, e.g. `D:\Real Projects COOCON\…` | `examples/legacy-shop` fixture and synthetic workspaces |
| local (macOS 14+) | Developer PC | Same |
| CI | GitHub Actions `windows-latest` and `macos-14` on every PR to `dev` | Fixtures only; `claude` stubbed; no secrets |
| parity | One machine with lrep-web and the renewal side by side on loopback | Fresh workspace copies |

There are no dev, staging or prod servers: LREP runs on each user's machine (REQ-NF-AVAIL-001). Real legacy code is never used as test data in CI; tests use `examples/legacy-shop` or synthetic files. The planted test secrets in the fixture are read from the file and never copied into test code.

## Tools

| 영역 | 도구 |
|------|------|
| Backend tests | JUnit 5, Mockito, AssertJ, Spring Boot Test (MockMvc), ArchUnit, JaCoCo |
| Frontend / CLI tests | Vitest, Testing Library, v8 coverage, ESLint, `tsc --noEmit` (as lrep-web `package.json:16-18`) |
| E2E / accessibility | Playwright test runner, axe-core |
| Parity | `lrep parity` |
| Load | k6 |
| Security | gitleaks, coach security-auditor, SpotBugs + FindSecBugs, Checkstyle, OWASP Dependency Check, npm audit, CycloneDX SBOM |
| CI | GitHub Actions |

## 9. 결함 관리

| 등급 | CVSS | 처리 |
|------|------|------|
| CRITICAL | ≥ 9.0 | Fix at once; blocks merge |
| HIGH | 7.0–8.9 | Fix in this sprint; blocks G3 |
| MEDIUM | 4.0–6.9 | Fix by the next sprint |
| LOW | < 4.0 | Backlog |

## 10. 산출물

| 산출물 | 시점 | 형식 |
|--------|------|------|
| Unit / integration results and coverage | Every CI run | JUnit XML + HTML |
| Parity report | Every sprint | md + csv (`reviews/`) |
| Sprint QA report | End of sprint | md (`docs/reports/`) |
| Performance results | S3, S7 | md |
| Security audit, cross-validation | Skill 05 | md |

## 11. 금융권 추가 테스트

해당 없음: `regulated: false`. There is no money, PII, keys or transactions.

---

**G2 결재 (설계 게이트)**
| 일자 | 결재자 | 의견 | 상태 |
|------|--------|------|------|
| | PM 짠티 (Neo Chanthy) | | PENDING |
| | Architect 짠티 (Neo Chanthy) | `samePerson` WARN | PENDING |
