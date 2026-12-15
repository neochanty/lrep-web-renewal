---
doc: RISK-REGISTER
kept: living document, kept current during the build (not part of the G2 signature)
---

# Risk register — lrep-web-renewal

> Skill 03, 2026-12-14. RISK-001..013 are carried from PROPOSAL §10 with the same risks and ratings (H/M/L written as high/medium/low); where skill 03 adds a control, it is appended to the mitigation. RISK-014..018 are new in skill 03. Ratings PROPOSAL marked * (RISK-010, RISK-011) were assigned, not stated by the PM.

## Risks LREP can see (measured)

From the analysis of the legacy: RISK-003 (`README.md:15`, `lrep/lib/screencompare.mjs:510-512`, `lrep/lib/digest.mjs:93`), RISK-011 (`README.md:102`) and RISK-012 (77 route files).

## Register

| ID | Risk | Source | Likelihood | Impact | Owner | Mitigation | Status |
|---|---|---|---|---|---|---|---|
| RISK-001 | Hidden legacy behaviour is lost: lrep-web does things no document describes | `docs/planning/PROJECT-PROPOSAL.md` | high | high | Tech Lead 짠티 | Legacy coverage to 100% before G1 (KPI 3); every MVP behaviour kept or dropped by recorded decision (KPI 8); G2 waits for every route in a contract | mitigating |
| RISK-002 | lrep-web's built-in standard is older than coach v1.20 and differs from it | `docs/planning/PROJECT-PROPOSAL.md` | high | medium | Tech Lead 짠티 | Check each step against coach v1.20; record each deliberate difference as an approved exception (PROPOSAL §2.4) | mitigating |
| RISK-003 | Windows support: lrep-web is Mac-first; browser lookup lists macOS and Linux paths first; digest setup uses chmod / crontab; paths with spaces break unquoted commands | `README.md:15` | high | medium | Tech Lead 짠티 | Quote every path; argument lists in the process gateway; CI on windows-latest from sprint 1 | open |
| RISK-004 | Breaking changes in Spring Boot 3, React or Vite | `docs/design/adr/ADR-001-tech-stack.md` | medium | medium | Tech Lead 짠티 | Pin versions (ADR-001 version policy); upgrade only on purpose, with the checks green | open |
| RISK-005 | Claude Code CLI changes (flags, stream-json events, permissions) | `src/lib/server/claude-stream.ts:3` | medium | high | Tech Lead 짠티 | Keep the CLI call in one backend module (`com.kosign.lrep.process`); pin and test the CLI version the team uses; recorded stream fixtures in CI | open |
| RISK-006 | Shell deny rules are pattern-based and can be bypassed | `docs/OPERATING_MODEL.md:165` | medium | high | InfoSec 짠티 | Claude Code's permission system stays the primary control; unknown commands need a person's approval (TM-012) | mitigating |
| RISK-007 | AI egress: legacy code, and any secrets or PII in it, sent to Claude | `lrep/lib/sensitive.mjs:1-5` | medium | high | InfoSec 짠티 | InfoSec egress approval EGRESS-20261214-01 (approved 2026-12-14); agents read only the masked copy (TM-007) | mitigating |
| RISK-008 | Owner decisions are slow (owner latency is usually the bottleneck) | `docs/OPERATING_MODEL.md:185` | medium | high | PM 짠티 | Median ≤ 3 working days (KPI 2); weekly status to the PM | open |
| RISK-009 | Scope creep past MVP A | `docs/planning/PROJECT-PROPOSAL.md` | medium | medium | PM 짠티 | Non-MVP screens and their 12 routes stay later (REQ-C-ROUTE-001); any change goes through the PM | open |
| RISK-010 | Hooks declared in an agent's frontmatter did not apply when it ran as the main session | `docs/OPERATING_MODEL.md:168` | low | high | Tech Lead 짠티 | Keep the global guard as well as the per-agent hooks (TM-016) | mitigating |
| RISK-011 | Scanner gaps: XML-only URL mappings and Struts are not supported; pattern rules are leads, not verdicts | `README.md:102` | medium | medium | InfoSec 짠티 | security-auditor confirms or dismisses each lead; record a gap as a decision when a legacy uses those mappings | open |
| RISK-012 | The backend rewrite from Next.js API routes (77 route files plus src/lib/server/) to Java Spring Boot loses behaviour | `README.md:87` | high | high | Tech Lead 짠티 | An API contract and a parity test against lrep-web for every endpoint; a route is done only when its parity case passes | open |
| RISK-013 | Standard drift from the approved structure exceptions (state file in docs/, kit copied into workspaces, C1–C2) shows as 07 WARN | `docs/.harness-state.yaml` | high | low | PM 짠티 | Accept and record each WARN (KPI 5) | accepted |
| RISK-014 | Spring Boot 3.5 open-source support ends before or during the build (Spring Boot 4 is the current line) | `docs/design/adr/ADR-001-tech-stack.md` | high | medium | Architect 짠티 | Check the spring.io support table before sprint 1; a move to a newer line is a new ADR, decided by the PM; OWASP Dependency Check on every PR | open |
| RISK-015 | Every machine needs both JDK 21 and Node ≥ 20.9; setup may exceed the 15-minute onboarding target | `docs/requirements/REQUIREMENTS-SPEC.md` | medium | medium | Tech Lead 짠티 | Start script checks both runtimes and says what to install; Setup chip lists missing items; timed rehearsal in S2 (REQ-NF-USE-001) | open |
| RISK-016 | 65 API contracts and 21 screen designs must be done in 6 weeks, over the year-end holidays, for G2 on 2027-01-25 | `docs/design/DEV-PLAN.md` | medium | high | PM 짠티 | Contracts W2–W3, screens W4–W5, weekly status; if W3 ends below 65 contracts, the PM decides in W4 whether to move the target | open |
| RISK-017 | One person holds every signing role (PM, Tech Lead, Architect, InfoSec for egress), so no gate has an independent reviewer | `docs/gates/G1-2026-12-14.md` | high | medium | PM 짠티 | samePerson WARN recorded at each gate; skill 05 cross-validation by another vendor; QA and Operations named at G3 | accepted |
| RISK-018 | Parity runs need lrep-web and the renewal side by side; both writing the same workspace would corrupt results | `lrep/lib/parity.mjs:1-4` | medium | medium | QA (named at G3) | Fresh workspace copy per server per run; two loopback ports; never the same copy | open |

### Coach fields (skill 03 §4)

- RISK-001: 영역 기술 · 대응 완화 · 모니터링 each gate (G1, G2)
- RISK-002: 영역 기술 · 대응 수용 + 완화 · 모니터링 each 07 audit
- RISK-003: 영역 기술 · 대응 완화 · 모니터링 every CI run from S1
- RISK-004: 영역 기술 · 대응 완화 · 모니터링 every dependency update
- RISK-005: 영역 외부 · 대응 완화 · 모니터링 every Claude Code CLI update
- RISK-006: 영역 보안 · 대응 완화 · 모니터링 skill 05
- RISK-007: 영역 보안 · 대응 완화 · 모니터링 each gate and each new egress
- RISK-008: 영역 일정 · 대응 완화 · 모니터링 weekly status
- RISK-009: 영역 일정 · 대응 회피 · 모니터링 weekly status
- RISK-010: 영역 보안 · 대응 완화 · 모니터링 skill 05
- RISK-011: 영역 기술 · 대응 완화 · 모니터링 each analysis
- RISK-012: 영역 기술 · 대응 완화 · 모니터링 end of each sprint (parity report)
- RISK-013: 영역 기술 · 대응 수용 · 모니터링 each 07 audit
- RISK-014: 영역 기술 · 대응 완화 · 모니터링 before S1, then monthly
- RISK-015: 영역 인력 · 대응 완화 · 모니터링 S2 rehearsal
- RISK-016: 영역 일정 · 대응 완화 · 모니터링 weekly to G2
- RISK-017: 영역 인력 · 대응 수용 · 모니터링 each gate
- RISK-018: 영역 기술 · 대응 완화 · 모니터링 each parity run
