---
id: JOB-003
title: Understand
status: specified
source: group:understand
group: understand
domain: understand
owner: "짠티 (Neo Chanthy)"
routes: []
tables: []
decisions: []
tests: [TC-001-01, TC-001-03, TC-001-05]
---

> Epic for the menu group **2 Processing · Understand** (REQUIREMENTS-SPEC §5.1, E-03). Screens: Menu groups & scope, 12 start questions, Routes & call chains, Risks & security. Routes: 10 route files, 14 operations — Appendix C "Legacy" (5: `legacy/asset`, `legacy/file`, `legacy/render`, `legacy/screen`, `legacy/search`), "Groups and scope" (2: `groups/confirm`, `scope`) and "Security" (3: `security`, `security/leads`, `protect`; `protect` is MVP per AMB-001). The "Files" routes (`fs` folder browser, `files` evidence download) are **not** part of this Epic: they belong to Platform (JOB-008). `legacy/file` (one legacy file's lines) is a Legacy route and stays here. During this renewal agents read the legacy lrep-web through the Worklyn reference under the S1 exception (AMB-009; file:line only), not through a masked copy; the product's own masked copy (`lrep protect`) stays a feature of this Epic.

## Behavior today

- Analysis proposes menu groups; a person confirms them; the PM chooses the renewal scope (or *Renew all*); out-of-scope groups are refused for later steps and coexistence decisions are raised (`README.md:30`).
- The 12 start questions are saved to `docs/planning/start.json` and written as `docs/planning/PROJECT-PROPOSAL.md` (`lrep/lib/start.mjs:4,19-30,34-35`).
- Routes & call chains map screens → routes → SQL → tables with `file:line` (`README.md:9`).
- `lrep protect` builds a masked copy of the legacy; agents read only that copy; reports show file, line and kind, never the value (`lrep/lib/sensitive.mjs:7-17`); the guard refuses agent changes to the masked copy (`kit/claude/hooks/guard.mjs:154`).

## Acceptance criteria

- REQ-F-GROUP-001: Analysis proposes menu groups; a person confirms them.
- REQ-F-SCOPE-001: The PM chooses the renewal scope; out-of-scope steps are refused.
- REQ-F-START-001: The 12 start questions are saved to docs/planning.
- REQ-F-LEGACY-001: Routes & call chains with file:line.
- REQ-F-SEC-001: Risks & security includes Data protection (lrep protect) and its scan report.
- REQ-F-SEC-002: Agents read only the masked copy.
- REQ-C-START-001: The 12-question screen is kept as it is.
- REQ-NF-SCALE-001: About 5,000 legacy files analysed in 10 minutes or less with progress.
- REQ-NF-SEC-003: Secrets and PII are masked; outputs re-scanned before gate and commit.

## Tests

- TC-001-01, TC-001-03 (agent run refused before the masked copy exists), TC-001-05 (parity of the 10 route files).

## Design

- Pages: Menu groups & scope, 12 start questions, Routes & call chains, Risks & security. Contract: [`design/contracts/understand.json`](../../features/lrep-web-renewal/design/contracts/understand.json) (W2): 10 route files, 14 operations (9 GET, 5 POST), checked against the legacy baseline with 0 missing and 0 extra ([parity W2](../../features/lrep-web-renewal/mapping/contract-legacy-parity-w2.md)); draft for G2 (skill 03).

## Not carried over

- None.
