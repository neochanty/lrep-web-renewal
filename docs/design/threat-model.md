# Threat Model — lrep-web-renewal

> **Skill**: `03-draft-dev-plan` (design step, before G2), 2026-12-14; ADR-002 links added 2026-12-16
> **Lead**: `architect` / **Review**: `security-auditor`
> **Method**: STRIDE + attack surface analysis
> **Update when**: the architecture, an integration or the data handled changes (each change through an ADR)
> **Profile**: `standard`, `internet_facing: false`, `sensitive_data: [team-identity]` (AMB-008, 2026-12-16), `regulated: false` (state file `security`)
> **Security decisions**: [ADR-002 — security, limited team-identity PII](adr/ADR-002-security.md) (Proposed; final at G2)

---

## 1. Scope and trust boundaries

- **System:** the renewed LREP on one machine: React SPA, Spring Boot API, process gateway, workspace files ([architecture-overview.md](architecture-overview.md)).
- **Trust boundaries:**
  - B1: browser ↔ API on `127.0.0.1` (other web pages and other local processes can reach loopback).
  - B2: API ↔ child processes (`lrep`, `claude`, `git`, Chromium).
  - B3: agent (Claude Code) ↔ files: workspace, masked copy, legacy, home folder.
  - B4: machine ↔ AI vendors: the Anthropic API (AI egress, EGRESS-20261214-01, EGRESS-20261216-01) and, at skill 05, OpenAI Codex (its own egress record).
  - B5: machine ↔ git remote (push by a person).
  - B6: build ↔ third-party packages (Maven Central, npm).
- **Assets:** the legacy source and any secrets or PII inside it; the masked copy; workspace documents and gate signatures; the run ledger; team identities (names and work e-mails in the team roster and git identities, AMB-008); `~/.lrep/settings.json` and `~/.claude.json`; the developer's machine itself (agents run commands); agent spend.

### Data flow overview (DFD)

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
  files -.B4 own egress record.-> codex[[OpenAI Codex at 05]]
  git -->|B5 person only| remote[[Git remote]]
  build[Build] -->|B6| pkgs[[Maven / npm]]
```

## 2. STRIDE threat analysis

| ID | Component / flow | STRIDE | Threat scenario | Impact | Mitigation | Linked ADR / REQ |
|----|------------------|--------|-----------------|--------|------------|------------------|
| TM-001 | B1 browser → API | **S**poofing | A malicious web page uses DNS rebinding to reach `127.0.0.1` under its own host name and call the API | High | Bind to `127.0.0.1`; reject any `Host` that is not loopback. The legacy `checkRequest` / `requireWorkspace` guard becomes a Spring filter or interceptor with the same status codes ([ADR-002 SC-06](adr/ADR-002-security.md)) | REQ-NF-SEC-001; ADR-001 Decision 4; [ADR-002](adr/ADR-002-security.md) |
| TM-002 | B1 browser → API | **T**ampering | Cross-site request forgery: a web page posts a form to `http://127.0.0.1:<port>/api/...` to resolve a decision or start a run | High | Writes accepted only as same-origin `application/json` (Origin check); form and text content types refused; enforced by the same filter or interceptor ([ADR-002 SC-06](adr/ADR-002-security.md)) | REQ-NF-SEC-001; [ADR-002](adr/ADR-002-security.md) |
| TM-003 | B2 API → processes | **T**ampering / **E**oP | Command injection through a folder name, group id or prompt passed to `lrep`, `git` or `claude` | High | `ProcessBuilder` with argument lists only, never a shell; ArchUnit bans `Runtime.exec`; tests with paths containing spaces and shell characters | REQ-F-API-002, REQ-NF-COMPAT-001; ADR-001 Decision 3 |
| TM-004 | B3 agent → legacy / masked copy | **T**ampering | An agent edits the legacy or the masked copy | High | Guard hook refuses agent access to the original legacy and writes to the masked copy (`kit/claude/hooks/guard.mjs:154`); legacy read-only ([ADR-002 SC-03](adr/ADR-002-security.md)) | REQ-F-SEC-002, REQ-NF-SEC-002; [ADR-002](adr/ADR-002-security.md) |
| TM-005 | Agent runs | **R**epudiation | Nobody can tell which agent or person did an action | Medium | Append-only run ledger, history and blocked-actions log, kept in git | REQ-F-RUN-004, REQ-NF-OPS-002 |
| TM-006 | Gates | **R**epudiation / **T**ampering | A gate status or signature is written by hand, or a signed document changes after signing | High | Hash-bound signatures; LREP never signs; hand-written statuses and signatures are caught; a changed document turns the signature `changed` | REQ-F-GATE-002 |
| TM-007 | B4 agent → Anthropic | **I**nfo disclosure | Secrets or PII in the legacy are sent to the AI | High | Agents read only the masked copy; the masked copy is never committed; egress approved (EGRESS-20261214-01; planning-chat reads recorded in EGRESS-20261216-01); region has no data-residency requirement ([ADR-002 SC-03, SC-05](adr/ADR-002-security.md)) | REQ-F-SEC-002, REQ-NF-SEC-003, REQ-C-EGRESS-001; [ADR-002](adr/ADR-002-security.md) |
| TM-008 | B1 API → files | **I**nfo disclosure | Path traversal through `fs`, `files`, `legacy/file` or `legacy/asset` reads files outside the workspace or the legacy | High | Every path parameter is canonicalised and must stay inside the allowed root; parity tests confirm the legacy behaviour, and any difference is an owner decision ([ADR-002 SC-08](adr/ADR-002-security.md)) | REQ-NF-SEC-001, REQ-NF-SEC-002; [ADR-002](adr/ADR-002-security.md) |
| TM-009 | Reports and UI | **I**nfo disclosure | A scan report, log or error response shows a secret value | Medium | Reports show file, line and kind, never the value; no stack traces in responses ([ADR-002 SC-01, SC-02](adr/ADR-002-security.md)) | REQ-NF-SEC-003; [ADR-002](adr/ADR-002-security.md) |
| TM-010 | Agent runs | **D**oS | A runaway agent burns budget or loops | Medium | Budget per run USD 5 (`--max-budget-usd`); cancel from the Runs monitor; today's spend shown | REQ-C-COST-001, REQ-F-RUN-002 |
| TM-011 | Analysis | **D**oS | Analysis of a large legacy freezes the UI | Low | Analysis runs as a background process with progress; UI stays usable | REQ-NF-SCALE-001 |
| TM-012 | B3 agent → shell | **E**oP | An agent runs `git push`, `rm -rf`, deploy or destructive SQL, resolves a decision, or weakens guardrails or gates | High | Claude Code permission system as the primary control; deny rules as the second; unknown commands need a person; human-only actions stay human | REQ-NF-SEC-002, REQ-C-HUMAN-001; RISK-006 |
| TM-013 | B3 legacy text → agent | **E**oP | Prompt injection: comments in the legacy tell the agent to run commands or leak files | High | Same controls as TM-012; read-only and docs-only agent scopes; every run is reviewed by a person before its result counts | REQ-NF-SEC-002, REQ-F-RUN-003 |
| TM-014 | Setup | **S**poofing | Claude Code trust is written for a folder the user did not choose | Medium | Trust is written only on an explicit user action (Create workspace, Update tool, Trust this workspace) for the chosen folder; the workspace check stays in the request guard ([ADR-002 SC-06](adr/ADR-002-security.md)) | REQ-F-SETUP-005; [ADR-002](adr/ADR-002-security.md) |
| TM-015 | B6 build → packages | **T**ampering | A compromised or vulnerable dependency | Medium | Lockfiles; pinned versions; OWASP Dependency Check and npm audit on every PR; SBOM | REQ-NF-SEC-004; RISK-004 |
| TM-016 | Hooks | **E**oP | Hooks declared in an agent's frontmatter do not apply when it runs as the main session | Medium | Keep the global guard as well as the per-agent hooks | REQ-NF-SEC-002; RISK-010 |
| TM-017 | B5 git → remote | **I**nfo disclosure | The masked copy, `.lrep/legacy-safe/` or a secret gets committed and pushed | High | `.gitignore` keeps the masked copy out; pre-commit re-scan and L1 gitleaks; only a person pushes ([ADR-002 SC-01](adr/ADR-002-security.md)) | REQ-NF-SEC-003, REQ-C-HUMAN-001; [ADR-002](adr/ADR-002-security.md) |
| TM-018 | Team roster, git identities, logs | **I**nfo disclosure (PII) | Team members' names or work e-mails appear in a log, report, error response or a file sent outside the team | Medium | Stored as the legacy does (no encryption, behaviour identical); never printed in logs, reports or error bodies; L1 gitleaks on commits; AI sees them only through masked copies ([ADR-002 SC-01, SC-02, SC-03](adr/ADR-002-security.md)) | AMB-008; REQ-NF-SEC-003; [ADR-002](adr/ADR-002-security.md) |
| TM-019 | B4 masked copy / artefacts → other AI vendors | **I**nfo disclosure (egress) | Code or documents go to a second vendor (OpenAI Codex at skill 05) without an egress record, or unredacted | High | Every new vendor or purpose needs its own egress record, a redaction scan at 0 findings and a person's approval before sending; region has no data-residency requirement ([ADR-002 SC-04, SC-05](adr/ADR-002-security.md)) | REQ-C-EGRESS-001; [ADR-002](adr/ADR-002-security.md) |

> Were all six STRIDE categories reviewed at least once for every flow that crosses a trust boundary? ☑ B1: S, T, I. B2: T, E. B3: T, R, E. B4: I (TM-007, TM-019). B5: I. B6: T. Spoofing of a user is not applicable: there is one local user and no login (TM-R1).

## 3. Attack surface

| Surface | Exposure | Authentication / authorisation | Input validation | Notes |
|---------|----------|--------------------------------|------------------|-------|
| REST API `/api/*` (65 MVP routes) | Loopback only | None (single local user); loopback `Host` + same-origin JSON writes, in one Spring filter or interceptor ([ADR-002 SC-06](adr/ADR-002-security.md)) | Bean Validation on every request body; path containment | TM-001, 002, 008 |
| Static SPA files | Loopback only | None | — | Served by Spring Boot |
| Child processes | Local | OS user | Argument lists, no shell | TM-003 |
| Agent file access | Local | Claude Code permissions + guard hook | Deny rules | TM-004, 012, 013 |
| Legacy text read by agents | Local → AI | Masked copy only | Secret/PII masking | TM-007, 013 |
| Team roster and git identities | Local + team git remote | OS user; person's git credentials | Never logged ([ADR-002](adr/ADR-002-security.md)) | TM-018 |
| Cross-validation at 05 | Local → OpenAI | Own egress record + person's approval | Redaction scan = 0 findings | TM-019 |
| `~/.lrep/settings.json`, `~/.claude.json` | Local | OS user | JSON schema | TM-014 |
| Git remote | Team | Person's git credentials (never read by LREP or agents) | — | TM-017 |
| Dependencies | Build | Registry signatures | Lockfiles, scans | TM-015 |

## 4. Open threats and residual risk

| ID | Threat | Current state | Residual risk | Decision | Approval |
|----|--------|---------------|---------------|----------|----------|
| TM-R1 | No authentication: any process running as the same OS user can call the loopback API | OPEN (by design, as lrep-web) | L | Accept: local tool, `internet_facing: false`; same-user processes already have the user's file access | PM + InfoSec at G2 |
| TM-R2 | Deny rules are pattern-based and can be bypassed (RISK-006) | MITIGATED (permission system primary) | M | Mitigate; re-check in skill 05 | PM + InfoSec |
| TM-R3 | Prompt injection cannot be fully prevented (TM-013) | MITIGATED (scopes + human review) | M | Mitigate; re-check in skill 05 | PM + InfoSec |
| TM-R4 | Path traversal behaviour of the legacy routes is not yet confirmed (TM-008) | OPEN until the contracts | M | Confirm per route in the contracts before G2 | Architect |
| TM-R5 | Team names and work e-mails are stored unencrypted in the roster and in git history; a copied workspace or lost laptop exposes them (TM-018) | OPEN (by design, as lrep-web; [ADR-002](adr/ADR-002-security.md) option A) | L | Proposed: accept (internal, unregulated data; same exposure as any git clone) | PM at G2 |

No threat at CVSS ≥ 7.0 is unmitigated. TM-R4 must be closed before G2.

## 5. Definition of done

- [x] STRIDE's six categories reviewed for every flow that crosses a trust boundary (non-applicable ones explained)
- [x] Each threat has a mitigation and a linked ADR/REQ (no orphan threats: TM-001..019 each map to a REQ-NF-SEC, REQ-F, REQ-C or AMB; security decisions in [ADR-002](adr/ADR-002-security.md))
- [x] Attack surface table written (authentication and input validation stated)
- [ ] Residual risks accepted or mitigated by PM / InfoSec approval (at G2)
- [x] Threats equivalent to CVSS ≥ 7.0 tied to the G2/G3 blocking conditions (TEST-PLAN §9)
