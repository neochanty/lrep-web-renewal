# Screen designs — index

> **Purpose**: the index of the 21 MVP screen designs required before G2 (REQ-F-SCREEN-001, UC-002).
> **Location**: kept beside the other design documents in `docs/design/`. The §5.3.1 migration (AMB-006) moves this folder to `docs/features/lrep-web-renewal/design/screens/` with `git mv`; the final location is still an open question for the PM (see Q-CONTRACT-ACCESS in [questions-log](../../requirements/questions-log.md)).
> **Acceptance**: no design is accepted by an agent. Every row stays **acceptance: pending PM** until a person accepts it after LREP's check passes.

## Rules for each screen

Each screen has one folder, `docs/design/screens/<slug>/`, with:

- `spec.md`: purpose and persona; menu position (same section, name and order as lrep-web); every field, button, column, filter, empty, loading and error state, and dialog, each cited as a masked-copy `file:line`; the API operations it calls (path + method, matching the contract's `x-screen`); the REQ-IDs; Rebuild notes for Next.js-specific mechanisms without changing what the user sees.
- `mock.html`: lrep-web design tokens and Tailwind preset taken from the masked copy (cited); works at 1280, 768 and 375 px; WCAG 2.1 AA; sample data only.

## Status (2026-12-16)

**0 of 21 designed.** All 21 screens are **blocked** (screens 1–11 on 2026-12-16 by task "Screen designs 1–11"; screens 12–21 on the same day by task "Screen designs 12–21", which re-checked and found nothing changed: still no `lrep-web-scan` folder, the only Worklyn reference is the unmasked `lrep-web`, and no contract file exists in the repository):

1. The masked copy `lrep-web-scan/.lrep/legacy-safe/` does not exist on this machine (only `lrep-web`, `lrep-web-renewal` and `lrep-web-master.zip` are under `D:\Real Projects COOCON\irep-web\`). Every spec item needs a masked-copy `file:line`, and EGRESS rule S1 forbids reading the unmasked `lrep-web`.
2. There are 0 contract operations (W2 and W3 are blocked by the same cause), so no API call in a spec can be matched to a contract.

Details and options: Q-SCREEN-ACCESS and Q-CONTRACT-ACCESS in [questions-log](../../requirements/questions-log.md).

**Update (2026-12-16, later): new blocker.** AMB-009 (the S1 exception) lets agents read the original `lrep-web` through the Worklyn reference project, and it closed both questions above. Screens 1–11 and 12–21 were re-run and stopped again, because the reference copy is **stale**: 77 route files (current legacy: 78; `api/build/route.ts` missing) and 37 `page.tsx` (current legacy: 39; `(app)/build` and `(app)/coverage` missing; this means row 12, Legacy coverage, has no source page in the copy). The brief says to stop on a stale copy. There is still no `design/contracts/` folder. **Still 0 of 21 drafted.** To unblock: refresh the reference project in Worklyn to match `D:\Real Projects COOCON\irep-web\lrep-web`, re-run the contract tasks, then the screen tasks. See **Q-REFERENCE-STALE** in the questions-log.

| # | Screen | Menu section · part (REQUIREMENTS-SPEC §5.1) | Slug | REQ-IDs | Status | Acceptance |
|---|--------|------------------------------|------|---------|--------|------------|
| 1 | Workflow | Overview | `workflow` | REQ-F-NAV-001, REQ-F-OVW-001 | blocked | pending PM |
| 2 | Status report | Overview | `status-report` | REQ-F-OVW-002 | blocked | pending PM |
| 3 | My work | Overview | `my-work` | REQ-F-OVW-003 | blocked | pending PM |
| 4 | Setup & settings | 1 Starting | `setup-settings` | REQ-F-SETUP-004, REQ-F-SETUP-005 | blocked | pending PM |
| 5 | Team & sharing | 1 Starting | `team-sharing` | REQ-F-TEAM-001 | blocked | pending PM |
| 6 | Menu groups & scope | 2 Processing · Understand | `menu-groups-scope` | REQ-F-GROUP-001, REQ-F-SCOPE-001 | blocked | pending PM |
| 7 | 12 start questions | 2 Processing · Understand | `start-questions` | REQ-F-START-001, REQ-F-NAV-002 | blocked | pending PM |
| 8 | Routes & call chains | 2 Processing · Understand | `routes-call-chains` | REQ-F-LEGACY-001 | blocked | pending PM |
| 9 | Risks & security | 2 Processing · Understand | `risks-security` | REQ-F-SEC-001, REQ-F-SEC-002 | blocked | pending PM |
| 10 | Owner decisions | 2 Processing · Decide & specify | `owner-decisions` | REQ-F-DEC-001, REQ-C-HUMAN-001 | blocked | pending PM |
| 11 | Epics & jobs | 2 Processing · Decide & specify | `epics-jobs` | REQ-F-JOB-001, REQ-F-JOB-002 | blocked | pending PM |
| 12 | Legacy coverage | 2 Processing · Decide & specify | `legacy-coverage` | REQ-F-COV-001, REQ-F-NAV-002 | blocked | pending PM |
| 13 | Screen designs | 2 Processing · Design & gates | `screen-designs` | REQ-F-SCREEN-001 | blocked | pending PM |
| 14 | API contracts | 2 Processing · Design & gates | `api-contracts` | REQ-F-CONTRACT-001 | blocked | pending PM |
| 15 | Stack & plans | 2 Processing · Design & gates | `stack-plans` | REQ-F-PLAN-001 | blocked | pending PM |
| 16 | Target architecture | 2 Processing · Design & gates | `target-architecture` | REQ-F-ARCH-001 | blocked | pending PM |
| 17 | Gates & signatures | 2 Processing · Design & gates | `gates-signatures` | REQ-F-GATE-001…003 | blocked | pending PM |
| 18 | Standard check | Standard check | `standard-check` | REQ-F-STD-001 | blocked | pending PM |
| 19 | Agent console | Agents & runs | `agent-console` | REQ-F-RUN-001…003 | blocked | pending PM |
| 20 | Runs monitor | Agents & runs | `runs-monitor` | REQ-F-RUN-002, REQ-F-RUN-004 | blocked | pending PM |
| 21 | First-run Setup | 1 Starting | `first-run-setup` | REQ-F-SETUP-001…003 | blocked | pending PM |

The section and part come from REQUIREMENTS-SPEC §2 and §5.1. The exact menu order and labels must be re-checked against the masked copy when each spec is written (REQ-F-NAV-001). The slugs are proposals until then.
