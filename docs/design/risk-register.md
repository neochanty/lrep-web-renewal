---
doc: RISK-REGISTER
kept: living document, kept current during the build (not part of the G2 signature)
---

# Risk register — lrep-web-renewal

> Skill 03, 2026-12-14; updated 2026-12-16 with the PM answers (sets A, B, E). RISK-001..013 are carried from PROPOSAL §10 with the same risks and ratings (H/M/L written as high/medium/low); where skill 03 adds a control, it is appended to the mitigation. RISK-014..018 are new in skill 03. RISK-019 and RISK-020 are new on 2026-12-16 (PROPOSAL v1.1, Q10). RISK-021 is new on 2026-12-17 (AMB-012, CR-002). Ratings PROPOSAL marked * (RISK-010, RISK-011) were assigned, not stated by the PM.

## Risks LREP can see (measured)

From the analysis of the legacy: RISK-003 (`README.md:15`, `lrep/lib/screencompare.mjs:510-512`, `lrep/lib/digest.mjs:93`), RISK-011 (`README.md:102`), RISK-012 (78 route files, counted in the local legacy on 2026-12-16) and RISK-019 (the legacy gained the `build` route and the `build` and `coverage` pages after 2026-12-14).

## Register

| ID | Risk | Source | Likelihood | Impact | Owner | Mitigation | Status |
|---|---|---|---|---|---|---|---|
| RISK-001 | Hidden legacy behaviour is lost: lrep-web does things no document describes | `docs/planning/PROJECT-PROPOSAL.md` | high | high | Tech Lead 짠티 | Legacy coverage to 100% before G1 (KPI 3); every MVP behaviour kept or dropped by recorded decision (KPI 8); G2 waits for every route in a contract, each with an automated legacy-vs-contract check at 0 differences against the frozen baseline (RISK-019) | mitigating |
| RISK-002 | lrep-web's built-in standard is older than coach v1.20 and differs from it | `docs/planning/PROJECT-PROPOSAL.md` | high | medium | Tech Lead 짠티 | Check each step against coach v1.20; record each deliberate difference as an approved exception (PROPOSAL §2.4); repository documents follow §5.3.1 (AMB-006) | mitigating |
| RISK-003 | Windows support: lrep-web is Mac-first; browser lookup lists macOS and Linux paths first; digest setup uses chmod / crontab; paths with spaces break unquoted commands | `README.md:15` | high | medium | Tech Lead 짠티 | Quote every path; argument lists in the process gateway; CI on windows-latest from sprint 1 | open |
| RISK-004 | Breaking changes in Spring Boot 3.5, React or Vite | `docs/design/adr/ADR-001-tech-stack.md` | medium | medium | Tech Lead 짠티 | Pin versions (ADR-001 version policy); upgrade only on purpose, with the checks green | open |
| RISK-005 | Claude Code CLI changes (flags, stream-json events, permissions) | `src/lib/server/claude-stream.ts:3` | medium | high | Tech Lead 짠티 | Keep the CLI call in one backend module (`com.kosign.lrep.process`); pin and test the CLI version the team uses; recorded stream fixtures in CI | open |
| RISK-006 | Shell deny rules are pattern-based and can be bypassed | `docs/OPERATING_MODEL.md:165` | medium | high | InfoSec 짠티 | Claude Code's permission system stays the primary control; unknown commands need a person's approval (TM-012) | mitigating |
| RISK-007 | AI egress: legacy code, and any secrets or PII in it, sent to Claude. The only real PII is limited team identity data (team members' names and work e-mails in the roster and git identities, AMB-008; `lrep/lib/identity.mjs:37,66`, `lrep/lib/piececommit.mjs:37`); there is no customer data | `lrep/lib/sensitive.mjs:1-5` | medium | high | InfoSec 짠티 | InfoSec egress approval EGRESS-20261214-01 (approved 2026-12-14); agents read only the masked copy (TM-007). Region: no data-residency requirement; the vendor's standard processing region is acceptable for this internal, unregulated data (PM, 2026-12-16). Skill 05 cross-validation with OpenAI Codex needs its own egress record. Team identity data is handled as [ADR-002](adr/ADR-002-security.md) decides (REQ-NF-SEC-005) | mitigating |
| RISK-008 | Owner decisions are slow (owner latency is usually the bottleneck) | `docs/OPERATING_MODEL.md:185` | medium | high | PM 짠티 | Median ≤ 3 working days (KPI 2); weekly status to the PM | open |
| RISK-009 | Scope creep past MVP A | `docs/planning/PROJECT-PROPOSAL.md` | medium | medium | PM 짠티 | Non-MVP screens and their 13 routes stay later (REQ-C-ROUTE-001; `build` later by AMB-004); any change goes through the PM | open |
| RISK-010 | Hooks declared in an agent's frontmatter did not apply when it ran as the main session | `docs/OPERATING_MODEL.md:168` | low | high | Tech Lead 짠티 | Keep the global guard as well as the per-agent hooks (TM-016) | mitigating |
| RISK-011 | Scanner gaps: XML-only URL mappings and Struts are not supported; pattern rules are leads, not verdicts | `README.md:102` | medium | medium | InfoSec 짠티 | security-auditor confirms or dismisses each lead; record a gap as a decision when a legacy uses those mappings | open |
| RISK-012 | The backend rewrite from Next.js API routes (78 route files plus src/lib/server/) to Java Spring Boot loses behaviour | `README.md:87` | high | high | Tech Lead 짠티 | An API contract and a parity test against lrep-web for every endpoint; a route is done only when its parity case passes | open |
| RISK-013 | Standard drift: only the C2 exception (agent kit copied into each workspace) shows as a 07 WARN | `.harness-state.yaml` (state file) | low | low | PM 짠티 | Accept and record the WARN (KPI 5). Repository documents follow §5.3.1 (AMB-006), so there is no structure WARN. The AMB-007 template-structure WARN (English headings) is a separate accepted decision, not drift | accepted |
| RISK-014 | Spring Boot 3.5 open-source support ends before or during the build (Spring Boot 4 is the current line) | `docs/design/adr/ADR-001-tech-stack.md` | high | medium | Architect 짠티 | Check the spring.io support table before sprint 1; a move to a newer line is a new ADR, decided by the PM; OWASP Dependency Check on every PR | open |
| RISK-015 | Every machine needs both JDK 21 and Node ≥ 20.9; setup may exceed the 15-minute onboarding target | `docs/requirements/REQUIREMENTS-SPEC.md` | medium | medium | Tech Lead 짠티 | Start script checks both runtimes and says what to install; Setup chip lists missing items; timed rehearsal in S2 (REQ-NF-USE-001) | open |
| RISK-016 | 65 API contracts and 21 screen designs must be done in 6 weeks, over the year-end holidays, for G2 on 2027-01-25; W2 also holds the document migration, the full legacy analysis and ADR-002 | `docs/design/DEV-PLAN.md` | medium | high | PM 짠티 | Contracts W2–W3, screens W4–W5, weekly status; the W4 check decides whether to move the G2 target (DEV-PLAN, Schedule) | open |
| RISK-017 | One person holds every signing role (PM, Tech Lead, Architect, InfoSec for egress), so no gate has an independent reviewer | `docs/gates/G1-2026-12-14.md` | high | medium | PM 짠티 | samePerson WARN recorded at each gate; skill 05 cross-validation by another vendor; QA and Operations named at G3 | accepted |
| RISK-018 | Parity runs need lrep-web and the renewal side by side; both writing the same workspace would corrupt results | `lrep/lib/parity.mjs:1-4` | medium | medium | QA (named at G3) | Fresh workspace copy per server per run; two loopback ports; never the same copy | open |
| RISK-019 | The legacy changes during the renewal. It already happened: the `build` route and the `build` and `coverage` pages appeared after 2026-12-14 (78 route files, 39 page files on 2026-12-16) | PROPOSAL v1.1 Q10; AMB-004 | medium | high | PM 짠티 | Freeze a baseline: the legacy analysis and every contract record the date and source signature of the masked copy they were made from. The analysis and contract tasks report each file that differs from that signature. A later legacy change is a change request, re-checked against the baseline and approved by the PM (CQ3). Parity runs against the frozen baseline (TEST-PLAN). **Baseline frozen 2026-12-16 (CR-001)**: the Worklyn reference `lrep-web` as it is — 665 files, 77 route files (all 65 MVP present), 37 page files — SHA-256 `64e9c36b31844f5e7b7fc6ec41bc0cdba0fd9f7a92754c4134920e525242d3c8` (method and record: EGRESS-20261216-01 §5; state file `legacy_baseline`). Read under the S1 exception AMB-009, so there is no masked-copy source signature. Known differences from the newer local legacy: `api/build` route, `(app)/build` and `(app)/coverage` pages — re-checked when the reference is refreshed; the Legacy coverage screen is accepted only after that re-check | mitigating |
| RISK-020 | The document migration to §5.3.1 (AMB-006) breaks links or references | AMB-006 | low | medium | Architect 짠티 | Move with `git mv` so history is kept; run a link check after the move; a G1 path note records that the signed documents moved; run 07 afterwards | open |
| RISK-021 | The reference copy lost its `build`/`bin`/`coverage` folders: the Worklyn copy of lrep-web was made with a folder filter that dropped every folder named `build`, `bin`, `dist`, `out`, `target` or `coverage`. Missing: the CLI entry `lrep/bin/lrep.mjs` (D4; 41 subcommands rebuilt from callers, 10 inferred), `src/components/build/` NextStep and GateSteps (D5), and probably the CR-001 items. The build copies `lrep/` from the legacy and needs `lrep/bin`; contracts that spawn `lrep` or start agent runs were written without reading the CLI | AMB-012; CR-002; legacy-analysis §10.2–10.3 | high | high | PM 짠티 | **HARD CONDITION before any sprint 1 work** (sprint-1-tasks task S1-00; DEV-PLAN S1): refresh the reference **without the folder filter**; recompute and record a **new baseline hash** (EGRESS-20261216-01 §5 method) and list every differing file; re-check CR-001 and CR-002 (legacy-analysis §10.4); update the affected contracts and screen specs (every `x-open-question` "CR-002" and the CR-001 note) before any sprint 1 code; new differences go to the PM as change requests; re-stamp contracts and parity tables only after the PM accepts. Until then every D4/D5-dependent operation and element carries `x-open-question` "CR-002" | open |

### Coach fields (skill 03 §4)

Area · response · monitoring for each risk.

- RISK-001: technical · mitigate · each gate (G1, G2)
- RISK-002: technical · accept + mitigate · each 07 audit
- RISK-003: technical · mitigate · every CI run from S1
- RISK-004: technical · mitigate · every dependency update
- RISK-005: external · mitigate · every Claude Code CLI update
- RISK-006: security · mitigate · skill 05
- RISK-007: security · mitigate · each gate, each new egress and ADR-002 review
- RISK-008: schedule · mitigate · weekly status
- RISK-009: schedule · avoid · weekly status
- RISK-010: security · mitigate · skill 05
- RISK-011: technical · mitigate · each analysis
- RISK-012: technical · mitigate · end of each sprint (parity report)
- RISK-013: technical · accept · each 07 audit
- RISK-014: technical · mitigate · before S1, then monthly
- RISK-015: people · mitigate · S2 rehearsal
- RISK-016: schedule · mitigate · weekly to G2; W4 check
- RISK-017: people · accept · each gate
- RISK-018: technical · mitigate · each parity run
- RISK-019: technical · mitigate · each analysis and contract task (baseline signature check); each parity run
- RISK-020: technical · mitigate · after the migration (link check, 07)
- RISK-021: technical · mitigate · once before sprint 1 (task S1-00), then at every reference refresh
