# Risks & security — screen spec

> **Slug**: `risks-security` · **REQ-IDs**: REQ-F-SEC-001, REQ-F-SEC-002
> **URL**: `/security-compliance-audit`
> **Status**: drafted · **Acceptance**: **accepted 2026-12-17 by the PM** — "PM confirms Yes (approval 4 + push choice)" (screens option A; planning chat; recorded by an agent from the PM's words)
> **Baseline**: Worklyn reference `lrep-web` commit `5e92767`, SHA-256 `64e9c36b31844f5e7b7fc6ec41bc0cdba0fd9f7a92754c4134920e525242d3c8` (CR-001). Cites `file:line` only (AMB-009). All paths are relative to the reference root. No secret or personal value is shown here or in the mock: the screen itself never shows values, only kinds, files and lines (`src/components/security/DataProtection.tsx:19-22`).
> **Mock**: [mock.html](mock.html) (states: loaded, empty, loading, error, no-workspace, protection-off)

## 1. Purpose and persona

- **Purpose**: one place for the security picture of the renewal: security leads in shared legacy code, data protection (masked copy of the legacy, secrets and personal data in what the team writes), findings the security auditor confirmed, pattern-rule hits in the new code, and pattern-rule hits in the legacy code (`src/app/(app)/security-compliance-audit/page.tsx:57`).
- **Personas**: **Security person** (dismisses leads, closes findings, may turn protection off with a recorded reason; `src/components/security/SecurityLeads.tsx:162-165`, `FindingsBoard.tsx:97-100`, `DataProtection.tsx:78`); **security-auditor agent** started from Verify / Audit buttons; **Tech Lead / developers** (re-check new code, read hits); **PM** (G3 readiness, `FindingsBoard.tsx:115`).

## 2. Menu position

| Item | Value | Source |
|---|---|---|
| Section | 2 Processing | `src/lib/server/workspace-adapter.ts:177` |
| Part | Understand | `workspace-adapter.ts:178` |
| Label | "Risks & security" | `workspace-adapter.ts:181` |
| Order | 4th item of Processing (3rd in evolve mode) | `workspace-adapter.ts:178-181` |
| Icon | `security` | `workspace-adapter.ts:181` |
| Adornment | danger "{n} blocking" with the count of high-severity risks (older scan `s.risks.high`, else legacy-risk findings of severity high); none when 0 | `workspace-adapter.ts:181`; `src/components/shell/Sidebar.tsx:26-27` |
| href | `/security-compliance-audit` | `src/lib/routes.ts:1-3` |

## 3. Route and data loading

- Server component, `dynamic = 'force-dynamic'` (`page.tsx:18`), title "Risks & Security" (`page.tsx:17`).
- `pageState()` (`page.tsx:45`); `null` → `<NoWorkspace />` (`page.tsx:46`).
- `legacyRisks(p.ws)` (`page.tsx:47`); legacy findings = its findings or the older scan's `p.st.analysis.risks` (`page.tsx:48`).
- Gate data: `loadLatestFullGate` (`page.tsx:49`); the code-rules step comes from the latest gate when it ran code-rules, else the last full gate (`page.tsx:50-51`); the npm audit step from the latest gate (`page.tsx:52`).
- Shared leads: only with `legacyRisks` and confirmed groups: `leadState(p.ws, SHARED)` (`page.tsx:59`), `agentsEnabled()` (`page.tsx:62`).
- `protectView(p.ws)` → DataProtection (`page.tsx:68`); `readSecurity` + `securityProblems` → FindingsBoard (`page.tsx:74`).
- No searchParams, no redirect, no `notFound()`.

## 4. Elements

### 4.1 Header

| Element | Source |
|---|---|
| Eyebrow "Understand", H1 "Risks & security" | `page.tsx:55-56` |
| Intro "The same pattern rules run twice…Each hit is evidence to verify, not a verdict." | `page.tsx:57` |

### 4.2 Security leads in shared code (SecurityLeads, `group = SHARED`)

Rendered only when `legacyRisks` exists, the groups are confirmed and there is at least one shared lead (`page.tsx:59-63`); the component returns nothing with no leads (`SecurityLeads.tsx:31`). Section has an sr-only H2 "Security leads in shared code" (`page.tsx:61`).

| Element | Behaviour | Source |
|---|---|---|
| Card title | "Security leads in shared code (no menu group owns it)" (H2 inside the card) | `page.tsx:62`; `SecurityLeads.tsx:36` |
| Status badge | warning "{open} of {n} open" or success "all {n} addressed" | `SecurityLeads.tsx:37` |
| "Audit with the agent" | AgentStepButton `/security-audit _shared`, secondary, compact; disabled when agents are off | `SecurityLeads.tsx:38` |
| Explanation | "Places LREP measured that may be holes…" | `SecurityLeads.tsx:40` |
| Rule groups | one `details` per rule (open when only one rule): rule name (8 known names, else the id), id in mono, count, "{n} open" warning / "addressed" success | `SecurityLeads.tsx:9-13,42-48` |
| "Select the {n} open" | checkbox selecting all open leads of the rule | `SecurityLeads.tsx:49` |
| Lead rows | checkbox (`aria-label "Select {id}"`) for open leads; `file:line`; title; info badge with the finding id when a finding exists; "dismissed by {by}: {note}" | `SecurityLeads.tsx:50-59` |
| Dismiss bar (when any open) | input (`aria-label "Why the selected leads are not holes in the new code"`); button "Dismiss {n} selected (Security)" disabled until ≥1 selected and note ≥ 10 chars; `POST /api/security/leads {group, ids, note}`; status "{n} dismissed." or alert with the error | `SecurityLeads.tsx:65-75` |

### 4.3 Data protection: secrets and personal data (DataProtection)

Section `id="data-protection"`, H2 "Data protection: secrets and personal data" + explanation (`page.tsx:65-68`).

| Element | Behaviour | Source |
|---|---|---|
| Evolve mode | single line "Evolve mode: there is no separate legacy folder…" (+ finding count) | `DataProtection.tsx:32` |
| Status card | left border success when on and no problems, else danger; solid badge "Protection OFF" / "Protected" / "Action needed"; explanation text depends on `on` | `DataProtection.tsx:37-40` |
| "Build masked copy" / "Rebuild masked copy" (secondary, compact, `shield`) | `POST /api/protect {action:'build'}`; "Working…" while busy | `DataProtection.tsx:42`, `:28-31` |
| "Turn protection on" (primary, compact) | only when off; `POST /api/protect {action:'on'}` | `DataProtection.tsx:43` |
| Problems / error | each problem and the error as `role="alert"` danger text | `DataProtection.tsx:46-47` |
| Built facts (3 columns from md) | Masked copy: copied of files, built date + by, "Check of the copy: clean / {n} left"; Values masked ({n}) by kind (13 kind labels); Left out entirely (key / credential files, data/document/archive/binary files, files over 5 MB) | `DataProtection.tsx:14-17,48-54` |
| Hits list | `details` "Where they were in the legacy ({n} files) — file, lines and kind; values are never shown" → file · kind×n · lines (first 12) | `DataProtection.tsx:57-64` |
| Outputs card | "What the team wrote (docs, contracts, screens, analysis, new code)": success "No secrets or personal data found (n IP address note(s), not blocking)…" or danger "{n} finding(s): no gate can be signed and no commit goes through…" + up to 50 `file:line kind` | `DataProtection.tsx:66-74` |
| "Let agents read the original legacy (Security only, recorded)" | `details` (only when on): reason input (placeholder "Who allowed it and why (e.g. client approval ref.)") + ghost button "Turn protection off" disabled until a reason is typed; `POST /api/protect {action:'off', why}` | `DataProtection.tsx:76-84` |

### 4.4 Confirmed findings (security auditor) (FindingsBoard)

H2 "Confirmed findings (security auditor)" + explanation (`page.tsx:71-74`).

| Element | Behaviour | Source |
|---|---|---|
| Readiness | warning box "Before the Release sign-off (G3) can be signed:" + problems list; or "Every built group has an audit of its current code and no finding is open." / "No security audit recorded yet." | `FindingsBoard.tsx:28-29` |
| Error | `role="alert"` | `FindingsBoard.tsx:30` |
| Open finding card | severity badge (critical solid danger, high danger, medium warning, else neutral), id, "legacy / new code · group · location", issue, "Evidence: … · Fix: …" | `FindingsBoard.tsx:32-39` |
| Note field | label "Where it is fixed, or why it is dismissed", placeholder example | `FindingsBoard.tsx:40-41` |
| "Fixed" (primary, `check_circle`) / "Dismiss" (secondary, `block`) | disabled until the note has ≥ 10 chars; `POST /api/security {id, status:'fixed'|'dismissed', note}`; the board re-renders from the response | `FindingsBoard.tsx:19-23,42-45` |
| Closed table | caption "Closed findings" (sr-only); columns Finding, Closed ("{status} by {by} · {date}"), Why | `FindingsBoard.tsx:48-56` |
| Audits line | "Audits: {group} {date} · …" (latest per group) | `FindingsBoard.tsx:57` |

### 4.5 New code (backend/, frontend/)

| Element | Behaviour | Source |
|---|---|---|
| H2 "New code (backend/, frontend/)" | | `page.tsx:79` |
| "Re-check new code" (secondary, `policy`) | RunCommandButton `POST /api/runs {kind:'command', command:'gate', only:['code-rules']}` → `/runs/{id}` | `page.tsx:80`; `src/components/pages/RunCommandButton.tsx:14-19` |
| Result | "The gate hasn't run yet." / "Skipped: {reason}." / RiskTable; empty RiskTable "No findings in {n} files (checked {date})." | `page.tsx:82-84` |
| npm audit line | "npm audit: n critical · n high · n moderate · n low" | `page.tsx:85` |

### 4.6 Legacy code ({n})

| Element | Behaviour | Source |
|---|---|---|
| H2 "Legacy code ({n})" (evolve: "Existing code"), " — renewal scope" when scoped | | `page.tsx:89` |
| Read line | "{n} legacy files read (the files of the menu groups in the renewal scope) on {date}. Config files (.properties, .prop, .env) are not read." | `page.tsx:90` |
| RiskTable | columns Severity (high solid danger, medium soft warning, low soft neutral), Rule, Finding (+ snippet in mono), Location, Action (sr-only header) = "Verify" AgentStepButton (agent `security-auditor`, plan, ghost, compact, prompt "Verify this finding…") | `page.tsx:22-42` |
| Empty text | "No pattern findings in the legacy code." / "The legacy folder ({path}) could not be read; check Settings → Status." / "Not analyzed yet." | `page.tsx:91` |
| No guard found | `details` "No guard found: {n} screens, {m} routes that change data" + note + list (first 100 each) | `page.tsx:92-101` |

**Note on snippets**: RiskTable shows the matched code line (`page.tsx:33`). In the rebuild the snippet keeps coming from the masked copy only; the mock shows neutral sample snippets with no values.

## 5. States

| State | What the user sees | Source |
|---|---|---|
| Loaded | §4.1–4.6 | `page.tsx:53-103` |
| Empty (not analyzed) | no shared leads; protection card; "No security audit recorded yet."; "The gate hasn't run yet."; "Legacy code (0)" + "Not analyzed yet." | `page.tsx:82,91`; `FindingsBoard.tsx:29` |
| Protection off | badge "Protection OFF", danger left border, "Turn protection on" | `DataProtection.tsx:37-43` |
| Action needed | problems as alerts | `DataProtection.tsx:46` |
| Busy | "Working…" and disabled buttons; Fixed/Dismiss disabled | `DataProtection.tsx:42`; `FindingsBoard.tsx:43-44` |
| Loading | `(app)` skeleton | `src/app/(app)/loading.tsx:4-21` |
| Error | `(app)` error boundary | `src/app/(app)/error.tsx:5-14` |
| No workspace | NoWorkspace | `src/components/common/NoWorkspace.tsx:5-14` |
| Agents off / running | AgentStepButton states (Verify, Audit with the agent) | `src/components/agents/AgentStepButton.tsx:61-79` |

## 6. API operations

| Method path | Contract file#operationId | Trigger (component:line) | matches x-screen? |
|---|---|---|---|
| POST /api/security/leads | `understand.json#securityLeadsDismiss` | `SecurityLeads.tsx:70` (page.tsx:62) | yes |
| POST /api/protect | `understand.json#protectAction` | `DataProtection.tsx:30` (build / on / off) | yes |
| POST /api/security | `understand.json#securityCloseFinding` | `FindingsBoard.tsx:21` | yes |
| POST /api/runs (command gate, only code-rules) | `agents-runs.json#runsStart` | `RunCommandButton.tsx:16` (page.tsx:80) | yes (`security-compliance-audit/page.tsx:80`) |
| POST /api/runs (agent) | `agents-runs.json#runsStart` | `AgentStepButton.tsx:50` (Verify page.tsx:35; Audit SecurityLeads.tsx:38) | yes |
| GET /api/runs?latest=1 | `agents-runs.json#runsList` | `AgentStepButton.tsx:16` | yes (`security-compliance-audit/page.tsx:35`; SecurityLeads under "and others") |
| GET /api/views/risks (rebuild first view; renewal-only, no legacy route, AMB-010) | `renewal-views.json#viewsRisks` | page load | yes |

Shell-owned calls (`GET /api/activity`, `GET /api/runs?finished=`, the HealthList POSTs) come from the `(app)` layout and are not repeated here.

## 7. Rebuild notes (React 19 + Vite SPA, Spring Boot API; what the user sees does not change)

1. **Server-rendered data → load calls.**
   - Findings board: `GET /api/security` (`understand.json#securityGet`) returns findings, audits and problems — the same `readSecurity` + `securityProblems` the page uses.
   - Data protection: `GET /api/protect` (`understand.json#protectGet`) returns the `protectView` shape.
   - Shared leads: `GET /api/security/leads?group=_shared` (`understand.json#securityLeadsGet`).
   - Agents on/off for the Audit button: `GET /api/runs?latest=1` already returns `agentsEnabled` (AgentStepButton reads it, `AgentStepButton.tsx:16`); `GET /api/settings` also carries it.
   - `viewsRisks` (`GET /api/views/risks`, renewal-only, AMB-010) for the rest: the legacy pattern findings (`legacyRisks`: findings, filesRead, scoped, at, unguarded screens, writing routes without guard, note; or the older scan risks), the code-rules step of the latest/full gate, the npm audit counts, and "groups confirmed" (which gates the shared-leads section), plus the evolve flag and legacy folder name for the heading and empty texts. → Q-SCREEN-RISKS-SECURITY-1.
2. **Response replaces state**: DataProtection and FindingsBoard replace their whole view with the POST response (`DataProtection.tsx:30`, `FindingsBoard.tsx:21`); keep that, no extra reload.
3. **`router.push('/runs/{id}')`** → React Router navigation.
4. **`force-dynamic`** → `no-store` on every load call.
5. **Dates** are formatted `en-GB` on the server (`page.tsx:84,90`; `DataProtection.tsx:50`); the SPA uses the same locale in the browser.
6. **`(app)/loading.tsx` / `error.tsx`** → route Suspense skeleton + error boundary.

## 8. Accessibility and responsive

- One H1; H2 per section (the leads section has an sr-only H2 and the card repeats a visible H2 — the rebuild keeps one H2 to avoid a duplicate heading).
- The DataProtection "off" reason input and the leads dismiss input have no visible label in the legacy (placeholder / `aria-label` only); the rebuild adds a visible or sr-only `<label>` to the off reason input (WCAG 1.3.1/3.3.2) without changing the layout.
- Status is text + colour: "Protected" / "Protection OFF", "clean" / "{n} left", severity names in badges.
- RiskTable: the rebuild adds `<th scope="col">`; tables scroll inside focusable regions.
- Alerts use `role="alert"`, success uses `role="status"`.
- 1280: protection facts in three columns. 768: same (md). 375: facts stack; the off-reason input drops `min-w-[22rem]` and the dismiss input drops `min-w-[20rem]` to full width (the legacy minimums are wider than 375 px); buttons wrap.

## 9. Gaps and open questions

- **Q-SCREEN-RISKS-SECURITY-1** (new) — *no load operation for legacy pattern findings and the code-rules result.* The page renders `legacyRisks(p.ws)` (or the older scan risks), the code-rules step of the latest / last full gate, the npm audit counts and whether the groups are confirmed (`page.tsx:47-52,59`). None of the contract operations returns these; `GET /api/files?path=.lrep/gates/latest.json` downloads the latest gate file but not the last full gate nor the legacy risks. Options: (A) add an MVP read operation (e.g. `GET /api/security/overview`) as a deliberate addition listed in parity; (B) render the page as a Spring server view. Same family as Q-SCREEN-MENU-GROUPS-SCOPE-1 and Q-SCREEN-ROUTES-CALL-CHAINS-1. — **Answered (AMB-010, 2026-12-17)**: `viewsRisks` (`GET /api/views/risks`) in `design/contracts/renewal-views.json`.
- **Q-SCREEN-MENU-GROUPS-SCOPE-3** (shared, minor) — `runsList` x-screen names `security-compliance-audit/page.tsx:35` but not `SecurityLeads.tsx:38`; the operation matches.
