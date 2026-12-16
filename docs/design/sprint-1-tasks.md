# Sprint 1 task list — lrep-web-renewal

> Skill 03, 2026-12-14; updated 2026-12-16. Sprint 1 starts after G2: 2027-01-26 → 2027-02-05 (forecast, [DEV-PLAN](DEV-PLAN.md)).
> Scope: foundation + Epic JOB-008 Platform (6 route files, 8 operations in `design/contracts/platform.json`). Drafted for PM + Tech Lead (짠티, both roles); **the list is confirmed at G2** (PM, 2026-12-16).
> Stack: Spring Boot 3.5 / Java 21 / Gradle Kotlin DSL; React 19 + Vite + TypeScript + Tailwind 3.4 ([ADR-001](adr/ADR-001-tech-stack.md)). Security decisions: [ADR-002](adr/ADR-002-security.md).
> No code is written before G2 is signed.

## Goal

A walking skeleton that builds and passes CI on Windows 11 and macOS 14. It binds to 127.0.0.1 with the loopback and same-origin guard, calls `lrep` through the process gateway, and serves the 6 Platform routes (8 operations) at parity with lrep-web at the frozen baseline.

## Tasks (DAG)

| ID | Task | Depends on | Owner (agent → reviewer) | REQ | Done when |
|----|------|-----------|--------------------------|-----|-----------|
| S1-01 | Check the Spring Boot 3.5 support table; pin Java 21, Spring Boot 3.5, Gradle, Node, React, Vite, Tailwind 3.4 in `libs.versions.toml` and `package.json` (new ADR if the line changes, RISK-014) | — | architect → Architect | REQ-C-TECH-001 | Versions pinned; ADR added if needed |
| S1-02 | Create `backend/` (Gradle KTS, `com.kosign.lrep`, Spring Boot 3.5: Spring Web, Validation, Actuator `health` only) | S1-01 | backend-developer → code-reviewer | REQ-C-TECH-001 | `gradlew build` green |
| S1-03 | Create `frontend/` (React 19 + Vite + TS + Tailwind 3.4 with lrep-web `design/tokens.json` and `design/tailwind.preset.cjs`); copy `lrep/`, `kit/`, `design/` from the lrep-web baseline unchanged, with source notes | S1-01 | frontend-developer → code-reviewer | REQ-C-PRIO-001, REQ-C-KIT-001 | `npm run build`, `npm test` green |
| S1-04 | GitHub Actions L2 on PRs to `dev`: matrix `windows-latest` + `macos-14`; build, tests, coverage gate 80/70, gitleaks, Dependency Check, npm audit, coach security-auditor | S1-02, S1-03 | qa-engineer → security-auditor | REQ-NF-COMPAT-001, REQ-NF-SEC-004 | First PR green on both OSes |
| S1-05 | Process gateway `com.kosign.lrep.process`: argument lists, timeouts, cancel, stream reading; ArchUnit rule (no `Runtime.exec`, `ProcessBuilder` only here); tests with a path containing spaces | S1-02 | backend-developer → code-reviewer | REQ-F-API-002, REQ-NF-COMPAT-001 | Tests green on both OSes (TM-003) |
| S1-06 | Loopback filter: bind 127.0.0.1; refuse non-loopback `Host`, cross-origin writes, non-JSON writes with the legacy guard's status codes and messages; no stack traces in errors | S1-02 | backend-developer → security-auditor | REQ-NF-SEC-001 | Integration tests TM-001, TM-002 green |
| S1-07 | Workspace store: read/write JSON, JSONL (append-only), Markdown + frontmatter with lrep-web's layout; path containment for every path parameter; team names and e-mails not logged beyond what ADR-002 allows | S1-02 | backend-developer → code-reviewer | REQ-F-RUN-004, REQ-NF-SEC-005 | Unit tests ≥ 95% line (TM-008) |
| S1-08 | Platform routes from `design/contracts/platform.json`: `fs` GET, `files` GET, `settings` GET + POST, `models` (2), `health` GET, `agents` GET, with `// source: lrep-web file:line` | S1-05, S1-06, S1-07 | backend-developer → code-reviewer | REQ-F-API-001 | 6 controllers, 8 operations; contract tests green |
| S1-09 | SPA shell: left menu exactly as lrep-web (sections, items, icons, part labels), top bar, Setup & settings page wired to `settings` | S1-03, S1-08 | frontend-developer → code-reviewer | REQ-F-NAV-001, REQ-F-SETUP-004 | E2E menu test green |
| S1-10 | Parity harness: lrep-web at the frozen baseline and the renewal on two loopback ports, fresh workspace copies; Platform cases | S1-08 | qa-engineer → Architect | REQ-F-API-001 | 8 / 8 operation cases pass (RISK-012, RISK-018, RISK-019) |
| S1-11 | Start scripts `lrep-web.cmd` / `lrep-web.sh` that check JDK 21 and Node ≥ 20.9; CLAUDE.md / AGENTS.md / README **Commands** updated | S1-02, S1-03 | docs-writer → Tech Lead | REQ-NF-USE-001, REQ-NF-COMPAT-001 | Commands documented; runs on both OSes (RISK-015) |
| S1-12 | Sprint 1 report in the feature's `reviews/`; trace rows in the generated `requirements-trace.csv` | S1-01..11 | trace-mapper → PM | REQ-F-STD-001 | PM review done |

```mermaid
flowchart LR
  S101[S1-01] --> S102[S1-02] & S103[S1-03]
  S102 --> S104[S1-04] & S105[S1-05] & S106[S1-06] & S107[S1-07] & S111[S1-11]
  S103 --> S104 & S109[S1-09] & S111
  S105 & S106 & S107 --> S108[S1-08]
  S108 --> S109 & S110[S1-10]
  S104 & S109 & S110 & S111 --> S112[S1-12]
```

## Out of sprint 1

The other 59 MVP routes (sprints 2–6), the 13 later routes, E2E TOP 5 (S7), performance (S3, S7), skill 05 (after S7).
