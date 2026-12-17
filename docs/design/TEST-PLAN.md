---
doc: TEST-PLAN
approval: gate G2 — signatures in docs/gates/approvals.json
---

# Test plan — lrep-web-renewal

> **Skill**: `03-draft-dev-plan` (coach v1.20.7, design step, before G2), 2026-12-16 — STANDARD §5.9 attribution
> **Version**: 1.1 (draft)
> **Written**: 2026-12-14; updated 2026-12-16 with the PM answers (set D, set F)
> **Preceded by**: [REQUIREMENTS-SPEC.md](../requirements/REQUIREMENTS-SPEC.md), [DEV-PLAN.md](DEV-PLAN.md), [ADR-001](adr/ADR-001-tech-stack.md), [ADR-002](adr/ADR-002-security.md)
> **Status**: DRAFT. It becomes APPROVED (G2) when the PM and the Architect sign.

---

## 1. Test strategy

Pyramid: unit about 70%, integration about 25%, E2E about 5%. On top of the pyramid, a **parity** layer compares every MVP route with lrep-web (RISK-012). The parity layer runs against the **frozen legacy baseline** (RISK-019): the masked copy whose date and source signature the legacy analysis and the contracts record. A later change to the legacy is not picked up by parity until the PM approves it as a change request and the baseline is moved.

| Type | Tool | Owner | Frequency |
|------|------|-------|-----------|
| Unit (backend) | JUnit 5, Mockito, AssertJ | backend-developer | Every commit |
| Unit (frontend, CLI) | Vitest, Testing Library | frontend-developer | Every commit |
| Integration (backend) | `@SpringBootTest` + MockMvc; process gateway against the real `lrep`, `git` and a stub `claude` | backend-developer + qa-engineer | Every PR |
| Architecture | ArchUnit (layering; `ProcessBuilder` only in `com.kosign.lrep.process`; no `Runtime.exec`) | code-reviewer | Every PR |
| Contract check (legacy vs contract) | Automated check per contract operation: the operation in `design/contracts/*.json` against the baseline route (`x-source`); paths, methods, field names, JSON shapes, status codes and error messages | qa-engineer | Each contract change; before G2 |
| E2E | Playwright test runner on Chromium and Edge | qa-engineer | Every sprint |
| Accessibility | axe-core inside the E2E run, WCAG 2.1 AA | frontend-developer, then QA | Every PR |
| Parity | LREP parity against the frozen baseline: one case per contract endpoint, run with `lrep parity` (`lrep/lib/parity.mjs:1-4`) | qa-engineer | Every sprint, for the routes built |
| Performance / load | k6 (API), Playwright timings (pages) | qa-engineer | S3 and S7 |
| Security | gitleaks (L1), coach security-auditor, SpotBugs + FindSecBugs, OWASP Dependency Check, npm audit (L2); ADR-002 controls for team identity data | security-auditor | Every PR |

External dependencies in integration tests: `claude` is replaced by a stub that replays recorded stream-json events, so no AI call and no cost happens in CI. `git` and `lrep` are real. Chromium is real in E2E only.

## 2. Coverage targets

The targets are the harness defaults, unchanged (PM, 2026-12-16, set D).

| Metric | Target | Tool |
|------|------|------|
| Line coverage | ≥ 80% (backend, frontend, CLI) | JaCoCo; Vitest v8 coverage |
| Branch coverage | ≥ 70% | JaCoCo; Vitest v8 coverage |
| Core classes (process gateway, loopback filter, signature hashing, path checks) | ≥ 95% line | JaCoCo |
| E2E | TOP 5 scenarios (§7.1) | Playwright |
| Load | 2 concurrent clients (§6) | k6, Playwright |
| Legacy-vs-contract check | 0 differences for every contract operation (KPI 3); 65 / 65 MVP routes at G2 | Contract check report |
| Parity | 65 / 65 MVP routes against the frozen baseline (REQ-F-API-001) | `lrep parity` report |
| Requirements | Every Must REQ-ID has at least one passing test of the kind named in REQUIREMENTS-SPEC "Verification" | `requirements-trace.csv` (generated) |

CI fails a PR when line or branch coverage drops below the target.

## 3. 7-dimension self-assessment

Dimensions and weights as the coach template: completeness 20, traceability 15, security 20, performance 10, readability 15, standard compliance 10, test coverage 10. Threshold **90 / 100** (REQ-NF-SEC-004). Below 90: fix the weakest dimension and regenerate, up to 5 times; after that, escalate to the PM.

## 4. Cross-validation

| Item | Content |
|------|------|
| When | Skill 05, once (profile `standard`) |
| Tool | OpenAI Codex (another vendor) |
| Precondition | Redaction scan with 0 findings, plus its own egress record EGRESS-…-02 (PM + InfoSec) |
| Output | `reviews/cross-validation-1.md` |
| Blocking threshold | CVSS v3.1 ≥ 7.0 |

## 5. Security tests

The security level is confirmed by a person when skill 05 first runs. The security audit includes [ADR-002](adr/ADR-002-security.md) (team identity data, AMB-008; REQ-NF-SEC-005).

| Level | Tool | When |
|------|------|------|
| L1 | gitleaks, pre-commit; LREP's own re-scan of what the team writes before a commit and before a gate (REQ-NF-SEC-003) | Every commit |
| L2 | coach security-auditor, SpotBugs + FindSecBugs, OWASP Dependency Check, npm audit, SBOM (CycloneDX) and OSS licences | Every PR (GitHub Actions) |
| L3 | prod-gate checklist | 해당 없음 for G2; before G3 release |

### OWASP Top 10

| ID | Item | In this system | How verified |
|----|------|--------------|---------|
| A01 | Broken Access Control | Loopback-only bind, loopback `Host`, same-origin JSON writes; path parameters stay inside the workspace | Integration tests TM-001, TM-002, TM-008 |
| A02 | Cryptographic Failures | SHA-256 signature hashes only; no stored secrets | Unit tests (REQ-F-GATE-002) |
| A03 | Injection | Process arguments as a list, never through a shell; paths with spaces | ArchUnit + integration (TM-003) |
| A04 | Insecure Design | Threat model (STRIDE); ADR-002 | Review at G2 |
| A05 | Security Misconfiguration | Bound address, Actuator endpoints limited to `health`, no stack traces in responses | Integration tests |
| A06 | Vulnerable Components | Dependency Check, npm audit, SBOM | L2 every PR |
| A07 | Identification & Auth | 해당 없음: single local user, no login (internet_facing false); identity is the settings name and the roster | Residual risk TM-R1 |
| A08 | Software & Data Integrity | Hash-bound signatures; append-only run ledger; lockfiles | Unit + integration (REQ-F-GATE-002, REQ-F-RUN-004) |
| A09 | Logging & Monitoring | Run ledger, history, blocked actions (REQ-F-RUN-004); team names and e-mails not written to logs beyond what ADR-002 allows | Integration tests |
| A10 | SSRF | No outbound HTTP from the backend in MVP; the parity client targets localhost only (later) | Static check: no HTTP client outside the `parity` package |

## 6. Performance / load tests

Conditions as REQ-NF-PERF: production build, developer laptop, `examples/legacy-shop` workspace. LREP is a single-user local tool, so "2× load" means **2 concurrent clients** running the scripted session (harness default, unchanged).

| Scenario | Load | Duration | Pass criterion |
|---------|------|------|---------|
| API browse (all read routes of the 21 screens) | 2 concurrent clients | 10 min | P95 < 1 s; 0 errors (REQ-NF-PERF-001) |
| Page load (21 MVP screens) | 2 concurrent browsers | 10 rounds | P95 < 2 s (REQ-NF-PERF-002) |
| Analysis of a 5,000-file legacy | 1 run, UI used during it | Until done | ≤ 10 min; progress shown; UI P95 < 1 s during the run (REQ-NF-SCALE-001) |

## 7. Parity tests

| Item | Content |
|------|------|
| Definition | The same request to lrep-web and to the renewal returns the same status and the same JSON body, except fields listed as ignored, as LREP's parity does (`lrep/lib/design.mjs:371`, `lrep/lib/parity.mjs:1-4`) |
| Baseline | lrep-web at the frozen baseline (RISK-019): the masked-copy date and source signature recorded in the legacy analysis and the contracts. The parity report names the baseline it ran against (set F) |
| Comparison | JSON compared after canonical key order. Ignored fields (timestamps, run ids, absolute paths) are listed per endpoint in its contract and reviewed by a person |
| Tool | `lrep parity` against two local servers on two loopback ports: lrep-web at the baseline (`next start -H 127.0.0.1`) and the renewal |
| Data | A fresh copy of the `examples/legacy-shop` workspace for each run; the two servers never write to the same copy |
| Case count | At least 1 per contract endpoint (65 MVP routes), plus one error case for each write route |
| Pass criterion | 100%, or a difference accepted by a recorded owner decision |

### 7.0 Legacy-vs-contract check (before parity)

Each contract operation (W2: 35 operations in `design/contracts/platform.json`, `starting.json` and `understand.json`; the rest in W3) has an **automated check** that compares the operation with its baseline route file (`x-source`): path, method, parameters, field names, JSON shape, status codes and error messages. The check must show **0 differences** for every operation (KPI 3). An `x-open-question` is reported as open, not as a pass. G2 carries the check table for all 65 MVP routes, with the baseline date and source signature.

### 7.1 E2E TOP 5

| # | Scenario | REQ |
|---|----------|-----|
| E2E-1 | First run: Setup, create a workspace beside the legacy, analyse with progress, see the menu | REQ-F-SETUP-001..002, REQ-F-NAV-001 |
| E2E-2 | Protect: build the masked copy and see a clean scan report (file, line, kind only) | REQ-F-SEC-001..002 |
| E2E-3 | Confirm menu groups, choose the scope, answer an owner decision | REQ-F-GROUP-001, REQ-F-SCOPE-001, REQ-F-DEC-001 |
| E2E-4 | Agent run with a stub CLI: start from the console, watch the live stream, see cost, accept the review | REQ-F-RUN-001..003 |
| E2E-5 | Gates: sign G1 by role; edit a signed document and see the signature turn `changed`; see the `samePerson` WARN | REQ-F-GATE-001..003 |

## 8. Test environments

| Environment | Purpose | Data |
|------|------|--------|
| local (Windows 11) | Developer PC; path with spaces, e.g. `D:\Real Projects COOCON\…` | `examples/legacy-shop` fixture and synthetic workspaces |
| local (macOS 14+) | Developer PC | Same |
| CI | GitHub Actions `windows-latest` and `macos-14` on every PR to `dev` | Fixtures only; `claude` stubbed; no secrets |
| parity | One machine with lrep-web at the baseline and the renewal side by side on loopback | Fresh workspace copies |

There are no dev, staging or prod servers: LREP runs on each user's machine (REQ-NF-AVAIL-001). Real legacy code is never used as test data in CI; tests use `examples/legacy-shop` or synthetic files. The planted test secrets in the fixture are read from the file and never copied into test code. Test rosters use made-up names and e-mails, never real team identities (ADR-002).

## 9. Tools

| Area | Tool |
|------|------|
| Backend tests | JUnit 5, Mockito, AssertJ, Spring Boot Test (MockMvc), ArchUnit, JaCoCo |
| Frontend / CLI tests | Vitest, Testing Library, v8 coverage, ESLint, `tsc --noEmit` (as lrep-web `package.json:16-18`) |
| E2E / accessibility | Playwright test runner, axe-core |
| Contract check, parity | Legacy-vs-contract check; `lrep parity` |
| Load | k6 |
| Security | gitleaks, coach security-auditor, SpotBugs + FindSecBugs, Checkstyle, OWASP Dependency Check, npm audit, CycloneDX SBOM |
| CI | GitHub Actions |

## 10. Defect management

| Severity | CVSS | Handling |
|------|------|------|
| CRITICAL | ≥ 9.0 | Fix at once; blocks merge |
| HIGH | 7.0–8.9 | Fix in this sprint; blocks G3 |
| MEDIUM | 4.0–6.9 | Fix by the next sprint |
| LOW | < 4.0 | Backlog |

## 11. Deliverables

| Deliverable | When | Format |
|--------|------|------|
| Unit / integration results and coverage | Every CI run | JUnit XML + HTML |
| Legacy-vs-contract check table | Each contract change; G2 | md + csv |
| Parity report (with the baseline it ran against) | Every sprint | md + csv (`reviews/`) |
| Sprint QA report | End of sprint | md |
| Performance results | S3, S7 | md |
| Security audit (incl. ADR-002), cross-validation | Skill 05 | md |

## 12. Financial-sector additional tests

해당 없음: `regulated: false`. There is no money, keys, transactions or customer data. The only PII is limited team identity data (AMB-008), tested as ADR-002 decides.

---

**G2 approval (design gate)**
| Date | Signer | Comment | Status |
|------|--------|------|------|
| | PM 짠티 (Neo Chanthy) | | PENDING |
| | Architect 짠티 (Neo Chanthy) | `samePerson` WARN | PENDING |
