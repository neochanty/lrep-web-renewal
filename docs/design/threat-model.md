# 위협 모델 (Threat Model) — lrep-web-renewal

> **작성 스킬**: `03-draft-dev-plan` (설계 단계, G2 전), 2026-12-14
> **Lead**: `architect` / **검토**: `security-auditor`
> **방법론**: STRIDE + 공격 표면(Attack Surface) 분석
> **갱신 시점**: when the architecture, an integration or the data handled changes (each change through an ADR)
> **Profile**: `standard`, `internet_facing: false`, `sensitive_data: []`, `regulated: false` (state file `security`)

---

## 1. 범위 / 신뢰 경계 (Trust Boundaries)

- **System:** the renewed LREP on one machine: React SPA, Spring Boot API, process gateway, workspace files ([architecture-overview.md](architecture-overview.md)).
- **Trust boundaries:**
  - B1: browser ↔ API on `127.0.0.1` (other web pages and other local processes can reach loopback).
  - B2: API ↔ child processes (`lrep`, `claude`, `git`, Chromium).
  - B3: agent (Claude Code) ↔ files: workspace, masked copy, legacy, home folder.
  - B4: machine ↔ Anthropic API (AI egress, EGRESS-20261214-01).
  - B5: machine ↔ git remote (push by a person).
  - B6: build ↔ third-party packages (Maven Central, npm).
- **Assets:** the legacy source and any secrets or PII inside it; the masked copy; workspace documents and gate signatures; the run ledger; `~/.lrep/settings.json` and `~/.claude.json`; the developer's machine itself (agents run commands); agent spend.

### 데이터 흐름(DFD) 개요

```mermaid
flowchart LR
  web[Other web pages / local processes] -.B1.-> api
  user([Person]) -->|B1| spa[React SPA] --> api[Spring Boot API 127.0.0.1]
  api -->|B2| pg[Process gateway]
  pg --> lrep[lrep CLI]
  pg --> claude[Claude Code agent]
  pg --> git[git]
  pg --> chrome[Chromium]
  claude -->|B3| files[(Workspace + masked copy)]
  claude -.B3 denied.-> legacy[(Legacy source)]
  claude -->|B4| anthropic[[Anthropic API]]
  git -->|B5 person only| remote[[Git remote]]
  build[Build] -->|B6| pkgs[[Maven / npm]]
```

## 2. STRIDE 위협 분석

| ID | 컴포넌트/흐름 | STRIDE | 위협 시나리오 | 영향 | 완화책 | 연계 ADR / REQ |
|----|--------------|--------|--------------|------|--------|----------------|
| TM-001 | B1 browser → API | **S**poofing | A malicious web page uses DNS rebinding to reach `127.0.0.1` under its own host name and call the API | 높음 | Bind to `127.0.0.1`; reject any `Host` that is not loopback | REQ-NF-SEC-001; ADR-001 Decision 4 |
| TM-002 | B1 browser → API | **T**ampering | Cross-site request forgery: a web page posts a form to `http://127.0.0.1:<port>/api/...` to resolve a decision or start a run | 높음 | Writes accepted only as same-origin `application/json` (Origin check); form and text content types refused | REQ-NF-SEC-001 |
| TM-003 | B2 API → processes | **T**ampering / **E**oP | Command injection through a folder name, group id or prompt passed to `lrep`, `git` or `claude` | 높음 | `ProcessBuilder` with argument lists only, never a shell; ArchUnit bans `Runtime.exec`; tests with paths containing spaces and shell characters | REQ-F-API-002, REQ-NF-COMPAT-001; ADR-001 Decision 3 |
| TM-004 | B3 agent → legacy / masked copy | **T**ampering | An agent edits the legacy or the masked copy | 높음 | Guard hook refuses agent access to the original legacy and writes to the masked copy (`kit/claude/hooks/guard.mjs:154`); legacy read-only | REQ-F-SEC-002, REQ-NF-SEC-002 |
| TM-005 | Agent runs | **R**epudiation | Nobody can tell which agent or person did an action | 중간 | Append-only run ledger, history and blocked-actions log, kept in git | REQ-F-RUN-004, REQ-NF-OPS-002 |
| TM-006 | Gates | **R**epudiation / **T**ampering | A gate status or signature is written by hand, or a signed document changes after signing | 높음 | Hash-bound signatures; LREP never signs; hand-written statuses and signatures are caught; a changed document turns the signature `changed` | REQ-F-GATE-002 |
| TM-007 | B4 agent → Anthropic | **I**nfo disclosure | Secrets or PII in the legacy are sent to the AI | 높음 | Agents read only the masked copy; the masked copy is never committed; egress approved by InfoSec | REQ-F-SEC-002, REQ-NF-SEC-003, REQ-C-EGRESS-001 |
| TM-008 | B1 API → files | **I**nfo disclosure | Path traversal through `fs`, `files`, `legacy/file` or `legacy/asset` reads files outside the workspace or the legacy | 높음 | Every path parameter is canonicalised and must stay inside the allowed root; parity tests confirm the legacy behaviour, and any difference is an owner decision | REQ-NF-SEC-001, REQ-NF-SEC-002 |
| TM-009 | Reports and UI | **I**nfo disclosure | A scan report, log or error response shows a secret value | 중간 | Reports show file, line and kind, never the value; no stack traces in responses | REQ-NF-SEC-003 |
| TM-010 | Agent runs | **D**oS | A runaway agent burns budget or loops | 중간 | Budget per run USD 5 (`--max-budget-usd`); cancel from the Runs monitor; today's spend shown | REQ-C-COST-001, REQ-F-RUN-002 |
| TM-011 | Analysis | **D**oS | Analysis of a large legacy freezes the UI | 낮음 | Analysis runs as a background process with progress; UI stays usable | REQ-NF-SCALE-001 |
| TM-012 | B3 agent → shell | **E**oP | An agent runs `git push`, `rm -rf`, deploy or destructive SQL, resolves a decision, or weakens guardrails or gates | 높음 | Claude Code permission system as the primary control; deny rules as the second; unknown commands need a person; human-only actions stay human | REQ-NF-SEC-002, REQ-C-HUMAN-001; RISK-006 |
| TM-013 | B3 legacy text → agent | **E**oP | Prompt injection: comments in the legacy tell the agent to run commands or leak files | 높음 | Same controls as TM-012; read-only and docs-only agent scopes; every run is reviewed by a person before its result counts | REQ-NF-SEC-002, REQ-F-RUN-003 |
| TM-014 | Setup | **S**poofing | Claude Code trust is written for a folder the user did not choose | 중간 | Trust is written only on an explicit user action (Create workspace, Update tool, Trust this workspace) for the chosen folder | REQ-F-SETUP-005 |
| TM-015 | B6 build → packages | **T**ampering | A compromised or vulnerable dependency | 중간 | Lockfiles; pinned versions; OWASP Dependency Check and npm audit on every PR; SBOM | REQ-NF-SEC-004; RISK-004 |
| TM-016 | Hooks | **E**oP | Hooks declared in an agent's frontmatter do not apply when it runs as the main session | 중간 | Keep the global guard as well as the per-agent hooks | REQ-NF-SEC-002; RISK-010 |
| TM-017 | B5 git → remote | **I**nfo disclosure | The masked copy, `.lrep/legacy-safe/` or a secret gets committed and pushed | 높음 | `.gitignore` keeps the masked copy out; pre-commit re-scan and gitleaks; only a person pushes | REQ-NF-SEC-003, REQ-C-HUMAN-001 |

> STRIDE 6개 범주를 모든 신뢰 경계 횡단 흐름에 1회 이상 검토했는가? ☑ B1: S, T, I. B2: T, E. B3: T, R, E. B4: I. B5: I. B6: T. Spoofing of a user is not applicable: there is one local user and no login (TM-R1).

## 3. 공격 표면 (Attack Surface)

| 표면 | 노출 | 인증/인가 | 입력 검증 | 비고 |
|------|------|-----------|-----------|------|
| REST API `/api/*` (65 MVP routes) | Loopback only | None (single local user); loopback `Host` + same-origin JSON writes | Bean Validation on every request body; path containment | TM-001, 002, 008 |
| Static SPA files | Loopback only | None | — | Served by Spring Boot |
| Child processes | Local | OS user | Argument lists, no shell | TM-003 |
| Agent file access | Local | Claude Code permissions + guard hook | Deny rules | TM-004, 012, 013 |
| Legacy text read by agents | Local → AI | Masked copy only | Secret/PII masking | TM-007, 013 |
| `~/.lrep/settings.json`, `~/.claude.json` | Local | OS user | JSON schema | TM-014 |
| Git remote | Team | Person's git credentials (never read by LREP or agents) | — | TM-017 |
| Dependencies | Build | Registry signatures | Lockfiles, scans | TM-015 |

## 4. 미해결 위협 / 잔여 위험

| ID | 위협 | 현재 상태 | 잔여 위험 | 결정 | 결재 |
|----|------|----------|-----------|------|------|
| TM-R1 | No authentication: any process running as the same OS user can call the loopback API | OPEN (by design, as lrep-web) | L | Accept: local tool, `internet_facing: false`; same-user processes already have the user's file access | PM + InfoSec at G2 |
| TM-R2 | Deny rules are pattern-based and can be bypassed (RISK-006) | MITIGATED (permission system primary) | M | Mitigate; re-check in skill 05 | PM + InfoSec |
| TM-R3 | Prompt injection cannot be fully prevented (TM-013) | MITIGATED (scopes + human review) | M | Mitigate; re-check in skill 05 | PM + InfoSec |
| TM-R4 | Path traversal behaviour of the legacy routes is not yet confirmed (TM-008) | OPEN until the contracts | M | Confirm per route in the contracts before G2 | Architect |

No threat at CVSS ≥ 7.0 is unmitigated. TM-R4 must be closed before G2.

## 5. 완료 기준 (DoD)

- [x] 모든 신뢰 경계 횡단 흐름에 STRIDE 6범주 검토 (해당없음은 근거 명시)
- [x] 각 위협에 완화책 + 연계 ADR/REQ 매핑 (orphan 위협 0: TM-001..017 each map to a REQ-NF-SEC, REQ-F or REQ-C)
- [x] 공격 표면 표 작성 (인증·입력검증 명시)
- [ ] 잔여 위험은 PM/정보보호 결재로 수용/완화 결정 (at G2)
- [x] CVSS ≥ 7.0 상응 위협은 G2/G3 차단 조건과 연계 (TEST-PLAN §9)
