---
doc: ARCHITECTURE-OVERVIEW
kept: living document, kept current during the build (not part of the G2 signature)
---

# Architecture overview — lrep-web-renewal

> Draft from skill 03, 2026-12-14; updated 2026-12-16. Stack per [ADR-001](adr/ADR-001-tech-stack.md) (Spring Boot 3.5 / Java 21; React 19 + Vite + TypeScript + Tailwind 3.4); security decisions in [ADR-002](adr/ADR-002-security.md); threats in [threat-model.md](threat-model.md).

## System at a glance (measured)

| | Legacy lrep-web | Renewal |
|---|---|---|
| Process | One Next.js process: pages + API routes (`package.json:11,31`) | One Spring Boot process: REST API + built React files |
| Bind | `127.0.0.1` (`package.json:11,15`) | `127.0.0.1` (REQ-NF-SEC-001) |
| API | 78 `src/app/api/**/route.ts`, counted in the local legacy on 2026-12-16 (PROPOSAL appendix C; `build` added, AMB-004) | 65 MVP controllers; 13 later. Contracts in `design/contracts/` (OpenAPI 3.1, one file per menu group), made from the frozen masked-copy baseline (RISK-019) |
| CLI | `lrep` Node `.mjs` (`package.json:22`) | Same `lrep`, called as a child process |
| Agents | `claude -p … --output-format stream-json` (`src/lib/server/claude-stream.ts:3`) | Same, through the process gateway |
| Storage | Files + git (`README.md:31`) | Same files, same layout |

```mermaid
flowchart LR
  user([Person at the machine]) -->|browser, http://127.0.0.1| spa[React 19 SPA<br/>Vite build, Tailwind 3.4]
  spa -->|same-origin JSON /api/*| api[Spring Boot 3.5 REST API<br/>com.kosign.lrep]
  api --> guard[Loopback + same-origin filter]
  api --> svc[Services per menu part]
  svc --> fsw[(Workspace files<br/>docs/, mapping/, reviews/, .lrep/)]
  svc --> settings[(~/.lrep/settings.json<br/>~/.claude.json)]
  svc --> pg[Process gateway<br/>ProcessBuilder, argument lists]
  pg --> lrep[lrep CLI<br/>Node .mjs]
  pg --> claude[Claude Code CLI<br/>stream-json, budget per run]
  pg --> git[git CLI]
  pg --> chrome[Chromium / Edge<br/>playwright-core CDP]
  lrep --> safe[(Masked copy<br/>.lrep/legacy-safe/)]
  lrep -.read-only.-> legacy[(Legacy source)]
  claude -->|HTTPS| anthropic[[Anthropic API]]
  git -->|push by a person| remote[[Git remote]]
```

## Components and responsibilities

| Component | Package / folder | Responsibility | REQ |
|-----------|------------------|----------------|-----|
| React SPA | `frontend/src/` | The 21 MVP screens and the left menu, as in lrep-web; lrep-web's React page code and `design/tokens.json` are reused | REQ-F-NAV-001..002, REQ-F-SCREEN-001 |
| REST controllers | `com.kosign.lrep.api.<area>` | One method per legacy route: same path, method and JSON shape. Input validation only; no business logic | REQ-F-API-001 |
| Loopback filter | `com.kosign.lrep.web` | Refuses non-loopback `Host`, cross-origin writes and non-JSON writes; replaces lrep-web's `checkRequest` / `requireWorkspace` guard with the same status codes and messages | REQ-NF-SEC-001 |
| Services | `com.kosign.lrep.service.<area>` | Port of `src/lib/server/` logic that is not in `lrep/`; each method cites `// source: lrep-web file:line` | REQ-F-* per Epic |
| Workspace store | `com.kosign.lrep.workspace` | Reads and writes the workspace files (JSON, JSONL, Markdown + frontmatter) with the same layout as lrep-web; append-only for ledgers; path containment for every path parameter | REQ-F-RUN-004, REQ-C-STRUCT-001 |
| Process gateway | `com.kosign.lrep.process` | The only place that starts processes: `lrep`, `claude`, `git`, Chromium. Argument lists, no shell, timeouts, cancel, stream reading | REQ-F-API-002..004, REQ-F-RUN-001 |
| Run manager | `com.kosign.lrep.runs` | Agent runs: start, stream, cancel, budget per run (USD 5), cost, review, ledger | REQ-F-RUN-001..004, REQ-C-COST-001 |
| Gates | `com.kosign.lrep.gates` | Reads signatures and hashes as `lrep` computes them; LREP never signs | REQ-F-GATE-001..003 |
| `lrep` CLI | `lrep/` | Carried over unchanged from lrep-web: init, analyze, protect, contracts, parity, harness | REQ-F-API-002 |
| Agent kit | `kit/` (as lrep-web, e.g. `kit/claude/hooks/guard.mjs`) | Copied into each workspace on create (approved exception C2) | REQ-C-KIT-001 |

Layering, enforced by ArchUnit: `api` → `service` → `workspace` / `process`. Controllers never touch files or processes directly.

## Deployment

- **Where:** on each user's machine (Windows 11 or macOS 14+). There is no server, container or cloud (REQ-NF-AVAIL-001).
- **What:** one executable Spring Boot jar that contains the built React files, plus the `lrep/` and `kit/` folders. It is started by a script (`lrep-web.cmd` / `lrep-web.sh`) that checks JDK 21 and Node ≥ 20.9 first.
- **Bind:** `127.0.0.1` only. The port follows lrep-web's (Next.js default 3000, `package.json:11,15` sets no port); it is fixed in the Platform contract.
- **Development:** Vite dev server for the frontend with a proxy to the Spring Boot API, both on loopback.
- **Updates:** through git, as in lrep-web (`setup/update-tool`); the workspace tool copy is refreshed by "Update tool".
- **Backup:** workspace files in git, pushed at least daily by a person (REQ-NF-OPS-001).
- **Coexistence:** lrep-web keeps running until G3 (REQ-C-OPS-001). Both can open the same workspace, but not at the same time.

## Integrations

| Integration | Direction | How | Trust | REQ |
|-------------|-----------|-----|-------|-----|
| `lrep` CLI | out (child process) | `node lrep/bin/lrep.mjs <cmd>` with an argument list | Same machine; our code | REQ-F-API-002 |
| Claude Code CLI | out (child process) → Anthropic API | `claude -p … --output-format stream-json --max-budget-usd` | Leaves the machine; only the masked copy and workspace files are readable to agents (EGRESS-20261214-01) | REQ-F-RUN-001, REQ-C-EGRESS-001 |
| git CLI | out (child process) | `git` with an argument list; `git push` only by a person | Remote is the team's repository | REQ-F-API-003, REQ-C-HUMAN-001 |
| Chromium / Edge | out (CDP) | `playwright-core` 1.63.0 | Local browser | REQ-F-API-004 |
| `~/.claude.json` | write | Trust entry on an explicit user action | Same machine | REQ-F-SETUP-005 |
| Team roster, git identities | read / write | Team members' names and work e-mails (`lrep/lib/identity.mjs:37,66`, `lrep/lib/piececommit.mjs:37`) | Limited team identity PII (AMB-008); handled per [ADR-002](adr/ADR-002-security.md) | REQ-NF-SEC-005 |
| Team chat webhook, parity to a renewed app | — | Later (REQ-F-LATER-004) | — | — |

## Risks LREP can see (measured)

Risks from the analysis are in [risk-register.md](risk-register.md): RISK-003 (Windows paths), RISK-005 (Claude Code CLI changes), RISK-011 (scanner gaps), RISK-012 (route rewrite), RISK-019 (the legacy changes during the renewal).

## Security

Controls are in [threat-model.md](threat-model.md) and REQ-NF-SEC-001..005. Security decisions, including how team identity data is kept and kept out of logs, are in [ADR-002](adr/ADR-002-security.md). There is no customer data and `regulated` is false; the AI reads the legacy only through the masked copy (EGRESS-20261214-01; no data-residency requirement).
