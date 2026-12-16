# Screen designs — index

> **Purpose**: the index of the 21 MVP screen designs required before G2 (REQ-F-SCREEN-001, UC-002).
> **Location**: `docs/features/lrep-web-renewal/design/screens/`, beside `design/contracts/` (AMB-006, §5.3.1). Moved here with `git mv` from `docs/design/screens/` on 2026-12-16 by task "Screen designs 1–11".
> **Acceptance**: no design is accepted by an agent. Every row stays **acceptance: pending PM** until a person accepts it after LREP's check passes.

## Rules for each screen

Each screen has one folder, `docs/design/screens/<slug>/`, with:

- `spec.md`: purpose and persona; menu position (same section, name and order as lrep-web); every field, button, column, filter, empty, loading and error state, and dialog, each cited as a baseline `file:line` (Worklyn reference `lrep-web`, CR-001; AMB-009); the API operations it calls (path + method, matching the contract's `x-screen`); the REQ-IDs; Rebuild notes for Next.js-specific mechanisms without changing what the user sees.
- `mock.html`: lrep-web design tokens and Tailwind preset (`design/tokens.json`, `design/tailwind.preset.cjs`, cited) through the shared base in [`_shared/`](_shared/README.md); works at 1280, 768 and 375 px; WCAG 2.1 AA; sample data only. A "Mock state" bar (not part of the screen) switches between the loaded, empty, loading, error, no-workspace, detail and dialog states.

## Status (2026-12-16)

**Screens 1–11: 11 of 11 drafted** (task "Screen designs 1–11"). Screens 12–21 belong to task "Screen designs 12–21". **None is accepted**; every row stays *pending PM*.

Checks run on screens 1–11:
- **API ↔ contract**: every `/api` call in each spec's §6 table was matched by method and path against `design/contracts/*.json`. All match an operation, except `GET`/`POST /api/preview` on Menu groups & scope and Epics & jobs. That is a later route with no MVP contract (**Q-MVP-CALLS-LATER**); the mocks show the control with a note.
- **Gaps**: the legacy pages are server components, so a React SPA needs a read call for their data. Where no contract operation returns that data, the spec's §9 records a gap. These are logged as **Q-SCREEN-LOAD** (items 1–15; minor `x-screen` gaps in **Q-SCREEN-XSCREEN**) in the [questions-log](../../../../requirements/questions-log.md).
- **Responsive**: every mock was rendered at 1280, 768 and 375 px in headless Chrome with no page-level horizontal overflow (default state).
- **Secrets**: gitleaks reports no leaks in this folder. No legacy value is copied, and placeholders are neutral `example.test` values (AMB-009).

The earlier blockers (Q-SCREEN-ACCESS, Q-CONTRACT-ACCESS, Q-REFERENCE-STALE) are closed by AMB-009 and CR-001.

| # | Screen | Menu section · part (REQUIREMENTS-SPEC §5.1) | Slug | REQ-IDs | Status | Acceptance |
|---|--------|------------------------------|------|---------|--------|------------|
| 1 | Workflow | Overview | `workflow` | REQ-F-NAV-001, REQ-F-OVW-001 | drafted — [spec](<workflow/spec.md>) · [mock](<workflow/mock.html>) | pending PM |
| 2 | Status report | Overview | `status-report` | REQ-F-OVW-002 | drafted — [spec](<status-report/spec.md>) · [mock](<status-report/mock.html>) | pending PM |
| 3 | My work | Overview | `my-work` | REQ-F-OVW-003 | drafted — [spec](<my-work/spec.md>) · [mock](<my-work/mock.html>) | pending PM |
| 4 | Setup & settings | 1 Starting | `setup-settings` | REQ-F-SETUP-004, REQ-F-SETUP-005 | drafted — [spec](<setup-settings/spec.md>) · [mock](<setup-settings/mock.html>) | pending PM |
| 5 | Team & sharing | 1 Starting | `team-sharing` | REQ-F-TEAM-001 | drafted — [spec](<team-sharing/spec.md>) · [mock](<team-sharing/mock.html>) | pending PM |
| 6 | Menu groups & scope | 2 Processing · Understand | `menu-groups-scope` | REQ-F-GROUP-001, REQ-F-SCOPE-001 | drafted — [spec](<menu-groups-scope/spec.md>) · [mock](<menu-groups-scope/mock.html>) | pending PM |
| 7 | 12 start questions | 2 Processing · Understand | `start-questions` | REQ-F-START-001, REQ-F-NAV-002 | drafted — [spec](<start-questions/spec.md>) · [mock](<start-questions/mock.html>) | pending PM |
| 8 | Routes & call chains | 2 Processing · Understand | `routes-call-chains` | REQ-F-LEGACY-001 | drafted — [spec](<routes-call-chains/spec.md>) · [mock](<routes-call-chains/mock.html>) | pending PM |
| 9 | Risks & security | 2 Processing · Understand | `risks-security` | REQ-F-SEC-001, REQ-F-SEC-002 | drafted — [spec](<risks-security/spec.md>) · [mock](<risks-security/mock.html>) | pending PM |
| 10 | Owner decisions | 2 Processing · Decide & specify | `owner-decisions` | REQ-F-DEC-001, REQ-C-HUMAN-001 | drafted — [spec](<owner-decisions/spec.md>) · [mock](<owner-decisions/mock.html>) | pending PM |
| 11 | Epics & jobs | 2 Processing · Decide & specify | `epics-jobs` | REQ-F-JOB-001, REQ-F-JOB-002 | drafted — [spec](<epics-jobs/spec.md>) · [mock](<epics-jobs/mock.html>) | pending PM |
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

The section and part come from REQUIREMENTS-SPEC §2 and §5.1. The legacy URL of each screen is in its spec §2. Menu order and labels for rows 1–11 were checked against `src/lib/server/workspace-adapter.ts:166-204` (REQ-F-NAV-001); the slugs are the renewal's folder names, not legacy URLs.
